package net.force2dev.fysix2.clientcore.internal;

import java.util.List;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.format.api.WallDef;

/**
 * The edges of the level's walls in a grid of cells, so that a point that moves can be tried
 * against the few edges near it and not every edge of the level (FX_R05.07). It is built once for a
 * list of walls and kept while the world gives the same list.
 *
 * <p>Only for what is drawn: the particles and the star dust bounce off the walls here, and the
 * simulation never sees it.
 */
final class WallIndex {

  /** The side of a cell, in e: longer than a particle moves in a frame. */
  private static final double CELL = 128;

  /** A point that bounces is put back this far off the edge it hit, in e. */
  private static final double OFF = 0.5;

  private List<WallDef> indexed;
  private double[] ax = new double[0];
  private double[] ay = new double[0];
  private double[] bx = new double[0];
  private double[] by = new double[0];
  private double originX;
  private double originY;
  private int columns;
  private int rows;

  /** The edges in each cell, by number; null for a cell with none. */
  private int[][] cells = new int[0][];

  /** How many edges each cell holds. */
  private int[] filled = new int[0];

  /** The polygons of the walls, for asking whether a point lies inside one. */
  private List<WallDef> polygons = List.of();

  /**
   * Builds the index for the world's walls, unless it is already built for the same list.
   *
   * @param walls the fixed walls of the world
   */
  void use(List<WallDef> walls) {
    if (walls.equals(indexed)) {
      return;
    }
    indexed = walls;
    polygons = walls;
    int edges = 0;
    double minX = Double.MAX_VALUE;
    double minY = Double.MAX_VALUE;
    double maxX = -Double.MAX_VALUE;
    double maxY = -Double.MAX_VALUE;
    for (WallDef wall : walls) {
      edges += wall.points().size();
      for (Point p : wall.points()) {
        minX = Math.min(minX, p.x());
        minY = Math.min(minY, p.y());
        maxX = Math.max(maxX, p.x());
        maxY = Math.max(maxY, p.y());
      }
    }
    ax = new double[edges];
    ay = new double[edges];
    bx = new double[edges];
    by = new double[edges];
    if (edges == 0) {
      columns = 0;
      rows = 0;
      cells = new int[0][];
      filled = new int[0];
      return;
    }
    originX = minX - CELL;
    originY = minY - CELL;
    columns = (int) Math.ceil((maxX - originX) / CELL) + 2;
    rows = (int) Math.ceil((maxY - originY) / CELL) + 2;
    cells = new int[columns * rows][];
    filled = new int[columns * rows];
    int n = 0;
    for (WallDef wall : walls) {
      List<Point> points = wall.points();
      for (int k = 0; k < points.size(); k++) {
        Point a = points.get(k);
        Point b = points.get((k + 1) % points.size());
        ax[n] = a.x();
        ay[n] = a.y();
        bx[n] = b.x();
        by[n] = b.y();
        file(n);
        n++;
      }
    }
  }

  /** Files an edge in every cell it passes through, row by row. */
  private void file(int edge) {
    double x0 = ax[edge];
    double y0 = ay[edge];
    double x1 = bx[edge];
    double y1 = by[edge];
    int rowFrom = row(Math.min(y0, y1));
    int rowTo = row(Math.max(y0, y1));
    for (int r = rowFrom; r <= rowTo; r++) {
      double low = Math.max(Math.min(y0, y1), originY + r * CELL);
      double high = Math.min(Math.max(y0, y1), originY + (r + 1) * CELL);
      double xa;
      double xb;
      if (y1 == y0) {
        xa = x0;
        xb = x1;
      } else {
        xa = x0 + (x1 - x0) * (low - y0) / (y1 - y0);
        xb = x0 + (x1 - x0) * (high - y0) / (y1 - y0);
      }
      int columnFrom = column(Math.min(xa, xb));
      int columnTo = column(Math.max(xa, xb));
      for (int c = columnFrom; c <= columnTo; c++) {
        int cell = r * columns + c;
        int[] list = cells[cell];
        if (list == null) {
          list = new int[4];
          cells[cell] = list;
        } else if (filled[cell] == list.length) {
          list = java.util.Arrays.copyOf(list, list.length * 2);
          cells[cell] = list;
        }
        list[filled[cell]++] = edge;
      }
    }
  }

