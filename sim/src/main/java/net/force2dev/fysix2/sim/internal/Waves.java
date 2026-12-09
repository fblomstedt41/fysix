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
  private final long[] shipPushed;

  private final Ships ships;
  private final FreeBodies free;
  private final Shots shots;
  private final Combat combat;
  private final Tuning tuning;

  Waves(Ships ships, FreeBodies free, Shots shots, Combat combat, Tuning tuning) {
    this.ships = ships;
    this.free = free;
    this.shots = shots;
    this.combat = combat;
    this.tuning = tuning;
    this.shipPushed = new long[ships.count];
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
    out.add(new SimEvent.Exploded(now, cx, cy, push, speed[w], width[w], far));
    return w;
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
          double change = share(w, d) / ships.mass(i, tuning);
          ships.vx[i] += dx / d * change;
          ships.vy[i] += dy / d * change;
          ships.landedOn[i] = Ships.NOT_LANDED;
          double hurtWithin = tuning.waveDamageReach * reach[w];
          if (d < hurtWithin) {
            double damage = impulse[w] * hurtRate[w] * (1 - d / hurtWithin);
            combat.hurt(
                i, by[w], SimEvent.DamageCause.WAVE, damage, ships.x[i], ships.y[i], now, out);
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
            double change = share(w, d) / free.defs[i].mass();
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
              share(w, d) / StrictMath.max(shots.weapon[i].shotMass(), tuning.waveLeastMass);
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
