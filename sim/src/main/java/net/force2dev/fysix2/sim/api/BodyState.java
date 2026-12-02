package net.force2dev.fysix2.sim.api;

/**
 * A planet, moon or star as it is after the latest step.
 *
 * @param id name of the body in the level
 * @param x x of the centre
 * @param y y of the centre
 * @param velocityX velocity to the right, in e/s
 * @param velocityY velocity upward, in e/s
 * @param radius where the solid surface is
 * @param surfaceGravity pull at the surface, in e/s²
 * @param range distance from the centre beyond which there is no pull
 * @param heat for a star, what a ship at its surface loses per second; 0 for a planet or moon
 *     (FX_R07.03.02)
 * @param heatReach for a star, the distance from the centre beyond which its heat hurts nothing; 0
 *     for a planet or moon
 */
public record BodyState(
    String id,
    double x,
    double y,
    double velocityX,
    double velocityY,
    double radius,
    double surfaceGravity,
    double range,
    double heat,
    double heatReach) {

  /**
   * Tells whether the body is a star: its surface destroys a ship that touches it, and its heat
   * hurts a ship near it.
   *
   * @return true for a star
   */
  public boolean star() {
    return heat > 0;
  }
}
