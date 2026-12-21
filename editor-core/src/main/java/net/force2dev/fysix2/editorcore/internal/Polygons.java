package net.force2dev.fysix2.editorcore.internal;

import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.format.api.Point;

/** Plane geometry of the level's polygons, for the check. */
public final class Polygons {

  /** How many points across a zone's box are tried, each way, to see whether any is free. */
  private static final int SAMPLES = 9;

  private Polygons() {}

  /**
   * Whether a point lies inside a polygon, by the even-odd rule.
   *
   * @param corners the polygon's corners in order
   * @param x x of the point
   * @param y y of the point
   * @return true inside
   */
  public static boolean contains(List<Point> corners, double x, double y) {
    boolean inside = false;
    for (int i = 0, j = corners.size() - 1; i < corners.size(); j = i++) {
      Point a = corners.get(i);
      Point b = corners.get(j);
      if ((a.y() > y) != (b.y() > y)
          && x < (b.x() - a.x()) * (y - a.y()) / (b.y() - a.y()) + a.x()) {
        inside = !inside;
      }
    }
    return inside;
  }

  /**
   * Points spread over the inside of a polygon: the middles of a grid over its box that fall inside
   * it, or its corners when none does.
   *
   * @param corners the polygon's corners
   * @return the points
   */
  public static List<Point> inside(List<Point> corners) {
    double minX = Double.POSITIVE_INFINITY;
    double minY = Double.POSITIVE_INFINITY;
    double maxX = Double.NEGATIVE_INFINITY;
    double maxY = Double.NEGATIVE_INFINITY;
    for (Point p : corners) {
      minX = StrictMath.min(minX, p.x());
      minY = StrictMath.min(minY, p.y());
      maxX = StrictMath.max(maxX, p.x());
      maxY = StrictMath.max(maxY, p.y());
    }
    List<Point> points = new ArrayList<>();
    for (int i = 0; i < SAMPLES; i++) {
      for (int j = 0; j < SAMPLES; j++) {
        double x = minX + (maxX - minX) * (i + 0.5) / SAMPLES;
        double y = minY + (maxY - minY) * (j + 0.5) / SAMPLES;
        if (contains(corners, x, y)) {
          points.add(new Point(x, y));
        }
      }
    }
    return points.isEmpty() ? List.copyOf(corners) : points;
  }

  /**
   * Whether a polygon has any point at a distance from a centre within a range: whether it touches
   * a ring.
   *
   * @param corners the polygon's corners
   * @param cx x of the ring's centre
   * @param cy y of the ring's centre
   * @param inner the ring's inner radius
   * @param outer the ring's outer radius
   * @return true when the polygon and the ring meet
   */
  public static boolean meetsRing(
      List<Point> corners, double cx, double cy, double inner, double outer) {
    for (int i = 0, j = corners.size() - 1; i < corners.size(); j = i++) {
      Point a = corners.get(j);
      Point b = corners.get(i);
      double near = distanceToSegment(cx, cy, a, b);
      double far = StrictMath.max(distance(cx, cy, a), distance(cx, cy, b));
      if (near <= outer && far >= inner) {
        return true;
      }
    }
    // No edge reaches the ring: the ring is either wholly inside the polygon or wholly outside it.
    return contains(corners, cx + (inner + outer) / 2, cy);
  }

  private static double distanceToSegment(double px, double py, Point a, Point b) {
    double dx = b.x() - a.x();
    double dy = b.y() - a.y();
    double length2 = dx * dx + dy * dy;
    double t = length2 == 0 ? 0 : ((px - a.x()) * dx + (py - a.y()) * dy) / length2;
    t = StrictMath.max(0, StrictMath.min(1, t));
    double x = a.x() + t * dx - px;
    double y = a.y() + t * dy - py;
    return StrictMath.sqrt(x * x + y * y);
  }

  private static double distance(double x, double y, Point p) {
    return StrictMath.hypot(p.x() - x, p.y() - y);
  }
}
