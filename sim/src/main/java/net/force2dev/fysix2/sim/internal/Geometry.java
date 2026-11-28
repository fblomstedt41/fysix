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
}
