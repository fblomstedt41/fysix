package net.force2dev.fysix2.clientcore.api;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.LongSupplier;
import net.force2dev.fysix2.clientcore.internal.AutoZoom;
import net.force2dev.fysix2.clientcore.internal.Camera;
import net.force2dev.fysix2.clientcore.internal.CameraState;
import net.force2dev.fysix2.clientcore.internal.ClientTuning;
import net.force2dev.fysix2.clientcore.internal.LabFiles;
import net.force2dev.fysix2.clientcore.internal.LabHud;
import net.force2dev.fysix2.clientcore.internal.LabTuning;
import net.force2dev.fysix2.clientcore.internal.Lights;
import net.force2dev.fysix2.clientcore.internal.Particles;
import net.force2dev.fysix2.clientcore.internal.SandboxActions;
import net.force2dev.fysix2.clientcore.internal.SceneBuilder;
import net.force2dev.fysix2.clientcore.internal.Texts;
import net.force2dev.fysix2.clientcore.internal.WaveRings;
import net.force2dev.fysix2.format.api.FormatException;
import net.force2dev.fysix2.session.api.Match;
import net.force2dev.fysix2.session.api.Recorder;
import net.force2dev.fysix2.session.api.Replay;
import net.force2dev.fysix2.sim.api.PredictedPath;
import net.force2dev.fysix2.sim.api.ShipState;
import net.force2dev.fysix2.sim.api.SimEvent;
import net.force2dev.fysix2.sim.api.Simulations;
import net.force2dev.fysix2.sim.api.WorldView;

/**
 * The flight lab of wave W1 as the program runs it: one ship in the level "Flyglabbet", a panel for
 * changing the tuning values while flying, and a recording of every flight.
 *
 * <p>The window program feeds it elapsed time and controls and draws what it returns; everything
 * the lab decides is decided here, where it can be tested without a window.
 */
public final class LabSession {

  /** The level the lab flies in, relative to the assets directory. */
  public static final String LEVEL_FILE = "levels/flyglabb.json";

  /** The tuning values, relative to the assets directory. */
  public static final String TUNING_FILE = "data/tuning.json";

  /** The ship's outline, relative to the assets directory. */
  public static final String SHIP_FILE = "data/ships/fighter.json";

  /** Reads the lab's files. */
  @FunctionalInterface
  public interface Assets {

    /**
     * Reads a file.
     *
     * @param path the path relative to the assets directory
     * @return the content, or null when there is no such file
     */
    @SuppressWarnings("ReturnsNullCollection")
    byte[] read(String path);
  }

  /**
   * One flight, from the start point until the player started over, the lab stopped or the program
   * was closed.
   *
   * @param replay the recording of the flight
   * @param tuning the tuning values in use when the flight ended, one line per value, with the
   *     start value noted where it was changed
   */
  public record Flight(Replay replay, List<String> tuning) {

    /** Copies the list. */
    public Flight {
      tuning = List.copyOf(tuning);
    }
  }

  /**
   * What the lab needs from the program around it.
   *
   * @param build the program version, written into recordings
   * @param nanoClock a clock in nanoseconds, used only to measure how long a step takes
   * @param logger where measurements and errors are logged
   * @param flights is given every finished flight
   * @param language the language of the lab's screen, as the settings name it, such as {@code
   *     "sv"}; one the game does not have gives Swedish (FX_R16.09)
   * @param textScale the player's text size from the settings, 1 for the standard size (FX_R16.15)
   */
  public record Environment(
      String build,
      LongSupplier nanoClock,
      System.Logger logger,
      Consumer<Flight> flights,
      String language,
      double textScale) {

    /**
     * What the lab needs, its text at the standard size.
     *
     * @param build the program version, written into recordings
     * @param nanoClock a clock in nanoseconds, used only to measure how long a step takes
     * @param logger where measurements and errors are logged
     * @param flights is given every finished flight
     * @param language the language of the lab's screen
     */
    public Environment(
        String build,
        LongSupplier nanoClock,
        System.Logger logger,
        Consumer<Flight> flights,
        String language) {
      this(build, nanoClock, logger, flights, language, 1.0);
    }
  }

  /** Room between the lab's text and the edges of the screen, at the standard size. */
  private static final float TEXT_MARGIN = 16f;

  /** Where the column of tuning values starts, right of the longest name, at the standard size. */
  private static final float VALUE_COLUMN = 210f;

  /** Where the key help's top stands over the bottom edge, at the standard size. */
  private static final float HELP_RISE = 16f;

  private static final int MAX_PARTICLES = 20_000;

