package net.force2dev.fysix2.sim.internal;

import java.util.List;
import net.force2dev.fysix2.format.api.WormholeDef;
import net.force2dev.fysix2.sim.api.SimConstants;
import net.force2dev.fysix2.sim.api.SimEvent;

/**
 * The level's wormholes (FX_R07.03.15, docs/adr/0115). What reaches a mouth's circle in a step
 * comes out at its pair, on the far side, with the velocity it had: as if the two circles were one
 * hole it flew through. A ship, a shot and a loose object pass; a destroyed or landed ship, a
 * mother ship and its parts, and a shot fired in the step, which has not moved yet, do not.
 *
 * <p>Nothing is remembered between steps. The step's path is taken back from where the object is,
 * by its velocity; it passes when that path comes to the mouth's circle from outside, at the first
 * mouth the path reaches. It comes out at the pair's rim, where its straight line would have left
 * the first circle on the far side, scaled to the pair's size; and goes on from there as far as it
 * had left to go in the step, if the way is clear, or stays at the rim. So it moves away from the
 * pair's centre and is not taken back in the next step. A rim it cannot come out at, in a wall or a
 * body, leaves it where it was: it does not pass. What went through is told to the world, which
 * forgets the ship's passages and the step's start (docs/adr/0115).
 */
final class Wormholes {

  private static final double DT = SimConstants.TICK_SECONDS;

  /** Where a ship, a shot or a loose object could come out: free of walls and bodies. */
  interface Room {
    /** Tells whether a circle at a place touches no wall and no body. */
    boolean fits(double x, double y, double radius);

    /** Tells whether no wall edge crosses the straight way between two places. */
    boolean clear(double fromX, double fromY, double toX, double toY);
  }

  /**
   * What is told of a ship that went through, so that what follows its path starts anew. A loose
   * object needs no telling: nothing reads where it began the step after the wormholes (the
   * architecture review of part D, round 2).
   */
  interface Moved {
    /** A ship went through. */
    void ship(int i);
  }

  private final double[] x;
  private final double[] y;
  private final double[] radius;
  private final int[] pair;
  private final String[] id;
  private final Ships ships;
  private final FreeBodies free;
  private final Shots shots;
  private final Tethers tethers;
  private final Tuning tuning;
  private final Room room;
  private final Moved moved;

  /** Where the last object to pass came out: x, y. */
  private final double[] out = new double[2];

  Wormholes(
      List<WormholeDef> defs,
      Ships ships,
      FreeBodies free,
      Shots shots,
      Tethers tethers,
      Tuning tuning,
      Room room,
      Moved moved) {
    int n = defs.size();
    this.x = new double[n];
    this.y = new double[n];
    this.radius = new double[n];
    this.pair = new int[n];
    this.id = new String[n];
    for (int m = 0; m < n; m++) {
      WormholeDef def = defs.get(m);
      x[m] = def.x();
      y[m] = def.y();
      radius[m] = def.radius();
      id[m] = def.id();
    }
    for (int m = 0; m < n; m++) {
      pair[m] = -1;
      for (int o = 0; o < n; o++) {
        if (defs.get(o).id().equals(defs.get(m).pair())) {
          pair[m] = o;
        }
      }
    }
    this.ships = ships;
    this.free = free;
    this.shots = shots;
    this.tethers = tethers;
    this.tuning = tuning;
    this.room = room;
    this.moved = moved;
  }

  /** Lets what reached a mouth in the step come out at its pair. */
  void step(long now, List<SimEvent> events) {
    if (x.length == 0) {
      return;
    }
    for (int i = 0; i < ships.count; i++) {
      if (ships.destroyed[i] || ships.landed(i)) {
        continue;
      }
      double r = ships.radius(i, tuning);
      double fromX = ships.x[i];
      double fromY = ships.y[i];
      int m = passes(fromX, fromY, ships.vx[i], ships.vy[i], r);
      if (m >= 0) {
        ships.x[i] = out[0];
        ships.y[i] = out[1];
        // A tether does not reach through a wormhole: it snaps at the mouth.
        tethers.snap(i, now, events);
        moved.ship(i);
        events.add(
            new SimEvent.WentThrough(
                now, SimEvent.Mover.SHIP, i, r, id[m], id[pair[m]], fromX, fromY, out[0], out[1]));
      }
    }
    for (int f = 0; f < free.count; f++) {
      if (free.mother[f] >= 0) {
        // A mother ship's part moves with its ship, which does not pass.
        continue;
      }
      double fromX = free.x[f];
      double fromY = free.y[f];
      double size = free.defs[f].radius();
      int m = passes(fromX, fromY, free.vx[f], free.vy[f], size);
      if (m >= 0) {
        free.x[f] = out[0];
        free.y[f] = out[1];
        if (free.tetheredBy[f] >= 0) {
          tethers.snap(free.tetheredBy[f], now, events);
        }
        events.add(
            new SimEvent.WentThrough(
                now,
                SimEvent.Mover.FREE_BODY,
                f,
                size,
                id[m],
                id[pair[m]],
                fromX,
                fromY,
                out[0],
                out[1]));
      }
    }
    for (int s = 0; s < shots.count; s++) {
      if (shots.age[s] > 0 && passes(shots.x[s], shots.y[s], shots.vx[s], shots.vy[s], 0) >= 0) {
        shots.x[s] = out[0];
        shots.y[s] = out[1];
      }
    }
  }

  /**
   * Which mouth an object at a place, moving at a velocity, passed in the step, and where it comes
   * out ({@link #out}).
   *
   * @return the mouth's index, or -1 when it passed none or could not come out
   */
  private int passes(double px, double py, double vx, double vy, double size) {
    double dx = vx * DT;
    double dy = vy * DT;
    double startX = px - dx;
    double startY = py - dy;
    int first = -1;
    double firstT = Double.POSITIVE_INFINITY;
    for (int m = 0; m < x.length; m++) {
      double t = Geometry.pathReachesCircle(startX - x[m], startY - y[m], dx, dy, radius[m]);
      // It began the step in the mouth, or never came to it; or a mouth reached earlier takes it.
      if (t > 0 && t <= 1 && t < firstT && pair[m] >= 0) {
        first = m;
        firstT = t;
      }
    }
    if (first < 0) {
      return -1;
    }
    int m = first;
    double t = firstT;
    int p = pair[m];
    double scale = radius[p] / radius[m];
    // Where it met the mouth's rim, relative to the mouth's centre, and where its line leaves the
    // circle again: the rim point mirrored across the line through the centre square to its way.
    double rimX = startX + dx * t - x[m];
    double rimY = startY + dy * t - y[m];
    double along = 2 * (rimX * dx + rimY * dy) / (dx * dx + dy * dy);
    double atX = x[p] + (rimX - along * dx) * scale;
    double atY = y[p] + (rimY - along * dy) * scale;
    if (!room.fits(atX, atY, size)) {
      return -1;
    }
    double onX = atX + dx * (1 - t);
    double onY = atY + dy * (1 - t);
    boolean goesOn = room.fits(onX, onY, size) && room.clear(atX, atY, onX, onY);
    out[0] = goesOn ? onX : atX;
    out[1] = goesOn ? onY : atY;
    return m;
  }
}
