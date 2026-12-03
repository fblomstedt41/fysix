package net.force2dev.fysix2.clientcore;

import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.MissionDef;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.format.api.ZoneDef;
import net.force2dev.fysix2.sim.api.BodyState;
import net.force2dev.fysix2.sim.api.PredictedPath;
import net.force2dev.fysix2.sim.api.ShipState;
import net.force2dev.fysix2.sim.api.Vec2;
import net.force2dev.fysix2.sim.api.WorldView;

/**
 * A scripted glide into a zone past guards that must not see the ship (FX_R10.02.09): the engine
 * burns only where no guard would see it burn, and from there the ship is sent off so that the path
 * the world predicts for it, with the engine off, comes into the zone without passing a wall, a
 * body or a guard's sight. The pilot does what a player does with the predicted path on the
 * display: it burns along a heading until the path ahead ends where it should, and lets go.
 *
 * <p>The run is planned from the world: of the places near the ship where the engine may burn, the
 * nearest from which a spread of headings two degrees wide gives such a path, and the middle of
 * that spread.
 */
final class Glide {

  /** The speed a glide is planned for, in e/s: slow enough for a body to bend it. */
  private static final double SPEED = 200;

  /** The longest glide looked for, in seconds. */
  private static final double LONGEST = 32;

  /** How far from where the guards see a burning engine the pilot keeps its burns, in e. */
  private static final double ROOM = 120;

  /** How many places a plan looks at before the pilot waits and looks again. */
  private static final int PLACES = 6;

  private enum Doing {
    PLAN,
    GO,
    AIM,
    BURN,
    GLIDE
  }

  private final LevelDef level;
  private final MissionDef.Goal unseen;
  private final ZoneDef into;
  private Doing doing = Doing.PLAN;
  private Point from;
  private double heading;
  private int tried;

  /** Frames to wait before planning again, after a plan that found nothing. */
  private int wait;

  /**
   * A glide.
   *
   * @param level the level, for its size
   * @param unseen the goal that says how far the guards see
   * @param into the zone to glide into
   */
  Glide(LevelDef level, MissionDef.Goal unseen, ZoneDef into) {
    this.level = level;
    this.unseen = unseen;
    this.into = into;
  }

  /**
   * Tells whether a guard would see the ship at a place: a computer ship in play within its sight,
   * or its engine sight for a ship whose engine burns, with no wall and no body between.
   */
  static boolean seen(
      WorldView view, MissionDef.Goal unseen, double x, double y, boolean burning, double room) {
    double reach = (burning ? unseen.engineSight() : unseen.sight()) + room;
    for (int slot = 1; slot < view.shipCount(); slot++) {
      ShipState guard = view.ship(slot);
      if (view.status(slot).destroyed()
          || Math.hypot(x - guard.x(), y - guard.y()) > reach
          || !Sights.open(view, guard.x(), guard.y(), x, y)) {
        continue;
      }
      boolean hidden = false;
      for (int b = 0; b < view.bodyCount(); b++) {
        BodyState body = view.body(b);
        double dx = x - guard.x();
        double dy = y - guard.y();
        double along =
            Math.max(
                0,
                Math.min(
                    1,
                    ((body.x() - guard.x()) * dx + (body.y() - guard.y()) * dy)
                        / (dx * dx + dy * dy)));
        hidden |=
            Math.hypot(guard.x() + dx * along - body.x(), guard.y() + dy * along - body.y())
                < body.radius();
      }
      if (!hidden) {
        return true;
      }
    }
    return false;
  }

  /** Flies for a frame. */
  void fly(Flight flight) {
    WorldView view = flight.view();
    ShipState ship = flight.ship();
    if (!flight.flying()) {
      doing = Doing.PLAN;
      return;
    }
    if (seen(view, unseen, ship.x(), ship.y(), true, 20)) {
      // Where a guard would see the engine, or will within a frame or two: nothing is touched,
      // whatever the pilot was doing.
      doing = Doing.GLIDE;
      return;
    }
    switch (doing) {
      case PLAN -> {
        if (ship.speed() > 5) {
          // To rest first, where the engine may burn: a plan starts from a place.
          flight.steer(0, 0, 0.3, true);
        } else if (wait > 0) {
          wait--;
        } else if (plan(flight)) {
          doing = Doing.GO;
        } else {
          wait = 600;
        }
      }
      case GO -> {
        flight.flyTo(from.x(), from.y(), 250, 0);
        if (flight.distanceTo(from.x(), from.y()) < 8 && ship.speed() < 3) {
          doing = Doing.AIM;
        }
      }
      case AIM -> {
        if (flight.turnFine(heading) < Math.toRadians(0.35) && ship.turnRate() == 0) {
          doing = Doing.BURN;
        }
      }
      case BURN -> {
        if (ship.speed() > SPEED * 0.75 && arrives(view, ship.x(), ship.y(), ship)) {
          doing = Doing.GLIDE;
        } else if (ship.speed() > SPEED * 1.4
            || seen(
                view, unseen, ship.x() + ship.velocityX(), ship.y() + ship.velocityY(), true, 0)) {
          // No such path came of the burn: stop while the engine may still burn, and plan anew.
          tried++;
          doing = Doing.PLAN;
        } else {
          flight.thrust();
        }
      }
      case GLIDE -> {
        if (ship.speed() < 20 || !arrives(view, ship.x(), ship.y(), ship)) {
          // Off the planned path, out where the engine may burn: again from the start.
          doing = Doing.PLAN;
        }
      }
    }
  }

