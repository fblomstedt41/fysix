package net.force2dev.fysix2.sim.internal;

import java.util.List;
import net.force2dev.fysix2.format.api.AtmosphereDef;
import net.force2dev.fysix2.format.api.BodyDef;
import net.force2dev.fysix2.format.api.OrbitDef;
import net.force2dev.fysix2.format.api.StarDef;
import net.force2dev.fysix2.sim.api.SimConstants;

/**
 * Planets, moons and stars. Their positions are a pure function of the tick number: a body either
 * stands still or circles a fixed point or another body (FX_R04.12). A mission's events can stop
 * and start a body's orbit and change the strength of its pull (FX_R10.04.25, FX_R10.04.26): a
 * stopped body keeps its own time still, so that its place is still a pure function of the tick and
 * of when its orbit was stopped and started.
 */
final class Bodies {

  final int count;
  final BodyDef[] defs;
  private final int[] parent;

  /** Positions at the current tick. */
  final double[] x;

  final double[] y;

  /** Positions at the next tick. */
  final double[] nextX;

  final double[] nextY;

  /** Velocity over the step from the current tick to the next, in e/s. */
  final double[] vx;

  final double[] vy;

  /**
   * For each body, the work its pull does on an object falling in from the edge of its range to a
   * whole number of units from its centre: half the square of the escape speed from there. Each is
   * made when first asked for ({@link #fallen(int)}), from the body alone, so it is the same
   * whenever it is made: a level's check makes the bodies, up to three times, and never asks.
   */
  private final double[][] fallen;

  /** What each body's pull is multiplied by: 1 as the level has it, 0 for none (FX_R10.04.25). */
  final double[] strength;

  /** The steps each body's orbit has stood still in all, before it was last started again. */
  private final long[] held;

  /** The tick at which each body's orbit was stopped, or -1 while it runs (FX_R10.04.26). */
  private final long[] stoppedAt;

  /**
   * The distance from each body's centre to the top of its shell of air; 0 for a body without
   * (FX_R04.30).
   */
  private final double[] airTop;

  /** What is left of a speed against a body after a step in its air; 1 for a body without. */
  private final double[] airKeep;

  /** Whether any body has an atmosphere: without, the step need not look for one. */
  final boolean anyAir;

  Bodies(List<BodyDef> bodies) {
    count = bodies.size();
    defs = bodies.toArray(new BodyDef[0]);
    parent = new int[count];
    x = new double[count];
    y = new double[count];
    nextX = new double[count];
    nextY = new double[count];
    vx = new double[count];
    vy = new double[count];
    fallen = new double[count][];
    strength = new double[count];
    held = new long[count];
    stoppedAt = new long[count];
    java.util.Arrays.fill(strength, 1);
    java.util.Arrays.fill(stoppedAt, -1);
    airTop = new double[count];
    airKeep = new double[count];
    boolean air = false;
    for (int i = 0; i < count; i++) {
      AtmosphereDef atmosphere = defs[i].atmosphere();
      airTop[i] = atmosphere == null ? 0 : defs[i].radius() + atmosphere.height();
      airKeep[i] =
          atmosphere == null ? 1 : StrictMath.exp(-atmosphere.drag() * SimConstants.TICK_SECONDS);
      air |= atmosphere != null;
    }
    anyAir = air;
    for (int i = 0; i < count; i++) {
      parent[i] = -1;
      OrbitDef orbit = defs[i].orbit();
      if (orbit != null && orbit.around() != null) {
        for (int j = 0; j < count; j++) {
          if (defs[j].id().equals(orbit.around())) {
            parent[i] = j;
          }
        }
      }
    }
  }

  /** A body's table of {@link #fallen}, made the first time it is needed. */
  private double[] fallen(int body) {
    if (fallen[body] == null) {
      fallen[body] = fallenTable(defs[body]);
    }
    return fallen[body];
  }

  private static double[] fallenTable(BodyDef body) {
    int size = (int) StrictMath.ceil(body.range()) + 1;
    double[] table = new double[size];
    double step = 0.25;
    double sum = 0;
    double previous = 0;
    int whole = size - 1;
    for (double r = size - 1; r >= 0; r -= step) {
      double pull = pull(body, r);
      sum += (previous + pull) / 2 * step;
      previous = pull;
      if (r <= whole) {
        table[whole] = sum;
        whole--;
      }
    }
    return table;
  }

