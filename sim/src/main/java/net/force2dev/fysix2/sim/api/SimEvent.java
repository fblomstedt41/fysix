package net.force2dev.fysix2.sim.api;

/**
 * Something that happened during a simulation step and that the outside may care about.
 *
 * <p>Events are the only way information leaves the simulation besides the read-only {@link
 * WorldView}. Sound, effects, statistics, quest messages, replays and the network all listen here
 * (FX_R18.19). The set of events is closed: every event is one of the records below. New records
 * may be added; existing ones do not change meaning.
 */
public sealed interface SimEvent permits SimEvent.Collided {

  /**
   * The step in which the event happened.
   *
   * @return the tick number
   */
  long tick();

  /** What moved into something. */
  enum Mover {
    /** A ship. */
    SHIP,
    /** A loose object. */
    FREE_BODY
  }

  /** What was hit. */
  enum Surface {
    /** A wall. */
    WALL,
    /** A planet or moon. */
    BODY
  }

  /**
   * A ship or loose object hit a wall or a body.
   *
   * @param tick the step in which it happened
   * @param mover what kind of object moved
   * @param moverIndex the ship's slot or the free body's index
   * @param surface what kind of thing was hit
   * @param surfaceId the id of the wall or body
   * @param x x of the mover's centre at contact
   * @param y y of the mover's centre at contact
   * @param impactSpeed speed toward the surface just before contact, measured against the surface's
   *     own motion, in e/s
   */
  record Collided(
      long tick,
      Mover mover,
      int moverIndex,
      Surface surface,
      String surfaceId,
      double x,
      double y,
      double impactSpeed)
      implements SimEvent {}
}
