package net.force2dev.fysix2.sim.internal;

import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.format.api.CargoDef;
import net.force2dev.fysix2.format.api.ContainerDef;
import net.force2dev.fysix2.format.api.FreeBodyDef;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.sim.api.SimEvent;

/**
 * Objects a level marks to be put back, and every cargo (FX_R07.13, FX_R07.15): a loose object, a
 * container or a cargo that is destroyed, caught inside a body, or gone beyond a soft edge is taken
 * out of the world and put back where it started, at rest and whole, as soon as its place is clear.
 * It comes back at the earliest in the step after it was lost, so that the mission sees the loss
 * first (FX_R10.04.37).
 */
final class Resets {

  /** What a lost object is made again from: a loose object, a container or a cargo. */
  private record Home(FreeBodyDef free, ContainerDef container, CargoDef cargo) {

    String id() {
      return free != null ? free.id() : container != null ? container.id() : cargo.id();
    }

    double x() {
      return free != null ? free.x() : container != null ? container.x() : cargo.x();
    }

    double y() {
      return free != null ? free.y() : container != null ? container.y() : cargo.y();
    }

    double radius() {
      return free != null ? free.radius() : container != null ? container.radius() : cargo.radius();
    }
  }

  private final List<Home> homes = new ArrayList<>();
  private final LevelDef level;
  private final FreeBodies free;
  private final Ships ships;
  private final Bodies bodies;
  private final Tuning tuning;
  private final boolean soft;

  /** Whether each home's object was found in the world in the step. */
  private final boolean[] present;

  /**
   * Whether each home's object was lost before the step: it is put back when its place is clear.
   */
  private final boolean[] waiting;

  /**
   * Notes the level's objects that are put back, and marks them in the world as it starts.
   *
   * @param free the loose objects, with the level's already in the world
   */
  Resets(LevelDef level, FreeBodies free, Ships ships, Bodies bodies, Tuning tuning) {
    this.level = level;
    this.free = free;
    this.ships = ships;
    this.bodies = bodies;
    this.tuning = tuning;
    this.soft = LevelDef.EDGE_SOFT.equals(level.edge());
    for (FreeBodyDef def : level.freeBodies()) {
      if (def.resets()) {
        homes.add(new Home(def, null, null));
      }
    }
    for (ContainerDef def : level.containers()) {
      if (def.resets()) {
        homes.add(new Home(null, def, null));
      }
    }
    // A cargo is always put back: a mode or mission that has one needs it (FX_R07.13).
    for (CargoDef def : level.cargo()) {
      homes.add(new Home(null, null, def));
    }
    present = new boolean[homes.size()];
    waiting = new boolean[homes.size()];
    for (int h = 0; h < homes.size(); h++) {
      for (int f = 0; f < free.count; f++) {
        if (free.defs[f].id().equals(homes.get(h).id())) {
          free.home[f] = h;
        }
      }
    }
  }

  /**
   * Puts back what was lost before this step and whose place is clear, then takes out of the world
   * what is lost now, to be put back from the next step on.
   */
  void step(long now, List<SimEvent> out) {
    if (homes.isEmpty()) {
      return;
    }
    for (int h = 0; h < homes.size(); h++) {
      if (waiting[h] && free.room() > 0 && clear(homes.get(h))) {
        putBack(h, now, out);
      }
    }
    java.util.Arrays.fill(present, false);
    // From the last index down: an object taken out is replaced by the last one, already seen.
    for (int f = free.count - 1; f >= 0; f--) {
      int h = free.home[f];
      if (h < 0) {
        continue;
      }
      if (lost(f)) {
        free.remove(f);
      } else {
        present[h] = true;
      }
    }
    for (int h = 0; h < homes.size(); h++) {
      waiting[h] = !present[h];
    }
  }

  /** Caught inside a body, or, on a level with a soft edge, beyond the field. */
  private boolean lost(int f) {
    boolean outside =
        soft
            && (free.x[f] < 0
                || free.y[f] < 0
                || free.x[f] > level.width()
                || free.y[f] > level.height());
    return free.crushed[f] || outside;
  }

  /**
   * Tells whether no ship, no loose object and no body lies where a home's object would come back.
   * A body in orbit may pass over the place: the object waits until it has passed, where it is now
   * and where it is after this step.
   */
  private boolean clear(Home home) {
    return placeClear(home.x(), home.y(), home.radius(), bodies, ships, free, tuning);
  }

  /**
   * Tells whether no ship, no loose object and no body lies over a place where an object of a
   * radius would come back; a body is asked where it is now and where it is after this step. The
   * rule of the objects put back (FX_R07.13), also for the team modes' (docs/adr/0081).
   */
  static boolean placeClear(
      double x,
      double y,
      double radius,
      Bodies bodies,
      Ships ships,
      FreeBodies free,
      Tuning tuning) {
    for (int b = 0; b < bodies.count; b++) {
      double reach = bodies.defs[b].radius() + radius;
      if (near(bodies.x[b], bodies.y[b], x, y, reach)
          || near(bodies.nextX[b], bodies.nextY[b], x, y, reach)) {
        return false;
      }
    }
    for (int i = 0; i < ships.count; i++) {
      double reach = ships.radius(i, tuning) + radius;
      if (!ships.destroyed[i] && near(ships.x[i], ships.y[i], x, y, reach)) {
        return false;
      }
    }
    for (int f = 0; f < free.count; f++) {
      if (near(free.x[f], free.y[f], x, y, free.defs[f].radius() + radius)) {
        return false;
      }
    }
    return true;
  }

  private static boolean near(double ax, double ay, double bx, double by, double reach) {
    double dx = ax - bx;
    double dy = ay - by;
    return dx * dx + dy * dy < reach * reach;
  }

  private void putBack(int h, long now, List<SimEvent> out) {
    Home home = homes.get(h);
    if (home.free() != null) {
      FreeBodyDef def = home.free();
      // At rest where it started, whatever velocity the level started it with.
      free.add(
          new FreeBodyDef(
              def.id(),
              def.x(),
              def.y(),
              0,
              0,
              def.radius(),
              def.mass(),
              def.hull(),
              def.shape(),
              def.anchored(),
              def.resets()));
    } else if (home.container() != null) {
      free.addContainer(home.container());
    } else {
      free.addCargo(home.cargo(), tuning);
    }
    free.home[free.count - 1] = h;
    waiting[h] = false;
    out.add(new SimEvent.ObjectReset(now, home.id(), home.x(), home.y()));
  }

  /** Adds what waits to be put back to a state sum; nothing for a level without such objects. */
  long hash(long hash) {
    long h = hash;
    for (int k = 0; k < homes.size(); k++) {
      h = StateHash.mix(h, waiting[k] ? 1 : 0);
    }
    if (!homes.isEmpty()) {
      for (int f = 0; f < free.count; f++) {
        h = StateHash.mix(h, free.home[f]);
      }
    }
    return h;
  }
}
