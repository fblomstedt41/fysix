package net.force2dev.fysix2.sim.internal;

import java.util.List;
import net.force2dev.fysix2.sim.api.SimConstants;
import net.force2dev.fysix2.sim.api.SimEvent;

/**
 * Ships running into each other: they bounce apart by momentum and mass, so the heavy one is moved
 * less than the light one (FX_R04.20), and both are hurt by the kinetic energy of the impact above
 * a threshold (FX_R05.12).
 */
final class ShipCollisions {

  private static final double DT = SimConstants.TICK_SECONDS;

  /** Halvings in the search for how far a ship can give way; leaves under 10⁻⁹ of the distance. */
  private static final int SEARCH_STEPS = 30;

  /** Rounds of moving a place out of walls; a corner takes two. */
  private static final int SLIDE_PASSES = 4;

  /**
   * Rounds of pushing apart the ships that overlap. Pushing one pair apart can push a ship into a
   * third, so a row of ships against a wall takes several.
   */
  private static final int SEPARATION_PASSES = 8;

  private final Ships ships;
  private final Walls walls;
  private final Bodies bodies;
  private final Combat combat;
  private final Tuning tuning;
  private final int[] nearby;
  private final double[] slid = new double[2];

  ShipCollisions(Ships ships, Walls walls, Bodies bodies, Combat combat, Tuning tuning) {
    this.ships = ships;
    this.walls = walls;
    this.bodies = bodies;
    this.combat = combat;
    this.tuning = tuning;
    this.nearby = new int[walls.edgeCount];
  }

  /**
   * Finds every pair of ships whose paths in the step brought them together, and resolves the first
   * contact of each pair, in slot order. Only then pushes apart the ships that still overlap, in
   * rounds over all pairs, so that no pair's push is taken for a ship's path (docs/adr/0035).
   */
  void resolve(long now, List<SimEvent> out) {
    for (int a = 0; a < ships.count; a++) {
      for (int b = a + 1; b < ships.count; b++) {
        if (!ships.destroyed[a] && !ships.destroyed[b]) {
          collide(a, b, now, out);
        }
      }
    }
    for (int pass = 0; pass < SEPARATION_PASSES; pass++) {
      boolean moved = false;
      for (int a = 0; a < ships.count; a++) {
        for (int b = a + 1; b < ships.count; b++) {
          if (!ships.destroyed[a] && !ships.destroyed[b]) {
            moved |= separate(a, b);
          }
        }
      }
      if (!moved) {
        break;
      }
    }
  }

