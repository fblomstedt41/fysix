package net.force2dev.fysix2.sim.internal;

import java.util.List;
import net.force2dev.fysix2.sim.api.SimConstants;
import net.force2dev.fysix2.sim.api.SimEvent;
import net.force2dev.fysix2.sim.api.WaveState;

/**
 * Shockwaves (FX_R14.01): rings that grow from an explosion at the front speed. Everything that
 * lies in a front is pushed once by it, straight out from the centre, by the wave's impulse falling
 * evenly to nothing at its reach, over its own mass (FX_R14.02, FX_R05.08). Near the centre a wave
 * also hurts ships. A bit per wave in each object says it has been pushed.
 *
 * <p>Behind a wall or a body, seen from the wave's centre, the push is damped to the tuning's share
 * (FX_R14.06, docs/adr/0104): what a straight line from the centre meets a wall edge or a body on
 * the way to is in the wave's shadow. The bodies are taken where they were when the wave started,
 * and a body it started inside does not shade it. What a wave hurts and what it sets off are not
 * damped: the shadow is of the push alone.
 */
final class Waves {

  /** As many waves as there are bits in a {@code long}. */
  static final int MAX = 64;

  private static final double DT = SimConstants.TICK_SECONDS;

  private final double[] x = new double[MAX];
  private final double[] y = new double[MAX];
  private final double[] radius = new double[MAX];
  private final double[] reach = new double[MAX];
  private final double[] impulse = new double[MAX];
  private final double[] speed = new double[MAX];
  private final double[] width = new double[MAX];
  private final double[] hurtRate = new double[MAX];
  private final int[] by = new int[MAX];
  private final long[] started = new long[MAX];
  private final boolean[] live = new boolean[MAX];

  /**
   * Where each body was when each wave started, and whether the wave started inside it: the shadow
   * is cast by the bodies as the blast found them (FX_R14.06, docs/adr/0104, addendum).
   */
  private final double[][] bodyX;

  private final double[][] bodyY;
  private final boolean[][] inside;
  private final long[] shipPushed;

  private final Ships ships;
  private final FreeBodies free;
  private final Shots shots;
  private final Combat combat;
  private final Walls walls;
  private final Bodies bodies;
  private final Tuning tuning;
  private final int[] nearby;

  Waves(
      Ships ships,
      FreeBodies free,
      Shots shots,
      Combat combat,
      Walls walls,
      Bodies bodies,
      Tuning tuning) {
    this.ships = ships;
    this.free = free;
    this.shots = shots;
    this.combat = combat;
    this.walls = walls;
    this.bodies = bodies;
    this.tuning = tuning;
    this.shipPushed = new long[ships.count];
    this.nearby = new int[walls.edgeCount];
    this.bodyX = new double[MAX][bodies.count];
    this.bodyY = new double[MAX][bodies.count];
    this.inside = new boolean[MAX][bodies.count];
  }

  /**
   * Starts a wave at a point, in place of the oldest when every place is taken, and tells of it.
   *
   * @param by the slot of the player it is booked on, or -1
   */
  void start(double cx, double cy, double push, double far, int by, long now, List<SimEvent> out) {
    start(cx, cy, push, far, tuning.waveDamagePerImpulse, by, now, out);
  }

  /**
   * Leaves a ship out of a wave: the wave neither pushes nor hurts it, as a shield pulse spares the
   * ship that sent it (FX_R06.04.12).
   *
   * @param w the wave, as {@link #start} gave it
   */
  void spare(int w, int ship) {
    shipPushed[ship] |= 1L << w;
  }

  /**
   * Starts a wave that hurts by its own rate, as a bomb's does (FX_R06.04.07).
   *
   * @param damagePerImpulse what it does near its centre per unit of impulse
   * @param by the slot of the player it is booked on, or -1
   * @return the wave's place
   */
  int start(
      double cx,
      double cy,
      double push,
      double far,
      double damagePerImpulse,
      int by,
      long now,
      List<SimEvent> out) {
    int w = -1;
    for (int k = 0; k < MAX && w < 0; k++) {
      if (!live[k]) {
        w = k;
      }
    }
    if (w < 0) {
      w = 0;
      for (int k = 1; k < MAX; k++) {
        if (started[k] < started[w]) {
          w = k;
        }
      }
    }
    // A new wave in this place: nothing has been pushed by it yet.
    long clear = ~(1L << w);
    for (int i = 0; i < ships.count; i++) {
      shipPushed[i] &= clear;
    }
    for (int i = 0; i < free.count; i++) {
      free.waved[i] &= clear;
    }
    for (int i = 0; i < shots.count; i++) {
      shots.waved[i] &= clear;
    }
    x[w] = cx;
    y[w] = cy;
    radius[w] = 0;
    reach[w] = far;
    impulse[w] = push;
    speed[w] = tuning.waveFrontSpeed;
    width[w] = tuning.waveFrontWidth;
    hurtRate[w] = damagePerImpulse;
    this.by[w] = by;
    started[w] = now;
    live[w] = true;
    for (int b = 0; b < bodies.count; b++) {
      bodyX[w][b] = bodies.x[b];
      bodyY[w][b] = bodies.y[b];
      double ox = cx - bodies.x[b];
      double oy = cy - bodies.y[b];
      double radius = bodies.defs[b].radius();
      inside[w][b] = ox * ox + oy * oy <= radius * radius;
    }
    out.add(new SimEvent.Exploded(now, cx, cy, push, speed[w], width[w], far));
    if (terrain != null) {
      // A wall that wears is worn by the blast as it starts, as a ship there would be hurt.
      terrain.blast(cx, cy, push, far, damagePerImpulse, now, out);
    }
    return w;
  }

