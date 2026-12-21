package net.force2dev.fysix2.desktop;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.logging.Handler;
import java.util.logging.Level;
import java.util.logging.LogRecord;
import java.util.logging.Logger;

/**
 * The start check of the packaged game (FX_R19.08, docs/adr/0102). Started with {@code
 * --start-check <report>}, the program opens the game as a player starts it; once the main menu has
 * been drawn for a second the game is ended, and the report says how long after the program's start
 * the menu came and what was logged. The check passes when the menu came within FX_R19.04's 5 s and
 * nothing was logged as an error. The build's task {@code packageCheck} starts the package this
 * way, so that what is checked is the package and its own Java, not the build's class path.
 */
final class StartCheck {

  /** The argument that asks for the check, followed by the report's file. */
  static final String ARGUMENT = "--start-check";

  /** The longest the main menu may take from the program's start (FX_R19.04). */
  static final double MOST_SECONDS_TO_MENU = 5;

  /** How long the menu is left on the screen before the check ends the program. */
  static final double MENU_SECONDS = 1;

  /** A program that has drawn no menu by now is ended, and the check fails. */
  static final double GIVE_UP_SECONDS = 60;

  private final List<String> logged = new ArrayList<>();
  private boolean error;
  private double toMenu = -1;
  private double withMenu;
  private double ran;
  private long frames;

  /**
   * The report's file, when the program was asked for the check.
   *
   * @param args the program's arguments
   * @return the file, or null when the check was not asked for
   */
  static Path reportFile(String[] args) {
    for (int i = 0; i + 1 < args.length; i++) {
      if (ARGUMENT.equals(args[i])) {
        return Path.of(args[i + 1]);
      }
    }
    return null;
  }

  /** Notes what was logged; a warning is reported, an error fails the check. */
  void logged(Level level, String message) {
    if (level.intValue() >= Level.WARNING.intValue()) {
      logged.add(level + " " + message);
    }
    if (level.intValue() >= Level.SEVERE.intValue()) {
      error = true;
    }
  }

  /**
   * Notes a frame drawn.
   *
   * @param menuDrawn whether the main menu was drawn in it
   * @param sinceStart seconds from the program's start to the end of the frame
   * @param seconds the frame's length
   * @return true when the check is done and the program is to end
   */
  boolean frame(boolean menuDrawn, double sinceStart, double seconds) {
    frames++;
    ran = sinceStart;
    if (menuDrawn && toMenu < 0) {
      toMenu = sinceStart;
    } else if (toMenu >= 0) {
      withMenu += seconds;
    }
    return withMenu >= MENU_SECONDS || (toMenu < 0 && sinceStart >= GIVE_UP_SECONDS);
  }

  /** Whether the menu came in time and no error was logged. */
  boolean passed() {
    return toMenu >= 0 && toMenu <= MOST_SECONDS_TO_MENU && !error;
  }

  /** The report, in Markdown. */
  String report() {
    StringBuilder text = new StringBuilder("# Start check of the program\n\n");
    text.append(passed() ? "**Passed.**\n\n" : "**Failed.**\n\n");
    if (toMenu < 0) {
      text.append(
          String.format(
              Locale.ROOT, "- the main menu was never drawn in %.1f s%n", Math.max(ran, 0)));
    } else {
      text.append(
          String.format(
              Locale.ROOT,
              "- the main menu was drawn %.2f s after the program's start (FX_R19.04: at most %.0f"
                  + " s)%n",
              toMenu,
              MOST_SECONDS_TO_MENU));
    }
    text.append(String.format(Locale.ROOT, "- %d frames drawn in %.1f s%n", frames, ran));
    text.append("- java: ")
        .append(System.getProperty("java.vm.name"))
        .append(' ')
        .append(System.getProperty("java.runtime.version"))
        .append(", from ")
        .append(System.getProperty("java.home"))
        .append('\n');
    text.append("- warnings and errors logged: ").append(logged.size()).append('\n');
    for (String line : logged) {
      text.append("  - ").append(line).append('\n');
    }
    return text.toString();
  }

  /**
   * Runs the game in its window under the check, writes the report and ends the program: with 0
   * when the check passed, 1 when it did not.
   *
   * @param report where the report is written
   * @param config the game's window
   * @param game the game
   */
  static void run(Path report, Lwjgl3ApplicationConfiguration config, Game game) {
    StartCheck check = new StartCheck();
    Logger.getLogger("")
        .addHandler(
            new Handler() {
              @Override
              public void publish(LogRecord record) {
                check.logged(
                    record.getLevel(),
                    record.getMessage()
                        + (record.getThrown() == null ? "" : ": " + record.getThrown()));
              }

              @Override
              public void flush() {}

              @Override
              public void close() {}
            });
    // The process's start, as the system saw it: the time of the native launcher and of starting
    // Java counts, as it does for a player.
    Instant start = ProcessHandle.current().info().startInstant().orElseGet(Instant::now);
    new Lwjgl3Application(
        new ApplicationAdapter() {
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
            game.render();
            double since = Duration.between(start, Instant.now()).toNanos() / 1e9;
            if (check.frame(game.session().menu() != null, since, Gdx.graphics.getDeltaTime())) {
              Gdx.app.exit();
            }
          }

          @Override
          public void dispose() {
            game.dispose();
          }
        },
        config);
    try {
      Path parent = report.toAbsolutePath().getParent();
      if (parent != null) {
        Files.createDirectories(parent);
      }
      Files.writeString(report, check.report(), StandardCharsets.UTF_8);
    } catch (IOException e) {
      throw new UncheckedIOException("the start check's report cannot be written", e);
    }
    System.exit(check.passed() ? 0 : 1);
  }
}
