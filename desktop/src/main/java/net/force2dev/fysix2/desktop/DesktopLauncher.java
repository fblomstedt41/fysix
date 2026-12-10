package net.force2dev.fysix2.desktop;

import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;
import com.badlogic.gdx.graphics.glutils.HdpiMode;
import java.lang.System.Logger;
import java.lang.System.Logger.Level;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.function.Consumer;
import net.force2dev.fysix2.clientcore.api.FlightFiles;
import net.force2dev.fysix2.clientcore.api.LabSession;
import net.force2dev.fysix2.clientcore.api.ScreenLayout;
import net.force2dev.fysix2.session.api.Replay;

/** Starts the game in a desktop window. */
public final class DesktopLauncher {

  private static final Logger LOG = System.getLogger(DesktopLauncher.class.getName());

  private DesktopLauncher() {}

  /** The game's window, as the program and its smoke test open it. */
  static Lwjgl3ApplicationConfiguration configuration(String title) {
    Lwjgl3ApplicationConfiguration config = new Lwjgl3ApplicationConfiguration();
    config.setTitle(title);
    config.setWindowedMode(ScreenLayout.REFERENCE_WIDTH, ScreenLayout.REFERENCE_HEIGHT);
    // The interface is laid out to fit from this size up, so the window goes no smaller
    // (docs/adr/0070; whether that is wanted is a question for the customer there).
    config.setWindowSizeLimits(ScreenLayout.SMALLEST_WIDTH, ScreenLayout.SMALLEST_HEIGHT, -1, -1);
    config.setHdpiMode(HdpiMode.Pixels);
    config.useVsync(true);
    // More sources than the 32 voices the game uses, so that libGDX never refuses a sound first
    // (docs/adr/0032, FX_R15.08).
    config.setAudioConfig(48, 512, 9);
    return config;
  }

  /**
   * Program entry point.
   *
   * @param args none to play; {@code --start-check <report>} for the start check of the package
   *     ({@link StartCheck})
   */
  public static void main(String[] args) {
    Lwjgl3ApplicationConfiguration config = configuration("Fysix 2");
    try {
      Path check = StartCheck.reportFile(args);
      if (check != null) {
        StartCheck.run(check, config, new Game(flight -> {}, replay -> {}));
        return;
      }
      // The Gradle task `run` says where flights and duels are saved; started any other way, none
      // are.
      String flightDir = System.getProperty("fysix.flightDir");
      Consumer<LabSession.Flight> flights = flight -> {};
      Consumer<Replay> recordings = replay -> {};
      if (flightDir != null) {
        DateTimeFormatter stamp = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss");
        FlightFiles files =
            new FlightFiles(
                Path.of(flightDir),
                () -> LocalDateTime.now(ZoneId.systemDefault()).format(stamp),
                LOG);
        flights = files::save;
        recordings = files::saveMatch;
      }
      new Lwjgl3Application(new Game(flights, recordings), config);
    } catch (RuntimeException e) {
      // Before the window is up this is most often a display that is asleep, or no desktop
      // session; later it is an error in the program. The log holds the details either way.
      LOG.log(
          Level.ERROR,
          "Programmet stannade på ett fel. Om fönstret aldrig öppnades: är skärmen i viloläge?"
              + " Väck den och starta igen.",
          e);
      System.exit(1);
    }
  }
}
