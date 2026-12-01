package net.force2dev.fysix2.sim.internal;

import net.force2dev.fysix2.sim.api.SimConstants;

/**
 * The engine's jet (FX_R05.05): a cone behind every ship that uses its engine, whose length and
 * strength follow the engine's force. What lies in it is pushed straight back from the ship by the
 * engine's force at the nozzle, falling evenly to nothing at the cone's end, over its own mass.
 * Ships, loose objects and shots are pushed; a landed ship is held by its surface.
 */
final class Jets {

  private static final double DT = SimConstants.TICK_SECONDS;

  private final Ships ships;
  private final FreeBodies free;
  private final Shots shots;
  private final Tuning tuning;
  private final double[] share;

  Jets(Ships ships, FreeBodies free, Shots shots, Tuning tuning) {
    this.ships = ships;
    this.free = free;
    this.shots = shots;
    this.tuning = tuning;
    this.share = new double[ships.count];
  }

  /** Notes how hard a ship's engine pushes this step, as a share of its full force. */
  void use(int i, double engineShare) {
    share[i] = engineShare;
  }

  /** Pushes what lies in the jets noted this step, and forgets them. */
  void push() {
    double cosHalf = StrictMath.cos(StrictMath.toRadians(tuning.jetHalfAngle));
    for (int i = 0; i < ships.count; i++) {
      if (share[i] <= 0 || ships.destroyed[i]) {
        share[i] = 0;
        continue;
      }
      double full = engineForce(i);
      double force = full * share[i];
      double range = tuning.jetRange * full / tuning.jetReferenceForce;
      double ax = -StrictMath.cos(ships.heading[i]);
      double ay = -StrictMath.sin(ships.heading[i]);
      double nx = ships.x[i] + ax * ships.radius(i, tuning);
      double ny = ships.y[i] + ay * ships.radius(i, tuning);
      for (int j = 0; j < ships.count; j++) {
        if (j == i || ships.destroyed[j] || ships.landed(j)) {
          continue;
        }
        double change = change(nx, ny, ax, ay, range, cosHalf, ships.x[j], ships.y[j]);
        if (change > 0) {
          double dv = force * change / ships.mass(j, tuning) * DT;
          ships.vx[j] += ax * dv;
          ships.vy[j] += ay * dv;
        }
      }
      for (int f = 0; f < free.count; f++) {
        double change = change(nx, ny, ax, ay, range, cosHalf, free.x[f], free.y[f]);
        if (change > 0) {
          double dv = force * change / free.defs[f].mass() * DT;
          free.vx[f] += ax * dv;
          free.vy[f] += ay * dv;
        }
      }
      for (int s = 0; s < shots.count; s++) {
        double change = change(nx, ny, ax, ay, range, cosHalf, shots.x[s], shots.y[s]);
        if (change > 0) {
          // As in a wave, a shot is pushed as if it weighed at least the least mass (0041).
          double mass = StrictMath.max(shots.weapon[s].shotMass(), tuning.waveLeastMass);
          double dv = force * change / mass * DT;
          shots.vx[s] += ax * dv;
          shots.vy[s] += ay * dv;
        }
      }
      share[i] = 0;
    }
  }

  /**
   * The engine's full force: its class's, or in the flight lab the tuning's push on a mass of 1.
   */
  private double engineForce(int i) {
    return ships.classes[i] == null ? tuning.shipThrustAccel : ships.classes[i].engineForce();
  }

  /**
   * The share of the force at a point: 1 at the nozzle, falling evenly to 0 at the cone's end, and
   * 0 outside the cone.
   */
  private static double change(
      double nx,
      double ny,
      double ax,
      double ay,
      double range,
      double cosHalf,
      double px,
      double py) {
    double rx = px - nx;
    double ry = py - ny;
    double d = StrictMath.sqrt(rx * rx + ry * ry);
    if (d == 0 || d > range || (rx * ax + ry * ay) / d < cosHalf) {
      return 0;
    }
    return 1 - d / range;
  }
}
