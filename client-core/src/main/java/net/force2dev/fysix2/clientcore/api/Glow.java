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
