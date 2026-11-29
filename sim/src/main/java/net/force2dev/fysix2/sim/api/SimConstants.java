package net.force2dev.fysix2.sim.api;

/** Constants that every user of the simulation must agree on. */
public final class SimConstants {

  /** Fixed number of simulation steps per second of game time (FX_R04.01). */
  public static final int TICKS_PER_SECOND = 120;

  /** Length of one simulation step in seconds. */
  public static final double TICK_SECONDS = 1.0 / TICKS_PER_SECOND;

  /** The most loose objects a world holds; a command to add one more is refused. */
  public static final int MAX_FREE_BODIES = 400;

  /** The most shots a world holds; a weapon does not fire while it is full. */
  public static final int MAX_SHOTS = 1024;

  private SimConstants() {}
}
