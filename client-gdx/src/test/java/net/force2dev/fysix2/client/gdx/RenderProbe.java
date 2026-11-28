package net.force2dev.fysix2.client.gdx;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.PixmapIO;
import com.badlogic.gdx.graphics.glutils.FrameBuffer;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.zip.Deflater;
import net.force2dev.fysix2.client.gdx.render.DistortionStage;
import net.force2dev.fysix2.client.gdx.render.DrawListPainter;
import net.force2dev.fysix2.client.gdx.render.LabInterface;
import net.force2dev.fysix2.client.gdx.render.ProbeScene;
import net.force2dev.fysix2.client.gdx.render.RenderPipeline;
import net.force2dev.fysix2.client.gdx.render.RenderStage;
import net.force2dev.fysix2.client.gdx.render.TextPainter;
import net.force2dev.fysix2.client.gdx.render.WorldStage;
import net.force2dev.fysix2.clientcore.api.Camera;
import net.force2dev.fysix2.clientcore.api.CameraState;
import net.force2dev.fysix2.clientcore.api.ClientTuning;
import net.force2dev.fysix2.clientcore.api.DrawList;
import net.force2dev.fysix2.clientcore.api.FrameContext;
import net.force2dev.fysix2.clientcore.api.LabHud;
import net.force2dev.fysix2.clientcore.api.Particles;
import net.force2dev.fysix2.clientcore.api.Ring;
import net.force2dev.fysix2.clientcore.api.SceneBuilder;
import net.force2dev.fysix2.clientcore.api.TuningPanel;
import net.force2dev.fysix2.format.api.Formats;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.ShipDef;
import net.force2dev.fysix2.format.api.TuningSet;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.SimConstants;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.sim.api.Simulations;
import net.force2dev.fysix2.sim.api.TickInput;

/**
 * Renders fixed scenes through the real pipeline in a hidden window and writes them as PNG files,
 * so that ordinary tests can compare them with reference images.
 *
 * <p>Run by the Gradle task {@code renderProbe}; the argument is the output directory. Writes:
 *
 * <ul>
 *   <li>{@code world.png}: the scene after the world stage only
 *   <li>{@code norings.png}: world and distortion with no shockwave fronts
 *   <li>{@code distorted.png}: world and distortion with one front, without glow
 *   <li>{@code chain.png}: the program's standard chain (world, distortion, glow) with one front
 *   <li>{@code screen.png}: the same frame presented at screen size with an interface marker drawn
 *       last, right on the shockwave front
 *   <li>{@code lab.png}, {@code lab-wide.png}, {@code lab-dense.png}: the flight lab as the program
 *       draws it, at the shipped zoom, zoomed out, and on a screen twice as dense
 *   <li>{@code lab-screen.png}: the lab's whole screen with measurements and the tuning panel
 *   <li>{@code lab-failure.png}: the message shown when the lab cannot start
 *   <li>{@code timing.properties}: mean frame time of the full chain with eight fronts at 1920x1080
 * </ul>
 */
public final class RenderProbe extends ApplicationAdapter {

  static final int WIDTH = 640;
  static final int HEIGHT = 360;
  private static final int TIMED_FRAMES = 120;

  private final Path outputDir;
  private boolean done;

  private RenderProbe(Path outputDir) {
    this.outputDir = outputDir;
  }

  /**
   * Starts the probe.
   *
   * @param args the output directory
   */
  public static void main(String[] args) {
    Lwjgl3ApplicationConfiguration config = new Lwjgl3ApplicationConfiguration();
    config.setTitle("fysix2 render probe");
    config.setWindowedMode(WIDTH, HEIGHT);
    config.setInitialVisible(false);
    config.disableAudio(true);
    config.useVsync(false);
    config.setForegroundFPS(0);
    try {
      new Lwjgl3Application(new RenderProbe(Path.of(args[0])), config);
    } catch (RuntimeException e) {
      System.err.println(
          "The render probe could not open its window. It needs a logged-in desktop session with"
              + " the display awake (a sleeping display reports no monitor).");
      throw e;
    }
  }

  @Override
  public void render() {
    if (done) {
      return;
    }
    done = true;
    try {
      Files.createDirectories(outputDir);
      renderImages();
      renderFlightLab();
      measureFullChain();
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    } finally {
      Gdx.app.exit();
    }
  }

