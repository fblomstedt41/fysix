package net.force2dev.fysix2.desktop;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import java.io.ByteArrayInputStream;
import java.lang.System.Logger;
import java.lang.System.Logger.Level;
import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.client.gdx.render.DrawListPainter;
import net.force2dev.fysix2.client.gdx.render.LabInterface;
import net.force2dev.fysix2.client.gdx.render.RenderPipeline;
import net.force2dev.fysix2.client.gdx.render.TextPainter;
import net.force2dev.fysix2.clientcore.api.Camera;
import net.force2dev.fysix2.clientcore.api.CameraState;
import net.force2dev.fysix2.clientcore.api.ClientTuning;
import net.force2dev.fysix2.clientcore.api.Control;
import net.force2dev.fysix2.clientcore.api.Controls;
import net.force2dev.fysix2.clientcore.api.FrameContext;
import net.force2dev.fysix2.clientcore.api.LabHud;
import net.force2dev.fysix2.clientcore.api.Particles;
import net.force2dev.fysix2.clientcore.api.SceneBuilder;
import net.force2dev.fysix2.clientcore.api.TuningPanel;
import net.force2dev.fysix2.format.api.FormatException;
import net.force2dev.fysix2.format.api.Formats;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.ShipDef;
import net.force2dev.fysix2.format.api.TuningSet;
import net.force2dev.fysix2.session.api.Match;
import net.force2dev.fysix2.sim.api.Command;
import net.force2dev.fysix2.sim.api.SimEvent;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.sim.api.Simulations;

/**
 * The flight lab of wave W1: one ship in the level "Flyglabbet", with a panel for changing the
 * tuning values while flying.
 *
 * <p>Only wiring lives here. What the camera shows, what is drawn and how keys become controls is
 * decided in the client logic module; the rules are in the simulation.
 */
final class FlightLab extends ApplicationAdapter {

  private static final Logger LOG = System.getLogger(FlightLab.class.getName());
  private static final String LEVEL_FILE = "levels/flyglabb.json";
  private static final String TUNING_FILE = "data/tuning.json";
  private static final String SHIP_FILE = "data/ships/fighter.json";
  private static final int MAX_PARTICLES = 20_000;

  /** Seconds between two lines of measurements in the log. */
  private static final float LOG_INTERVAL = 10f;

  private final Controls controls = new Controls();
  private final DrawListPainter painter = new DrawListPainter();
  private final List<SimEvent> events = new ArrayList<>();

  private RenderPipeline pipeline;
  private TextPainter text;
  private int width;
  private int height;

  private LevelDef level;
  private TuningSet tuning;
  private ShipDef ship;
  private ClientTuning clientTuning;
  private TuningPanel panel;
  private Match match;
  private Particles particles;
  private boolean panelOpen;

  /** Set when the lab cannot run; shown instead of the game (FX_R07.10, FX_R19.06). */
  private String failure;

  private double stepMillis;
  private double drawMillis;
  private float sinceLogged;
  private int windowedWidth = 1280;
  private int windowedHeight = 720;

  @Override
  public void create() {
    text = new TextPainter();
    try {
      level = Formats.readLevel(open(LEVEL_FILE), LEVEL_FILE);
      tuning = Formats.readTuning(open(TUNING_FILE), TUNING_FILE);
      ship = Formats.readShip(open(SHIP_FILE), SHIP_FILE);
      clientTuning = new ClientTuning(tuning);
      panel = new TuningPanel(tuning);
      restart();
    } catch (FormatException | IllegalArgumentException e) {
      fail(e);
    }
  }

  private static ByteArrayInputStream open(String path) {
    FileHandle file = Gdx.files.internal(path);
    if (!file.exists()) {
      throw new FormatException(path, "the file is missing");
    }
    return new ByteArrayInputStream(file.readBytes());
  }

  private void fail(RuntimeException e) {
    // Logged once; from here on only the message is shown, frame after frame, without retrying.
    LOG.log(Level.ERROR, "The flight lab cannot run", e);
    failure = e.getMessage();
  }

  /** Puts the ship back at the start point, keeping the tuning values as they are now. */
  private void restart() {
    Simulation simulation = Simulations.create(level, tuning, 1);
    match = new Match(simulation, List.of(controls));
    particles = new Particles(MAX_PARTICLES, 1L);
  }

