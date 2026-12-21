package net.force2dev.fysix2.ai.internal;

import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.format.api.BotsDef;
import net.force2dev.fysix2.sim.api.BodyState;
import net.force2dev.fysix2.sim.api.ShipState;
import net.force2dev.fysix2.sim.api.SimConstants;
import net.force2dev.fysix2.sim.api.Vec2;
import net.force2dev.fysix2.sim.api.WorldView;

/**
 * The curved aim (FX_R12.05, docs/adr/0119): when a body stands in the way of the shot the aim by
 * the path gives, it searches the headings either side of the straight line to the target for one
 * whose shot gravity bends round the body onto the target. The search follows at most {@code
 * curveHeadings + 2 × curveNarrow} shots' paths, besides the shot it checks and the target's path,
 * whatever the field holds.
 */
final class CurvedAim {

  private CurvedAim() {}

  /**
   * What the aim came to.
   *
   * @param heading the heading to fire along: the aim by the path when nothing stands in its way,
   *     the heading found when a search found one, and NaN when a search found none
   * @param searched whether it searched
   * @param paths how many paths it followed
   */
  record Result(double heading, boolean searched, int paths) {

    /** Tells whether it searched and found a shot to fire. */
    boolean found() {
      return searched && !Double.isNaN(heading);
    }
  }

  /**
   * The curved aim at a target.
   *
   * @param view the world
   * @param values how every bot flies, with the search's values
   * @param ship the bot's ship
   * @param other the target
   * @param muzzleSpeed the speed a shot leaves the gun at
   * @param shotLife how long a shot lives
   * @param pathAim the aim by the path
   * @param stepsApart how many steps apart the points of a path lie
   * @return the heading, and whether it searched
   */
  static Result aim(
      WorldView view,
      BotsDef.Behaviour values,
      ShipState ship,
      ShipState other,
      double muzzleSpeed,
      double shotLife,
      double pathAim,
      int stepsApart) {
    int points =
        StrictMath.max(
            2, (int) StrictMath.ceil(shotLife / (stepsApart * SimConstants.TICK_SECONDS)));
    List<Vec2> targetPath = targetPath(view, other, shotLife, points);
    Shot first = shot(view, ship, muzzleSpeed, shotLife, points, pathAim, targetPath);
    int paths = 2;
    if (first.miss() <= values.curveMiss()
        || (!first.endsOnBody() && !lineCrossesBody(view, ship, other))) {
      return new Result(pathAim, false, paths);
    }
    double base = StrictMath.atan2(other.y() - ship.y(), other.x() - ship.x());
    int headings = (int) values.curveHeadings();
    double spacing = 2 * values.curveSpan() / (headings - 1);
    double best = Double.NaN;
    double bestMiss = Double.POSITIVE_INFINITY;
    for (int i = 0; i < headings; i++) {
      double heading = base - values.curveSpan() + i * spacing;
      double miss = shot(view, ship, muzzleSpeed, shotLife, points, heading, targetPath).miss();
      paths++;
      if (miss < bestMiss) {
        bestMiss = miss;
        best = heading;
      }
    }
    double step = spacing;
    for (int round = 0; round < (int) values.curveNarrow(); round++) {
      step /= 2;
      double around = best;
      for (double heading : new double[] {around - step, around + step}) {
        double miss = shot(view, ship, muzzleSpeed, shotLife, points, heading, targetPath).miss();
        paths++;
        if (miss < bestMiss) {
          bestMiss = miss;
          best = heading;
        }
      }
    }
    return new Result(bestMiss <= values.curveMiss() ? best : Double.NaN, true, paths);
  }

  /** How near a shot's path comes to the target's, and whether it ends on a body. */
  private record Shot(double miss, boolean endsOnBody) {}

  /** Follows a shot fired along a heading, and measures how near it passes the target. */
  private static Shot shot(
      WorldView view,
      ShipState ship,
      double muzzleSpeed,
      double shotLife,
      int points,
      double heading,
      List<Vec2> targetPath) {
    var path =
        view.predictPath(
            ship.x(),
            ship.y(),
            ship.velocityX() + muzzleSpeed * StrictMath.cos(heading),
            ship.velocityY() + muzzleSpeed * StrictMath.sin(heading),
            shotLife,
            points);
    return new Shot(miss(path.points(), targetPath), !path.endsOn().isEmpty());
  }

  /**
   * The target's path: predicted as it coasts, or for a landed one, along its velocity as it rides
   * its body, as the aim by the path takes it.
   */
  private static List<Vec2> targetPath(
      WorldView view, ShipState other, double horizon, int points) {
    if (!other.landed()) {
      return view.predictPath(
              other.x(), other.y(), other.velocityX(), other.velocityY(), horizon, points)
          .points();
    }
    List<Vec2> path = new ArrayList<>();
    double step = horizon / points;
    for (int k = 1; k <= points; k++) {
      path.add(
          new Vec2(
              other.x() + other.velocityX() * step * k, other.y() + other.velocityY() * step * k));
    }
    return path;
  }

  /**
   * How near the two paths come at the same moments, between their points as well as at them; as
   * far as the shorter goes, so that a shot that ends on a body before it reaches the target
   * misses.
   */
  private static double miss(List<Vec2> shotPath, List<Vec2> targetPath) {
    int n = StrictMath.min(shotPath.size(), targetPath.size());
    double best = Double.POSITIVE_INFINITY;
    for (int k = 0; k + 1 < n; k++) {
      Vec2 s0 = shotPath.get(k);
      Vec2 s1 = shotPath.get(k + 1);
      Vec2 t0 = targetPath.get(k);
      Vec2 t1 = targetPath.get(k + 1);
      double d0x = t0.x() - s0.x();
      double d0y = t0.y() - s0.y();
      double ddx = (t1.x() - s1.x()) - d0x;
      double ddy = (t1.y() - s1.y()) - d0y;
      double dd = ddx * ddx + ddy * ddy;
      double u = dd > 0 ? StrictMath.max(0, StrictMath.min(1, -(d0x * ddx + d0y * ddy) / dd)) : 0;
      double mx = d0x + ddx * u;
      double my = d0y + ddy * u;
      best = StrictMath.min(best, mx * mx + my * my);
    }
    return StrictMath.sqrt(best);
  }

  /** Tells whether the straight line from the ship to the target passes through a body. */
  private static boolean lineCrossesBody(WorldView view, ShipState ship, ShipState other) {
    double dx = other.x() - ship.x();
    double dy = other.y() - ship.y();
    double length2 = dx * dx + dy * dy;
    for (int b = 0; b < view.bodyCount(); b++) {
      BodyState body = view.body(b);
      double u =
          length2 > 0
              ? StrictMath.max(
                  0,
                  StrictMath.min(
                      1, ((body.x() - ship.x()) * dx + (body.y() - ship.y()) * dy) / length2))
              : 0;
      double cx = ship.x() + dx * u - body.x();
      double cy = ship.y() + dy * u - body.y();
      if (cx * cx + cy * cy < body.radius() * body.radius()) {
        return true;
      }
    }
    return false;
  }
}
