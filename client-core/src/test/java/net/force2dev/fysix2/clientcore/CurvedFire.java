package net.force2dev.fysix2.clientcore;

import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.format.api.BodyDef;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.format.api.WeaponDef;
import net.force2dev.fysix2.format.api.ZoneDef;

/**
 * Scripted fire at a target that lies behind a body, with shots bent round the body by its gravity
 * (FX_R05.11): the ship flies to a stand in the body's shadow, near the shadow's edge, where the
 * straight line to the target only just cuts the body; stops there; and aims with {@link
 * Flight#aim}, firing while a shot fired now would hit.
 *
 * <p>The stands are worked out from the level: along the lines from the target past the body's rim,
 * some degrees into the shadow, where the ship may fire (in no zone that forbids it), outside every
 * body's pull, so that it rests, and from which the predicted path of a shot comes to the target. A
 * stand from which the nose still finds no heading that hits is given up for the next.
 */
final class CurvedFire {

  /** How near the target's middle the predicted shot must pass for the pilot to fire, in e. */
  private static final double HIT = 6;

  private final LevelDef level;
  private final BodyDef body;
  private final WeaponDef weapon;
  private final List<Point> stands = new ArrayList<>();
  private Point target;
  private int stand;
  private boolean there;
  private int misses;

  /**
   * Fire round a body.
   *
   * @param level the level, for its zones and bodies
   * @param body the body the shots bend round
   * @param weapon the weapon fired, for its shot's speed and life
   */
  CurvedFire(LevelDef level, BodyDef body, WeaponDef weapon) {
    this.level = level;
    this.body = body;
    this.weapon = weapon;
  }

  /** Flies and fires for a frame, at a target that stands still. */
  void fly(Flight flight, double x, double y) {
    if (target == null || target.x() != x || target.y() != y) {
      target = new Point(x, y);
      stands(flight);
      stand = 0;
      there = false;
    }
    if (stands.isEmpty()) {
      return;
    }
    Point at = stands.get(stand % stands.size());
    double away = flight.distanceTo(at.x(), at.y());
    if (there && (away > 30 || flight.ship().speed() > 12)) {
      there = false;
    } else if (!there && away < 6 && flight.ship().speed() < 3) {
      there = true;
      misses = 0;
    }
    if (!there) {
      flight.flyTo(at.x(), at.y(), 250, 0);
      return;
    }
    double off = Math.abs(flight.ship().turnRate());
    double miss = flight.aim(x, y, weapon);
    if (miss < HIT) {
      flight.fire();
      misses = 0;
    } else if (off < 1e-3 && ++misses > 40) {
      // The nose has come to rest on the best heading there is, and it does not hit: the next.
      stand++;
      there = false;
    }
  }

  /** Works the stands out for the target, the nearest to the ship first. */
  private void stands(Flight flight) {
    stands.clear();
    double far = Math.hypot(body.x() - target.x(), body.y() - target.y());
    double axis = Math.atan2(body.y() - target.y(), body.x() - target.x());
    double half = Math.asin(Math.min(1, body.radius() / far));
    double reach = weapon.muzzleSpeed() * weapon.life();
    for (double inward : new double[] {6, 9, 12, 16}) {
      for (double share : new double[] {0.5, 0.42, 0.58}) {
        for (int side = -1; side <= 1; side += 2) {
          double bearing = axis + side * (half - Math.toRadians(inward));
          Point point =
              new Point(
                  target.x() + Math.cos(bearing) * reach * share,
                  target.y() + Math.sin(bearing) * reach * share);
          if (free(point) && hits(flight, point, 0, 0) && hits(flight, point, 15, 15)) {
            stands.add(point);
          }
        }
      }
    }
    stands.sort(
        (a, b) -> Double.compare(flight.distanceTo(a.x(), a.y()), flight.distanceTo(b.x(), b.y())));
  }

  /** Whether a shot from a ship at rest by a place, a little to its side, comes to the target. */
  private boolean hits(Flight flight, Point point, double sideX, double sideY) {
    for (int side = -1; side <= 1; side += 2) {
      double miss =
          flight
              .bestShot(
                  point.x() + side * sideX,
                  point.y() - side * sideY,
                  0,
                  0,
                  target.x(),
                  target.y(),
                  weapon,
                  Double.NaN)[1];
      if (miss > HIT / 3) {
        return false;
      }
    }
    return true;
  }

  /** Whether the ship can stand and fire at a place, with some room about it. */
  private boolean free(Point point) {
    for (double[] room : new double[][] {{0, 0}, {50, 0}, {-50, 0}, {0, 50}, {0, -50}}) {
      double x = point.x() + room[0];
      double y = point.y() + room[1];
      if (x < 60 || y < 60 || x > level.width() - 60 || y > level.height() - 60) {
        return false;
      }
      for (BodyDef other : level.bodies()) {
        if (Math.hypot(x - other.x(), y - other.y()) < other.range()) {
          return false;
        }
      }
      for (ZoneDef zone : level.zones()) {
        if (zone.noFire() && MissionScripts.within(zone, x, y)) {
          return false;
        }
      }
    }
    return true;
  }
}
