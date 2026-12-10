package net.force2dev.fysix2.clientcore.internal;

import net.force2dev.fysix2.clientcore.api.DrawList;
import net.force2dev.fysix2.clientcore.api.Palette;
import net.force2dev.fysix2.sim.api.BodyState;
import net.force2dev.fysix2.sim.api.Vec2;
import net.force2dev.fysix2.sim.api.WaveState;
import net.force2dev.fysix2.sim.api.WorldView;

/**
 * The background grid that shows gravity (FX_R14.10): faint lines of the solid colour, square in
 * the world, each point of them moved toward the bodies in proportion to the pull there, and
 * rippled outward where the front of a pressure wave passes. Drawn behind the bodies and over the
 * stars; the player can turn it off in the settings.
 *
 * <p>A point is moved by the pull times {@code grid.bend}, but never more than most of its way to
 * the nearest body's middle, so the lines bunch toward a body without crossing it. Since the pull
 * grows toward a body, nearer points move further and the lines never cross each other.
 */
public final class BendingGrid {

  /** A point is moved at most this share of its way to the nearest body's middle. */
  static final double MOST_TOWARD = 0.8;

  /** A wave's ripple is this many of its front's widths wide on each side of the front. */
  private static final double RIPPLE_WIDTHS = 2;

  /** Each line is drawn as straight pieces this many to a square of the grid. */
  private static final int PIECES = 3;

  private BendingGrid() {}

  /**
   * How far the grid's point at a place is moved: toward the bodies by the pull, and outward from
   * each wave whose front is near. The game moves the grid's points through {@link #add}, which
   * reads the world once for all of them; this one point at a time is the tests' specification of
   * the bend.
   *
   * @param view the world
   * @param x x of the point
   * @param y y of the point
   * @param tuning the client's values
   * @param calm true with fewer flashes, which keeps only {@code flash.calm} of the ripple
   * @return the move to the right and upward, in e
   */
  public static double[] displacement(
      WorldView view, double x, double y, ClientTuning tuning, boolean calm) {
    return new Field(view, tuning, calm).at(x, y);
  }

  /** What moves the grid in a frame, read from the world once: the bodies and the waves. */
  private static final class Field {
    private final WorldView view;
    private final double bend;
    private final double[] bodies;
    private final double[] waves;

    Field(WorldView view, ClientTuning tuning, boolean calm) {
      this.view = view;
      this.bend = tuning.gridBend();
      bodies = new double[view.bodyCount() * 2];
      for (int b = 0; b < view.bodyCount(); b++) {
        BodyState body = view.body(b);
        bodies[b * 2] = body.x();
        bodies[b * 2 + 1] = body.y();
      }
      double ripple = tuning.gridRipple() * (calm ? tuning.flashCalm() : 1);
      double[] found = new double[view.waveCount() * 5];
      int n = 0;
      for (int w = 0; w < view.waveCount(); w++) {
        WaveState wave = view.wave(w);
        double left = 1 - wave.radius() / wave.reach();
        if (left <= 0) {
          continue;
        }
        found[n * 5] = wave.x();
        found[n * 5 + 1] = wave.y();
        found[n * 5 + 2] = wave.radius();
        found[n * 5 + 3] = wave.frontWidth() * RIPPLE_WIDTHS;
        found[n * 5 + 4] = ripple * left;
        n++;
      }
      waves = java.util.Arrays.copyOf(found, n * 5);
    }

    double[] at(double x, double y) {
      Vec2 g = view.gravityAt(x, y);
      double dx = g.x() * bend;
      double dy = g.y() * bend;
      double nearest = Double.MAX_VALUE;
      for (int b = 0; b < bodies.length; b += 2) {
        double bx = x - bodies[b];
        double by = y - bodies[b + 1];
        nearest = Math.min(nearest, bx * bx + by * by);
      }
      nearest = Math.sqrt(nearest);
      double length = Math.sqrt(dx * dx + dy * dy);
      double most = nearest * MOST_TOWARD;
      if (length > most) {
        dx *= most / length;
        dy *= most / length;
      }
      for (int w = 0; w < waves.length; w += 5) {
        double ox = x - waves[w];
        double oy = y - waves[w + 1];
        double distance = Math.sqrt(ox * ox + oy * oy);
        double off = (distance - waves[w + 2]) / waves[w + 3];
        if (distance <= 0 || Math.abs(off) >= 1) {
          continue;
        }
        double bump = (1 - off * off) * (1 - off * off) * waves[w + 4];
        dx += ox / distance * bump;
        dy += oy / distance * bump;
      }
      return new double[] {dx, dy};
    }
  }

