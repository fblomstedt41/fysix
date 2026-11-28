package net.force2dev.fysix2.desktop;

import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;
import com.badlogic.gdx.graphics.glutils.HdpiMode;
import java.lang.System.Logger;
import java.lang.System.Logger.Level;
import java.nio.file.Path;

/** Starts the game in a desktop window. */
public final class DesktopLauncher {

  private static final Logger LOG = System.getLogger(DesktopLauncher.class.getName());

  private DesktopLauncher() {}

  /**
   * Program entry point.
   *
   * @param args not used
   */
  public static void main(String[] args) {
    Lwjgl3ApplicationConfiguration config = new Lwjgl3ApplicationConfiguration();
    config.setTitle("Fysix 2");
    config.setWindowedMode(1280, 720);
    config.setHdpiMode(HdpiMode.Pixels);
    config.useVsync(true);
    try {
      // The Gradle task `run` says where flights are saved; started any other way, none are.
      String flightDir = System.getProperty("fysix.flightDir");
      FlightFiles flights = new FlightFiles(flightDir == null ? null : Path.of(flightDir));
      new Lwjgl3Application(new FlightLab(flights), config);
    } catch (RuntimeException e) {
      // Most often there is no display to open a window on: the screen is asleep, or the program
      // was started without a desktop session.
      LOG.log(
          Level.ERROR,
          "Fönstret kunde inte öppnas. Är skärmen i viloläge? Väck den och starta igen.",
          e);
      System.exit(1);
    }
  }
}
