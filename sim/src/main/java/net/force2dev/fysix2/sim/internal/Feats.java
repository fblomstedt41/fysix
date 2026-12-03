package net.force2dev.fysix2.sim.internal;

import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.sim.api.SimEvent;

/**
 * Recognises aerobatics (FX_R13.05) and tells of them as {@link SimEvent.Aerobatics}, for the game
 * to give points for. A sling and a lap are what a mission's goal Aerobatics asks for
 * (FX_R10.02.08): a quarter of a turn round a body within its near zone without touching it, and a
 * whole turn within its range while flying. A near pass, a curved shot and a landing on a moving
 * body have no goal of their own. A landing on a moving body is told of once until the ship has
 * been out of the body's near zone. It reads the world and changes nothing in it.
 */
final class Feats {

  private static final double TURN = 2 * StrictMath.PI;

  // Per ship and body: in the near zone, how far round it has gone there, its last angle round
  // the body, how near its hull came to the surface, and whether it touched the body.
  private final boolean[][] near;
  private final double[][] swept;
  private final double[][] angle;
  private final double[][] gap;
  private final boolean[][] touched;

  // Per ship and body: within the body's range and flying, and how far round it has gone so.
  private final boolean[][] lapIn;
  private final double[][] lapSwept;
  private final double[][] lapAngle;

  // Per ship and body: a landing on the body has been told of, and the ship has not been out of
  // the body's near zone since; a ship that hops where it stands has landed once.
  private final boolean[][] landedHere;

  /** Per ship and body: whether the ship hit the body in this step; not kept from step to step. */
  private final boolean[][] hitNow;

  Feats(int ships, int bodies) {
    near = new boolean[ships][bodies];
    swept = new double[ships][bodies];
    angle = new double[ships][bodies];
    gap = new double[ships][bodies];
    touched = new boolean[ships][bodies];
    lapIn = new boolean[ships][bodies];
    lapSwept = new double[ships][bodies];
    lapAngle = new double[ships][bodies];
    landedHere = new boolean[ships][bodies];
    hitNow = new boolean[ships][bodies];
  }

  /** Forgets what a ship was doing, as when it is destroyed: it comes back having done nothing. */
  void forget(int i) {
    for (int b = 0; b < near[i].length; b++) {
      near[i][b] = false;
      touched[i][b] = false;
      lapIn[i][b] = false;
      landedHere[i][b] = false;
      swept[i][b] = 0;
      lapSwept[i][b] = 0;
    }
  }

  /**
   * Follows every ship past and round every body after the step has moved them, and tells of a
   * sling, a near pass, a lap or a landing on a moving body.
   *
   * @param happened the step's events so far, to which the aerobatics are added
   */
  void step(long now, Ships ships, Bodies bodies, Tuning tuning, List<SimEvent> happened) {
    List<SimEvent> found = new ArrayList<>();
    for (boolean[] ship : hitNow) {
      java.util.Arrays.fill(ship, false);
    }
    for (SimEvent event : happened) {
      if (event instanceof SimEvent.Collided hit
          && hit.mover() == SimEvent.Mover.SHIP
          && hit.surface() == SimEvent.Surface.BODY) {
        int b = index(bodies, hit.surfaceId());
        if (b >= 0) {
          hitNow[hit.moverIndex()][b] = true;
        }
      }
      if (event instanceof SimEvent.Landed landed && landed.surface() == SimEvent.Surface.BODY) {
        int b = index(bodies, landed.surfaceId());
        if (moving(bodies, b) && !landedHere[landed.slot()][b]) {
          landedHere[landed.slot()][b] = true;
          found.add(
              new SimEvent.Aerobatics(
                  now, landed.slot(), SimEvent.Stunt.MOVING_LANDING, landed.surfaceId()));
        }
      }
    }
    for (int i = 0; i < ships.count; i++) {
      if (ships.destroyed[i]) {
        forget(i);
        continue;
      }
      for (int b = 0; b < bodies.count; b++) {
        follow(i, b, now, ships, bodies, tuning, found);
      }
    }
    happened.addAll(found);
  }

