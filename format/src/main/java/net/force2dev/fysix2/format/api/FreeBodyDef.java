package net.force2dev.fysix2.format.api;

import java.util.List;

/**
 * A loose object, such as a stone or an asteroid: it moves freely under gravity, can go into orbit
 * (FX_R04.23), and is pushed by shots, jets and shockwaves. An asteroid has a hull and is destroyed
 * when the hull runs out (FX_R07.03.04).
 *
 * @param id name of the object, unique within the level
 * @param x x of the centre at time zero
 * @param y y of the centre at time zero
 * @param velocityX velocity to the right at time zero, in e/s
 * @param velocityY velocity upward at time zero, in e/s
 * @param radius radius of the collision circle
 * @param mass mass in mass units
 * @param hull what it takes to destroy it; 0 for an object that cannot be destroyed
 * @param shape its outline around its centre, as drawn; empty for a round object
 * @param anchored true when it stays where it is: nothing pushes it, and it starts at rest
 *     (FX_R07.15); level format 7, false for a level of an older version
 * @param resets true when it is put back where it started, at rest and whole, once it is destroyed
 *     or lost: caught inside a body, or gone beyond a soft edge (FX_R07.13, FX_R07.15); level
 *     format 7, false for a level of an older version
 */
public record FreeBodyDef(
    String id,
    double x,
    double y,
    double velocityX,
    double velocityY,
    double radius,
    double mass,
    double hull,
    List<Point> shape,
    boolean anchored,
    boolean resets) {

  /** Copies the outline. */
  public FreeBodyDef {
    shape = List.copyOf(shape);
  }

  /**
   * An object that is neither anchored nor put back, such as an asteroid.
   *
   * @param id name of the object, unique within the level
   * @param x x of the centre at time zero
   * @param y y of the centre at time zero
   * @param velocityX velocity to the right at time zero, in e/s
   * @param velocityY velocity upward at time zero, in e/s
   * @param radius radius of the collision circle
   * @param mass mass in mass units
   * @param hull what it takes to destroy it; 0 for an object that cannot be destroyed
   * @param shape its outline around its centre, as drawn; empty for a round object
   */
  public FreeBodyDef(
      String id,
      double x,
      double y,
      double velocityX,
      double velocityY,
      double radius,
      double mass,
      double hull,
      List<Point> shape) {
    this(id, x, y, velocityX, velocityY, radius, mass, hull, shape, false, false);
  }

  /**
   * A round object that cannot be destroyed, such as a stone.
   *
   * @param id name of the object, unique within the level
   * @param x x of the centre at time zero
   * @param y y of the centre at time zero
   * @param velocityX velocity to the right at time zero, in e/s
   * @param velocityY velocity upward at time zero, in e/s
   * @param radius radius of the collision circle
   * @param mass mass in mass units
   */
  public FreeBodyDef(
      String id,
      double x,
      double y,
      double velocityX,
      double velocityY,
      double radius,
      double mass) {
    this(id, x, y, velocityX, velocityY, radius, mass, 0, List.of());
  }
}
