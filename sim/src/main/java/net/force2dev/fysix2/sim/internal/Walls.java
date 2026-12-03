package net.force2dev.fysix2.sim.internal;

import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.format.api.WallDef;

/**
 * The wall edges of a level, with a grid for finding the edges near a moving object.
 *
 * <p>Every edge is listed in each grid cell it passes through, and a query returns the edges of
 * every cell the queried box touches. An edge within reach of an object has its nearest point
 * inside the object's box, in a cell the edge passes through, so the object always finds it
 * (FX_R04.22). Listing an edge only where it passes, not in every cell of its bounding box, keeps a
 * long slanting edge from filling the whole grid (architecture review W5, round 3, D7).
 *
 * <p>The last walls of the list may be doors (FX_R07.03.06): slabs of four corners that draw back
 * into their frame end and come out again. A door's four edges change as it moves, and are listed
 * in every cell of the box round the door closed, which holds the door however far it is out. A
 * door that is fully open has no edges: they are off, and nothing finds them.
 */
final class Walls {

  static final double CELL = 256.0;

  final int edgeCount;
  final double[] ax;
  final double[] ay;
  final double[] bx;
  final double[] by;

  /** Index into the level's wall list, per edge. */
  final int[] wallOf;

  final List<WallDef> walls;

  /** How many of the walls, at the end of the list, are doors. */
  final int doors;

  /** The first wall that is a door; the doors' edges come after every other wall's, four each. */
  final int firstDoor;

  final int firstDoorEdge;

  /** Whether each edge is out of the world: one of a door that is fully open. */
  private final boolean[] off;

  private final int columns;
  private final int rows;
  private final int[][] cells;
  private final int[] stamp;
  private int stampValue;

  Walls(List<WallDef> walls, double width, double height) {
    this(walls, 0, width, height);
  }

  /**
   * The walls of a level, the last of which are doors, closed.
   *
   * @param doors how many of the walls, at the end of the list, are doors: slabs of four corners,
   *     the first two along one side from the frame end to the far end
   */
  Walls(List<WallDef> walls, int doors, double width, double height) {
    this.walls = walls;
    this.doors = doors;
    this.firstDoor = walls.size() - doors;
    int total = 0;
    for (WallDef wall : walls) {
      total += wall.points().size();
    }
    edgeCount = total;
    off = new boolean[total];
    ax = new double[total];
    ay = new double[total];
    bx = new double[total];
    by = new double[total];
    wallOf = new int[total];
    int e = 0;
    for (int w = 0; w < walls.size(); w++) {
      List<Point> points = walls.get(w).points();
      for (int i = 0; i < points.size(); i++) {
        Point a = points.get(i);
        Point b = points.get((i + 1) % points.size());
        ax[e] = a.x();
        ay[e] = a.y();
        bx[e] = b.x();
        by[e] = b.y();
        wallOf[e] = w;
        e++;
      }
    }
    firstDoorEdge = total - 4 * doors;
    columns = (int) StrictMath.max(1, StrictMath.ceil(width / CELL));
    rows = (int) StrictMath.max(1, StrictMath.ceil(height / CELL));
    List<List<Integer>> building = new ArrayList<>();
    for (int i = 0; i < columns * rows; i++) {
      building.add(new ArrayList<>());
    }
    for (int i = 0; i < firstDoorEdge; i++) {
      double left = StrictMath.min(ax[i], bx[i]);
      double right = StrictMath.max(ax[i], bx[i]);
      int c0 = column(left);
      int c1 = column(right);
      for (int c = c0; c <= c1; c++) {
        // The part of the edge within the column, widened a little against rounding; the rows it
        // spans there are the cells it passes through.
        double from = c == c0 ? left : c * CELL;
        double to = c == c1 ? right : (c + 1) * CELL;
        boolean vertical = ax[i] == bx[i];
        double y0 = vertical ? StrictMath.min(ay[i], by[i]) : yAt(i, from);
        double y1 = vertical ? StrictMath.max(ay[i], by[i]) : yAt(i, to);
        int r0 = row(StrictMath.min(y0, y1) - MARGIN);
        int r1 = row(StrictMath.max(y0, y1) + MARGIN);
        for (int r = r0; r <= r1; r++) {
          building.get(r * columns + c).add(i);
        }
      }
    }
    for (int d = 0; d < doors; d++) {
      // Every cell the door closed covers: wherever its moving end is, it is in one. Only the
      // cells the slab passes through, column by column, not its whole box, so that a long
      // slanting door does not fill the grid (architecture review W7, objects, finding 2).
      List<Point> slab = walls.get(firstDoor + d).points();
      double minX = Double.POSITIVE_INFINITY;
      double maxX = Double.NEGATIVE_INFINITY;
      for (Point p : slab) {
        minX = StrictMath.min(minX, p.x());
        maxX = StrictMath.max(maxX, p.x());
      }
      for (int c = column(minX - MARGIN); c <= column(maxX + MARGIN); c++) {
        double left = StrictMath.max(minX, c * CELL) - MARGIN;
        double right = StrictMath.min(maxX, (c + 1) * CELL) + MARGIN;
        double[] span = spanWithin(slab, left, right);
        if (span[0] > span[1]) {
          continue;
        }
        for (int r = row(span[0] - MARGIN); r <= row(span[1] + MARGIN); r++) {
          for (int k = 0; k < 4; k++) {
            building.get(r * columns + c).add(firstDoorEdge + 4 * d + k);
          }
        }
      }
    }
    cells = new int[columns * rows][];
    for (int i = 0; i < cells.length; i++) {
      List<Integer> list = building.get(i);
      cells[i] = new int[list.size()];
      for (int j = 0; j < list.size(); j++) {
        cells[i][j] = list.get(j);
      }
    }
    stamp = new int[edgeCount];
  }

