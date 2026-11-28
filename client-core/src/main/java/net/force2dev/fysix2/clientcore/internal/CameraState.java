package net.force2dev.fysix2.clientcore.internal;

/**
 * Where the camera looks.
 *
 * @param x world x at the centre of the screen
 * @param y world y at the centre of the screen
 * @param zoom screen pixels per world unit
 */
public record CameraState(double x, double y, double zoom) {

  /**
   * Converts a world x to a screen x.
   *
   * @param worldX the world coordinate
   * @param screenWidth width of the screen in pixels
   * @return pixels from the left edge
   */
  public float screenX(double worldX, int screenWidth) {
    return (float) ((worldX - x) * zoom + screenWidth / 2.0);
  }

  /**
   * Converts a world y to a screen y.
   *
   * @param worldY the world coordinate
   * @param screenHeight height of the screen in pixels
   * @return pixels from the bottom edge
   */
  public float screenY(double worldY, int screenHeight) {
    return (float) ((worldY - y) * zoom + screenHeight / 2.0);
  }
}
