package net.force2dev.fysix2.clientcore.internal;

import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.List;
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
 * and the checksums of the level and of the data the duel was played with (FX_R18.23). Every slot
 * flies the fighter with the game's weapons, on its own team, or in the mode Waves all on one. A
 * bot's controls are recorded like a person's, and so are those of the computer's ships in the
 * slots after the players', so a recording plays back without the bots.
 */
public final class DuelRecording {

  /** The files besides the level and the rule set that decide what happens in a duel. */
  private static final List<String> DATA =
      List.of(
          "data/tuning.json",
          "data/ships/fighter.json",
          "data/ships/enemy-drone.json",
          "data/ships/enemy-fighter.json",
          "data/ships/enemy-bomber.json",
          "data/ships/enemy-minelayer.json",
          "data/weapons/cannon.json",
          "data/weapons/bomb.json",
          "data/weapons/mine.json",
          "data/weapons/shrapnel.json");

  /** In a recording's setup line: a person flew the slot. */
  static final String PERSON = "person";

  /** In a recording's setup line: the racing bot flew the slot. */
  static final String RACER = "racer";

  private DuelRecording() {}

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
    ByteArrayOutputStream all = new ByteArrayOutputStream();
    for (String path : DATA) {
      all.writeBytes(data.file(path));
    }
    all.writeBytes(data.file(rules));
    StringBuilder setup =
        new StringBuilder(mode).append(' ').append(level).append(' ').append(rules);
    for (int slot = 0; slot < pilots.size(); slot++) {
      Pilot pilot = pilots.get(slot);
      setup.append(' ').append(pilot.lives()).append(':').append(pilot.ability().name());
      // The rounds carried, one number per mount (docs/adr/0060).
      setup.append(':');
      for (int m = 0; m < pilot.rounds().size(); m++) {
        setup.append(m == 0 ? "" : ",").append(pilot.rounds().get(m));
      }
      // Who flew it: a person, a bot's level or the racing bot (docs/adr/0063).
      setup.append(':').append(flown.get(slot));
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
   * Plays a recorded duel back with the game's files.
   *
   * @param data the game's files
   * @param build this program's version
   * @param replay the recording
   * @return the state the duel ended in, which the playback has checked against the recording's
   * @throws ReplayException when the recording is not a duel of this game, was made with another
   *     program version, level or data, or does not lead to the state it recorded
   */
  public static long play(GameData data, String build, Replay replay) {
    String[] words = replay.header().setup().split(" ", -1);
    if (words.length < 4
        || !List.of(MatchSetup.DUEL, MatchSetup.RACE, MatchSetup.RACE_FIRST, MatchSetup.WAVES)
            .contains(words[0])) {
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
        // A recording from before the rounds were recorded flew with full magazines.
        List<Integer> rounds = Pilot.fullLoad(data.fighter);
        if (pilot.length > 2) {
          rounds = new ArrayList<>();
          for (String number : pilot[2].split(",", -1)) {
            rounds.add(Integer.parseInt(number));
          }
        }
        pilots.add(
            new Pilot(
                data.fighter,
                MatchSetup.WAVES.equals(words[0]) ? 0 : slot,
                Integer.parseInt(pilot[0]),
                Ability.valueOf(pilot[1]),
                rounds));
        // A recording from before W6 does not say who flew; what flew is in the controls.
        flown.add(pilot.length > 3 ? pilot[3] : "");
      }
    } catch (IllegalArgumentException | IndexOutOfBoundsException e) {
      throw new ReplayException("the recording's setup is damaged: " + replay.header().setup());
    }
    Simulation simulation =
        Simulations.create(
            new MatchSetup(
                data.levels.get(level),
                data.tuning,
                data.rules.get(rules),
                data.weapons(),
                pilots,
                replay.header().seed(),
                words[0],
                data.enemyShips));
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