  /**
   * The least and greatest y of a convex polygon between two x: its corners there, and where its
   * edges cross the two lines. The least is above the greatest when none of it lies between them.
   */
  private static double[] spanWithin(List<Point> polygon, double left, double right) {
    double[] span = {Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY};
    for (int i = 0; i < polygon.size(); i++) {
      Point a = polygon.get(i);
      Point b = polygon.get((i + 1) % polygon.size());
      if (a.x() >= left && a.x() <= right) {
        span[0] = StrictMath.min(span[0], a.y());
        span[1] = StrictMath.max(span[1], a.y());
      }
      for (double x : new double[] {left, right}) {
        if ((a.x() - x) * (b.x() - x) < 0) {
          double y = a.y() + (b.y() - a.y()) * (x - a.x()) / (b.x() - a.x());
          span[0] = StrictMath.min(span[0], y);
          span[1] = StrictMath.max(span[1], y);
        }
      }
    }
    return span;
  }

  /** How far beyond its exact cells an edge is listed, against rounding, in e. */
  private static final double MARGIN = 1e-6;

  /** A slanting or level edge's y where it has a given x, clamped to the edge. */
  private double yAt(int i, double x) {
    double t = StrictMath.max(0, StrictMath.min(1, (x - ax[i]) / (bx[i] - ax[i])));
    return ay[i] + t * (by[i] - ay[i]);
  }

  private int column(double x) {
    return (int) StrictMath.min(columns - 1, StrictMath.max(0, StrictMath.floor(x / CELL)));
  }

  private int row(double y) {
    return (int) StrictMath.min(rows - 1, StrictMath.max(0, StrictMath.floor(y / CELL)));
  }

  /**
   * Finds every edge whose cell is touched by a box. Each edge is reported once.
   *
   * @param out receives the edge indexes; must have room for {@link #edgeCount}
   * @return the number of edges written to {@code out}
   */
  int query(double minX, double minY, double maxX, double maxY, int[] out) {
    stampValue++;
    int n = 0;
    int c0 = column(minX);
    int c1 = column(maxX);
    int r0 = row(minY);
    int r1 = row(maxY);
    for (int r = r0; r <= r1; r++) {
      for (int c = c0; c <= c1; c++) {
        for (int edge : cells[r * columns + c]) {
          if (stamp[edge] != stampValue && !off[edge]) {
            stamp[edge] = stampValue;
            out[n++] = edge;
          }
        }
      }
    }
    return n;
  }

  /**
   * Tells whether some wall edge comes nearer a point than a distance, asking only the grid cells
   * round the point.
   *
   * @param scratch room for the edges found; at least {@link #edgeCount} long
   */
  boolean edgeWithin(double px, double py, double distance, int[] scratch) {
    int n = query(px - distance, py - distance, px + distance, py + distance, scratch);
    for (int k = 0; k < n; k++) {
      int i = scratch[k];
      if (Geometry.distanceToSegment(px, py, ax[i], ay[i], bx[i], by[i]) < distance) {
        return true;
      }
    }
    return false;
  }

