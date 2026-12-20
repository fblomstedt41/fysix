package net.force2dev.fysix2.clientcore.internal;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.force2dev.fysix2.ai.api.Bots;
import net.force2dev.fysix2.ai.api.Rival;
import net.force2dev.fysix2.clientcore.api.DrawList;
import net.force2dev.fysix2.clientcore.api.GamePane;
import net.force2dev.fysix2.clientcore.api.HudBlock;
import net.force2dev.fysix2.clientcore.api.InputMapper;
import net.force2dev.fysix2.clientcore.api.InterfaceDrawing;
import net.force2dev.fysix2.clientcore.api.ScreenLayout;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.MissionDef;
import net.force2dev.fysix2.format.api.PersonalitiesDef;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.format.api.ProfilesDef;
import net.force2dev.fysix2.format.api.RuleSet;
import net.force2dev.fysix2.format.api.SettingsDef;
import net.force2dev.fysix2.format.api.ShipDef;
import net.force2dev.fysix2.session.api.BotInput;
import net.force2dev.fysix2.session.api.InputSource;
import net.force2dev.fysix2.session.api.Match;
import net.force2dev.fysix2.session.api.MatchStats;
import net.force2dev.fysix2.session.api.Recorder;
import net.force2dev.fysix2.session.api.Replay;
import net.force2dev.fysix2.sim.api.Command;
import net.force2dev.fysix2.sim.api.MatchSetup;
import net.force2dev.fysix2.sim.api.Pilot;
import net.force2dev.fysix2.sim.api.SimConstants;
import net.force2dev.fysix2.sim.api.SimEvent;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.sim.api.Simulations;
import net.force2dev.fysix2.sim.api.TickInput;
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

  /** The name of the bot of each slot, or null for a slot no bot flies (FX_R12.09). */
  final List<String> botNames = new ArrayList<>();

  /**
   * Each slot's name: its profile's, its bot's, or null for a player known by number; empty for a
   * test play from the editor.
   */
  final List<String> names = new ArrayList<>();

  /** The named opponents of the match, each told the match's events (FX_R12.09). */
  final List<Rival> rivals = new ArrayList<>();

  final List<SimEvent> events = new ArrayList<>();
  final GameView picture;
  private final InputMapper input;

  /**
   * Records every step of the match (FX_R18.09), a mission's too (docs/adr/0070); null for a test
   * play from the editor.
   */
  private final Recorder recorder;

  private double overFor;

  /**
   * The panel of a test play from the editor (FX_R11.16, FX_R11.21, docs/adr/0071); null for any
   * other match.
   */
  private final TestPanel panel;

  /** The player's text size, which says how many lines a pane has room for (FX_R16.15). */
  private final double textScale;

  /**
   * Where a test play from the editor saved a checkpoint, so that a test play can start from it
   * with the mission's state as it was saved (FX_R11.28, docs/adr/0071): the play's start, its
   * level of difficulty, every step up to the one the checkpoint was saved in, and the checkpoint's
   * place.
   *
   * @param from the point the test play started from
   * @param difficulty the level of difficulty it was played at
   * @param steps every step's input, from the first up to the one the checkpoint was saved in
   * @param x x of the checkpoint
   * @param y y of the checkpoint
   */
  record Checkpoint(Point from, String difficulty, List<TickInput> steps, double x, double y) {

    /** Copies the list. */
    Checkpoint {
      steps = List.copyOf(steps);
    }

    /**
     * The step the checkpoint was saved in.
     *
     * @return its number
     */
    long tick() {
      return steps.size() - 1L;
    }
  }

  /** Every step of a test play from the editor, for a checkpoint; empty for any other match. */
  private final List<TickInput> played = new ArrayList<>();

  /** The latest checkpoint saved: its step, or -1 for none, and its place. */
  private long savedAt = -1;

  private double savedX;
  private double savedY;
  private Point from;
  private String difficulty;

  GameMatch(
      GameData data,
      DuelSetup setup,
      InputMapper input,
      SettingsDef settings,
      String build,
      Texts texts,
      List<ProfilesDef.Profile> seated) {
    this.input = input;
    this.textScale = settings.textScale();
    mode = setup.modeName();
    mission = setup.mission() ? data.missions.get(setup.level) : null;
    missionPath = mission == null ? "" : data.missionPaths.get(setup.level);
    int index = mission == null ? data.levelsFor(MatchSetup.levelMode(mode)).get(setup.level) : -1;
    level = mission == null ? data.levels.get(index) : data.missionLevels.get(setup.level);
    levelPath = mission == null ? data.levelPaths.get(index) : mission.level();
    boolean team = setup.teamMode();
    // A team mode is played for the length chosen (FX_R09.03, docs/adr/0081).
    rules =
        team
            ? timed(data.rules.get(setup.ruleSet()), setup.seconds())
            : data.rules.get(setup.ruleSet());
    players = setup.players(level.spawns().size());
    List<Pilot> pilots = new ArrayList<>();
    List<InputSource> sources = new ArrayList<>();
    List<String> flown = new ArrayList<>();
    List<ShipDef> flies = new ArrayList<>();
    // In the mode Waves the players fly together, on one team (FX_R09.01.04).
    boolean together = MatchSetup.WAVES.equals(mode);
    // The personality of each slot's fighting bot, null for a person's or a racer's: every bot
    // knows them all, for a team's bots share the tasks of a team mode by them (docs/adr/0109).
    List<PersonalitiesDef.Personality> crew = new ArrayList<>();
    for (int player : players) {
      String name = setup.botNameOf(player);
      crew.add(
          setup.botLevelOf(player) == null
              ? null
              // A setup that names no bots, as a test's, has neutral ones.
              : name == null
                  ? PersonalitiesDef.NEUTRAL
                  : character(data.personalities, setup.botPersonalityOf(player), name));
    }
    for (int slot = 0; slot < players.size(); slot++) {
      int player = players.get(slot);
      // The class the player chose (FX_R03.04); a mission's player flies the fighter.
      ShipDef ship =
          mission == null && setup.shipOf(player) != null ? setup.shipOf(player) : data.fighter;
      // The rounds of the second weapon the player chose, and the rest of the class's magazines
      // full (FX_R03.07).
      List<Integer> rounds = new ArrayList<>(Pilot.fullLoad(ship));
      int second = ship.weapons().indexOf(setup.secondWeapon(player));
      if (second >= 0) {
        rounds.set(second, setup.bombs[player]);
      }
      // A mission's players fly what the mission starts them with (FX_R10.01), together on one team
      // (FX_R09.12).
      pilots.add(
          mission != null
              ? Pilot.forMission(mission, data.fighter, 0)
              : new Pilot(
                  ship,
                  team ? setup.teamOf(slot) : together ? 0 : slot,
                  setup.lives[player],
                  setup.abilities[player],
                  rounds));
      // The picture shows the class as the rules arm it: its weapons are the ones it fires (0113).
      flies.add(pilots.get(slot).armedBy(rules).ship());
      boolean bot = setup.seats[player] == DuelSetup.Seat.BOT;
      bots.add(bot);
      // A fighting bot, of a seat or of a team mode's free place, flies at the level chosen for
      // it, seeded by its slot (FX_R12.04), with all its class carries and its equipment
      // (docs/adr/0080), as the named opponent of its place with that one's personality and memory
      // (FX_R12.09, docs/adr/0082, 0085); a race's bot is the racing bot.
      String level = setup.botLevelOf(player);
      String name = bot ? setup.botNameOf(player) : null;
      Rival rival =
          bot && level != null
              ? Bots.rival(
                  data.bots,
                  level,
                  // The class as the rules arm it, as the match flies it (docs/adr/0113).
                  pilots.get(slot).armedBy(rules).ship(),
                  data.weapons(),
                  slot,
                  data.personalities,
                  crew.get(slot),
                  crew)
              : null;
      if (rival != null) {
        rivals.add(rival);
      }
      botNames.add(name);
      sources.add(
          bot
              ? new BotInput(rival == null ? Bots.racer() : rival, slot)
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
                    pilots,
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
                        data.enemyShips,
                        null,
                        net.force2dev.fysix2.format.api.MissionDef.MEDIUM,
                        setup.scoreLimit())
                    // In a team mode, the first people of a mother ship's team go aboard it.
                    .withCrews(Crews.of(level, pilots, flown, setup.modeName())));
    computers(data, simulation, sources, setup.enemyLevel());
    match = new Match(simulation, sources);
    for (Rival rival : rivals) {
      // A named opponent learns who shot it down from the match's events (FX_R12.09).
      match.addEventListener(rival);
    }
    recorder =
        new Recorder(
            mission != null
                ? DuelRecording.missionHeader(
                    data,
                    build,
                    missionPath,
                    GameData.RULE_SETS.get(setup.ruleSet()),
                    setup.difficulty(),
                    pilots,
                    flown,
                    0L,
                    simulation.view().shipCount())
                : DuelRecording.header(
                    data,
                    build,
                    data.levelPaths.get(index),
                    GameData.RULE_SETS.get(setup.ruleSet()),
                    pilots,
                    flown,
                    0L,
                    team
                        ? DuelRecording.teamMode(
                            setup.modeName(), setup.scoreLimit(), setup.seconds())
                        : setup.modeName(),
                    simulation.view().shipCount()));
    match.addInputListener(recorder);
    panel = null;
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
            players.subList(0, seated(players)),
            bots.subList(0, seated(players)),
            texts);
    picture.computers(data.enemyShips);
    picture.classes(flies, data.weapons());
    picture.mission(mission);
    names.addAll(names(players, seated, botNames));
    // The bots of a team mode's free places are shown as the computer's ships are (FX_R09.09);
    // they are named in the results (FX_R12.09, docs/adr/0085).
    int shown = seated(players);
    picture.dress(looks(players.subList(0, shown), seated), names.subList(0, shown));
  }

  /**
   * The traits of the named bot a place's bot is, under the place's own name: a free place's bot
   * may be the second of one named bot (docs/adr/0085).
   */
  private static PersonalitiesDef.Personality character(
      PersonalitiesDef personalities, String named, String name) {
    PersonalitiesDef.Personality who = personalities.bot(named);
    return new PersonalitiesDef.Personality(name, who.aggression(), who.caution());
  }

  /** How many of the places are the seats': those before a team mode's free places. */
  private static int seated(List<Integer> players) {
    int n = 0;
    while (n < players.size() && players.get(n) < DuelSetup.SEATS) {
      n++;
    }
    return n;
  }

  /** A rule set with a time limit, as a team mode is played (FX_R09.03). */
  static net.force2dev.fysix2.format.api.RuleSet timed(
      net.force2dev.fysix2.format.api.RuleSet r, double seconds) {
    return r.withTimeLimit(seconds);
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

  /**
   * Each slot's name: its profile's, its bot's (FX_R12.09), or null for the player's number. A team
   * mode's free places have no profile.
   */
  private static List<String> names(
      List<Integer> players, List<ProfilesDef.Profile> seated, List<String> botNames) {
    List<String> names = new ArrayList<>();
    for (int slot = 0; slot < players.size(); slot++) {
      int player = players.get(slot);
      ProfilesDef.Profile profile = player < seated.size() ? seated.get(player) : null;
      names.add(profile != null ? profile.name() : botNames.get(slot));
    }
    return names;
  }

  /**
   * A test play from the editor (FX_R11.01): player 1 alone on the level being edited, in its
   * mission when it is edited with one (docs/adr/0071), else in its race when it has gates for one
   * and otherwise its duel, under the standard rules of that mode. It is not recorded and keeps no
   * best time. Its panel shows what the play has come to (FX_R11.16) and, of a mission, its events,
   * counters and goals, and sets an event off by hand (FX_R11.21).
   *
   * @param data the game's files
   * @param edited the level as edited, its first start point where the play starts
   * @param mission the mission edited with it, or null for none
   * @param difficulty the level of difficulty the mission is played at, and its computer ships fly
   * @param input the keys
   * @param settings the settings in force
   * @param texts the interface's words
   * @param from the point the play starts from, where the level's first start point is
   * @param resume a checkpoint of an earlier test play to start from, or null to start at the
   *     beginning (FX_R11.28): the play is wound forward through its steps, which must save the
   *     checkpoint again in the same step and at the same place
   * @param ship the class player 1 flies: the fighter, or the class the ship editor builds
   *     (FX_R11.20)
   * @throws IllegalArgumentException naming what the simulation finds wrong, when it cannot start,
   *     or that the play no longer reaches the checkpoint
   */
  GameMatch(
      GameData data,
      LevelDef edited,
      MissionDef mission,
      String difficulty,
      InputMapper input,
      SettingsDef settings,
      Texts texts,
      Point from,
      Checkpoint resume,
      ShipDef ship) {
    this.input = input;
    this.textScale = settings.textScale();
    this.from = from;
    this.difficulty = difficulty;
    level = edited;
    levelPath = "";
    this.mission = mission;
    // A test play is not won for anyone's progress, nor recorded (docs/adr/0070, 0071).
    missionPath = "";
    mode =
        mission != null
            ? MatchSetup.MISSION
            : edited.modes().contains(MatchSetup.RACE) && !edited.gates().isEmpty()
                ? MatchSetup.RACE
                : edited.modes().contains(MatchSetup.WAVES)
                        && !edited.modes().contains(MatchSetup.DUEL)
                    ? MatchSetup.WAVES
                    : MatchSetup.DUEL;
    rules = data.rules.get(data.standardRules(mode));
    players = List.of(0);
    bots.add(false);
    Simulation simulation =
        Simulations.create(
            mission != null
                ? MatchSetup.mission(
                    level,
                    data.tuning,
                    rules,
                    data.weapons(),
                    Pilot.forMission(mission, ship, 0),
                    0L,
                    data.enemyShips,
                    mission,
                    difficulty)
                : new MatchSetup(
                    level,
                    data.tuning,
                    rules,
                    data.weapons(),
                    List.of(new Pilot(ship, 0, rules.lives())),
                    0L,
                    mode,
                    data.enemyShips));
    List<InputSource> sources = new ArrayList<>(List.of(input.source(0, 0)));
    // The level's computer ships fly at the mission's level of difficulty, or the middle one.
    computers(
        data, simulation, sources, mission != null ? difficulty : DuelSetup.BOT_LEVELS.get(1));
    stats = new MatchStats(simulation.view());
    panel = new TestPanel(mission, texts);
    if (resume != null) {
      windTo(simulation, resume, texts);
    }
    match = new Match(simulation, sources);
    recorder = null;
    match.setSpeed(rules.gameSpeed());
    match.addEventListener(stats);
    match.addInputListener(stats);
    match.addEventListener(panel);
    match.addEventListener(this::checkpoint);
    match.addInputListener(played::add);
    picture =
        new GameView(
            level, data.tuning, ship, List.of(data.cannon), rules, settings, players, bots, texts);
    picture.computers(data.enemyShips);
    if (!ship.equals(data.fighter)) {
      // A class the ship editor builds: its weapons named in the display, its darts drawn as
      // a match's are (FX_R11.20).
      picture.classes(List.of(ship), data.weapons());
    }
    picture.mission(mission);
    if (resume != null) {
      // Wound forward, the world is under way: its camera settles on it before the first frame,
      // as on a shockwave still spreading.
      picture.update(match.view(), input, List.of(), 0);
    }
  }

  /**
   * Winds a test play forward through the steps of an earlier one, up to the step its checkpoint
   * was saved in (FX_R11.28): the mission's state, and the world's, are then as they were saved.
   * The statistics and the panel count the steps as if they were played.
   *
   * @throws IllegalArgumentException when the steps no longer save the checkpoint in that step and
   *     at that place, since the level or the mission has changed
   */
  private void windTo(Simulation simulation, Checkpoint resume, Texts texts) {
    for (TickInput step : resume.steps()) {
      // An event the earlier play set off by hand is among its steps, and is listed as such.
      for (Command command : step.commands()) {
        if (command instanceof Command.SetOffEvent byHand) {
          panel.setOffByHand(byHand.event());
        }
      }
      simulation.step(
          step,
          event -> {
            stats.accept(event);
            panel.accept(event);
            checkpoint(event);
          });
      stats.stepped(step);
      played.add(step);
    }
    if (savedAt != resume.tick() || savedX != resume.x() || savedY != resume.y()) {
      throw new IllegalArgumentException(
          texts.format(
              "editor.checkpointRefused",
              Texts.number(resume.tick() * SimConstants.TICK_SECONDS, 1)));
    }
  }

  /** Notes a checkpoint the mission saved. */
  private void checkpoint(SimEvent event) {
    if (event instanceof SimEvent.CheckpointSaved saved) {
      savedAt = saved.tick();
      savedX = saved.x();
      savedY = saved.y();
    }
  }

  /**
   * The latest checkpoint the test play saved, to start a test play from (FX_R11.28).
   *
   * @return the checkpoint, or null when none was saved
   */
  Checkpoint checkpoint() {
    if (savedAt < 0 || played.size() <= savedAt) {
      return null;
    }
    return new Checkpoint(from, difficulty, played.subList(0, (int) savedAt + 1), savedX, savedY);
  }

  /**
   * A key pressed during a test play from the editor: the panel's keys choose an event of the
   * mission and set it off by hand (FX_R11.21); others are the player's.
   *
   * @param key the key's name
   */
  void testKey(String key) {
    String event = panel == null ? null : panel.key(key);
    if (event != null) {
      match.submit(new Command.SetOffEvent(event));
    }
  }

  /** Lets a frame of real time pass; the events of its steps are kept until the next frame. */
  void frame(double seconds) {
    events.clear();
    // A moment slower after a huge explosion in a game of one player (FX_R14.18): fewer steps this
    // frame, the same steps, so the course of the match and its recording are unchanged.
    double pace = picture.pace();
    match.setSlowdown(pace);
    match.advance(seconds, events::add);
    if (!match.paused()) {
      picture.passRealTime(seconds);
    }
    // The picture's own clocks run on game time, like everything else in the match (FX_R02.13).
    picture.update(match.view(), input, events, seconds * rules.gameSpeed() * pace);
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
    List<GamePane> panes = picture.panes(match.view(), match.alpha(), width, height);
    if (panel == null) {
      return panes;
    }
    // A test play's panel, in the upper right corner of its one pane.
    GamePane pane = panes.get(0);
    ScreenLayout.Hud layout = new ScreenLayout.Hud(pane.width(), pane.height(), textScale);
    HudBlock block =
        panel.block(
            match.tick() * SimConstants.TICK_SECONDS,
            stats.players().get(0),
            match.view().mission(),
            layout.lines() - HudLook.FRAME_LINES,
            HudLook.room(layout, 1));
    List<HudBlock> hud = new ArrayList<>(pane.hud());
    hud.add(block);
    List<GamePane> shown = new ArrayList<>(panes);
    shown.set(
        0,
        new GamePane(
            pane.x(),
            pane.y(),
            pane.width(),
            pane.height(),
            pane.scene(),
            pane.rings(),
            pane.lights(),
            pane.glow(),
            pane.colours(),
            pane.overlay(),
            hud,
            // The panel stands on a ground of its own too, under the radar (FX_R16.20).
            joined(
                pane.display(),
                HudLook.draw(
                    List.of(block),
                    Arrays.asList((HudLook.Gauges) null),
                    null,
                    pane.width(),
                    pane.height(),
                    textScale,
                    picture.backdrop(),
                    picture.inPlay(0)))));
    return shown;
  }

  /**
   * Two drawings as one: each list of the second's shapes after the first's list in the same place,
   * so that all the grounds come before all the lines, and the second's texts after the first's.
   */
  private static InterfaceDrawing joined(InterfaceDrawing first, InterfaceDrawing second) {
    List<DrawList> shapes = new ArrayList<>();
    for (int i = 0; i < Math.max(first.shapes().size(), second.shapes().size()); i++) {
      DrawList one = i < first.shapes().size() ? first.shapes().get(i) : null;
      DrawList two = i < second.shapes().size() ? second.shapes().get(i) : null;
      DrawList both = new DrawList((one != null ? one : two).lineWidth());
      for (DrawList list : Arrays.asList(one, two)) {
        if (list != null) {
          list.shapes().forEach(both::add);
        }
      }
      shapes.add(both);
    }
    List<InterfaceDrawing.Text> texts = new ArrayList<>(first.texts());
    texts.addAll(second.texts());
    return new InterfaceDrawing(shapes, texts);
  }
}
