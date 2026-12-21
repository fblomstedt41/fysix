package net.force2dev.fysix2.clientcore.internal;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.force2dev.fysix2.clientcore.api.Action;
import net.force2dev.fysix2.clientcore.api.DrawList;
import net.force2dev.fysix2.clientcore.api.GamePane;
import net.force2dev.fysix2.clientcore.api.GameSession;
import net.force2dev.fysix2.clientcore.api.Glow;
import net.force2dev.fysix2.clientcore.api.InputMapper;
import net.force2dev.fysix2.clientcore.api.InterfaceDrawing;
import net.force2dev.fysix2.clientcore.api.MenuKey;
import net.force2dev.fysix2.clientcore.api.MenuRow;
import net.force2dev.fysix2.clientcore.api.MenuScreen;
import net.force2dev.fysix2.clientcore.api.PadControl;
import net.force2dev.fysix2.clientcore.api.Palette;
import net.force2dev.fysix2.clientcore.api.ScreenLayout;
import net.force2dev.fysix2.clientcore.api.Sound;
import net.force2dev.fysix2.clientcore.api.TextMetrics;
import net.force2dev.fysix2.format.api.FormatException;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.LooksDef;
import net.force2dev.fysix2.format.api.MissionDef;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.format.api.ProfilesDef;
import net.force2dev.fysix2.format.api.RecordsDef;
import net.force2dev.fysix2.format.api.SettingsDef;
import net.force2dev.fysix2.format.api.ShipDef;
import net.force2dev.fysix2.format.api.TournamentDef;
import net.force2dev.fysix2.session.api.PlayerStats;
import net.force2dev.fysix2.session.api.Series;
import net.force2dev.fysix2.sim.api.GoalStatus;
import net.force2dev.fysix2.sim.api.MatchSetup;
import net.force2dev.fysix2.sim.api.MissionStatus;
import net.force2dev.fysix2.sim.api.RaceStatus;
import net.force2dev.fysix2.sim.api.TeamStatus;
import net.force2dev.fysix2.sim.api.WavesStatus;
import net.force2dev.fysix2.sim.api.WorldView;

/**
 * The game's states and how the keys move between them (FX_R16.04, FX_R16.05): main menu, duel
 * setup, match, pause, results, settings, a player's controls, choosing a key, the key tester, the
 * editor (FX_R11.01), and since docs/adr/0082 the ranking list (FX_R13.11) and the tournament
 * (FX_R13.07).
 */
public final class GameFlow {

  /** The states of the game. */
  enum State {
    MAIN,
    SETUP,
    MATCH,
    PAUSE,
    RESULTS,
    SETTINGS,
    CONTROLS,
    REBIND,
    KEY_TEST,
    EDITOR,
    FAILED,
    PROFILES,
    PROFILE,
    NAME,
    BRIEFING,
    RANKING,
    TOURNAMENT_SETUP,
    TOURNAMENT,
    CREDITS
  }

  /** The actions in the order the controls menu lists them. */
  private static final List<Action> ACTIONS = List.of(Action.values());

  /** What stands between the columns of the results and the players of a series' standing. */
  private static final String GAP = "  ";

  private final GameData data;

  /** The interface's words in each language the game has (FX_R16.09). */
  private final Map<String, Texts> languages;

  private final String failure;
  private final GameSession.Environment environment;
  private final SettingsStore store;
  private SettingsDef settings;
  private InputMapper input;

  /** How the interface's lines glow: the tuning's glow, or none without data. */
  private final Glow glow;

  /** How much of the ground a backdrop under a menu over a match lays (FX_R16.20). */
  private final float backdrop;

  private DuelSetup setup;
  private final MenuList list = new MenuList();
  private final AudioDirector audio;
  private final BestTimes bestTimes;

  /** The missions each player has won, and their stars (FX_R10.11, FX_R13.09). */
  private final Progress progress;

  /** The message board of the briefing before a mission and of the summary after it (FX_R10.07). */
  private final MessageBoard board;

  /** Whose progress the mission played adds to: a profile's name, or empty for none. */
  private String missionPlayer = "";

  /** The ranking list between the profiles (FX_R13.11, docs/adr/0082). */
  private final Ranking ranking;

  /** The tournament under way, kept in the player's files (FX_R13.07, docs/adr/0082). */
  private final Tournament tournament;

  /** The choices of a new tournament. */
  private TournamentMenu tournamentMenu = new TournamentMenu();

  /**
   * The player's own setup while a tournament's match is played with a setup of its own; null when
   * no tournament's match is.
   */
  private DuelSetup ownSetup;

  /** The duel of bots behind the main menu (FX_R16.13, docs/adr/0133); null without data. */
  private final MenuDemo demo;

  /** Whether the main menu has been drawn since it was shown: the demo waits for it. */
  private boolean menuDrawn;

  /** Whether the demo failed (FX_R19.06): it is then not played again in this session. */
  private boolean demoBroken;

  /** What the results say of the best time, after a race. */
  private final List<String> recordLines = new ArrayList<>();

  /**
   * The window the menu was last shown in: the keys read on through the menu the player sees
   * (docs/adr/0103, addendum 2026-12-11).
   */
  private int shownWidth = ScreenLayout.REFERENCE_WIDTH;

  private int shownHeight = ScreenLayout.REFERENCE_HEIGHT;

  /**
   * How far the player has read on through text the window has no room for: lines past those the
   * menu shows first, or, on the briefing's board, which shows its latest lines, back from them.
   */
  private int readOn;

  private State state;
  private GameMatch match;
  private Series series;
  private int controlsPlayer;
  private Action rebinding;
  private String message = "";
  private boolean quit;
  private boolean labRequest;

  /** The editor, while the player is in it and while a level is test played from it. */
  private EditorModel editor;

  /** Whether the match on the screen is a test play from the editor (FX_R11.01). */
  private boolean testPlay;

  /** What the last error in a frame said, for the main menu; empty while there has been none. */
  private String loopFailure = "";

  /** The last error logged, by its class and message; empty once a frame has gone through. */
  private String lastLogged = "";

  /**
   * Seconds left before the results take a key. A player still firing when the match ends must not
   * skip the results with the next press of the fire key, which also chooses in the menus.
   */
  private double resultsLock;

  /** How long the results ignore keys after they appear. */
  static final double RESULTS_LOCK_SECONDS = 1.5;

  /**
   * Starts at the main menu, or at the failure when the data or the texts could not be read.
   *
   * @param gameData the game's data, or null when it could not be read
   * @param languages the interface's texts by language, or null when they could not be read; the
   *     failure is then told in the few words the game has of its own
   * @param failure what was wrong when they could not
   * @param environment what the game needs from the program around it
   */
  public GameFlow(
      GameData gameData,
      Map<String, Texts> languages,
      String failure,
      GameSession.Environment environment) {
    this.data = languages == null ? null : gameData;
    this.languages =
        languages == null ? builtIn() : naming(languages, gameData == null ? null : gameData);
    this.failure = failure;
    this.environment = environment;
    this.store =
        new SettingsStore(
            environment.home(), data == null ? null : data.shippedSettings, environment.logger());
    SettingsDef settings = store.first;
    if (!Texts.LANGUAGES.contains(settings.language())) {
      // A language the game does not have, as from a newer or edited file: Swedish (FX_R16.09).
      environment
          .logger()
          .log(
              System.Logger.Level.WARNING,
              "inställningarna nämner språket '"
                  + settings.language()
                  + "', som spelet inte har; svenska används");
      settings = SettingsEditor.withLanguage(settings, Texts.DEFAULT);
    }
    this.settings =
        data == null ? settings : SettingsEditor.withMissingKeys(settings, data.shippedSettings);
    this.input = new InputMapper(this.settings);
    // The glow of the tuning values, made once; none on the screen that says the game's files
    // cannot be read, where there are no tuning values (docs/adr/0103, addendum).
    ClientTuning tuning = data == null ? null : new ClientTuning(data.tuning);
    this.glow = tuning == null ? Glow.NONE : Lights.glow(tuning);
    // Without data there is no match, and so no backdrop to draw.
    this.backdrop = tuning == null ? 1f : (float) tuning.backdropStrength();
    List<String> unknown = InputMapper.unknownActions(settings);
    if (!unknown.isEmpty()) {
      environment
          .logger()
          .log(
              System.Logger.Level.WARNING,
              "inställningarna nämner handlingar som spelet inte har; de hoppas över: " + unknown);
    }
    if (data != null) {
      loadOwnLevels(data, environment);
      loadOwnShips(data, environment);
    }
    this.setup = data == null ? null : makeSetup(data);
    this.demo = data == null ? null : new MenuDemo(data, shippedOf(data, "duel"));
    this.state = data == null ? State.FAILED : State.MAIN;
    this.bestTimes = data == null ? null : new BestTimes(environment.home(), environment.logger());
    this.progress = data == null ? null : new Progress(environment.home(), environment.logger());
    this.board =
        data == null
            ? null
            : new MessageBoard(new ClientTuning(data.tuning).boardCharactersPerSecond());
    this.profiles =
        data == null ? null : new ProfileStore(environment.home(), environment.logger());
    this.ranking =
        data == null ? null : new Ranking(environment.home(), data.standings, environment.logger());
    this.tournament =
        data == null
            ? null
            : new Tournament(environment.home(), this::playable, environment.logger());
    this.audio =
        data == null
            ? null
            : new AudioDirector(
                environment.audio(),
                data.sounds,
                new ClientTuning(data.tuning),
                data.audio,
                settings,
                environment.logger());
  }

  /** The setup of a match, offering the game's levels and then the player's own. */
  static DuelSetup makeSetup(GameData data) {
    DuelSetup made =
        new DuelSetup(
            data.levelNames("duel"),
            data.levelNames("race"),
            data.levelNames("waves"),
            data.missionNames(),
            data.ruleNames(),
            data.ruleLives());
    made.carry(data.classes);
    made.nameBots(botNames(data), data.personalities.teamOrder());
    made.missionRules(data.standardRules(MatchSetup.MISSION));
    // A mission takes as many players as its level has start points, at most four (FX_R09.12).
    List<Integer> most = new ArrayList<>();
    for (LevelDef level : data.missionLevels) {
      most.add(Math.min(MatchSetup.MOST_MISSION_PLAYERS, level.spawns().size()));
    }
    made.missionPlayers(most);
    made.ownFrom(shippedOf(data, "duel"), shippedOf(data, "race"), shippedOf(data, "waves"));
    List<List<String>> team = new ArrayList<>();
    List<Integer> shipped = new ArrayList<>();
    for (String mode : LevelDef.TEAM_MODES) {
      team.add(data.levelNames(mode));
      shipped.add(shippedOf(data, mode));
    }
    made.teamLevels(team, shipped);
    return made;
  }

  /** Every language has the game's own few words, when the text files cannot be read. */
  private static Map<String, Texts> builtIn() {
    Map<String, Texts> all = new java.util.LinkedHashMap<>();
    for (String language : Texts.LANGUAGES) {
      all.put(language, Texts.builtIn());
    }
    return all;
  }

  /** The interface's words in the language of the settings in force (FX_R16.09). */
  private Texts texts() {
    return languages.get(settings.language());
  }

  /** A shipped mission with its words in the language in force (FX_R16.09, docs/adr/0103). */
  private MissionDef mission(int index) {
    return MissionWords.in(
        data.missions.get(index),
        MissionWords.key("missions", data.missionPaths.get(index)),
        texts());
  }

  /** A shipped campaign's word in the language in force: its name or its description. */
  private String campaignWord(net.force2dev.fysix2.format.api.CampaignDef campaign, String word) {
    String key =
        MissionWords.key("campaigns", GameData.CAMPAIGNS.get(data.campaigns.indexOf(campaign)));
    return texts()
        .named(key + "." + word, word.equals("name") ? campaign.name() : campaign.description());
  }

  /** The texts of each language, knowing the keys of the shipped levels' and rule sets' names. */
  private static Map<String, Texts> naming(Map<String, Texts> languages, GameData data) {
    if (data == null) {
      return languages;
    }
    Map<String, String> keys = data.nameKeys();
    Map<String, Texts> named = new LinkedHashMap<>();
    languages.forEach((language, texts) -> named.put(language, texts.naming(keys)));
    return named;
  }

  /**
   * The input mapper of the settings in force.
   *
   * @return the mapper
   */
  public InputMapper input() {
    return input;
  }

  /**
   * The settings in force.
   *
   * @return the settings
   */
  public SettingsDef settings() {
    return settings;
  }

  /**
   * Whether the player chose to leave.
   *
   * @return true once chosen
   */
  public boolean quitRequested() {
    return quit;
  }

