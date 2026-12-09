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
 * @param atmosphereReach the distance from the centre to the top of the body's shell of air; 0 for
 *     a body without (FX_R04.30, docs/adr/0086)
 * @param atmosphereDrag how hard the air slows what moves through it against the body, per second;
 *     0 for a body without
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
    double heatReach,
    double atmosphereReach,
    double atmosphereDrag) {

  /**
   * A body without an atmosphere, as the view told it before W8.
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
   * @param heatReach for a star, the distance from the centre beyond which its heat hurts nothing
   */
  public BodyState(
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
    this(id, x, y, velocityX, velocityY, radius, surfaceGravity, range, heat, heatReach, 0, 0);
  }

  /**
   * Tells whether the body has an atmosphere (FX_R04.30).
   *
   * @return true when it has a shell of air
   */
  public boolean atmosphere() {
    return atmosphereDrag > 0;
  }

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
