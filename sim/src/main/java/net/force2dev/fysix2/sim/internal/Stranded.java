package net.force2dev.fysix2.sim.internal;

import net.force2dev.fysix2.sim.api.SimConstants;

/**
 * Counts, for each slot, the steps in a row its ship has sat landed with an empty tank in a match
 * where fuel is burnt. Its engine is dead, so nothing of its own will lift it. Once it has sat so
 * for as long as a destroyed ship waits to come back (the tuning value `respawn.delay`), it is
 * stranded, and the mode that counts it brings it back: the race (docs/waves/W5/banor.md, H2) and
 * the Waves (level review W6, H1).
 */
final class Stranded {

  private static final double DT = SimConstants.TICK_SECONDS;

  private final Tuning tuning;
  private final int[] ticks;

  Stranded(int slots, Tuning tuning) {
    this.tuning = tuning;
    this.ticks = new int[slots];
  }

  /**
   * Counts one step of a ship: one more while it sits landed dry, back to none when it does not.
   *
   * @param dry whether it is landed with its tank empty, in a match where fuel is burnt
   * @return whether it has now sat so for as long as a destroyed ship waits
   */
  boolean count(int i, boolean dry) {
    if (!dry) {
      ticks[i] = 0;
      return false;
    }
    return ++ticks[i] >= StrictMath.max(1, StrictMath.round(tuning.respawnDelay / DT));
  }

  /** Starts a ship's count again, as when it is brought back. */
  void reset(int i) {
    ticks[i] = 0;
  }

  /** The steps a ship has sat landed dry, for a state sum. */
  int ticks(int i) {
    return ticks[i];
  }
}
