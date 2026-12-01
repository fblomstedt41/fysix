package net.force2dev.fysix2.clientcore.internal;

import java.util.List;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.format.api.WallDef;
import net.force2dev.fysix2.sim.api.BodyState;
import net.force2dev.fysix2.sim.api.ShipState;
import net.force2dev.fysix2.sim.api.WorldView;

/**
 * Chooses how much of the world to show, so that what the player needs for the next decision is in
 * view (FX_R08.02): the walls nearest the ship in a narrow passage, more in open space and at
 * speed, and the whole of a large body the ship is close to.
 *
 * <p>The ship is always in the middle of the screen (FX_R08.18), so each thing to show asks for a
 * distance from the middle to the edge. The largest wins. The zoom then moves toward it smoothly
 * and without overshoot, faster out than in (FX_R08.08). Whether a body counts is decided with
 * different limits for starting and stopping, so that the zoom does not swing back and forth when
 * the ship lies on a limit (FX_R08.09).
 */
public final class AutoZoom {

  /** A body counts when the ship is within this many of its radii from its surface (FX_R08.03). */
  private static final double NEAR_RADII = 3.0;

  /** It stops counting a quarter farther out, and when its pull is a fifth below the threshold. */
  private static final double LEAVE_FARTHER = 1.25;

  private static final double LEAVE_WEAKER = 0.8;

  /** Room left around what must be seen. */
  private static final double MARGIN = 1.15;

  /** The view grows by this much for every unit of free space to the nearest wall. */
  private static final double WALL_VIEW = 1.5;

  /** After this many time constants a change is done to within one percent. */
  private static final double DONE = Math.log(100);

  private boolean[] counted = new boolean[0];
  private double view = Double.NaN;

  /** Creates a zoom that starts at whatever the first situation asks for. */
  public AutoZoom() {}

  /**
   * Moves the zoom toward what the present situation asks for.
   *
   * @param world the world
   * @param ship the ship to keep in the middle
   * @param tuning the client's tuning values
   * @param aspect the screen's width divided by its height
   * @param seconds the time since the previous call
   * @return the distance, in world units, from the middle of the screen to its top edge
   */
  public double update(
      WorldView world, ShipState ship, ClientTuning tuning, double aspect, double seconds) {
    return update(world, ship, tuning, aspect, seconds, 1.0);
  }

  /**
   * Moves the zoom toward what the present situation asks for, at a share of the usual pace: half
   * while the player fires (FX_R08.16).
   *
   * @param world the world
   * @param ship the ship to keep in the middle
   * @param tuning the client's tuning values
   * @param aspect the screen's width divided by its height
   * @param seconds the time since the previous call
   * @param pace the share of the usual change to make, 0 to 1
   * @return the distance, in world units, from the middle of the screen to its top edge
   */
  public double update(
      WorldView world,
      ShipState ship,
      ClientTuning tuning,
      double aspect,
      double seconds,
      double pace) {
    double wanted = wanted(world, ship, tuning, aspect);
    view = Double.isNaN(view) ? wanted : approach(view, wanted, seconds, tuning, pace);
    return view;
  }

  /**
   * Moves a view toward the one wanted, without overshoot: a zoom out is done in the zoom-out time
   * and a zoom in in the zoom-in time (FX_R08.08), at a share of that pace (FX_R08.16). Each
   * player's camera and the shared camera move this way.
   *
   * @param view the view now
   * @param wanted the view wanted
   * @param seconds the time since the previous frame
   * @param tuning the client's tuning values
   * @param pace the share of the usual change to make, 0 to 1
   * @return the new view
   */
  static double approach(
      double view, double wanted, double seconds, ClientTuning tuning, double pace) {
    // A larger view is a zoom out. The approach is exponential, so it never overshoots.
    double time = wanted > view ? tuning.cameraZoomOutTime() : tuning.cameraZoomInTime();
    double keep = time > 0 ? Math.exp(-seconds * DONE / time) : 0;
    double next = wanted + (view - wanted) * keep;
    return view + (next - view) * pace;
  }

  /**
   * What the present situation asks for, before smoothing.
   *
   * @param world the world
   * @param ship the ship
   * @param tuning the client's tuning values
   * @param aspect the screen's width divided by its height
   * @return the distance from the middle of the screen to its top edge, in world units
   */
  public double wanted(WorldView world, ShipState ship, ClientTuning tuning, double aspect) {
    if (counted.length != world.bodyCount()) {
      counted = new boolean[world.bodyCount()];
    }
    // Walls: close to a wall the view is the closest one; with free space around it opens up
    // (FX_R08.05).
    double free = distanceToNearestWall(world.walls(), ship.x(), ship.y(), tuning.cameraOpenView());
    double need =
        Math.max(tuning.cameraBaseView(), Math.min(tuning.cameraOpenView(), free * WALL_VIEW));
    // Speed: the faster, the more is shown (FX_R08.06). The distance travelled in a set time is
    // added to the view, so that every bit of speed shows, not only speeds beyond what the view
    // already holds.
    need += ship.speed() * tuning.cameraSpeedSeconds();
    // Large bodies close by: the whole body and the ship (FX_R08.03).
    for (int b = 0; b < world.bodyCount(); b++) {
      BodyState body = world.body(b);
      double dx = Math.abs(body.x() - ship.x());
      double dy = Math.abs(body.y() - ship.y());
      double toSurface = Math.hypot(dx, dy) - body.radius();
      double pull = world.pullFrom(b, ship.x(), ship.y());
      double near = NEAR_RADII * body.radius();
      if (counted[b]) {
        counted[b] =
            toSurface < near * LEAVE_FARTHER
                || pull > tuning.cameraGravityThreshold() * LEAVE_WEAKER;
      } else {
        counted[b] = toSurface < near || pull > tuning.cameraGravityThreshold();
      }
      if (counted[b]) {
        need = Math.max(need, dy + body.radius());
        need = Math.max(need, (dx + body.radius()) / aspect);
      }
    }
    return Math.min(tuning.cameraMaxView(), need * MARGIN);
  }

  /** The distance from a point to the nearest wall edge, or {@code beyond} when none is nearer. */
  static double distanceToNearestWall(List<WallDef> walls, double x, double y, double beyond) {
    double nearest = beyond;
    for (WallDef wall : walls) {
      List<Point> points = wall.points();
      for (int i = 0; i < points.size(); i++) {
        Point a = points.get(i);
        Point b = points.get((i + 1) % points.size());
        double ex = b.x() - a.x();
        double ey = b.y() - a.y();
        double lengthSquared = ex * ex + ey * ey;
        double u = lengthSquared == 0 ? 0 : ((x - a.x()) * ex + (y - a.y()) * ey) / lengthSquared;
        u = Math.max(0, Math.min(1, u));
        nearest = Math.min(nearest, Math.hypot(x - (a.x() + ex * u), y - (a.y() + ey * u)));
      }
    }
    return nearest;
  }
}
