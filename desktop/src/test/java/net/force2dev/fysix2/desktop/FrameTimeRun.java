package net.force2dev.fysix2.desktop;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;
import com.badlogic.gdx.graphics.GL20;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.lang.management.ManagementFactory;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.logging.Handler;
import java.util.logging.Level;
import java.util.logging.LogRecord;
import java.util.logging.Logger;
import net.force2dev.fysix2.clientcore.api.GamePane;
import net.force2dev.fysix2.clientcore.api.StressMatch;

/**
 * The frame time of FX_R19.01 (`./gradlew :desktop:frameTime`, docs/adr/0102): the stress level is
 * played in the real window at 1920 × 1080 pixels for a set time after a warm-up, drawn as the game
 * draws a match, without the display's vertical sync so that each frame takes the time it needs.
 * The report gives the time between frames (mean, percentiles, the share above 16.7 ms against the
 * 1 % allowed), where the time of a frame goes, the load held, and the conditions. It measures; it
 * does not fail on the time.
 */
public final class FrameTimeRun extends ApplicationAdapter {

  private static final int WIDTH = 1920;
  private static final int HEIGHT = 1080;
  private static final double LIMIT_MILLIS = 16.7;
  private static final double ALLOWED_SHARE = 0.01;

  private final Game game = new Game(flight -> {}, replay -> {});
  private final double warmUp;
  private final double seconds;
  private final Path report;
  private final List<String> logged = new ArrayList<>();
  private final String loadAverage;
  private StressMatch stress;
  private int width;
  private int height;
  private double elapsed;
  private int resizes;
  private long previous;

  /** The time between frames, and the parts of each frame, in nanoseconds; while measuring. */
  private final List<long[]> frames = new ArrayList<>();

  private int[] fewest = {Integer.MAX_VALUE, Integer.MAX_VALUE, Integer.MAX_VALUE};
  private long[] sums = new long[4];

  private FrameTimeRun(double warmUp, double seconds, Path report) {
    this.warmUp = warmUp;
    this.seconds = seconds;
    this.report = report;
    this.loadAverage =
        String.format(
            Locale.ROOT,
            "%.2f",
            ManagementFactory.getOperatingSystemMXBean().getSystemLoadAverage());
  }

  /**
   * Runs the measurement.
   *
   * @param args the warm-up in seconds, the measured time in seconds, and the report file
   */
  public static void main(String[] args) {
    FrameTimeRun run =
        new FrameTimeRun(
            Double.parseDouble(args[0]), Double.parseDouble(args[1]), Path.of(args[2]));
    Lwjgl3ApplicationConfiguration config = DesktopLauncher.configuration("Fysix 2 frame time");
    // Every frame as fast as it can be made: no vertical sync and no cap.
    config.useVsync(false);
    config.setForegroundFPS(0);
    // The window is set to 1920 × 1080 pixels once the display's scale is known, below the size the
    // game lets a player go to on a display of two pixels a point.
    config.setWindowSizeLimits(-1, -1, -1, -1);
    Logger.getLogger("")
        .addHandler(
            new Handler() {
              @Override
              public void publish(LogRecord record) {
                if (record.getLevel().intValue() >= Level.WARNING.intValue()) {
                  run.logged.add(record.getLevel() + " " + record.getMessage());
                }
              }

              @Override
              public void flush() {}

              @Override
              public void close() {}
            });
    new Lwjgl3Application(run, config);
  }

  @Override
  public void create() {
    // The game applies the player's settings as it starts; the measurement wants a window and no
    // vertical sync whatever they say.
    game.create();
    Gdx.graphics.setVSync(false);
    stress = StressMatch.open(LabMode::read);
  }

  @Override
  public void resize(int newWidth, int newHeight) {
    width = newWidth;
    height = newHeight;
    game.resize(width, height);
  }

