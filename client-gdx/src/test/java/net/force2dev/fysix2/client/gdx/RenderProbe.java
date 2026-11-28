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
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.zip.Deflater;
import net.force2dev.fysix2.client.gdx.render.DistortionStage;
import net.force2dev.fysix2.client.gdx.render.FrameContext;
import net.force2dev.fysix2.client.gdx.render.ProbeScene;
import net.force2dev.fysix2.client.gdx.render.RenderPipeline;
import net.force2dev.fysix2.client.gdx.render.RenderStage;
import net.force2dev.fysix2.client.gdx.render.Ring;
import net.force2dev.fysix2.client.gdx.render.WorldStage;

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
    RenderPipeline standard = RenderPipeline.standard(WIDTH, HEIGHT, new ProbeScene(), 0.6f);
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
    FrameBuffer screen = new FrameBuffer(Pixmap.Format.RGBA8888, WIDTH, HEIGHT, false);
    ShapeRenderer shapes = new ShapeRenderer();
    try {
      screen.begin();
      Gdx.gl.glClearColor(0f, 0f, 0f, 1f);
      Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
      pipeline.present(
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
      Pixmap pixels = Pixmap.createFromFrameBuffer(0, 0, WIDTH, HEIGHT);
      screen.end();
      return pixels;
    } finally {
      shapes.dispose();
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

  /** Technical spike S2: what the full chain costs with the largest number of fronts. */
  private void measureFullChain() throws IOException {
    int width = 1920;
    int height = 1080;
    List<Ring> rings = new ArrayList<>();
    for (int i = 0; i < FrameContext.MAX_RINGS; i++) {
      rings.add(new Ring(width * (i + 1) / 9f, height / 2f, 120f + 40f * i, 24f, 16f));
    }
    FrameContext context = new FrameContext(width, height, rings);
    RenderPipeline pipeline = RenderPipeline.standard(width, height, new ProbeScene(), 0.6f);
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