  private void follow(
      int i, int b, long now, Ships ships, Bodies bodies, Tuning tuning, List<SimEvent> found) {
    double radius = bodies.defs[b].radius();
    double dx = ships.x[i] - bodies.nextX[b];
    double dy = ships.y[i] - bodies.nextY[b];
    double distance = StrictMath.sqrt(dx * dx + dy * dy);
    double round = StrictMath.atan2(dy, dx);
    String id = bodies.defs[b].id();
    boolean in = distance < SlingPassages.NEAR_ZONE_RADII * radius;
    double hull = distance - radius - ships.radius(i, tuning);
    // Touched in this step: hit, or sitting on it; even in the step it came into the zone.
    boolean hit = hitNow[i][b] || ships.landedOn[i] == b;
    if (in && !near[i][b]) {
      swept[i][b] = 0;
      gap[i][b] = hull;
      touched[i][b] = hit;
    } else if (in) {
      swept[i][b] += StrictMath.IEEEremainder(round - angle[i][b], TURN);
      gap[i][b] = StrictMath.min(gap[i][b], hull);
      touched[i][b] |= hit;
    } else if (near[i][b] && !touched[i][b] && !hit) {
      if (StrictMath.abs(swept[i][b]) >= Mission.SLING_SWEEP) {
        found.add(new SimEvent.Aerobatics(now, i, SimEvent.Stunt.SLING, id));
      }
      if (gap[i][b] <= tuning.featNearPass * radius) {
        found.add(new SimEvent.Aerobatics(now, i, SimEvent.Stunt.NEAR_PASS, id));
      }
    }
    if (!in) {
      landedHere[i][b] = false;
    }
    near[i][b] = in;
    angle[i][b] = round;
    boolean lap = !ships.landed(i) && distance < bodies.defs[b].range();
    if (lap && lapIn[i][b]) {
      lapSwept[i][b] += StrictMath.IEEEremainder(round - lapAngle[i][b], TURN);
      if (StrictMath.abs(lapSwept[i][b]) >= TURN) {
        lapSwept[i][b] -= StrictMath.signum(lapSwept[i][b]) * TURN;
        found.add(new SimEvent.Aerobatics(now, i, SimEvent.Stunt.LAP, id));
      }
    } else {
      lapSwept[i][b] = 0;
    }
    lapIn[i][b] = lap;
    lapAngle[i][b] = round;
  }

  /** A body's index by its id, or -1. */
  private static int index(Bodies bodies, String id) {
    for (int b = 0; b < bodies.count; b++) {
      if (bodies.defs[b].id().equals(id)) {
        return b;
      }
    }
    return -1;
  }

  /** Tells whether a body moves: it has an orbit that runs. */
  private static boolean moving(Bodies bodies, int b) {
    return b >= 0 && bodies.defs[b].orbit() != null && (bodies.vx[b] != 0 || bodies.vy[b] != 0);
  }

  /**
   * Tells of a hit with a curved shot (FX_R13.05): a shot of a ship that hits another ship after
   * gravity has turned it by at least {@code feat.curveDegrees} since it was fired.
   *
   * @param s the shot
   * @param target the slot of the ship it hit
   */
  static void hit(Shots shots, int s, int target, Tuning tuning, long now, List<SimEvent> out) {
    int owner = shots.owner[s];
    if (owner < 0 || owner == target) {
      return;
    }
    double turned =
        StrictMath.abs(
            StrictMath.IEEEremainder(
                StrictMath.atan2(shots.vy[s], shots.vx[s]) - shots.firstAngle[s], TURN));
    if (turned >= tuning.featCurve) {
      out.add(new SimEvent.Aerobatics(now, owner, SimEvent.Stunt.CURVED_SHOT, ""));
    }
  }

  /** Adds what every ship is doing round every body to a state sum, in a fixed order. */
  long hash(long hash) {
    long h = hash;
    for (int i = 0; i < near.length; i++) {
      for (int b = 0; b < near[i].length; b++) {
        h = StateHash.mix(h, near[i][b] ? 1 : 0);
        h = StateHash.mix(h, touched[i][b] ? 1 : 0);
        h = StateHash.mix(h, Double.doubleToLongBits(swept[i][b]));
        h = StateHash.mix(h, Double.doubleToLongBits(angle[i][b]));
        h = StateHash.mix(h, Double.doubleToLongBits(gap[i][b]));
        h = StateHash.mix(h, lapIn[i][b] ? 1 : 0);
        h = StateHash.mix(h, Double.doubleToLongBits(lapSwept[i][b]));
        h = StateHash.mix(h, Double.doubleToLongBits(lapAngle[i][b]));
        h = StateHash.mix(h, landedHere[i][b] ? 1 : 0);
      }
    }
    return h;
  }
}
