package net.force2dev.fysix2.desktop;

import com.badlogic.gdx.Gdx;

/**
 * Window and full screen. Full screen keeps the display's own resolution (FX_R16.07); out of full
 * screen the window has the size the player chose in the settings (FX_R16.06, docs/adr/0133).
 */
final class Window {

  private static int windowedWidth = 1280;
  private static int windowedHeight = 720;

  private Window() {}

  static void toggleFullscreen() {
    setFullscreen(!Gdx.graphics.isFullscreen());
  }

  static void setFullscreen(boolean fullscreen) {
    if (fullscreen == Gdx.graphics.isFullscreen()) {
      return;
    }
    if (fullscreen) {
      Gdx.graphics.setFullscreenMode(Gdx.graphics.getDisplayMode());
    } else {
      Gdx.graphics.setWindowedMode(windowedWidth, windowedHeight);
    }
  }

  /**
   * Gives the window the size the player chose: at once out of full screen, and when full screen
   * ends.
   *
   * @param width the width, in the screen's points
   * @param height the height
   */
  static void setWindowSize(int width, int height) {
    windowedWidth = width;
    windowedHeight = height;
    if (!Gdx.graphics.isFullscreen()) {
      Gdx.graphics.setWindowedMode(width, height);
    }
  }
}
