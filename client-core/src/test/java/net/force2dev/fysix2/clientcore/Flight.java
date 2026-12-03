package net.force2dev.fysix2.clientcore;

import java.util.EnumSet;
import java.util.Set;
import net.force2dev.fysix2.clientcore.api.Action;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.format.api.ShipDef;
import net.force2dev.fysix2.format.api.TuningSet;
import net.force2dev.fysix2.format.api.WallDef;
import net.force2dev.fysix2.format.api.WeaponDef;
import net.force2dev.fysix2.sim.api.BodyState;
import net.force2dev.fysix2.sim.api.GoalStatus;
import net.force2dev.fysix2.sim.api.ShipState;
import net.force2dev.fysix2.sim.api.ShipStatus;
import net.force2dev.fysix2.sim.api.Vec2;
import net.force2dev.fysix2.sim.api.WorldView;

/**
 * What a scripted pilot flies with (docs/adr/0073, 0076): the keys of player 1 held in the next
 * frame, worked out from the world as it is. Every manoeuvre is a rule from the view to keys, as a
 * person at the keyboard has them: turn left or right, the engine on or off, fire, the second
 * weapon, the tether. Nothing here is a list of key frames, so a script still flies when a tuning
 * value moves.
 *
 * <p>A pilot calls {@link #look} once a frame and then one manoeuvre; the keys are then in {@link
 * #keys}.
 */
final class Flight {

  /** How near its aim the nose is left: one tap of a turn key moves it less than this. */
  private static final double AIM = Math.toRadians(0.7);

  /** How far off its aim the nose may be for the engine to burn, in a burn that must be exact. */
  static final double EXACT = Math.toRadians(4);

  /** How far off its aim the nose may be for the engine to burn at all. */
  static final double ROUGH = Math.toRadians(20);

  /** The seconds the ship needs to turn round before it can brake. */
  private static final double TURN_ROUND = 0.7;

  /** How wide a berth the ship gives a wall it flies round, in e. */
  private static final double WALL_ROOM = 45;

  /** The share of the engine a planned braking counts on, so that it has some to spare. */
  private static final double BRAKING = 0.45;

  private final double turnStop;
  private final double turnRate;

  /** How far a turn key pressed for one frame moves the nose, in radians. */
  private final double tap;

  private final double softCap;
  private final EnumSet<Action> keys = EnumSet.noneOf(Action.class);
  private WorldView view;
  private ShipState ship;
  private ShipStatus status;

  /** What is left over of the thrust asked for and not yet given: the engine is on or off. */
  private double owed;

  /** Frames until the tether's key may be pressed again: a press is a key down and up. */
  private int tetherWait;

  /** What the last aim was worked out for: the ship's place and velocity, the place aimed at. */
  private final double[] aimedFrom = new double[6];

  /** The heading the last aim found; not a number before the first. */
  private double aimed = Double.NaN;

  /**
   * A pilot's hands for a ship of a class under the tuning values in force.
   *
   * @param tuning the tuning values
   * @param ship the class the mission's ship is of
   */
  Flight(TuningSet tuning, ShipDef ship) {
    turnStop = tuning.value("ship.turnStop");
    turnRate = Math.toRadians(ship.turnRate());
    // A frame is two steps: the turn rate climbs a step's worth in each, and the nose moves by
    // one and then two of them before the key is let go and the turn stops.
    double step = MissionRun.FRAME / 2;
    tap = 3 * turnRate / tuning.value("ship.turnRamp") * step * step;
    softCap = tuning.value("speed.softCap");
  }

  /** Looks at the world before a frame, with no key held yet. */
  void look(WorldView world) {
    view = world;
    ship = world.ship(0);
    status = world.status(0);
    keys.clear();
    if (tetherWait > 0) {
      tetherWait--;
    }
  }

  /** The keys to hold in the frame. */
  Set<Action> keys() {
    return keys;
  }

  WorldView view() {
    return view;
  }

  ShipState ship() {
    return ship;
  }

