package net.force2dev.fysix2.clientcore.internal;

import java.util.ArrayList;
import java.util.List;
import java.util.function.DoubleUnaryOperator;
import net.force2dev.fysix2.clientcore.api.DrawList;
import net.force2dev.fysix2.clientcore.api.Palette;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.format.api.WallDef;
import net.force2dev.fysix2.sim.api.WorldView;
import net.force2dev.fysix2.sim.api.WornWall;

/**
 * Walls that wear, as they stand (FX_R07.07, docs/adr/0116): drawn by their edges in play, the
 * outline of what is left, with a faint grain of one dot to a piece so that a wall that wears can
 * be told from rock. What bounces off the walls in the picture, the particles and the dust, and
 * what the camera keeps clear of, meet only the pieces left.
 */
final class WornMarks {

  /** How strongly the grain is drawn. */
  private static final float GRAIN = 0.3f;

  /** The least gap between the grain's dots, in pixels at the reference height. */
  private static final double GRAIN_GAP = 5;

  private WornMarks() {}

  /**
   * Which of the world's walls wear, by their place among its walls.
   *
   * @return one flag for each wall of the world
   */
  static boolean[] wornAt(WorldView view) {
    boolean[] at = new boolean[view.walls().size()];
    for (WornWall wall : view.wornWalls()) {
      at[wall.wall()] = true;
    }
    return at;
  }

  /**
   * The world's walls as they stand: each wall that wears as its pieces left. The world's own list
   * on a level without a wall that wears.
   */
  static List<WallDef> standing(WorldView view) {
    List<WornWall> worn = view.wornWalls();
    if (worn.isEmpty()) {
      return view.walls();
    }
    boolean[] at = wornAt(view);
    List<WallDef> all = new ArrayList<>();
    for (int w = 0; w < view.walls().size(); w++) {
      if (!at[w]) {
        all.add(view.walls().get(w));
      }
    }
    for (WornWall wall : worn) {
      all.addAll(wall.pieces());
    }
    return all;
  }

  /**
   * Draws the edges in play of every wall that wears, each as a line of its own.
   *
   * @param toX the picture's x of a world x
   * @param toY the picture's y of a world y
   */
  static void addEdges(
      WorldView view,
      DoubleUnaryOperator toX,
      DoubleUnaryOperator toY,
      float strength,
      DrawList out) {
    for (WornWall wall : view.wornWalls()) {
      // Red for a wall that hurts more than the standard, as any wall (FX_R07.06).
      Palette colour =
          view.walls().get(wall.wall()).material().damage() > 1 ? Palette.RED : Palette.SOLID;
      List<Point> edges = wall.edges();
      for (int i = 0; i + 1 < edges.size(); i += 2) {
        Point a = edges.get(i);
        Point b = edges.get(i + 1);
        out.add(
            new DrawList.Polyline(
                new float[] {
                  (float) toX.applyAsDouble(a.x()),
                  (float) toY.applyAsDouble(a.y()),
                  (float) toX.applyAsDouble(b.x()),
                  (float) toY.applyAsDouble(b.y())
                },
                false,
                colour,
                strength));
      }
    }
  }

  /**
   * Draws the walls that wear in the world's picture: their edges in play and, where their pieces
   * lie far enough apart on the screen, a dot in each piece left.
   */
  static void add(
      WorldView view,
      CameraState camera,
      int screenWidth,
      int screenHeight,
      double scale,
      DrawList out) {
    addEdges(
        view, x -> camera.screenX(x, screenWidth), y -> camera.screenY(y, screenHeight), 1f, out);
    for (WornWall wall : view.wornWalls()) {
      for (WallDef piece : wall.pieces()) {
        List<Point> points = piece.points();
        double cx = 0;
        double cy = 0;
        double minX = Double.POSITIVE_INFINITY;
        double maxX = Double.NEGATIVE_INFINITY;
        for (Point p : points) {
          cx += p.x();
          cy += p.y();
          minX = Math.min(minX, p.x());
          maxX = Math.max(maxX, p.x());
        }
        if ((maxX - minX) * camera.zoom() < GRAIN_GAP * scale) {
          // Too small on the screen for a grain to be seen as one: the edges are enough.
          continue;
        }
        float x = camera.screenX(cx / points.size(), screenWidth);
        float y = camera.screenY(cy / points.size(), screenHeight);
        if (x < 0 || y < 0 || x > screenWidth || y > screenHeight) {
          continue;
        }
        out.add(new DrawList.Dot(x, y, (float) Math.max(1, scale), Palette.SOLID, GRAIN));
      }
    }
  }
}
