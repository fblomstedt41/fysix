package net.force2dev.fysix2.sim.internal;

import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.format.api.WeaponDef;
import net.force2dev.fysix2.sim.api.ShotState;
import net.force2dev.fysix2.sim.api.SimConstants;

/**
 * The shots in flight. A shot that ends is replaced by the last one, so the order changes, but the
 * same way every time.
 */
final class Shots {

  final double[] x = new double[SimConstants.MAX_SHOTS];
  final double[] y = new double[SimConstants.MAX_SHOTS];
  final double[] vx = new double[SimConstants.MAX_SHOTS];
  final double[] vy = new double[SimConstants.MAX_SHOTS];

  /** Steps each shot has flown; counted in whole steps so that a limit in seconds is exact. */
  final int[] age = new int[SimConstants.MAX_SHOTS];

  /** One bit for each shockwave that has pushed the shot. */
  final long[] waved = new long[SimConstants.MAX_SHOTS];

  /**
   * The way each shot flew as it was fired, in radians: how far gravity has turned it (FX_R13.05).
   */
  final double[] firstAngle = new double[SimConstants.MAX_SHOTS];

  final int[] owner = new int[SimConstants.MAX_SHOTS];
  final WeaponDef[] weapon = new WeaponDef[SimConstants.MAX_SHOTS];
  int count;

  boolean full() {
    return count == SimConstants.MAX_SHOTS;
  }

  /** A shot added while the shots are walked, waiting to join them. */
  private record Waiting(double x, double y, double vx, double vy, int owner, WeaponDef weapon) {}

  /**
   * Shots added while the shots are walked, as the shrapnel of a ship a shot destroys. Adding one
   * at once could end the oldest shot to make room and move another into its place under the walk
   * (FX_R05.16), so they wait until the walk is over.
   */
  private final List<Waiting> waiting = new ArrayList<>();

  private boolean walking;

  /** The shots are about to be walked: shots added until {@link #endWalk} wait. */
  void beginWalk() {
    walking = true;
  }

  /** The walk is over: the shots that waited are added, in the order they came. */
  void endWalk() {
    walking = false;
    for (Waiting w : waiting) {
      add(w.x(), w.y(), w.vx(), w.vy(), w.owner(), w.weapon());
    }
    waiting.clear();
  }

  /**
   * Adds a shot. When the world holds as many as it can, the oldest ends early to make room
   * (FX_R05.16); the first of equal age goes.
   */
  void add(double px, double py, double pvx, double pvy, int from, WeaponDef def) {
    if (walking) {
      waiting.add(new Waiting(px, py, pvx, pvy, from, def));
      return;
    }
    if (full()) {
      int oldest = 0;
      for (int i = 1; i < count; i++) {
        if (age[i] > age[oldest]) {
          oldest = i;
        }
      }
      remove(oldest);
    }
    x[count] = px;
    y[count] = py;
    vx[count] = pvx;
    vy[count] = pvy;
    age[count] = 0;
    waved[count] = 0;
    firstAngle[count] = StrictMath.atan2(pvy, pvx);
    owner[count] = from;
    weapon[count] = def;
    count++;
  }

  void remove(int i) {
    count--;
    x[i] = x[count];
    y[i] = y[count];
    vx[i] = vx[count];
    vy[i] = vy[count];
    age[i] = age[count];
    waved[i] = waved[count];
    firstAngle[i] = firstAngle[count];
    owner[i] = owner[count];
    weapon[i] = weapon[count];
    weapon[count] = null;
  }

  /** How many shots of a weapon a ship has in the air (FX_R06.03). */
  int live(int from, WeaponDef def) {
    int n = 0;
    for (int i = 0; i < count; i++) {
      if (owner[i] == from && weapon[i].id().equals(def.id())) {
        n++;
      }
    }
    return n;
  }

  ShotState state(int i) {
    return new ShotState(
        x[i],
        y[i],
        vx[i],
        vy[i],
        weapon[i].shotRadius(),
        // A turret's shots are no ship's: the view gives them as no one's (-1).
        StrictMath.max(-1, owner[i]),
        weapon[i].id(),
        age[i] * SimConstants.TICK_SECONDS);
  }

  long hash(long hash) {
    long h = StateHash.mix(hash, count);
    for (int i = 0; i < count; i++) {
      h = StateHash.mix(h, Double.doubleToLongBits(x[i]));
      h = StateHash.mix(h, Double.doubleToLongBits(y[i]));
      h = StateHash.mix(h, Double.doubleToLongBits(vx[i]));
      h = StateHash.mix(h, Double.doubleToLongBits(vy[i]));
      h = StateHash.mix(h, age[i]);
      h = StateHash.mix(h, Double.doubleToLongBits(firstAngle[i]));
      h = StateHash.mix(h, owner[i]);
      for (int c = 0; c < weapon[i].id().length(); c++) {
        h = StateHash.mix(h, weapon[i].id().charAt(c));
      }
    }
    return h;
  }
}
