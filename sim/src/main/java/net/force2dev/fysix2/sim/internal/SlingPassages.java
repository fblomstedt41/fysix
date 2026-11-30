package net.force2dev.fysix2.sim.internal;

import java.util.List;
import net.force2dev.fysix2.sim.api.SimEvent;

/**
 * Follows each ship's passages past the bodies that give a slingshot bonus, and gives the bonus
 * when the ship leaves a body's near zone (FX_R04.14).
 */
final class SlingPassages {

  /** The near zone of a body reaches two surface radii out from its surface (FX_R04.14). */
  private static final double NEAR_ZONE_RADII = 3.0;

  // Per ship and body: whether the ship is inside the near zone, how fast it came in, how far
  // around it has gone, its last angle around the body, and whether it touched the body.
  private final boolean[][] inside;
  private final double[][] entrySpeed;
  private final double[][] swept;
  private final double[][] angle;
  private final boolean[][] spoiled;

  /** Whether the rules let bodies give their bonus at all. */
  private final boolean slingOn;

  SlingPassages(int ships, int bodies, boolean slingOn) {
    this.slingOn = slingOn;
    inside = new boolean[ships][bodies];
    entrySpeed = new double[ships][bodies];
    swept = new double[ships][bodies];
    angle = new double[ships][bodies];
    spoiled = new boolean[ships][bodies];
  }

  /**
   * Forgets every passage of a ship, as when it is destroyed: it comes back somewhere else and has
   * passed nothing.
   */
  void forget(int i) {
    for (int b = 0; b < inside[i].length; b++) {
      inside[i][b] = false;
      spoiled[i][b] = false;
      swept[i][b] = 0;
    }
  }

  /**
   * Gives the bonus when ship {@code i} leaves a body's near zone: a share of its speed, in its
   * direction of travel, in proportion to how far around the body it went, at most half way. Once
   * per passage; only for a ship that came in at half the body's escape speed or more, and that did
   * not touch the body.
   *
   * @param touched the index of a body the ship touched or sits on in this step, or a negative
   *     number
   */
  void follow(int i, long now, int touched, Ships ships, Bodies bodies, List<SimEvent> out) {
    for (int b = 0; b < bodies.count; b++) {
      double bonus = slingOn ? bodies.defs[b].slingBonus() : 0;
      if (bonus <= 0) {
        continue;
      }
      double dx = ships.x[i] - bodies.nextX[b];
      double dy = ships.y[i] - bodies.nextY[b];
      boolean in =
          dx * dx + dy * dy
              < NEAR_ZONE_RADII
                  * NEAR_ZONE_RADII
                  * bodies.defs[b].radius()
                  * bodies.defs[b].radius();
      double now0 = StrictMath.atan2(dy, dx);
      if (in && !inside[i][b]) {
        double rvx = ships.vx[i] - bodies.vx[b];
        double rvy = ships.vy[i] - bodies.vy[b];
        entrySpeed[i][b] = StrictMath.sqrt(rvx * rvx + rvy * rvy);
        swept[i][b] = 0;
        spoiled[i][b] = false;
      } else if (in) {
        swept[i][b] += StrictMath.IEEEremainder(now0 - angle[i][b], 2.0 * StrictMath.PI);
      } else if (inside[i][b]) {
        boolean fastEnough = entrySpeed[i][b] >= bodies.escapeSpeedFromSurface(b) / 2;
        double around = StrictMath.min(StrictMath.abs(swept[i][b]), StrictMath.PI);
        double speed = StrictMath.sqrt(ships.vx[i] * ships.vx[i] + ships.vy[i] * ships.vy[i]);
        if (fastEnough && !spoiled[i][b] && around > 0 && speed > 0) {
          double gain = bonus * speed * around / StrictMath.PI;
          ships.vx[i] += ships.vx[i] / speed * gain;
          ships.vy[i] += ships.vy[i] / speed * gain;
          out.add(
              new SimEvent.SlingBonus(
                  now, i, bodies.defs[b].id(), gain, StrictMath.toDegrees(around)));
        }
      }
      if (in && touched == b) {
        spoiled[i][b] = true;
      }
      inside[i][b] = in;
      angle[i][b] = now0;
    }
  }

  /** Adds one ship's passages to a state sum, in a fixed order. */
  long hash(long hash, int i, int bodies) {
    long h = hash;
    for (int b = 0; b < bodies; b++) {
      h = StateHash.mix(h, inside[i][b] ? 1 : 0);
      h = StateHash.mix(h, spoiled[i][b] ? 1 : 0);
      h = StateHash.mix(h, Double.doubleToLongBits(entrySpeed[i][b]));
      h = StateHash.mix(h, Double.doubleToLongBits(swept[i][b]));
      h = StateHash.mix(h, Double.doubleToLongBits(angle[i][b]));
    }
    return h;
  }
}
