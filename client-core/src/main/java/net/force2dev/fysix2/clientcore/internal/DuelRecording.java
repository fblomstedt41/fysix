package net.force2dev.fysix2.clientcore.internal;

import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.format.api.Formats;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.MissionDef;
import net.force2dev.fysix2.format.api.RuleSet;
import net.force2dev.fysix2.format.api.ShipDef;
import net.force2dev.fysix2.session.api.Playback;
import net.force2dev.fysix2.session.api.Replay;
import net.force2dev.fysix2.session.api.ReplayException;
import net.force2dev.fysix2.session.api.ReplayHeader;
import net.force2dev.fysix2.sim.api.Ability;
import net.force2dev.fysix2.sim.api.MatchSetup;
import net.force2dev.fysix2.sim.api.Pilot;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.sim.api.Simulations;

/**
 * How a duel is recorded and played back (FX_R18.09): the recording's header names the level, the
 * rule set and each slot's lives, ability, rounds and who flew it, and carries the program version
 * and the checksums of the level and of the data the duel was played with (FX_R18.23), the player's
 * own classes it was flown in included (FX_R11.20). Each slot flies its class with the game's
 * weapons, on its own team, or in the mode Waves all on one. A bot's controls are recorded like a
 * person's, and so are those of the computer's ships in the slots after the players', so a
 * recording plays back without the bots. A mission is recorded too, its setup line naming the
 * mission, the rule set and the level of difficulty (docs/adr/0070).
 */
public final class DuelRecording {

  /** The files besides the level and the rule set that decide what happens in a duel. */
  private static final List<String> DATA =
      List.of(
          "data/tuning.json",
          "data/ships/fighter.json",
          "data/ships/scout.json",
          "data/ships/bomber.json",
          "data/ships/defender.json",
          "data/ships/enemy-drone.json",
          "data/ships/enemy-fighter.json",
          "data/ships/enemy-bomber.json",
          "data/ships/enemy-minelayer.json",
          "data/ships/enemy-carrier.json",
          "data/weapons/cannon.json",
          "data/weapons/bomb.json",
          "data/weapons/mine.json",
          "data/weapons/shrapnel.json",
          "data/weapons/spreader.json",
          "data/weapons/rocket.json",
          "data/weapons/missile.json",
          "data/weapons/laser.json");

  /** In a recording's setup line: a person flew the slot. */
  static final String PERSON = "person";

  /** In a recording's setup line: the racing bot flew the slot. */
  static final String RACER = "racer";

  private DuelRecording() {}

  /**
   * The words of a recording's setup line: the mode, the path of the level or mission played, the
   * rule set's path, and what follows. The words stand a space apart, and the path may hold spaces
   * of its own, as a file placed by hand may: it is all that stands between the mode and the rule
   * set, which is one of the game's own paths ({@link GameData#RULE_SETS}). So what is recorded is
   * what is played back (docs/adr/0078).
   *
   * @param setup the setup line
   * @return its words, the path whole as the second; a line that names no rule set of the game's
   *     split at its spaces, for the playback to refuse
   */
  static List<String> words(String setup) {
    List<String> split = List.of(setup.split(" ", -1));
    for (int rules = 2; rules < split.size(); rules++) {
      if (GameData.RULE_SETS.contains(split.get(rules))) {
        List<String> words = new ArrayList<>();
        words.add(split.get(0));
        words.add(String.join(" ", split.subList(1, rules)));
        words.addAll(split.subList(rules, split.size()));
        return words;
      }
    }
    return split;
  }

