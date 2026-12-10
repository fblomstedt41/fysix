package net.force2dev.fysix2.clientcore.internal;

import net.force2dev.fysix2.clientcore.api.DrawList;
import net.force2dev.fysix2.clientcore.api.Palette;

/**
 * A distant star background in layers that move at different fractions of the camera's motion, so
 * that speed and direction can be judged even in empty space (FX_R14.09).
 *
 * <p>The stars are not stored: each layer is a grid of cells, and the star of a cell is computed
 * from the cell's coordinates. The same place in the world always shows the same stars.
 */
public final class Starfield {

  /** How much of the camera's motion each layer follows; smaller is farther away. */
  static final double[] PARALLAX = {0.08, 0.2, 0.45};

  /** Side of a grid cell, in pixels on the reference screen. */
  private static final double CELL = 160.0;

  private Starfield() {}

  /**
   * Adds the visible stars to a draw list.
   *
   * @param camera where the camera looks
   * @param screenWidth width of the screen in pixels
   * @param screenHeight height of the screen in pixels
   * @param out receives the stars
   */
  public static void draw(CameraState camera, int screenWidth, int screenHeight, DrawList out) {
    if (!(camera.zoom() > 0)
        || Double.isInfinite(camera.zoom())
        || !Double.isFinite(camera.x())
        || !Double.isFinite(camera.y())) {
      // No view to put stars in. An infinite zoom once made the loops below run past the end of
      // the long range and never stop.
      return;
    }
    double scale = Camera.screenScale(screenHeight);
    double cell = CELL * scale;
    for (int layer = 0; layer < PARALLAX.length; layer++) {
      // The layer's own camera position: a fraction of the real one, in screen pixels.
      double originX = camera.x() * camera.zoom() * PARALLAX[layer];
      double originY = camera.y() * camera.zoom() * PARALLAX[layer];
      long firstColumn = (long) Math.floor((originX - screenWidth / 2.0) / cell);
      long lastColumn = (long) Math.floor((originX + screenWidth / 2.0) / cell);
      long firstRow = (long) Math.floor((originY - screenHeight / 2.0) / cell);
      long lastRow = (long) Math.floor((originY + screenHeight / 2.0) / cell);
      for (long row = firstRow; row <= lastRow; row++) {
        for (long column = firstColumn; column <= lastColumn; column++) {
          long hash = hash(column, row, layer);
          double inCellX = (hash & 0xFFFF) / 65536.0 * cell;
          double inCellY = ((hash >>> 16) & 0xFFFF) / 65536.0 * cell;
          float brightness = 0.25f + 0.25f * layer + ((hash >>> 32) & 0xFF) / 255f * 0.25f;
          out.add(
              new DrawList.Dot(
                  (float) (column * cell + inCellX - originX + screenWidth / 2.0),
                  (float) (row * cell + inCellY - originY + screenHeight / 2.0),
                  (float) ((1.0 + layer * 0.5) * scale),
                  Palette.WHITE,
                  brightness));
        }
      }
    }
  }

  private static long hash(long column, long row, int layer) {
    long h =
        column * 0x9E3779B97F4A7C15L
            ^ row * 0xC2B2AE3D27D4EB4FL
            ^ (layer + 1) * 0x165667B19E3779F9L;
    h ^= h >>> 29;
    h *= 0xBF58476D1CE4E5B9L;
    h ^= h >>> 32;
    return h;
  }
}
