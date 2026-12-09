package net.force2dev.fysix2.clientcore.internal;

import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.clientcore.api.HudBlock;
import net.force2dev.fysix2.clientcore.api.ScreenLayout;
import net.force2dev.fysix2.clientcore.api.TextMetrics;
import net.force2dev.fysix2.format.api.BaseDef;
import net.force2dev.fysix2.sim.api.FlagStatus;
import net.force2dev.fysix2.sim.api.FreeBodyState;
import net.force2dev.fysix2.sim.api.ShipState;
import net.force2dev.fysix2.sim.api.WorldView;
import net.force2dev.fysix2.sim.api.ZoneStatus;

/**
 * Keeps what the shared camera frames clear of the interface (docs/adr/0089, the W8 image review's
 * D1). The safe area is the pane less the rectangles the players' displays and the radar take, as
 * the layout that places them gives them. The shared view is widened, never narrowed, until the
 * seats' ships, and in a team mode the flags, the ball, the crystals and the middles of the bases
 * and zones in the picture, lie in the safe area. When that is not enough, the picture is raised by
 * up to the radar's height, so that what lies along the bottom comes up over the radar; where the
 * camera is stopped at the world's bottom edge, the edge rises with it. When no view up to the
 * largest clears everything, the one that leaves the fewest seats' ships under the interface is
 * taken, and of those the one that leaves the fewest of the mode's objects; the radar fades over
 * what is left under it, as it does over a ship.
 */
final class SharedFrame {

  /** How much larger each view tried is than the one before. */
  private static final double STEP = 1.02;

  /** The fewest pixels a team mode's object is drawn across, at the reference height. */
  private static final double SMALLEST_OBJECT = 4;

  /** How many times its drawn radius an object keeps clear: a flag's pennant reaches out. */
  private static final double OBJECT_ROOM = 2;

  /** How many times its drawn radius a carried flag keeps clear round its carrier. */
  private static final double CARRIED_ROOM = 4;

  /**
   * A shared view: how much it shows, and how far the picture is raised in the pane, so that what
   * lies below the middle comes up over the radar; stopped at the world's bottom edge, that edge
   * stands as high.
   *
   * @param half the distance from the middle of the pane to its top, in e
   * @param lift how far the picture is raised, as a share of the pane's height
   */
  record View(double half, double lift) {}

  private SharedFrame() {}

  /**
   * Where the interface covers a pane: each display's rectangle, as wide as a display's block or
   * its widest line if that is wider, and as high as its lines; and the radar's square.
   *
   * @param hud the pane's displays
   * @param width width of the pane in pixels
   * @param height height of the pane in pixels
   * @param textScale the player's text size (FX_R16.15)
   * @return each rectangle's left, bottom, right and top, in pixels from the bottom left corner
   */
  static List<float[]> covered(List<HudBlock> hud, int width, int height, double textScale) {
    ScreenLayout.Hud layout = new ScreenLayout.Hud(width, height, textScale);
    List<float[]> covered = new ArrayList<>();
    for (HudBlock block : hud) {
      double widest = ScreenLayout.Hud.BLOCK_WIDTH;
      for (String line : block.lines()) {
        widest = Math.max(widest, TextMetrics.width(line));
      }
      float left = layout.left(block.corner());
      float top = layout.top(block.corner(), block.lines().size());
      covered.add(
          new float[] {
            left,
            top - block.lines().size() * layout.lineHeight(),
            (float) (left + widest * layout.scale()),
            top
          });
    }
    double[] radar = Radar.square(width, height);
    covered.add(
        new float[] {(float) radar[0], (float) radar[1], (float) radar[2], (float) radar[3]});
    return covered;
  }

  /**
   * Where the shared camera looks: at a place, showing a given height of the world, with the
   * picture raised by the lift, and stopped at the world's edges, its bottom edge as high in the
   * pane as the lift.
   *
   * @param x where the camera would look
   * @param y where the camera would look
   * @param half the distance from the middle of the pane to its top, in e
   * @param lift how far the picture is raised, as a share of the pane's height
   * @param view the world, for its size
   * @param width width of the pane in pixels
   * @param height height of the pane in pixels
   * @return where the camera looks
   */
  static CameraState place(
      double x, double y, double half, double lift, WorldView view, int width, int height) {
    double zoom = height / 2.0 / half;
    // The world as if it went on below its bottom edge as far as the lift, and the camera that far
    // lower: stopped at the edges of that.
    double below = lift * height / zoom;
    CameraState lifted =
        Camera.withinWorld(
            new CameraState(x, y, zoom), width, height, view.width(), view.height() + below);
    return new CameraState(lifted.x(), lifted.y() - below, zoom);
  }

