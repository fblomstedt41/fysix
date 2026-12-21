package net.force2dev.fysix2.format.api;

/**
 * An explosive container (FX_R07.03.14, FX_R05.10): a loose object that blows up when damage has
 * used up its hull, or when a shockwave strong enough passes it. Its own blast can set off the
 * containers and mines near it, so that they go off one after the other.
 *
 * @param id name of the container, unique within the level
 * @param x x of its centre at the start; it lies still there, and falls and is pushed as any loose
 *     object does
 * @param y y of its centre at the start
 * @param radius the radius of the circle it collides with
 * @param mass its mass, which decides how hard it pushes and is pushed
 * @param hull the damage it takes before it blows up; above 0
 * @param strength the impulse of its blast's shockwave, in mass units times e/s; the wave reaches
 *     the farther the stronger it is
 * @param anchored true when it stays where it is: nothing pushes it (FX_R07.15); level format 7,
 *     false for a level of version 6
 * @param resets true when it is put back where it started, whole, once it has blown up or is lost:
 *     caught inside a body, or gone beyond a soft edge (FX_R07.13, FX_R07.15); level format 7,
 *     false for a level of version 6
 */
public record ContainerDef(
    String id,
    double x,
    double y,
    double radius,
    double mass,
    double hull,
    double strength,
    boolean anchored,
    boolean resets) {

  /**
   * A container that is neither anchored nor put back.
   *
   * @param id name of the container, unique within the level
   * @param x x of its centre at the start
   * @param y y of its centre at the start
   * @param radius the radius of the circle it collides with
   * @param mass its mass
   * @param hull the damage it takes before it blows up; above 0
   * @param strength the impulse of its blast's shockwave, in mass units times e/s
   */
  public ContainerDef(
      String id, double x, double y, double radius, double mass, double hull, double strength) {
    this(id, x, y, radius, mass, hull, strength, false, false);
  }
}
