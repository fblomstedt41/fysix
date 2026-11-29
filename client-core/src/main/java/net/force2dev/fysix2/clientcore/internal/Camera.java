package net.force2dev.fysix2.clientcore.internal;

import net.force2dev.fysix2.sim.api.ShipState;
import net.force2dev.fysix2.sim.api.SimConstants;
import net.force2dev.fysix2.sim.api.WorldView;

/** Decides where the camera looks. In wave W1 it keeps one ship in the middle of the screen. */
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
   * Keeps a ship in the middle of the screen (FX_R08.18).
   *
   * @param ship the ship to follow
   * @param alpha how far real time has come into the next step, 0 to 1
   * @param zoom screen pixels per world unit, see {@link #pixelsPerUnit}
   * @return where the camera looks
   */
  public static CameraState follow(ShipState ship, double alpha, double zoom) {
    double between = alpha * SimConstants.TICK_SECONDS;
    return new CameraState(
        ship.x() + ship.velocityX() * between, ship.y() + ship.velocityY() * between, zoom);
  }

  /**
   * Stops the camera at the edges of the world: the view never shows anything outside it. Near an
   * edge the edge lies along the side of the screen, and the ship moves out from the middle toward
   * it; going the other way the ship is in the middle again (FX_R08.18). Where the world is smaller
   * than the view, the world is shown in the middle.
   *
   * @param camera where the camera would look
   * @param screenWidth width of the screen in pixels
   * @param screenHeight height of the screen in pixels
   * @param worldWidth width of the world
   * @param worldHeight height of the world
   * @return where the camera looks
   */
  public static CameraState withinWorld(
      CameraState camera,
      int screenWidth,
      int screenHeight,
      double worldWidth,
      double worldHeight) {
    return new CameraState(
        within(camera.x(), screenWidth / 2.0 / camera.zoom(), worldWidth),
        within(camera.y(), screenHeight / 2.0 / camera.zoom(), worldHeight),
        camera.zoom());
  }

  private static double within(double centre, double halfView, double worldSize) {
    if (2 * halfView >= worldSize) {
      return worldSize / 2;
    }
    return Math.max(halfView, Math.min(worldSize - halfView, centre));
  }

  /**
   * Follows a ship, showing a given amount of the world, stopping at the edges of the world.
   *
   * @param ship the ship to follow
   * @param alpha how far real time has come into the next step, 0 to 1
   * @param viewHalfHeight the distance from the middle of the screen to its top edge, in world
   *     units, as the automatic zoom chose it
   * @param playerZoom the player's own zoom on top of that: 2 shows half as much twice as large
   * @param view the world, for its size
   * @param screenWidth width of the screen in pixels
   * @param screenHeight height of the screen in pixels
   * @return where the camera looks
   */
  public static CameraState follow(
      ShipState ship,
      double alpha,
      double viewHalfHeight,
      double playerZoom,
      WorldView view,
      int screenWidth,
      int screenHeight) {
    double zoom = screenHeight / 2.0 / viewHalfHeight * playerZoom;
    return withinWorld(
        follow(ship, alpha, zoom), screenWidth, screenHeight, view.width(), view.height());
  }
}
