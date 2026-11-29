package net.force2dev.fysix2.sim.internal;

import java.util.List;
import net.force2dev.fysix2.format.api.Point;

/** Plane geometry used by collision and by the level rules. */
final class Geometry {

  private Geometry() {}

  /** Even-odd test: is the point inside the closed polygon? */
  static boolean inPolygon(List<Point> polygon, double px, double py) {
    boolean inside = false;
    int n = polygon.size();
    for (int i = 0, j = n - 1; i < n; j = i++) {
      Point a = polygon.get(i);
      Point b = polygon.get(j);
      if ((a.y() > py) != (b.y() > py)
          && px < (b.x() - a.x()) * (py - a.y()) / (b.y() - a.y()) + a.x()) {
        inside = !inside;
      }
    }
    return inside;
  }

  /** The distance from a point to a line segment. */
  static double distanceToSegment(
      double px, double py, double ax, double ay, double bx, double by) {
    double ex = bx - ax;
    double ey = by - ay;
    double lengthSquared = ex * ex + ey * ey;
    double u = lengthSquared == 0 ? 0 : ((px - ax) * ex + (py - ay) * ey) / lengthSquared;
    u = StrictMath.max(0, StrictMath.min(1, u));
    double dx = px - (ax + ex * u);
    double dy = py - (ay + ey * u);
    return StrictMath.sqrt(dx * dx + dy * dy);
  }

  /**
   * Where along a path from {@code (px, py)} by {@code (dx, dy)} it first crosses the segment from
   * {@code (ax, ay)} to {@code (bx, by)}.
   *
   * @return the share of the path, 0 to 1, or infinity when it does not cross
   */
  static double pathCrossesSegment(
      double px, double py, double dx, double dy, double ax, double ay, double bx, double by) {
    double ex = bx - ax;
    double ey = by - ay;
    double denominator = dx * ey - dy * ex;
    if (denominator == 0) {
      return Double.POSITIVE_INFINITY;
    }
    double t = ((ax - px) * ey - (ay - py) * ex) / denominator;
    double u = ((ax - px) * dy - (ay - py) * dx) / denominator;
    return t >= 0 && t <= 1 && u >= 0 && u <= 1 ? t : Double.POSITIVE_INFINITY;
  }

  /**
   * Where along a path from {@code (px, py)} by {@code (dx, dy)}, relative to a circle's centre at
   * the origin, it first comes within {@code radius} of it.
   *
   * @return the share of the path, 0 to 1; 0 when it starts inside; infinity when it never comes
   *     that close
   */
  static double pathReachesCircle(double px, double py, double dx, double dy, double radius) {
    double gap = px * px + py * py - radius * radius;
    if (gap <= 0) {
      return 0;
    }
    double a = dx * dx + dy * dy;
    double b = px * dx + py * dy;
    if (a == 0 || b >= 0) {
      return Double.POSITIVE_INFINITY;
    }
    double discriminant = b * b - a * gap;
    if (discriminant < 0) {
      return Double.POSITIVE_INFINITY;
    }
    double t = (-b - StrictMath.sqrt(discriminant)) / a;
    return t <= 1 ? t : Double.POSITIVE_INFINITY;
  }
}