  /** Whether the ship is in play: not destroyed and waiting to come back. */
  boolean flying() {
    return !status.destroyed();
  }

  /** The rounds left for a weapon mount of the ship; the second is the Fighter's bombs. */
  int rounds(int mount) {
    return status.rounds().get(mount);
  }

  /** The speed the engine alone can give in open space (FX_R04.15). */
  double softCap() {
    return softCap;
  }

  /** What the engine gives the ship as it is loaded now, in e/s². */
  double engine() {
    return status.acceleration();
  }

  double distanceTo(double x, double y) {
    return Math.hypot(x - ship.x(), y - ship.y());
  }

  /** A body of the level by its name. */
  BodyState body(String name) {
    return view.body(bodyIndex(name));
  }

  int bodyIndex(String name) {
    for (int b = 0; b < view.bodyCount(); b++) {
      if (view.body(b).id().equals(name)) {
        return b;
      }
    }
    throw new AssertionError("the level has no body " + name);
  }

  /**
   * Turns the nose toward a heading, as a person does with the two turn keys: held while the nose
   * is far off, and let go so early that it stops there.
   *
   * @param heading where the nose shall point, in radians
   * @return how far off the nose is now, in radians
   */
  double turnTo(double heading) {
    double rate = ship.turnRate();
    // Let go now, and the nose goes on for this far before it stands still.
    double coast = rate * Math.abs(rate) * turnStop / (2 * turnRate);
    double left = wrap(heading - ship.heading() - coast);
    if (Math.abs(left) > AIM) {
      keys.add(left > 0 ? Action.TURN_LEFT : Action.TURN_RIGHT);
    }
    return Math.abs(wrap(heading - ship.heading()));
  }

  /**
   * Turns the nose toward a heading and brings it nearer than a held key leaves it: once it rests
   * within reach of a tap, by taps of one frame, each of which moves the nose a step.
   *
   * @param heading where the nose shall point, in radians
   * @return how far off the nose is now, in radians
   */
  double turnFine(double heading) {
    double off = turnTo(heading);
    double left = wrap(heading - ship.heading());
    if (ship.turnRate() == 0 && off <= AIM && off > tap * 0.55) {
      keys.add(left > 0 ? Action.TURN_LEFT : Action.TURN_RIGHT);
    }
    return off;
  }

  /** Burns the engine for the frame, the way the nose points. */
  void thrust() {
    keys.add(Action.THRUST);
  }

  /**
   * Asks the engine for an acceleration: the nose is turned its way, and the engine burns in the
   * frames that add up to the share of its force asked for.
   *
   * @param ax the acceleration wanted to the right, in e/s²
   * @param ay the acceleration wanted upward
   * @param within how far off the nose may be for the engine to burn, in radians
   */
  void push(double ax, double ay, double within) {
    double wanted = Math.hypot(ax, ay);
    if (wanted < 1e-6) {
      return;
    }
    double off = turnTo(Math.atan2(ay, ax));
    owed = Math.min(1.5, owed + Math.min(1, wanted / engine()));
    if (off <= within && owed >= 1) {
      keys.add(Action.THRUST);
      owed -= 1;
    }
  }

  /**
   * Steers toward a velocity: asks the engine for what closes the difference in a time.
   *
   * @param vx the velocity wanted to the right, in e/s
   * @param vy the velocity wanted upward
   * @param seconds the time to close the difference in
   * @param hover whether the engine also carries the ship against gravity, as when it shall stay
   *     where it is; a ship in orbit lets gravity do its work
   */
  void steer(double vx, double vy, double seconds, boolean hover) {
    double ax = (vx - ship.velocityX()) / seconds;
    double ay = (vy - ship.velocityY()) / seconds;
    if (hover) {
      Vec2 pull = view.gravityAt(ship.x(), ship.y());
      ax -= pull.x();
      ay -= pull.y();
    }
    double wanted = Math.hypot(ax, ay);
    if (wanted < 0.04 * engine()) {
      // Too little to burn for: keep the nose where the next burn will want it.
      turnTo(Math.atan2(ay, ax));
      return;
    }
    push(ax, ay, wanted >= engine() ? ROUGH : EXACT);
  }

