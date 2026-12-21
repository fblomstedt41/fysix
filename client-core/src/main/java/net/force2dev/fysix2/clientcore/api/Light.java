package net.force2dev.fysix2.clientcore.api;

/**
 * A source of light as the light stage sees it (FX_R14.12), in pixels of the render target with the
 * origin in the lower left corner. It lights up what is drawn near it, most at its centre and
 * fading to nothing at its reach, as {@link #falloff(double)} says, and never past a colour's own
 * full strength, as {@link #brighten(float[], float[], float[])} says; the client logic decides
 * which sources there are and how strong, and the stage only draws them.
 *
 * @param x x of the source
 * @param y y of the source
 * @param reach how far the light reaches, greater than zero
 * @param colour the light's colour
 * @param strength how much it brightens what lies at its centre: 1 doubles it
 * @param haze how much of it shows on the empty ground round it, 0 for none (addendum 2026-12-10:
 *     the haze is the light's, no longer the glow's)
 */
public record Light(float x, float y, float reach, Palette colour, float strength, float haze) {

  /** Rejects sources the stage cannot draw. */
  public Light {
    if (!(reach > 0f)) {
      throw new IllegalArgumentException("reach must be positive: " + reach);
    }
    if (!(strength >= 0f)) {
      throw new IllegalArgumentException("strength must not be negative: " + strength);
    }
    if (!(haze >= 0f)) {
      throw new IllegalArgumentException("haze must not be negative: " + haze);
    }
  }

  /**
   * A source of light with no haze: it shows only on what is drawn.
   *
   * @param x x of the source
   * @param y y of the source
   * @param reach how far the light reaches, greater than zero
   * @param colour the light's colour
   * @param strength how much it brightens what lies at its centre: 1 doubles it
   */
  public Light(float x, float y, float reach, Palette colour, float strength) {
    this(x, y, reach, colour, strength, 0f);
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
   * What the lights make of one point of the picture (docs/adr/0100). Each channel is multiplied by
   * one plus the light falling there; if that would take the brightest channel past full, the whole
   * colour is scaled back until it is just full, so that a light brightens a faint line but never
   * washes a colour to white: a player's ship keeps its colour by its own engine. Then a little of
   * the light, the haze, is added, so that the light reads on the empty ground too; like the glow
   * ({@link Glow#add(float[], float[])}), in proportion to the room the point has left below its
   * full strength, so that the haze does not wash a colour at full strength either (addendum
   * 2026-12-10). The light stage's shader computes the same.
   *
   * @param colour red, green and blue of the point, 0 to 1
   * @param light red, green and blue of all the light falling there: each light's colour times its
   *     strength there ({@link #at(double, double)})
   * @param haze red, green and blue of the haze falling there: each light's colour times its
   *     strength there times its {@link #haze()}
   * @return red, green and blue, 0 to 1
   */
  public static float[] brighten(float[] colour, float[] light, float[] haze) {
    float[] lit = new float[3];
    for (int c = 0; c < 3; c++) {
      lit[c] = colour[c] * (1 + light[c]);
    }
    lit = scaledToFull(lit);
    float room = room(lit);
    for (int c = 0; c < 3; c++) {
      lit[c] += haze[c] * room;
    }
    return scaledToFull(lit);
  }

  /**
   * How much room a colour has left below its own full strength, for what the haze and the glow
   * add: (1 − its brightest channel)², 1 on black and 0 on a colour at full strength.
   */
  static float room(float[] colour) {
    float left = 1 - Math.max(colour[0], Math.max(colour[1], colour[2]));
    return Math.max(0f, left) * Math.max(0f, left);
  }

  /** The colour, scaled back as a whole until its brightest channel is just full, if it is past. */
  static float[] scaledToFull(float[] colour) {
    float top = Math.max(colour[0], Math.max(colour[1], colour[2]));
    if (top > 1) {
      for (int c = 0; c < 3; c++) {
        colour[c] /= top;
      }
    }
    return colour;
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