  @Override
  public void render() {
    if (Gdx.graphics.getBackBufferWidth() != WIDTH
        || Gdx.graphics.getBackBufferHeight() != HEIGHT) {
      // The display's scale is known once the window is up; until the window has the size, nothing
      // is measured.
      float scale = pixelsPerPoint();
      Gdx.graphics.setWindowedMode(Math.round(WIDTH / scale), Math.round(HEIGHT / scale));
      if (++resizes > 100) {
        throw new IllegalStateException(
            "the window cannot be made "
                + WIDTH
                + " × "
                + HEIGHT
                + " pixels: "
                + Gdx.graphics.getBackBufferWidth()
                + " × "
                + Gdx.graphics.getBackBufferHeight());
      }
      previous = 0;
      return;
    }
    long start = System.nanoTime();
    double delta = previous == 0 ? 1.0 / 60 : (start - previous) / 1e9;
    stress.frame(delta);
    long played = System.nanoTime();
    List<GamePane> panes = stress.panes(width, height);
    long laid = System.nanoTime();
    Gdx.gl.glViewport(0, 0, width, height);
    Gdx.gl.glClearColor(0f, 0f, 0.02f, 1f);
    Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
    game.drawMatch(panes, 1.0);
    long drawn = System.nanoTime();
    if (previous != 0) {
      elapsed += delta;
      if (elapsed > warmUp) {
        frames.add(new long[] {start - previous, played - start, laid - played, drawn - laid});
        StressMatch.Load load = stress.load();
        fewest[0] = Math.min(fewest[0], load.bodies());
        fewest[1] = Math.min(fewest[1], load.shots());
        fewest[2] = Math.min(fewest[2], load.particles());
        sums[0] += load.bodies();
        sums[1] += load.shots();
        sums[2] += load.particles();
        sums[3] += load.waves();
      }
    }
    previous = start;
    if (elapsed > warmUp + seconds) {
      write();
      Gdx.app.exit();
    }
  }

  private static com.badlogic.gdx.backends.lwjgl3.Lwjgl3Graphics graphics() {
    return (com.badlogic.gdx.backends.lwjgl3.Lwjgl3Graphics) Gdx.graphics;
  }

  /**
   * The display's pixels a point: the window's size is set in points, and the game draws in pixels
   * (HdpiMode.Pixels), where libGDX's own back buffer scale is one.
   */
  private static float pixelsPerPoint() {
    return (float) Gdx.graphics.getBackBufferWidth() / graphics().getLogicalWidth();
  }

  private static double millis(long nanos) {
    return nanos / 1e6;
  }

