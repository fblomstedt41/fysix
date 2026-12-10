package net.force2dev.fysix2.clientcore.api;

/**
 * How the picture glows (FX_R14.12): the line graphics in two steps, a tight halo close round each
 * line and a wide, soft one, each added to the picture. Only what is brighter than the threshold
 * glows, so that the ground keeps its colour. How the lights show on the empty ground is the
 * lights' own ({@link Light#haze()}).
 *
 * @param tight how much of the tight halo is added, 0 for none
 * @param wide how much of the wide halo is added, 0 for none
 * @param threshold how bright a part of the picture must be, 0 to 1, before it glows
 * @param tightSpread how far apart the tight step's blur samples lie, in pixels of its half-size
 *     copy, greater than zero
 * @param wideSpread how far apart the wide step's blur samples lie, in pixels of its quarter-size
 *     copy, greater than zero
 */
public record Glow(float tight, float wide, float threshold, float tightSpread, float wideSpread) {

  /** No glow at all. */
  public static final Glow NONE = new Glow(0f, 0f, 1f, 1f, 1f);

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

  /**
   * What the glow makes of one point of the interface's layer (FX_R16.16, docs/adr/0103, addendum):
   * the layer's colour, already times how much it covers, with the halo added by {@link #add}'s
   * rule, by the room the layer's own colour has left. The point keeps its cover, so that where the
   * layer is clear only the halo is laid over the picture. The layer is laid with one and one less
   * its cover; there the halo adds to the picture as light does, by the room the layer had, since
   * the picture's own colour is not known to the layer. The interface layer's shader computes the
   * same.
   *
   * @param layer red, green, blue and cover of the point, 0 to 1, the colours times the cover
   * @param halo red, green and blue of the halo there
   * @return red, green, blue and cover, 0 to 1
   */
  public static float[] layer(float[] layer, float[] halo) {
    float[] lit = add(new float[] {layer[0], layer[1], layer[2]}, halo);
    return new float[] {lit[0], lit[1], lit[2], layer[3]};
  }

  /** Rejects values the stages cannot draw. */
  public Glow {
    if (!(tight >= 0f) || !(wide >= 0f)) {
      throw new IllegalArgumentException("glow must not be negative: " + tight + ", " + wide);
    }
    if (!(threshold >= 0f && threshold <= 1f)) {
      throw new IllegalArgumentException("threshold must be 0 to 1: " + threshold);
    }
    if (!(tightSpread > 0f) || !(wideSpread > 0f)) {
      throw new IllegalArgumentException("a blur must spread: " + tightSpread + ", " + wideSpread);
    }
  }
}
