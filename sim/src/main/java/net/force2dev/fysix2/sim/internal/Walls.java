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
 * in every cell the door covers when closed, which holds the door however far it is out. A door
 * that is fully open has no edges: they are off, and nothing finds them.
 *
 * <p>A wall whose material wears (FX_R07.07, docs/adr/0116) is cut along a square grid of {@link
 * #WEAR_CELL} into pieces, each the part of the wall in one square. A piece's edges on the wall's
 * outline are in play while the piece stands; an edge it shares with a neighbouring piece comes
 * into play only when that neighbour is gone, and leaves when the piece itself goes. So the wall
 * plays exactly as its polygon until a piece is worn away, and then as what is left. Only the edges
 * in play are listed in the grid, each as it first comes into play, so that a wall cut into many
 * pieces costs a query no more than its outline does.
 */
final class Walls {

  static final double CELL = 256.0;

  /**
   * The side of the squares a wall that wears is cut into, in e: the least piece a shot can break
   * out of it. A resolution, as {@link #CELL} is, not a value to tune play by; the hull a piece has
   * is its material's (docs/adr/0116).
   */
  static final double WEAR_CELL = 16.0;

  /** How far to either side of an edge's middle a piece's edge is tried, in e. */
  private static final double SIDE = 1e-4;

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

  /**
   * Whether each edge is out of the world: one of a door that is fully open, or of a piece of a
   * wall that wears that is gone or that lies against a neighbour still standing.
   */
  private final boolean[] off;

  /** The piece each edge belongs to, or -1 for an edge of a wall that does not wear. */
  final int[] pieceOf;

  /** The neighbouring piece across each edge, or -1 for an edge on the wall's outline. */
  private final int[] across;

  /** Whether each edge is listed in the grid yet. */
  private final boolean[] listed;

  /** How many pieces the walls that wear are cut into. */
  final int pieces;

  /** The wall of each piece, its first edge and the edge after its last. */
  final int[] wallOfPiece;

  private final int[] firstEdgeOf;
  private final int[] endEdgeOf;

  /**
   * Each piece's outline: the wall clipped to its square. Where the square holds two slivers of the
   * wall, the outline joins them along the square's side, by stretches that enclose nothing.
   */
  private final List<List<Point>> pieceOutlines = new ArrayList<>();

  /** The centre of each piece's square. */
  final double[] pieceX;

  final double[] pieceY;

  /** Whether each piece is worn away. */
  private final boolean[] gone;

  /** Per wall that wears: the first column and row of its squares, how many, and their pieces. */
  private final int[] wearColumn;

  private final int[] wearRow;
  private final int[] wearColumns;
  private final int[] wearRows;
  private final int[][] pieceAt;

  /** How many pieces have gone, for whoever keeps a picture of the walls. */
  private int goneCount;

  private final int columns;
  private final int rows;
  private final int[][] cells;
  private final int[] filled;
  private final int[] stamp;
  private int stampValue;

  Walls(List<WallDef> walls, double width, double height) {
    this(walls, 0, width, height);
  }

  /**
   * The walls of a level, the last of which are doors, closed, with no wall cut to wear: as the
   * level's check judges them, every wall whole.
   *
   * @param doors how many of the walls, at the end of the list, are doors: slabs of four corners,
   *     the first two along one side from the frame end to the far end
   */
  Walls(List<WallDef> walls, int doors, double width, double height) {
    this(walls, doors, width, height, false);
  }

  /**
   * The walls of a level, the last of which are doors, closed.
   *
   * @param doors how many of the walls, at the end of the list, are doors: slabs of four corners,
   *     the first two along one side from the frame end to the far end
   * @param wear whether a wall whose material wears is cut into pieces that can go (FX_R07.07)
   */
  Walls(List<WallDef> walls, int doors, double width, double height, boolean wear) {
    this.walls = walls;
    this.doors = doors;
    this.firstDoor = walls.size() - doors;
    // Each wall's edges: its outline, or for a wall that wears the edges of its pieces.
    List<double[]> edges = new ArrayList<>();
    List<int[]> owners = new ArrayList<>();
    List<double[]> centres = new ArrayList<>();
    List<int[]> spans = new ArrayList<>();
    wearColumn = new int[walls.size()];
    wearRow = new int[walls.size()];
    wearColumns = new int[walls.size()];
    wearRows = new int[walls.size()];
    pieceAt = new int[walls.size()][];
    for (int w = 0; w < walls.size(); w++) {
      List<Point> points = walls.get(w).points();
      if (wear && w < firstDoor && walls.get(w).material().wears()) {
        cut(w, points, edges, owners, centres, spans);
        continue;
      }
      for (int i = 0; i < points.size(); i++) {
        Point a = points.get(i);
        Point b = points.get((i + 1) % points.size());
        edges.add(new double[] {a.x(), a.y(), b.x(), b.y()});
        owners.add(new int[] {w, -1, -1});
      }
    }
    int total = edges.size();
    edgeCount = total;
    off = new boolean[total];
    listed = new boolean[total];
    ax = new double[total];
    ay = new double[total];
    bx = new double[total];
    by = new double[total];
    wallOf = new int[total];
    pieceOf = new int[total];
    across = new int[total];
    for (int e = 0; e < total; e++) {
      double[] edge = edges.get(e);
      ax[e] = edge[0];
      ay[e] = edge[1];
      bx[e] = edge[2];
      by[e] = edge[3];
      wallOf[e] = owners.get(e)[0];
      pieceOf[e] = owners.get(e)[1];
      across[e] = owners.get(e)[2];
      // An edge against a neighbouring piece is out of play while the neighbour stands.
      off[e] = across[e] >= 0;
    }
    pieces = centres.size();
    wallOfPiece = new int[pieces];
    firstEdgeOf = new int[pieces];
    endEdgeOf = new int[pieces];
    pieceX = new double[pieces];
    pieceY = new double[pieces];
    gone = new boolean[pieces];
    for (int p = 0; p < pieces; p++) {
      pieceX[p] = centres.get(p)[0];
      pieceY[p] = centres.get(p)[1];
      wallOfPiece[p] = spans.get(p)[0];
      firstEdgeOf[p] = spans.get(p)[1];
      endEdgeOf[p] = spans.get(p)[2];
    }
    firstDoorEdge = total - 4 * doors;
    columns = (int) StrictMath.max(1, StrictMath.ceil(width / CELL));
    rows = (int) StrictMath.max(1, StrictMath.ceil(height / CELL));
    cells = new int[columns * rows][];
    filled = new int[columns * rows];
    for (int i = 0; i < cells.length; i++) {
      cells[i] = new int[4];
    }
    for (int i = 0; i < firstDoorEdge; i++) {
      if (!off[i]) {
        list(i);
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
            add(r * columns + c, firstDoorEdge + 4 * d + k);
          }
        }
      }
      for (int k = 0; k < 4; k++) {
        listed[firstDoorEdge + 4 * d + k] = true;
      }
    }
    stamp = new int[edgeCount];
  }

  /**
   * Lists an edge in each grid cell it passes through. The part of the edge within each column,
   * widened a little against rounding; the rows it spans there are the cells it passes through.
   */
  private void list(int i) {
    listed[i] = true;
    double left = StrictMath.min(ax[i], bx[i]);
    double right = StrictMath.max(ax[i], bx[i]);
    int c0 = column(left);
    int c1 = column(right);
    for (int c = c0; c <= c1; c++) {
      double from = c == c0 ? left : c * CELL;
      double to = c == c1 ? right : (c + 1) * CELL;
      boolean vertical = ax[i] == bx[i];
      double y0 = vertical ? StrictMath.min(ay[i], by[i]) : yAt(i, from);
      double y1 = vertical ? StrictMath.max(ay[i], by[i]) : yAt(i, to);
      int r0 = row(StrictMath.min(y0, y1) - MARGIN);
      int r1 = row(StrictMath.max(y0, y1) + MARGIN);
      for (int r = r0; r <= r1; r++) {
        add(r * columns + c, i);
      }
    }
  }

  private void add(int cell, int edge) {
    if (filled[cell] == cells[cell].length) {
      cells[cell] = java.util.Arrays.copyOf(cells[cell], 2 * cells[cell].length);
    }
    cells[cell][filled[cell]++] = edge;
  }

  /**
   * Cuts a wall that wears into the pieces of its squares, and gives each piece's edges: those on
   * the wall's outline, and those against a neighbouring piece. An edge with no wall on its own
   * side, which cutting a hollow wall can leave along a square's side, is dropped.
   */
  private void cut(
      int w,
      List<Point> points,
      List<double[]> edges,
      List<int[]> owners,
      List<double[]> centres,
      List<int[]> spans) {
    double minX = Double.POSITIVE_INFINITY;
    double minY = Double.POSITIVE_INFINITY;
    double maxX = Double.NEGATIVE_INFINITY;
    double maxY = Double.NEGATIVE_INFINITY;
    for (Point p : points) {
      minX = StrictMath.min(minX, p.x());
      minY = StrictMath.min(minY, p.y());
      maxX = StrictMath.max(maxX, p.x());
      maxY = StrictMath.max(maxY, p.y());
    }
    int c0 = (int) StrictMath.floor(minX / WEAR_CELL);
    int r0 = (int) StrictMath.floor(minY / WEAR_CELL);
    int cs = (int) StrictMath.floor(maxX / WEAR_CELL) - c0 + 1;
    int rs = (int) StrictMath.floor(maxY / WEAR_CELL) - r0 + 1;
    wearColumn[w] = c0;
    wearRow[w] = r0;
    wearColumns[w] = cs;
    wearRows[w] = rs;
    int[] at = new int[cs * rs];
    java.util.Arrays.fill(at, -1);
    pieceAt[w] = at;
    int first = centres.size();
    List<List<double[]>> outlines = new ArrayList<>();
    for (int r = 0; r < rs; r++) {
      for (int c = 0; c < cs; c++) {
        double x0 = (c0 + c) * WEAR_CELL;
        double y0 = (r0 + r) * WEAR_CELL;
        List<double[]> piece = Geometry.clipToBox(points, x0, y0, x0 + WEAR_CELL, y0 + WEAR_CELL);
        if (piece.size() >= 3 && StrictMath.abs(Geometry.area(piece)) > 1e-9) {
          at[r * cs + c] = centres.size();
          centres.add(new double[] {x0 + WEAR_CELL / 2, y0 + WEAR_CELL / 2});
          outlines.add(piece);
          List<Point> outline = new ArrayList<>();
          for (double[] corner : piece) {
            outline.add(new Point(corner[0], corner[1]));
          }
          pieceOutlines.add(List.copyOf(outline));
        }
      }
    }
    for (int k = 0; k < outlines.size(); k++) {
      int p = first + k;
      double x0 = centres.get(p)[0] - WEAR_CELL / 2;
      double y0 = centres.get(p)[1] - WEAR_CELL / 2;
      double x1 = x0 + WEAR_CELL;
      double y1 = y0 + WEAR_CELL;
      int start = edges.size();
      List<double[]> piece = outlines.get(k);
      List<double[]> stretches = new ArrayList<>();
      for (int i = 0; i < piece.size(); i++) {
        double[] a = piece.get(i);
        double[] b = piece.get((i + 1) % piece.size());
        boolean alongSide =
            (a[0] == b[0] && (a[0] == x0 || a[0] == x1))
                || (a[1] == b[1] && (a[1] == y0 || a[1] == y1));
        if (alongSide) {
          // Along the square's side, the wall may lie under some stretches of the edge and not
          // others (prongs either side of a narrow notch): split it where the outline crosses.
          stretches.addAll(split(points, a, b));
        } else {
          stretches.add(new double[] {a[0], a[1], b[0], b[1]});
        }
      }
      for (double[] stretch : stretches) {
        double[] a = {stretch[0], stretch[1]};
        double[] b = {stretch[2], stretch[3]};
        double dx = b[0] - a[0];
        double dy = b[1] - a[1];
        double length = StrictMath.sqrt(dx * dx + dy * dy);
        if (length < 1e-9) {
          continue;
        }
        double mx = (a[0] + b[0]) / 2;
        double my = (a[1] + b[1]) / 2;
        // The two sides of the edge's middle: one within the square, unless the edge lies along
        // the square's side, where one side is the neighbouring square.
        double lx = mx - dy / length * SIDE;
        double ly = my + dx / length * SIDE;
        double rx = mx + dy / length * SIDE;
        double ry = my - dx / length * SIDE;
        boolean onSide =
            (a[0] == b[0] && (a[0] == x0 || a[0] == x1))
                || (a[1] == b[1] && (a[1] == y0 || a[1] == y1));
        boolean leftHere = !onSide || (lx > x0 && lx < x1 && ly > y0 && ly < y1);
        double hereX = leftHere ? lx : rx;
        double hereY = leftHere ? ly : ry;
        double thereX = leftHere ? rx : lx;
        double thereY = leftHere ? ry : ly;
        boolean inHere = Geometry.inPolygon(points, hereX, hereY);
        boolean inThere = Geometry.inPolygon(points, thereX, thereY);
        if (!onSide && inHere == inThere) {
          // Inside the square a piece's edge has wall on one side only; one with wall on both
          // sides or none is a sliver left by rounding.
          continue;
        }
        if (!onSide) {
          edges.add(new double[] {a[0], a[1], b[0], b[1]});
          owners.add(new int[] {w, p, -1});
          continue;
        }
        if (!inHere) {
          // Along the square's side with no wall on this side: cutting a hollow wall left it.
          continue;
        }
        int neighbour = inThere ? pieceAt(w, thereX, thereY) : -1;
        edges.add(new double[] {a[0], a[1], b[0], b[1]});
        owners.add(new int[] {w, p, neighbour});
      }
      spans.add(new int[] {w, start, edges.size()});
    }
  }

  /**
   * Splits an edge along a square's side where the wall's outline meets the side's line, so that
   * each stretch lies wholly under wall or wholly outside it.
   */
  private static List<double[]> split(List<Point> points, double[] a, double[] b) {
    boolean level = a[1] == b[1];
    double line = level ? a[1] : a[0];
    double from = level ? a[0] : a[1];
    double to = level ? b[0] : b[1];
    double low = StrictMath.min(from, to);
    double high = StrictMath.max(from, to);
    List<Double> cuts = new ArrayList<>();
    for (int i = 0; i < points.size(); i++) {
      Point p = points.get(i);
      Point q = points.get((i + 1) % points.size());
      double pa = level ? p.y() : p.x();
      double qa = level ? q.y() : q.x();
      double pb = level ? p.x() : p.y();
      double qb = level ? q.x() : q.y();
      double at;
      if (pa == line) {
        at = pb;
      } else if ((pa - line) * (qa - line) < 0) {
        at = pb + (qb - pb) * (line - pa) / (qa - pa);
      } else {
        continue;
      }
      if (at > low && at < high) {
        cuts.add(at);
      }
    }
    cuts.sort(
        from < to ? java.util.Comparator.naturalOrder() : java.util.Comparator.reverseOrder());
    List<double[]> stretches = new ArrayList<>();
    double start = from;
    cuts.add(to);
    for (double end : cuts) {
      if (end != start) {
        stretches.add(
            level ? new double[] {start, line, end, line} : new double[] {line, start, line, end});
        start = end;
      }
    }
    return stretches;
  }

  /** The piece of a wall that wears at a point, or -1 where it has none. */
  private int pieceAt(int w, double x, double y) {
    int[] at = pieceAt[w];
    if (at == null) {
      return -1;
    }
    int c = (int) StrictMath.floor(x / WEAR_CELL) - wearColumn[w];
    int r = (int) StrictMath.floor(y / WEAR_CELL) - wearRow[w];
    if (c < 0 || r < 0 || c >= wearColumns[w] || r >= wearRows[w]) {
      return -1;
    }
    return at[r * wearColumns[w] + c];
  }

  /**
   * Wears a piece away: its edges leave play, and its neighbours' edges against it come in.
   *
   * @param p the piece, one that stands
   */
  void breakOff(int p) {
    gone[p] = true;
    goneCount++;
    for (int e = firstEdgeOf[p]; e < endEdgeOf[p]; e++) {
      off[e] = true;
    }
    int w = wallOfPiece[p];
    for (double[] step : new double[][] {{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
      int n = pieceAt(w, pieceX[p] + step[0] * WEAR_CELL, pieceY[p] + step[1] * WEAR_CELL);
      if (n < 0 || gone[n]) {
        continue;
      }
      for (int e = firstEdgeOf[n]; e < endEdgeOf[n]; e++) {
        if (across[e] == p) {
          off[e] = false;
          if (!listed[e]) {
            list(e);
          }
        }
      }
    }
  }

  /** Tells whether a piece is worn away. */
  boolean gone(int p) {
    return gone[p];
  }

  /** Tells whether an edge is in play. */
  boolean inPlay(int e) {
    return !off[e];
  }

  /** How many pieces have gone so far: a picture of the walls taken at another count is old. */
  int goneCount() {
    return goneCount;
  }

  /**
   * The pieces of a wall that wears, from the first to the one after the last; empty for others.
   */
  int[] piecesOf(int w) {
    int first = -1;
    int end = -1;
    for (int p = 0; p < pieces; p++) {
      if (wallOfPiece[p] == w) {
        first = first < 0 ? p : first;
        end = p + 1;
      }
    }
    return first < 0 ? new int[] {0, 0} : new int[] {first, end};
  }

  /** A piece's outline, the wall clipped to its square. */
  List<Point> outlineOf(int p) {
    return pieceOutlines.get(p);
  }

  /** The first edge of a piece and the edge after its last. */
  int[] edgesOf(int p) {
    return new int[] {firstEdgeOf[p], endEdgeOf[p]};
  }

  /**
   * Tells whether a point is in a wall's standing part: anywhere in it for a wall that does not
   * wear, and in a piece not yet gone for one that does.
   */
  private boolean standing(int w, double px, double py) {
    if (!Geometry.inPolygon(walls.get(w).points(), px, py)) {
      return false;
    }
    if (pieceAt[w] == null) {
      return true;
    }
    int p = pieceAt(w, px, py);
    return p >= 0 && !gone[p];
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
        int[] listedHere = cells[r * columns + c];
        for (int k = 0; k < filled[r * columns + c]; k++) {
          int edge = listedHere[k];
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

  /**
   * Tells whether a point is inside any wall polygon, in a part of it that stands, or any door as
   * far as it is out.
   */
  boolean contains(double px, double py) {
    for (int w = 0; w < firstDoor; w++) {
      if (standing(w, px, py)) {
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
    return w < firstDoor ? standing(w, px, py) : insideDoor(w - firstDoor, px, py);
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
   * Adds to a sum, for each wall edge nearer a point than a distance, the direction, of length one,
   * from the edge's nearest point to the point (levels review of the W9b gate, R4-B1).
   */
  void addAway(double px, double py, double within, double[] sum) {
    for (int i = 0; i < edgeCount; i++) {
      if (off[i]) {
        continue;
      }
      double ex = bx[i] - ax[i];
      double ey = by[i] - ay[i];
      double lengthSquared = ex * ex + ey * ey;
      double u = lengthSquared == 0 ? 0 : ((px - ax[i]) * ex + (py - ay[i]) * ey) / lengthSquared;
      u = StrictMath.max(0, StrictMath.min(1, u));
      double dx = px - (ax[i] + ex * u);
      double dy = py - (ay[i] + ey * u);
      double distance = StrictMath.sqrt(dx * dx + dy * dy);
      if (distance > 0 && distance < within) {
        sum[0] += dx / distance;
        sum[1] += dy / distance;
      }
    }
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
