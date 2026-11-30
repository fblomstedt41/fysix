package net.force2dev.fysix2.ai.internal;

import java.util.ArrayList;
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

  /**
   * Nearer than this to a landed target the bot backs away to get room to aim down at it. A target
   * in flight it fights at any distance.
   */
  private static final double STANDOFF = 300;

  /** The bot fires at targets nearer than this. */
  private static final double FIRING_RANGE = 1000;

  /** The bot fires when its nose is this close to the aim, in radians. */
  private static final double AIMED = 0.08;

  /** The bot thinks again this often, in steps: 20 times a second, about as often as a person. */
  static final int THINK_EVERY = 6;

  private final double muzzleSpeed;

  /** What the bot decided last time it thought, kept until it thinks again. */
  private PlayerInput plan = PlayerInput.NONE;

  /** The slot it means to shoot at with that plan, or -1. */
  private int planTarget = -1;

  private long lastThought = Long.MIN_VALUE;

  /**
   * Creates the bot.
   *
   * @param muzzleSpeed the muzzle speed of its weapon, for the lead
   */
  public SimpleBot(double muzzleSpeed) {
    this.muzzleSpeed = muzzleSpeed;
  }

  /**
   * Thinks again when it is time, or when the world is not the one it last thought about, and
   * otherwise keeps to its plan. Whether to fire is checked every step, so that it never fires at a
   * ship that has just become protected (FX_R12.10).
   */
  @Override
  public PlayerInput decide(WorldView view, int slot) {
    long tick = view.tick();
    if (tick < lastThought || tick >= lastThought + THINK_EVERY) {
      lastThought = tick;
      planTarget = -1;
      plan = think(view, slot);
    }
    if (plan.isHeld(PlayerInput.BUTTON_FIRE)
        && (planTarget < 0
            || view.status(planTarget).invulnerable() > 0
            || view.status(planTarget).destroyed()
            || view.status(slot).destroyed())) {
      return new PlayerInput(plan.turn(), plan.thrust(), 0, plan.aimAngle());
    }
    return view.status(slot).destroyed() ? PlayerInput.NONE : plan;
  }

  private PlayerInput think(WorldView view, int slot) {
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
    if (!clearLine(view.walls(), ship.x(), ship.y(), other.x(), other.y())) {
      return detour(view, ship, other);
    }
    double dx = other.x() - ship.x();
    double dy = other.y() - ship.y();
    double distance = StrictMath.sqrt(dx * dx + dy * dy);
    if (distance < STANDOFF && other.landed()) {
      // Too close to turn the nose down onto a landed target in time: back away first.
      return new PlayerInput(0f, 1f, 0, (float) StrictMath.atan2(-dy, -dx));
    }
    double aim = lead(ship, other, view.gravityAt(other.x(), other.y()));
    double closing =
        distance > 0
            ? ((ship.velocityX() - other.velocityX()) * dx
                    + (ship.velocityY() - other.velocityY()) * dy)
                / distance
            : 0;
    float thrust = distance > CLOSE_IN && closing < APPROACH_SPEED ? 1f : 0f;
    double off = StrictMath.abs(StrictMath.IEEEremainder(aim - ship.heading(), 2 * StrictMath.PI));
    boolean fire =
        off < AIMED && distance < FIRING_RANGE && view.status(target).invulnerable() <= 0;
    planTarget = target;
    return new PlayerInput(0f, thrust, fire ? PlayerInput.BUTTON_FIRE : 0, (float) aim);
  }

  /**
   * The target is behind a wall: head for a point from which it can be seen, or, when there is no
   * such point in sight, for a point in sight from which such a point can be seen. The points tried
   * lie beside the middle of the line to the target, and up, down and to the sides of the bot and
   * of the target. When none will do the bot keeps still and lets the safety rules keep it alive.
   */
  private static PlayerInput detour(WorldView view, ShipState ship, ShipState other) {
    List<double[]> points = waypoints(view, ship, other);
    List<WallDef> walls = view.walls();
    double[] goal = null;
    for (double[] point : points) {
      if (clearLine(walls, ship.x(), ship.y(), point[0], point[1])
          && clearLine(walls, point[0], point[1], other.x(), other.y())) {
        goal = point;
        break;
      }
    }
    for (int i = 0; goal == null && i < points.size(); i++) {
      double[] first = points.get(i);
      if (!clearLine(walls, ship.x(), ship.y(), first[0], first[1])) {
        continue;
      }
      for (double[] second : points) {
        if (clearLine(walls, first[0], first[1], second[0], second[1])
            && clearLine(walls, second[0], second[1], other.x(), other.y())) {
          goal = first;
          break;
        }
      }
    }
    if (goal == null) {
      return PlayerInput.NONE;
    }
    double toX = goal[0] - ship.x();
    double toY = goal[1] - ship.y();
    double distance = StrictMath.sqrt(toX * toX + toY * toY);
    double closing =
        distance > 0 ? (ship.velocityX() * toX + ship.velocityY() * toY) / distance : 0;
    float thrust = closing < APPROACH_SPEED ? 1f : 0f;
    return new PlayerInput(0f, thrust, 0, (float) StrictMath.atan2(toY, toX));
  }

  /** The points a detour may go through, in the order they are tried, inside the field and free. */
  private static List<double[]> waypoints(WorldView view, ShipState ship, ShipState other) {
    List<double[]> points = new ArrayList<>();
    double dx = other.x() - ship.x();
    double dy = other.y() - ship.y();
    double length = StrictMath.sqrt(dx * dx + dy * dy);
    if (length > 0) {
      // Across the line, upward first, so that a bot in a cave climbs over what is in the way.
      double px = -dy / length;
      double py = dx / length;
      if (py < 0) {
        px = -px;
        py = -py;
      }
      double mx = (ship.x() + other.x()) / 2;
      double my = (ship.y() + other.y()) / 2;
      for (double offset : DETOURS) {
        add(view, points, mx + px * offset, my + py * offset);
      }
    }
    for (double offset : STEPS) {
      for (ShipState from : new ShipState[] {ship, other}) {
        add(view, points, from.x(), from.y() + offset);
        add(view, points, from.x() + offset, from.y());
        add(view, points, from.x(), from.y() - offset);
        add(view, points, from.x() - offset, from.y());
      }
    }
    return points;
  }

  private static void add(WorldView view, List<double[]> points, double x, double y) {
    if (x > MARGIN
        && y > MARGIN
        && x < view.width() - MARGIN
        && y < view.height() - MARGIN
        && !Walls.inside(view.walls(), x, y)) {
      points.add(new double[] {x, y});
    }
  }

  /** Sideways offsets from the middle of the line to the target, tried in this order. */
  private static final double[] DETOURS = {600, -600, 1200, -1200, 1800, -1800, 2400, -2400};

  /** Distances up, down and to the sides of the bot and the target, tried in this order. */
  private static final double[] STEPS = {800, 1600};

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
   * bot's velocity plus the muzzle speed, so only the motion relative to the bot counts. A target
   * in flight falls as the shot does; a landed one does not, so then the aim is raised by as much
   * as the shot falls on its way.
   */
  private double lead(ShipState ship, ShipState other, Vec2 gravity) {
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
      if (other.landed()) {
        rx -= 0.5 * gravity.x() * t * t;
        ry -= 0.5 * gravity.y() * t * t;
      }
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