  /** The walls that wear, which every wave wears where it reaches (FX_R07.07). */
  private Terrain terrain;

  /** Gives the walls that wear, which every wave started from now wears. */
  void wearWith(Terrain terrain) {
    this.terrain = terrain;
  }

  /**
   * One bit for each front still travelling: an object that comes into the world now, from inside
   * something they have passed, is not pushed by them again.
   */
  long liveBits() {
    long bits = 0;
    for (int w = 0; w < MAX; w++) {
      if (live[w]) {
        bits |= 1L << w;
      }
    }
    return bits;
  }

  /** Moves every front on and pushes what it passes. */
  void step(long now, List<SimEvent> out) {
    for (int w = 0; w < MAX; w++) {
      if (!live[w]) {
        continue;
      }
      radius[w] += speed[w] * DT;
      long bit = 1L << w;
      for (int i = 0; i < ships.count; i++) {
        if (ships.destroyed[i] || (shipPushed[i] & bit) != 0) {
          continue;
        }
        double dx = ships.x[i] - x[w];
        double dy = ships.y[i] - y[w];
        double d = StrictMath.sqrt(dx * dx + dy * dy);
        if (inFront(w, d)) {
          shipPushed[i] |= bit;
          double change = share(w, d) * shade(w, ships.x[i], ships.y[i]) / ships.mass(i, tuning);
          ships.vx[i] += dx / d * change;
          ships.vy[i] += dy / d * change;
          ships.landedOn[i] = Ships.NOT_LANDED;
          double hurtWithin = tuning.waveDamageReach * reach[w];
          if (d < hurtWithin) {
            double damage = impulse[w] * hurtRate[w] * (1 - d / hurtWithin);
            // A blast strikes the side that faces it (docs/adr/0114).
            combat.hurtFrom(
                i,
                by[w],
                SimEvent.DamageCause.WAVE,
                damage,
                ships.x[i],
                ships.y[i],
                -dx,
                -dy,
                now,
                out);
          }
        }
      }
      // Backwards, since a destroyed asteroid is replaced by the last object.
      for (int i = free.count - 1; i >= 0; i--) {
        if ((free.waved[i] & bit) != 0) {
          continue;
        }
        double dx = free.x[i] - x[w];
        double dy = free.y[i] - y[w];
        double d = StrictMath.sqrt(dx * dx + dy * dy);
        if (inFront(w, d)) {
          free.waved[i] |= bit;
          if (free.explosive(i) && share(w, d) >= tuning.explosiveWaveTrigger) {
            // A front strong enough sets off a container or a mine, which blows up in turn and
            // may set off the next (FX_R05.10).
            combat.setOff(i, by[w], now, out);
            continue;
          }
          if (!free.anchored[i]) {
            double change = share(w, d) * shade(w, free.x[i], free.y[i]) / free.defs[i].mass();
            free.vx[i] += dx / d * change;
            free.vy[i] += dy / d * change;
          }
          double hurtWithin = tuning.waveDamageReach * reach[w];
          if (d < hurtWithin) {
            combat.hurtObject(i, by[w], impulse[w] * hurtRate[w] * (1 - d / hurtWithin), now, out);
          }
        }
      }
      for (int i = 0; i < shots.count; i++) {
        if ((shots.waved[i] & bit) != 0) {
          continue;
        }
        double dx = shots.x[i] - x[w];
        double dy = shots.y[i] - y[w];
        double d = StrictMath.sqrt(dx * dx + dy * dy);
        if (inFront(w, d)) {
          shots.waved[i] |= bit;
          // A shot is pushed as if it weighed at least the least mass: blown aside, not turned
          // around (0041).
          double change =
              share(w, d)
                  * shade(w, shots.x[i], shots.y[i])
                  / StrictMath.max(shots.weapon[i].shotMass(), tuning.waveLeastMass);
          shots.vx[i] += dx / d * change;
          shots.vy[i] += dy / d * change;
        }
      }
      if (radius[w] - width[w] > reach[w]) {
        live[w] = false;
      }
    }
  }

