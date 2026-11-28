package net.force2dev.fysix2.sim.api;

/**
 * Something that happened during a simulation step and that the outside may care about: an object
 * was created, a shot hit, something exploded, a quest goal was met.
 *
 * <p>Events are the only way information leaves the simulation besides the read-only {@link
 * WorldView}. Sound, effects, statistics, quest messages, replays and the network all listen here
 * (FX_R18.19). New event types may be added; existing ones do not change meaning.
 */
public interface SimEvent {

  /**
   * The step in which the event happened.
   *
   * @return the tick number
   */
  long tick();
}
