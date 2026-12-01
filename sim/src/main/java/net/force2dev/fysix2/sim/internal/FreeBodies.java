package net.force2dev.fysix2.sim.internal;

import java.util.List;
import net.force2dev.fysix2.format.api.FreeBodyDef;
import net.force2dev.fysix2.sim.api.FreeBodyState;
import net.force2dev.fysix2.sim.api.SimConstants;

/** The loose objects: those the level starts with and those made while the game runs. */
final class FreeBodies {

  /** The simulation names the objects it makes itself with this prefix and a running number. */
  private static final String MADE_PREFIX = "nr-";

  final FreeBodyDef[] defs = new FreeBodyDef[SimConstants.MAX_FREE_BODIES];
  final double[] x = new double[SimConstants.MAX_FREE_BODIES];
  final double[] y = new double[SimConstants.MAX_FREE_BODIES];
  final double[] vx = new double[SimConstants.MAX_FREE_BODIES];
  final double[] vy = new double[SimConstants.MAX_FREE_BODIES];

  /** Whether each object was left inside a body at the end of the latest step. */
  final boolean[] crushed = new boolean[SimConstants.MAX_FREE_BODIES];

  /** What is left of each asteroid's hull; 0 for an object that cannot be destroyed. */
  final double[] hull = new double[SimConstants.MAX_FREE_BODIES];

  /** One bit for each shockwave that has pushed the object. */
  final long[] waved = new long[SimConstants.MAX_FREE_BODIES];

  int count;

  /** How many objects have been made while the game runs; numbers their names. */
  long made;

  /** How many ships share level A with the loose objects. */
  private final int ships;

  FreeBodies(List<FreeBodyDef> start, int ships) {
    this.ships = ships;
    for (FreeBodyDef def : start) {
      add(def);
    }
  }

  boolean full() {
    return count + ships >= SimConstants.MAX_LEVEL_A;
  }

  /** How many more loose objects level A has room for. */
  int room() {
    return SimConstants.MAX_LEVEL_A - ships - count;
  }

  /** Puts an object into the world; there must be room for it. */
  void add(FreeBodyDef def) {
    defs[count] = def;
    x[count] = def.x();
    y[count] = def.y();
    vx[count] = def.velocityX();
    vy[count] = def.velocityY();
    crushed[count] = false;
    hull[count] = def.hull();
    waved[count] = 0;
    count++;
  }

  /** Tells whether an object is an asteroid, which damage can destroy (FX_R07.03.04). */
  boolean destructible(int i) {
    return defs[i].hull() > 0;
  }

  /** Takes a destroyed object out of the world; the last one takes its place. */
  void remove(int i) {
    count--;
    defs[i] = defs[count];
    x[i] = x[count];
    y[i] = y[count];
    vx[i] = vx[count];
    vy[i] = vy[count];
    crushed[i] = crushed[count];
    hull[i] = hull[count];
    waved[i] = waved[count];
    defs[count] = null;
  }

  /** Makes a new object while the game runs, named by the running number. */
  void make(double px, double py, double pvx, double pvy, double radius, double mass) {
    made++;
    add(new FreeBodyDef(MADE_PREFIX + made, px, py, pvx, pvy, radius, mass));
  }

  FreeBodyState state(int i) {
    FreeBodyDef def = defs[i];
    return new FreeBodyState(
        def.id(), x[i], y[i], vx[i], vy[i], def.radius(), def.mass(), hull[i], def.shape());
  }

  /** Adds every object's state to a state sum, in a fixed order. */
  long hash(long hash) {
    long h = StateHash.mix(hash, count);
    h = StateHash.mix(h, made);
    for (int i = 0; i < count; i++) {
      h = StateHash.mix(h, crushed[i] ? 1 : 0);
      h = StateHash.mix(h, Double.doubleToLongBits(hull[i]));
      h = StateHash.mix(h, waved[i]);
      h = StateHash.mix(h, Double.doubleToLongBits(defs[i].radius()));
      h = StateHash.mix(h, Double.doubleToLongBits(defs[i].mass()));
      h = StateHash.mix(h, Double.doubleToLongBits(x[i]));
      h = StateHash.mix(h, Double.doubleToLongBits(y[i]));
      h = StateHash.mix(h, Double.doubleToLongBits(vx[i]));
      h = StateHash.mix(h, Double.doubleToLongBits(vy[i]));
    }
    return h;
  }
}