  /**
   * Whether the flight lab was chosen; asking clears it.
   *
   * @return true once per choice
   */
  public boolean takeLabRequest() {
    boolean asked = labRequest;
    labRequest = false;
    return asked;
  }

  /**
   * Leaves whatever a frame was doing when it failed (FX_R19.06): the error is logged once, the
   * match or the editor is let go, and the game goes on at the main menu, which says what happened.
   * The same error again, frame after frame, is not logged again until a frame has gone through
   * ({@link #wentThrough}). An error while the duel behind the main menu is played stops the duel
   * for the session, so that it does not fail again each time it starts.
   *
   * @param error what went wrong
   */
  public void fail(RuntimeException error) {
    String what = error.toString();
    if (!what.equals(lastLogged)) {
      environment.logger().log(System.Logger.Level.ERROR, "ett fel i spelslingan", error);
    }
    lastLogged = what;
    loopFailure = error.getMessage() == null ? error.getClass().getName() : error.getMessage();
    if (state == State.MAIN && demo != null && demo.playing()) {
      demoBroken = true;
    }
    if (audio != null) {
      audio.stopAll();
    }
    match = null;
    editor = null;
    testPlay = false;
    go(State.MAIN);
  }

  /**
   * Tells that a frame went through without an error: an error after it is logged even when it is
   * the one logged last, for it was not met frame after frame.
   */
  public void wentThrough() {
    lastLogged = "";
  }

  /**
   * The match on the screen.
   *
   * @return the match, or null
   */
  public GameMatch match() {
    return match;
  }

  /**
   * The world of the match on the screen.
   *
   * @return the view
   */
  public WorldView matchView() {
    return match.view();
  }

  private void go(State next) {
    stopDemo();
    if ((next == State.MAIN || next == State.SETUP || next == State.BRIEFING)
        && (state == State.RESULTS || state == State.PAUSE)) {
      // A match played with profiles' keys is over: the settings' own keys are in force again.
      input = new InputMapper(settings, input.padInUse());
    }
    state = next;
    list.reset();
    readOn = 0;
    message = "";
    input.clearPresses();
    // What is toggled on is turned off with a new screen, so that no engine runs on into the next
    // (docs/adr/0103, addendum).
    input.releaseToggles();
  }

  /**
   * Acts on the keys pressed and runs the match.
   *
   * @param seconds the time since the previous frame
   */
  public void frame(double seconds) {
    if (audio != null && state != State.MATCH) {
      // Outside a match the interface's sounds end too, and give their voices back.
      audio.pass(seconds);
    }
    if (demo != null) {
      // A duel of bots behind the main menu once the menu is drawn, so that the menu comes first;
      // with fewer flashes the menu stays still (FX_R16.13, docs/adr/0133).
      if (state == State.MAIN && menuDrawn && !settings.fewerFlashes() && !demoBroken) {
        demo.frame(seconds, settings, environment.build(), texts());
      } else {
        demo.stop();
      }
    }
    if (state == State.EDITOR) {
      // The editor takes its keys and the mouse from the window; the menus' keys wait.
      input.clearPresses();
      Point from = editor.takeTestPlay();
      if (from != null) {
        startTestPlay(from, editor.takeCheckpointPlay());
      } else if (editor.takeLeave()) {
        if (editor.takeSavedOwn()) {
          reloadOwnLevels();
        }
        if (editor.takeSavedShip()) {
          reloadOwnShips();
        }
        editor = null;
        go(State.MAIN);
      }
      return;
    }
    if (state == State.REBIND) {
      rebind();
      return;
    }
    if (state == State.NAME) {
      typeName();
      return;
    }
    if ((state == State.BRIEFING || state == State.RESULTS) && board.type(seconds) > 0) {
      // The board types the briefing or the summary out, a sound for each character (FX_R10.07).
      sound(Sound.TYPE);
    }
    List<MenuRow> rows = rows();
    if (state == State.MATCH && testPlay) {
      if (input.takeMenuPress(MenuKey.BACK)) {
        endTestPlay();
        return;
      }
      String key = input.takeKeyPress();
      if (key != null) {
        match.testKey(key);
      }
      input.clearPresses();
      match.frame(seconds);
      audio.update(match.view(), match.events, match.picture.listeners(match.view()), seconds);
      if (match.finished()) {
        endTestPlay();
      }
      return;
    }
    if (state == State.MATCH) {
      if (input.takeMenuPress(MenuKey.BACK)) {
        match.match.setPaused(true);
        audio.stopAll();
        sound(Sound.MENU_BACK);
        go(State.PAUSE);
        return;
      }
      input.clearPresses();
      match.frame(seconds);
      audio.update(match.view(), match.events, match.picture.listeners(match.view()), seconds);
      if (match.picture.takeTyped() > 0) {
        // The display types a mission's text out, a sound for each character (FX_R10.07).
        sound(Sound.TYPE);
      }
      if (match.finished()) {
        // A mission's summary is typed out on the results' board (FX_R10.07).
        board.show(
            match.mission == null
                ? ""
                : match.view().mission().won()
                    ? match.shownMission.summaryWon()
                    : match.shownMission.summaryLost());
        if (match.recorded()) {
          environment.recordings().accept(match.recording());
        }
        audio.stopAll();
        series.matchEnded(match.view().match().winner());
        keepBestTime();
        keepProfileStats();
        keepRanking();
        keepTournamentMatch();
        keepProgress();
        go(State.RESULTS);
        resultsLock = RESULTS_LOCK_SECONDS;
      }
      return;
    }
    if (state == State.RESULTS && resultsLock > 0) {
      resultsLock -= seconds;
      input.clearPresses();
      return;
    }
    if (rows.isEmpty() && input.takeMenuPress(MenuKey.BACK)) {
      back();
      return;
    }
    if (rows.isEmpty()) {
      return;
    }
    list.selected(rows);
    if (input.takeMenuPress(MenuKey.UP)) {
      if (!read(rows, -1)) {
        list.move(rows, -1);
      }
      sound(Sound.MENU_MOVE);
    }
    if (input.takeMenuPress(MenuKey.DOWN)) {
      if (!read(rows, 1)) {
        list.move(rows, 1);
      }
      sound(Sound.MENU_MOVE);
    }
    int selected = list.selected(rows);
    if (input.takeMenuPress(MenuKey.LEFT)) {
      change(selected, -1);
      sound(Sound.MENU_MOVE);
    }
    if (input.takeMenuPress(MenuKey.RIGHT)) {
      change(selected, 1);
      sound(Sound.MENU_MOVE);
    }
    if (input.takeMenuPress(MenuKey.CONFIRM)) {
      sound(Sound.MENU_CHOOSE);
      choose(selected);
    } else if (input.takeMenuPress(MenuKey.BACK)) {
      sound(Sound.MENU_BACK);
      back();
    }
    if (audio != null) {
      audio.settings(settings);
    }
  }

  private void sound(Sound sound) {
    if (audio != null) {
      audio.ui(sound);
    }
  }

  private void change(int row, int direction) {
    switch (state) {
      case SETUP -> setup.change(row, direction);
      case TOURNAMENT_SETUP ->
          tournamentMenu.change(
              row,
              direction,
              data.levelNames(MatchSetup.DUEL).size(),
              data.ruleNames().size(),
              profiles.size(),
              data.personalities.bots().size());
      case PROFILE -> {
        ProfilesDef.Profile p = profiles.get(profileIndex);
        if (row == 1) {
          int colour =
              Math.floorMod(
                  ProfilesDef.COLOURS.indexOf(p.colour()) + direction, ProfilesDef.COLOURS.size());
          profiles.set(
              profileIndex,
              new ProfilesDef.Profile(
                  p.name(), ProfilesDef.COLOURS.get(colour), p.controls(), p.stats(), p.look()));
        } else if (row == 2) {
          keysFrom = Math.floorMod(keysFrom + direction, 4);
        } else if (row >= FIRST_LOOK_ROW && row < DELETE_ROW) {
          // The looks the profile has unlocked, in turn (FX_R13.12).
          String kind = LooksDef.KINDS.get(row - FIRST_LOOK_ROW);
          List<String> open = data.looks.open(kind, stars(p), p.stats().stuntPoints());
          int now = Math.max(0, open.indexOf(Looks.of(p.look(), kind)));
          String chosen = open.get(Math.floorMod(now + direction, open.size()));
          profiles.set(
              profileIndex,
              new ProfilesDef.Profile(
                  p.name(),
                  p.colour(),
                  p.controls(),
                  p.stats(),
                  Looks.with(p.look(), kind, chosen)));
        }
      }
      case SETTINGS -> settings = SettingsEditor.change(settings, row, direction);
      case CONTROLS -> {
        if (row <= 1) {
          applyControls(SettingsEditor.changeControls(settings, controlsPlayer, row, direction));
        }
      }
      default -> {}
    }
  }

  private void applyControls(SettingsDef changed) {
    settings = changed;
    InputMapper before = input;
    input = new InputMapper(settings, before.padInUse());
    // A button or the stick held through the change is not pressed anew (docs/adr/0133).
    input.holdPads(before);
  }

  private void choose(int row) {
    switch (state) {
      case MAIN -> {
        // Any item chosen stops the duel behind the menu, the lab's and the way out's too.
        stopDemo();
        switch (row) {
          case 0 -> {
            setup.offer(profileNames());
            go(State.SETUP);
          }
          case 1 -> {
            // A tournament under way is resumed at its table; otherwise a new one is set up.
            message = "";
            go(tournament.current() != null ? State.TOURNAMENT : State.TOURNAMENT_SETUP);
          }
          case 2 -> labRequest = true;
          case 3 -> {
            editor = new EditorModel(data, texts(), environment.home(), environment.logger());
            go(State.EDITOR);
          }
          case 4 -> go(State.SETTINGS);
          case 5 -> go(State.PROFILES);
          case 6 -> go(State.CREDITS);
          case 7 -> quit = true;
          default -> {}
        }
      }
      case TOURNAMENT_SETUP -> {
        if (row != tournamentMenu.startRow()) {
          change(row, 1);
        } else if (tournamentMenu.ready()) {
          tournament.start(
              tournamentMenu.tournament(
                  data.levelPaths.get(data.levelsFor(MatchSetup.DUEL).get(tournamentMenu.level())),
                  GameData.RULE_SETS.get(tournamentMenu.rules()),
                  profileNames(),
                  botNames(data)));
          tournamentMenu = new TournamentMenu();
          message = "";
          go(State.TOURNAMENT);
        }
      }
      case TOURNAMENT -> {
        boolean over = Tournament.next(tournament.current()) == null;
        if (row == 0 && !over) {
          playTournamentMatch();
        } else if (row == 0 || row == 2) {
          // Played out, or abandoned: either way it is no longer kept.
          tournament.end();
          go(State.MAIN);
        } else {
          go(State.MAIN);
        }
      }
      case RANKING -> go(State.PROFILES);
      case CREDITS -> go(State.MAIN);
      case PROFILES -> {
        nameBuffer.setLength(0);
        if (row < profiles.size()) {
          profileIndex = row;
          keysFrom = 0;
          go(State.PROFILE);
        } else if (row == profiles.size()) {
          profileIndex = -1;
          go(State.NAME);
        } else {
          go(State.RANKING);
        }
      }
      case PROFILE -> {
        ProfilesDef.Profile p = profiles.get(profileIndex);
        switch (row) {
          case 0 -> {
            nameBuffer.setLength(0);
            nameBuffer.append(p.name());
            go(State.NAME);
          }
          case 2 -> {
            profiles.set(
                profileIndex,
                new ProfilesDef.Profile(
                    p.name(), p.colour(), settings.players().get(keysFrom), p.stats(), p.look()));
            message = texts().format("profile.keysTaken", keysFrom + 1);
          }
          case DELETE_ROW -> {
            // The profile's wins, its place on the ranking list and the ghosts of its best laps go
            // with it (FX_R13.09, FX_R09.06).
            progress.forget(p.name());
            ranking.forget(p.name());
            bestTimes.forget(p.name());
            profiles.remove(profileIndex);
            go(State.PROFILES);
          }
          default -> {}
        }
      }
      case SETUP -> {
        if (row == setup.startRow()) {
          if (setup.mission() && !stillToWin().isEmpty()) {
            // A mission of a campaign opens once the ones it names are won (FX_R10.11).
            return;
          }
          String clash = keyClash();
          if (!clash.isEmpty()) {
            message = clash;
            return;
          }
          series = new Series(setup.winsNeeded());
          if (setup.mission()) {
            // A mission's briefing comes first, typed out on the board (FX_R10.07).
            board.show(mission(setup.level).briefing());
            go(State.BRIEFING);
          } else {
            try {
              startMatch();
            } catch (IllegalArgumentException e) {
              // A class chosen cannot play a player's own level, say from a start point its engine
              // cannot lift it off: the setup stays and says so (docs/adr/0080).
              environment
                  .logger()
                  .log(
                      System.Logger.Level.WARNING, "the match cannot be played: " + e.getMessage());
              message = texts().get("setup.cannotStart");
            }
          }
        } else {
          setup.change(row, 1);
        }
      }
      case BRIEFING -> startMatch();
      case PAUSE -> {
        if (row == 0) {
          resume();
          return;
        }
        // The match is left before its end: its recording is kept (FX_R18.09), and it is no match
        // played in a profile's statistics and no loss anywhere.
        audio.stopAll();
        if (match.recorded()) {
          environment.recordings().accept(match.recording());
        }
        if (match.mission != null && row == 1) {
          // The same mission from its start, with the same setup (docs/adr/0078).
          startMatch();
        } else if (ownSetup != null) {
          // A tournament's match left is not played: it is next again (docs/adr/0082).
          backToTournament();
        } else {
          match = null;
          go(State.MAIN);
        }
      }
      case RESULTS -> {
        int after = afterResults().get(row);
        if (after == TO_TOURNAMENT) {
          backToTournament();
        } else if (after == AGAIN) {
          // The next match of a series, or the same mission anew: a series of one, started again.
          if (series.winner() >= 0) {
            series = new Series(setup.winsNeeded());
          }
          startMatch();
        } else if (after == TO_MENU) {
          match = null;
          go(State.MAIN);
        } else {
          // On to a mission the win opened: its briefing first, as from the setup.
          setup.level = after;
          series = new Series(setup.winsNeeded());
          match = null;
          board.show(mission(setup.level).briefing());
          go(State.BRIEFING);
        }
      }
      case SETTINGS -> {
        int players = InputMapper.PLAYERS;
        if (row >= SettingsEditor.CONTROLS_FIRST && row < SettingsEditor.CONTROLS_FIRST + players) {
          controlsPlayer = row - SettingsEditor.CONTROLS_FIRST;
          go(State.CONTROLS);
        } else if (row == SettingsEditor.CONTROLS_FIRST + players) {
          go(State.KEY_TEST);
        } else if (row == SettingsEditor.CONTROLS_FIRST + players + 2) {
          back();
        } else {
          change(row, 1);
        }
      }
      case CONTROLS -> {
        List<MenuRow> rows = rows();
        if (row == rows.size() - 1) {
          back();
        } else if (row >= 2) {
          rebinding = ACTIONS.get(row - 2);
          state = State.REBIND;
          input.clearPresses();
        } else {
          change(row, 1);
        }
      }
      case FAILED -> quit = true;
      default -> {}
    }
  }