  private int column(double x) {
    return (int) Math.max(0, Math.min(columns - 1, Math.floor((x - originX) / CELL)));
  }

  private int row(double y) {
    return (int) Math.max(0, Math.min(rows - 1, Math.floor((y - originY) / CELL)));
  }

  /** The cell of a point, or -1 when it lies outside every wall's cells. */
  private int cellOf(double x, double y) {
    double cx = Math.floor((x - originX) / CELL);
    double cy = Math.floor((y - originY) / CELL);
    if (cx < 0 || cy < 0 || cx >= columns || cy >= rows) {
      return -1;
    }
    return ((int) cy) * columns + (int) cx;
  }

  /**
   * Lets a point that has moved from one place to another bounce off the first edge its way
   * crosses: it is put back just off the edge, on the side it came from, its speed across the edge
   * turned round and kept by the share given, its speed along the edge kept.
   *
   * @param x the points' x, the point's moved to where it has come
   * @param y the points' y
   * @param vx the points' velocity to the right
   * @param vy the points' velocity upward
   * @param i which point
   * @param fromX where it moved from
   * @param fromY where it moved from
   * @param keep the share of its speed across the edge that the point keeps, 0 to 1
   * @return true when it hit an edge
   */
  boolean bounce(
      double[] x,
      double[] y,
      double[] vx,
      double[] vy,
      int i,
      double fromX,
      double fromY,
      double keep) {
    if (columns == 0) {
      return false;
    }
    int to = cellOf(x[i], y[i]);
    int from = cellOf(fromX, fromY);
    double best = 2;
    int hit = -1;
    for (int pass = 0; pass < 2; pass++) {
      int cell = pass == 0 ? to : from;
      if (cell < 0 || (pass == 1 && from == to) || cells[cell] == null) {
        continue;
      }
      int[] list = cells[cell];
      for (int k = 0; k < filled[cell]; k++) {
        int edge = list[k];
        double t = crossing(fromX, fromY, x[i], y[i], edge);
        if (t < best) {
          best = t;
          hit = edge;
        }
      }
    }
    if (hit < 0) {
      return false;
    }
    double ex = bx[hit] - ax[hit];
    double ey = by[hit] - ay[hit];
    double length = Math.hypot(ex, ey);
    double nx = -ey / length;
    double ny = ex / length;
    if (nx * (fromX - ax[hit]) + ny * (fromY - ay[hit]) < 0) {
      nx = -nx;
      ny = -ny;
    }
    double across = vx[i] * nx + vy[i] * ny;
    if (across < 0) {
      vx[i] -= (1 + keep) * across * nx;
      vy[i] -= (1 + keep) * across * ny;
    }
    x[i] = fromX + (x[i] - fromX) * best + nx * OFF;
    y[i] = fromY + (y[i] - fromY) * best + ny * OFF;
    return true;
  }

  /**
   * Where along its way a moving point crosses an edge.
   *
   * @return 0 to 1 along the way, or 2 when it does not cross it
   */
  private double crossing(double px, double py, double qx, double qy, int edge) {
    double rx = qx - px;
    double ry = qy - py;
    double sx = bx[edge] - ax[edge];
    double sy = by[edge] - ay[edge];
    double denominator = rx * sy - ry * sx;
    if (denominator == 0) {
      return 2;
    }
    double wx = ax[edge] - px;
    double wy = ay[edge] - py;
    double t = (wx * sy - wy * sx) / denominator;
    double u = (wx * ry - wy * rx) / denominator;
    return t >= 0 && t <= 1 && u >= 0 && u <= 1 ? t : 2;
  }

  /**
   * Whether a point lies inside a wall.
   *
   * @param x x of the point
   * @param y y of the point
   * @return true inside any wall's outline
   */
  boolean inside(double x, double y) {
    for (WallDef wall : polygons) {
      List<Point> points = wall.points();
      boolean in = false;
      for (int k = 0, j = points.size() - 1; k < points.size(); j = k++) {
        Point a = points.get(k);
        Point b = points.get(j);
        if ((a.y() > y) != (b.y() > y)
            && x < (b.x() - a.x()) * (y - a.y()) / (b.y() - a.y()) + a.x()) {
          in = !in;
        }
      }
      if (in) {
        return true;
      }
    }
    return false;
  }
}