  /**
   * How much the shared camera must show for what it frames to lie clear of the interface.
   *
   * @param view the world
   * @param seats how many slots are seats, whose ships the camera frames
   * @param x where the camera would look
   * @param y where the camera would look
   * @param half how much the ships ask the camera to show: the distance from the middle of the pane
   *     to its top, in e
   * @param most the most it may show
   * @param width width of the pane in pixels
   * @param height height of the pane in pixels
   * @param covered where the interface covers the pane, as {@link #covered} gives it
   * @return of the views from {@code half} up to {@code most}, each unlifted and lifted, the one
   *     that leaves the fewest seats' ships under the interface or out of the picture, then the
   *     fewest of the mode's objects under it; of those the smallest, unlifted before lifted
   */
  static View clear(
      WorldView view,
      int seats,
      double x,
      double y,
      double half,
      double most,
      int width,
      int height,
      List<float[]> covered) {
    double[] radar = Radar.square(width, height);
    // Lifted, the bottom edge stands at the radar's top, with room for a small ship's ring on it.
    double ring = (SceneBuilder.RING_RADIUS + SceneBuilder.RING_ARROW) * Camera.screenScale(height);
    double full = (radar[3] + ring) / height;
    double[] lifts = {0, full / 2, full};
    View best = new View(half, 0);
    long fewest = Long.MAX_VALUE;
    for (double tried = half; ; tried = Math.min(most, tried * STEP)) {
      for (double lift : lifts) {
        long under =
            under(
                view, seats, place(x, y, tried, lift, view, width, height), width, height, covered);
        if (under < fewest) {
          best = new View(tried, lift);
          fewest = under;
          if (under == 0) {
            return best;
          }
        }
      }
      if (tried >= most) {
        return best;
      }
    }
  }

  /** How many ships a seat's ship counts for against the mode's objects. */
  private static final long SHIP = 1_000;

  /**
   * What lies under the interface in a view: each seat's ship under it or out of the picture
   * counted as {@link #SHIP}, and each of a team mode's objects in the picture and under it as 1.
   */
  private static long under(
      WorldView view, int seats, CameraState camera, int width, int height, List<float[]> covered) {
    double scale = Camera.screenScale(height);
    long under = 0;
    // A small ship is a ring with its arrow (FX_R08.10); a seat's ship must be in the picture.
    double ring = (SceneBuilder.RING_RADIUS + SceneBuilder.RING_ARROW) * scale;
    for (int slot = 0; slot < Math.min(seats, view.shipCount()); slot++) {
      if (view.status(slot).destroyed()) {
        continue;
      }
      ShipState ship = view.ship(slot);
      float sx = camera.screenX(ship.x(), width);
      float sy = camera.screenY(ship.y(), height);
      if (sx < 0
          || sx > width
          || sy < 0
          || sy > height
          || !clear(sx, sy, Math.max(ring, 2 * ship.radius() * camera.zoom()), covered)) {
        under += SHIP;
      }
    }
    for (float[] object : objects(view, camera, width, height)) {
      if (object[0] + object[2] >= 0
          && object[0] - object[2] <= width
          && object[1] + object[2] >= 0
          && object[1] - object[2] <= height
          && !clear(object[0], object[1], object[2], covered)) {
        under++;
      }
    }
    return under;
  }

  /**
   * A team mode's objects in a pane, as the shared camera keeps them clear: each flag, the ball and
   * each crystal in play, by twice its drawn size, for a flag's pennant reaches out; a carried flag
   * round its carrier; and the middle of each base and zone, which may be wider than the room
   * between the displays. None in any other match.
   *
   * @param view the world
   * @param camera where the pane's camera looks
   * @param width width of the pane in pixels
   * @param height height of the pane in pixels
   * @return each object's x and y in the pane's pixels and the radius round it to keep clear
   */
  static List<float[]> objects(WorldView view, CameraState camera, int width, int height) {
    List<float[]> objects = new ArrayList<>();
    if (!view.teams().on()) {
      return objects;
    }
    double smallest = SMALLEST_OBJECT * Camera.screenScale(height);
    for (int i = 0; i < view.freeBodyCount(); i++) {
      FreeBodyState object = view.freeBody(i);
      if (object.kind() == FreeBodyState.Kind.FLAG
          || object.kind() == FreeBodyState.Kind.BALL
          || object.kind() == FreeBodyState.Kind.CRYSTAL) {
        objects.add(
            object(
                object.x(),
                object.y(),
                OBJECT_ROOM * Math.max(smallest, object.radius() * camera.zoom()),
                camera,
                width,
                height));
      }
    }
    for (FlagStatus flag : view.teams().flags()) {
      if (flag.carrier() >= 0) {
        ShipState carrier = view.ship(flag.carrier());
        objects.add(
            object(
                carrier.x(),
                carrier.y(),
                CARRIED_ROOM * Math.max(smallest, carrier.radius() * camera.zoom()),
                camera,
                width,
                height));
      }
    }
    for (BaseDef base : view.bases()) {
      objects.add(object(base.x(), base.y(), smallest, camera, width, height));
    }
    for (ZoneStatus zone : view.teams().zones()) {
      objects.add(object(zone.x(), zone.y(), smallest, camera, width, height));
    }
    return objects;
  }

  private static float[] object(
      double x, double y, double radius, CameraState camera, int width, int height) {
    return new float[] {camera.screenX(x, width), camera.screenY(y, height), (float) radius};
  }

  /** Tells whether a circle in the pane lies clear of every rectangle the interface covers. */
  private static boolean clear(float sx, float sy, double radius, List<float[]> covered) {
    for (float[] box : covered) {
      if (sx + radius > box[0]
          && sx - radius < box[2]
          && sy + radius > box[1]
          && sy - radius < box[3]) {
        return false;
      }
    }
    return true;
  }
}
