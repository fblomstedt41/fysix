package net.force2dev.fysix2.editorcore.api;

/**
 * One line of the list of a level's objects (FX_R11.24), with where to look to see it.
 *
 * @param id the object
 * @param name its name in the level, or {@code spawns[n]} for a start point, which has none; the
 *     check's messages name objects the same way
 * @param x x of its middle: where the view goes to show it; a body in orbit where it is at time
 *     zero
 * @param y y of its middle
 * @param width the width of the box round it, in e; 0 for a point
 * @param height the height of the box round it
 */
public record ListedObject(
    ObjectId id, String name, double x, double y, double width, double height) {}