  private void collide(int a, int b, long now, List<SimEvent> out) {
    double ax0 = combat.startX[a];
    double ay0 = combat.startY[a];
    double bx0 = combat.startX[b];
    double by0 = combat.startY[b];
    double adx = ships.x[a] - ax0;
    double ady = ships.y[a] - ay0;
    double bdx = ships.x[b] - bx0;
    double bdy = ships.y[b] - by0;
    double ra = ships.radius(a, tuning);
    double rb = ships.radius(b, tuning);
    double t = Geometry.pathReachesCircle(ax0 - bx0, ay0 - by0, adx - bdx, ady - bdy, ra + rb);
    if (t > 1) {
      return;
    }
    // Where they touched, on each one's own path through the step.
    double ax = ax0 + adx * t;
    double ay = ay0 + ady * t;
    double bx = bx0 + bdx * t;
    double by = by0 + bdy * t;
    double nx = ax - bx;
    double ny = ay - by;
    double distance = StrictMath.sqrt(nx * nx + ny * ny);
    if (distance == 0) {
      nx = 1;
      ny = 0;
    } else {
      nx /= distance;
      ny /= distance;
    }
    double closing = (ships.vx[a] - ships.vx[b]) * nx + (ships.vy[a] - ships.vy[b]) * ny;
    double ma = ships.mass(a, tuning);
    double mb = ships.mass(b, tuning);
    if (closing >= 0) {
      // Touching without closing in, as two ships at rest against each other: no impact.
      return;
    }
    double impulse = -(1 + tuning.shipRestitution) * closing / (1 / ma + 1 / mb);
    ships.vx[a] += impulse / ma * nx;
    ships.vy[a] += impulse / ma * ny;
    ships.vx[b] -= impulse / mb * nx;
    ships.vy[b] -= impulse / mb * ny;
    double cx = (ax * rb + bx * ra) / (ra + rb);
    double cy = (ay * rb + by * ra) / (ra + rb);
    if (t > 0) {
      // They met during the step: from where they touched, each finishes the step with its new
      // velocity, unless that would take it into or through a wall, or into a body.
      double rest = (1 - t) * DT;
      place(a, ax + ships.vx[a] * rest, ay + ships.vy[a] * rest, ax, ay, ra);
      place(b, bx + ships.vx[b] * rest, by + ships.vy[b] * rest, bx, by, rb);
    }
    // They lay against each other from the start, as when one pushes the other: each keeps the
    // motion of its step (docs/adr/0035). Whatever overlap is left is pushed apart afterwards.
    ships.landedOn[a] = Ships.NOT_LANDED;
    ships.landedOn[b] = Ships.NOT_LANDED;
    double impact = -closing;
    out.add(new SimEvent.ShipsCollided(now, a, b, cx, cy, impact));
    // In thousands, so that the tuning values are numbers the panel can show.
    double energy = 0.5 * ma * mb / (ma + mb) * impact * impact / 1000;
    double over = energy - tuning.shipDamageThreshold;
    if (over > 0) {
      double damage = over * tuning.shipDamageFactor;
      // Each takes it on the side that faced the other as they met (docs/adr/0114).
      combat.hurtFrom(a, b, SimEvent.DamageCause.SHIP, damage, cx, cy, -nx, -ny, now, out);
      combat.hurtFrom(b, a, SimEvent.DamageCause.SHIP, damage, cx, cy, nx, ny, now, out);
    }
  }

  /**
   * Pushes two ships apart until they no longer overlap, the light one farther. When one cannot
   * give way, against a wall, in a corner or on a body, the other takes the rest (docs/adr/0035).
   * Tells whether either was moved.
   */
  private boolean separate(int a, int b) {
    double ra = ships.radius(a, tuning);
    double rb = ships.radius(b, tuning);
    double ma = ships.mass(a, tuning);
    double mb = ships.mass(b, tuning);
    boolean moved = giveWay(a, b, ra, rb, mb / (ma + mb));
    moved |= giveWay(b, a, rb, ra, 1);
    moved |= giveWay(a, b, ra, rb, 1);
    return moved;
  }

  /**
   * Moves ship {@code i} away from ship {@code j} by a share of their overlap, sliding along any
   * wall it lies against, or as far straight away as it fits. A ship that is moved has left the
   * surface it was landed on. Tells whether it was moved.
   */
  private boolean giveWay(int i, int j, double ri, double rj, double share) {
    double nx = ships.x[i] - ships.x[j];
    double ny = ships.y[i] - ships.y[j];
    double distance = StrictMath.sqrt(nx * nx + ny * ny);
    double overlap = ri + rj - distance;
    if (overlap <= 0) {
      return false;
    }
    if (distance == 0) {
      nx = i < j ? 1 : -1;
      ny = 0;
    } else {
      nx /= distance;
      ny /= distance;
    }
    double push = overlap * share;
    slideOut(ships.x[i] + nx * push, ships.y[i] + ny * push, ri);
    double x = slid[0];
    double y = slid[1];
    if (!fits(i, x, y, ri)) {
      double moved = 0;
      double blocked = push;
      for (int k = 0; k < SEARCH_STEPS; k++) {
        double half = (moved + blocked) / 2;
        if (fits(i, ships.x[i] + nx * half, ships.y[i] + ny * half, ri)) {
          moved = half;
        } else {
          blocked = half;
        }
      }
      x = ships.x[i] + nx * moved;
      y = ships.y[i] + ny * moved;
    }
    if (x == ships.x[i] && y == ships.y[i]) {
      return false;
    }
    ships.x[i] = x;
    ships.y[i] = y;
    ships.landedOn[i] = Ships.NOT_LANDED;
    return true;
  }