  /**
   * Stops the duel behind the main menu; it plays again, on the next level, once the main menu is
   * drawn anew.
   */
  private void stopDemo() {
    if (demo != null) {
      demo.stop();
    }
    menuDrawn = false;
  }

  /**
   * The panes of the duel of bots behind the main menu (FX_R16.13, docs/adr/0133).
   *
   * @param width the window's width in pixels
   * @param height the window's height in pixels
   * @return the panes, the world only; empty when none is played
   */
  public List<GamePane> demoPanes(int width, int height) {
    return demo == null || state != State.MAIN ? List.of() : demo.panes(width, height);
  }

  private void back() {
    switch (state) {
      case SETUP -> go(State.MAIN);
      case BRIEFING -> go(State.SETUP);
      case PAUSE -> resume();
      case SETTINGS -> {
        store.save(settings);
        input = new InputMapper(settings, input.padInUse());
        go(State.MAIN);
      }
      case CONTROLS, KEY_TEST -> {
        int row = state == State.CONTROLS ? SettingsEditor.CONTROLS_FIRST + controlsPlayer : 0;
        go(State.SETTINGS);
        for (int i = 0; i < row; i++) {
          list.move(rows(), 1);
        }
      }
      case FAILED -> quit = true;
      case PROFILES -> go(State.MAIN);
      case PROFILE, RANKING -> go(State.PROFILES);
      case CREDITS -> go(State.MAIN);
      case TOURNAMENT_SETUP, TOURNAMENT -> go(State.MAIN);
      default -> {}
    }
  }

  private void resume() {
    match.match.setPaused(false);
    state = State.MATCH;
    input.clearPresses();
  }

  /**
   * Starts a test play of the level being edited, from a world point (FX_R11.01), or from a
   * checkpoint an earlier test play saved (FX_R11.28).
   */
  private void startTestPlay(Point from, GameMatch.Checkpoint resume) {
    // The ship class being built, when the test play was asked for with the ship tool in hand.
    ShipDef ship = editor.takeTestShip();
    try {
      match =
          new GameMatch(
              data,
              editor.testLevel(from),
              editor.mission(),
              resume != null ? resume.difficulty() : editor.testDifficulty(),
              input,
              settings,
              texts(),
              from,
              resume,
              ship == null ? data.fighter : ship);
    } catch (IllegalArgumentException | FormatException e) {
      failed(e);
      return;
    }
    testPlay = true;
    hearMatch();
    go(State.MATCH);
  }

  /**
   * Tells the sound of the match that begins: its players, the level's music (FX_R15.06) and the
   * soft limit of speed of its rules (FX_R14.15).
   */
  private void hearMatch() {
    if (audio != null) {
      audio.match(
          match.players.size(),
          match.level.music(),
          match.rules.softCap() ? data.tuning.value("speed.softCap") : Double.POSITIVE_INFINITY);
    }
  }

  /** Passes on to the editor, and to the log, why a test play could not start. */
  private void failed(RuntimeException e) {
    environment.logger().log(System.Logger.Level.WARNING, "provspelet kunde inte börja", e);
    editor.testRefused(List.of(e.getMessage() != null ? e.getMessage() : e.toString()));
  }

  /** Back from a test play to the editor, as it was, with the checkpoint it saved. */
  private void endTestPlay() {
    editor.testEnded(match.checkpoint());
    audio.stopAll();
    match = null;
    testPlay = false;
    go(State.EDITOR);
  }

  /**
   * Reads the player's own ship classes again, after the editor saved one, so that the setup offers
   * it at once (FX_R11.20).
   */
  private void reloadOwnShips() {
    data.dropOwnClasses();
    brokenOwnShips.clear();
    loadOwnShips(data, environment);
    // The setup keeps the players' choices where it can; its list of classes changes.
    setup.carry(data.classes);
  }

  /**
   * Reads the player's own levels again, after the editor saved one, so that the setup offers it at
   * once.
   */
  private void reloadOwnLevels() {
    data.dropOwnLevels();
    brokenOwnLevels.clear();
    loadOwnLevels(data, environment);
    // The setup keeps the player's choices; only its lists of levels change (spelprov W5, F2).
    setup.relist(data.levelNames("duel"), data.levelNames("race"), data.levelNames("waves"));
    setup.ownFrom(shippedOf(data, "duel"), shippedOf(data, "race"), shippedOf(data, "waves"));
  }

  private void startMatch() {
    // The players with a profile play with its keys (FX_R13.09); the settings stay as they are.
    List<ProfilesDef.Profile> seated = seatedProfiles();
    List<ProfilesDef.Profile> keyed = keyedProfiles();
    List<SettingsDef.PlayerControlsDef> controls = new ArrayList<>(settings.players());
    for (int p = 0; p < keyed.size(); p++) {
      if (keyed.get(p) != null) {
        controls.set(p, keyed.get(p).controls());
      }
    }
    // A profile made before an action came has no key for it, as an older settings file has not:
    // it flies with the shipped key where no one seated has that key (docs/adr/0068, 0070).
    input =
        new InputMapper(
            SettingsEditor.withMissingKeys(
                SettingsEditor.withPlayers(settings, controls), data.shippedSettings),
            input.padInUse());
    missionPlayer = progressPlayer();
    match = new GameMatch(data, setup, input, settings, environment.build(), texts(), seated);
    wearLooks(seated);
    showGhost();
    hearMatch();
    go(State.MATCH);
  }

  // ---- The ranking and the tournament (FX_R13.11, FX_R13.07, docs/adr/0082) ----

  /** The named bots, in order (FX_R12.09). */
  private static List<String> botNames(GameData data) {
    List<String> names = new ArrayList<>();
    for (var bot : data.personalities.bots()) {
      names.add(bot.name());
    }
    return names;
  }

  /** The place among the duel's levels of a level's file; -1 when the game has it not. */
  private int duelLevel(String path) {
    int index = data.levelPaths.indexOf(path);
    return index < 0 ? -1 : data.levelsFor(MatchSetup.DUEL).indexOf(index);
  }

  /**
   * Tells whether the game has the level, rule set, bots' level and named bots a tournament names.
   */
  private boolean playable(TournamentDef t) {
    boolean bots = true;
    for (TournamentDef.Entrant e : t.entrants()) {
      bots &= !TournamentDef.BOT.equals(e.kind()) || botNames(data).contains(e.name());
    }
    return bots
        && duelLevel(t.level()) >= 0
        && GameData.RULE_SETS.contains(t.rules())
        && DuelSetup.BOT_LEVELS.contains(t.botLevel());
  }

  /** Rates a match that ended between the profiles that played it on different sides. */
  private void keepRanking() {
    List<String> names = new ArrayList<>();
    List<Integer> sides = new ArrayList<>();
    for (int slot = 0; slot < match.players.size(); slot++) {
      int chosen = setup.profileOf(match.players.get(slot));
      if (chosen >= 0 && !match.bots.get(slot)) {
        names.add(profiles.get(chosen).name());
        sides.add(match.view().status(slot).team());
      }
    }
    ranking.afterMatch(names, sides, match.view().match().winner());
  }

  /** Starts the tournament's next match, between its two entrants in the first two seats. */
  private void playTournamentMatch() {
    TournamentDef t = tournament.current();
    int[] next = Tournament.next(t);
    DuelSetup pairing = makeSetup(data);
    pairing.offer(profileNames());
    DuelSetup.Seat[] seats = new DuelSetup.Seat[2];
    int[] seated = new int[2];
    String[] bots = new String[2];
    for (int k = 0; k < 2; k++) {
      TournamentDef.Entrant e = t.entrants().get(next[k]);
      boolean bot = TournamentDef.BOT.equals(e.kind());
      seats[k] = bot ? DuelSetup.Seat.BOT : DuelSetup.Seat.PERSON;
      // A profile taken away since the tournament began plays as a guest.
      seated[k] = TournamentDef.PROFILE.equals(e.kind()) ? profileIndex(e.name()) : -1;
      bots[k] = bot ? e.name() : null;
    }
    pairing.tournamentMatch(
        duelLevel(t.level()),
        GameData.RULE_SETS.indexOf(t.rules()),
        seats,
        seated,
        bots,
        DuelSetup.BOT_LEVELS.indexOf(t.botLevel()));
    ownSetup = setup;
    setup = pairing;
    String clash = keyClash();
    if (!clash.isEmpty()) {
      setup = ownSetup;
      ownSetup = null;
      message = clash;
      return;
    }
    message = "";
    series = new Series(1);
    startMatch();
  }

  /** Keeps a tournament's match that ended, by the side that won it. */
  private void keepTournamentMatch() {
    if (ownSetup == null) {
      return;
    }
    int[] next = Tournament.next(tournament.current());
    int side = match.view().match().winner();
    int winner = TournamentDef.Result.DRAW;
    for (int k = 0; k < 2; k++) {
      winner = side >= 0 && match.view().status(k).team() == side ? next[k] : winner;
    }
    tournament.played(winner);
  }

  /** Leaves a tournament's match, played or not, for the tournament's table. */
  private void backToTournament() {
    setup = ownSetup;
    ownSetup = null;
    match = null;
    go(State.TOURNAMENT);
  }

  /**
   * The profiles whose keys the players fly with: those seated, but in a tournament's match none,
   * so that its two seats fly with the keys of players 1 and 2 of the settings (docs/adr/0082).
   */
  private List<ProfilesDef.Profile> keyedProfiles() {
    return ownSetup != null
        ? java.util.Collections.nCopies(DuelSetup.SEATS, null)
        : seatedProfiles();
  }

  /** A profile's place by its name, whatever its case; -1 when there is none by that name. */
  private int profileIndex(String name) {
    List<String> names = profileNames();
    for (int i = 0; i < names.size(); i++) {
      if (names.get(i).equalsIgnoreCase(name)) {
        return i;
      }
    }
    return -1;
  }

