package net.force2dev.fysix2.clientcore.internal;

import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.ai.api.Bots;
import net.force2dev.fysix2.clientcore.api.GamePane;
import net.force2dev.fysix2.clientcore.api.InputMapper;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.MissionDef;
import net.force2dev.fysix2.format.api.ProfilesDef;
import net.force2dev.fysix2.format.api.RuleSet;
import net.force2dev.fysix2.format.api.SettingsDef;
import net.force2dev.fysix2.session.api.BotInput;
import net.force2dev.fysix2.session.api.InputSource;
import net.force2dev.fysix2.session.api.Match;
import net.force2dev.fysix2.session.api.MatchStats;
import net.force2dev.fysix2.session.api.Recorder;
import net.force2dev.fysix2.session.api.Replay;
import net.force2dev.fysix2.sim.api.MatchSetup;
import net.force2dev.fysix2.sim.api.Pilot;
import net.force2dev.fysix2.sim.api.SimEvent;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.sim.api.Simulations;
import net.force2dev.fysix2.sim.api.WorldView;

/**
 * A match being played: the match, its statistics, and who flies each ship. The players' slots come
 * first; the computer's ships, when the level has any, fly in the slots after them (FX_R12.06).
 */
public final class GameMatch {

  /** How long the end of a match is shown before the results, in seconds. */
  static final double END_SECONDS = 2.0;

  final Match match;
  final MatchStats stats;
  final LevelDef level;
  final RuleSet rules;

  /** The level's file, which names it in the best times. */
  final String levelPath;

  /** The mode played. */
  final String mode;

  /** The mission played, in the mode Mission (FX_R09.01.03); null for any other mode. */
  final MissionDef mission;

  /** The mission's file, which names it in the progress (FX_R10.11); empty for no mission. */
  final String missionPath;

  /** The player, 0 to 3, who flies each slot. */
  final List<Integer> players;

  /** Whether a bot flies each slot. */
  final List<Boolean> bots = new ArrayList<>();

  final List<SimEvent> events = new ArrayList<>();
  final GameView picture;
  private final InputMapper input;

  /**
   * Records every step of the match (FX_R18.09), a mission's too (docs/adr/0070); null for a test
   * play from the editor.
   */
  private final Recorder recorder;

  private double overFor;

