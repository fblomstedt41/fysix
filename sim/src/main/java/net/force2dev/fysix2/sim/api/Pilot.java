package net.force2dev.fysix2.sim.api;

import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.format.api.MissionDef;
import net.force2dev.fysix2.format.api.ShipDef;

/**
 * One player slot of a match: the ship class flown with its equipment and ammunition, the team, and
 * the lives to start with.
 *
 * @param ship the ship class (FX_R03.01)
 * @param team the team; in a match where everyone plays for themselves each slot has its own
 * @param lives the lives the slot starts with, at least 1; may differ between slots as a handicap
 *     (FX_R09.04)
 * @param ability what the ability button does: a piece of equipment the class can carry, or none.
 *     It weighs what the class's file says (FX_R03.06)
 * @param rounds the rounds of ammunition carried, one number per weapon mount of the class, from 0
 *     to its magazine. Each round weighs what its shot weighs (FX_R03.06); a ship comes back with
 *     this load, and an equipment pad fills it up to it (FX_R03.07)
 */
public record Pilot(ShipDef ship, int team, int lives, Ability ability, List<Integer> rounds) {

  /** Rejects what no match can have. */
  public Pilot {
    if (ship == null || ability == null || rounds == null) {
      throw new IllegalArgumentException(
          "a pilot needs a ship class, an ability, maybe NONE, and its rounds");
    }
    if (team < 0) {
      throw new IllegalArgumentException("team must not be negative: " + team);
    }
    if (lives < 1) {
      throw new IllegalArgumentException("lives must be at least 1: " + lives);
    }
    if (ability != Ability.NONE && !ship.equipment().containsKey(ability.item())) {
      throw new IllegalArgumentException(
          "the class " + ship.id() + " cannot carry the " + ability.item());
    }
    rounds = List.copyOf(rounds);
    if (rounds.size() != ship.weapons().size()) {
      throw new IllegalArgumentException(
          "one number of rounds per weapon mount: " + ship.weapons().size());
    }
    for (int w = 0; w < rounds.size(); w++) {
      int most = ship.magazine(ship.weapons().get(w));
      if (rounds.get(w) < 0 || rounds.get(w) > most) {
        throw new IllegalArgumentException(
            ship.weapons().get(w) + ": " + rounds.get(w) + " rounds, but 0 to " + most + " fit");
      }
    }
  }

  /**
   * A pilot with the class's full magazines.
   *
   * @param ship the ship class
   * @param team the team
   * @param lives the lives to start with
   * @param ability what the ability button does
   */
  public Pilot(ShipDef ship, int team, int lives, Ability ability) {
    this(ship, team, lives, ability, fullLoad(ship));
  }

  /**
   * A pilot without an ability, with the class's full magazines.
   *
   * @param ship the ship class
   * @param team the team
   * @param lives the lives to start with
   */
  public Pilot(ShipDef ship, int team, int lives) {
    this(ship, team, lives, Ability.NONE);
  }

  /**
   * The pilot a mission starts its player with (FX_R10.01): the class, the equipment, the rounds
   * and the lives the mission gives, with full magazines when it gives no rounds.
   *
   * @param mission the mission
   * @param ship the ship class the mission names
   * @param team the player's team
   * @return the pilot
   * @throws IllegalArgumentException when the class is not the one the mission names, or cannot
   *     carry what the mission gives it
   */
  public static Pilot forMission(MissionDef mission, ShipDef ship, int team) {
    MissionDef.Start start = mission.start();
    if (!ship.id().equals(start.ship())) {
      throw new IllegalArgumentException(
          "the mission starts the player in '" + start.ship() + "', not '" + ship.id() + "'");
    }
    Ability ability = Ability.NONE;
    for (Ability each : Ability.values()) {
      if (each.item().equals(start.ability())) {
        ability = each;
      }
    }
    return start.rounds().isEmpty()
        ? new Pilot(ship, team, start.lives(), ability)
        : new Pilot(ship, team, start.lives(), ability, start.rounds());
  }

  /**
   * The most rounds a class carries, one number per weapon mount.
   *
   * @param ship the ship class
   * @return its full magazines
   */
  public static List<Integer> fullLoad(ShipDef ship) {
    List<Integer> rounds = new ArrayList<>();
    for (String weapon : ship.weapons()) {
      rounds.add(ship.magazine(weapon));
    }
    return rounds;
  }
}
