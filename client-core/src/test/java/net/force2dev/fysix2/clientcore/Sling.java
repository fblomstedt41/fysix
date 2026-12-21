package net.force2dev.fysix2.clientcore;

import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.sim.api.BodyState;
import net.force2dev.fysix2.sim.api.ShipState;

/**
 * A scripted sling past a body to a place beyond it (FX_R04.14, FX_R04.15): first to a start, where
 * the ship waits until the body will be where the run meets it; then at the body's flank with the
 * engine on all the way, where gravity lets the engine give more speed than it can alone; and on
 * toward the place. A run that comes past the place, or to nothing, starts over.
 *
 * <p>A body in orbit is met where it will be: the run starts when the body, by the time the ship
 * has covered the way, will stand nearest the place, and it is passed on its trailing side, where
 * its own speed comes along (the real sling).
 */
final class Sling {

  private final String name;
  private final Point start;
  private final Point place;
  private final double pass;

  /** The centre the body circles; null for a body that stands still. */
  private final Point centre;

  private boolean running;
  private int frames;

  /**
   * A sling.
   *
   * @param name the body
   * @param start where the run starts, at rest
   * @param place the place beyond the body to come through
   * @param pass how far from the body's centre to aim the pass
   * @param centre the centre of the body's orbit; null for a body that stands still
   */
  Sling(String name, Point start, Point place, double pass, Point centre) {
    this.name = name;
    this.start = start;
    this.place = place;
    this.pass = pass;
    this.centre = centre;
  }

  /** Where the body will be in some seconds: on round its orbit at the rate it goes now. */
  private Point bodyIn(BodyState body, double seconds) {
    if (centre == null) {
      return new Point(body.x(), body.y());
    }
    double rx = body.x() - centre.x();
    double ry = body.y() - centre.y();
    double turn = (rx * body.velocityY() - ry * body.velocityX()) / (rx * rx + ry * ry) * seconds;
    return new Point(
        centre.x() + rx * Math.cos(turn) - ry * Math.sin(turn),
        centre.y() + rx * Math.sin(turn) + ry * Math.cos(turn));
  }

  /** Flies the sling for a frame. */
  void fly(Flight flight) {
    ShipState ship = flight.ship();
    BodyState body = flight.body(name);
    if (!running) {
      flight.flyTo(start.x(), start.y(), 300, 0);
      if (flight.distanceTo(start.x(), start.y()) < 120 && ship.speed() < 25 && timeToGo(flight)) {
        running = true;
        frames = 0;
      }
      return;
    }
    frames++;
    // Where the body will be when the ship is there.
    Point meet = new Point(body.x(), body.y());
    for (int i = 0; i < 3; i++) {
      meet =
          bodyIn(
              body,
              Math.hypot(meet.x() - ship.x(), meet.y() - ship.y()) / Math.max(200, ship.speed()));
    }
    double far = Math.hypot(place.x() - meet.x(), place.y() - meet.y());
    double ux = (place.x() - meet.x()) / far;
    double uy = (place.y() - meet.y()) / far;
    double along = (ship.x() - meet.x()) * ux + (ship.y() - meet.y()) * uy;
    double side = -(ship.x() - meet.x()) * uy + (ship.y() - meet.y()) * ux;
    if (along > far + 300 || (frames > 300 && ship.speed() < 100)) {
      running = false;
      return;
    }
    double tx = place.x();
    double ty = place.y();
    if (along < -pass / 2) {
      double way = side < 0 ? -1 : 1;
      if (centre != null) {
        // The trailing side: against the way the body goes.
        way = -uy * body.velocityX() + ux * body.velocityY() > 0 ? -1 : 1;
      }
      tx = meet.x() - uy * way * pass;
      ty = meet.y() + ux * way * pass;
    }
    double distance = Math.max(1, flight.distanceTo(tx, ty));
    double fast = ship.speed() + 200;
    flight.steer((tx - ship.x()) / distance * fast, (ty - ship.y()) / distance * fast, 0.5, false);
  }

  /**
   * Tells whether the run shall start now: always past a body that stands still; past one in orbit,
   * when it will stand nearest the place by the time the ship has covered the way to it.
   */
  private boolean timeToGo(Flight flight) {
    if (centre == null) {
      return true;
    }
    BodyState body = flight.body(name);
    double orbit = Math.hypot(body.x() - centre.x(), body.y() - centre.y());
    double out = Math.hypot(place.x() - centre.x(), place.y() - centre.y());
    Point nearest =
        new Point(
            centre.x() + (place.x() - centre.x()) / out * orbit,
            centre.y() + (place.y() - centre.y()) / out * orbit);
    double seconds = flight.secondsToCover(flight.distanceTo(nearest.x(), nearest.y()));
    Point then = bodyIn(body, seconds);
    // Within a quarter of a second of the body's way round.
    double step = Math.hypot(body.velocityX(), body.velocityY()) * 0.25;
    return Math.hypot(then.x() - nearest.x(), then.y() - nearest.y()) < step;
  }
}
