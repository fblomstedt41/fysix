package net.force2dev.fysix2.clientcore;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.stream.Stream;
import net.force2dev.fysix2.ai.api.Bot;
import net.force2dev.fysix2.clientcore.api.Action;
import net.force2dev.fysix2.clientcore.api.GamePane;
import net.force2dev.fysix2.clientcore.api.GameSession;
import net.force2dev.fysix2.clientcore.api.HudBlock;
import net.force2dev.fysix2.clientcore.api.InputMapper;
import net.force2dev.fysix2.clientcore.api.TextMetrics;
import net.force2dev.fysix2.clientcore.internal.GameData;
import net.force2dev.fysix2.clientcore.internal.ShippedMatches;
import net.force2dev.fysix2.format.api.FormatVersion;
import net.force2dev.fysix2.format.api.Formats;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.MissionDef;
import net.force2dev.fysix2.format.api.ProgressDef;
import net.force2dev.fysix2.format.api.WeaponDef;
import net.force2dev.fysix2.sim.api.Command;
import net.force2dev.fysix2.sim.api.GoalStatus;
import net.force2dev.fysix2.sim.api.MissionStatus;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.SimEvent;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.sim.api.Simulations;
import net.force2dev.fysix2.sim.api.TickInput;
import net.force2dev.fysix2.sim.api.WorldView;

/**
 * Plays a shipped mission with a scripted pilot (docs/adr/0073): from the game's menu to its
 * results, with the keys of player 1 as the shipped settings have them; or in a match of its own,
 * for the tests that look closer or send commands, with the same keys through the same mapper.
 */
final class MissionRun {

  /** One frame of the game. */
  static final double FRAME = 1.0 / 60;

  /** The simulation's steps in a frame. */
  private static final int STEPS = 2;

  private static final Path ASSETS = Path.of(System.getProperty("fysix.assets"));

  private MissionRun() {}

  /**
   * How a mission played from the menu ended.
   *
   * @param won whether it was won
   * @param stars the stars the win earned
   * @param seconds the mission's time at its end
   * @param fuel the fuel burnt
   * @param damage the damage taken
   * @param goals how each goal stood at the end, in the mission's order
   * @param title the title of the results
   * @param lines the lines of the results
   * @param kept the stars kept for the mission in the player's own files; -1 for none
   * @param rules the rule set the setup played it under, as the menu names it
   */
  record Result(
      boolean won,
      int stars,
      double seconds,
      double fuel,
      double damage,
      List<GoalStatus> goals,
      String title,
      List<String> lines,
      int kept,
      String rules) {

    /** The run in a line, for a failure's message and the report. */
    String told() {
      return String.format(
          Locale.ROOT,
          "%s with %d stars in %.1f s, fuel %.1f, damage %.0f",
          won ? "won" : "lost",
          stars,
          seconds,
          fuel,
          damage);
    }

    /** How a goal stood at the end. */
    GoalStatus.State goal(String id) {
      for (GoalStatus goal : goals) {
        if (goal.id().equals(id)) {
          return goal.state();
        }
      }
      throw new AssertionError("the mission has no goal " + id);
    }
  }