  /** Whether the ship as it flies now, left alone, glides into the zone. */
  private boolean arrives(WorldView view, double x, double y, ShipState ship) {
    return glides(view, x, y, ship.velocityX(), ship.velocityY());
  }

  /** Whether a ship let go at a place with a velocity glides into the zone unseen. */
  private boolean glides(WorldView view, double x, double y, double vx, double vy) {
    PredictedPath path = view.predictPath(x, y, vx, vy, LONGEST, (int) (LONGEST * 8));
    double ax = x;
    double ay = y;
    for (Vec2 point : path.points()) {
      if (!Sights.open(view, ax, ay, point.x(), point.y())
          || seen(view, unseen, point.x(), point.y(), false, 30)
          || point.x() < 20
          || point.y() < 20
          || point.x() > level.width() - 20
          || point.y() > level.height() - 20) {
        return false;
      }
      if (MissionScripts.within(into, point.x(), point.y())) {
        return true;
      }
      ax = point.x();
      ay = point.y();
    }
    return false;
  }

  /**
   * Whether the engine may burn all about a place: no guard would see it, and it is in the open.
   */
  private boolean free(WorldView view, double x, double y) {
    for (double[] side : new double[][] {{0, 0}, {ROOM, 0}, {-ROOM, 0}, {0, ROOM}, {0, -ROOM}}) {
      double px = x + side[0];
      double py = y + side[1];
      if (px < 60
          || py < 60
          || px > level.width() - 60
          || py > level.height() - 60
          || Sights.inWall(view, px, py)
          || seen(view, unseen, px, py, true, 0)) {
        return false;
      }
    }
    return view.gravityAt(x, y).x() == 0 && view.gravityAt(x, y).y() == 0;
  }

  /**
   * Chooses where to start the run and which way: of the nearest places where the engine may burn,
   * the first from which a spread of headings two degrees wide glides into the zone. A plan that
   * finds none looks at the next places the next time.
   */
  private boolean plan(Flight flight) {
    WorldView view = flight.view();
    List<Point> places = new ArrayList<>();
    for (double x = 150; x < level.width(); x += 150) {
      for (double y = 150; y < level.height(); y += 150) {
        if (free(view, x, y) && Sights.open(view, flight.ship().x(), flight.ship().y(), x, y)) {
          places.add(new Point(x, y));
        }
      }
    }
    places.sort(
        (a, b) -> Double.compare(flight.distanceTo(a.x(), a.y()), flight.distanceTo(b.x(), b.y())));
    double run = SPEED * SPEED / (2 * flight.engine());
    Point middle = MissionScripts.middle(level, into.id());
    for (int p = tried; p < Math.min(places.size(), tried + PLACES); p++) {
      Point place = places.get(p);
      double toward = Math.atan2(middle.y() - place.y(), middle.x() - place.x());
      int first = Integer.MIN_VALUE;
      for (int k = -60; k <= 61; k++) {
        double way = toward + Math.toRadians(k);
        // The glide begins where the burn ends: a run's length on from the place.
        boolean hit =
            k <= 60
                && free(view, place.x() + Math.cos(way) * run, place.y() + Math.sin(way) * run)
                && glides(
                    view,
                    place.x() + Math.cos(way) * run,
                    place.y() + Math.sin(way) * run,
                    Math.cos(way) * SPEED,
                    Math.sin(way) * SPEED);
        if (hit && first == Integer.MIN_VALUE) {
          first = k;
        } else if (!hit && first != Integer.MIN_VALUE) {
          if (k - first >= 3) {
            from = place;
            heading = toward + Math.toRadians((first + k - 1) / 2.0);
            return true;
          }
          first = Integer.MIN_VALUE;
        }
      }
    }
    tried = places.isEmpty() ? 0 : (tried + PLACES) % places.size();
    return false;
  }
}