  /** Each player's profile in the setup, or null for a guest, a bot or no one. */
  private List<ProfilesDef.Profile> seatedProfiles() {
    List<ProfilesDef.Profile> seated = new ArrayList<>();
    for (int p = 0; p < 4; p++) {
      int chosen = setup.profileOf(p);
      seated.add(chosen < 0 ? null : profiles.get(chosen));
    }
    return seated;
  }

  /**
   * What keeps two people from playing on one keyboard: a key that both their keys name. Empty when
   * nothing does.
   */
  private String keyClash() {
    List<ProfilesDef.Profile> seated = keyedProfiles();
    List<Integer> people = new ArrayList<>();
    for (int p : setup.players()) {
      if (setup.seats[p] == DuelSetup.Seat.PERSON) {
        people.add(p);
      }
    }
    for (int a = 0; a < people.size(); a++) {
      for (int b = a + 1; b < people.size(); b++) {
        SettingsDef.PlayerControlsDef first = controlsOf(people.get(a), seated);
        SettingsDef.PlayerControlsDef second = controlsOf(people.get(b), seated);
        if (!first.device().equals("keyboard") || !second.device().equals("keyboard")) {
          continue;
        }
        for (String key : first.keys().values()) {
          if (second.keys().containsValue(key)) {
            return texts().format("setup.keyClash", people.get(a) + 1, people.get(b) + 1, key);
          }
        }
      }
    }
    return "";
  }

  private SettingsDef.PlayerControlsDef controlsOf(int player, List<ProfilesDef.Profile> seated) {
    return seated.get(player) != null
        ? seated.get(player).controls()
        : settings.players().get(player);
  }

  /** Adds what each player with a profile did in the match that ended to the profile. */
  private void keepProfileStats() {
    List<PlayerStats> stats = match.stats.players();
    for (int slot = 0; slot < match.players.size(); slot++) {
      int chosen = setup.profileOf(match.players.get(slot));
      if (chosen < 0 || match.bots.get(slot)) {
        continue;
      }
      PlayerStats s = stats.get(slot);
      boolean won = match.view().match().winner() == match.view().status(slot).team();
      profiles.record(
          chosen,
          new ProfilesDef.Stats(
              1,
              won ? 1 : 0,
              s.shotsFired(),
              s.hits(),
              s.kills(),
              s.losses(),
              s.ownCrashes(),
              s.flightSeconds(),
              // The points of the match's aerobatics, which unlock looks (FX_R13.12).
              match.picture.stuntPoints(slot)));
    }
  }

  /** The stars a profile's player has won in the game's missions, which unlock looks. */
  private int stars(ProfilesDef.Profile profile) {
    return progress.allStars(profile.name(), data.missionPaths);
  }

  /**
   * Dresses each seat with a profile in the looks it has chosen and unlocked, and every other seat
   * in the standard looks (FX_R13.12, docs/adr/0106).
   */
  private void wearLooks(List<ProfilesDef.Profile> seated) {
    List<ProfilesDef.Look> worn = new ArrayList<>();
    for (int player : match.players) {
      ProfilesDef.Profile profile = player < seated.size() ? seated.get(player) : null;
      worn.add(
          profile == null
              ? ProfilesDef.Look.STANDARD
              : data.looks.worn(profile.look(), stars(profile), profile.stats().stuntPoints()));
    }
    match.picture.wear(worn);
  }

  /** The kind of look each of the profile page's rows of looks chooses, from its first. */
  private static final int FIRST_LOOK_ROW = 3;

  /** The profile page's row that removes the profile: after a row for each kind of look. */
  private static final int DELETE_ROW = 6;

  /** The name of a look in the language in force; every key is named whole (TextKeysTest). */
  static String lookWord(Texts texts, String kind, String id) {
    return texts.get(
        switch (kind) {
          case LooksDef.SHAPE ->
              switch (id) {
                case ProfilesDef.FINS -> "look.shape.fins";
                case ProfilesDef.SPINE -> "look.shape.spine";
                default -> "look.shape.standard";
              };
          case LooksDef.FLAME ->
              switch (id) {
                case ProfilesDef.WHITE_FLAME -> "look.flame.white";
                case ProfilesDef.OWN_FLAME -> "look.flame.player";
                default -> "look.flame.standard";
              };
          default ->
              switch (id) {
                case ProfilesDef.RING -> "look.explosion.ring";
                case ProfilesDef.EMBERS -> "look.explosion.embers";
                default -> "look.explosion.standard";
              };
        });
  }

  /** The line of a profile's page that tells the next look to unlock, or that all are open. */
  private String nextLookLine(Texts texts, ProfilesDef.Profile p) {
    LooksDef.Look next = data.looks.next(stars(p), p.stats().stuntPoints());
    return next == null
        ? texts.get("profile.allLooks")
        : texts.format(
            "profile.nextLook",
            lookWord(texts, next.kind(), next.id()),
            next.stars(),
            next.stunts());
  }

  /**
   * Keeps a won mission, with its stars, in the progress of the player who flew it: the first
   * seat's profile, or the player without one (FX_R10.11, FX_R13.09).
   */
  private void keepProgress() {
    if (match.mission != null && match.view().mission().won()) {
      progress.win(missionPlayer, match.missionPath, match.view().mission().stars());
    }
  }

  /**
   * Whose progress the mission setup shows and a win adds to: the profile of the first seat that
   * plays, by its name, or empty for the player without one (FX_R13.09).
   */
  private String progressPlayer() {
    List<Integer> playing = setup.players();
    int chosen = playing.isEmpty() ? -1 : setup.profileOf(playing.get(0));
    return chosen < 0 ? "" : profiles.get(chosen).name();
  }

  /** The missions still to win before the mission chosen is open; none when it is. */
  private List<String> stillToWin() {
    String path = data.missionPaths.get(setup.level);
    return progress.stillToWin(data.campaignOf(path), progressPlayer(), path);
  }

  /** The names of missions, by their files. */
  private String missionNames(List<String> paths) {
    List<String> names = new ArrayList<>();
    for (String path : paths) {
      names.add(mission(data.missionPaths.indexOf(path)).name());
    }
    return String.join(", ", names);
  }

  /**
   * The setup's rows in the mode Mission: the mission's row says whether it is locked, or shows the
   * best stars it has earned; a locked mission cannot be started (FX_R10.11, FX_R13.06).
   */
  private List<MenuRow> missionRows(Texts texts) {
    List<MenuRow> rows = new ArrayList<>(setup.rows(texts));
    MenuRow row = rows.get(1);
    String name = mission(setup.level).name();
    int stars = progress.stars(progressPlayer(), data.missionPaths.get(setup.level));
    int of = data.missions.get(setup.level).stars().size();
    // The name is cut before the lock or the stars are, so that they are in view whatever its
    // length, clear of the campaign beside the rows.
    double room = ScreenLayout.Menu.valueRoom();
    TextMetrics.Face face = TextMetrics.Face.HEADING;
    String marks = Stars.marks(stars, of);
    String value =
        !stillToWin().isEmpty()
            ? texts.format(
                "setup.lockedMission",
                TextMetrics.fit(
                    face,
                    name,
                    room - TextMetrics.width(face, texts.format("setup.lockedMission", ""))))
            : stars != Progress.NOT_WON && of > 0
                ? texts.format(
                    "setup.missionStars",
                    TextMetrics.fit(
                        face,
                        name,
                        room
                            - TextMetrics.width(
                                face, texts.format("setup.missionStars", "", marks))),
                    marks)
                : TextMetrics.fit(face, name, room);
    rows.set(1, new MenuRow(row.label(), value, row.enabled(), row.kind(), row.group()));
    if (!stillToWin().isEmpty()) {
      int start = setup.startRow();
      MenuRow locked = rows.get(start);
      rows.set(
          start,
          new MenuRow(
              locked.label(),
              texts.get("setup.lockedStart"),
              false,
              locked.kind(),
              locked.group()));
    }
    return rows;
  }

  /**
   * Beside the setup's rows: the campaign of the mission chosen, its missions in order, each with
   * its best stars or what is still to win before it opens, and the chosen one marked (FX_R10.11,
   * FX_R13.06). The list is fitted to the window: a campaign longer than the room beside the rows
   * shows the missions round the chosen one ({@link CampaignList}). Under the list stand the star
   * limits of the mission chosen ({@link #starLimitLines}).
   */
  private List<String> campaignLines(Texts texts, int room, double width) {
    String chosen = data.missionPaths.get(setup.level);
    var campaign = data.campaignOf(chosen);
    String player = progressPlayer();
    List<String> lines = new ArrayList<>();
    int at = 0;
    for (int m = 0; m < campaign.missions().size(); m++) {
      String path = campaign.missions().get(m).mission();
      var mission = mission(data.missionPaths.indexOf(path));
      List<String> missing = progress.stillToWin(campaign, player, path);
      String line =
          missing.isEmpty()
              ? texts.format(
                  "campaign.open",
                  m + 1,
                  mission.name(),
                  Stars.marks(Math.max(0, progress.stars(player, path)), mission.stars().size()))
              : texts.format("campaign.locked", m + 1, mission.name(), missionNames(missing));
      lines.add(line.stripTrailing());
      at = path.equals(chosen) ? m : at;
    }
    // The chosen mission's star limits stand under the list, when there is room for them and
    // for some of the list (docs/adr/0078).
    // The limits on the fuel and the damage are the mission's times the players (FX_R09.12).
    List<String> limits =
        starLimitLines(
            texts,
            Stars.forPlayers(
                data.missions.get(setup.level).stars(), Math.max(1, setup.players().size())),
            width);
    if (room - limits.size() < LIST_LINES) {
      limits = List.of();
    }
    List<String> beside =
        new ArrayList<>(
            CampaignList.lines(
                texts,
                texts.format("campaign.title", campaignWord(campaign, "name")),
                campaignWord(campaign, "description"),
                lines,
                at,
                room - limits.size(),
                width));
    beside.addAll(limits);
    return beside;
  }

  /**
   * The fewest lines the campaign's list keeps beside the setup's rows before the star limits are
   * left out: its heading, the mission chosen, and the lines that say how many lie above and below.
   */
  private static final int LIST_LINES = 4;

  /** How far a star's line stands in under the limits' heading, as a mission under its campaign. */
  private static final String INDENT = "  ";

  /**
   * The star limits of a mission as the setup shows them beside its rows (FX_R13.06,
   * docs/adr/0078): an empty line, a heading, and a line for each star that has a limit, with the
   * star's marks and the most time, fuel and damage it allows. A star without a limit is earned by
   * a win and has no line; a mission with no limit at all has no lines.
   */
  private static List<String> starLimitLines(
      Texts texts, List<MissionDef.Star> stars, double width) {
    List<String> lines = new ArrayList<>();
    int[] decimals = Stars.decimals(stars);
    for (int s = 0; s < stars.size(); s++) {
      String limits = Stars.limits(texts, stars.get(s), decimals);
      if (!limits.isEmpty()) {
        String line = texts.format("setup.starLimit", Stars.marks(s + 1, stars.size()), limits);
        lines.add(INDENT + TextMetrics.fit(line, width - TextMetrics.width(INDENT)));
      }
    }
    if (!lines.isEmpty()) {
      lines.add(0, TextMetrics.fit(texts.get("setup.starLimits"), width));
      lines.add(0, "");
    }
    return lines;
  }

  /**
   * The text of a profile's colour. The profile file names the four colours as they were before
   * style B, green, yellow, white and red, which now stand for the colours of players 1 to 4: mint,
   * yellow, rose and indigo (docs/adr/0100); the file keeps its words, so that no profile changes.
   */
  private static String colourKey(String colour) {
    return switch (colour) {
      case "yellow" -> "colour.yellow";
      case "white" -> "colour.rose";
      case "red" -> "colour.indigo";
      default -> "colour.mint";
    };
  }

  /** The profiles' names, in order. */
  private List<String> profileNames() {
    List<String> names = new ArrayList<>();
    for (ProfilesDef.Profile p : profiles.all()) {
      names.add(p.name());
    }
    return names;
  }