  /** The files of every mission under the game's files, in name order. */
  static List<String> missionFiles() {
    try (Stream<Path> files = Files.list(ASSETS.resolve("missions"))) {
      return files
          .map(path -> "missions/" + path.getFileName())
          .filter(name -> name.endsWith(".json"))
          .sorted()
          .toList();
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }

  static byte[] bytes(String path) {
    try {
      return Files.readAllBytes(ASSETS.resolve(path));
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }

  static MissionDef mission(String file) {
    return Formats.readMission(new ByteArrayInputStream(bytes(file)), file);
  }

  static LevelDef level(String file) {
    String level = mission(file).level();
    return Formats.readLevel(new ByteArrayInputStream(bytes(level)), level);
  }

  /**
   * The game's data as it ships: with the shipped campaign, not the tests' own. Read and checked
   * once for all the tests of a run, since nothing changes it and reading it checks every level and
   * mission under every rule set.
   */
  static GameData shipped() {
    return Shipped.DATA;
  }

  /** Holds the shipped data, read when it is first asked for. */
  private static final class Shipped {
    static final GameData DATA = GameSessionTest.data(GameSessionTest.shipped());
  }

  /** A weapon of the game as it ships, by its name. */
  static WeaponDef weapon(String id) {
    for (WeaponDef weapon : ShippedMatches.play(shipped()).weapons()) {
      if (weapon.id().equals(id)) {
        return weapon;
      }
    }
    throw new AssertionError("the game has no weapon " + id);
  }

  /** A shipped mission's own scripted pilot, made anew. */
  static MissionPilot script(String file) {
    MissionScripts.Script script = MissionScripts.SCRIPTS.get(file);
    if (script == null) {
      throw new AssertionError(file + " has no scripted pilot in MissionScripts");
    }
    return script.pilot(mission(file), level(file));
  }

  /** The player's files with every mission but one won, so that the campaign has that one open. */
  private static MemoryHome homeWithEveryOtherMissionWon(String file) {
    MemoryHome home = new MemoryHome();
    List<ProgressDef.Entry> won = new ArrayList<>();
    for (String other : missionFiles()) {
      if (!other.equals(file)) {
        won.add(new ProgressDef.Entry("", other, 1));
      }
    }
    ByteArrayOutputStream progress = new ByteArrayOutputStream();
    Formats.writeProgress(new ProgressDef(FormatVersion.PROGRESS, won), progress);
    home.files.put("framsteg.json", progress.toByteArray());
    return home;
  }

  /** Plays a shipped mission from the main menu with its own script. */
  static Result fromMenu(String file, double mostSeconds) {
    return fromMenu(file, script(file), mostSeconds, session -> {});
  }

  /**
   * Plays a shipped mission from the main menu: the mode Mission, the mission chosen in its row,
   * through the briefing, and then the pilot's keys frame by frame until the results are shown.
   * Every other mission is won already in the player's files, so that the campaign has it open.
   *
   * @param file the mission's file
   * @param pilot the scripted pilot
   * @param mostSeconds the longest the mission may take
   * @param eachFrame what a test looks at after each frame of the mission
   * @return how it ended
   */
  static Result fromMenu(
      String file, MissionPilot pilot, double mostSeconds, Consumer<GameSession> eachFrame) {
    MemoryHome home = homeWithEveryOtherMissionWon(file);
    GameSessionTest.Game game =
        new GameSessionTest.Game(
            GameSessionTest.shipped(), InputMapperTest.shipped(), System.getLogger("test"), home);
    String name = mission(file).name();
    game.press("Enter");
    game.select("Läge");
    for (int i = 0; i < 8 && !game.value("Läge").equals("Uppdrag"); i++) {
      game.press("Right");
    }
    game.select("Uppdrag");
    for (int i = 0; i < 40 && !game.value("Uppdrag").startsWith(name); i++) {
      game.press("Right");
    }
    if (!game.value("Uppdrag").startsWith(name)) {
      throw new AssertionError("the menu does not offer the mission " + name);
    }
    String rules = game.value("Regler");
    game.select("Starta");
    game.press("Enter");
    // Through the briefing.
    game.press("Enter");
    if (!game.session.matchVisible() || game.menu() != null) {
      throw new AssertionError("the mission " + name + " did not start: " + game.menu().title());
    }
    GameData data = shipped();
    Flight flight = new Flight(ShippedMatches.tuning(data), ShippedMatches.fighter(data));
    Set<Action> held = EnumSet.noneOf(Action.class);
    InputMapper input = game.session.input();
    List<String> misplaced = new ArrayList<>();
    for (int f = 0; f < mostSeconds * 60 && game.menu() == null; f++) {
      flight.look(game.session.view());
      pilot.fly(flight);
      hold(input, held, flight.keys());
      game.session.frame(FRAME);
      eachFrame.accept(game.session);
      if (f % 120 == 0 && game.menu() == null) {
        // Every other second: the display stands inside its pane, in both windows.
        for (int[] window : ScreenFit.WINDOWS) {
          for (String fault : ScreenFit.faults(game.session.panes(window[0], window[1]))) {
            if (!misplaced.contains(fault)) {
              misplaced.add(fault);
            }
          }
        }
      }
    }
    if (!misplaced.isEmpty()) {
      throw new AssertionError("the display of " + name + " does not fit its pane: " + misplaced);
    }
    hold(input, held, EnumSet.noneOf(Action.class));
    MissionStatus status = game.session.view().mission();
    if (game.menu() == null) {
      throw new AssertionError(
          "the mission "
              + name
              + " was not over after "
              + mostSeconds
              + " s; its goals: "
              + status.goals());
    }
    int kept = -1;
    ProgressDef saved =
        Formats.readProgress(
            new ByteArrayInputStream(home.files.get("framsteg.json")), "framsteg.json");
    for (ProgressDef.Entry entry : saved.won()) {
      if (entry.mission().equals(file) && entry.player().isEmpty()) {
        kept = entry.stars();
      }
    }
    Result result =
        new Result(
            status.won(),
            status.stars(),
            status.seconds(),
            status.fuel(),
            status.damage(),
            status.goals(),
            game.menu().title(),
            game.menu().lines(),
            kept,
            rules);
    // The results with the summary typed out stand inside the window, in both windows.
    for (int f = 0; f < 30 * 60; f++) {
      game.session.frame(FRAME);
    }
    for (int[] window : ScreenFit.WINDOWS) {
      List<String> faults =
          ScreenFit.faults(game.session.menu(window[0], window[1]), window[0], window[1]);
      if (!faults.isEmpty()) {
        throw new AssertionError(
            "the results of " + name + " do not fit a window of " + window[0] + ": " + faults);
      }
    }
    return result;
  }

  /**
   * The mission's text on the display's board in a frame, as far as the board has typed it, without
   * the sign of a line cut at the pane's edge; empty when none is shown.
   */
  static String board(GameSession session) {
    for (GamePane pane : session.panes(1280, 720)) {
      for (HudBlock block : pane.hud()) {
        for (String line : block.lines()) {
          if (line.startsWith("> ")) {
            String shown = line.substring(2);
            return shown.endsWith(TextMetrics.CUT)
                ? shown.substring(0, shown.length() - TextMetrics.CUT.length())
                : shown;
          }
        }
      }
    }
    return "";
  }

  /**
   * What the display's board showed after a ship was lost: its text in every frame from the loss
   * until three seconds had passed or the next ship was in play, whichever came first.
   *
   * @param frames the board's text, frame by frame, as far as it was typed
   * @param whole false when the mission ended before the three seconds or the next ship
   */
  record Loss(List<String> frames, boolean whole) {

    /** Tells whether the board showed one text all through, typed on from its first letter. */
    boolean stood(String text) {
      if (!whole || frames.isEmpty() || frames.getLast().isEmpty()) {
        return false;
      }
      for (String shown : frames) {
        if (!text.startsWith(shown)) {
          return false;
        }
      }
      return true;
    }
  }

  /**
   * Plays a shipped mission from the menu with a pilot, and tells what the display's board showed
   * after each ship that was lost.
   */
  static List<Loss> lossesOnTheBoard(String file, MissionPilot pilot, double mostSeconds) {
    List<Loss> losses = new ArrayList<>();
    List<String> frames = new ArrayList<>();
    // Whether the ship was lost in the frame before, and whether a loss is being watched.
    boolean[] down = {false, false};
    fromMenu(
        file,
        pilot,
        mostSeconds,
        session -> {
          boolean destroyed = session.view().status(0).destroyed();
          if (destroyed && !down[0]) {
            frames.clear();
            down[1] = true;
          }
          down[0] = destroyed;
          if (!down[1]) {
            return;
          }
          if (!destroyed || frames.size() >= 3 * 60) {
            losses.add(new Loss(List.copyOf(frames), true));
            down[1] = false;
          } else {
            frames.add(board(session));
          }
        });
    if (down[1]) {
      losses.add(new Loss(List.copyOf(frames), false));
    }
    return losses;
  }

  /** The text the mission told last when its ship was first lost; empty when none was lost. */
  static String toldAtTheLoss(Match match) {
    long lost = -1;
    for (SimEvent event : match.events) {
      if (event instanceof SimEvent.Destroyed d && d.slot() == 0 && lost < 0) {
        lost = d.tick();
      }
    }
    String told = "";
    for (SimEvent.MissionText text : match.told(SimEvent.MissionText.class)) {
      told = text.tick() <= lost ? text.id() : told;
    }
    return lost < 0 ? "" : told;
  }

  /** Presses and lets go of player 1's keys so that exactly the actions asked for are held. */
  private static void hold(InputMapper input, Set<Action> held, Set<Action> wanted) {
    hold(input, 0, held, wanted);
  }

  /** Presses and lets go of a player's keys so that exactly the actions asked for are held. */
  private static void hold(InputMapper input, int player, Set<Action> held, Set<Action> wanted) {
    for (Action action : Action.values()) {
      boolean now = wanted.contains(action);
      if (now && held.add(action)) {
        input.keyDown(input.keyFor(player, action));
      } else if (!now && held.remove(action)) {
        input.keyUp(input.keyFor(player, action));
      }
    }
  }

  /**
   * How a mission flown together from the menu ended (FX_R09.12).
   *
   * @param won whether it was won
   * @param stars the stars the win earned
   * @param fuel the fuel the players burnt together
   * @param ships how many ships the match had for the players
   * @param panes the most panes the screen was split into while it ran
   * @param blocks the most blocks of the display, one for each person, in all the panes
   * @param farthest how far each player's ship came from its start point at most, in e
   * @param recording the recording the game made of it
   * @param seconds the mission's time at its end
   * @param lives each player's lives left at the end, the first player's first
   */
  record Together(
      boolean won,
      int stars,
      double fuel,
      int ships,
      int panes,
      int blocks,
      List<Double> farthest,
      net.force2dev.fysix2.session.api.Replay recording,
      double seconds,
      List<Integer> lives) {

    /** The run in a line, for a failure's message. */
    String told() {
      return String.format(
          Locale.ROOT,
          "%s with %d stars in %.1f s, fuel %.1f, lives left %s",
          won ? "won" : "lost",
          stars,
          seconds,
          fuel,
          lives);
    }
  }

  /** Plays a shipped mission flown together from the main menu (FX_R09.12). */
  static Together together(String file, List<MissionPilot> pilots, double mostSeconds) {
    return together(file, pilots, mostSeconds, session -> {});
  }

  /**
   * Plays a shipped mission from the main menu flown together by several scripted pilots, each in
   * its seat with its own keys (FX_R09.12): the mode Mission, the mission chosen, the row of
   * players set, each seat a person, and then each pilot's keys frame by frame until the results
   * are shown.
   *
   * @param file the mission's file
   * @param pilots the scripted pilots, the first seat's first
   * @param mostSeconds the longest the mission may take
   * @param eachFrame what a test looks at after each frame of the mission
   * @return how it ended
   */
  static Together together(
      String file, List<MissionPilot> pilots, double mostSeconds, Consumer<GameSession> eachFrame) {
    GameSessionTest.Game game =
        new GameSessionTest.Game(
            GameSessionTest.shipped(),
            InputMapperTest.shipped(),
            System.getLogger("test"),
            homeWithEveryOtherMissionWon(file));
    String name = mission(file).name();
    game.press("Enter");
    game.select("Läge");
    for (int i = 0; i < 8 && !game.value("Läge").equals("Uppdrag"); i++) {
      game.press("Right");
    }
    game.select("Uppdrag");
    for (int i = 0; i < 40 && !game.value("Uppdrag").startsWith(name); i++) {
      game.press("Right");
    }
    game.select("Antal spelare");
    for (int i = 0;
        i < 4 && !game.value("Antal spelare").equals(Integer.toString(pilots.size()));
        i++) {
      game.press("Right");
    }
    if (!game.value("Antal spelare").equals(Integer.toString(pilots.size()))) {
      throw new AssertionError(name + " is not offered for " + pilots.size() + " players");
    }
    for (int seat = 0; seat < pilots.size(); seat++) {
      game.selectNth("Spelare " + (seat + 1), 1);
      for (int i = 0; i < 12 && !game.value("Spelare " + (seat + 1)).equals("människa"); i++) {
        game.press("Right");
      }
    }
    game.select("Starta");
    game.press("Enter");
    // Through the briefing.
    game.press("Enter");
    if (!game.session.matchVisible() || game.menu() != null) {
      throw new AssertionError("the mission " + name + " did not start");
    }
    GameData data = shipped();
    InputMapper input = game.session.input();
    List<Flight> flights = new ArrayList<>();
    List<Set<Action>> held = new ArrayList<>();
    List<Double> farthest = new ArrayList<>();
    WorldView start = game.session.view();
    for (int slot = 0; slot < pilots.size(); slot++) {
      flights.add(new Flight(ShippedMatches.tuning(data), ShippedMatches.fighter(data), slot));
      held.add(EnumSet.noneOf(Action.class));
      farthest.add(0.0);
    }
    double[][] from = new double[pilots.size()][];
    for (int slot = 0; slot < pilots.size(); slot++) {
      from[slot] = new double[] {start.ship(slot).x(), start.ship(slot).y()};
    }
    int panes = 0;
    int blocks = 0;
    for (int f = 0; f < mostSeconds * 60 && game.menu() == null; f++) {
      for (int slot = 0; slot < pilots.size(); slot++) {
        Flight flight = flights.get(slot);
        flight.look(game.session.view());
        pilots.get(slot).fly(flight);
        hold(input, slot, held.get(slot), flight.keys());
      }
      game.session.frame(FRAME);
      eachFrame.accept(game.session);
      if (game.menu() == null) {
        WorldView view = game.session.view();
        List<GamePane> shown = game.session.panes(1280, 720);
        panes = Math.max(panes, shown.size());
        int hud = 0;
        for (GamePane pane : shown) {
          hud += pane.hud().size();
        }
        blocks = Math.max(blocks, hud);
        for (int slot = 0; slot < pilots.size(); slot++) {
          double away =
              Math.hypot(view.ship(slot).x() - from[slot][0], view.ship(slot).y() - from[slot][1]);
          farthest.set(slot, Math.max(farthest.get(slot), away));
        }
      }
    }
    if (game.menu() == null) {
      throw new AssertionError(
          "the mission "
              + name
              + " was not over after "
              + mostSeconds
              + " s; its goals: "
              + game.session.view().mission().goals());
    }
    MissionStatus status = game.session.view().mission();
    List<Integer> lives = new ArrayList<>();
    for (int slot = 0; slot < pilots.size(); slot++) {
      lives.add(game.session.view().status(slot).lives());
    }
    return new Together(
        status.won(),
        status.stars(),
        status.fuel(),
        pilots.size(),
        panes,
        blocks,
        List.copyOf(farthest),
        game.recordings.isEmpty() ? null : game.recordings.get(0),
        status.seconds(),
        List.copyOf(lives));
  }

  /**
   * A shipped mission played in a match of its own, a frame at a time, set up as the game sets it
   * up: the pilot's keys go through the game's own mapper of keys, and a test may send commands
   * with a frame, as the chaos run does.
   */
  static final class Match {
    final Simulation simulation;

    /** Everything the world has told of since the match began. */
    final List<SimEvent> events = new ArrayList<>();

    private final Flight flight;
    private final InputMapper input = new InputMapper(InputMapperTest.shipped());
    private final Set<Action> held = EnumSet.noneOf(Action.class);
    private final List<Bot> computers;

    Match(GameData data, String file) {
      simulation = Simulations.create(ShippedMatches.setup(data, file));
      computers = ShippedMatches.computers(data, file, simulation.view().shipCount());
      flight = new Flight(ShippedMatches.tuning(data), ShippedMatches.fighter(data));
    }

    WorldView view() {
      return simulation.view();
    }

    MissionStatus mission() {
      return simulation.view().mission();
    }

    /** How a goal stands now. */
    GoalStatus goal(String id) {
      for (GoalStatus goal : mission().goals()) {
        if (goal.id().equals(id)) {
          return goal;
        }
      }
      throw new AssertionError("the mission has no goal " + id);
    }

    /** The events of a kind told of so far. */
    <T extends SimEvent> List<T> told(Class<T> kind) {
      List<T> found = new ArrayList<>();
      for (SimEvent event : events) {
        if (kind.isInstance(event)) {
          found.add(kind.cast(event));
        }
      }
      return found;
    }

    /** One frame flown by a pilot, with commands in its first step. */
    void frame(MissionPilot pilot, List<Command> commands) {
      flight.look(simulation.view());
      pilot.fly(flight);
      hold(input, held, flight.keys());
      steps(null, commands);
    }

    /** One frame with controls given outright, as the chaos run's random ones are. */
    void frame(PlayerInput player, List<Command> commands) {
      steps(player, commands);
    }

    /**
     * Flies with a pilot until something holds, the mission is over, or a time has passed.
     *
     * @return true when it came to hold
     */
    boolean fly(MissionPilot pilot, double mostSeconds, BooleanSupplier until) {
      for (int f = 0; f < mostSeconds * 60 && !mission().over(); f++) {
        if (until.getAsBoolean()) {
          return true;
        }
        frame(pilot, List.of());
      }
      return until.getAsBoolean();
    }

    private void steps(PlayerInput given, List<Command> commands) {
      for (int s = 0; s < STEPS && !simulation.view().mission().over(); s++) {
        WorldView view = simulation.view();
        List<PlayerInput> inputs = new ArrayList<>();
        inputs.add(given != null ? given : input.source(0, 0).inputFor(simulation.tick(), view));
        for (int slot = 1; slot < view.shipCount(); slot++) {
          inputs.add(computers.get(slot - 1).decide(view, slot));
        }
        simulation.step(
            new TickInput(simulation.tick(), inputs, s == 0 ? commands : List.of()), events::add);
      }
    }
  }
}
