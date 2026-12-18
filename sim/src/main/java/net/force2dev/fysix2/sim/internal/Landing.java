package net.force2dev.fysix2.sim.internal;

import java.util.List;
import net.force2dev.fysix2.format.api.WallDef;
import net.force2dev.fysix2.sim.api.SimEvent;

/**
 * Coming down on a surface, sitting on it, and letting go (FX_R02.11, FX_R04.26, FX_R04.27). A
 * landed ship is not moved by the step; it sits where it landed and has the velocity of what it
 * sits on.
 */
final class Landing {

  private final Ships ships;
  private final Bodies bodies;
  private final Walls walls;
  private final List<WallDef> wallDefs;
  private final Tuning tuning;

  /** The normal of the wall each ship landed on, where it touched: the way out of its ground. */
  private final double[] groundX;

  private final double[] groundY;

  Landing(Ships ships, Bodies bodies, Walls walls, List<WallDef> wallDefs, Tuning tuning) {
    this.ships = ships;
    this.bodies = bodies;
    this.walls = walls;
    this.wallDefs = wallDefs;
    this.tuning = tuning;
    this.groundX = new double[ships.restX.length];
    this.groundY = new double[ships.restX.length];
  }

  /**
   * Tells whether the ground under a ship landed on a wall has worn away: no wall is left just
   * beyond where it touched, against the normal it landed on (FX_R07.07, docs/adr/0116). A wall
   * beside it does not hold it up. Asked only once a piece of a wall has broken off, so that a
   * level with no wall that wears plays as it did.
   */
  boolean groundIsGone(int i) {
    if (ships.landedOn[i] != Ships.ON_WALL || walls.goneCount() == 0) {
      return false;
    }
    double depth = ships.radius(i, tuning) + GROUND_DEPTH;
    return !walls.contains(
        ships.restX[i] - groundX[i] * depth, ships.restY[i] - groundY[i] * depth);
  }

  /** How far into the ground beyond its touch a landed ship's ground is looked for, in e. */
  private static final double GROUND_DEPTH = 1;

  /**
   * Adds the normals the ships on walls landed on to a state sum, on a level with a wall that
   * wears, the only one that asks them.
   */
  long hash(long hash) {
    if (walls.pieces == 0) {
      return hash;
    }
    long h = hash;
    for (int i = 0; i < groundX.length; i++) {
      if (ships.landedOn[i] == Ships.ON_WALL) {
        h = StateHash.mix(h, Double.doubleToLongBits(groundX[i]));
        h = StateHash.mix(h, Double.doubleToLongBits(groundY[i]));
      }
    }
    return h;
  }

  /** Gives a landed ship the velocity of what it sits on. */
  void rideVelocity(int i) {
    int on = ships.landedOn[i];
    ships.vx[i] = on == Ships.ON_WALL ? 0 : bodies.vx[on];
    ships.vy[i] = on == Ships.ON_WALL ? 0 : bodies.vy[on];
  }

  /**
   * Tells whether the place a landed ship will be carried to in this step is inside a wall or
   * another body than the one it sits on.
   */
  boolean placeIsTaken(int i) {
    int on = ships.landedOn[i];
    double x = on == Ships.ON_WALL ? ships.restX[i] : bodies.nextX[on] + ships.restX[i];
    double y = on == Ships.ON_WALL ? ships.restY[i] : bodies.nextY[on] + ships.restY[i];
    return placeIsTaken(on, x, y, ships.radius(i, tuning));
  }

  /**
   * Tells whether a ship sitting on {@code on} at the given place, at the next tick, would overlap
   * a wall or a body other than the one it sits on.
   */
  private boolean placeIsTaken(int on, double x, double y, double radius) {
    for (int b = 0; b < bodies.count; b++) {
      if (b == on) {
        continue;
      }
      double dx = x - bodies.nextX[b];
      double dy = y - bodies.nextY[b];
      double reach = bodies.defs[b].radius() + radius;
      if (dx * dx + dy * dy < reach * reach) {
        return true;
      }
    }
    // A ship on a wall touches that wall; only a ship riding on a body can be carried into one.
    return on != Ships.ON_WALL
        && (walls.contains(x, y) || walls.distanceToNearestEdge(x, y) < radius - 1e-9);
  }

  /** A landed ship sits where it landed and has the velocity of what it sits on (FX_R04.27). */
  void rideAlong(int i) {
    int on = ships.landedOn[i];
    if (on == Ships.ON_WALL) {
      ships.x[i] = ships.restX[i];
      ships.y[i] = ships.restY[i];
      ships.vx[i] = 0;
      ships.vy[i] = 0;
    } else {
      ships.x[i] = bodies.nextX[on] + ships.restX[i];
      ships.y[i] = bodies.nextY[on] + ships.restY[i];
      ships.vx[i] = bodies.vx[on];
      ships.vy[i] = bodies.vy[on];
    }
  }

  /**
   * Lands the ship if, in the step just moved, it met a surface slowly enough, was not sliding
   * along it faster than the limit, stood upright enough on it and did not use its engine
   * (FX_R02.11). The speed and the tilt are measured against the surface: its own velocity and its
   * normal where the ship touched (FX_R04.26).
   */
  void landIfTouchingDownSoftly(int i, Mover mover, long now, List<SimEvent> out) {
    boolean touched = mover.touchedWall || mover.touchedBody != Mover.NONE;
    if (!touched
        || ships.thrust[i] > 0
        || mover.touchSpeed > tuning.landingSpeed
        || mover.touchSlide > tuning.landingSlide) {
      // Too hard, or sliding along the surface too fast: friction has to slow it down first.
      return;
    }
    double upright =
        StrictMath.cos(ships.heading[i]) * mover.touchNormalX
            + StrictMath.sin(ships.heading[i]) * mover.touchNormalY;
    if (upright < StrictMath.cos(tuning.landingTilt)) {
      return;
    }
    // Where the ship would sit: on a wall where it touched it, on a body at the surface along the
    // contact normal. If that place is already taken by a wall or another body, the ship is caught
    // between them and does not land; it stays a moving object that is pushed aside (FX_R04.28).
    int on = mover.touchedWall ? Ships.ON_WALL : mover.touchedBody;
    double radius = ships.radius(i, tuning);
    double reach = on == Ships.ON_WALL ? 0 : bodies.defs[on].radius() + radius;
    double restX = on == Ships.ON_WALL ? mover.touchX : mover.touchNormalX * reach;
    double restY = on == Ships.ON_WALL ? mover.touchY : mover.touchNormalY * reach;
    double placeX = on == Ships.ON_WALL ? restX : bodies.nextX[on] + restX;
    double placeY = on == Ships.ON_WALL ? restY : bodies.nextY[on] + restY;
    if (placeIsTaken(on, placeX, placeY, radius)) {
      return;
    }
    ships.landedOn[i] = on;
    ships.restX[i] = restX;
    ships.restY[i] = restY;
    groundX[i] = mover.touchNormalX;
    groundY[i] = mover.touchNormalY;
    if (on == Ships.ON_WALL) {
      out.add(
          new SimEvent.Landed(
              now,
              i,
              SimEvent.Surface.WALL,
              wallDefs.get(mover.touchedWallIndex).id(),
              mover.touchSpeed));
    } else {
      out.add(
          new SimEvent.Landed(
              now, i, SimEvent.Surface.BODY, bodies.defs[on].id(), mover.touchSpeed));
    }
    rideAlong(i);
  }
}