  /**
   * Takes the keys typed while a profile is named: letters, digits and spaces, Backspace to take
   * one back, Enter to keep the name and Escape to leave it as it was.
   */
  private void typeName() {
    String key = input.takeKeyPress();
    input.clearPresses();
    if (key == null) {
      return;
    }
    switch (key) {
      case "Escape" -> go(profileIndex < 0 ? State.PROFILES : State.PROFILE);
      case "Enter" -> keepName();
      case "Delete", "Backspace" -> {
        if (nameBuffer.length() > 0) {
          nameBuffer.setLength(nameBuffer.length() - 1);
        }
      }
      case "Space" -> {
        if (nameBuffer.length() > 0 && nameBuffer.length() < ProfileStore.NAME_LENGTH) {
          nameBuffer.append(' ');
        }
      }
      default -> {
        if (key.length() == 1
            && Character.isLetterOrDigit(key.charAt(0))
            && nameBuffer.length() < ProfileStore.NAME_LENGTH) {
          boolean starts =
              nameBuffer.length() == 0 || nameBuffer.charAt(nameBuffer.length() - 1) == ' ';
          nameBuffer.append(starts ? key : key.toLowerCase(java.util.Locale.ROOT));
        }
      }
    }
  }

  private void keepName() {
    String name = nameBuffer.toString().trim();
    if (name.isEmpty()) {
      return;
    }
    if (profiles.taken(name, profileIndex)) {
      message = texts().get("name.taken");
      return;
    }
    if (profileIndex < 0) {
      profileIndex = profiles.add(name, settings.players().get(0));
    } else {
      ProfilesDef.Profile p = profiles.get(profileIndex);
      profiles.set(
          profileIndex,
          new ProfilesDef.Profile(name, p.colour(), p.controls(), p.stats(), p.look()));
      // The profile's wins, its place on the ranking list, its place in a tournament under way and
      // the ghosts of its best laps keep to it under its new name (FX_R13.09, FX_R09.06).
      progress.rename(p.name(), name);
      ranking.rename(p.name(), name);
      tournament.rename(p.name(), name);
      bestTimes.rename(p.name(), name);
    }
    keysFrom = 0;
    go(State.PROFILE);
  }

  private final ProfileStore profiles;

  /** The profile shown, or -1 while a new one is being named. */
  private int profileIndex = -1;

  /** The name being typed. */
  private final StringBuilder nameBuffer = new StringBuilder();

  /** Which player's keys the profile's page offers to take, 0 to 3. */
  private int keysFrom;

  /** The gamepad of the player whose controls are shown, 1 to 4, or 0 for the keyboard. */
  private int controlsPad() {
    String device = settings.players().get(controlsPlayer).device();
    return device.startsWith("gamepad") ? Integer.parseInt(device.substring(7)) : 0;
  }

  private void rebind() {
    int pad = controlsPad();
    if (pad > 0) {
      rebindPad(pad);
      return;
    }
    String key = input.takeKeyPress();
    if (key == null) {
      return;
    }
    if (key.equals("Escape")) {
      message = "";
    } else {
      SettingsDef changed = SettingsEditor.bind(settings, controlsPlayer, rebinding, key);
      if (changed == null) {
        message = texts().format("rebind.taken", key);
      } else {
        applyControls(changed);
        message =
            texts().format("rebind.done", texts().get(SettingsEditor.actionKey(rebinding)), key);
      }
    }
    state = State.CONTROLS;
    input.clearPresses();
  }

  /**
   * Takes the next button of the player's gamepad for the action being changed (FX_R02.05,
   * docs/adr/0133), as {@link #rebind()} takes the next key; Start or Escape cancels.
   */
  private void rebindPad(int pad) {
    if (input.takeMenuPress(MenuKey.BACK)) {
      message = "";
    } else {
      PadControl button = input.takePadPress(pad);
      if (button == null) {
        return;
      }
      String name = texts().get(SettingsEditor.padKey(button));
      SettingsDef changed = SettingsEditor.bindPad(settings, controlsPlayer, rebinding, button);
      if (changed == null) {
        message = texts().format("rebind.padTaken", name);
      } else {
        applyControls(changed);
        message =
            texts().format("rebind.done", texts().get(SettingsEditor.actionKey(rebinding)), name);
      }
    }
    state = State.CONTROLS;
    input.clearPresses();
  }

  /** In {@link #afterResults()}: back to the main menu. */
  private static final int TO_MENU = -1;

  /** In {@link #afterResults()}: the match again, with the same setup. */
  private static final int AGAIN = -2;

  /** In {@link #afterResults()}: back to the table of the tournament the match was of. */
  private static final int TO_TOURNAMENT = -3;

  /**
   * What each row of the results leads to, in the rows' order: {@link #TO_MENU}, {@link #AGAIN}, or
   * the index of a mission to go on to. A duel, a race or the waves has the next match while the
   * series is undecided (FX_R13.03). A mission (docs/adr/0078) is tried again after a loss; after a
   * win it has a row for each mission of its campaign that this mission opens and that is open to
   * the player now, in the campaign's order, and can be flown again, for more stars.
   */
  private List<Integer> afterResults() {
    List<Integer> after = new ArrayList<>();
    if (ownSetup != null) {
      // A tournament's match is one match, played once: on to its table (docs/adr/0082).
      return List.of(TO_TOURNAMENT);
    }
    if (match.mission == null) {
      if (series.winner() < 0) {
        after.add(AGAIN);
      }
    } else {
      if (match.view().mission().won()) {
        var campaign = data.campaignOf(match.missionPath);
        for (var entry : campaign.missions()) {
          if (entry.after().contains(match.missionPath)
              && progress.stillToWin(campaign, missionPlayer, entry.mission()).isEmpty()) {
            after.add(data.missionPaths.indexOf(entry.mission()));
          }
        }
      }
      after.add(AGAIN);
    }
    after.add(TO_MENU);
    return after;
  }

  /** The text of a row of the results, by what it leads to ({@link #afterResults()}). */
  private String resultRow(int after) {
    if (after == TO_MENU) {
      return "results.menu";
    }
    if (after == TO_TOURNAMENT) {
      return "results.tournament";
    }
    if (after != AGAIN) {
      return "results.nextMission";
    }
    if (match.mission == null) {
      return "results.next";
    }
    return match.view().mission().won() ? "results.again" : "results.retry";
  }

  private List<MenuRow> rows() {
    Texts texts = texts();
    return switch (state) {
      case MAIN ->
          List.of(
              new MenuRow(texts.get("main.play"), "", true),
              new MenuRow(texts.get("main.tournament"), "", true),
              new MenuRow(texts.get("main.lab"), "", true),
              new MenuRow(texts.get("main.editor"), "", true),
              new MenuRow(texts.get("main.settings"), "", true),
              new MenuRow(texts.get("main.profiles"), "", true),
              new MenuRow(texts.get("main.credits"), "", true),
              new MenuRow(texts.get("menu.quit"), "", true));
      case SETUP -> setup.mission() ? missionRows(texts) : setup.rows(texts);
      case PAUSE ->
          match.mission != null
              ? List.of(
                  new MenuRow(texts.get("pause.resume"), "", true),
                  new MenuRow(texts.get("pause.restart"), "", true),
                  new MenuRow(texts.get("pause.abandon"), "", true))
              : List.of(
                  new MenuRow(texts.get("pause.resume"), "", true),
                  new MenuRow(texts.get("pause.abandon"), "", true));
      case RESULTS -> {
        List<MenuRow> rows = new ArrayList<>();
        for (int after : afterResults()) {
          // A mission to go on to is named on its row.
          String value = after >= 0 ? mission(after).name() : "";
          rows.add(new MenuRow(texts.get(resultRow(after)), value, true));
        }
        yield rows;
      }
      case SETTINGS -> SettingsEditor.rows(settings, texts);
      case CONTROLS, REBIND -> SettingsEditor.controlRows(settings, input, controlsPlayer, texts);
      case FAILED -> List.of(new MenuRow(texts.get("menu.quit"), "", true));
      case PROFILES -> {
        List<MenuRow> rows = new ArrayList<>();
        for (String name : profileNames()) {
          rows.add(new MenuRow(name, "", true));
        }
        rows.add(new MenuRow(texts.get("profiles.new"), "", true));
        rows.add(new MenuRow(texts.get("profiles.ranking"), "", true));
        yield rows;
      }
      case RANKING, CREDITS -> List.of(new MenuRow(texts.get("menu.back"), "", true));
      case TOURNAMENT_SETUP ->
          tournamentMenu.rows(
              texts,
              data.levelNames(MatchSetup.DUEL),
              data.ruleNames(),
              profileNames(),
              botNames(data));
      case TOURNAMENT -> TournamentMenu.tableRows(texts, tournament.current());
      case PROFILE -> {
        ProfilesDef.Profile p = profiles.get(profileIndex);
        // The colour, the keys to take and the looks are changed with left and right
        // (docs/adr/0125); the name opens its page and the last row deletes.
        MenuRow.Kind setting = MenuRow.Kind.SETTING;
        yield List.of(
            new MenuRow(texts.get("profile.name"), p.name(), true),
            new MenuRow(texts.get("profile.colour"), texts.get(colourKey(p.colour())), true)
                .as(setting),
            new MenuRow(texts.get("profile.keysFrom"), Integer.toString(keysFrom + 1), true)
                .as(setting),
            new MenuRow(
                    texts.get("profile.shape"),
                    lookWord(texts, LooksDef.SHAPE, p.look().shape()),
                    true)
                .as(setting),
            new MenuRow(
                    texts.get("profile.flame"),
                    lookWord(texts, LooksDef.FLAME, p.look().flame()),
                    true)
                .as(setting),
            new MenuRow(
                    texts.get("profile.explosion"),
                    lookWord(texts, LooksDef.EXPLOSION, p.look().explosion()),
                    true)
                .as(setting),
            new MenuRow(texts.get("profile.delete"), "", true));
      }
      case BRIEFING -> List.of(new MenuRow(texts.get("briefing.start"), "", true));
      case MATCH, KEY_TEST, NAME, EDITOR -> List.of();
    };
  }

  /**
   * The menu to show now in a window of the size the game opens with.
   *
   * @return the menu, or null while a match is played
   */
  public MenuScreen menu() {
    return menu(ScreenLayout.REFERENCE_WIDTH, ScreenLayout.REFERENCE_HEIGHT);
  }

  /**
   * The menu to show now, in the language in force (FX_R16.09), with its lists fitted to the window
   * it is shown in.
   *
   * @param width the window's width in pixels
   * @param height the window's height in pixels
   * @return the menu, or null while a match is played
   */
  public MenuScreen menu(int width, int height) {
    if (state == State.MATCH || state == State.EDITOR) {
      return null;
    }
    shownWidth = width;
    shownHeight = height;
    return view(width, height).screen();
  }

  /**
   * A menu as shown in a window, and how much of its text stands above and below what is shown.
   *
   * @param screen what is shown
   * @param above how many lines or rows stand above what is shown
   * @param below how many stand below it
   * @param read how far the player has read on to show this
   * @param latestFirst whether the text shows its latest lines first, as the briefing's board does
   */
  private record View(MenuScreen screen, int above, int below, int read, boolean latestFirst) {
    View(MenuScreen screen) {
      this(screen, 0, 0, 0, false);
    }
  }

  /**
   * The menu shown now, fitted to a window (FX_R16.18, docs/adr/0103 and its addendum of
   * 2026-12-11). Every line is whole: a line wider than the window is wrapped at its words. What
   * the window has no room for is read on to with the keys: the lines under the rows scroll when
   * there is room for some of them, and otherwise the rows, and the lines after them, scroll as one
   * list. Nothing is left out where the player cannot reach it.
   */
  private View view(int width, int height) {
    Texts texts = texts();
    List<MenuRow> rows = rows();
    int selected = rows.isEmpty() ? -1 : list.selected(rows);
    ScreenLayout.Menu layout = new ScreenLayout.Menu(width, height, settings().textScale());
    MenuScreen menu = menu(texts, rows, selected, layout);
    MenuScreen cards = cards(menu, width, height, settings().textScale());
    if (cards != null && MenuLook.inCards(cards, width, height, settings().textScale())) {
      return new View(cards);
    }
    List<String> lines =
        whole(menu.lines(), menu.side().isEmpty() ? layout.lineRoom() : layout.lineRoomBeside());
    int used = lines.size();
    while (used > 0 && lines.get(used - 1).isEmpty()) {
      used--;
    }
    int shownRows = MenuLook.shown(rows, menu.groups());
    int room = layout.linesUnder(shownRows);
    if (shownRows > layout.rowsRoom() || (used > room && room < LEAST_READ)) {
      if (state == State.SETUP && setup.mission()) {
        // The campaign follows the rows whole, in the width of the list, whatever room there was
        // beside them.
        menu =
            new MenuScreen(
                menu.title(),
                rows,
                selected,
                menu.lines(),
                menu.help(),
                campaignLines(texts, WHOLE_CAMPAIGN, layout.rowTextRoom()),
                menu.groups());
      }
      return scrolled(menu, layout, texts);
    }
    if (used <= room) {
      return new View(
          new MenuScreen(
              menu.title(), rows, selected, lines, menu.help(), menu.side(), menu.groups()));
    }
    return readable(menu, lines.subList(0, used), room, texts);
  }

