package net.force2dev.fysix2.clientcore.internal;

/**
 * The flashes of explosions (FX_R14.13): a bright disc where an explosion went off, fading in a
 * moment. They are seen and nothing else.
 */
final class Flashes {

  /** As many as there can be waves at once; when full, the oldest gives way. */
  private static final int MOST = 64;

  private final double[] x = new double[MOST];
  private final double[] y = new double[MOST];
  private final double[] radius = new double[MOST];
  private final double[] age = new double[MOST];
  private final double[] life = new double[MOST];
  private final double[] brightness = new double[MOST];
  private int count;

  /**
   * Lights a flash.
   *
   * @param px x of its centre
   * @param py y of its centre
   * @param r its radius, in e
   * @param lifetime how long it takes to fade, in seconds
   * @param bright how bright it is at first, 0 to 1
   */
  void add(double px, double py, double r, double lifetime, double bright) {
    if (count == MOST) {
      int oldest = 0;
      for (int i = 1; i < count; i++) {
        if (age[i] > age[oldest]) {
          oldest = i;
        }
      }
      remove(oldest);
    }
    x[count] = px;
    y[count] = py;
    radius[count] = r;
    age[count] = 0;
    life[count] = lifetime;
    brightness[count] = bright;
    count++;
  }

  /**
   * Lets the flashes fade, and removes those that have.
   *
   * @param seconds time passed
   */
  void update(double seconds) {
    for (int i = count - 1; i >= 0; i--) {
      age[i] += seconds;
      if (age[i] >= life[i]) {
        remove(i);
      }
    }
  }

  private void remove(int i) {
    count--;
    x[i] = x[count];
    y[i] = y[count];
    radius[i] = radius[count];
    age[i] = age[count];
    life[i] = life[count];
    brightness[i] = brightness[count];
  }

  int count() {
    return count;
  }

  double x(int i) {
    return x[i];
  }

  double y(int i) {
    return y[i];
  }

  double radius(int i) {
    return radius[i];
  }

  /** How much of a flash's life has passed: 0 when it is lit, nearly 1 as it goes out. */
  double ageShare(int i) {
    return age[i] / life[i];
  }

  /** How bright a flash is now: its first brightness, falling evenly to nothing over its life. */
  float strength(int i) {
    return (float) (brightness[i] * Math.max(0.0, 1.0 - age[i] / life[i]));
  }
}
