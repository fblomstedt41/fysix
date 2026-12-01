package net.force2dev.fysix2.editorcore.api;

/**
 * A source of gravity as the editor draws it over the level (FX_R11.07): its reach, and the circle
 * inside which its pull alone is stronger than the Fighter's engine.
 *
 * @param kind {@link ObjectKind#BODY} for a planet or moon, {@link ObjectKind#GRAVITY_POINT} for a
 *     point
 * @param id the source's name in the level
 * @param x x of its centre at the time asked for
 * @param y y of its centre at the time asked for
 * @param range the distance beyond which it pulls nothing, in e
 * @param engineBoundary the distance from the centre at which its pull, as a ship feels it, equals
 *     the Fighter's acceleration; inside it the engine cannot hold a ship against the pull. Zero
 *     when the pull is never that strong
 */
public record GravitySource(
    ObjectKind kind, String id, double x, double y, double range, double engineBoundary) {}