  GameMatch(
      GameData data,
      DuelSetup setup,
      InputMapper input,
      SettingsDef settings,
      String build,
      Texts texts,
      List<ProfilesDef.Profile> seated) {
    this.input = input;
    mode = setup.modeName();
    mission = setup.mission() ? data.missions.get(setup.level) : null;
    missionPath = mission == null ? "" : data.missionPaths.get(setup.level);
    int index = mission == null ? data.levelsFor(MatchSetup.levelMode(mode)).get(setup.level) : -1;
    level = mission == null ? data.levels.get(index) : data.missionLevels.get(setup.level);
    levelPath = mission == null ? data.levelPaths.get(index) : mission.level();
    rules = data.rules.get(setup.rules);
    players = setup.players();
    List<Pilot> pilots = new ArrayList<>();
    List<InputSource> sources = new ArrayList<>();
    List<String> flown = new ArrayList<>();
    // In the mode Waves the players fly together, on one team (FX_R09.01.04).
    boolean together = MatchSetup.WAVES.equals(mode);
    for (int slot = 0; slot < players.size(); slot++) {
      int player = players.get(slot);
      // The bombs the player chose, and the rest of the class's magazines full (FX_R03.07).
      List<Integer> rounds = new ArrayList<>(Pilot.fullLoad(data.fighter));
      int bombMount = data.fighter.weapons().indexOf("bomb");
      if (bombMount >= 0) {
        rounds.set(bombMount, setup.bombs[player]);
      }
      // A mission's player flies what the mission starts it with (FX_R10.01).
      pilots.add(
          mission != null
              ? Pilot.forMission(mission, data.fighter, 0)
              : new Pilot(
                  data.fighter,
                  together ? 0 : slot,
                  setup.lives[player],
                  setup.abilities[player],
                  rounds));
      boolean bot = setup.seats[player] == DuelSetup.Seat.BOT;
      bots.add(bot);
      // A duel's bot flies at the level chosen for its seat, seeded by its slot (FX_R12.04); a
      // race's bot is the racing bot.
      String level = setup.botLevelOf(player);
      sources.add(
          bot
              ? new BotInput(
                  level == null
                      ? Bots.racer()
                      : Bots.duel(data.bots, level, data.fighter, data.cannon, slot),
                  slot)
              : input.source(player, slot));
      flown.add(bot ? (level == null ? DuelRecording.RACER : level) : DuelRecording.PERSON);
    }
    Simulation simulation =
        Simulations.create(
            mission != null
                ? MatchSetup.mission(
                    level,
                    data.tuning,
                    rules,
                    data.weapons(),
                    pilots.get(0),
                    0L,
                    data.enemyShips,
                    mission,
                    setup.difficulty())
                : new MatchSetup(
                    level,
                    data.tuning,
                    rules,
                    data.weapons(),
                    pilots,
                    0L,
                    setup.modeName(),
                    data.enemyShips));
    computers(data, simulation, sources, setup.enemyLevel());
    match = new Match(simulation, sources);
    recorder =
        new Recorder(
            mission != null
                ? DuelRecording.missionHeader(
                    data,
                    build,
                    missionPath,
                    GameData.RULE_SETS.get(setup.rules),
                    setup.difficulty(),
                    pilots.get(0),
                    flown.get(0),
                    0L,
                    simulation.view().shipCount())
                : DuelRecording.header(
                    data,
                    build,
                    data.levelPaths.get(index),
                    GameData.RULE_SETS.get(setup.rules),
                    pilots,
                    flown,
                    0L,
                    setup.modeName(),
                    simulation.view().shipCount()));
    match.addInputListener(recorder);
    match.setSpeed(rules.gameSpeed());
    stats = new MatchStats(match.view());
    match.addEventListener(stats);
    match.addInputListener(stats);
    picture =
        new GameView(
            level,
            data.tuning,
            data.fighter,
            List.of(data.cannon),
            rules,
            settings,
            players,
            bots,
            texts);
    picture.computers(data.enemyShips);
    picture.mission(mission);
    picture.dress(looks(players, seated), names(players, seated));
  }

  /**
   * Seats the pilots of the computer's ships, one bot per slot after the players', seeded by its
   * slot (FX_R12.06, FX_R12.07).
   */
  private void computers(
      GameData data, Simulation simulation, List<InputSource> sources, String difficulty) {
    for (int slot = sources.size(); slot < simulation.view().shipCount(); slot++) {
      sources.add(
          new BotInput(
              Bots.computer(data.bots, difficulty, level, data.enemyShips, data.weapons(), slot),
              slot));
    }
  }

  /**
   * Each slot's look, 0 to 3: a profile's colour first, then the player's own where it is free,
   * then the first free one, so that no two ships share a colour (FX_R13.09, FX_R14.19).
   */
  static List<Integer> looks(List<Integer> players, List<ProfilesDef.Profile> seated) {
    Integer[] looks = new Integer[players.size()];
    List<Integer> taken = new ArrayList<>();
    for (int slot = 0; slot < players.size(); slot++) {
      ProfilesDef.Profile profile = seated.get(players.get(slot));
      int wanted = profile == null ? -1 : ProfileStore.look(profile);
      if (wanted >= 0 && !taken.contains(wanted)) {
        looks[slot] = wanted;
        taken.add(wanted);
      }
    }
    for (int slot = 0; slot < players.size(); slot++) {
      if (looks[slot] == null && !taken.contains(players.get(slot))) {
        looks[slot] = players.get(slot);
        taken.add(players.get(slot));
      }
    }
    for (int slot = 0; slot < players.size(); slot++) {
      for (int look = 0; looks[slot] == null; look++) {
        if (!taken.contains(look)) {
          looks[slot] = look;
          taken.add(look);
        }
      }
    }
    return List.of(looks);
  }

