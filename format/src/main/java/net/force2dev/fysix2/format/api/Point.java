package net.force2dev.fysix2.format.api;

/**
 * A position in the world, in world units (e) with the y axis pointing up.
 *
 * @param x distance to the right of the origin
 * @param y distance above the origin
 */
public record Point(double x, double y) {}
