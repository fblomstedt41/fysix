package net.force2dev.fysix2.clientcore.api;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.LongSupplier;
import net.force2dev.fysix2.clientcore.internal.AutoZoom;
import net.force2dev.fysix2.clientcore.internal.Camera;
import net.force2dev.fysix2.clientcore.internal.CameraState;
import net.force2dev.fysix2.clientcore.internal.ClientTuning;
import net.force2dev.fysix2.clientcore.internal.LabHud;
import net.force2dev.fysix2.clientcore.internal.Particles;
import net.force2dev.fysix2.clientcore.internal.SceneBuilder;
import net.force2dev.fysix2.clientcore.internal.TuningPanel;
import net.force2dev.fysix2.format.api.FormatException;
import net.force2dev.fysix2.format.api.Formats;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.ShipDef;
import net.force2dev.fysix2.format.api.TuningSet;
import net.force2dev.fysix2.session.api.Match;
import net.force2dev.fysix2.session.api.Recorder;
import net.force2dev.fysix2.session.api.Replay;
import net.force2dev.fysix2.session.api.ReplayHeader;
import net.force2dev.fysix2.sim.api.Command;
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
   */
  public record Environment(
      String build, LongSupplier nanoClock, System.Logger logger, Consumer<Flight> flights) {}

  private static final int MAX_PARTICLES = 20_000;

  /** Nothing in the lab is random yet; every flight has the same seed. */
  private static final long SEED = 0L;

  /** Seconds between two lines of measurements in the log. */
  private static final double LOG_INTERVAL = 10.0;

  /** How fast the zoom keys change the zoom: a doubling or halving in this many seconds. */
  private static final double ZOOM_DOUBLING_SECONDS = 0.6;

  private static final double MIN_ZOOM = 0.25;
  private static final double MAX_ZOOM = 8.0;

  /** The thickness of an explosion's front and how far it bends the image, in reference pixels. */
  private static final double FRONT_WIDTH = 24.0;

  private static final double FRONT_STRENGTH = 14.0;

  /** How long a notice about something that happened stays on the screen. */
  private static final double NOTICE_SECONDS = 4.0;

  /** How many points the predicted path is drawn with. */
  private static final int PATH_POINTS = 60;

  private final Environment environment;
  private final Controls controls = new Controls();

  private LevelDef level;
  private ShipDef ship;
  private TuningSet startTuning;
  private TuningSet tuning;
  private ClientTuning clientTuning;
  private TuningPanel panel;
  private ReplayHeader header;
  private Match match;
  private Recorder recorder;
  private Particles particles;
  private AutoZoom autoZoom;
  private double viewHalfHeight;
  private double aspect = 16.0 / 9.0;
  private boolean aid = true;
  private final List<Blast> blasts = new ArrayList<>();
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
   * Opens the lab. Never throws for a missing or broken file: the lab then opens stopped, with a
   * message that names the file and what is wrong with it, and no stand-in level (FX_R07.10).
   *
   * @param assets reads the level, the tuning values and the ship
   * @param environment what the lab needs from the program around it
   * @return the lab, running or stopped
   */
  public static LabSession open(Assets assets, Environment environment) {
    LabSession lab = new LabSession(environment);
    try {
      lab.load(assets);
      lab.start();
    } catch (FormatException | IllegalArgumentException e) {
      lab.startFailed = true;
      lab.fail("Flyglabbet kan inte startas:", "Esc avslutar.", e);
    }
    return lab;
  }

  private static byte[] required(Assets assets, String path) {
    byte[] content = assets.read(path);
    if (content == null) {
      throw new FormatException(path, "the file is missing");
    }
    return content;
  }

  private void load(Assets assets) {
    byte[] levelBytes = required(assets, LEVEL_FILE);
    byte[] tuningBytes = required(assets, TUNING_FILE);
    byte[] shipBytes = required(assets, SHIP_FILE);
    level = Formats.readLevel(new ByteArrayInputStream(levelBytes), LEVEL_FILE);
    startTuning = Formats.readTuning(new ByteArrayInputStream(tuningBytes), TUNING_FILE);
    ship = Formats.readShip(new ByteArrayInputStream(shipBytes), SHIP_FILE);
    // Every value in the file must be one the game uses, and every value the game uses must be
    // there: a misspelt name would otherwise be a dead row in the panel and a missing one a crash.
    List<String> known = new ArrayList<>(Simulations.tuningNames());
    known.addAll(ClientTuning.names());
    for (String name : startTuning.values().keySet()) {
      if (!known.contains(name)) {
        throw new FormatException(TUNING_FILE, "values." + name + ": no part of the game uses it");
      }
    }
    for (String name : known) {
      if (!startTuning.values().containsKey(name)) {
        throw new FormatException(TUNING_FILE, "values." + name + ": the value is missing");
      }
    }
    for (String name : ClientTuning.names()) {
      String problem = ClientTuning.problem(name, startTuning.value(name));
      if (!problem.isEmpty()) {
        throw new FormatException(TUNING_FILE, "values." + name + ": " + problem);
      }
    }
    ByteArrayOutputStream data = new ByteArrayOutputStream();
    data.writeBytes(tuningBytes);
    data.writeBytes(shipBytes);
    header =
        new ReplayHeader(
            environment.build(),
            Replay.checksum(levelBytes),
            Replay.checksum(data.toByteArray()),
            1,
            SEED);
    resetTuning();
  }

  private void resetTuning() {
    tuning = startTuning;
    clientTuning = new ClientTuning(tuning);
    panel = new TuningPanel(tuning);
  }

  /**
   * Starts a flight from the start point with the tuning values as they are now. The simulation is
   * always created from the values in the file, and those the player has changed are sent as
   * commands in the first step, so that the recording alone reproduces the flight.
   */
  private void start() {
    match = new Match(Simulations.create(level, startTuning, 1, SEED), List.of(controls));
    recorder = new Recorder(header);
    match.addInputListener(recorder);
    for (String name : Simulations.tuningNames()) {
      if (tuning.value(name) != startTuning.value(name)) {
        match.submit(new Command.SetTuning(name, tuning.value(name)));
      }
    }
    particles = new Particles(MAX_PARTICLES, 1L);
    blasts.clear();
    notice = "";
    autoZoom = new AutoZoom();
    viewHalfHeight = autoZoom.update(match.view(), match.view().ship(0), clientTuning, aspect, 0);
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
          resetTuning();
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
          panel.up();
        }
        if (down) {
          panel.down();
        }
        if (less) {
          adjust(-1);
        }
        if (more) {
          adjust(1);
        }
      }
      zoom(now, seconds);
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
      particles.emitExhaust(match.view().ship(0), seconds, clientTuning);
      particles.update(match.view(), seconds, clientTuning);
      viewHalfHeight =
          autoZoom.update(match.view(), match.view().ship(0), clientTuning, aspect, seconds);
      // The visible front of each explosion travels outward and is gone when it has reached as
      // far as the explosion did.
      for (Blast blast : blasts) {
        blast.age += seconds;
      }
      noticeLeft -= seconds;
      if (noticeLeft <= 0) {
        notice = "";
      }
      blasts.removeIf(blast -> blast.age * clientTuning.blastFrontSpeed() > blast.radius);
      sinceLogged += seconds;
      if (sinceLogged >= LOG_INTERVAL) {
        sinceLogged = 0;
        LabHud.log(environment.logger(), match.view(), particles, timing());
      }
    } catch (RuntimeException e) {
      fail("Flyglabbet stannade:", "R börjar om med startvärdena. Esc avslutar.", e);
    }
  }

  /** An explosion whose front is still travelling outward on the screen. */
  private static final class Blast {
    final double x;
    final double y;
    final double radius;
    double age;

    Blast(double x, double y, double radius) {
      this.x = x;
      this.y = y;
      this.radius = radius;
    }
  }

  private void noted(SimEvent event) {
    if (event instanceof SimEvent.Exploded exploded) {
      blasts.add(new Blast(exploded.x(), exploded.y(), exploded.radius()));
    } else if (event instanceof SimEvent.SlingBonus bonus) {
      // The push is small beside what the engine gives, so it is said in words when it comes.
      notice = String.format(Locale.ROOT, "SLUNGA  +%.0f e/s  (%s)", bonus.gain(), bonus.bodyId());
      noticeLeft = NOTICE_SECONDS;
    }
  }

  /** The point the sandbox acts on: a set distance in front of the ship's nose. */
  private double[] inFront() {
    ShipState flown = match.view().ship(0);
    double distance = clientTuning.sandboxDistance();
    return new double[] {
      flown.x() + Math.cos(flown.heading()) * distance,
      flown.y() + Math.sin(flown.heading()) * distance
    };
  }

  /**
   * Sandbox: puts a loose object in front of the ship, moving as the ship does. Where it cannot be
   * put (in a wall, in a body, or when the world is full) nothing happens but a line in the log.
   */
  private void putObject() {
    double[] at = inFront();
    String problem =
        match.view().placementProblem(at[0], at[1], clientTuning.sandboxObjectRadius());
    if (!problem.isEmpty() || !(clientTuning.sandboxObjectMass() > 0)) {
      environment.logger().log(System.Logger.Level.INFO, "sandlåda: inget föremål: " + problem);
      return;
    }
    ShipState flown = match.view().ship(0);
    match.submit(
        new Command.SpawnFreeBody(
            at[0],
            at[1],
            flown.velocityX(),
            flown.velocityY(),
            clientTuning.sandboxObjectRadius(),
            clientTuning.sandboxObjectMass()));
  }

  /** Sandbox: sets off an explosion in front of the ship. */
  private void setOffBlast() {
    double[] at = inFront();
    if (!(clientTuning.blastRadius() > 0)) {
      return;
    }
    match.submit(
        new Command.Explode(at[0], at[1], clientTuning.blastPush(), clientTuning.blastRadius()));
  }

  private void zoom(Controls now, double seconds) {
    int direction = (now.isHeld(Control.ZOOM_IN) ? 1 : 0) - (now.isHeld(Control.ZOOM_OUT) ? 1 : 0);
    if (direction == 0 || seconds <= 0) {
      return;
    }
    double factor = Math.pow(2.0, direction * seconds / ZOOM_DOUBLING_SECONDS);
    double zoom = Math.max(MIN_ZOOM, Math.min(MAX_ZOOM, clientTuning.cameraZoom() * factor));
    tuning = tuning.with("camera.zoom", zoom);
    clientTuning.set("camera.zoom", zoom);
    panel.show("camera.zoom", zoom);
  }

  /**
   * Moves the selected value one notch. The change goes to the client, or to the simulation as a
   * recorded command. A value the simulation would refuse is not sent: the panel stays at the last
   * value that is allowed.
   */
  private void adjust(int direction) {
    TuningPanel.Change change = panel.adjust(direction);
    boolean clients = ClientTuning.names().contains(change.name());
    String problem =
        clients
            ? ClientTuning.problem(change.name(), change.value())
            : Simulations.tuningProblem(change.name(), change.value());
    if (!problem.isEmpty()) {
      panel.adjust(-direction);
      environment.logger().log(System.Logger.Level.INFO, "reglage: " + problem);
      return;
    }
    tuning = tuning.with(change.name(), change.value());
    if (!clientTuning.set(change.name(), change.value())) {
      match.submit(new Command.SetTuning(change.name(), change.value()));
    }
    environment
        .logger()
        .log(
            System.Logger.Level.INFO,
            String.format(Locale.ROOT, "reglage: %s = %s", change.name(), change.value()));
  }

  private void fail(String heading, String wayOut, RuntimeException e) {
    environment.logger().log(System.Logger.Level.ERROR, heading, e);
    String problem = e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage();
    failure = List.of(heading, problem, "", wayOut);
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
    environment.flights().accept(new Flight(replay, tuningLines()));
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

  private List<String> tuningLines() {
    List<String> lines = new ArrayList<>();
    for (Map.Entry<String, Double> entry : tuning.values().entrySet()) {
      double start = startTuning.value(entry.getKey());
      String line = String.format(Locale.ROOT, "%s = %s", entry.getKey(), entry.getValue());
      if (start != entry.getValue()) {
        line += String.format(Locale.ROOT, "   (startvärde %s)", start);
      }
      lines.add(line);
    }
    return lines;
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
                        clientTuning.assistPathSeconds(),
                        PATH_POINTS);
        shown = new SceneBuilder.Aid(true, path);
      }
      return SceneBuilder.build(
          match.view(), match.alpha(), camera, particles, ship, screenWidth, screenHeight, shown);

    } catch (RuntimeException e) {
      // Drawing must not take the program down: the lab stops, as for any other error.
      fail("Flyglabbet stannade:", "R börjar om med startvärdena. Esc avslutar.", e);
      return new DrawList();
    }
  }

  private CameraState camera(int screenWidth, int screenHeight) {
    aspect = (double) screenWidth / screenHeight;
    return Camera.follow(
        match.view().ship(0),
        match.alpha(),
        viewHalfHeight,
        clientTuning.cameraZoom(),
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
    if (stopped() || blasts.isEmpty()) {
      return List.of();
    }
    CameraState camera = camera(screenWidth, screenHeight);
    double scale = Camera.screenScale(screenHeight);
    List<Ring> rings = new ArrayList<>();
    for (int i = blasts.size() - 1; i >= 0 && rings.size() < FrameContext.MAX_RINGS; i--) {
      Blast blast = blasts.get(i);
      double front = blast.age * clientTuning.blastFrontSpeed();
      // The front weakens as it travels and is gone where the explosion's reach ends.
      double left = 1 - front / blast.radius;
      rings.add(
          new Ring(
              camera.screenX(blast.x, screenWidth),
              camera.screenY(blast.y, screenHeight),
              (float) (front * camera.zoom()),
              (float) (FRONT_WIDTH * scale),
              (float) (FRONT_STRENGTH * left * scale)));
    }
    return rings;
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
    List<String> lines = new ArrayList<>(LabHud.status(match.view(), particles, timing()));
    lines.add(notice);
    return lines;
  }

  /**
   * The names in the tuning panel, with a marker at the selected one.
   *
   * @return one line per value; empty when the panel is closed or the lab has stopped
   */
  public List<String> panelNames() {
    return stopped() || !panelOpen ? List.of() : LabHud.panel(panel);
  }

  /**
   * The values in the tuning panel.
   *
   * @return one line per value, in the order of {@link #panelNames()}; empty when the panel is
   *     closed or the lab has stopped
   */
  public List<String> panelValues() {
    return stopped() || !panelOpen ? List.of() : LabHud.panelValues(panel);
  }

  /**
   * The key help shown at the bottom of the screen.
   *
   * @return one line
   */
  public String help() {
    return LabHud.help();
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