  /** Each slot's name: its profile's, or null for the player's number. */
  private static List<String> names(List<Integer> players, List<ProfilesDef.Profile> seated) {
    List<String> names = new ArrayList<>();
    for (int player : players) {
      ProfilesDef.Profile profile = seated.get(player);
      names.add(profile == null ? null : profile.name());
    }
    return names;
  }

  /**
   * A test play from the editor (FX_R11.01): player 1 alone on the level being edited, in its race
   * when it has gates for one and otherwise its duel, under the standard rules of that mode. It is
   * not recorded and keeps no best time.
   *
   * @param data the game's files
   * @param edited the level as edited, its first start point where the play starts
   * @param input the keys
   * @param settings the settings in force
   * @param texts the interface's words
   * @throws IllegalArgumentException naming what the simulation finds wrong, when it cannot start
   */
  GameMatch(GameData data, LevelDef edited, InputMapper input, SettingsDef settings, Texts texts) {
    this.input = input;
    level = edited;
    levelPath = "";
    mission = null;
    missionPath = "";
    mode =
        edited.modes().contains(MatchSetup.RACE) && !edited.gates().isEmpty()
            ? MatchSetup.RACE
            : edited.modes().contains(MatchSetup.WAVES) && !edited.modes().contains(MatchSetup.DUEL)
                ? MatchSetup.WAVES
                : MatchSetup.DUEL;
    RuleSet standard = data.rules.get(0);
    for (RuleSet set : data.rules) {
      if (set.standardFor().contains(mode) && !standard.standardFor().contains(mode)) {
        standard = set;
      }
    }
    rules = standard;
    players = List.of(0);
    bots.add(false);
    List<Pilot> pilots = List.of(new Pilot(data.fighter, 0, rules.lives()));
    Simulation simulation =
        Simulations.create(
            new MatchSetup(
                level, data.tuning, rules, data.weapons(), pilots, 0L, mode, data.enemyShips));
    List<InputSource> sources = new ArrayList<>(List.of(input.source(0, 0)));
    // The level's computer ships fly at the middle level in a test play.
    computers(data, simulation, sources, DuelSetup.BOT_LEVELS.get(1));
    match = new Match(simulation, sources);
    recorder = null;
    match.setSpeed(rules.gameSpeed());
    stats = new MatchStats(match.view());
    match.addEventListener(stats);
    match.addInputListener(stats);
    picture =
        new GameView(
            level,
            data.tuning,
            data.fighter,
            List.of(data.cannon),
            rules,
            settings,
            players,
            bots,
            texts);
    picture.computers(data.enemyShips);
  }

  /** Lets a frame of real time pass; the events of its steps are kept until the next frame. */
  void frame(double seconds) {
    events.clear();
    match.advance(seconds, events::add);
    // The picture's own clocks run on game time, like everything else in the match (FX_R02.13).
    picture.update(match.view(), input, events, seconds * rules.gameSpeed());
    if (match.view().match().over()) {
      overFor += seconds;
    }
  }

  /**
   * The recording of the duel so far: every step played, and the state it has come to.
   *
   * @return the recording
   */
  Replay recording() {
    if (recorder == null) {
      throw new IllegalStateException("a test play from the editor is not recorded");
    }
    return recorder.finish(match.stateHash());
  }

  /** Tells whether the match is recorded: every match but a test play from the editor. */
  boolean recorded() {
    return recorder != null;
  }

  /** Tells whether the match is over and its end has been shown long enough. */
  boolean finished() {
    return match.view().match().over() && overFor >= END_SECONDS;
  }

  WorldView view() {
    return match.view();
  }

  /**
   * The panes of the screen as the match looks now.
   *
   * @param width width of the screen in pixels
   * @param height height of the screen in pixels
   * @return one pane, or one per player when the screen is split
   */
  public List<GamePane> panes(int width, int height) {
    return picture.panes(match.view(), match.alpha(), width, height);
  }
}
