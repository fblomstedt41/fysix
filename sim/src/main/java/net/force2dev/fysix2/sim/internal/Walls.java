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

  private final int columns;
  private final int rows;
  private final int[][] cells;
  private final int[] stamp;
  private int stampValue;

  Walls(List<WallDef> walls, double width, double height) {
    this.walls = walls;
    int total = 0;
    for (WallDef wall : walls) {
      total += wall.points().size();
    }
    edgeCount = total;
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
    columns = (int) StrictMath.max(1, StrictMath.ceil(width / CELL));
    rows = (int) StrictMath.max(1, StrictMath.ceil(height / CELL));
    List<List<Integer>> building = new ArrayList<>();
    for (int i = 0; i < columns * rows; i++) {
      building.add(new ArrayList<>());
    }
    for (int i = 0; i < edgeCount; i++) {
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
          if (stamp[edge] != stampValue) {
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

  /** Tells whether a point is inside any wall polygon. */
  boolean contains(double px, double py) {
    for (WallDef wall : walls) {
      if (Geometry.inPolygon(wall.points(), px, py)) {
        return true;
      }
    }
    return false;
  }

  /** The distance from a point to the nearest wall edge, or infinity without walls. */
  double distanceToNearestEdge(double px, double py) {
    double best = Double.POSITIVE_INFINITY;
    for (int i = 0; i < edgeCount; i++) {
      best = StrictMath.min(best, Geometry.distanceToSegment(px, py, ax[i], ay[i], bx[i], by[i]));
    }
    return best;
  }
}
