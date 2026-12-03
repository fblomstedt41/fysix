package net.force2dev.fysix2.sim.internal;

import java.util.List;
import net.force2dev.fysix2.format.api.BodyDef;
import net.force2dev.fysix2.format.api.OrbitDef;
import net.force2dev.fysix2.format.api.StarDef;
import net.force2dev.fysix2.sim.api.SimConstants;

/**
 * Planets, moons and stars. Their positions are a pure function of the tick number: a body either
 * stands still or circles a fixed point or another body (FX_R04.12).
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
   * whole number of units from its centre: half the square of the escape speed from there.
   */
  private final double[][] fallen;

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
    for (int i = 0; i < count; i++) {
      fallen[i] = fallenTable(defs[i]);
    }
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
      double[] table = fallen[i];
      if (distance < table.length - 1) {
        int below = (int) distance;
        double part = distance - below;
        sum += table[below] * (1 - part) + table[below + 1] * part;
      }
    }
    return StrictMath.sqrt(2 * sum);
  }

  /** The escape speed from a body's own surface, when nothing else pulls. */
  double escapeSpeedFromSurface(int body) {
    double[] table = fallen[body];
    double radius = defs[body].radius();
    int below = (int) radius;
    double part = radius - below;
    double sum = below + 1 < table.length ? table[below] * (1 - part) + table[below + 1] * part : 0;
    return StrictMath.sqrt(2 * sum);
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

  /** Tells whether a body is a star, whose surface destroys a ship (FX_R07.03.02). */
  boolean star(int body) {
    return defs[body].star() != null;
  }

  /**
   * The heat of the stars at a point, the stars being where they are at the current tick: what a
   * ship there loses per second (FX_R07.03.02). Each star gives its full heat at and inside its
   * surface, falling evenly to nothing at its reach.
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
        heat += star.heat() * (1 - beyond / (star.reach() - defs[i].radius()));
      }
    }
    return heat;
  }

  /** Tells whether any body pulls at a point. */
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
    return centre + orbit.radius() * StrictMath.cos(angle(orbit, tick));
  }

  double positionY(int i, long tick) {
    OrbitDef orbit = defs[i].orbit();
    if (orbit == null) {
      return defs[i].y();
    }
    double centre = parent[i] >= 0 ? positionY(parent[i], tick) : orbit.centerY();
    return centre + orbit.radius() * StrictMath.sin(angle(orbit, tick));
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
      double pull = pull(defs[i], distance);
      if (pull > 0 && distance > 0) {
        ax += dx / distance * pull;
        ay += dy / distance * pull;
      }
    }
    out[0] = ax;
    out[1] = ay;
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
