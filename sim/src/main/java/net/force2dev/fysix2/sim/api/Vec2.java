package net.force2dev.fysix2.sim.api;

/**
 * A vector in world units: a position, a velocity or an acceleration.
 *
 * @param x component to the right
 * @param y component upward
 */
public record Vec2(double x, double y) {

  /**
   * The length of the vector.
   *
   * @return the Euclidean length
   */
  public double length() {
    return StrictMath.sqrt(x * x + y * y);
  }
}
