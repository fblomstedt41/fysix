package net.force2dev.fysix2.sim.api;

/**
 * Something that changes the world from outside the rules of play: a tuning value set from the
 * developer panel, an action in the sandbox, or a mission's event set off by hand in the editor's
 * test play.
 *
 * <p>Commands enter through {@link TickInput} only, so they are recorded and replayed together with
 * the players' controls (FX_R18.20). The one exception is {@link SetOffEvent}: only the editor's
 * test play sends it, a test play is not recorded, and a recording refuses a step that holds one.
 * The set of commands is closed: every command is one of the records below. New records may be
 * added.
 */
public sealed interface Command
    permits Command.SetTuning, Command.SpawnFreeBody, Command.Explode, Command.SetOffEvent {

  /**
   * Changes one of the simulation's tuning values from this step on.
   *
   * @param name the name of the value, one of {@link Simulations#tuningNames()}
   * @param value the new value
   */
  record SetTuning(String name, double value) implements Command {}

  /**
   * Puts a new loose object into the world (FX_R09.13). Refused when the place is outside the
   * field, in or touching a wall, inside a body, or when the world already holds {@link
   * SimConstants#MAX_FREE_BODIES} loose objects.
   *
   * @param x x of its centre
   * @param y y of its centre
   * @param velocityX its velocity to the right, in e/s
   * @param velocityY its velocity upward, in e/s
   * @param radius its radius, greater than zero
   * @param mass its mass, greater than zero
   */
  record SpawnFreeBody(
      double x, double y, double velocityX, double velocityY, double radius, double mass)
      implements Command {}

  /**
   * Sets off an explosion in the sandbox (FX_R09.13). Its shockwave travels out from the centre at
   * the tuning's front speed and pushes everything the front passes once (FX_R14.02).
   *
   * @param x x of the centre
   * @param y y of the centre
   * @param push the impulse at the centre, in mass units times e/s, not negative; an object's
   *     change of speed is this, falling evenly to nothing at the reach, over its mass
   * @param radius how far the explosion reaches, greater than zero
   */
  record Explode(double x, double y, double push, double radius) implements Command {}

  /**
   * Sets off an event of the mission by hand, as the editor's test play does (FX_R11.21,
   * docs/adr/0071). It stands in for the event's trigger and its conditions: the event happens in
   * this step, after the events whose triggers came, as when it is set off: it is told as {@link
   * SimEvent.EventFired}, its actions are done after its delay, and one that happens once is spent
   * from then on. It happens even when it is spent. Nothing happens once the mission is over.
   * Refused when the match is no mission, or the mission has no event of the name.
   *
   * @param event the event's name in the mission
   */
  record SetOffEvent(String event) implements Command {}
}
