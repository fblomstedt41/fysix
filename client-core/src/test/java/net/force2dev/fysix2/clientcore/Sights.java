package net.force2dev.fysix2.clientcore;

import java.util.List;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.format.api.WallDef;
import net.force2dev.fysix2.format.api.WeaponDef;
import net.force2dev.fysix2.sim.api.TurretState;
import net.force2dev.fysix2.sim.api.WorldView;

/**
 * What a scripted pilot works out about walls and turrets, from the world as it is: whether a
 * straight way is open, where the turrets that stand can fire, a way to a place that keeps out of
 * their fire, and a stand from which a turret can be fired at without its seeing the ship.
 */
final class Sights {

  /** How far apart the places looked at along a way lie, in e. */
  private static final double STEP = 40;

  private Sights() {}

  /** Tells whether the straight way between two places crosses no wall. */
  static boolean open(WorldView view, double ax, double ay, double bx, double by) {
    for (WallDef wall : view.walls()) {
      List<Point> points = wall.points();
      for (int a = 0, b = points.size() - 1; a < points.size(); b = a++) {
        Point p = points.get(a);
        Point q = points.get(b);
        double d1 = side(p, q, ax, ay);
        double d2 = side(p, q, bx, by);
        double d3 = side(ax, ay, bx, by, p.x(), p.y());
        double d4 = side(ax, ay, bx, by, q.x(), q.y());
        if (d1 * d2 < 0 && d3 * d4 < 0) {
          return false;
        }
      }
    }
    return true;
  }

  private static double side(Point p, Point q, double x, double y) {
    return side(p.x(), p.y(), q.x(), q.y(), x, y);
  }

  private static double side(double ax, double ay, double bx, double by, double x, double y) {
    return (bx - ax) * (y - ay) - (by - ay) * (x - ax);
  }

  /** Tells whether a place lies inside a wall. */
  static boolean inWall(WorldView view, double x, double y) {
    for (WallDef wall : view.walls()) {
      boolean inside = false;
      List<Point> points = wall.points();
      for (int a = 0, b = points.size() - 1; a < points.size(); b = a++) {
        Point p = points.get(a);
        Point q = points.get(b);
        if ((p.y() > y) != (q.y() > y)
            && x < (q.x() - p.x()) * (y - p.y()) / (q.y() - p.y()) + p.x()) {
          inside = !inside;
        }
      }
      if (inside) {
        return true;
      }
    }
    return false;
  }

  /**
   * Tells whether a turret that stands can fire at a place: within its shot's reach and its field
   * of view, with some to spare, and no wall between.
   *
   * @param weapon the turrets' weapon, for the reach of its shot
   */
  static boolean covered(WorldView view, WeaponDef weapon, double x, double y) {
    for (int t = 0; t < view.turretCount(); t++) {
      TurretState turret = view.turret(t);
      if (turret.destroyed()) {
        continue;
      }
      double far = Math.hypot(x - turret.x(), y - turret.y());
      double off =
          Math.abs(Flight.wrap(Math.atan2(y - turret.y(), x - turret.x()) - turret.direction()));
      if (far < weapon.muzzleSpeed() * weapon.life() + 100
          && off < turret.fieldOfView() / 2 + Math.toRadians(6)
          && open(view, turret.x(), turret.y(), x, y)) {
        return true;
      }
    }
    return false;
  }

  /** Tells whether a straight way keeps out of the turrets' fire, but for where it starts. */
  static boolean safe(
      WorldView view, WeaponDef weapon, double ax, double ay, double bx, double by) {
    double length = Math.hypot(bx - ax, by - ay);
    for (double along = 3 * STEP; along <= length; along += STEP) {
      double x = ax + (bx - ax) * along / length;
      double y = ay + (by - ay) * along / length;
      if (covered(view, weapon, x, y)) {
        return false;
      }
    }
    return !covered(view, weapon, bx, by);
  }

  /**
   * The place to fly to next on the way to a place, keeping out of the turrets' fire: the place
   * itself when the straight way is safe, and otherwise the point round a turret's reach that makes
   * the shortest way of two safe legs.
   */
  static Point wayTo(Flight flight, LevelDef level, WeaponDef weapon, double x, double y) {
    WorldView view = flight.view();
    double sx = flight.ship().x();
    double sy = flight.ship().y();
    if (safe(view, weapon, sx, sy, x, y)) {
      return new Point(x, y);
    }
    Point best = new Point(x, y);
    double least = Double.MAX_VALUE;
    double ring = weapon.muzzleSpeed() * weapon.life() + 250;
    for (int t = 0; t < view.turretCount(); t++) {
      TurretState turret = view.turret(t);
      for (int k = 0; k < 36 && !turret.destroyed(); k++) {
        for (double share : new double[] {1, 0.6, 0.3}) {
          double vx = turret.x() + Math.cos(Math.toRadians(k * 10)) * ring * share;
          double vy = turret.y() + Math.sin(Math.toRadians(k * 10)) * ring * share;
          double way = Math.hypot(vx - sx, vy - sy) + Math.hypot(x - vx, y - vy);
          if (way < least
              && vx > 80
              && vy > 80
              && vx < level.width() - 80
              && vy < level.height() - 80
              && !inWall(view, vx, vy)
              && open(view, sx, sy, vx, vy)
              && safe(view, weapon, sx, sy, vx, vy)
              && safe(view, weapon, vx, vy, x, y)) {
            least = way;
            best = new Point(vx, vy);
          }
        }
      }
    }
    return best;
  }

  /**
   * A stand from which a turret can be fired at without its seeing the ship: beside its field of
   * view, with a free line to it, out of every turret's fire; the nearest to the ship. Null when
   * there is none, as for a turret that sees all round.
   */
  static Point blindStand(Flight flight, LevelDef level, WeaponDef weapon, TurretState turret) {
    WorldView view = flight.view();
    Point best = null;
    double least = Double.MAX_VALUE;
    double far = weapon.muzzleSpeed() * weapon.life() * 0.4;
    for (int side = -1; side <= 1; side += 2) {
      for (double beside : new double[] {25, 40, 60, 90}) {
        double bearing =
            turret.direction() + side * (turret.fieldOfView() / 2 + Math.toRadians(beside));
        double x = turret.x() + Math.cos(bearing) * far;
        double y = turret.y() + Math.sin(bearing) * far;
        double way = flight.distanceTo(x, y);
        if (way < least
            && x > 80
            && y > 80
            && x < level.width() - 80
            && y < level.height() - 80
            && !inWall(view, x, y)
            && open(view, x, y, turret.x(), turret.y())
            && !covered(view, weapon, x, y)) {
          least = way;
          best = new Point(x, y);
        }
      }
    }
    return best;
  }
}