  /**
   * A menu as it is shown in panels side by side where they fit (docs/adr/0125): the setup with the
   * level's description whole under the match's panel, which the composer wraps to its width, and
   * no text beside the rows. A mission's setup keeps its list, with the campaign beside it. Null
   * for a menu whose rows stand in no groups.
   */
  private MenuScreen cards(MenuScreen menu, int width, int height, double textScale) {
    if (menu.groups().isEmpty() || (state == State.SETUP && setup.mission())) {
      return null;
    }
    if (state != State.SETUP) {
      return menu.side().isEmpty() ? menu : null;
    }
    List<String> lines =
        new ArrayList<>(evenly(levelDescription(), MenuLook.lineRoom(width, height, textScale)));
    if (!message.isEmpty()) {
      lines.add("");
      lines.add(message);
    }
    return new MenuScreen(
        menu.title(), menu.rows(), menu.selected(), lines, menu.help(), List.of(), menu.groups());
  }

  /** How many of the setup's rows the list shows (docs/adr/0125). */
  private int setupRows(List<MenuRow> rows, Texts texts) {
    return MenuLook.shown(rows, setup.groups(texts));
  }

  /** Room for every line of a campaign: more than a campaign has. */
  private static final int WHOLE_CAMPAIGN = 1000;

  /** The fewest lines under the rows worth reading on through: one, and a line above and below. */
  private static final int LEAST_READ = 3;

  /**
   * The lines, each no wider than a width: a wider one wrapped at its words. A row of a table is
   * kept whole: its table is made to fit when it is composed (docs/adr/0128).
   */
  private static List<String> whole(List<String> lines, double room) {
    List<String> whole = new ArrayList<>();
    for (String line : lines) {
      if (Table.isRow(line) || TextMetrics.width(line) <= room) {
        whole.add(line);
      } else {
        whole.addAll(TextFit.wrap(line, room));
      }
    }
    return whole;
  }

  /**
   * The lines under the rows when the window has room for some of them: a line that says how many
   * stand above, those that are read now, and one that says how many stand below. Down on the last
   * row reads on; Up reads back before it moves the choice. The briefing's board shows its latest
   * lines as it types them, and Up reads back from them. A message under the setup stays in view.
   */
  private View readable(MenuScreen menu, List<String> lines, int room, Texts texts) {
    boolean keep = state == State.SETUP && !message.isEmpty() && room > LEAST_READ;
    List<String> text = keep ? lines.subList(0, lines.size() - 1) : lines;
    int shown = room - 2 - (keep ? 1 : 0);
    int last = Math.max(0, text.size() - shown);
    int first = fromEnd() ? Math.max(0, last - readOn) : Math.min(last, readOn);
    int below = Math.max(0, text.size() - first - shown);
    List<String> visible = new ArrayList<>();
    visible.add(first > 0 ? texts.format("menu.above", first) : "");
    // Read on inside a table, its heading stays on top (docs/adr/0128).
    visible.addAll(Table.inView(text, first, Math.min(text.size(), first + shown)));
    visible.add(below > 0 ? texts.format("menu.below", below) : "");
    if (keep) {
      visible.add(lines.get(lines.size() - 1));
    }
    return new View(
        new MenuScreen(
            menu.title(),
            menu.rows(),
            menu.selected(),
            visible,
            menu.help(),
            menu.side(),
            menu.groups()),
        first,
        below,
        fromEnd() ? last - first : first,
        fromEnd());
  }

  /**
   * Whether the lines under the rows, read on through, show their latest lines first: the
   * briefing's board, as it types them.
   */
  private boolean fromEnd() {
    return state == State.BRIEFING;
  }

  /**
   * Reads on or back through text the window has no room for, as Up or Down asks: Down on the last
   * row reads on, and Up reads back before it moves the choice. On the briefing's board, which
   * shows its latest lines, Up on the first row reads back and Down towards them again.
   *
   * @return whether it read; if not, the key moves the choice
   */
  private boolean read(List<MenuRow> rows, int direction) {
    View view = view(shownWidth, shownHeight);
    int selected = list.selected(rows);
    boolean latest = view.latestFirst();
    boolean onward = latest ? direction < 0 : direction > 0;
    boolean atEnd = latest ? selected == firstEnabled(rows) : selected == lastEnabled(rows);
    int more = latest ? view.above() : view.below();
    if (onward && more > 0 && atEnd) {
      readOn = view.read() + 1;
      return true;
    }
    if (!onward && view.read() > 0) {
      readOn = view.read() - 1;
      return true;
    }
    readOn = 0;
    return false;
  }

  private static int firstEnabled(List<MenuRow> rows) {
    for (int r = 0; r < rows.size(); r++) {
      if (rows.get(r).enabled()) {
        return r;
      }
    }
    return -1;
  }

  private static int lastEnabled(List<MenuRow> rows) {
    for (int r = rows.size() - 1; r >= 0; r--) {
      if (rows.get(r).enabled()) {
        return r;
      }
    }
    return -1;
  }

  /**
   * A menu whose rows the window has no room for, as at a large text size in a small window
   * (FX_R16.18, docs/adr/0103): the rows round the selected one, a row that says how many stand
   * above and one how many below, which cannot be chosen. The text under and beside the rows
   * follows them in the same list, wrapped to the window, and is read on to with Down on the last
   * row (addendum 2026-12-11); before, it was left out.
   */
  private View scrolled(MenuScreen menu, ScreenLayout.Menu layout, Texts texts) {
    List<MenuRow> rows = menu.rows();
    List<MenuRow> all = new ArrayList<>(rows);
    double room = layout.rowTextRoom();
    for (List<String> text : List.of(menu.lines(), menu.side())) {
      List<String> lines = new ArrayList<>(whole(text, room));
      while (!lines.isEmpty() && lines.get(lines.size() - 1).isEmpty()) {
        lines.remove(lines.size() - 1);
      }
      if (!lines.isEmpty()) {
        all.add(new MenuRow("", "", false).as(MenuRow.Kind.TEXT));
      }
      for (String line : lines) {
        all.add(new MenuRow(line, "", false).as(MenuRow.Kind.TEXT));
      }
    }
    int selected = Math.max(0, menu.selected());
    // Room for the rows shown and the two that tell of the others.
    int shown = Math.max(1, layout.rowsRoom() - 2);
    int base = Math.max(0, Math.min(rows.size() - shown, selected - shown / 2));
    int first = Math.max(0, Math.min(all.size() - shown, base + readOn));
    int end = Math.min(all.size(), first + shown);
    List<MenuRow> visible = new ArrayList<>();
    visible.add(
        new MenuRow(first > 0 ? texts.format("menu.rowsAbove", first) : "", "", false)
            .as(MenuRow.Kind.TEXT));
    // Scrolled inside a table, its heading takes the first place in view (docs/adr/0128).
    List<String> labels = new ArrayList<>();
    for (MenuRow row : all) {
      labels.add(row.kind() == MenuRow.Kind.TEXT ? row.label() : "");
    }
    List<MenuRow> shownRows = Table.inView(all, labels, first, end);
    visible.addAll(shownRows);
    int below = all.size() - end;
    visible.add(
        new MenuRow(below > 0 ? texts.format("menu.rowsBelow", below) : "", "", false)
            .as(MenuRow.Kind.TEXT));
    boolean inView = menu.selected() >= first && menu.selected() < end;
    return new View(
        new MenuScreen(
            menu.title(),
            visible,
            inView ? menu.selected() - first + 1 : -1,
            List.of(),
            menu.help(),
            List.of(),
            menu.groups()),
        first,
        below,
        Math.max(0, first - base),
        false);
  }

  /**
   * What is drawn behind the menu shown now: the main menu's line art (docs/adr/0100), or, while
   * the duel of bots plays behind it, a dimming of the whole window (docs/adr/0133); and under a
   * menu shown over a match, the pause or the results, or over that duel, a backdrop round its text
   * (FX_R16.20, docs/adr/0103).
   *
   * @param width the window's width in pixels
   * @param height the window's height in pixels
   * @return the shapes, in the window's pixels
   */
  public DrawList menuArt(int width, int height) {
    boolean behind = state == State.MAIN && demo != null && demo.playing();
    DrawList art;
    if (behind) {
      // The duel behind the menu takes the line art's place, dimmed under the menu so that the
      // menu stands out over it (docs/adr/0133).
      art = new DrawList();
      art.add(new DrawList.Panel(0, 0, width, height, Palette.BACKGROUND, MenuDemo.DIM));
    } else {
      art = state == State.MAIN ? MenuArt.draw(width, height) : new DrawList();
    }
    InterfaceDrawing drawing = menuDrawing(width, height);
    if ((match != null || behind) && drawing != null) {
      art.add(
          Backdrops.menu(drawing, ScreenLayout.scale(height, settings().textScale()), backdrop));
    }
    return art;
  }

  /**
   * The menu shown now as it is drawn in the cockpit look (docs/adr/0125): its panels, bands, rules
   * and arrows, and its texts placed in their faces.
   *
   * @param width the window's width in pixels
   * @param height the window's height in pixels
   * @return the drawing, or null while a match is played
   */
  public InterfaceDrawing menuDrawing(int width, int height) {
    MenuScreen menu = menu(width, height);
    if (state == State.MAIN && menu != null) {
      menuDrawn = true;
    }
    return menu == null
        ? null
        : MenuLook.draw(menu, width, height, settings().textScale(), preview(menu));
  }

  /**
   * The picture beside the setup's panels (docs/adr/0129): the class of the ship of the player
   * whose ship row is chosen, or else the level chosen. None but in a match's setup.
   */
  private SetupPreview.Preview preview(MenuScreen menu) {
    if (state != State.SETUP || setup.mission()) {
      return null;
    }
    Texts texts = texts();
    if (menu.selected() >= 0 && menu.selected() < menu.rows().size()) {
      MenuRow row = menu.rows().get(menu.selected());
      // The players' cards follow the match's, one a seat (DuelSetup.groups).
      int player = row.group() - 1;
      if (row.label().equals(texts.get("setup.ship")) && player >= 0) {
        ShipDef ship = setup.shipOf(player);
        if (ship != null) {
          return SetupPreview.ship(
              ship, PlayerLook.COLOURS.get(player), DuelSetup.className(ship.id(), texts));
        }
      }
    }
    LevelDef level =
        data.levels.get(data.levelsFor(MatchSetup.levelMode(setup.modeName())).get(setup.level));
    return SetupPreview.level(level, texts.name(level.name()));
  }

  /**
   * How the interface's lines glow, as the world's do (FX_R16.16, docs/adr/0103).
   *
   * @return the glow of the tuning values
   */
  public Glow glow() {
    return glow;
  }