  /**
   * Flies to a place: toward it at a cruising speed, braking so that it comes there at the speed
   * asked for, round any body and any wall in the way.
   *
   * @param x x of the place
   * @param y y of the place
   * @param cruise the most speed on the way, in e/s
   * @param arrive the speed to come there at; 0 to stop there
   */
  void flyTo(double x, double y, double cruise, double arrive) {
    double tx = x;
    double ty = y;
    double end = arrive;
    for (int b = 0; b < view.bodyCount(); b++) {
      BodyState body = view.body(b);
      double clear = body.radius() * 1.6 + 60;
      double dx = tx - ship.x();
      double dy = ty - ship.y();
      double length = Math.hypot(dx, dy);
      if (length < 1) {
        continue;
      }
      double along = ((body.x() - ship.x()) * dx + (body.y() - ship.y()) * dy) / length;
      if (along <= 0 || along >= length) {
        continue;
      }
      double px = ship.x() + dx / length * along;
      double py = ship.y() + dy / length * along;
      double off = Math.hypot(px - body.x(), py - body.y());
      if (off < clear) {
        // The straight way goes through the body or too near it: go by its side first.
        double sx = off > 1 ? (px - body.x()) / off : -dy / length;
        double sy = off > 1 ? (py - body.y()) / off : dx / length;
        tx = body.x() + sx * clear * 1.4;
        ty = body.y() + sy * clear * 1.4;
        end = cruise;
      }
    }
    for (WallDef wall : view.walls()) {
      // A wall in the straight way: round the corner of its box that makes the shortest way.
      double x0 = Double.MAX_VALUE;
      double y0 = Double.MAX_VALUE;
      double x1 = -Double.MAX_VALUE;
      double y1 = -Double.MAX_VALUE;
      for (Point point : wall.points()) {
        x0 = Math.min(x0, point.x() - WALL_ROOM);
        y0 = Math.min(y0, point.y() - WALL_ROOM);
        x1 = Math.max(x1, point.x() + WALL_ROOM);
        y1 = Math.max(y1, point.y() + WALL_ROOM);
      }
      boolean inside = ship.x() > x0 && ship.x() < x1 && ship.y() > y0 && ship.y() < y1;
      if (inside || !crosses(ship.x(), ship.y(), tx, ty, x0, y0, x1, y1)) {
        continue;
      }
      double best = Double.MAX_VALUE;
      double cx = tx;
      double cy = ty;
      for (double[] corner : new double[][] {{x0, y0}, {x1, y0}, {x1, y1}, {x0, y1}}) {
        double way =
            Math.hypot(corner[0] - ship.x(), corner[1] - ship.y())
                + Math.hypot(tx - corner[0], ty - corner[1]);
        // A corner's own way is free when it only touches the box at the corner.
        boolean free =
            !crosses(ship.x(), ship.y(), corner[0], corner[1], x0 + 1, y0 + 1, x1 - 1, y1 - 1);
        if (free && way < best) {
          best = way;
          cx = corner[0];
          cy = corner[1];
        }
      }
      tx = cx;
      ty = cy;
      end = Math.min(cruise, 120);
    }
    double dx = tx - ship.x();
    double dy = ty - ship.y();
    double distance = Math.hypot(dx, dy);
    if (distance < 2) {
      steer(0, 0, 0.3, true);
      return;
    }
    Vec2 pull = view.gravityAt(ship.x(), ship.y());
    double spare = Math.max(0.25 * engine(), engine() - Math.hypot(pull.x(), pull.y()));
    double room = Math.max(0, distance - ship.speed() * TURN_ROUND);
    double speed = Math.min(cruise, Math.sqrt(end * end + 2 * BRAKING * spare * room));
    steer(dx / distance * speed, dy / distance * speed, 0.4, true);
  }