  /** Nothing in the lab is random yet; every flight has the same seed. */
  private static final long SEED = 0L;

  /** Seconds between two lines of measurements in the log. */
  private static final double LOG_INTERVAL = 10.0;

  /** How long a notice about something that happened stays on the screen. */
  private static final double NOTICE_SECONDS = 4.0;

  /** How many points the predicted path is drawn with. */
  private static final int PATH_POINTS = 60;

  private final Environment environment;
  private final Controls controls = new Controls();

  /** The interface's words in the lab's language; the game's own few when they cannot be read. */
  private Texts texts = Texts.builtIn();

  private LabFiles files;
  private LabTuning tuning;
  private Match match;
  private Recorder recorder;
  private Particles particles;
  private AutoZoom autoZoom;
  private double viewHalfHeight;
  private double aspect = 16.0 / 9.0;
  private boolean aid = true;
  private String notice = "";
  private double noticeLeft;
  private boolean panelOpen;

  /** What is shown instead of the lab when it cannot run; empty while it runs. */
  private List<String> failure = List.of();

  /** True when the lab could not even start, so that starting over cannot help. */
  private boolean startFailed;

  private double stepMillis;
  private double framesPerSecond;
  private double drawMillis;
  private double sinceLogged;

  private LabSession(Environment environment) {
    this.environment = environment;
  }

  /**
   * Opens the lab, in the language the environment names (FX_R16.09). Never throws for a missing or
   * broken file: the lab then opens stopped, with a message that names the file and what is wrong
   * with it, and no stand-in level (FX_R07.10).
   *
   * @param assets reads the interface's texts ({@code text/sv.json} and {@code text/en.json}), the
   *     level, the tuning values and the ship
   * @param environment what the lab needs from the program around it
   * @return the lab, running or stopped
   */
  public static LabSession open(Assets assets, Environment environment) {
    LabSession lab = new LabSession(environment);
    try {
      Map<String, Texts> languages = Texts.read(assets::read);
      String language = environment.language();
      if (!languages.containsKey(language)) {
        environment
            .logger()
            .log(
                System.Logger.Level.WARNING,
                "flyglabbet fick språket '" + language + "', som spelet inte har; svenska används");
        language = Texts.DEFAULT;
      }
      lab.texts = languages.get(language);
      lab.files =
          LabFiles.read(
              assets::read, LEVEL_FILE, TUNING_FILE, SHIP_FILE, environment.build(), SEED);
      lab.tuning = new LabTuning(lab.files.tuning(), environment.logger());
      lab.start();
    } catch (FormatException | IllegalArgumentException e) {
      lab.startFailed = true;
      lab.fail("lab.cannotStart", "lab.quitHelp", e);
    }
    return lab;
  }

  /**
   * Starts a flight from the start point with the tuning values as they are now. The simulation is
   * always created from the values in the file, and those the player has changed are sent as
   * commands in the first step, so that the recording alone reproduces the flight.
   */
  private void start() {
    match =
        new Match(Simulations.create(files.level(), files.tuning(), 1, SEED), List.of(controls));
    recorder = new Recorder(files.header());
    match.addInputListener(recorder);
    tuning.changedForSimulation().forEach(match::submit);
    particles = new Particles(MAX_PARTICLES, 1L);
    notice = "";
    autoZoom = new AutoZoom();
    viewHalfHeight =
        autoZoom.update(match.view(), match.view().ship(0), tuning.client(), aspect, 0);
  }

  /**
   * The controls the ship is flown with. The program reports key presses and releases here.
   *
   * @return the controls; the same object for as long as the lab lives
   */
  public Controls controls() {
    return controls;
  }

