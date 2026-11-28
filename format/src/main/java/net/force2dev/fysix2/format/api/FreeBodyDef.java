package net.force2dev.fysix2.format.api;

/**
 * A loose object such as an asteroid: it moves freely under gravity and can go into orbit
 * (FX_R04.23).
 *
 * @param id name of the object, unique within the level
 * @param x x of the centre at time zero
 * @param y y of the centre at time zero
 * @param velocityX velocity to the right at time zero, in e/s
 * @param velocityY velocity upward at time zero, in e/s
 * @param radius radius of the collision circle
 * @param mass mass in mass units
 */
public record FreeBodyDef(
    String id,
    double x,
    double y,
    double velocityX,
    double velocityY,
    double radius,
    double mass) {}
