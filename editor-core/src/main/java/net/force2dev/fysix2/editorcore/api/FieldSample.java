package net.force2dev.fysix2.editorcore.api;

/**
 * The gravity at one point of the field, as a ship feels it (FX_R11.07): the pull of the bodies and
 * the gravity points, the level's pull in a fixed direction and a zone's.
 *
 * @param x x of the point
 * @param y y of the point
 * @param pullX the pull to the right, in e/s²
 * @param pullY the pull upward, in e/s²
 * @param beyondEngine whether the pull is at least the Fighter's acceleration, so that the engine
 *     cannot hold a ship against it
 */
public record FieldSample(double x, double y, double pullX, double pullY, boolean beyondEngine) {}