  /**
   * The header of a duel's recording.
   *
   * @param data the game's files
   * @param build the program version
   * @param level the level's path
   * @param rules the rule set's path
   * @param pilots the slots
   * @param flown who flew each slot: a person, a bot's level, or the racing bot
   * @param seed the simulation's seed
   * @param mode the match's mode: a duel, a race or the waves
   * @param slots how many slots the match has: the players' and the computer's ships'
   * @return the header
   */
  static ReplayHeader header(
      GameData data,
      String build,
      String level,
      String rules,
      List<Pilot> pilots,
      List<String> flown,
      long seed,
      String mode,
      int slots) {
    ByteArrayOutputStream all = data(data, rules);
    ownClasses(data, pilots, all);
    StringBuilder setup =
        new StringBuilder(mode).append(' ').append(level).append(' ').append(rules);
    for (int slot = 0; slot < pilots.size(); slot++) {
      setup.append(' ').append(slot(pilots.get(slot), flown.get(slot), true, mode.contains("/")));
    }
    return new ReplayHeader(
        build,
        Replay.checksum(data.file(level)),
        Replay.checksum(all.toByteArray()),
        slots,
        seed,
        setup.toString());
  }

  /**
   * The header of a mission's recording (docs/adr/0070): its setup line names the mission's file,
   * the rule set, the level of difficulty and each player's slot, as W7 froze it for one and with a
   * slot word more for each player after the first (FX_R09.12, docs/adr/0086); the level's checksum
   * is the mission's level's, and the data's take in the mission's file too, since the mission
   * decides what happens.
   *
   * @param data the game's files
   * @param build the program version
   * @param mission the mission's file
   * @param rules the rule set's path
   * @param difficulty the level of difficulty played
   * @param pilots the players' slots, one to four
   * @param flown who flew each
   * @param seed the simulation's seed
   * @param slots how many slots the match has: the players' and the computer's ships'
   * @return the header
   */
  static ReplayHeader missionHeader(
      GameData data,
      String build,
      String mission,
      String rules,
      String difficulty,
      List<Pilot> pilots,
      List<String> flown,
      long seed,
      int slots) {
    ByteArrayOutputStream all = data(data, rules);
    all.writeBytes(data.file(mission));
    String level = data.missions.get(data.missionPaths.indexOf(mission)).level();
    StringBuilder setup =
        new StringBuilder(String.join(" ", MatchSetup.MISSION, mission, rules, difficulty));
    for (int slot = 0; slot < pilots.size(); slot++) {
      setup.append(' ').append(slot(pilots.get(slot), flown.get(slot), false, false));
    }
    return new ReplayHeader(
        build,
        Replay.checksum(data.file(level)),
        Replay.checksum(all.toByteArray()),
        slots,
        seed,
        setup.toString());
  }

  /** The files that decide a match besides its level: the data and the rule set. */
  private static ByteArrayOutputStream data(GameData data, String rules) {
    ByteArrayOutputStream all = new ByteArrayOutputStream();
    for (String path : DATA) {
      all.writeBytes(data.file(path));
    }
    all.writeBytes(data.file(rules));
    return all;
  }

  /**
   * Adds to the data the player's own classes the slots fly (FX_R11.20, FX_R18.23), each once in
   * the order the slots name them, in its written form: an own class decides the match as the
   * game's do, so a recording played back after it changed is refused by its data checksum. A match
   * flown in the game's classes alone has the data checksum it had before own classes were.
   */
  private static void ownClasses(GameData data, List<Pilot> pilots, ByteArrayOutputStream all) {
    List<String> added = new ArrayList<>();
    for (Pilot pilot : pilots) {
      ShipDef ship = pilot.ship();
      if (classIndex(data, ship.id()) >= GameData.CLASSES.size() && !added.contains(ship.id())) {
        added.add(ship.id());
        Formats.writeShip(ship, all);
      }
    }
  }

  /**
   * The mode's word of a team mode's recording (docs/adr/0081): the mode, its limit of points and
   * its length in seconds, a slash apart, since the match is played with them.
   */
  static String teamMode(String mode, int limit, double seconds) {
    return mode + "/" + limit + "/" + (long) seconds;
  }