  /**
   * Carries the lab forward by the time of one frame: acts on the controls, steps the simulation
   * and moves the particles. An error stops the lab, is logged once and is shown from then on; it
   * is not tried again frame after frame (FX_R19.06).
   *
   * @param seconds the time since the previous frame
   */
  public void frame(double seconds) {
    Controls now = controls;
    // One-off presses are always taken, so that a press made while it has no meaning is not
    // carried out later.
    boolean restart = now.takePress(Control.RESTART);
    boolean toggle = now.takePress(Control.PANEL_TOGGLE);
    boolean aidToggle = now.takePress(Control.AID_TOGGLE);
    boolean putObject = now.takePress(Control.SANDBOX_OBJECT);
    boolean setOffBlast = now.takePress(Control.SANDBOX_BLAST);
    boolean up = now.takePress(Control.PANEL_UP);
    boolean down = now.takePress(Control.PANEL_DOWN);
    boolean less = now.takePress(Control.PANEL_LESS);
    boolean more = now.takePress(Control.PANEL_MORE);
    if (startFailed) {
      return;
    }
    try {
      if (!failure.isEmpty()) {
        if (restart) {
          // Whatever was changed may be what stopped the lab: go back to the values in the file.
          tuning.reset();
          failure = List.of();
          start();
        }
        return;
      }
      if (restart) {
        finishFlight();
        start();
      }
      if (toggle) {
        panelOpen = !panelOpen;
      }
      if (aidToggle) {
        aid = !aid;
      }
      if (panelOpen) {
        if (up) {
          tuning.panel().up();
        }
        if (down) {
          tuning.panel().down();
        }
        if (less) {
          tuning.adjust(-1, match::submit);
        }
        if (more) {
          tuning.adjust(1, match::submit);
        }
      }
      int zoom = (now.isHeld(Control.ZOOM_IN) ? 1 : 0) - (now.isHeld(Control.ZOOM_OUT) ? 1 : 0);
      tuning.zoom(zoom, seconds);
      if (putObject) {
        putObject();
      }
      if (setOffBlast) {
        setOffBlast();
      }
      long before = environment.nanoClock().getAsLong();
      int steps = match.advance(seconds, this::noted);
      if (steps > 0) {
        double millis = (environment.nanoClock().getAsLong() - before) / 1_000_000.0 / steps;
        stepMillis += (millis - stepMillis) * 0.05;
      }
      ClientTuning client = tuning.client();
      particles.emitExhaust(match.view().ship(0), seconds, client);
      particles.update(match.view(), seconds, client);
      viewHalfHeight = autoZoom.update(match.view(), match.view().ship(0), client, aspect, seconds);
      noticeLeft -= seconds;
      if (noticeLeft <= 0) {
        notice = "";
      }
      sinceLogged += seconds;
      if (sinceLogged >= LOG_INTERVAL) {
        sinceLogged = 0;
        LabHud.log(environment.logger(), match.view(), particles, timing(), texts);
      }
    } catch (RuntimeException e) {
      fail("lab.stopped", "lab.restartHelp", e);
    }
  }

  private void noted(SimEvent event) {
    if (event instanceof SimEvent.SlingBonus bonus) {
      // The push is small beside what the engine gives, so it is said in words when it comes.
      notice = texts.format("lab.sling", Texts.number(bonus.gain(), 0), bonus.bodyId());
      noticeLeft = NOTICE_SECONDS;
    }
  }

  /**
   * Sandbox: puts a loose object in front of the ship, moving as the ship does. Where it cannot be
   * put (in a wall, in a body, or when the world is full) nothing happens but a line in the log.
   */
  private void putObject() {
    ClientTuning client = tuning.client();
    String problem = SandboxActions.objectProblem(match.view(), client);
    if (!problem.isEmpty() || !(client.sandboxObjectMass() > 0)) {
      environment.logger().log(System.Logger.Level.INFO, "sandlåda: inget föremål: " + problem);
      return;
    }
    match.submit(SandboxActions.objectInFront(match.view(), client));
  }

  /** Sandbox: sets off an explosion in front of the ship. */
  private void setOffBlast() {
    if (!(tuning.client().blastRadius() > 0)) {
      return;
    }
    match.submit(SandboxActions.blastInFront(match.view(), tuning.client()));
  }

  /** Stops the lab and shows what stopped it, under the heading and above the way out given. */
  private void fail(String headingKey, String wayOutKey, RuntimeException e) {
    String heading = texts.get(headingKey);
    environment.logger().log(System.Logger.Level.ERROR, heading, e);
    String problem = e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage();
    failure = List.of(heading, problem, "", texts.get(wayOutKey));
    if (!startFailed) {
      finishFlight();
    }
  }

  private void finishFlight() {
    if (recorder == null || match == null || match.tick() == 0) {
      return;
    }
    Replay replay = recorder.finish(match.stateHash());
    recorder = null;
    environment.flights().accept(new Flight(replay, tuning.lines()));
  }

  /**
   * Ends the flight in progress and hands it to the receiver of flights. Called when the program
   * closes.
   */
  public void close() {
    if (!startFailed && failure.isEmpty()) {
      finishFlight();
    }
  }

  /**
   * Tells the lab what the program measured while drawing the previous frame, for the readout and
   * the log.
   *
   * @param framesPerSecond frames drawn per second
   * @param drawMillis mean time drawing one frame takes, in milliseconds
   */
  public void measured(double framesPerSecond, double drawMillis) {
    this.framesPerSecond = framesPerSecond;
    this.drawMillis = drawMillis;
  }

