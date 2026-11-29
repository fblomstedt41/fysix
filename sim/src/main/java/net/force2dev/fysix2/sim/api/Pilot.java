package net.force2dev.fysix2.sim.api;

import net.force2dev.fysix2.format.api.ShipDef;

/**
 * One player slot of a match: the ship class flown with its equipment, the team, and the lives to
 * start with.
 *
 * @param ship the ship class (FX_R03.01)
 * @param team the team; in a match where everyone plays for themselves each slot has its own
 * @param lives the lives the slot starts with, at least 1; may differ between slots as a handicap
 *     (FX_R09.04)
 * @param ability what the ability button does
 */
public record Pilot(ShipDef ship, int team, int lives, Ability ability) {

  /** Rejects what no match can have. */
  public Pilot {
    if (ship == null || ability == null) {
      throw new IllegalArgumentException("a pilot needs a ship class and an ability, maybe NONE");
    }
    if (team < 0) {
      throw new IllegalArgumentException("team must not be negative: " + team);
    }
    if (lives < 1) {
      throw new IllegalArgumentException("lives must be at least 1: " + lives);
    }
  }

  /**
   * A pilot without an ability.
   *
   * @param ship the ship class
   * @param team the team
   * @param lives the lives to start with
   */
  public Pilot(ShipDef ship, int team, int lives) {
    this(ship, team, lives, Ability.NONE);
  }
}
