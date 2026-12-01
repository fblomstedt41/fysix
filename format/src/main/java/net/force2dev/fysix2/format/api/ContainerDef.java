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
 */
public record ContainerDef(
    String id, double x, double y, double radius, double mass, double hull, double strength) {}
