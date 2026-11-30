package net.force2dev.fysix2.desktop;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;
import com.badlogic.gdx.controllers.Controllers;
import com.badlogic.gdx.graphics.glutils.HdpiMode;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.logging.Handler;
import java.util.logging.Level;
import java.util.logging.LogRecord;
import java.util.logging.Logger;

/**
 * The smoke test of the real window (`./gradlew :desktop:smoke`): the game starts as the player
 * starts it, the menus are driven by key presses to a duel between two bots, and the duel runs for
 * a set time with sound and gamepads. The report says how many frames were drawn, how many sounds
 * libGDX started, how many gamepads it saw, and every warning or error logged. A logged error fails
 * the run.
 */
public final class SmokeRun extends ApplicationAdapter {

  private final Game game = new Game(flight -> {});
  private final double seconds;
  private final Path report;
  private final List<String> logged = new ArrayList<>();
  private final List<String[]> script = new ArrayList<>();
  private long frames;
  private double elapsed;
  private double inMatch;
  private long firstTick = -1;
  private long lastTick;

  private SmokeRun(double seconds, Path report) {
    this.seconds = seconds;
    this.report = report;
    // Spela; player 1 and player 2 made bots; down to Starta; start.
    String[] keys = {
      "Enter", "Down", "Down", "Down", "Down", "Right", "Down", "Down", "Down", "Right", "Down",
      "Down", "Down", "Down", "Down", "Enter"
    };
    for (String key : keys) {
      script.add(new String[] {key});
    }
  }

  /**
   * Runs the smoke test.
   *
   * @param args seconds to run the duel, and the report file
   */
  public static void main(String[] args) {
    double seconds = Double.parseDouble(args[0]);
    Path report = Path.of(args[1]);
    Lwjgl3ApplicationConfiguration config = new Lwjgl3ApplicationConfiguration();
    config.setTitle("Fysix 2 röktest");
    config.setWindowedMode(1280, 720);
    config.setHdpiMode(HdpiMode.Pixels);
    config.useVsync(true);
    config.setAudioConfig(48, 512, 9);
    SmokeRun run = new SmokeRun(seconds, report);
    Logger root = Logger.getLogger("");
    root.addHandler(
        new Handler() {
          @Override
          public void publish(LogRecord record) {
            if (record.getLevel().intValue() >= Level.WARNING.intValue()) {
              run.logged.add(
                  record.getLevel()
                      + " "
                      + record.getMessage()
                      + (record.getThrown() == null ? "" : ": " + record.getThrown()));
            }
          }

          @Override
          public void flush() {}

          @Override
          public void close() {}
        });
    new Lwjgl3Application(run, config);
    boolean failed = run.logged.stream().anyMatch(line -> line.startsWith("SEVERE"));
    if (failed) {
      System.exit(1);
    }
  }

  @Override
  public void create() {
    game.create();
  }

  @Override
  public void resize(int width, int height) {
    game.resize(width, height);
  }

  @Override
  public void render() {
    frames++;
    double delta = Gdx.graphics.getDeltaTime();
    elapsed += delta;
    // One key of the script every quarter second: down in one frame, up in the next.
    int step = (int) (elapsed / 0.25);
    if (step > 0 && step <= script.size() * 2) {
      String key = script.get((step - 1) / 2)[0];
      if (step % 2 == 1) {
        game.session().input().keyDown(key);
      } else {
        game.session().input().keyUp(key);
      }
    }
    game.render();
    if (game.session().matchVisible()) {
      inMatch += delta;
      long tick = game.session().view().tick();
      if (firstTick < 0) {
        firstTick = tick;
      }
      lastTick = tick;
    }
    if (inMatch >= seconds || elapsed > seconds + 30) {
      write();
      Gdx.app.exit();
    }
  }

  private void write() {
    StringBuilder text = new StringBuilder("# Röktest av fönstret\n\n");
    text.append(
        String.format(
            Locale.ROOT,
            "- %d bilder på %.1f s, %.0f bilder per sekund%n",
            frames,
            elapsed,
            frames / elapsed));
    text.append(
        String.format(
            Locale.ROOT,
            "- duell mellan två botar i %.1f s, simuleringen gick från steg %d till %d%n",
            inMatch,
            firstTick,
            lastTick));
    text.append("- ljud som libGDX startade: ").append(game.audio().started()).append('\n');
    text.append("- handkontroller som syntes: ")
        .append(Controllers.getControllers().size)
        .append('\n');
    text.append("- loggade varningar och fel: ").append(logged.size()).append("\n\n");
    for (String line : logged) {
      text.append("  - ").append(line).append('\n');
    }
    try {
      Files.createDirectories(report.getParent());
      Files.writeString(report, text.toString(), StandardCharsets.UTF_8);
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }

  @Override
  public void dispose() {
    game.dispose();
  }
}