  private void renderImages() {
    FrameContext calm = new FrameContext(WIDTH, HEIGHT, List.of());
    FrameContext wave =
        new FrameContext(WIDTH, HEIGHT, List.of(new Ring(RING_X, RING_Y, RING_RADIUS, 18f, 14f)));

    save("world.png", calm, List.of(new WorldStage(new ProbeScene())));
    save("norings.png", calm, List.of(new WorldStage(new ProbeScene()), new DistortionStage()));
    save("distorted.png", wave, List.of(new WorldStage(new ProbeScene()), new DistortionStage()));
    RenderPipeline standard = RenderPipeline.standard(WIDTH, HEIGHT, new ProbeScene());
    try {
      standard.render(wave);
      write("chain.png", standard.readPixels());
      write("screen.png", presented(standard));
    } finally {
      standard.dispose();
    }
  }

  /**
   * Centre of the shockwave front, above the middle of the image so that a front drawn at the wrong
   * height, or an image turned upside down, shows.
   */
  static final int RING_X = WIDTH / 2;

  static final int RING_Y = HEIGHT * 3 / 5;
  static final int RING_RADIUS = HEIGHT / 3;

  /** Where the interface marker is drawn: on the shockwave front, where distortion is largest. */
  static final int MARKER_SIZE = 40;

  static final int MARKER_X = RING_X + RING_RADIUS - MARKER_SIZE / 2;
  static final int MARKER_Y = RING_Y - MARKER_SIZE / 2;

  /** Presents the frame into an off-screen stand-in for the screen and reads it back. */
  private static Pixmap presented(RenderPipeline pipeline) {
    ShapeRenderer shapes = new ShapeRenderer();
    try {
      return presented(
          pipeline,
          WIDTH,
          HEIGHT,
          (width, height) -> {
            shapes.getProjectionMatrix().setToOrtho2D(0, 0, width, height);
            shapes.updateMatrices();
            shapes.begin(ShapeRenderer.ShapeType.Filled);
            shapes.setColor(Color.MAGENTA);
            shapes.rect(MARKER_X, MARKER_Y, MARKER_SIZE, MARKER_SIZE);
            shapes.end();
          });
    } finally {
      shapes.dispose();
    }
  }

  private static Pixmap presented(
      RenderPipeline pipeline, int width, int height, RenderPipeline.InterfacePainter ui) {
    FrameBuffer screen = new FrameBuffer(Pixmap.Format.RGBA8888, width, height, false);
    try {
      screen.begin();
      Gdx.gl.glClearColor(0f, 0f, 0f, 1f);
      Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
      pipeline.present(width, height, ui);
      Pixmap pixels = Pixmap.createFromFrameBuffer(0, 0, width, height);
      screen.end();
      return pixels;
    } finally {
      screen.dispose();
    }
  }

  private void save(String name, FrameContext context, List<RenderStage> stages) {
    RenderPipeline pipeline = new RenderPipeline(context.width(), context.height(), stages);
    try {
      pipeline.render(context);
      write(name, pipeline.readPixels());
    } finally {
      pipeline.dispose();
    }
  }

  private void write(String name, Pixmap pixels) {
    try {
      PixmapIO.writePNG(
          Gdx.files.absolute(outputDir.resolve(name).toString()),
          pixels,
          Deflater.DEFAULT_COMPRESSION,
          true);
    } finally {
      pixels.dispose();
    }
  }

  /**
   * The flight lab as the program draws it: the shipped level, a ship that has thrust for a second
   * and a half so that it has left a trail, drawn through the standard chain.
   */
  private void renderFlightLab() {
    LevelDef level = Formats.readLevel(asset("levels/flyglabb.json"), "flyglabb.json");
    TuningSet tuning = Formats.readTuning(asset("data/tuning.json"), "tuning.json");
    ShipDef ship = Formats.readShip(asset("data/ships/fighter.json"), "fighter.json");
    ClientTuning clientTuning = new ClientTuning(tuning);
    Simulation simulation = Simulations.create(level, tuning, 1);
    Particles particles = new Particles(20_000, 1L);
    PlayerInput thrustAndTurn = new PlayerInput(-0.4f, 1f, 0, Float.NaN);
    for (int tick = 0; tick < 180; tick++) {
      simulation.step(new TickInput(tick, List.of(thrustAndTurn), List.of()), event -> {});
      particles.emitExhaust(simulation.view().ship(0), SimConstants.TICK_SECONDS, clientTuning);
      particles.update(simulation.view(), SimConstants.TICK_SECONDS, clientTuning);
    }
    renderFlightLab(simulation, particles, ship, clientTuning, 1280, 720, "lab.png");
    // The same view on a screen twice as dense, as on a laptop with a high-resolution display.
    renderFlightLab(simulation, particles, ship, clientTuning, 2560, 1440, "lab-dense.png");
    renderLabScreen(simulation, particles, ship, clientTuning, tuning);
    clientTuning.set("camera.zoom", 0.25);
    renderFlightLab(simulation, particles, ship, clientTuning, 1280, 720, "lab-wide.png");
  }

