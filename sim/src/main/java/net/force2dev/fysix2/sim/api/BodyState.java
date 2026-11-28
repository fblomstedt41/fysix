package net.force2dev.fysix2.sim.api;

/**
 * A planet or moon as it is after the latest step.
 *
 * @param id name of the body in the level
 * @param x x of the centre
 * @param y y of the centre
 * @param velocityX velocity to the right, in e/s
 * @param velocityY velocity upward, in e/s
 * @param radius where the solid surface is
 * @param surfaceGravity pull at the surface, in e/s²
 * @param range distance from the centre beyond which there is no pull
 */
public record BodyState(
    String id,
    double x,
    double y,
    double velocityX,
    double velocityY,
    double radius,
    double surfaceGravity,
    double range) {}
