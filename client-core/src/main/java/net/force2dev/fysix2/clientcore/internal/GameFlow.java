package net.force2dev.fysix2.clientcore.internal;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.force2dev.fysix2.clientcore.api.Action;
import net.force2dev.fysix2.clientcore.api.GameSession;
import net.force2dev.fysix2.clientcore.api.InputMapper;
import net.force2dev.fysix2.clientcore.api.MenuKey;
import net.force2dev.fysix2.clientcore.api.MenuRow;
import net.force2dev.fysix2.clientcore.api.MenuScreen;
import net.force2dev.fysix2.clientcore.api.Sound;
import net.force2dev.fysix2.format.api.FormatException;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.SettingsDef;
import net.force2dev.fysix2.session.api.PlayerStats;
import net.force2dev.fysix2.session.api.Series;
import net.force2dev.fysix2.sim.api.MatchSetup;
import net.force2dev.fysix2.sim.api.RaceStatus;
import net.force2dev.fysix2.sim.api.WorldView;

/**
 * The game's states and how the keys move between them (FX_R16.04, FX_R16.05): main menu, duel
 * setup, match, pause, results, settings, a player's controls, choosing a key, the key tester.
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
    FAILED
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
  private final DuelSetup setup;
  private final MenuList list = new MenuList();
  private final AudioDirector audio;
  private final BestTimes bestTimes;

  /** What the results say of the best time, after a race. */
  private final List<String> recordLines = new ArrayList<>();

  private State state;
  private GameMatch match;
  private Series series;
  private int controlsPlayer;
  private Action rebinding;
  private String message = "";
  private boolean quit;
  private boolean labRequest;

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
    this.languages = languages == null ? builtIn() : languages;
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
    }
    this.setup =
        data == null
            ? null
            : new DuelSetup(
                data.levelNames("duel"),
                data.levelNames("race"),
                data.ruleNames(),
                data.ruleLives());
    if (setup != null) {
      setup.carry(data.fighter);
      setup.ownFrom(shippedOf(data, "duel"), shippedOf(data, "race"));
    }
    this.state = data == null ? State.FAILED : State.MAIN;
    this.bestTimes = data == null ? null : new BestTimes(environment.home(), environment.logger());
    this.audio =
        data == null
            ? null
            : new AudioDirector(
                environment.audio(),
                data.sounds,
                new ClientTuning(data.tuning),
                settings,
                environment.logger());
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
    state = next;
    list.reset();
    message = "";
    input.clearPresses();
  }

  /**
   * Acts on the keys pressed and runs the match.
   *
   * @param seconds the time since the previous frame
   */
  public void frame(double seconds) {
    if (state == State.REBIND) {
      rebind();
      return;
    }
    List<MenuRow> rows = rows();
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
      if (match.finished()) {
        environment.recordings().accept(match.recording());
        audio.stopAll();
        series.matchEnded(match.view().match().winner());
        keepBestTime();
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
      list.move(rows, -1);
      sound(Sound.MENU_MOVE);
    }
    if (input.takeMenuPress(MenuKey.DOWN)) {
      list.move(rows, 1);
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
    input = new InputMapper(settings);
  }

  private void choose(int row) {
    switch (state) {
      case MAIN -> {
        switch (row) {
          case 0 -> go(State.SETUP);
          case 1 -> labRequest = true;
          case 3 -> go(State.SETTINGS);
          case 4 -> quit = true;
          default -> {}
        }
      }
      case SETUP -> {
        if (row == setup.startRow()) {
          series = new Series(setup.winsNeeded());
          startMatch();
        } else {
          setup.change(row, 1);
        }
      }
      case PAUSE -> {
        if (row == 0) {
          resume();
        } else {
          audio.stopAll();
          environment.recordings().accept(match.recording());
          match = null;
          go(State.MAIN);
        }
      }
      case RESULTS -> {
        if (row == 0 && series.winner() < 0) {
          startMatch();
        } else {
          match = null;
          go(State.MAIN);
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

  private void back() {
    switch (state) {
      case SETUP -> go(State.MAIN);
      case PAUSE -> resume();
      case SETTINGS -> {
        store.save(settings);
        input = new InputMapper(settings);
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
      default -> {}
    }
  }

  private void resume() {
    match.match.setPaused(false);
    state = State.MATCH;
    input.clearPresses();
  }

  private void startMatch() {
    match = new GameMatch(data, setup, input, settings, environment.build(), texts());
    go(State.MATCH);
  }

  private void rebind() {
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

  private List<MenuRow> rows() {
    Texts texts = texts();
    return switch (state) {
      case MAIN ->
          List.of(
              new MenuRow(texts.get("main.play"), "", true),
              new MenuRow(texts.get("main.lab"), "", true),
              new MenuRow(texts.get("main.editor"), texts.get("main.later"), false),
              new MenuRow(texts.get("main.settings"), "", true),
              new MenuRow(texts.get("menu.quit"), "", true));
      case SETUP -> setup.rows(texts);
      case PAUSE ->
          List.of(
              new MenuRow(texts.get("pause.resume"), "", true),
              new MenuRow(texts.get("pause.abandon"), "", true));
      case RESULTS ->
          series.winner() < 0
              ? List.of(
                  new MenuRow(texts.get("results.next"), "", true),
                  new MenuRow(texts.get("results.menu"), "", true))
              : List.of(new MenuRow(texts.get("results.menu"), "", true));
      case SETTINGS -> SettingsEditor.rows(settings, texts);
      case CONTROLS, REBIND -> SettingsEditor.controlRows(settings, input, controlsPlayer, texts);
      case FAILED -> List.of(new MenuRow(texts.get("menu.quit"), "", true));
      case MATCH, KEY_TEST -> List.of();
    };
  }

  /**
   * The menu to show now, in the language in force (FX_R16.09).
   *
   * @return the menu, or null while a match is played
   */
  public MenuScreen menu() {
    if (state == State.MATCH) {
      return null;
    }
    Texts texts = texts();
    List<MenuRow> rows = rows();
    int selected = rows.isEmpty() ? -1 : list.selected(rows);
    return switch (state) {
      case MAIN ->
          new MenuScreen(
              texts.get("main.title"), rows, selected, notices(texts), texts.get("help.choose"));
      case SETUP ->
          new MenuScreen(
              texts.get("setup.title"), rows, selected, setupLines(), texts.get("help.change"));
      case PAUSE ->
          new MenuScreen(
              texts.get("pause.title"), rows, selected, List.of(), texts.get("help.pause"));
      case RESULTS ->
          new MenuScreen(
              resultTitle(texts), rows, selected, resultLines(texts), texts.get("help.choose"));
      case SETTINGS ->
          new MenuScreen(
              texts.get("settings.title"), rows, selected, List.of(), texts.get("help.change"));
      case CONTROLS ->
          new MenuScreen(
              texts.format("controls.title", controlsPlayer + 1),
              rows,
              selected,
              List.of(message),
              texts.get("help.controls"));
      case REBIND ->
          new MenuScreen(
              texts.format("controls.title", controlsPlayer + 1),
              rows,
              selected,
              List.of(
                  texts.format("rebind.prompt", texts.get(SettingsEditor.actionKey(rebinding)))),
              "");
      case KEY_TEST ->
          new MenuScreen(
              texts.get("keyTest.title"), rows, -1, keyTestLines(texts), texts.get("help.keyTest"));
      case FAILED ->
          new MenuScreen(
              texts.get("failed.title"),
              rows,
              selected,
              List.of(failure),
              texts.get("help.failed"));
      case MATCH -> null;
    };
  }

  /** The longest line of a level's description in the setup menu, in characters. */
  static final int DESCRIPTION_WIDTH = 80;

  /**
   * Under the setup: the chosen level's description, which says what gravity is for there
   * (FX_R01.08), wrapped at whole words; then what is wrong, if anything.
   */
  private List<String> setupLines() {
    LevelDef level =
        data.levels.get(data.levelsFor(MatchSetup.levelMode(setup.modeName())).get(setup.level));
    List<String> lines = new ArrayList<>(wrap(level.description(), DESCRIPTION_WIDTH));
    lines.add(message);
    return lines;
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

  /** The folder of the player's own levels in the player's directory (FX_R18.14). */
  static final String OWN_LEVELS = "banor";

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
      byte[] content = environment.home().read(path);
      try {
        data.addOwnLevel(path, content == null ? new byte[0] : content);
      } catch (FormatException e) {
        brokenOwnLevels.add(e.getMessage());
        environment
            .logger()
            .log(System.Logger.Level.WARNING, "en egen bana gick inte att läsa: " + path, e);
      }
    }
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
            List.of(store.notice(texts), bestTimes == null ? "" : bestTimes.notice(texts)));
    for (String broken : brokenOwnLevels) {
      all.add(texts.format("notice.ownLevel", broken));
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
    lines.add(texts.get("keyTest.missing"));
    return lines;
  }

  private String resultTitle(Texts texts) {
    int winner = match.view().match().winner();
    if (match.view().race(0).gates() > 0) {
      // A race: who was fastest, and in what time (FX_R09.05).
      if (winner < 0) {
        return texts.get("results.noFinish");
      }
      int slot = match.players.indexOf(match.players.get(winner));
      return texts.format(
          "results.raceWon",
          match.players.get(winner) + 1,
          Texts.number(match.view().race(slot).seconds(), 1));
    }
    if (winner < 0) {
      return texts.get("results.draw");
    }
    int player = match.players.get(winner) + 1;
    return series.winsNeeded() > 1 && series.winner() >= 0
        ? texts.format("results.wonSeries", player)
        : texts.format("results.won", player);
  }

  /** Offers a race's times to the best times, and keeps what the results say of them. */
  private void keepBestTime() {
    recordLines.clear();
    if (match.view().race(0).gates() == 0) {
      return;
    }
    List<RaceStatus> races = new ArrayList<>();
    for (int slot = 0; slot < match.players.size(); slot++) {
      races.add(match.view().race(slot));
    }
    recordLines.addAll(
        bestTimes.afterRace(
            match.levelPath,
            // Both kinds of race keep one best time per level: the gates are the same.
            MatchSetup.levelMode(match.mode),
            match.rules,
            races,
            match.bots,
            texts()));
  }

  /**
   * The results table: a header of the columns, then a row per player. The numbers stand in columns
   * of fixed widths; each language's header is written to stand over them.
   */
  private List<String> resultLines(Texts texts) {
    List<String> lines = new ArrayList<>(recordLines);
    lines.add(texts.get("results.header"));
    String bot = " " + texts.get("results.bot");
    String person = " ".repeat(bot.length());
    List<PlayerStats> stats = match.stats.players();
    for (int slot = 0; slot < stats.size(); slot++) {
      PlayerStats s = stats.get(slot);
      lines.add(
          texts.format("player.name", match.players.get(slot) + 1)
              + (match.bots.get(slot) ? bot : person)
              + String.format(
                  Locale.ROOT,
                  " %6d %8d %11d %10d %9d %7.0f s %8.0f %9.0f %8d",
                  s.shotsFired(),
                  s.hits(),
                  s.kills(),
                  s.losses(),
                  s.ownCrashes(),
                  s.flightSeconds(),
                  s.fuelUsed(),
                  s.topSpeed(),
                  s.slings()));
    }
    if (series.winsNeeded() > 1) {
      StringBuilder standing =
          new StringBuilder(texts.format("results.series", series.winsNeeded()));
      for (int slot = 0; slot < stats.size(); slot++) {
        standing
            .append(GAP)
            .append(
                texts.format(
                    "results.seriesPlayer", match.players.get(slot) + 1, series.wins(slot)));
      }
      lines.add("");
      lines.add(standing.toString());
    }
    return lines;
  }
}