  /**
   * The escape speed at a point: the speed an object needs there to leave the pull of every body in
   * range, the bodies being where they are at the current tick.
   */
  double escapeSpeedAt(double px, double py) {
    double sum = 0;
    for (int i = 0; i < count; i++) {
      double dx = x[i] - px;
      double dy = y[i] - py;
      double distance = StrictMath.sqrt(dx * dx + dy * dy);
      double[] table = fallen(i);
      if (distance < table.length - 1) {
        int below = (int) distance;
        double part = distance - below;
        sum += (table[below] * (1 - part) + table[below + 1] * part) * strength[i];
      }
    }
    return StrictMath.sqrt(2 * sum);
  }

  /** The escape speed from a body's own surface, when nothing else pulls. */
  double escapeSpeedFromSurface(int body) {
    double[] table = fallen(body);
    double radius = defs[body].radius();
    int below = (int) radius;
    double part = radius - below;
    double sum = below + 1 < table.length ? table[below] * (1 - part) + table[below + 1] * part : 0;
    return StrictMath.sqrt(2 * sum * strength[body]);
  }

  /**
   * Tells whether a body circles a centre that stands still: a point, or a body that does not move.
   */
  boolean circlesStillCentre(int body) {
    OrbitDef orbit = defs[body].orbit();
    if (orbit == null) {
      return false;
    }
    return orbit.around() == null || (parent[body] >= 0 && defs[parent[body]].orbit() == null);
  }

  /**
   * Tells whether a circle lies in the way of a body that circles a centre that stands still:
   * nearer the body's circle than the two radii. Nothing pushes an anchored object aside, so the
   * body would pass through it (FX_R04.18). False for any other body.
   */
  boolean inPathOf(int body, double px, double py, double radius) {
    if (!circlesStillCentre(body)) {
      return false;
    }
    OrbitDef orbit = defs[body].orbit();
    double centreX = parent[body] < 0 ? orbit.centerX() : defs[parent[body]].x();
    double centreY = parent[body] < 0 ? orbit.centerY() : defs[parent[body]].y();
    double dx = px - centreX;
    double dy = py - centreY;
    double fromCentre = StrictMath.sqrt(dx * dx + dy * dy);
    return StrictMath.abs(fromCentre - orbit.radius()) < defs[body].radius() + radius;
  }

  /**
   * Tells whether a circle lies where a body whose own centre moves can come, such as a moon of a
   * planet in orbit (flight lab of the W9b gate, R5-N2): within the two radii of the band round the
   * still centre at the root of its orbits that the chain of orbits can reach, from the longest
   * radius less the others to their sum. False for a body that does not move, or that circles a
   * centre that stands still ({@link #inPathOf}).
   */
  boolean inSweepOf(int body, double px, double py, double radius) {
    if (defs[body].orbit() == null || circlesStillCentre(body)) {
      return false;
    }
    double sum = 0;
    double longest = 0;
    double centreX;
    double centreY;
    int b = body;
    for (int depth = 0; ; depth++) {
      OrbitDef orbit = defs[b].orbit();
      sum += orbit.radius();
      longest = StrictMath.max(longest, orbit.radius());
      int p = parent[b];
      if (p < 0 || depth >= count) {
        centreX = orbit.centerX();
        centreY = orbit.centerY();
        break;
      }
      if (defs[p].orbit() == null) {
        centreX = defs[p].x();
        centreY = defs[p].y();
        break;
      }
      b = p;
    }
    double nearest = StrictMath.max(0, 2 * longest - sum);
    double dx = px - centreX;
    double dy = py - centreY;
    double fromCentre = StrictMath.sqrt(dx * dx + dy * dy);
    double reach = defs[body].radius() + radius;
    return fromCentre > nearest - reach && fromCentre < sum + reach;
  }

