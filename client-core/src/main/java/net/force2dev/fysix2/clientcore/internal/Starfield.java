package net.force2dev.fysix2.clientcore.internal;

import net.force2dev.fysix2.clientcore.api.DrawList;
import net.force2dev.fysix2.clientcore.api.Palette;

/**
 * A distant star background in layers that move at different fractions of the camera's motion, so
 * that speed and direction can be judged even in empty space (FX_R14.09).
 *
 * <p>The stars are not stored: each layer is a grid of cells, and the star of a cell is computed
 * from the cell's coordinates. The same place in the world always shows the same stars.
 *
 * <p>Near a heavy body the stars' light is bent (FX_R14.11): each star is seen pushed out from the
 * body's middle as through a gravitational lens, from distance r to (r + √(r² + 4E²)) / 2, where E,
 * the body's lens, grows with the root of its mass. A star seen far from every body is seen where
 * it is.
 */
public final class Starfield {

  /** How much of the camera's motion each layer follows; smaller is farther away. */
  static final double[] PARALLAX = {0.08, 0.2, 0.45};

  /** Side of a grid cell, in pixels on the reference screen. */
  private static final double CELL = 160.0;

  /** A lens that would move a star less than this many pixels is passed over. */
  private static final double LEAST_BEND = 0.25;

  /**
   * The lenses that may move a star in the pane by {@link #LEAST_BEND} or more: a lens moves a star
   * at distance r by less than E² / r, so one whose E² is below that bound at its nearest point of
   * the pane is passed over once, not for every star.
   */
  private static double[] within(double[] lenses, int screenWidth, int screenHeight) {
    double[] kept = new double[lenses.length];
    int n = 0;
    for (int k = 0; k + 2 < lenses.length; k += 3) {
      double dx = Math.max(0, Math.max(-lenses[k], lenses[k] - screenWidth));
      double dy = Math.max(0, Math.max(-lenses[k + 1], lenses[k + 1] - screenHeight));
      double nearest = Math.sqrt(dx * dx + dy * dy);
      double e = lenses[k + 2];
      if (e * e >= LEAST_BEND * nearest) {
        kept[n++] = lenses[k];
        kept[n++] = lenses[k + 1];
        kept[n++] = e;
      }
    }
    return java.util.Arrays.copyOf(kept, n);
  }

  /** The surface pull at which a body's lens is {@code lens.strength} of its radius, in e/s². */
  private static final double REFERENCE_PULL = 100;

  private Starfield() {}

  /**
   * The lenses of the world's bodies on the screen (FX_R14.11): each body's middle and its lens E,
   * {@code lens.strength} times its radius times the root of its surface pull over 100 e/s², so
   * that E grows with the root of the body's mass (its surface pull times its radius squared).
   *
   * @param view the world
   * @param ahead seconds of motion to draw moving things ahead by
   * @param camera where the camera looks
   * @param screenWidth width of the screen in pixels
   * @param screenHeight height of the screen in pixels
   * @param strength {@code lens.strength}; 0 for no bending
   * @return x, y and E of each body, in pixels
   */
  public static double[] lenses(
      net.force2dev.fysix2.sim.api.WorldView view,
      double ahead,
      CameraState camera,
      int screenWidth,
      int screenHeight,
      double strength) {
    if (!(strength > 0)) {
      return new double[0];
    }
    double[] lenses = new double[view.bodyCount() * 3];
    for (int i = 0; i < view.bodyCount(); i++) {
      net.force2dev.fysix2.sim.api.BodyState body = view.body(i);
      lenses[i * 3] = camera.screenX(body.x() + body.velocityX() * ahead, screenWidth);
      lenses[i * 3 + 1] = camera.screenY(body.y() + body.velocityY() * ahead, screenHeight);
      lenses[i * 3 + 2] =
          strength
              * body.radius()
              * Math.sqrt(Math.max(0, body.surfaceGravity()) / REFERENCE_PULL)
              * camera.zoom();
    }
    return lenses;
  }

  /**
   * Adds the visible stars to a draw list.
   *
   * @param camera where the camera looks
   * @param screenWidth width of the screen in pixels
   * @param screenHeight height of the screen in pixels
   * @param out receives the stars
   */
  public static void draw(CameraState camera, int screenWidth, int screenHeight, DrawList out) {
    // The stars straight, with no body to bend their light: the tests' specification of the
    // starfield itself. The game draws them through the lenses of its bodies.
    draw(camera, screenWidth, screenHeight, new double[0], out);
  }

  /**
   * Adds the visible stars to a draw list, their light bent near heavy bodies (FX_R14.11).
   *
   * @param camera where the camera looks
   * @param screenWidth width of the screen in pixels
   * @param screenHeight height of the screen in pixels
   * @param lenses the bodies that bend the light: for each, x and y of its middle on the screen and
   *     its lens E, in pixels
   * @param out receives the stars
   */
  public static void draw(
      CameraState camera, int screenWidth, int screenHeight, double[] lenses, DrawList out) {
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
    lenses = within(lenses, screenWidth, screenHeight);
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
          double sx = column * cell + inCellX - originX + screenWidth / 2.0;
          double sy = row * cell + inCellY - originY + screenHeight / 2.0;
          for (int k = 0; k + 2 < lenses.length; k += 3) {
            double dx = sx - lenses[k];
            double dy = sy - lenses[k + 1];
            double r = Math.sqrt(dx * dx + dy * dy);
            double e = lenses[k + 2];
            if (r <= 0 || e * e < LEAST_BEND * r) {
              continue;
            }
            double seen = (r + Math.sqrt(r * r + 4 * e * e)) / 2;
            sx = lenses[k] + dx * seen / r;
            sy = lenses[k + 1] + dy * seen / r;
          }
          out.add(
              new DrawList.Dot(
                  (float) sx,
                  (float) sy,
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