  private LabHud.Timing timing() {
    return new LabHud.Timing(framesPerSecond, stepMillis, drawMillis);
  }

  /**
   * Tells whether the lab has stopped on an error.
   *
   * @return true when {@link #failureLines()} is to be shown instead of the lab
   */
  public boolean stopped() {
    return !failure.isEmpty();
  }

  /**
   * What is to be drawn of the world this frame.
   *
   * @param screenWidth width of the screen in pixels
   * @param screenHeight height of the screen in pixels
   * @return the shapes in drawing order; empty when the lab has stopped
   */
  public DrawList scene(int screenWidth, int screenHeight) {
    if (stopped()) {
      return new DrawList();
    }
    try {
      ShipState flown = match.view().ship(0);
      CameraState camera = camera(screenWidth, screenHeight);
      SceneBuilder.Aid shown = SceneBuilder.Aid.NONE;
      if (aid) {
        // A landed ship is going nowhere: there is no path to show.
        PredictedPath path =
            flown.landed()
                ? null
                : match
                    .view()
                    .predictPath(
                        flown.x(),
                        flown.y(),
                        flown.velocityX(),
                        flown.velocityY(),
                        tuning.client().assistPathSeconds(),
                        PATH_POINTS);
        shown = new SceneBuilder.Aid(true, path);
      }
      return SceneBuilder.build(
          match.view(),
          match.alpha(),
          camera,
          particles,
          files.ship(),
          screenWidth,
          screenHeight,
          shown);

    } catch (RuntimeException e) {
      // Drawing must not take the program down: the lab stops, as for any other error.
      fail("lab.stopped", "lab.restartHelp", e);
      return new DrawList();
    }
  }

  private CameraState camera(int screenWidth, int screenHeight) {
    aspect = (double) screenWidth / screenHeight;
    return Camera.follow(
        match.view().ship(0),
        match.alpha(),
        viewHalfHeight,
        tuning.client().cameraZoom(),
        match.view(),
        screenWidth,
        screenHeight);
  }

  /**
   * The fronts of the explosions still spreading, for the stage that bends the image (FX_R09.13).
   * The newest come first, and there are never more than the image chain can show.
   *
   * @param screenWidth width of the screen in pixels
   * @param screenHeight height of the screen in pixels
   * @return the fronts, in screen pixels; empty when the lab has stopped
   */
  public List<Ring> rings(int screenWidth, int screenHeight) {
    if (stopped()) {
      return List.of();
    }
    return WaveRings.rings(
        match.view(),
        match.alpha(),
        camera(screenWidth, screenHeight),
        screenWidth,
        screenHeight,
        1);
  }

  /**
   * What the render chain needs to draw the lab's world: the fronts of explosions, the light of the
   * ship's engine and of suns, the glow (FX_R14.12), and the colours for the player's colour vision
   * (FX_R16.10). The lab has no flashes of explosions, so none of their light.
   *
   * @param screenWidth width of the screen in pixels
   * @param screenHeight height of the screen in pixels
   * @param colours the colours to draw in, as the game's settings choose them
   * @return the frame; with no fronts, no lights and no glow when the lab has stopped
   */
  public FrameContext frame(int screenWidth, int screenHeight, ColourVision colours) {
    if (stopped()) {
      return FrameContext.plain(screenWidth, screenHeight, colours);
    }
    ClientTuning client = tuning.client();
    return new FrameContext(
        screenWidth,
        screenHeight,
        rings(screenWidth, screenHeight),
        Lights.of(
            match.view(),
            match.alpha(),
            camera(screenWidth, screenHeight),
            screenWidth,
            screenHeight,
            client,
            1.0),
        Lights.glow(client),
        colours);
  }