  /**
   * Adds to a sum the direction, of length one, straight away from the path of a body that circles
   * a centre that stands still, from a point nearer the body's circle than a distance and the
   * body's radius: out from the centre beyond the circle, in toward it within (levels review of the
   * W9b gate, R4-B1). Adds nothing for any other body.
   */
  void addAwayFromPath(int body, double px, double py, double within, double[] sum) {
    if (!circlesStillCentre(body)) {
      return;
    }
    OrbitDef orbit = defs[body].orbit();
    double centreX = parent[body] < 0 ? orbit.centerX() : defs[parent[body]].x();
    double centreY = parent[body] < 0 ? orbit.centerY() : defs[parent[body]].y();
    double dx = px - centreX;
    double dy = py - centreY;
    double fromCentre = StrictMath.sqrt(dx * dx + dy * dy);
    if (fromCentre == 0
        || StrictMath.abs(fromCentre - orbit.radius()) >= defs[body].radius() + within) {
      return;
    }
    double way = fromCentre >= orbit.radius() ? 1 : -1;
    sum[0] += way * dx / fromCentre;
    sum[1] += way * dy / fromCentre;
  }

  /** Tells whether a body is a star, whose surface destroys a ship (FX_R07.03.02). */
  boolean star(int body) {
    return defs[body].star() != null;
  }

  /**
   * Tells whether a body is a star that burns: a star whose gravity a mission has not turned off
   * (docs/adr/0132). Its surface destroys what touches it (FX_R07.03.02).
   */
  boolean burning(int body) {
    return star(body) && strength[body] != 0;
  }

  /**
   * A star's heat at its surface as it burns now: the level's, times the strength a mission has
   * given its gravity (docs/adr/0132); 0 for a body that is no star.
   */
  double heat(int body) {
    StarDef star = defs[body].star();
    return star == null ? 0 : star.heat() * strength[body];
  }

  /**
   * The heat of the stars at a point, the stars being where they are at the current tick: what a
   * ship there loses per second (FX_R07.03.02). Each star gives its full heat at and inside its
   * surface, falling evenly to nothing at its reach. A star's heat goes with the strength of its
   * gravity: one a mission has turned off burns no more (docs/adr/0132).
   */
  double heatAt(double px, double py) {
    double heat = 0;
    for (int i = 0; i < count; i++) {
      StarDef star = defs[i].star();
      if (star == null) {
        continue;
      }
      double dx = x[i] - px;
      double dy = y[i] - py;
      double distance = StrictMath.sqrt(dx * dx + dy * dy);
      if (distance < star.reach()) {
        double beyond = StrictMath.max(0, distance - defs[i].radius());
        heat += heat(i) * (1 - beyond / (star.reach() - defs[i].radius()));
      }
    }
    return heat;
  }

  /**
   * Tells whether a point is within any body's range, whatever strength a mission has given it; see
   * {@link #reaches}.
   */
  boolean inAnyRange(double px, double py) {
    for (int i = 0; i < count; i++) {
      double dx = x[i] - px;
      double dy = y[i] - py;
      if (dx * dx + dy * dy < defs[i].range() * defs[i].range()) {
        return true;
      }
    }
    return false;
  }

  /**
   * Slows a velocity at a place by the air of every body whose shell it lies in, over a step: the
   * air goes with its body, so the velocity against the body keeps {@code e^(-drag·step)} of itself
   * (FX_R04.30, docs/adr/0086). The bodies are where they are at the current tick; the velocity is
   * written back into {@code v}.
   */
  void airDrag(double px, double py, double[] v) {
    for (int i = 0; i < count; i++) {
      air(i, px, py, x[i], y[i], vx[i], vy[i], v);
    }
  }

  /**
   * Slows a velocity at a place by one body's air, the body standing at a place and moving at a
   * velocity, as {@link #airDrag} does: for the predicted path, whose bodies are where they will
   * be.
   */
  void air(int i, double px, double py, double bx, double by, double bvx, double bvy, double[] v) {
    double top = airTop[i];
    double dx = px - bx;
    double dy = py - by;
    if (top > 0 && dx * dx + dy * dy < top * top) {
      v[0] = bvx + (v[0] - bvx) * airKeep[i];
      v[1] = bvy + (v[1] - bvy) * airKeep[i];
    }
  }

  /** Computes where every body is at {@code tick} and at {@code tick + 1}. */
  void update(long tick) {
    for (int i = 0; i < count; i++) {
      x[i] = positionX(i, tick);
      y[i] = positionY(i, tick);
      nextX[i] = positionX(i, tick + 1);
      nextY[i] = positionY(i, tick + 1);
      vx[i] = (nextX[i] - x[i]) / SimConstants.TICK_SECONDS;
      vy[i] = (nextY[i] - y[i]) / SimConstants.TICK_SECONDS;
    }
  }

