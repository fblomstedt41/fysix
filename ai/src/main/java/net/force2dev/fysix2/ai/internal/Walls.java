package net.force2dev.fysix2.ai.internal;

import java.util.List;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.format.api.WallDef;

/** Plane geometry against a level's walls, for the bots. */
final class Walls {

  private Walls() {}

  /**
   * The nearest point on any wall edge.
   *
   * @return x, y and the distance, or null when there are no walls
   */
  static double[] nearestPoint(List<WallDef> walls, double px, double py) {
    return nearestPoint(walls, px, py, "");
  }

  /**
   * The nearest point on any wall edge but those of one wall.
   *
   * @param skip the id of the wall to leave out, or an empty text for none
   * @return x, y and the distance, or null when there are no other walls
   */
  static double[] nearestPoint(List<WallDef> walls, double px, double py, String skip) {
    double[] best = null;
    for (WallDef wall : walls) {
      if (wall.id().equals(skip)) {
        continue;
      }
      List<Point> points = wall.points();
      for (int i = 0; i < points.size(); i++) {
        Point a = points.get(i);
        Point b = points.get((i + 1) % points.size());
        double ex = b.x() - a.x();
        double ey = b.y() - a.y();
        double lengthSquared = ex * ex + ey * ey;
        double u = lengthSquared == 0 ? 0 : ((px - a.x()) * ex + (py - a.y()) * ey) / lengthSquared;
        u = StrictMath.max(0, StrictMath.min(1, u));
        double x = a.x() + ex * u;
        double y = a.y() + ey * u;
        double distance = StrictMath.sqrt((px - x) * (px - x) + (py - y) * (py - y));
        if (best == null || distance < best[2]) {
          best = new double[] {x, y, distance};
        }
      }
    }
    return best;
  }

  /** Even-odd test: is the point inside any wall? */
  static boolean inside(List<WallDef> walls, double px, double py) {
    return inside(walls, px, py, "");
  }

  /** Even-odd test: is the point inside any wall but the one named? */
  static boolean inside(List<WallDef> walls, double px, double py, String skip) {
    for (WallDef wall : walls) {
      if (wall.id().equals(skip)) {
        continue;
      }
      boolean in = false;
      List<Point> polygon = wall.points();
      int n = polygon.size();
      for (int i = 0, j = n - 1; i < n; j = i++) {
        Point a = polygon.get(i);
        Point b = polygon.get(j);
        if ((a.y() > py) != (b.y() > py)
            && px < (b.x() - a.x()) * (py - a.y()) / (b.y() - a.y()) + a.x()) {
          in = !in;
        }
      }
      if (in) {
        return true;
      }
    }
    return false;
  }

  /** Tells whether no wall edge crosses the line between two points. */
  static boolean clearLine(List<WallDef> walls, double ax, double ay, double bx, double by) {
    for (WallDef wall : walls) {
      List<Point> points = wall.points();
      for (int i = 0; i < points.size(); i++) {
        Point p = points.get(i);
        Point q = points.get((i + 1) % points.size());
        if (segmentsCross(ax, ay, bx, by, p.x(), p.y(), q.x(), q.y())) {
          return false;
        }
      }
    }
    return true;
  }

  /** Tells whether two segments cross. */
  static boolean segmentsCross(
      double ax, double ay, double bx, double by, double cx, double cy, double dx, double dy) {
    double rx = bx - ax;
    double ry = by - ay;
    double sx = dx - cx;
    double sy = dy - cy;
    double denominator = rx * sy - ry * sx;
    if (denominator == 0) {
      return false;
    }
    double t = ((cx - ax) * sy - (cy - ay) * sx) / denominator;
    double u = ((cx - ax) * ry - (cy - ay) * rx) / denominator;
    return t >= 0 && t <= 1 && u >= 0 && u <= 1;
  }
}