  /**
   * Tells whether some wall edge crosses the straight step between two places, asking only the grid
   * cells round the step.
   *
   * @param scratch room for the edges found; at least {@link #edgeCount} long
   */
  boolean edgeCrosses(double fromX, double fromY, double toX, double toY, int[] scratch) {
    int n =
        query(
            StrictMath.min(fromX, toX),
            StrictMath.min(fromY, toY),
            StrictMath.max(fromX, toX),
            StrictMath.max(fromY, toY),
            scratch);
    for (int k = 0; k < n; k++) {
      int i = scratch[k];
      if (Geometry.pathCrossesSegment(
              fromX, fromY, toX - fromX, toY - fromY, ax[i], ay[i], bx[i], by[i])
          <= 1) {
        return true;
      }
    }
    return false;
  }

  /** Tells whether a point is inside any wall polygon, or any door as far as it is out. */
  boolean contains(double px, double py) {
    for (int w = 0; w < firstDoor; w++) {
      if (Geometry.inPolygon(walls.get(w).points(), px, py)) {
        return true;
      }
    }
    for (int d = 0; d < doors; d++) {
      if (insideDoor(d, px, py)) {
        return true;
      }
    }
    return false;
  }

  /**
   * Tells whether a point is inside one wall: its polygon, or for a door the slab as far as it is
   * out, so that what lies where a door will come is not inside it yet.
   *
   * @param w the wall, as {@link #wallOf} names it
   */
  boolean inWall(int w, double px, double py) {
    return w < firstDoor
        ? Geometry.inPolygon(walls.get(w).points(), px, py)
        : insideDoor(w - firstDoor, px, py);
  }

  /** Tells whether a point is inside a door as far as it is out: crossings of its four edges. */
  private boolean insideDoor(int d, double px, double py) {
    int first = firstDoorEdge + 4 * d;
    if (off[first]) {
      return false;
    }
    boolean inside = false;
    for (int e = first; e < first + 4; e++) {
      if ((ay[e] > py) != (by[e] > py)
          && px < (bx[e] - ax[e]) * (py - ay[e]) / (by[e] - ay[e]) + ax[e]) {
        inside = !inside;
      }
    }
    return inside;
  }

  /** The distance from a point to the nearest wall edge, or infinity without walls. */
  double distanceToNearestEdge(double px, double py) {
    double best = Double.POSITIVE_INFINITY;
    for (int i = 0; i < edgeCount; i++) {
      if (!off[i]) {
        best = StrictMath.min(best, Geometry.distanceToSegment(px, py, ax[i], ay[i], bx[i], by[i]));
      }
    }
    return best;
  }

  /**
   * Sets how far a door is out of its frame: its far end that share of the way from its frame end
   * to where it reaches closed. Out not at all, it has no edges.
   *
   * @param d the door, among the doors
   * @param share 0 for open, 1 for closed
   */
  void door(int d, double share) {
    int e = firstDoorEdge + 4 * d;
    List<Point> c = walls.get(firstDoor + d).points();
    boolean gone = !(share > 0);
    for (int k = 0; k < 4; k++) {
      off[e + k] = gone;
    }
    if (gone) {
      return;
    }
    Point p0 = c.get(0);
    Point p1 = c.get(1);
    Point p2 = c.get(2);
    Point p3 = c.get(3);
    // Closed, the corners are exactly the slab's, as the grid and the checks know it.
    double x1 = share >= 1 ? p1.x() : p0.x() + (p1.x() - p0.x()) * share;
    double y1 = share >= 1 ? p1.y() : p0.y() + (p1.y() - p0.y()) * share;
    double x2 = share >= 1 ? p2.x() : p3.x() + (p2.x() - p3.x()) * share;
    double y2 = share >= 1 ? p2.y() : p3.y() + (p2.y() - p3.y()) * share;
    set(e, p0.x(), p0.y(), x1, y1);
    set(e + 1, x1, y1, x2, y2);
    set(e + 2, x2, y2, p3.x(), p3.y());
    set(e + 3, p3.x(), p3.y(), p0.x(), p0.y());
  }

  private void set(int e, double fromX, double fromY, double toX, double toY) {
    ax[e] = fromX;
    ay[e] = fromY;
    bx[e] = toX;
    by[e] = toY;
  }
}