  double positionX(int i, long tick) {
    OrbitDef orbit = defs[i].orbit();
    if (orbit == null) {
      return defs[i].x();
    }
    double centre = parent[i] >= 0 ? positionX(parent[i], tick) : orbit.centerX();
    return centre + orbit.radius() * StrictMath.cos(angle(orbit, own(i, tick)));
  }

  double positionY(int i, long tick) {
    OrbitDef orbit = defs[i].orbit();
    if (orbit == null) {
      return defs[i].y();
    }
    double centre = parent[i] >= 0 ? positionY(parent[i], tick) : orbit.centerY();
    return centre + orbit.radius() * StrictMath.sin(angle(orbit, own(i, tick)));
  }

  /**
   * A body's own time on its orbit at a tick: the tick, less the steps its orbit has stood still. A
   * body circling another follows that one wherever it is, stopped or not.
   */
  private long own(int i, long tick) {
    return stoppedAt[i] >= 0 ? stoppedAt[i] - held[i] : tick - held[i];
  }

  /** Stops a body's orbit from a tick on: it stands where it is then (FX_R10.04.26). */
  void stop(int i, long tick) {
    if (stoppedAt[i] < 0) {
      stoppedAt[i] = tick;
    }
  }

  /** Starts a stopped body's orbit again from a tick on, from where it stood. */
  void start(int i, long tick) {
    if (stoppedAt[i] >= 0) {
      held[i] += tick - stoppedAt[i];
      stoppedAt[i] = -1;
    }
  }

  /** Adds the bodies' strengths and orbit clocks to a state sum. */
  long hash(long hash) {
    long h = hash;
    for (int i = 0; i < count; i++) {
      h = StateHash.mix(h, Double.doubleToLongBits(strength[i]));
      h = StateHash.mix(h, held[i]);
      h = StateHash.mix(h, stoppedAt[i]);
    }
    return h;
  }

  private static double angle(OrbitDef orbit, long tick) {
    double seconds = tick * SimConstants.TICK_SECONDS;
    return StrictMath.toRadians(orbit.phaseDegrees())
        + 2.0 * StrictMath.PI * seconds / orbit.periodSeconds();
  }

  /**
   * The pull of every body in range at a point, with the bodies where they are at the current tick.
   * Writes the acceleration into {@code out[0]} and {@code out[1]}.
   */
  void gravityAt(double px, double py, double[] out) {
    double ax = 0;
    double ay = 0;
    for (int i = 0; i < count; i++) {
      double dx = x[i] - px;
      double dy = y[i] - py;
      double distance = StrictMath.sqrt(dx * dx + dy * dy);
      double pull = pullOf(i, distance);
      if (pull > 0 && distance > 0) {
        ax += dx / distance * pull;
        ay += dy / distance * pull;
      }
    }
    out[0] = ax;
    out[1] = ay;
  }

  /** The pull of one body at a distance from its centre, at the strength it has now. */
  double pullOf(int i, double distance) {
    return strength[i] == 1 ? pull(defs[i], distance) : pull(defs[i], distance) * strength[i];
  }

  /**
   * Tells whether a distance from a body's centre is within its range, whatever strength a mission
   * has given it: a passage past a body is never braked by the soft cap (FX_R04.15), and a body
   * turned off is still a body to pass (docs/adr/0132).
   */
  boolean reaches(int i, double distance) {
    return distance < defs[i].range();
  }

  /**
   * The pull of one body at a distance from its centre (FX_R04.05). It equals the surface gravity
   * at and inside the surface, so it never exceeds it (FX_R04.07), falls off with the body's
   * exponent, and fades smoothly to exactly zero over the last fifth of the range (FX_R04.08).
   */
  static double pull(BodyDef body, double distance) {
    if (distance >= body.range()) {
      return 0;
    }
    double r = StrictMath.max(distance, body.radius());
    double pull = body.surfaceGravity() * StrictMath.pow(body.radius() / r, body.falloff());
    double fadeStart = body.range() * 0.8;
    if (r > fadeStart) {
      double s = (body.range() - r) / (body.range() - fadeStart);
      pull *= s * s * (3.0 - 2.0 * s);
    }
    return pull;
  }
}