  /** Tells whether a straight way crosses a box whose sides lie along the axes. */
  private static boolean crosses(
      double ax, double ay, double bx, double by, double x0, double y0, double x1, double y1) {
    double from = 0;
    double to = 1;
    double[][] slabs = {{ax, bx - ax, x0, x1}, {ay, by - ay, y0, y1}};
    for (double[] slab : slabs) {
      if (Math.abs(slab[1]) < 1e-9) {
        if (slab[0] <= slab[2] || slab[0] >= slab[3]) {
          return false;
        }
        continue;
      }
      double a = (slab[2] - slab[0]) / slab[1];
      double b = (slab[3] - slab[0]) / slab[1];
      from = Math.max(from, Math.min(a, b));
      to = Math.min(to, Math.max(a, b));
    }
    return from < to;
  }

  /**
   * Holds an orbit round a body: round it at the speed that gravity bends into a circle there,
   * easing out or in to the radius asked for. It keeps the way round the ship already goes.
   *
   * @param name the body
   * @param radius the orbit's radius, from the body's centre
   */
  void orbit(String name, double radius) {
    int index = bodyIndex(name);
    BodyState body = view.body(index);
    double dx = ship.x() - body.x();
    double dy = ship.y() - body.y();
    double r = Math.hypot(dx, dy);
    double rvx = ship.velocityX() - body.velocityX();
    double rvy = ship.velocityY() - body.velocityY();
    double way = dx * rvy - dy * rvx < -r * 20 ? -1 : 1;
    double round = Math.sqrt(view.pullFrom(index, ship.x(), ship.y()) * r);
    double out = Math.max(-150, Math.min(150, (radius - r) * 0.5));
    double vx = body.velocityX() + way * -dy / r * round + dx / r * out;
    double vy = body.velocityY() + way * dx / r * round + dy / r * out;
    steer(vx, vy, 0.6, false);
  }

  /** The first of the mission's goals that the player is shown and has still to reach. */
  String goal() {
    for (GoalStatus goal : view.mission().goals()) {
      if (goal.shown() && goal.state() == GoalStatus.State.PENDING) {
        return goal.id();
      }
    }
    return "";
  }

  /**
   * The seconds the ship needs to cover a distance from rest with the engine on all the way: up to
   * the speed the engine can give in open space, and then at that speed.
   */
  double secondsToCover(double distance) {
    double ramp = softCap * softCap / (2 * engine());
    return distance < ramp
        ? Math.sqrt(2 * distance / engine())
        : softCap / engine() + (distance - ramp) / softCap;
  }

  /** Fires the primary weapon. */
  void fire() {
    keys.add(Action.FIRE);
  }

  /** Fires the second weapon, the Fighter's bomb. */
  void fireSecond() {
    keys.add(Action.SECONDARY);
  }

  /**
   * Aims a shot that falls in gravity (FX_R05.11): turns the nose to the heading from which a shot
   * fired now passes nearest a place within its life ({@link #bestShot}). While the ship and the
   * place stay where they were, the heading found is only narrowed again. The nose is brought there
   * by {@link #turnFine}.
   *
   * @param x x of the place to hit
   * @param y y of the place
   * @param weapon the weapon fired
   * @return how near the place a shot fired in this frame, as the nose points now, would pass, in e
   */
  double aim(double x, double y, WeaponDef weapon) {
    double[] from = {ship.x(), ship.y(), ship.velocityX(), ship.velocityY(), x, y};
    boolean moved = Double.isNaN(aimed);
    for (int k = 0; k < from.length; k++) {
      moved |= Math.abs(from[k] - aimedFrom[k]) > 1.5;
    }
    if (moved) {
      System.arraycopy(from, 0, aimedFrom, 0, from.length);
    }
    aimed =
        bestShot(
            ship.x(),
            ship.y(),
            ship.velocityX(),
            ship.velocityY(),
            x,
            y,
            weapon,
            moved ? Double.NaN : aimed)[0];
    turnFine(aimed);
    return miss(
        ship.x(), ship.y(), ship.velocityX(), ship.velocityY(), ship.heading(), x, y, weapon);
  }

