package net.force2dev.fysix2.sim.internal;

import java.util.ArrayList;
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

  /**
   * The part of a polygon inside a box, as the box's four sides cut it in turn (Sutherland and
   * Hodgman). A hollow polygon that leaves the box and comes back gives one outline, joined along
   * the box's side; a corner where a side cuts is exactly on that side. Repeated corners are
   * dropped.
   *
   * @return the corners, each as {x, y}; fewer than three when nothing of it is inside
   */
  static List<double[]> clipToBox(List<Point> polygon, double x0, double y0, double x1, double y1) {
    List<double[]> out = new ArrayList<>();
    for (Point p : polygon) {
      out.add(new double[] {p.x(), p.y()});
    }
    out = clip(out, 0, x0, true);
    out = clip(out, 0, x1, false);
    out = clip(out, 1, y0, true);
    out = clip(out, 1, y1, false);
    List<double[]> kept = new ArrayList<>();
    for (double[] p : out) {
      double[] last = kept.isEmpty() ? null : kept.get(kept.size() - 1);
      if (last == null || last[0] != p[0] || last[1] != p[1]) {
        kept.add(p);
      }
    }
    while (kept.size() > 1
        && kept.get(0)[0] == kept.get(kept.size() - 1)[0]
        && kept.get(0)[1] == kept.get(kept.size() - 1)[1]) {
      kept.remove(kept.size() - 1);
    }
    return kept;
  }

  /** Keeps the part of a polygon on one side of a line across one axis. */
  private static List<double[]> clip(List<double[]> in, int axis, double at, boolean above) {
    List<double[]> out = new ArrayList<>();
    for (int i = 0; i < in.size(); i++) {
      double[] a = in.get(i);
      double[] b = in.get((i + 1) % in.size());
      boolean aIn = above ? a[axis] >= at : a[axis] <= at;
      boolean bIn = above ? b[axis] >= at : b[axis] <= at;
      if (aIn) {
        out.add(a);
      }
      if (aIn != bIn) {
        double t = (at - a[axis]) / (b[axis] - a[axis]);
        double[] cut = new double[2];
        cut[axis] = at;
        cut[1 - axis] = a[1 - axis] + t * (b[1 - axis] - a[1 - axis]);
        out.add(cut);
      }
    }
    return out;
  }

  /** The signed area of a polygon, positive when its corners go round anticlockwise. */
  static double area(List<double[]> polygon) {
    double twice = 0;
    for (int i = 0; i < polygon.size(); i++) {
      double[] a = polygon.get(i);
      double[] b = polygon.get((i + 1) % polygon.size());
      twice += a[0] * b[1] - b[0] * a[1];
    }
    return twice / 2;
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