  /**
   * A slot in the setup line: lives, equipment, the rounds carried, who flew it, since W8 in a
   * match the class it flew (docs/adr/0080), and after it in a team mode its team (docs/adr/0081,
   * 0083). A mission's player flies the fighter: its line is as W7 froze it (docs/adr/0079).
   */
  private static String slot(Pilot pilot, String flown, boolean withClass, boolean team) {
    StringBuilder slot =
        new StringBuilder().append(pilot.lives()).append(':').append(pilot.ability().name());
    // The rounds carried, one number per mount (docs/adr/0060).
    slot.append(':');
    for (int m = 0; m < pilot.rounds().size(); m++) {
      slot.append(m == 0 ? "" : ",").append(pilot.rounds().get(m));
    }
    // Who flew it: a person, a bot's level or the racing bot (docs/adr/0063).
    slot.append(':').append(flown);
    if (withClass) {
      // The class it flew (docs/adr/0080).
      slot.append(':').append(pilot.ship().id());
    }
    // Its team, which a team mode chooses (docs/adr/0081): after the class (docs/adr/0083).
    return team ? slot.append(':').append(pilot.team()).toString() : slot.toString();
  }

  /** The place of a class among the game's by its id, or -1. */
  private static int classIndex(GameData data, String id) {
    for (int c = 0; c < data.classes.size(); c++) {
      if (data.classes.get(c).id().equals(id)) {
        return c;
      }
    }
    return -1;
  }

  /**
   * Plays a recorded mission back: its mission, rule set and level of difficulty from the setup
   * line, and a player for each slot word, one to four, each flying what the mission starts the
   * players with (FX_R09.12).
   */
  private static long playMission(GameData data, String build, Replay replay, String[] words) {
    int players = words.length - 4;
    if (players > MatchSetup.MOST_MISSION_PLAYERS) {
      throw new ReplayException(
          "a mission is flown by one to four players; the recording names " + players);
    }
    int mission = players >= 1 ? data.missionPaths.indexOf(words[1]) : -1;
    int rules = players >= 1 ? GameData.RULE_SETS.indexOf(words[2]) : -1;
    if (mission < 0 || rules < 0) {
      throw new ReplayException(
          "the mission was played under rules or in a mission this game lacks");
    }
    String difficulty = words[3];
    if (!MissionDef.DIFFICULTIES.contains(difficulty)) {
      throw new ReplayException("the recording's setup is damaged: " + replay.header().setup());
    }
    MissionDef def = data.missions.get(mission);
    List<Pilot> pilots = new ArrayList<>();
    List<String> flown = new ArrayList<>();
    for (int p = 0; p < players; p++) {
      pilots.add(Pilot.forMission(def, data.fighter, 0));
      String[] slot = words[4 + p].split(":", -1);
      flown.add(slot[slot.length - 1]);
    }
    MatchSetup setup =
        MatchSetup.mission(
            data.missionLevels.get(mission),
            data.tuning,
            data.rules.get(rules),
            data.weapons(),
            pilots,
            replay.header().seed(),
            data.enemyShips,
            def,
            difficulty);
    // More players than the mission's level takes: a recording this game cannot have made.
    List<String> problems = Simulations.check(setup);
    if (!problems.isEmpty()) {
      throw new ReplayException("the recorded mission cannot be played: " + problems);
    }
    Simulation simulation = Simulations.create(setup);
    ReplayHeader current =
        missionHeader(
            data,
            build,
            words[1],
            words[2],
            difficulty,
            pilots,
            flown,
            replay.header().seed(),
            simulation.view().shipCount());
    Playback.run(replay, current, simulation, event -> {});
    return simulation.stateHash();
  }

