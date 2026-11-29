package net.force2dev.fysix2.ai.internal;

import java.util.List;
import net.force2dev.fysix2.ai.api.Bot;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.format.api.WallDef;
import net.force2dev.fysix2.sim.api.BodyState;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.PredictedPath;
import net.force2dev.fysix2.sim.api.ShipState;
import net.force2dev.fysix2.sim.api.ShipStatus;
import net.force2dev.fysix2.sim.api.Vec2;
import net.force2dev.fysix2.sim.api.WorldView;

/**
 * The simple bot. Safety first: when the path it would coast along meets a body, comes close to a
 * wall or to the edge of the field, it turns away and thrusts. Otherwise it hunts the nearest ship
 * of another team.
 */
public final class SimpleBot implements Bot {

  /** How far ahead the bot looks for danger, in seconds of coasting. */
  private static final double LOOK_AHEAD = 1.5;

  private static final int PATH_POINTS = 15;

  /** How close to a wall or the edge, beyond its own radius, counts as danger. */
  private static final double MARGIN = 40;

  /** Beyond this distance the bot closes in on its target. */
  private static final double CLOSE_IN = 600;

  /** The bot does not close in faster than this. */
  private static final double APPROACH_SPEED = 150;

  /** The bot fires at targets nearer than this. */
  private static final double FIRING_RANGE = 1000;

  /** The bot fires when its nose is this close to the aim, in radians. */
  private static final double AIMED = 0.08;

  private final double muzzleSpeed;

  /**
   * Creates the bot.
   *
   * @param muzzleSpeed the muzzle speed of its weapon, for the lead
   */
  public SimpleBot(double muzzleSpeed) {
    this.muzzleSpeed = muzzleSpeed;
  }

  @Override
  public PlayerInput decide(WorldView view, int slot) {
    ShipStatus me = view.status(slot);
    if (me.destroyed()) {
      return PlayerInput.NONE;
    }
    ShipState ship = view.ship(slot);
    double escape = escape(view, ship);
    if (!Double.isNaN(escape)) {
      return new PlayerInput(0f, 1f, 0, (float) escape);
    }
    int target = nearestEnemy(view, slot, ship);
    if (target < 0) {
      return PlayerInput.NONE;
    }
    ShipState other = view.ship(target);
    double dx = other.x() - ship.x();
    double dy = other.y() - ship.y();
    double distance = StrictMath.sqrt(dx * dx + dy * dy);
    double aim = lead(ship, other);
    double closing =
        distance > 0
            ? ((ship.velocityX() - other.velocityX()) * dx
                    + (ship.velocityY() - other.velocityY()) * dy)
                / distance
            : 0;
    float thrust = distance > CLOSE_IN && closing < APPROACH_SPEED ? 1f : 0f;
    double off = StrictMath.abs(StrictMath.IEEEremainder(aim - ship.heading(), 2 * StrictMath.PI));
    boolean fire =
        off < AIMED
            && distance < FIRING_RANGE
            && view.status(target).invulnerable() <= 0
            && clearLine(view.walls(), ship.x(), ship.y(), other.x(), other.y());
    return new PlayerInput(0f, thrust, fire ? PlayerInput.BUTTON_FIRE : 0, (float) aim);
  }

  /** The nearest ship of another team that is in play, or -1. */
  private static int nearestEnemy(WorldView view, int slot, ShipState ship) {
    int team = view.status(slot).team();
    int best = -1;
    double bestDistance = Double.MAX_VALUE;
    for (int i = 0; i < view.shipCount(); i++) {
      ShipStatus status = view.status(i);
      if (i == slot || status.destroyed() || status.team() == team) {
        continue;
      }
      ShipState other = view.ship(i);
      double dx = other.x() - ship.x();
      double dy = other.y() - ship.y();
      double distance = dx * dx + dy * dy;
      if (distance < bestDistance) {
        bestDistance = distance;
        best = i;
      }
    }
    return best;
  }

  /**
   * The heading that makes a shot meet the target, if it keeps its course: the shot leaves with the
   * bot's velocity plus the muzzle speed, so only the motion relative to the bot counts. Gravity on
   * the shot is left out.
   */
  private double lead(ShipState ship, ShipState other) {
    double rx = other.x() - ship.x();
    double ry = other.y() - ship.y();
    double vx = other.velocityX() - ship.velocityX();
    double vy = other.velocityY() - ship.velocityY();
    double a = vx * vx + vy * vy - muzzleSpeed * muzzleSpeed;
    double b = 2 * (rx * vx + ry * vy);
    double c = rx * rx + ry * ry;
    double t = -1;
    if (StrictMath.abs(a) < 1e-9) {
      t = b < 0 ? -c / b : -1;
    } else {
      double discriminant = b * b - 4 * a * c;
      if (discriminant >= 0) {
        double root = StrictMath.sqrt(discriminant);
        double t1 = (-b - root) / (2 * a);
        double t2 = (-b + root) / (2 * a);
        t = StrictMath.min(t1, t2) > 0 ? StrictMath.min(t1, t2) : StrictMath.max(t1, t2);
      }
    }
    if (t > 0) {
      rx += vx * t;
      ry += vy * t;
    }
    return StrictMath.atan2(ry, rx);
  }

  /**
   * Where to point to get away from danger ahead, or NaN when the coming path is safe. The path is
   * the one the ship would follow with the engine off.
   */
  private static double escape(WorldView view, ShipState ship) {
    PredictedPath path =
        view.predictPath(
            ship.x(), ship.y(), ship.velocityX(), ship.velocityY(), LOOK_AHEAD, PATH_POINTS);
    if (!path.endsOn().isEmpty()) {
      for (int b = 0; b < view.bodyCount(); b++) {
        BodyState body = view.body(b);
        if (body.id().equals(path.endsOn())) {
          return StrictMath.atan2(ship.y() - body.y(), ship.x() - body.x());
        }
      }
    }
    double reach = ship.radius() + MARGIN;
    List<WallDef> walls = view.walls();
    for (Vec2 point : path.points()) {
      double[] nearest = Walls.nearestPoint(walls, point.x(), point.y());
      if (nearest != null && (Walls.inside(walls, point.x(), point.y()) || nearest[2] < reach)) {
        return StrictMath.atan2(ship.y() - nearest[1], ship.x() - nearest[0]);
      }
      if (point.x() < reach
          || point.y() < reach
          || point.x() > view.width() - reach
          || point.y() > view.height() - reach) {
        return StrictMath.atan2(view.height() / 2 - ship.y(), view.width() / 2 - ship.x());
      }
    }
    return Double.NaN;
  }

  /** Tells whether no wall edge crosses the line between two points. */
  private static boolean clearLine(
      List<WallDef> walls, double ax, double ay, double bx, double by) {
    for (WallDef wall : walls) {
      List<Point> points = wall.points();
      for (int i = 0; i < points.size(); i++) {
        Point p = points.get(i);
        Point q = points.get((i + 1) % points.size());
        if (Walls.segmentsCross(ax, ay, bx, by, p.x(), p.y(), q.x(), q.y())) {
          return false;
        }
      }
    }
    return true;
  }
}
