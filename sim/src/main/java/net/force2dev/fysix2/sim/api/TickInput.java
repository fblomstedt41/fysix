package net.force2dev.fysix2.sim.api;

import java.util.List;

/**
 * Everything the simulation is told for one step.
 *
 * @param tick number of the step this input belongs to, starting at 0
 * @param players one entry per slot, in slot order: the players' slots, and after them the slots of
 *     the ships the computer flies, whose controls come from its bots (docs/adr/0065)
 * @param commands world changes to apply at the start of the step, in order
 */
public record TickInput(long tick, List<PlayerInput> players, List<Command> commands) {

  /** Copies the lists so that the input cannot change after it has been handed over. */
  public TickInput {
    if (tick < 0) {
      throw new IllegalArgumentException("tick must not be negative: " + tick);
    }
    players = List.copyOf(players);
    commands = List.copyOf(commands);
  }
}
