package net.force2dev.fysix2.sim.api;

/**
 * How one goal of a mission stands after the latest step (FX_R10.02, FX_R10.08).
 *
 * @param id the goal's name in the mission
 * @param state whether it is still to be reached, reached, or failed
 * @param shown true while the player is shown it; a goal hidden from the start is not judged until
 *     an event first shows it
 * @param amount how far it has come: the objects or ships destroyed, the pickups taken or brought
 *     home, the seconds survived or held, the laps flown; 0 for a goal that is not counted
 * @param needed how far it must come for {@code amount}; 0 for a goal that is not counted
 */
public record GoalStatus(String id, State state, boolean shown, double amount, double needed) {

  /** Where a goal stands. */
  public enum State {
    /** Still to be reached, or, for a goal that holds, holding. */
    PENDING,
    /** Reached. */
    DONE,
    /** Failed: it can no longer be reached. */
    FAILED
  }
}