  @Override
  public void resize(int newWidth, int newHeight) {
    if (newWidth <= 0 || newHeight <= 0) {
      return;
    }
    if (pipeline != null) {
      pipeline.dispose();
    }
    width = newWidth;
    height = newHeight;
    pipeline = RenderPipeline.standard(width, height, painter);
  }

  @Override
  public void render() {
    Keys.read(controls);
    if (controls.takePress(Control.QUIT)) {
      Gdx.app.exit();
      return;
    }
    if (controls.takePress(Control.FULLSCREEN)) {
      toggleFullscreen();
    }
    if (pipeline == null) {
      return;
    }
    if (failure == null) {
      try {
        advance(Gdx.graphics.getDeltaTime());
      } catch (RuntimeException e) {
        fail(e);
      }
    }
    draw();
  }

  private void advance(float seconds) {
    if (controls.takePress(Control.RESTART)) {
      restart();
    }
    if (controls.takePress(Control.PANEL_TOGGLE)) {
      panelOpen = !panelOpen;
    }
    if (panelOpen) {
      if (controls.takePress(Control.PANEL_UP)) {
        panel.up();
      }
      if (controls.takePress(Control.PANEL_DOWN)) {
        panel.down();
      }
      if (controls.takePress(Control.PANEL_LESS)) {
        apply(panel.adjust(-1));
      }
      if (controls.takePress(Control.PANEL_MORE)) {
        apply(panel.adjust(1));
      }
    }
    long before = System.nanoTime();
    events.clear();
    int steps = match.advance(seconds, events::add);
    if (steps > 0) {
      double millis = (System.nanoTime() - before) / 1_000_000.0 / steps;
      stepMillis += (millis - stepMillis) * 0.05;
    }
    particles.emitExhaust(match.simulation().view().ship(0), seconds, clientTuning);
    particles.update(match.simulation().view(), seconds, clientTuning);
    sinceLogged += seconds;
    if (sinceLogged >= LOG_INTERVAL) {
      sinceLogged = 0;
      LabHud.log(LOG, match.simulation().view(), particles, timing());
    }
  }

  private LabHud.Timing timing() {
    return new LabHud.Timing(Gdx.graphics.getFramesPerSecond(), stepMillis, drawMillis);
  }

  /** A change from the panel goes to the client, or to the simulation as a recorded command. */
  private void apply(TuningPanel.Change change) {
    tuning = tuning.with(change.name(), change.value());
    if (!clientTuning.set(change.name(), change.value())) {
      match.submit(new Command.SetTuning(change.name(), change.value()));
    }
  }

  private void draw() {
    long before = System.nanoTime();
    if (failure == null) {
      CameraState camera =
          Camera.follow(match.simulation().view().ship(0), match.alpha(), clientTuning, height);
      painter.show(
          SceneBuilder.build(
              match.simulation().view(), match.alpha(), camera, particles, ship, width, height));
    }
    pipeline.render(new FrameContext(width, height, List.of()));
    pipeline.present(width, height, this::drawInterface);
    drawMillis += ((System.nanoTime() - before) / 1_000_000.0 - drawMillis) * 0.05;
  }

  private void drawInterface(int targetWidth, int targetHeight) {
    if (failure != null) {
      LabInterface.paintFailure(text, targetWidth, targetHeight, LabHud.failure(failure));
      return;
    }
    LabInterface.paint(
        text,
        targetWidth,
        targetHeight,
        LabHud.status(match.simulation().view(), particles, timing()),
        panelOpen ? LabHud.panel(panel) : List.of(),
        panelOpen ? LabHud.panelValues(panel) : List.of(),
        LabHud.help());
  }

  private void toggleFullscreen() {
    if (Gdx.graphics.isFullscreen()) {
      Gdx.graphics.setWindowedMode(windowedWidth, windowedHeight);
    } else {
      windowedWidth = Gdx.graphics.getWidth();
      windowedHeight = Gdx.graphics.getHeight();
      // The display's current mode: full screen without changing the resolution (FX_R16.07).
      Gdx.graphics.setFullscreenMode(Gdx.graphics.getDisplayMode());
    }
  }

  @Override
  public void dispose() {
    if (pipeline != null) {
      pipeline.dispose();
    }
    text.dispose();
  }
}
