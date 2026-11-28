package net.force2dev.fysix2.session.api;

import net.force2dev.fysix2.sim.api.EventSink;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.sim.api.TickInput;

/** Plays a recording back into a fresh simulation. */
public final class Playback {

  private Playback() {}

  /**
   * Replays every recorded step and checks that the match ends in the recorded state.
   *
   * @param replay the recording
   * @param current the program, level and data now in use
   * @param simulation a simulation at tick 0, created from the same level and data
   * @param events receives the events of the replayed steps
   * @throws ReplayException when the recording does not belong to this program, level and data, or
   *     when the replayed match ends in another state than the recorded one
   */
  public static void run(
      Replay replay, ReplayHeader current, Simulation simulation, EventSink events) {
    replay.requireMatches(current);
    for (TickInput step : replay.steps()) {
      try {
        simulation.step(step, events);
      } catch (IllegalArgumentException e) {
        // A command or a step number the simulation refuses: the file does not hold a match.
        throw new ReplayException("the recording is damaged: " + e.getMessage());
      }
    }
    if (simulation.stateHash() != replay.endHash()) {
      throw new ReplayException(
          "the replayed match ended in another state than the recorded one (expected "
              + Long.toHexString(replay.endHash())
              + ", got "
              + Long.toHexString(simulation.stateHash())
              + ")");
    }
  }
}