  /**
   * Moves a place out of the walls a ship there would overlap, straight away from the nearest point
   * of each, as Mover does at the end of a step; the result is left in {@link #slid}.
   */
  private void slideOut(double x, double y, double radius) {
    for (int pass = 0; pass < SLIDE_PASSES; pass++) {
      boolean moved = false;
      int n = walls.query(x - radius, y - radius, x + radius, y + radius, nearby);
      for (int k = 0; k < n; k++) {
        int e = nearby[k];
        double ex = walls.bx[e] - walls.ax[e];
        double ey = walls.by[e] - walls.ay[e];
        double lengthSquared = ex * ex + ey * ey;
        if (lengthSquared == 0) {
          continue;
        }
        double u = ((x - walls.ax[e]) * ex + (y - walls.ay[e]) * ey) / lengthSquared;
        u = StrictMath.max(0, StrictMath.min(1, u));
        double cx = walls.ax[e] + ex * u;
        double cy = walls.ay[e] + ey * u;
        double apart = distance(x, y, cx, cy);
        if (apart > 0 && apart < radius - Mover.OVERLAP_TOLERANCE) {
          x = cx + (x - cx) / apart * radius;
          y = cy + (y - cy) / apart * radius;
          moved = true;
        }
      }
      if (!moved) {
        break;
      }
    }
    slid[0] = x;
    slid[1] = y;
  }

  /**
   * Moves a ship to a place, or to a second place when the first does not fit, or leaves it where
   * it is when neither does.
   */
  private void place(int i, double x, double y, double x2, double y2, double radius) {
    if (fits(i, x, y, radius)) {
      ships.x[i] = x;
      ships.y[i] = y;
    } else if (fits(i, x2, y2, radius)) {
      ships.x[i] = x2;
      ships.y[i] = y2;
    }
  }

  /**
   * Tells whether a ship can be moved straight from where it is to a place at the end of the step:
   * no wall or body there, and no wall crossed on the way (FX_R04.18).
   */
  private boolean fits(int i, double x, double y, double radius) {
    // Mover leaves a ship lying against a wall or a body up to its tolerance inside, and rounding
    // moves it about as much. A place that deep is clear. Deeper, a ship may still move as long as
    // it goes no deeper than it already is, as along the wall it lies against; Mover pushes it
    // out when it next moves.
    double clear = radius - 2 * Mover.OVERLAP_TOLERANCE;
    if (walls.contains(x, y)) {
      return false;
    }
    double wall = walls.distanceToNearestEdge(x, y);
    if (wall < clear
        && wall < walls.distanceToNearestEdge(ships.x[i], ships.y[i]) - Mover.OVERLAP_TOLERANCE) {
      return false;
    }
    for (int k = 0; k < bodies.count; k++) {
      double there = distance(x, y, bodies.nextX[k], bodies.nextY[k]) - bodies.defs[k].radius();
      if (there < clear) {
        double now = distance(ships.x[i], ships.y[i], bodies.nextX[k], bodies.nextY[k]);
        if (there < now - bodies.defs[k].radius() - Mover.OVERLAP_TOLERANCE) {
          return false;
        }
      }
    }
    double px = ships.x[i];
    double py = ships.y[i];
    int n =
        walls.query(
            StrictMath.min(px, x),
            StrictMath.min(py, y),
            StrictMath.max(px, x),
            StrictMath.max(py, y),
            nearby);
    for (int k = 0; k < n; k++) {
      int e = nearby[k];
      double crossing =
          Geometry.pathCrossesSegment(
              px, py, x - px, y - py, walls.ax[e], walls.ay[e], walls.bx[e], walls.by[e]);
      if (crossing <= 1) {
        return false;
      }
    }
    return true;
  }

  private static double distance(double ax, double ay, double bx, double by) {
    double dx = ax - bx;
    double dy = ay - by;
    return StrictMath.sqrt(dx * dx + dy * dy);
  }
}