  /**
   * The lab's text as it is drawn (FX_R16.15): the measurements in the upper left corner, the
   * tuning panel under them while it is open, and the key help at the bottom; or, when the lab has
   * stopped, what stopped it. The text is drawn at the player's text size, as large as the window
   * holds every line of it.
   *
   * @param screenWidth width of the screen in pixels
   * @param screenHeight height of the screen in pixels
   * @return the texts, placed in the screen's pixels from its bottom left corner
   */
  public InterfaceDrawing drawing(int screenWidth, int screenHeight) {
    List<String> status = stopped() ? failureLines() : statusLines();
    List<String> names = panelNames();
    List<String> values = panelValues();
    List<String> panel = new ArrayList<>();
    if (!names.isEmpty()) {
      panel.add("");
      panel.add(panelHelp());
    }
    // The widest line and the most lines at the standard size, which the size is fitted to.
    float wide = 0;
    for (String line : status) {
      wide = Math.max(wide, TextMetrics.width(line));
    }
    for (String line : panel) {
      wide = Math.max(wide, TextMetrics.width(line));
    }
    for (int i = 0; i < names.size(); i++) {
      float value = i < values.size() ? TextMetrics.width(values.get(i)) : 0;
      wide = Math.max(wide, Math.max(TextMetrics.width(names.get(i)), VALUE_COLUMN + value));
    }
    String help = stopped() ? "" : help();
    wide = Math.max(wide, TextMetrics.width(help));
    int lines = status.size() + panel.size() + names.size();
    // The column of lines over the key help, and the help itself, a line at its place.
    float tall =
        lines * TextMetrics.LINE_HEIGHT
            + 2 * TEXT_MARGIN
            + (help.isEmpty() ? 0 : HELP_RISE + TextMetrics.LINE_HEIGHT);
    float scale =
        Math.min(
            ScreenLayout.scale(screenHeight, environment.textScale()),
            Math.min(screenWidth / (wide + 2 * TEXT_MARGIN), screenHeight / tall));
    float margin = TEXT_MARGIN * scale;
    float line = TextMetrics.LINE_HEIGHT * scale;
    List<InterfaceDrawing.Text> texts = new ArrayList<>();
    float top = screenHeight - margin;
    Palette first = stopped() ? Palette.RED : Palette.WHITE;
    for (String text : status) {
      texts.add(text(text, margin, top, scale, first, stopped() ? 1f : 0.9f));
      top -= line;
    }
    for (String text : panel) {
      texts.add(text(text, margin, top, scale, Palette.WHITE, 0.6f));
      top -= line;
    }
    for (int i = 0; i < names.size(); i++) {
      texts.add(text(names.get(i), margin, top, scale, Palette.YELLOW, 0.9f));
      if (i < values.size()) {
        texts.add(
            text(values.get(i), margin + VALUE_COLUMN * scale, top, scale, Palette.YELLOW, 0.9f));
      }
      top -= line;
    }
    if (!help.isEmpty()) {
      texts.add(text(help, margin, margin + HELP_RISE * scale, scale, Palette.WHITE, 0.5f));
    }
    texts.removeIf(text -> text.text().isEmpty());
    return new InterfaceDrawing(List.of(), texts);
  }

  private static InterfaceDrawing.Text text(
      String text, float left, float top, float scale, Palette colour, float strength) {
    return new InterfaceDrawing.Text(
        text, left, top, scale, TextMetrics.Face.BODY, colour, strength);
  }

  /**
   * The lines shown in the corner of the screen: the measurements, and last a line that for a few
   * seconds tells of something that just happened, such as a slingshot bonus.
   *
   * @return the lines, top to bottom; empty when the lab has stopped
   */
  public List<String> statusLines() {
    if (stopped()) {
      return List.of();
    }
    List<String> lines = new ArrayList<>(LabHud.status(match.view(), particles, timing(), texts));
    lines.add(notice);
    return lines;
  }

  /**
   * The names in the tuning panel, with a marker at the selected one.
   *
   * @return one line per value; empty when the panel is closed or the lab has stopped
   */
  public List<String> panelNames() {
    return stopped() || !panelOpen ? List.of() : LabHud.panel(tuning.panel(), texts);
  }

  /**
   * The keys of the tuning panel, shown above it while it is open.
   *
   * @return one line; empty when the lab has stopped
   */
  public String panelHelp() {
    return stopped() ? "" : texts.get("lab.panelHelp");
  }

  /**
   * The values in the tuning panel.
   *
   * @return one line per value, in the order of {@link #panelNames()}; empty when the panel is
   *     closed or the lab has stopped
   */
  public List<String> panelValues() {
    return stopped() || !panelOpen ? List.of() : LabHud.panelValues(tuning.panel());
  }

  /**
   * The key help shown at the bottom of the screen.
   *
   * @return one line; empty when the lab has stopped
   */
  public String help() {
    return stopped() ? "" : texts.get("lab.help");
  }

  /**
   * What is shown instead of the lab when it has stopped: what stopped it, and the way out.
   *
   * @return the lines, top to bottom; empty while the lab runs
   */
  public List<String> failureLines() {
    return failure;
  }

  /**
   * The world of the flight in progress, read-only.
   *
   * @return the view
   * @throws IllegalStateException when the lab could not start
   */
  public WorldView view() {
    if (match == null) {
      throw new IllegalStateException("the lab did not start");
    }
    return match.view();
  }
}
