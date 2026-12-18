package net.force2dev.fysix2.sim.api;

import java.util.List;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.MissionDef;
import net.force2dev.fysix2.format.api.RuleSet;
import net.force2dev.fysix2.format.api.ShipDef;
import net.force2dev.fysix2.format.api.TuningSet;
import net.force2dev.fysix2.format.api.WeaponDef;

/**
 * Everything a match starts from. The same setup and the same input always give the same course
 * (FX_R18.09).
 *
 * @param level the level
 * @param tuning the tuning values
 * @param rules the rule set (FX_R09.10); under one that names one weapon, the match arms each pilot
 *     by it ({@link Pilot#armedBy}), and the weapon must be among {@code weapons}
 * @param weapons the weapons the ship classes may carry, by id
 * @param pilots one per player slot, in slot order; slot i starts at the level's start point i, but
 *     in a match of two teams, 0 and 1, each ship starts at a start point of its team, in slot
 *     order (FX_R07.03.16, docs/adr/0081)
 * @param seed the seed of everything random in the match
 * @param mode how the match is played and won: {@link #DUEL}, {@link #RACE}, {@link #RACE_FIRST},
 *     {@link #WAVES}, {@link #MISSION}, or one of the team modes {@link #BATTLE}, {@link #FLAG},
 *     {@link #COLLECT}, {@link #BALL} and {@link #HOLD}; the level must name it among its modes, a
 *     race of either kind as {@code race} (FX_R09.02)
 * @param ships the ship classes the level's computer ships may fly, by their ids (FX_R12.06); a
 *     match on a level whose computer ships fly a class not among them is refused
 * @param mission the mission played, for the mode {@link #MISSION}; null for any other mode
 *     (FX_R09.01.03, docs/adr/0067)
 * @param difficulty the level of difficulty the mission is played at, one of {@link
 *     MissionDef#DIFFICULTIES}, which the mission's conditions can ask for (FX_R10.04.19)
 * @param scoreLimit in a team mode, the points that win the match at once, first to them; 0 for
 *     none, when the most points win when the time is out (FX_R09.01.05). Not negative, and 0 for
 *     any other mode (docs/adr/0081)
 * @param crews the players aboard the level's mother ships, at most one crew to a ship (FX_R03.13,
 *     docs/adr/0117); empty for a match where none is
 */
