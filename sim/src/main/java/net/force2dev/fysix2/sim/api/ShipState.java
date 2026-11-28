package net.force2dev.fysix2.sim.api;

/**
 * A ship as it is after the latest step.
 *
 * @param x x of the centre
 * @param y y of the centre
 * @param velocityX velocity to the right, in e/s
 * @param velocityY velocity upward, in e/s
 * @param heading direction of the nose in radians, counter-clockwise from the positive x axis
 * @param turnRate current rotation in radians per second, counter-clockwise positive
 * @param thrust throttle applied in the latest step, 0 to 1
 * @param radius radius of the collision circle
 */
public record ShipState(
    double x,
    double y,
    double velocityX,
    double velocityY,
    double heading,
    double turnRate,
    double thrust,
    double radius) {

  /**
   * The ship's speed.
   *
   * @return the length of the velocity, in e/s
   */
  public double speed() {
    return StrictMath.sqrt(velocityX * velocityX + velocityY * velocityY);
  }
}
