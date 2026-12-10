package net.force2dev.fysix2.clientcore.api;

/**
 * How the picture glows (FX_R14.12): the line graphics in two steps, a tight halo close round each
 * line and a wide, soft one, each added to the picture, and the lights as a haze in the empty space
 * round them. Only what is brighter than the threshold glows, so that the ground keeps its colour.
 *
 * @param tight how much of the tight halo is added, 0 for none
 * @param wide how much of the wide halo is added, 0 for none
 * @param threshold how bright a part of the picture must be, 0 to 1, before it glows
 * @param haze how much of each light shows on the empty ground round it, 0 for none
 */
public record Glow(float tight, float wide, float threshold, float haze) {

  /** No glow at all. */
  public static final Glow NONE = new Glow(0f, 0f, 1f, 0f);

  /**
   * What the glow makes of one point of the picture (docs/adr/0100, addendum 2026-12-10). The halo
   * is added in proportion to the room the point has left below its own full strength, (1 −
   * brightest channel)², so that it shows nearly whole on the dark ground round a line and not at
   * all on a colour at full strength: a ship on a flash keeps its colour (FX_R14.17), and a large
   * filled shape keeps its own and does not turn towards white (FX_R14.19). If the sum would take a
   * channel past full, the whole colour is scaled back until it is just full. The glow stage's
   * shader computes the same.
   *
   * @param colour red, green and blue of the point, 0 to 1
   * @param halo red, green and blue of the halo there: each step's blurred bright parts times how
   *     much of that step is added
   * @return red, green and blue, 0 to 1
   */
  public static float[] add(float[] colour, float[] halo) {
    float room = Light.room(colour);
    float[] out = new float[3];
    for (int c = 0; c < 3; c++) {
      out[c] = colour[c] + halo[c] * room;
    }
    return Light.scaledToFull(out);
  }

  /** Rejects values the stages cannot draw. */
  public Glow {
    if (!(tight >= 0f) || !(wide >= 0f) || !(haze >= 0f)) {
      throw new IllegalArgumentException(
          "glow must not be negative: " + tight + ", " + wide + ", " + haze);
    }
    if (!(threshold >= 0f && threshold <= 1f)) {
      throw new IllegalArgumentException("threshold must be 0 to 1: " + threshold);
    }
  }
}