public record MatchSetup(
    LevelDef level,
    TuningSet tuning,
    RuleSet rules,
    List<WeaponDef> weapons,
    List<Pilot> pilots,
    long seed,
    String mode,
    List<ShipDef> ships,
    MissionDef mission,
    String difficulty,
    int scoreLimit,
    List<Crew> crews) {

  /** The last ship or team in play wins (FX_R09.01.01). */
  public static final String DUEL = "duel";

  /** The gates are passed in order on time (FX_R09.01.02). */
  public static final String RACE = "race";

  /**
   * The gates are passed in order, and the race ends when the first ship has passed the last: first
   * to the finish (FX_R09.01.02). It is played on the levels made for races.
   */
  public static final String RACE_FIRST = "race-first";

  /**
   * The players together against harder and harder attacks of computer ships, wave by wave
   * (FX_R09.01.04). The players fly for one team, which the caller gives each of them; they win
   * when the last wave is beaten, or when the time is up with one of them still in the match, and
   * lose when none of them is left.
   */
  public static final String WAVES = "waves";

  /**
   * One to four players together fulfil a mission's goals (FX_R09.01.03, FX_R09.12, chapter 10):
   * the match is won when every required goal is reached, and lost when one fails or no player has
   * a life left (FX_R10.03). A goal or trigger of "the player" is the players' together, met by any
   * of them (docs/adr/0086). The level must be made for missions; the mission names it.
   */
  public static final String MISSION = "mission";

  /**
   * The most players a mission is flown by together (FX_R09.12, docs/adr/0086); its level must have
   * a start point for each.
   */
  public static final int MOST_MISSION_PLAYERS = 4;

  /**
   * Strid (FX_R09.01.05): 2 to 16 ships, each alone or in teams. A team scores a point for each
   * ship of another team its ships destroy; the most points win when the time is out, or the first
   * to the limit of points.
   */
  public static final String BATTLE = LevelDef.MODE_BATTLE;

  /**
   * Erövra flaggan (FX_R09.01.06, FX_R09.07): two teams. A team scores when one of its ships brings
   * the other team's flag into its base while its own flag stands at home (docs/adr/0081).
   */
  public static final String FLAG = LevelDef.MODE_FLAG;

  /**
   * Samlarkamp (FX_R09.01.07): 2 to 8 ships, alone or in teams. A point for each crystal brought
   * into a base of the team, or of every team; a carrier is heavier by what it carries.
   */
  public static final String COLLECT = LevelDef.MODE_COLLECT;

  /**
   * Boll (FX_R09.01.08): two teams. The heavy ball, pulled on the tether, scores for the other team
   * when it comes into a team's goal.
   */
  public static final String BALL = LevelDef.MODE_BALL;

  /**
   * Håll zonen (FX_R09.01.09): 2 to 8 ships, alone or in teams. A team scores a point for each
   * second it alone has ships in a zone to hold.
   */
  public static final String HOLD = LevelDef.MODE_HOLD;

  /** Copies the lists, and refuses a mode the game does not know and a limit below 0. */
  public MatchSetup {
    weapons = List.copyOf(weapons);
    pilots = List.copyOf(pilots);
    ships = List.copyOf(ships);
    crews = List.copyOf(crews);
    if (!DUEL.equals(mode)
        && !RACE.equals(mode)
        && !RACE_FIRST.equals(mode)
        && !WAVES.equals(mode)
        && !MISSION.equals(mode)
        && !LevelDef.TEAM_MODES.contains(mode)) {
      throw new IllegalArgumentException("unknown mode: " + mode);
    }
    if (scoreLimit < 0) {
      throw new IllegalArgumentException("the limit of points must not be negative: " + scoreLimit);
    }
  }

  /**
   * A match where no player is aboard a mother ship, as every match before W9b.
   *
   * @param level the level
   * @param tuning the tuning values
   * @param rules the rule set
   * @param weapons the weapons
   * @param pilots one per player slot
   * @param seed the seed
   * @param mode how the match is played and won
   * @param ships the ship classes the level's computer ships may fly
   * @param mission the mission played, or null
   * @param difficulty the level of difficulty
   * @param scoreLimit the points that win a team mode at once, or 0
   */
  public MatchSetup(
      LevelDef level,
      TuningSet tuning,
      RuleSet rules,
      List<WeaponDef> weapons,
      List<Pilot> pilots,
      long seed,
      String mode,
      List<ShipDef> ships,
      MissionDef mission,
      String difficulty,
      int scoreLimit) {
    this(
        level,
        tuning,
        rules,
        weapons,
        pilots,
        seed,
        mode,
        ships,
        mission,
        difficulty,
        scoreLimit,
        List.of());
  }

  /**
   * The same match with players aboard the level's mother ships (FX_R03.13).
   *
   * @param crews the crews, at most one to a mother ship
   * @return the setup
   */
  public MatchSetup withCrews(List<Crew> crews) {
    return new MatchSetup(
        level,
        tuning,
        rules,
        weapons,
        pilots,
        seed,
        mode,
        ships,
        mission,
        difficulty,
        scoreLimit,
        crews);
  }

  /**
   * A match with no limit of points, as every match before the team modes.
   *
   * @param level the level
   * @param tuning the tuning values
   * @param rules the rule set
   * @param weapons the weapons
   * @param pilots one per player slot
   * @param seed the seed
   * @param mode how the match is played and won
   * @param ships the ship classes the level's computer ships may fly
   * @param mission the mission played, or null
   * @param difficulty the level of difficulty
   */
  public MatchSetup(
      LevelDef level,
      TuningSet tuning,
      RuleSet rules,
      List<WeaponDef> weapons,
      List<Pilot> pilots,
      long seed,
      String mode,
      List<ShipDef> ships,
      MissionDef mission,
      String difficulty) {
    this(level, tuning, rules, weapons, pilots, seed, mode, ships, mission, difficulty, 0);
  }

  /**
   * Tells whether the match is of one of the team modes of W8, played for points (docs/adr/0081).
   *
   * @return true for {@link #BATTLE}, {@link #FLAG}, {@link #COLLECT}, {@link #BALL} and {@link
   *     #HOLD}
   */
  public boolean teamMode() {
    return LevelDef.TEAM_MODES.contains(mode);
  }

  /**
   * A match that is no mission, on a level whose computer ships fly some of the given classes.
   *
   * @param level the level
   * @param tuning the tuning values
   * @param rules the rule set
   * @param weapons the weapons
   * @param pilots one per player slot
   * @param seed the seed
   * @param mode how the match is played and won
   * @param ships the ship classes the level's computer ships may fly
   */
  public MatchSetup(
      LevelDef level,
      TuningSet tuning,
      RuleSet rules,
      List<WeaponDef> weapons,
      List<Pilot> pilots,
      long seed,
      String mode,
      List<ShipDef> ships) {
    this(level, tuning, rules, weapons, pilots, seed, mode, ships, null, MissionDef.MEDIUM);
  }

  /**
   * A mission (FX_R09.01.03) for one player, played at a level of difficulty; see {@link
   * #mission(LevelDef, TuningSet, RuleSet, List, List, long, List, MissionDef, String)} for two to
   * four.
   *
   * @param level the mission's level
   * @param tuning the tuning values
   * @param rules the rule set
   * @param weapons the weapons
   * @param pilot the player, flying what the mission starts it with
   * @param seed the seed
   * @param ships the ship classes the level's computer ships may fly
   * @param mission the mission
   * @param difficulty the level of difficulty, one of {@link MissionDef#DIFFICULTIES}
   * @return the setup
   */
  public static MatchSetup mission(
      LevelDef level,
      TuningSet tuning,
      RuleSet rules,
      List<WeaponDef> weapons,
      Pilot pilot,
      long seed,
      List<ShipDef> ships,
      MissionDef mission,
      String difficulty) {
    return new MatchSetup(
        level, tuning, rules, weapons, List.of(pilot), seed, MISSION, ships, mission, difficulty);
  }

  /**
   * A mission (FX_R09.01.03) for one to four players together (FX_R09.12, docs/adr/0086), played at
   * a level of difficulty. The players' slots come first, each at its start point; they fly on one
   * team, the first player's, each with what the mission starts the players with.
   *
   * @param level the mission's level
   * @param tuning the tuning values
   * @param rules the rule set
   * @param weapons the weapons
   * @param pilots the players, in slot order
   * @param seed the seed
   * @param ships the ship classes the level's computer ships may fly
   * @param mission the mission
   * @param difficulty the level of difficulty, one of {@link MissionDef#DIFFICULTIES}
   * @return the setup
   */
  public static MatchSetup mission(
      LevelDef level,
      TuningSet tuning,
      RuleSet rules,
      List<WeaponDef> weapons,
      List<Pilot> pilots,
      long seed,
      List<ShipDef> ships,
      MissionDef mission,
      String difficulty) {
    return new MatchSetup(
        level, tuning, rules, weapons, pilots, seed, MISSION, ships, mission, difficulty);
  }

  /**
   * Tells whether the match is of the mode Mission.
   *
   * @return true for {@link #MISSION}
   */
  public boolean isMission() {
    return MISSION.equals(mode);
  }

  /**
   * A match whose level has no computer ships, or none that fly: no ship classes for them.
   *
   * @param level the level
   * @param tuning the tuning values
   * @param rules the rule set
   * @param weapons the weapons
   * @param pilots one per player slot
   * @param seed the seed
   * @param mode how the match is played and won
   */
  public MatchSetup(
      LevelDef level,
      TuningSet tuning,
      RuleSet rules,
      List<WeaponDef> weapons,
      List<Pilot> pilots,
      long seed,
      String mode) {
    this(level, tuning, rules, weapons, pilots, seed, mode, List.of());
  }

  /**
   * Tells whether the match is of the mode Waves.
   *
   * @return true for {@link #WAVES}
   */
  public boolean waves() {
    return WAVES.equals(mode);
  }

  /**
   * The mode a level must name for a match of a mode: a race of either kind needs a level made for
   * races.
   *
   * @param mode the mode of the match
   * @return the mode as levels name it
   */
  public static String levelMode(String mode) {
    return RACE_FIRST.equals(mode) ? RACE : mode;
  }

  /**
   * Tells whether a mode is a race of either kind.
   *
   * @return true for {@link #RACE} and {@link #RACE_FIRST}
   */
  public boolean race() {
    return RACE.equals(mode) || RACE_FIRST.equals(mode);
  }

  /**
   * A duel.
   *
   * @param level the level
   * @param tuning the tuning values
   * @param rules the rule set
   * @param weapons the weapons
   * @param pilots one per player slot
   * @param seed the seed
   */
  public MatchSetup(
      LevelDef level,
      TuningSet tuning,
      RuleSet rules,
      List<WeaponDef> weapons,
      List<Pilot> pilots,
      long seed) {
    this(level, tuning, rules, weapons, pilots, seed, DUEL);
  }
}
