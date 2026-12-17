package net.force2dev.fysix2.sim.api;

/**
 * A ship as it is after the latest step.
 *
 * @param x x of the centre
 * @param y y of the centre
 * @param velocityX velocity to the right, in e/s
 * @param velocityY velocity upward, in e/s
 * @param heading direction of the nose in radians, counter-clockwise from the positive x axis
 * @param turnRate current rotation in radians per second, counter-clockwise positive: the whole
 *     turn, the pilot's and, for a class with side thrusters, theirs (docs/adr/0112)
 * @param thrust throttle applied in the latest step, 0 to 1
 * @param radius radius of the collision circle
 * @param landed true while the ship sits landed on a surface and follows it
 * @param side the push of the side thrusters in the latest step, as a share of the engine's full
 *     force: positive to the ship's left, negative to its right, 0 when they did not push
 *     (FX_R03.14, docs/adr/0112)
 */
public record ShipState(
    double x,
    double y,
    double velocityX,
    double velocityY,
    double heading,
    double turnRate,
    double thrust,
    double radius,
    boolean landed,
    double side) {

  /**
   * A ship whose side thrusters did not push.
   *
   * @param x x of the centre
   * @param y y of the centre
   * @param velocityX velocity to the right, in e/s
   * @param velocityY velocity upward, in e/s
   * @param heading direction of the nose in radians
   * @param turnRate current rotation in radians per second
   * @param thrust throttle applied in the latest step, 0 to 1
   * @param radius radius of the collision circle
   * @param landed true while the ship sits landed on a surface and follows it
   */
  public ShipState(
      double x,
      double y,
      double velocityX,
      double velocityY,
      double heading,
      double turnRate,
      double thrust,
      double radius,
      boolean landed) {
    this(x, y, velocityX, velocityY, heading, turnRate, thrust, radius, landed, 0);
  }

  /**
   * A ship in flight.
   *
   * @param x x of the centre
   * @param y y of the centre
   * @param velocityX velocity to the right, in e/s
   * @param velocityY velocity upward, in e/s
   * @param heading direction of the nose in radians
   * @param turnRate current rotation in radians per second
   * @param thrust throttle applied in the latest step, 0 to 1
   * @param radius radius of the collision circle
   */
  public ShipState(
      double x,
      double y,
      double velocityX,
      double velocityY,
      double heading,
      double turnRate,
      double thrust,
      double radius) {
    this(x, y, velocityX, velocityY, heading, turnRate, thrust, radius, false);
  }

  /**
   * The ship's speed.
   *
   * @return the length of the velocity, in e/s
   */
  public double speed() {
    return StrictMath.sqrt(velocityX * velocityX + velocityY * velocityY);
  }
}
