package net.force2dev.fysix2.sim.api;

/**
 * A change to the world that does not come from a player's controls: a sandbox action, an editor
 * injection or a live tuning change.
 *
 * <p>Commands enter through {@link TickInput} and are recorded in replays like any other input.
 * That keeps the simulation deterministic even while values are being tuned (FX_R18.20). The set of
 * commands is closed: every command is one of the records below, so each can be written to a replay
 * and read back.
 */
public sealed interface Command permits Command.SetTuning {

  /**
   * Changes one tuning value from the next step on.
   *
   * @param name the name of the value, for example {@code "ship.thrustAccel"}
   * @param value the new value
   */
  record SetTuning(String name, double value) implements Command {}
}
