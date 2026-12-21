package net.force2dev.fysix2.sim.internal;

import net.force2dev.fysix2.sim.api.SimConstants;

/**
 * The engine's jet (FX_R05.05): a cone behind every ship that uses its engine, whose length and
 * strength follow the engine's force. What lies in it is pushed straight back from the ship by the
 * engine's force at the nozzle, falling evenly to nothing at the cone's end, over its own mass.
 * Ships, loose objects and shots are pushed by the part of them that reaches into the cone; a
 * landed ship is held by its surface. A ship or a loose object it pushes is held to the hard cap
 * (FX_R04.15), as its move holds it, so that what is shown and what the bots see never exceeds it
 * (flight-lab judge, W9b gate, B3).
 */
final class Jets {

  private static final double DT = SimConstants.TICK_SECONDS;

  private final Ships ships;
  private final FreeBodies free;
  private final Shots shots;
  private final Tuning tuning;
  private final double[] share;

  /** A velocity being pushed, held to the hard cap. */
  private final double[] velocity = new double[2];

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
    double half = StrictMath.toRadians(tuning.jetHalfAngle);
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
        double change =
            change(nx, ny, ax, ay, range, half, ships.x[j], ships.y[j], ships.radius(j, tuning));
        if (change > 0) {
          double dv = force * change / ships.mass(j, tuning) * DT;
          velocity[0] = ships.vx[j] + ax * dv;
          velocity[1] = ships.vy[j] + ay * dv;
          SpeedLimits.cap(velocity, tuning);
          ships.vx[j] = velocity[0];
          ships.vy[j] = velocity[1];
        }
      }
      for (int f = 0; f < free.count; f++) {
        if (free.anchored[f]) {
          continue;
        }
        double change =
            change(nx, ny, ax, ay, range, half, free.x[f], free.y[f], free.defs[f].radius());
        if (change > 0) {
          double dv = force * change / free.defs[f].mass() * DT;
          velocity[0] = free.vx[f] + ax * dv;
          velocity[1] = free.vy[f] + ay * dv;
          SpeedLimits.cap(velocity, tuning);
          free.vx[f] = velocity[0];
          free.vy[f] = velocity[1];
        }
      }
      for (int s = 0; s < shots.count; s++) {
        double change =
            change(
                nx, ny, ax, ay, range, half, shots.x[s], shots.y[s], shots.weapon[s].shotRadius());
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
   * The share of the force on a round object: 1 at the nozzle, falling evenly to 0 at the cone's
   * end, by the object's nearest point; 0 when no part of it reaches into the cone. An object the
   * nozzle lies in gets the full force.
   */
  private static double change(
      double nx,
      double ny,
      double ax,
      double ay,
      double range,
      double half,
      double px,
      double py,
      double radius) {
    double rx = px - nx;
    double ry = py - ny;
    double d = StrictMath.sqrt(rx * rx + ry * ry);
    if (d <= radius) {
      return 1;
    }
    double near = d - radius;
    if (near > range) {
      return 0;
    }
    // The cone reaches the object when the angle to its centre is within the half angle plus the
    // angle the object fills seen from the nozzle.
    double cos = StrictMath.max(-1, StrictMath.min(1, (rx * ax + ry * ay) / d));
    if (StrictMath.acos(cos) > half + StrictMath.asin(radius / d)) {
      return 0;
    }
    return 1 - near / range;
  }
}