  /**
   * Plays a recorded duel, race, waves or mission back with the game's files.
   *
   * @param data the game's files
   * @param build this program's version
   * @param replay the recording
   * @return the state the duel ended in, which the playback has checked against the recording's
   * @throws ReplayException when the recording is not a duel of this game, was made with another
   *     program version, level or data, or does not lead to the state it recorded
   */
  public static long play(GameData data, String build, Replay replay) {
    String[] words = words(replay.header().setup()).toArray(new String[0]);
    if (MatchSetup.MISSION.equals(words[0])) {
      return playMission(data, build, replay, words);
    }
    // A team mode's word is the mode, its limit of points and its length (docs/adr/0081); any
    // other mode's is the mode alone (docs/adr/0088).
    String[] team = words[0].split("/", -1);
    String mode = team[0];
    if (words.length < 4
        || !((List.of(MatchSetup.DUEL, MatchSetup.RACE, MatchSetup.RACE_FIRST, MatchSetup.WAVES)
                    .contains(mode)
                && team.length == 1)
            || (LevelDef.TEAM_MODES.contains(mode) && team.length == 3))) {
      throw new ReplayException("the recording is not of a match: " + replay.header().setup());
    }
    int level = data.levelPaths.indexOf(words[1]);
    int rules = GameData.RULE_SETS.indexOf(words[2]);
    if (level < 0 || rules < 0) {
      throw new ReplayException("the duel was played on a level or under rules this game lacks");
    }
    List<Pilot> pilots = new ArrayList<>();
    List<String> flown = new ArrayList<>();
    try {
      for (int slot = 0; slot + 3 < words.length; slot++) {
        String[] pilot = words[slot + 3].split(":", -1);
        // A recording from before W8 does not name the class: every slot flew the fighter.
        ShipDef ship = data.fighter;
        if (pilot.length > 4) {
          int c = classIndex(data, pilot[4]);
          if (c < 0) {
            throw new ReplayException("the recording names a ship class this game lacks");
          }
          ship = data.classes.get(c);
        }
        // A recording from before the rounds were recorded flew with full magazines.
        List<Integer> rounds = Pilot.fullLoad(ship);
        if (pilot.length > 2) {
          rounds = new ArrayList<>();
          for (String number : pilot[2].split(",", -1)) {
            rounds.add(Integer.parseInt(number));
          }
        }
        pilots.add(
            new Pilot(
                ship,
                // A team mode's slot names its team after its class (docs/adr/0083).
                team.length == 3 && pilot.length > 5
                    ? Integer.parseInt(pilot[5])
                    : MatchSetup.WAVES.equals(mode) ? 0 : slot,
                Integer.parseInt(pilot[0]),
                Ability.valueOf(pilot[1]),
                rounds));
        // A recording from before W6 does not say who flew; what flew is in the controls.
        flown.add(pilot.length > 3 ? pilot[3] : "");
      }
    } catch (IllegalArgumentException | IndexOutOfBoundsException e) {
      throw new ReplayException("the recording's setup is damaged: " + replay.header().setup());
    }
    int limit;
    RuleSet played;
    try {
      limit = team.length == 3 ? Integer.parseInt(team[1]) : 0;
      played =
          team.length == 3
              ? GameMatch.timed(data.rules.get(rules), (double) Long.parseLong(team[2]))
              : data.rules.get(rules);
    } catch (IllegalArgumentException e) {
      throw new ReplayException("the recording's setup is damaged: " + replay.header().setup());
    }
    MatchSetup setup =
        new MatchSetup(
                data.levels.get(level),
                data.tuning,
                played,
                data.weapons(),
                pilots,
                replay.header().seed(),
                mode,
                data.enemyShips,
                null,
                net.force2dev.fysix2.format.api.MissionDef.MEDIUM,
                limit)
            // The crews its seats give, as the game gave them: a recording does not name them, but
            // its header holds all they are worked out from (FX_R03.13, docs/adr/0117).
            .withCrews(Crews.of(data.levels.get(level), pilots, flown, mode));
    // A line this game cannot have written, such as a team the mode does not have: refused as a
    // damaged recording, as a mission's is (docs/adr/0088).
    List<String> problems = Simulations.check(setup);
    if (!problems.isEmpty()) {
      throw new ReplayException(
          "the recording's setup is damaged: " + replay.header().setup() + ": " + problems);
    }
    Simulation simulation = Simulations.create(setup);
    ReplayHeader current =
        header(
            data,
            build,
            words[1],
            words[2],
            pilots,
            flown,
            replay.header().seed(),
            words[0],
            simulation.view().shipCount());
    Playback.run(replay, current, simulation, event -> {});
    return simulation.stateHash();
  }
}
