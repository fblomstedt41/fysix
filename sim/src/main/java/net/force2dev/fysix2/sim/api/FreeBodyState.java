package net.force2dev.fysix2.sim.api;

/**
 * A loose object as it is after the latest step.
 *
 * @param id name of the object in the level
 * @param x x of the centre
 * @param y y of the centre
 * @param velocityX velocity to the right, in e/s
 * @param velocityY velocity upward, in e/s
 * @param radius radius of the collision circle
 * @param mass mass in mass units
 */
public record FreeBodyState(
    String id,
    double x,
    double y,
    double velocityX,
    double velocityY,
    double radius,
    double mass) {}