  /** Tells whether a distance from the centre lies in the front, within the wave's reach. */
  private boolean inFront(int w, double d) {
    return d > 0 && d <= radius[w] && d >= radius[w] - width[w] && d <= reach[w];
  }

  /**
   * How much of a wave's push reaches a point: all of it in the open, the tuning's share behind a
   * wall or a body, seen from the wave's centre (FX_R14.06). The bodies are where they stood when
   * the wave started; a body the wave started inside does not count.
   */
  private double shade(int w, double px, double py) {
    if (tuning.waveShadowShare >= 1) {
      return 1;
    }
    double cx = x[w];
    double cy = y[w];
    double dx = px - cx;
    double dy = py - cy;
    for (int b = 0; b < bodies.count; b++) {
      if (!inside[w][b]
          && Geometry.pathReachesCircle(
                  cx - bodyX[w][b], cy - bodyY[w][b], dx, dy, bodies.defs[b].radius())
              <= 1) {
        return tuning.waveShadowShare;
      }
    }
    double length = StrictMath.sqrt(dx * dx + dy * dy);
    int n =
        walls.query(
            StrictMath.min(cx, px),
            StrictMath.min(cy, py),
            StrictMath.max(cx, px),
            StrictMath.max(cy, py),
            nearby);
    for (int k = 0; k < n; k++) {
      int e = nearby[k];
      double t =
          Geometry.pathCrossesSegment(
              cx, cy, dx, dy, walls.ax[e], walls.ay[e], walls.bx[e], walls.by[e]);
      // A wall the wave bursts against does not shade its own side: a blast on a wall's face, or
      // a hair inside it, is not behind it.
      if (t <= 1 && t * length > tuning.waveShadowGrace) {
        return tuning.waveShadowShare;
      }
    }
    return 1;
  }

  /** The impulse at a distance from the centre. */
  private double share(int w, double d) {
    return impulse[w] * StrictMath.max(0, 1 - d / reach[w]);
  }

  int count() {
    int n = 0;
    for (int w = 0; w < MAX; w++) {
      n += live[w] ? 1 : 0;
    }
    return n;
  }

  /** The index-th live wave, oldest first: by the step it started, then by its place. */
  WaveState state(int index) {
    int[] order = new int[MAX];
    int n = 0;
    for (int w = 0; w < MAX; w++) {
      if (live[w]) {
        int k = n++;
        while (k > 0 && started[order[k - 1]] > started[w]) {
          order[k] = order[k - 1];
          k--;
        }
        order[k] = w;
      }
    }
    if (index < 0 || index >= n) {
      throw new IndexOutOfBoundsException(index);
    }
    int w = order[index];
    return new WaveState(x[w], y[w], radius[w], width[w], reach[w], impulse[w], speed[w]);
  }

  long hash(long hash) {
    long h = hash;
    for (int w = 0; w < MAX; w++) {
      if (!live[w]) {
        continue;
      }
      h = StateHash.mix(h, w);
      h = StateHash.mix(h, Double.doubleToLongBits(x[w]));
      h = StateHash.mix(h, Double.doubleToLongBits(y[w]));
      h = StateHash.mix(h, Double.doubleToLongBits(radius[w]));
      h = StateHash.mix(h, Double.doubleToLongBits(reach[w]));
      h = StateHash.mix(h, Double.doubleToLongBits(impulse[w]));
      h = StateHash.mix(h, Double.doubleToLongBits(hurtRate[w]));
      h = StateHash.mix(h, by[w]);
      for (int b = 0; b < bodies.count; b++) {
        h = StateHash.mix(h, Double.doubleToLongBits(bodyX[w][b]));
        h = StateHash.mix(h, Double.doubleToLongBits(bodyY[w][b]));
        h = StateHash.mix(h, inside[w][b] ? 1 : 0);
      }
      for (int i = 0; i < ships.count; i++) {
        h = StateHash.mix(h, shipPushed[i]);
      }
      for (int i = 0; i < free.count; i++) {
        h = StateHash.mix(h, free.waved[i]);
      }
      for (int i = 0; i < shots.count; i++) {
        h = StateHash.mix(h, shots.waved[i]);
      }
    }
    return h;
  }
}
