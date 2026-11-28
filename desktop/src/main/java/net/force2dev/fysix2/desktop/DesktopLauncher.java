package net.force2dev.fysix2.desktop;

import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;
import com.badlogic.gdx.graphics.glutils.HdpiMode;

/** Starts the game in a desktop window. */
public final class DesktopLauncher {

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
    new Lwjgl3Application(new PipelineDemo(), config);
  }
}
