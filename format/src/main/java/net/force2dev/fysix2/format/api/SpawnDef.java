package net.force2dev.fysix2.format.api;

/**
 * Where a ship starts and comes back to.
 *
 * @param x x of the ship's centre
 * @param y y of the ship's centre
 * @param headingDegrees direction of the nose, counter-clockwise from the positive x axis
 */
public record SpawnDef(double x, double y, double headingDegrees) {}
