package net.force2dev.fysix2.sim.api;

/** Constants that every user of the simulation must agree on. */
public final class SimConstants {

  /** Fixed number of simulation steps per second of game time (FX_R04.01). */
  public static final int TICKS_PER_SECOND = 120;

  /** Length of one simulation step in seconds. */
  public static final double TICK_SECONDS = 1.0 / TICKS_PER_SECOND;

  /**
   * The most objects of level A a world holds: ships and loose objects together (FX_R05.01.01). A
   * command or an event that would add one more is refused (FX_R05.16).
   */
  public static final int MAX_LEVEL_A = 200;

  /** The most loose objects a world holds, which is all of level A but one ship. */
  public static final int MAX_FREE_BODIES = MAX_LEVEL_A - 1;

  /**
   * The most shots and pieces of shrapnel a world holds, level B (FX_R05.01.02). When it is full,
   * the oldest ends early to make room for a new one (FX_R05.16).
   */
  public static final int MAX_SHOTS = 2048;

  private SimConstants() {}
}
