package net.force2dev.fysix2.clientcore.api;

/**
 * A source of light as the light stage sees it (FX_R14.12), in pixels of the render target with the
 * origin in the lower left corner. It lights up what is drawn near it, most at its centre and
 * fading to nothing at its reach, as {@link #falloff(double)} says; the client logic decides which
 * sources there are and how strong, and the stage only draws them.
 *
 * @param x x of the source
 * @param y y of the source
 * @param reach how far the light reaches, greater than zero
 * @param colour the light's colour
 * @param strength how much it brightens what lies at its centre: 1 doubles it
 */
public record Light(float x, float y, float reach, Palette colour, float strength) {

  /** Rejects sources the stage cannot draw. */
  public Light {
    if (!(reach > 0f)) {
      throw new IllegalArgumentException("reach must be positive: " + reach);
    }
    if (!(strength >= 0f)) {
      throw new IllegalArgumentException("strength must not be negative: " + strength);
    }
  }

  /**
   * How much of a light's strength reaches a distance, as a share of its reach: all of it at the
   * centre, falling smoothly to nothing at the reach and beyond, (1 − d²)². The light stage's
   * shader computes the same.
   *
   * @param share the distance divided by the reach
   * @return 1 to 0
   */
  public static double falloff(double share) {
    if (share >= 1) {
      return 0;
    }
    double near = 1 - share * share;
    return near * near;
  }

  /**
   * How much this light brightens a point.
   *
   * @param px x of the point
   * @param py y of the point
   * @return the strength there, 0 beyond the reach
   */
  public double at(double px, double py) {
    return strength * falloff(Math.hypot(px - x, py - y) / reach);
  }
}
