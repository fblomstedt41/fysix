package net.force2dev.fysix2.clientcore.internal;

import net.force2dev.fysix2.sim.api.ShipState;
import net.force2dev.fysix2.sim.api.SimConstants;

/** Decides where the camera looks. In wave W1 it follows one ship at a fixed zoom. */
public final class Camera {

  /**
   * The screen height, in pixels, at which a zoom of 1 draws one world unit as one pixel. On a
   * higher screen everything is drawn larger by the same factor, so that every screen shows the
   * same part of the world.
   */
  public static final double REFERENCE_HEIGHT = 720.0;

  private Camera() {}

  /**
   * How much larger than on the reference screen things are drawn on a screen of a given height.
   * Sizes meant in reference pixels (line widths, stars, the smallest size of a particle) are
   * multiplied by this.
   *
   * @param screenHeight height of the screen in pixels
   * @return 1 on a screen 720 pixels high, 2 on one 1440 pixels high
   */
  public static double screenScale(int screenHeight) {
    return screenHeight / REFERENCE_HEIGHT;
  }

  /**
   * Converts a zoom setting to screen pixels per world unit.
   *
   * @param zoom the zoom setting: 1 shows 720 world units from top to bottom
   * @param screenHeight height of the screen in pixels
   * @return screen pixels per world unit
   */
  public static double pixelsPerUnit(double zoom, int screenHeight) {
    return zoom * screenScale(screenHeight);
  }

  /**
   * Follows a ship, looking ahead in the direction it travels: the faster it goes, the more of what
   * lies ahead is shown (FX_R08.01). The shift is in proportion to the speed up to a limit, so that
   * the ship itself never leaves the screen.
   *
   * @param ship the ship to follow
   * @param alpha how far real time has come into the next step, 0 to 1
   * @param lookAheadSeconds how many seconds of travel the view is shifted ahead
   * @param maxLookAhead the longest shift, in world units
   * @param zoom screen pixels per world unit, see {@link #pixelsPerUnit}
   * @return where the camera looks
   */
  public static CameraState follow(
      ShipState ship, double alpha, double lookAheadSeconds, double maxLookAhead, double zoom) {
    double between = alpha * SimConstants.TICK_SECONDS;
    double aheadX = ship.velocityX() * lookAheadSeconds;
    double aheadY = ship.velocityY() * lookAheadSeconds;
    double length = Math.hypot(aheadX, aheadY);
    if (length > maxLookAhead) {
      aheadX *= maxLookAhead / length;
      aheadY *= maxLookAhead / length;
    }
    return new CameraState(
        ship.x() + ship.velocityX() * between + aheadX,
        ship.y() + ship.velocityY() * between + aheadY,
        zoom);
  }

  /**
   * Follows a ship with the zoom and look-ahead of the tuning values, on a screen of a given
   * height.
   *
   * @param ship the ship to follow
   * @param alpha how far real time has come into the next step, 0 to 1
   * @param tuning the client's tuning values
   * @param screenHeight height of the screen in pixels
   * @return where the camera looks
   */
  public static CameraState follow(
      ShipState ship, double alpha, ClientTuning tuning, int screenHeight) {
    double zoom = pixelsPerUnit(tuning.cameraZoom(), screenHeight);
    // The limit is a share of the distance from the centre of the screen to its top edge.
    double maxLookAhead = tuning.cameraLookAheadLimit() * (screenHeight / 2.0) / zoom;
    return follow(ship, alpha, tuning.cameraLookAhead(), maxLookAhead, zoom);
  }
}
