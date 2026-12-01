package net.force2dev.fysix2.editorcore.api;

import net.force2dev.fysix2.format.api.Point;

/**
 * Fastening a point to a grid or a line to an angle, as walls are drawn (FX_R11.03). The spacing
 * and the step are the editor's settings, which the window gives.
 */
public final class Snapping {

  private Snapping() {}

  /**
   * The nearest point of a square grid.
   *
   * @param p the point
   * @param spacing the distance between the grid's lines, in e, greater than zero
   * @return the grid point nearest to {@code p}
   */
  public static Point toGrid(Point p, double spacing) {
    requirePositive(spacing);
    return new Point(
        StrictMath.rint(p.x() / spacing) * spacing, StrictMath.rint(p.y() / spacing) * spacing);
  }

  /**
   * Turns a line from one point to another to the nearest whole step of angle, keeping its length.
   *
   * @param from where the line starts, such as the last corner drawn
   * @param to where it would end
   * @param stepRadians the step, such as 15 degrees, greater than zero
   * @return the end of the turned line
   */
  public static Point toAngle(Point from, Point to, double stepRadians) {
    requirePositive(stepRadians);
    double dx = to.x() - from.x();
    double dy = to.y() - from.y();
    double length = StrictMath.sqrt(dx * dx + dy * dy);
    if (length == 0) {
      return to;
    }
    double angle = StrictMath.rint(StrictMath.atan2(dy, dx) / stepRadians) * stepRadians;
    return new Point(
        from.x() + length * StrictMath.cos(angle), from.y() + length * StrictMath.sin(angle));
  }

  private static void requirePositive(double value) {
    if (!(value > 0) || !Double.isFinite(value)) {
      throw new IllegalArgumentException("must be greater than zero: " + value);
    }
  }
}