  private MenuScreen menu(Texts texts, List<MenuRow> rows, int selected, ScreenLayout.Menu layout) {
    return switch (state) {
      case MAIN ->
          new MenuScreen(
              texts.get("main.title"),
              rows,
              selected,
              notices(texts),
              help(texts, "help.choose", "help.choose.pad"));
      case SETUP ->
          new MenuScreen(
              texts.get(
                  switch (setup.modeName()) {
                    case MatchSetup.DUEL -> "setup.title";
                    case MatchSetup.WAVES -> "setup.wavesTitle";
                    case MatchSetup.MISSION -> "setup.missionTitle";
                    case MatchSetup.RACE, MatchSetup.RACE_FIRST -> "setup.raceTitle";
                    // A team mode's setup is titled by its mode (bildgranskare W8, D4).
                    default -> "setup." + setup.modeName();
                  }),
              rows,
              selected,
              besideTheRows(layout, setupRows(rows, texts))
                  ? List.of(message)
                  : setupLines(
                      setup.mission() && layout.sideRoom() >= SIDE_LEAST
                          ? layout.lineRoomBeside()
                          : layout.lineRoom()),
              help(texts, "help.change", "help.change.pad"),
              // Beside the rows only where there is room for a line of some length (docs/adr/0103).
              setup.mission() && layout.sideRoom() >= SIDE_LEAST
                  ? campaignLines(texts, layout.linesBeside(), layout.sideRoom())
                  : besideTheRows(layout, setupRows(rows, texts))
                      ? TextFit.wrap(levelDescription(), layout.sideRoom())
                      : List.of(),
              setup.groups(texts));
      case PAUSE ->
          new MenuScreen(
              texts.get("pause.title"),
              rows,
              selected,
              List.of(),
              help(texts, "help.pause", "help.pause.pad"));
      case RESULTS ->
          new MenuScreen(
              resultTitle(texts),
              rows,
              selected,
              resultLines(texts, layout.rowTextRoom()),
              help(texts, "help.choose", "help.choose.pad"));
      case SETTINGS ->
          new MenuScreen(
              texts.get("settings.title"),
              rows,
              selected,
              List.of(),
              help(texts, "help.change", "help.change.pad"),
              List.of(),
              SettingsEditor.groups(texts));
      case CONTROLS ->
          new MenuScreen(
              texts.format("controls.title", controlsPlayer + 1),
              rows,
              selected,
              List.of(message),
              help(texts, "help.controls", "help.controls.pad"));
      case REBIND ->
          new MenuScreen(
              texts.format("controls.title", controlsPlayer + 1),
              rows,
              selected,
              List.of(
                  texts.format(
                      controlsPad() > 0 ? "rebind.padPrompt" : "rebind.prompt",
                      texts.get(SettingsEditor.actionKey(rebinding)))),
              "");
      case KEY_TEST ->
          new MenuScreen(
              texts.get("keyTest.title"),
              rows,
              -1,
              keyTestLines(texts),
              help(texts, "help.keyTest", "help.keyTest.pad"));
      case FAILED ->
          new MenuScreen(
              texts.get("failed.title"),
              rows,
              selected,
              List.of(failure),
              help(texts, "help.failed", "help.failed.pad"));
      case PROFILES ->
          new MenuScreen(
              texts.get("profiles.title"),
              rows,
              selected,
              List.of(),
              help(texts, "help.choose", "help.choose.pad"));
      case PROFILE -> {
        ProfilesDef.Stats s = profiles.get(profileIndex).stats();
        yield new MenuScreen(
            profiles.get(profileIndex).name(),
            rows,
            selected,
            List.of(
                texts.format("profile.stats1", s.matches(), s.wins()),
                texts.format("profile.stats2", s.shotsFired(), s.hits()),
                texts.format("profile.stats3", s.kills(), s.losses(), s.ownCrashes()),
                texts.format("profile.stats4", Texts.number(s.flightSeconds(), 0)),
                // Of the missions the game has: a win of one it no longer has is not counted.
                texts.format(
                    "profile.progress",
                    progress.wins(profiles.get(profileIndex).name(), data.missionPaths),
                    progress.allStars(profiles.get(profileIndex).name(), data.missionPaths)),
                rankingLine(texts, profiles.get(profileIndex).name()),
                texts.format("profile.stunts", s.stuntPoints()),
                nextLookLine(texts, profiles.get(profileIndex)),
                message),
            help(texts, "help.change", "help.change.pad"));
      }
      case CREDITS ->
          // The credits, each part wrapped to the window (FX_R16.13, docs/adr/0103).
          new MenuScreen(
              texts.get("credits.title"),
              rows,
              selected,
              creditLines(texts, layout, environment.build()),
              help(texts, "help.choose", "help.choose.pad"));
      case RANKING ->
          new MenuScreen(
              texts.get("ranking.title"),
              rows,
              selected,
              TournamentMenu.rankingLines(texts, ranking, data.standings, layout.rowTextRoom()),
              help(texts, "help.choose", "help.choose.pad"));
      case TOURNAMENT_SETUP ->
          new MenuScreen(
              texts.get("tournament.setupTitle"),
              rows,
              selected,
              List.of(message),
              help(texts, "help.change", "help.change.pad"));
      case TOURNAMENT -> {
        List<String> lines =
            new ArrayList<>(
                TournamentMenu.tableLines(
                    texts, tournament.current(), data.standings, layout.rowTextRoom()));
        lines.add(message);
        yield new MenuScreen(
            texts.get("tournament.title"),
            rows,
            selected,
            lines,
            help(texts, "help.choose", "help.choose.pad"));
      }
      case NAME ->
          new MenuScreen(
              texts.get("name.title"),
              rows,
              -1,
              List.of(nameBuffer + "_", message),
              texts.get("name.help"));
      case BRIEFING ->
          // The briefing, typed out on the board as it is read (FX_R10.07).
          new MenuScreen(
              texts.format("briefing.title", mission(setup.level).name()),
              rows,
              selected,
              wrap(board.visible(), DESCRIPTION_WIDTH),
              help(texts, "help.briefing", "help.briefing.pad"));
      case MATCH, EDITOR -> null;
    };
  }

  /**
   * The credits' parts, each wrapped to the window and a blank line between them: the game, its
   * version and copyright, then what it is built with.
   */
  private static List<String> creditLines(Texts texts, ScreenLayout.Menu layout, String build) {
    List<String> parts =
        List.of(
            texts.get("credits.game"),
            versionLine(texts, build),
            texts.get("credits.copyright"),
            texts.get("credits.font"),
            texts.get("credits.libraries"),
            texts.get("credits.sound"),
            texts.get("credits.freetype"));
    List<String> lines = new ArrayList<>();
    for (String part : parts) {
      if (!lines.isEmpty()) {
        lines.add("");
      }
      lines.addAll(TextFit.wrap(part, layout.lineRoom()));
    }
    return lines;
  }

  /**
   * The program's version in the credits (docs/adr/0136): the program version reads {@code
   * <release>+<build>}, the release version and, after the plus, the commit it was built from.
   * Without a plus the whole is the build.
   */
  private static String versionLine(Texts texts, String build) {
    int plus = build.indexOf('+');
    return plus < 0
        ? texts.format("credits.build", build)
        : texts.format("credits.version", build.substring(0, plus), build.substring(plus + 1));
  }

  /**
   * A menu's help line for the device the menus are steered with: the keys, or a gamepad's buttons
   * once a gamepad is used (FX_R16.19, docs/adr/0103).
   */
  private String help(Texts texts, String keys, String pad) {
    return texts.get(input.padInUse() ? pad : keys);
  }

  /** A profile's line on its page of where it stands on the ranking list (FX_R13.11). */
  private String rankingLine(Texts texts, String name) {
    var entry = ranking.of(name);
    return entry == null
        ? texts.get("profile.unranked")
        : texts.format(
            "profile.ranking", ranking.place(name), ranking.table().size(), entry.rating());
  }

  /**
   * The editor, while the player is in it.
   *
   * @return the editor, or null outside it
   */
  public EditorModel editor() {
    return state == State.EDITOR ? editor : null;
  }

  /** The least room beside the rows, in pixels at the standard size, worth a line of text there. */
  private static final double SIDE_LEAST = 160;

  /** The longest line of a level's description in the setup menu, in characters. */
  static final int DESCRIPTION_WIDTH = 80;

  /**
   * Under the setup: the chosen level's description, which says what gravity is for there
   * (FX_R01.08), wrapped at whole words; then what is wrong, if anything.
   */
  private List<String> setupLines(double room) {
    if (setup.mission()) {
      // A mission is told by its briefing; its campaign stands beside the rows.
      List<String> lines = new ArrayList<>(evenly(mission(setup.level).briefing(), room));
      lines.add(message);
      return lines;
    }
    List<String> lines = new ArrayList<>(evenly(levelDescription(), room));
    lines.add(message);
    return lines;
  }

  /**
   * A text wrapped at whole words to lines of at most {@link #DESCRIPTION_WIDTH} letters, or, where
   * the room is narrower than such a line, to the room, so that the lines are even and not wrapped
   * twice.
   *
   * @param room the width in pixels at the standard size
   */
  private static List<String> evenly(String text, double room) {
    List<String> lines = wrap(text, DESCRIPTION_WIDTH);
    for (String line : lines) {
      if (TextMetrics.width(line) > room) {
        return TextFit.wrap(text.trim().replaceAll("\\s+", " "), room);
      }
    }
    return lines;
  }

  /** The description of the level chosen in the setup of a mode that is not a mission. */
  private String levelDescription() {
    int index = data.levelsFor(MatchSetup.levelMode(setup.modeName())).get(setup.level);
    String own = data.levels.get(index).description();
    // A shipped level's description in the language in force; a level of the player's own is
    // told by its own (FX_R16.09, docs/adr/0103).
    return index < GameData.LEVELS.size()
        ? texts()
            .named(MissionWords.key("levels", data.levelPaths.get(index)) + ".description", own)
        : own;
  }

  /**
   * Whether the level's description stands beside the setup's rows: when the window has no room for
   * it under them, as beside the five team modes' many rows in the smallest window, and room for it
   * whole beside them (FX_R16.18, docs/adr/0103, addendum 2026-12-11).
   */
  private boolean besideTheRows(ScreenLayout.Menu layout, int rows) {
    if (setup.mission() || layout.sideRoom() < SIDE_LEAST) {
      return false;
    }
    int under = wrap(levelDescription(), DESCRIPTION_WIDTH).size() + (message.isEmpty() ? 0 : 1);
    return under > layout.linesUnder(rows)
        && TextFit.wrap(levelDescription(), layout.sideRoom()).size() <= layout.linesBeside();
  }

  /** Breaks a text into lines of at most a width, at spaces; a longer word stands alone. */
  static List<String> wrap(String text, int width) {
    List<String> lines = new ArrayList<>();
    StringBuilder line = new StringBuilder();
    for (String word : text.trim().split("\\s+", -1)) {
      if (word.isEmpty()) {
        continue;
      }
      if (line.length() > 0 && line.length() + 1 + word.length() > width) {
        lines.add(line.toString());
        line.setLength(0);
      }
      line.append(line.length() > 0 ? " " : "").append(word);
    }
    if (line.length() > 0) {
      lines.add(line.toString());
    }
    return lines;
  }

  /** What was wrong with the player's own levels that could not be read, file by file. */
  private final List<String> brokenOwnLevels = new ArrayList<>();

  /** What was wrong with the player's own ship classes that the game left out, file by file. */
  private final List<String> brokenOwnShips = new ArrayList<>();

  /**
   * The folder of the player's own levels in the player's directory (FX_R18.14). The game's own lie
   * under {@code levels/}: no folder of the player's files has the name of one of the game's, so
   * that a path names one file (docs/adr/0078).
   */
  static final String OWN_LEVELS = "banor";

  /**
   * The folder of the player's own missions among the player's files, each beside its level among
   * the own levels (docs/adr/0071); the game's own lie under {@code missions/} (docs/adr/0078).
   */
  static final String OWN_MISSIONS = "uppdrag";

  /**
   * The folder of the player's own campaigns among the player's files (docs/adr/0074); the game's
   * own lie under {@code campaigns/} (docs/adr/0078).
   */
  static final String OWN_CAMPAIGNS = "kampanjer";

  /**
   * The folder of the player's own ship classes among the player's files, which the ship editor
   * saves (FX_R11.20, docs/adr/0118); the game's own lie under {@code data/ships/}.
   */
  static final String OWN_SHIPS = "skepp";

  /**
   * Reads the player's own levels and offers them after the shipped ones. One that cannot be read
   * or played is left out and named in the main menu; it is the player's work, so it is not moved.
   */
  private void loadOwnLevels(GameData data, GameSession.Environment environment) {
    for (String name : environment.home().list(OWN_LEVELS)) {
      if (!name.endsWith(".json")) {
        continue;
      }
      String path = OWN_LEVELS + "/" + name;
      try {
        byte[] content = environment.home().read(path);
        data.addOwnLevel(path, content == null ? new byte[0] : content);
      } catch (FormatException e) {
        failed(path, e.getMessage(), e, environment);
      } catch (RuntimeException e) {
        // Whatever goes wrong with one of the player's files, the game goes on without it
        // (FX_R19.05); the file is named, and the log keeps the cause.
        failed(path, path + ": " + e.getMessage(), e, environment);
      }
    }
  }

  /**
   * Reads the player's own ship classes and offers them after the game's (FX_R11.20). One that
   * cannot be read or flown, a mother ship, or one named as a class of the game's is left out and
   * named in the main menu; it is the player's work, so it is not moved.
   */
  private void loadOwnShips(GameData data, GameSession.Environment environment) {
    for (String name : environment.home().list(OWN_SHIPS)) {
      if (!name.endsWith(".json")) {
        continue;
      }
      String path = OWN_SHIPS + "/" + name;
      try {
        byte[] content = environment.home().read(path);
        data.addOwnClass(path, content == null ? new byte[0] : content);
      } catch (RuntimeException e) {
        // Whatever goes wrong with one of the player's files, the game goes on without it
        // (FX_R19.05); the file is named, with what the format refuses, and the log keeps the
        // cause.
        brokenOwnShips.add(
            e instanceof FormatException ? e.getMessage() : path + ": " + e.getMessage());
        environment
            .logger()
            .log(System.Logger.Level.WARNING, "ett eget skepp gick inte att läsa: " + path, e);
      }
    }
  }