  private void write() {
    int n = frames.size();
    long[] intervals = new long[n];
    long[] parts = new long[3];
    long over = 0;
    long total = 0;
    for (int i = 0; i < n; i++) {
      long[] frame = frames.get(i);
      intervals[i] = frame[0];
      total += frame[0];
      for (int p = 0; p < 3; p++) {
        parts[p] += frame[p + 1];
      }
      if (millis(frame[0]) > LIMIT_MILLIS) {
        over++;
      }
    }
    long[] sorted = intervals.clone();
    Arrays.sort(sorted);
    double share = (double) over / n;
    double mean = millis(total) / n;
    StringBuilder text = new StringBuilder("# Frame time in the stress level (FX_R19.01)\n\n");
    text.append(
        String.format(
            Locale.ROOT,
            "**%s.** %.2f %% of the frames took longer than %.1f ms (at most %.0f %% allowed).%n%n",
            share <= ALLOWED_SHARE ? "Within the limit" : "Over the limit",
            share * 100,
            LIMIT_MILLIS,
            ALLOWED_SHARE * 100));
    text.append("## Time between frames\n\n");
    text.append(
        String.format(
            Locale.ROOT,
            "- %d frames in %.1f s after %.0f s of warm-up: %.1f frames a second%n",
            n,
            millis(total) / 1000,
            warmUp,
            n / (millis(total) / 1000)));
    text.append(String.format(Locale.ROOT, "- mean %.2f ms%n", mean));
    for (double p : new double[] {50, 90, 95, 99, 99.9}) {
      text.append(
          String.format(
              Locale.ROOT, "- %s th percentile %.2f ms%n", trim(p), millis(percentile(sorted, p))));
    }
    text.append(String.format(Locale.ROOT, "- longest %.2f ms%n", millis(sorted[n - 1])));
    text.append(
        String.format(
            Locale.ROOT,
            "- frames over %.1f ms: %d, %.2f %%%n%n",
            LIMIT_MILLIS,
            over,
            share * 100));
    text.append("## Where a frame's time goes, mean\n\n");
    text.append(
        String.format(
            Locale.ROOT,
            "- the match played on, the picture moved and the particles filled: %.2f ms%n",
            millis(parts[0]) / n));
    text.append(
        String.format(
            Locale.ROOT,
            "- the panes made into shapes to draw (scene, display): %.2f ms%n",
            millis(parts[1]) / n));
    text.append(
        String.format(
            Locale.ROOT,
            "- drawing, as the processor sees it (the pipeline's calls): %.2f ms%n",
            millis(parts[2]) / n));
    text.append(
        String.format(
            Locale.ROOT,
            "- the rest, mostly waiting for the graphics card and the buffer swap: %.2f ms%n%n",
            mean - (millis(parts[0]) + millis(parts[1]) + millis(parts[2])) / n));
    text.append("## The load held while measuring\n\n");
    text.append(
        String.format(
            Locale.ROOT,
            "- level A, ships and rocks: %.1f on average, %d at the fewest (%d asked)%n",
            (double) sums[0] / n,
            fewest[0],
            StressMatch.BODIES));
    text.append(
        String.format(
            Locale.ROOT,
            "- level B, shots: %.1f on average, %d at the fewest (%d asked)%n",
            (double) sums[1] / n,
            fewest[1],
            StressMatch.SHOTS));
    text.append(
        String.format(
            Locale.ROOT,
            "- level C, particles: %.1f on average, %d at the fewest (%d asked)%n",
            (double) sums[2] / n,
            fewest[2],
            StressMatch.PARTICLES));
    text.append(
        String.format(
            Locale.ROOT,
            "- live shockwaves: %.2f on average (%d asked)%n%n",
            (double) sums[3] / n,
            StressMatch.WAVES));
    text.append("## Conditions\n\n");
    text.append(
        String.format(
            Locale.ROOT,
            "- drawn at %d × %d pixels (a window of %.0f × %.0f points on a display of %.0f pixels a"
                + " point), vertical sync off, no frame cap%n",
            Gdx.graphics.getBackBufferWidth(),
            Gdx.graphics.getBackBufferHeight(),
            (double) graphics().getLogicalWidth(),
            (double) graphics().getLogicalHeight(),
            (double) pixelsPerPoint()));
    text.append(
        String.format(
            Locale.ROOT,
            "- display: %s, %d Hz%n",
            Gdx.graphics.getMonitor().name,
            Gdx.graphics.getDisplayMode().refreshRate));
    text.append("- graphics: ")
        .append(Gdx.gl.glGetString(GL20.GL_RENDERER))
        .append(", OpenGL ")
        .append(Gdx.gl.glGetString(GL20.GL_VERSION))
        .append('\n');
    text.append("- system: ")
        .append(System.getProperty("os.name"))
        .append(' ')
        .append(System.getProperty("os.version"))
        .append(' ')
        .append(System.getProperty("os.arch"))
        .append(", ")
        .append(Runtime.getRuntime().availableProcessors())
        .append(" processors\n");
    text.append("- java: ")
        .append(System.getProperty("java.vm.name"))
        .append(' ')
        .append(System.getProperty("java.runtime.version"))
        .append('\n');
    text.append("- the machine's load average when the run started: ")
        .append(loadAverage)
        .append(", when it ended: ")
        .append(
            String.format(
                Locale.ROOT,
                "%.2f",
                ManagementFactory.getOperatingSystemMXBean().getSystemLoadAverage()))
        .append('\n');
    text.append("- program version: ").append(Version.current()).append('\n');
    text.append("- no sound is played; the menus are not shown\n");
    text.append("- warnings and errors logged: ").append(logged.size()).append('\n');
    for (String line : logged) {
      text.append("  - ").append(line).append('\n');
    }
    try {
      Files.createDirectories(report.getParent());
      Files.writeString(report, text.toString(), StandardCharsets.UTF_8);
      // Every frame's time, for a closer look.
      StringBuilder raw = new StringBuilder("interval_ms,play_ms,panes_ms,draw_ms\n");
      for (long[] frame : frames) {
        raw.append(
            String.format(
                Locale.ROOT,
                "%.3f,%.3f,%.3f,%.3f%n",
                millis(frame[0]),
                millis(frame[1]),
                millis(frame[2]),
                millis(frame[3])));
      }
      Files.writeString(
          report.resolveSibling("frames.csv"), raw.toString(), StandardCharsets.UTF_8);
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }

  private static String trim(double p) {
    return p == Math.rint(p) ? String.valueOf((long) p) : String.valueOf(p);
  }

  /** The value below which the given share of the sorted values lie, by the nearest rank. */
  private static long percentile(long[] sorted, double p) {
    int rank = (int) Math.ceil(p / 100 * sorted.length);
    return sorted[Math.max(0, Math.min(sorted.length - 1, rank - 1))];
  }

  @Override
  public void dispose() {
    game.dispose();
  }
}
