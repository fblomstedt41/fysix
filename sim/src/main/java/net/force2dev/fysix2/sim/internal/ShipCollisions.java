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

  private final Ships ships;
  private final Walls walls;
  private final Bodies bodies;
  private final Combat combat;
  private final Tuning tuning;

  ShipCollisions(Ships ships, Walls walls, Bodies bodies, Combat combat, Tuning tuning) {
    this.ships = ships;
    this.walls = walls;
    this.bodies = bodies;
    this.combat = combat;
    this.tuning = tuning;
  }

  /**
   * Finds every pair of ships whose paths in the step brought them together, and resolves the first
   * contact of each pair, in slot order.
   */
  void resolve(long now, List<SimEvent> out) {
    for (int a = 0; a < ships.count; a++) {
      for (int b = a + 1; b < ships.count; b++) {
        if (!ships.destroyed[a] && !ships.destroyed[b]) {
          collide(a, b, now, out);
        }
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
    if (closing >= 0) {
      return;
    }
    double ma = ships.mass(a, tuning);
    double mb = ships.mass(b, tuning);
    double impulse = -(1 + tuning.shipRestitution) * closing / (1 / ma + 1 / mb);
    ships.vx[a] += impulse / ma * nx;
    ships.vy[a] += impulse / ma * ny;
    ships.vx[b] -= impulse / mb * nx;
    ships.vy[b] -= impulse / mb * ny;
    double cx = (ax * rb + bx * ra) / (ra + rb);
    double cy = (ay * rb + by * ra) / (ra + rb);
    if (t > 0) {
      // They met during the step: from where they touched, each finishes the step with its new
      // velocity, unless that would take it into a wall or a body.
      double rest = (1 - t) * DT;
      place(a, ax + ships.vx[a] * rest, ay + ships.vy[a] * rest, ax, ay, ra);
      place(b, bx + ships.vx[b] * rest, by + ships.vy[b] * rest, bx, by, rb);
    }
    // They lay against each other from the start, as when one pushes the other: each keeps the
    // motion of its step (docs/adr/0035). Whatever overlap is left is pushed apart along the line
    // between them, the light one farther.
    separate(a, b, ra, rb, ma, mb);
    ships.landedOn[a] = Ships.NOT_LANDED;
    ships.landedOn[b] = Ships.NOT_LANDED;
    double impact = -closing;
    out.add(new SimEvent.ShipsCollided(now, a, b, cx, cy, impact));
    // In thousands, so that the tuning values are numbers the panel can show.
    double energy = 0.5 * ma * mb / (ma + mb) * impact * impact / 1000;
    double over = energy - tuning.shipDamageThreshold;
    if (over > 0) {
      double damage = over * tuning.shipDamageFactor;
      combat.hurt(a, b, SimEvent.DamageCause.SHIP, damage, cx, cy, now, out);
      combat.hurt(b, a, SimEvent.DamageCause.SHIP, damage, cx, cy, now, out);
    }
  }

  /** Pushes two ships apart along the line between them until they no longer overlap. */
  private void separate(int a, int b, double ra, double rb, double ma, double mb) {
    double nx = ships.x[a] - ships.x[b];
    double ny = ships.y[a] - ships.y[b];
    double distance = StrictMath.sqrt(nx * nx + ny * ny);
    double overlap = ra + rb - distance;
    if (overlap <= 0) {
      return;
    }
    if (distance == 0) {
      nx = 1;
      ny = 0;
    } else {
      nx /= distance;
      ny /= distance;
    }
    double ax = ships.x[a] + nx * overlap * mb / (ma + mb);
    double ay = ships.y[a] + ny * overlap * mb / (ma + mb);
    double bx = ships.x[b] - nx * overlap * ma / (ma + mb);
    double by = ships.y[b] - ny * overlap * ma / (ma + mb);
    place(a, ax, ay, ships.x[a], ships.y[a], ra);
    place(b, bx, by, ships.x[b], ships.y[b], rb);
  }

  /**
   * Moves a ship to a place, or to a second place when the first is in a wall or a body, or leaves
   * it where it is when neither is free.
   */
  private void place(int i, double x, double y, double x2, double y2, double radius) {
    if (free(x, y, radius)) {
      ships.x[i] = x;
      ships.y[i] = y;
    } else if (free(x2, y2, radius)) {
      ships.x[i] = x2;
      ships.y[i] = y2;
    }
  }

  /** Tells whether a ship fits at a place at the end of the step: no wall, no body there. */
  private boolean free(double x, double y, double radius) {
    if (walls.contains(x, y) || walls.distanceToNearestEdge(x, y) < radius) {
      return false;
    }
    for (int k = 0; k < bodies.count; k++) {
      double dx = x - bodies.nextX[k];
      double dy = y - bodies.nextY[k];
      double reach = bodies.defs[k].radius() + radius;
      if (dx * dx + dy * dy < reach * reach) {
        return false;
      }
    }
    return true;
  }
}
