package net.force2dev.fysix2.client.gdx.render;

/**
 * One shockwave front as the distortion stage sees it, in pixels of the render target with the
 * origin in the lower left corner.
 *
 * @param centerX x of the wave centre
 * @param centerY y of the wave centre
 * @param radius distance from the centre to the front
 * @param width thickness of the front
 * @param strength largest displacement of the image at the front
 */
public record Ring(float centerX, float centerY, float radius, float width, float strength) {

  /** Rejects fronts that the shader cannot draw. */
  public Ring {
    if (!(width > 0f)) {
      throw new IllegalArgumentException("width must be positive: " + width);
    }
    if (!(radius >= 0f)) {
      throw new IllegalArgumentException("radius must not be negative: " + radius);
    }
  }
}
