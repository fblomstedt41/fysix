package net.force2dev.fysix2.clientcore.internal;

/**
 * Where each ship's shield was last hit (FX_R14.14): an arc of the shield on the side the hit came
 * from, fading in a moment. Seen and nothing else.
 */
final class ShieldHits {

  private final double[] angle;
  private final double[] age;
  private final double[] life;

  ShieldHits(int ships) {
    angle = new double[ships];
    age = new double[ships];
    life = new double[ships];
  }

  /**
   * Shows a hit on a ship's shield; it replaces the one before.
   *
   * @param slot the ship
   * @param towards the direction from the ship to where it was hit, in radians
   * @param lifetime how long the mark takes to fade, in seconds
   */
  void hit(int slot, double towards, double lifetime) {
    angle[slot] = towards;
    age[slot] = 0;
    life[slot] = lifetime;
  }

  /**
   * Lets the marks fade.
   *
   * @param seconds time passed
   */
  void update(double seconds) {
    for (int slot = 0; slot < age.length; slot++) {
      age[slot] = Math.min(life[slot], age[slot] + seconds);
    }
  }

  /** The direction of a ship's latest hit, in radians. */
  double angle(int slot) {
    return angle[slot];
  }

  /**
   * How strongly a ship's mark is drawn now: 1 at the hit, 0 when it has faded or there is none.
   */
  float strength(int slot) {
    return life[slot] <= 0 ? 0f : (float) Math.max(0.0, 1.0 - age[slot] / life[slot]);
  }
}
