package net.force2dev.fysix2.sim.internal;

import net.force2dev.fysix2.sim.api.SimConstants;

/**
 * The limits on speed, used both by the step and by the path prediction, so that a predicted path
 * is the path the step then takes (FX_R04.15, FX_R04.21). Each works on a velocity held in a
 * two-element array, changed in place.
 */
final class SpeedLimits {

  private static final double DT = SimConstants.TICK_SECONDS;

  private SpeedLimits() {}

  /**
   * Adds the engine's push for this step, but lets it raise the speed no higher than the soft cap
   * plus the escape speed where the ship is (FX_R04.15). Above that the engine can still turn the
   * velocity; only gravity can make the ship faster.
   */
  static void addThrust(
      double[] v, double pushX, double pushY, double escapeSpeed, Tuning tuning, Rules rules) {
    if (pushX == 0 && pushY == 0) {
      return;
    }
    if (!rules.softCap) {
      v[0] += pushX;
      v[1] += pushY;
      return;
    }
    double before = StrictMath.sqrt(v[0] * v[0] + v[1] * v[1]);
    double vx = v[0] + pushX;
    double vy = v[1] + pushY;
    double after = StrictMath.sqrt(vx * vx + vy * vy);
    double limit = tuning.softSpeedCap + escapeSpeed;
    double allowed = StrictMath.max(before, limit);
    if (after > allowed) {
      vx *= allowed / after;
      vy *= allowed / after;
    }
    v[0] = vx;
    v[1] = vy;
  }

  /**
   * In open space, where nothing of the level pulls or carries, speed above the soft cap falls back
   * toward it with the time constant of the tuning values. Within a body's or a gravity point's
   * range, and in a zone that pulls or carries, nothing is taken, so a passage is never braked and
   * a current carries at its own speed (FX_R04.15).
   */
  static void fallBack(double[] v, boolean moved, Tuning tuning, Rules rules) {
    double speed = StrictMath.sqrt(v[0] * v[0] + v[1] * v[1]);
    if (!rules.softCap || speed <= tuning.softSpeedCap || moved) {
      return;
    }
    double keep = tuning.softCapSeconds > 0 ? StrictMath.exp(-DT / tuning.softCapSeconds) : 0;
    double eased = tuning.softSpeedCap + (speed - tuning.softSpeedCap) * keep;
    v[0] *= eased / speed;
    v[1] *= eased / speed;
  }

  /** The hard cap: a safety limit for every object (FX_R04.15). */
  static void cap(double[] v, Tuning tuning) {
    double speed = StrictMath.sqrt(v[0] * v[0] + v[1] * v[1]);
    if (speed > tuning.hardSpeedCap) {
      v[0] *= tuning.hardSpeedCap / speed;
      v[1] *= tuning.hardSpeedCap / speed;
    }
  }
}
