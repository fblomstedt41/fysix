package net.force2dev.fysix2.desktop;

import com.badlogic.gdx.Gdx;

/** Window and full screen. Full screen keeps the display's own resolution (FX_R16.07). */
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
      windowedWidth = Gdx.graphics.getWidth();
      windowedHeight = Gdx.graphics.getHeight();
      Gdx.graphics.setFullscreenMode(Gdx.graphics.getDisplayMode());
    } else {
      Gdx.graphics.setWindowedMode(windowedWidth, windowedHeight);
    }
  }
}