  private void renderFlightLab(
      Simulation simulation,
      Particles particles,
      ShipDef ship,
      ClientTuning clientTuning,
      int width,
      int height,
      String file) {
    {
      CameraState camera = Camera.follow(simulation.view().ship(0), 0, clientTuning, height);
      DrawListPainter painter = new DrawListPainter();
      painter.show(
          SceneBuilder.build(simulation.view(), 0, camera, particles, ship, width, height));
      RenderPipeline pipeline = RenderPipeline.standard(width, height, painter);
      try {
        pipeline.render(new FrameContext(width, height, List.of()));
        write(file, pipeline.readPixels());
      } finally {
        pipeline.dispose();
      }
    }
  }

  /**
   * The whole screen of the lab with the tuning panel open, and the message shown when the lab
   * cannot start.
   */
  private void renderLabScreen(
      Simulation simulation,
      Particles particles,
      ShipDef ship,
      ClientTuning clientTuning,
      TuningSet tuning) {
    int width = 1280;
    int height = 720;
    DrawListPainter painter = new DrawListPainter();
    CameraState camera = Camera.follow(simulation.view().ship(0), 0, clientTuning, height);
    painter.show(SceneBuilder.build(simulation.view(), 0, camera, particles, ship, width, height));
    RenderPipeline pipeline = RenderPipeline.standard(width, height, painter);
    TextPainter text = new TextPainter();
    try {
      pipeline.render(new FrameContext(width, height, List.of()));
      LabHud.Timing timing = new LabHud.Timing(60, 0.02, 1.5);
      TuningPanel panel = new TuningPanel(tuning);
      write(
          "lab-screen.png",
          presented(
              pipeline,
              width,
              height,
              (w, h) ->
                  LabInterface.paint(
                      text,
                      w,
                      h,
                      LabHud.status(simulation.view(), particles, timing),
                      LabHud.panel(panel),
                      LabHud.panelValues(panel),
                      LabHud.help())));
      painter.show(new DrawList());
      pipeline.render(new FrameContext(width, height, List.of()));
      write(
          "lab-failure.png",
          presented(
              pipeline,
              width,
              height,
              (w, h) ->
                  LabInterface.paintFailure(
                      text,
                      w,
                      h,
                      LabHud.failure(
                          "levels/flyglabb.json: walls[0].points: the field is missing"))));
    } finally {
      text.dispose();
      pipeline.dispose();
    }
  }

  private static ByteArrayInputStream asset(String path) {
    return new ByteArrayInputStream(Gdx.files.internal(path).readBytes());
  }

  /** Technical spike S2: what the full chain costs with the largest number of fronts. */
  private void measureFullChain() throws IOException {
    int width = 1920;
    int height = 1080;
    List<Ring> rings = new ArrayList<>();
    for (int i = 0; i < FrameContext.MAX_RINGS; i++) {
      rings.add(new Ring(width * (i + 1) / 9f, height / 2f, 120f + 40f * i, 24f, 16f));
    }
    FrameContext context = new FrameContext(width, height, rings);
    RenderPipeline pipeline = RenderPipeline.standard(width, height, new ProbeScene());
    try {
      for (int i = 0; i < 10; i++) {
        pipeline.render(context);
      }
      Gdx.gl.glFinish();
      long start = System.nanoTime();
      for (int i = 0; i < TIMED_FRAMES; i++) {
        pipeline.render(context);
      }
      Gdx.gl.glFinish();
      double meanMillis = (System.nanoTime() - start) / 1_000_000.0 / TIMED_FRAMES;
      String report =
          String.format(
              Locale.ROOT,
              "renderer=%s%nwidth=%d%nheight=%d%nrings=%d%nframes=%d%nmeanFrameMillis=%.3f%n",
              Gdx.gl.glGetString(GL20.GL_RENDERER),
              width,
              height,
              rings.size(),
              TIMED_FRAMES,
              meanMillis);
      Files.writeString(outputDir.resolve("timing.properties"), report);
    } finally {
      pipeline.dispose();
    }
  }
}
