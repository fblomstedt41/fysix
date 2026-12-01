package net.force2dev.fysix2.clientcore.internal;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.force2dev.fysix2.clientcore.api.Action;
import net.force2dev.fysix2.clientcore.api.GameSession;
import net.force2dev.fysix2.clientcore.api.InputMapper;
import net.force2dev.fysix2.clientcore.api.MenuKey;
import net.force2dev.fysix2.clientcore.api.MenuRow;
import net.force2dev.fysix2.clientcore.api.MenuScreen;
import net.force2dev.fysix2.clientcore.api.Sound;
import net.force2dev.fysix2.format.api.SettingsDef;
import net.force2dev.fysix2.session.api.PlayerStats;
import net.force2dev.fysix2.session.api.Series;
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

  /** Key help where rows have choices that left and right change. */
  private static final String HELP =
      "Upp och ned väljer rad   vänster och höger ändrar   Enter väljer   Esc tillbaka";

  /** Key help where rows can only be chosen. */
  private static final String HELP_CHOOSE = "Upp och ned väljer rad   Enter väljer";

  private final GameData data;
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
   * Starts at the main menu, or at the failure when the data could not be read.
   *
   * @param data the game's data, or null when it could not be read
   * @param failure what was wrong when it could not
   * @param environment what the game needs from the program around it
   */
  public GameFlow(GameData data, String failure, GameSession.Environment environment) {
    this.data = data;
    this.failure = failure;
    this.environment = environment;
    this.store =
        new SettingsStore(
            environment.home(), data == null ? null : data.shippedSettings, environment.logger());
    SettingsDef settings = store.first;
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
    this.setup =
        data == null
            ? null
            : new DuelSetup(
                data.levelNames("duel"),
                data.levelNames("race"),
                data.ruleNames(),
                data.ruleLives());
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
    match = new GameMatch(data, setup, input, settings, environment.build());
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
        message = key + " används redan; välj en annan tangent.";
      } else {
        applyControls(changed);
        message = rebinding.label() + ": " + key;
      }
    }
    state = State.CONTROLS;
    input.clearPresses();
  }

  private List<MenuRow> rows() {
    return switch (state) {
      case MAIN ->
          List.of(
              new MenuRow("Spela", "", true),
              new MenuRow("Flyglabb", "", true),
              new MenuRow("Editor", "kommer senare", false),
              new MenuRow("Inställningar", "", true),
              new MenuRow("Avsluta", "", true));
      case SETUP -> setup.rows();
      case PAUSE ->
          List.of(new MenuRow("Fortsätt", "", true), new MenuRow("Avbryt matchen", "", true));
      case RESULTS ->
          series.winner() < 0
              ? List.of(new MenuRow("Nästa match", "", true), new MenuRow("Till menyn", "", true))
              : List.of(new MenuRow("Till menyn", "", true));
      case SETTINGS -> SettingsEditor.rows(settings);
      case CONTROLS, REBIND -> SettingsEditor.controlRows(settings, input, controlsPlayer);
      case FAILED -> List.of(new MenuRow("Avsluta", "", true));
      case MATCH, KEY_TEST -> List.of();
    };
  }

  /**
   * The menu to show now.
   *
   * @return the menu, or null while a match is played
   */
  public MenuScreen menu() {
    if (state == State.MATCH) {
      return null;
    }
    List<MenuRow> rows = rows();
    int selected = rows.isEmpty() ? -1 : list.selected(rows);
    return switch (state) {
      case MAIN -> new MenuScreen("Fysix 2", rows, selected, notices(), HELP_CHOOSE);
      case SETUP -> new MenuScreen("Duell", rows, selected, List.of(message), HELP);
      case PAUSE ->
          new MenuScreen("Paus", rows, selected, List.of(), HELP_CHOOSE + "   Esc fortsätter");
      case RESULTS -> new MenuScreen(resultTitle(), rows, selected, resultLines(), HELP_CHOOSE);
      case SETTINGS -> new MenuScreen("Inställningar", rows, selected, List.of(), HELP);
      case CONTROLS ->
          new MenuScreen(
              "Styrning, spelare " + (controlsPlayer + 1),
              rows,
              selected,
              List.of(message),
              "Enter väljer en ny tangent   Esc tillbaka");
      case REBIND ->
          new MenuScreen(
              "Styrning, spelare " + (controlsPlayer + 1),
              rows,
              selected,
              List.of("Tryck den nya tangenten för " + rebinding.label() + ".  Esc avbryter."),
              "");
      case KEY_TEST ->
          new MenuScreen(
              "Tangenttestare",
              rows,
              -1,
              keyTestLines(),
              "Håll de tangenter ni vill använda samtidigt   Esc tillbaka");
      case FAILED ->
          new MenuScreen(
              "Spelet kan inte startas", rows, selected, List.of(failure), "Enter avslutar");
      case MATCH -> null;
    };
  }

  /** What happened to the player's broken files, for the main menu (FX_R19.10). */
  private List<String> notices() {
    List<String> lines = new ArrayList<>();
    for (String notice : List.of(store.notice, bestTimes == null ? "" : bestTimes.notice)) {
      if (!notice.isEmpty()) {
        lines.add(notice);
      }
    }
    return lines;
  }

  private List<String> keyTestLines() {
    List<String> held = input.heldKeys();
    List<String> lines = new ArrayList<>();
    lines.add("Nere just nu (" + held.size() + "): " + String.join("  ", held));
    lines.add("Saknas en tangent ni håller, klarar tangentbordet inte just den kombinationen.");
    return lines;
  }

  private String resultTitle() {
    int winner = match.view().match().winner();
    if (match.view().race(0).gates() > 0) {
      // A race: who was fastest, and in what time (FX_R09.05).
      if (winner < 0) {
        return "Ingen kom i mål";
      }
      int slot = match.players.indexOf(match.players.get(winner));
      return String.format(
          java.util.Locale.ROOT,
          "Spelare %d vann loppet på %.1f s",
          match.players.get(winner) + 1,
          match.view().race(slot).seconds());
    }
    String head = winner < 0 ? "Oavgjort" : "Spelare " + (match.players.get(winner) + 1) + " vann";
    if (series.winsNeeded() > 1) {
      head += series.winner() >= 0 ? " serien" : "";
    }
    return head;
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
        bestTimes.afterRace(match.levelPath, match.mode, match.rules, races, match.bots));
  }

  private List<String> resultLines() {
    List<String> lines = new ArrayList<>(recordLines);
    lines.add(
        "              skott  träffar  nedskjutna  förluster  krascher  flygtid  bränsle"
            + "  toppfart  slungor");
    List<PlayerStats> stats = match.stats.players();
    for (int slot = 0; slot < stats.size(); slot++) {
      PlayerStats s = stats.get(slot);
      lines.add(
          String.format(
              Locale.ROOT,
              "Spelare %d%s %6d %8d %11d %10d %9d %7.0f s %8.0f %9.0f %8d",
              match.players.get(slot) + 1,
              match.bots.get(slot) ? " bot" : "    ",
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
      StringBuilder standing = new StringBuilder("Serien, först till " + series.winsNeeded() + ":");
      for (int slot = 0; slot < stats.size(); slot++) {
        standing
            .append("  spelare ")
            .append(match.players.get(slot) + 1)
            .append(' ')
            .append(series.wins(slot));
      }
      lines.add("");
      lines.add(standing.toString());
    }
    return lines;
  }
}