  /**
   * The side of a square of the grid in the world: a power of two in e, so that on the screen it is
   * from once to twice {@code grid.spacing} pixels at the reference height.
   *
   * @param camera where the camera looks
   * @param scale the screen's size against the reference screen
   * @param tuning the client's values
   * @return e
   */
  static double spacing(CameraState camera, double scale, ClientTuning tuning) {
    double wanted = tuning.gridSpacing() * scale / camera.zoom();
    return Math.pow(2, Math.ceil(Math.log(wanted) / Math.log(2)));
  }

  /**
   * Adds the grid's lines that the pane shows.
   *
   * @param view the world
   * @param camera where the camera looks
   * @param screenWidth width of the pane in pixels
   * @param screenHeight height of the pane in pixels
   * @param scale the screen's size against the reference screen
   * @param tuning the client's values
   * @param calm true with fewer flashes
   * @param out receives the lines
   */
  static void add(
      WorldView view,
      CameraState camera,
      int screenWidth,
      int screenHeight,
      double scale,
      ClientTuning tuning,
      boolean calm,
      DrawList out) {
    if (!(camera.zoom() > 0) || Double.isInfinite(camera.zoom()) || !(tuning.gridSpacing() > 0)) {
      return;
    }
    double side = spacing(camera, scale, tuning);
    Field field = new Field(view, tuning, calm);
    float strength = (float) tuning.gridStrength();
    double halfWidth = screenWidth / 2.0 / camera.zoom() + side;
    double halfHeight = screenHeight / 2.0 / camera.zoom() + side;
    long firstColumn = (long) Math.floor((camera.x() - halfWidth) / side);
    long lastColumn = (long) Math.ceil((camera.x() + halfWidth) / side);
    long firstRow = (long) Math.floor((camera.y() - halfHeight) / side);
    long lastRow = (long) Math.ceil((camera.y() + halfHeight) / side);
    int columns = (int) (lastColumn - firstColumn + 1);
    int rows = (int) (lastRow - firstRow + 1);
    double step = side / PIECES;
    int along = (rows - 1) * PIECES + 1;
    int across = (columns - 1) * PIECES + 1;
    // Each point is moved once, and the lines across and up share the points where they meet.
    float[][] sx = new float[along][across];
    float[][] sy = new float[along][across];
    for (int r = 0; r < along; r++) {
      double y = firstRow * side + r * step;
      for (int c = 0; c < across; c++) {
        boolean onLine = r % PIECES == 0 || c % PIECES == 0;
        if (!onLine) {
          continue;
        }
        double x = firstColumn * side + c * step;
        double[] moved = field.at(x, y);
        sx[r][c] = camera.screenX(x + moved[0], screenWidth);
        sy[r][c] = camera.screenY(y + moved[1], screenHeight);
      }
    }
    for (int c = 0; c < across; c += PIECES) {
      float[] xy = new float[along * 2];
      for (int r = 0; r < along; r++) {
        xy[r * 2] = sx[r][c];
        xy[r * 2 + 1] = sy[r][c];
      }
      out.add(new DrawList.Polyline(xy, false, Palette.SOLID, strength));
    }
    for (int r = 0; r < along; r += PIECES) {
      float[] xy = new float[across * 2];
      for (int c = 0; c < across; c++) {
        xy[c * 2] = sx[r][c];
        xy[c * 2 + 1] = sy[r][c];
      }
      out.add(new DrawList.Polyline(xy, false, Palette.SOLID, strength));
    }
  }
}
