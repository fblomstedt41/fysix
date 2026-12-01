package net.force2dev.fysix2.editorcore.api;

/**
 * Where a planet or moon is at a given game time, and the circle it follows (FX_R11.08).
 *
 * @param id the body's name in the level
 * @param x x of its centre at that time
 * @param y y of its centre at that time
 * @param radius its radius
 * @param orbit the circle it follows, centred where its centre is at that time; null for a body
 *     that stands still
 */
public record BodyPlace(String id, double x, double y, double radius, Circle orbit) {

  /**
   * The circle a body follows.
   *
   * @param centerX x of the centre at that time: a fixed point, or the body circled
   * @param centerY y of the centre at that time
   * @param radius the circle's radius
   * @param clockwise whether the body goes round clockwise
   */
  public record Circle(double centerX, double centerY, double radius, boolean clockwise) {}
}
