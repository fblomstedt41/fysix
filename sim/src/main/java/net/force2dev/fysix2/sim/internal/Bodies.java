package net.force2dev.fysix2.sim.internal;

import java.util.List;
import net.force2dev.fysix2.format.api.BodyDef;
import net.force2dev.fysix2.format.api.OrbitDef;
import net.force2dev.fysix2.sim.api.SimConstants;

/**
 * Planets and moons. Their positions are a pure function of the tick number: a body either stands
 * still or circles a fixed point or another body (FX_R04.12).
 */
final class Bodies {

  final int count;
  final BodyDef[] defs;
  private final int[] parent;

  /** Positions at the current tick. */
  final double[] x;

  final double[] y;

  /** Positions at the next tick. */
  final double[] nextX;

  final double[] nextY;

  /** Velocity over the step from the current tick to the next, in e/s. */
  final double[] vx;

  final double[] vy;

  Bodies(List<BodyDef> bodies) {
    count = bodies.size();
    defs = bodies.toArray(new BodyDef[0]);
    parent = new int[count];
    x = new double[count];
    y = new double[count];
    nextX = new double[count];
    nextY = new double[count];
    vx = new double[count];
    vy = new double[count];
    for (int i = 0; i < count; i++) {
      parent[i] = -1;
      OrbitDef orbit = defs[i].orbit();
      if (orbit != null && orbit.around() != null) {
        for (int j = 0; j < count; j++) {
          if (defs[j].id().equals(orbit.around())) {
            parent[i] = j;
          }
        }
      }
    }
  }

  /** Computes where every body is at {@code tick} and at {@code tick + 1}. */
  void update(long tick) {
    for (int i = 0; i < count; i++) {
      x[i] = positionX(i, tick);
      y[i] = positionY(i, tick);
      nextX[i] = positionX(i, tick + 1);
      nextY[i] = positionY(i, tick + 1);
      vx[i] = (nextX[i] - x[i]) / SimConstants.TICK_SECONDS;
      vy[i] = (nextY[i] - y[i]) / SimConstants.TICK_SECONDS;
    }
  }

  double positionX(int i, long tick) {
    OrbitDef orbit = defs[i].orbit();
    if (orbit == null) {
      return defs[i].x();
    }
    double centre = parent[i] >= 0 ? positionX(parent[i], tick) : orbit.centerX();
    return centre + orbit.radius() * StrictMath.cos(angle(orbit, tick));
  }

  double positionY(int i, long tick) {
    OrbitDef orbit = defs[i].orbit();
    if (orbit == null) {
      return defs[i].y();
    }
    double centre = parent[i] >= 0 ? positionY(parent[i], tick) : orbit.centerY();
    return centre + orbit.radius() * StrictMath.sin(angle(orbit, tick));
  }

  private static double angle(OrbitDef orbit, long tick) {
    double seconds = tick * SimConstants.TICK_SECONDS;
    return StrictMath.toRadians(orbit.phaseDegrees())
        + 2.0 * StrictMath.PI * seconds / orbit.periodSeconds();
  }

  /**
   * The pull of every body in range at a point, with the bodies where they are at the current tick.
   * Writes the acceleration into {@code out[0]} and {@code out[1]}.
   */
  void gravityAt(double px, double py, double[] out) {
    double ax = 0;
    double ay = 0;
    for (int i = 0; i < count; i++) {
      double dx = x[i] - px;
      double dy = y[i] - py;
      double distance = StrictMath.sqrt(dx * dx + dy * dy);
      double pull = pull(defs[i], distance);
      if (pull > 0 && distance > 0) {
        ax += dx / distance * pull;
        ay += dy / distance * pull;
      }
    }
    out[0] = ax;
    out[1] = ay;
  }

  /**
   * The pull of one body at a distance from its centre (FX_R04.05). It equals the surface gravity
   * at and inside the surface, so it never exceeds it (FX_R04.07), falls off with the body's
   * exponent, and fades smoothly to exactly zero over the last fifth of the range (FX_R04.08).
   */
  static double pull(BodyDef body, double distance) {
    if (distance >= body.range()) {
      return 0;
    }
    double r = StrictMath.max(distance, body.radius());
    double pull = body.surfaceGravity() * StrictMath.pow(body.radius() / r, body.falloff());
    double fadeStart = body.range() * 0.8;
    if (r > fadeStart) {
      double s = (body.range() - r) / (body.range() - fadeStart);
      pull *= s * s * (3.0 - 2.0 * s);
    }
    return pull;
  }
}