  /**
   * The heading from which a shot fired from a place, by a ship with a velocity, passes nearest
   * another place within its life, and how near. The shot leaves at the muzzle speed along the
   * nose, on top of the ship's velocity, and falls in the pull the world has now (bodies are taken
   * to stand where they are for the shot's life); one that runs into a body counts only as far as
   * it gets. Walls are not considered. The search is a sweep of headings a third of a turn to each
   * side of the straight line, then a narrowing about the best.
   *
   * @param about a heading to narrow about without the sweep; not a number for the whole search
   * @return the heading, in radians, and the miss, in e
   */
  double[] bestShot(
      double fromX,
      double fromY,
      double velocityX,
      double velocityY,
      double x,
      double y,
      WeaponDef weapon,
      double about) {
    double best = about;
    double step = Math.toRadians(3);
    if (Double.isNaN(about)) {
      double straight = Math.atan2(y - fromY, x - fromX);
      double least = Double.MAX_VALUE;
      for (int k = -40; k <= 40; k++) {
        double heading = straight + k * step;
        double miss = miss(fromX, fromY, velocityX, velocityY, heading, x, y, weapon);
        if (miss < least) {
          least = miss;
          best = heading;
        }
      }
    }
    // Narrow about the best heading: the miss has one least value between its neighbours.
    double low = best - step;
    double high = best + step;
    for (int k = 0; k < 16; k++) {
      double a = low + (high - low) / 3;
      double b = high - (high - low) / 3;
      if (miss(fromX, fromY, velocityX, velocityY, a, x, y, weapon)
          < miss(fromX, fromY, velocityX, velocityY, b, x, y, weapon)) {
        high = b;
      } else {
        low = a;
      }
    }
    double heading = (low + high) / 2;
    return new double[] {heading, miss(fromX, fromY, velocityX, velocityY, heading, x, y, weapon)};
  }

  /**
   * How near a place a shot fired along a heading would pass: the shot's flight worked out a frame
   * at a time from the pull at each place it comes to, half a frame's pull before and after each
   * move.
   */
  private double miss(
      double fromX,
      double fromY,
      double velocityX,
      double velocityY,
      double heading,
      double x,
      double y,
      WeaponDef weapon) {
    double px = fromX;
    double py = fromY;
    double vx = velocityX + Math.cos(heading) * weapon.muzzleSpeed();
    double vy = velocityY + Math.sin(heading) * weapon.muzzleSpeed();
    double dt = MissionRun.FRAME;
    double half = weapon.gravityFactor() * dt / 2;
    double least = Double.MAX_VALUE;
    Vec2 pull = view.gravityAt(px, py);
    for (int f = 0; f < weapon.life() * 60; f++) {
      vx += pull.x() * half;
      vy += pull.y() * half;
      double dx = vx * dt;
      double dy = vy * dt;
      // The nearest point of the stretch flown in the frame.
      double length = dx * dx + dy * dy;
      double along =
          length < 1e-9 ? 0 : Math.max(0, Math.min(1, ((x - px) * dx + (y - py) * dy) / length));
      least = Math.min(least, Math.hypot(px + dx * along - x, py + dy * along - y));
      px += dx;
      py += dy;
      for (int b = 0; b < view.bodyCount(); b++) {
        BodyState body = view.body(b);
        if (Math.hypot(px - body.x(), py - body.y()) < body.radius() + weapon.shotRadius()) {
          return least;
        }
      }
      pull = view.gravityAt(px, py);
      vx += pull.x() * half;
      vy += pull.y() * half;
    }
    return least;
  }

  /** Presses the tether's key once: down for a frame, and then up for some before the next. */
  void tether() {
    if (tetherWait == 0) {
      keys.add(Action.TETHER);
      tetherWait = 30;
    }
  }

  /** An angle brought to within half a turn of zero. */
  static double wrap(double angle) {
    return Math.IEEEremainder(angle, 2 * Math.PI);
  }
}