  /** Names a broken own level in the menu and logs why it is left out. */
  private void failed(
      String path, String message, RuntimeException cause, GameSession.Environment environment) {
    brokenOwnLevels.add(message);
    environment
        .logger()
        .log(System.Logger.Level.WARNING, "en egen bana gick inte att läsa: " + path, cause);
  }

  /** How many of a mode's levels ship with the game; the player's own follow them. */
  private static int shippedOf(GameData data, String mode) {
    int shipped = 0;
    for (int l : data.levelsFor(mode)) {
      shipped += data.own(l) ? 0 : 1;
    }
    return shipped;
  }

  /** What happened to the player's broken files, for the main menu (FX_R19.10). */
  private List<String> notices(Texts texts) {
    List<String> lines = new ArrayList<>();
    List<String> all =
        new ArrayList<>(
            List.of(
                store.notice(texts),
                bestTimes == null ? "" : bestTimes.notice(texts),
                progress == null ? "" : progress.notice(texts),
                profiles == null ? "" : profiles.notice(texts),
                ranking == null ? "" : ranking.notice(texts),
                tournament == null ? "" : tournament.notice(texts)));
    if (!loopFailure.isEmpty()) {
      all.add(texts.format("problem.error", loopFailure));
    }
    for (String broken : brokenOwnLevels) {
      all.add(texts.format("notice.ownLevel", broken));
    }
    for (String broken : brokenOwnShips) {
      all.add(texts.format("notice.ownShip", broken));
    }
    for (String notice : all) {
      if (!notice.isEmpty()) {
        lines.add(notice);
      }
    }
    return lines;
  }

  private List<String> keyTestLines(Texts texts) {
    List<String> held = input.heldKeys();
    List<String> lines = new ArrayList<>();
    lines.add(texts.format("keyTest.held", held.size(), String.join(GAP, held)));
    // Each gamepad with something held, by its controls' names (docs/adr/0095).
    for (int pad = 1; pad <= InputMapper.PLAYERS; pad++) {
      List<String> names = new ArrayList<>();
      for (PadControl control : input.heldPadControls(pad)) {
        names.add(texts.get(SettingsEditor.padKey(control)));
      }
      if (!names.isEmpty()) {
        lines.add(texts.format("keyTest.pad", pad, String.join(GAP, names)));
      }
    }
    lines.add(texts.get("keyTest.missing"));
    return lines;
  }

  private String resultTitle(Texts texts) {
    int winner = match.view().match().winner();
    if (match.mission != null) {
      // A mission: won or lost (FX_R10.03).
      return texts.format(
          match.view().mission().won() ? "results.missionWon" : "results.missionLost",
          match.shownMission.name());
    }
    TeamStatus teams = match.view().teams();
    if (teams.on()) {
      // A team mode: who won, and the points (docs/adr/0081).
      List<String> points = new ArrayList<>();
      for (int s : teams.scores()) {
        points.add(Integer.toString(s));
      }
      // A hyphen: the interface's font has no dash.
      String line = String.join(" - ", points);
      if (winner < 0) {
        return texts.format("results.teamDraw", line);
      }
      if (teams.byTeam()) {
        return texts.format(
            "results.teamWon", texts.get(winner == 0 ? "team.red" : "team.blue"), line);
      }
      int place = winner < match.players.size() ? match.players.get(winner) : winner;
      // A bot or a profile is named by its name, a free place's bot too (FX_R12.09, 0085).
      String name = winner < match.players.size() ? slotName(texts, winner) : null;
      if (name != null) {
        return texts.format("results.wonNamed", name) + "  " + line;
      }
      return place < DuelSetup.SEATS
          ? texts.format("results.won", place + 1) + "  " + line
          : texts.format("results.botWon", winner + 1, line);
    }
    WavesStatus waves = match.view().waves();
    if (waves.waves() > 0) {
      // The waves: beaten, or how far the players came (FX_R09.01.04).
      return winner >= 0
          ? texts.format("results.wavesWon", waves.beaten())
          : texts.format("results.wavesLost", waves.beaten(), waves.waves());
    }
    if (match.view().race(0).gates() > 0) {
      // A race: who was fastest, and in what time (FX_R09.05).
      if (winner < 0) {
        return texts.get("results.noFinish");
      }
      int slot = match.players.indexOf(match.players.get(winner));
      String time = Texts.number(match.view().race(slot).seconds(), 1);
      // A bot or a profile is named by its name (FX_R12.09, FX_R13.09).
      String name = slotName(texts, winner);
      return name != null
          ? texts.format("results.raceWonNamed", name, time)
          : texts.format("results.raceWon", match.players.get(winner) + 1, time);
    }
    if (winner < 0) {
      return texts.get("results.draw");
    }
    int player = match.players.get(winner) + 1;
    boolean series = this.series.winsNeeded() > 1 && this.series.winner() >= 0;
    // A bot or a profile is named by its name (FX_R12.09, FX_R13.09).
    String name = slotName(texts, winner);
    if (name != null) {
      return texts.format(series ? "results.wonSeriesNamed" : "results.wonNamed", name);
    }
    return series ? texts.format("results.wonSeries", player) : texts.format("results.won", player);
  }

  /** A slot's name in the results: its profile's, or its bot's as a bot; null for a number. */
  private String slotName(Texts texts, int slot) {
    String name = slot < match.names.size() ? match.names.get(slot) : null;
    if (name == null) {
      return null;
    }
    return match.bots.get(slot) ? texts.format("bot.named", name) : name;
  }

  /** How many of the computer's ships the players shot down, together, in the match. */
  private long enemiesDown() {
    List<PlayerStats> stats = match.stats.players();
    long down = 0;
    for (int slot = 0; slot < match.players.size(); slot++) {
      down += stats.get(slot).kills();
    }
    return down;
  }

  /**
   * Shows, in a race, each person the ghost of their own best lap on its level under its rules,
   * when the settings show it (FX_R09.06, docs/adr/0106): a profile's own (docs/adr/0107, answer
   * 3). The people who play without a profile share one ghost, shown once, in the colour of the
   * first of them.
   */
  private void showGhost() {
    if (!settings.ghost()
        || bestTimes == null
        || !MatchSetup.RACE.equals(MatchSetup.levelMode(match.mode))) {
      return;
    }
    List<String> shown = new ArrayList<>();
    List<String> profiles = slotProfiles();
    for (int slot = 0; slot < match.players.size(); slot++) {
      String profile = profiles.get(slot);
      if (match.bots.get(slot) || shown.contains(profile)) {
        continue;
      }
      shown.add(profile);
      match
          .picture
          .ghost()
          .show(
              slot,
              bestTimes.ghost(
                  profile, match.levelPath, MatchSetup.levelMode(match.mode), match.rules.id()));
    }
  }

  /** The name of each slot's profile in the match; empty for a guest or a bot. */
  private List<String> slotProfiles() {
    List<String> names = new ArrayList<>();
    for (int slot = 0; slot < match.players.size(); slot++) {
      int chosen = setup.profileOf(match.players.get(slot));
      names.add(chosen < 0 || match.bots.get(slot) ? "" : profiles.get(chosen).name());
    }
    return names;
  }

  /** Offers a race's times to the best times, and keeps what the results say of them. */
  private void keepBestTime() {
    recordLines.clear();
    if (match.view().race(0).gates() == 0) {
      return;
    }
    List<RaceStatus> races = new ArrayList<>();
    List<List<RecordsDef.Sample>> laps = new ArrayList<>();
    for (int slot = 0; slot < match.players.size(); slot++) {
      races.add(match.view().race(slot));
      laps.add(match.picture.ghost().lap(slot));
    }
    recordLines.addAll(
        bestTimes.afterRace(
            match.levelPath,
            // Both kinds of race keep one best time per level: the gates are the same.
            MatchSetup.levelMode(match.mode),
            match.rules,
            races,
            match.bots,
            slotProfiles(),
            laps,
            texts()));
  }

  /**
   * The results table: a heading of the columns, then a row per player, as a table of cells that
   * the menu's look draws in columns (docs/adr/0128). Each language's header names the nine columns
   * two spaces or more apart. A table wider than the window is split into tables of the columns
   * that fit, one under the other, each with the players' names (FX_R16.18, docs/adr/0103, addendum
   * 2026-12-11).
   *
   * @param room the width a line may have, in pixels at the standard size
   */
  private List<String> resultLines(Texts texts, double room) {
    List<String> lines = new ArrayList<>(recordLines);
    if (match.mission != null && !board.visible().isEmpty()) {
      // The mission's summary, typed out first (FX_R10.07).
      lines.addAll(wrap(board.visible(), DESCRIPTION_WIDTH));
      lines.add("");
    }
    String header = texts.get("results.header");
    String bot = " " + texts.get("results.bot");
    List<PlayerStats> stats = match.stats.players();
    List<String> names = new ArrayList<>();
    List<List<String>> numbers = new ArrayList<>();
    // The players' slots only: the computer's ships have none in the results (FX_R12.06).
    for (int slot = 0; slot < match.players.size(); slot++) {
      PlayerStats s = stats.get(slot);
      // A bot by its name (FX_R12.09), a profile by its own; others by their number.
      String name = slotName(texts, slot);
      names.add(
          name != null
              ? name
              : texts.format("player.name", match.players.get(slot) + 1)
                  + (match.bots.get(slot) ? bot : ""));
      numbers.add(
          List.of(
              Long.toString(s.shotsFired()),
              Long.toString(s.hits()),
              Long.toString(s.kills()),
              Long.toString(s.losses()),
              Long.toString(s.ownCrashes()),
              String.format(Locale.ROOT, "%.0f s", s.flightSeconds()),
              String.format(Locale.ROOT, "%.0f", s.fuelUsed()),
              String.format(Locale.ROOT, "%.0f", s.topSpeed()),
              Long.toString(s.slings())));
    }
    // The language's header names the columns two spaces or more apart.
    lines.addAll(Table.parts(Table.headings(header), names, numbers, room));
    WavesStatus waves = match.view().waves();
    if (waves.waves() > 0) {
      lines.add("");
      lines.add(texts.format("results.waves", waves.beaten(), waves.waves(), enemiesDown()));
    }
    if (match.mission != null) {
      lines.add("");
      MissionStatus end = match.view().mission();
      // The limits on the fuel and the damage are the mission's times the players (FX_R09.12).
      List<MissionDef.Star> stars = Stars.forPlayers(match.mission.stars(), match.players.size());
      if (!stars.isEmpty()) {
        // The stars earned, and the time, fuel and damage they were judged by (FX_R13.06), each
        // as exactly as the mission's limits of it are given (docs/adr/0078).
        int[] decimals = Stars.decimals(stars);
        lines.add(
            texts.format(
                "results.stars",
                Stars.marks(end.stars(), stars.size()),
                Stars.measure(end.seconds(), decimals[0]),
                Stars.measure(end.fuel(), decimals[1]),
                Stars.measure(end.damage(), decimals[2])));
        // What the next star asks: the limits of the first star not earned. A star without a
        // limit of its own asks for a win and has no line.
        String next =
            end.stars() < stars.size() ? Stars.limits(texts, stars.get(end.stars()), decimals) : "";
        if (!next.isEmpty()) {
          lines.add(
              texts.format("results.nextStar", Stars.marks(end.stars() + 1, stars.size()), next));
        }
      }
      // Each goal the player was shown, reached or not (FX_R10.08).
      List<GoalStatus> goals = end.goals();
      for (int g = 0; g < goals.size(); g++) {
        if (goals.get(g).shown()) {
          lines.add(
              texts.format(
                  switch (goals.get(g).state()) {
                    case DONE -> "hud.goalDone";
                    case FAILED -> "hud.goalFailed";
                    case PENDING -> "hud.goal";
                  },
                  match.shownMission.goals().get(g).text()));
        }
      }
    }
    if (series.winsNeeded() > 1) {
      StringBuilder standing =
          new StringBuilder(texts.format("results.series", series.winsNeeded()));
      for (int slot = 0; slot < match.players.size(); slot++) {
        standing
            .append(GAP)
            .append(
                texts.format(
                    "results.seriesPlayer", match.players.get(slot) + 1, series.wins(slot)));
      }
      lines.add("");
      lines.add(standing.toString());
    }
    String stunts = match.picture.aerobaticsResults();
    if (!stunts.isEmpty()) {
      // The points each player's aerobatics gave (FX_R13.05).
      lines.add("");
      lines.add(stunts);
    }
    return lines;
  }
}
