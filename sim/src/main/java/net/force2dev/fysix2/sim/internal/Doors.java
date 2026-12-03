package net.force2dev.fysix2.sim.internal;

import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.format.api.DoorDef;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.format.api.WallDef;
import net.force2dev.fysix2.sim.api.DoorState;
import net.force2dev.fysix2.sim.api.SimConstants;

/**
 * The level's doors and locks (FX_R07.03.06): slabs of wall that open and close when a mission's
 * events say so (FX_R10.04.24). Opening, a door draws back into its frame end at its speed until
 * nothing is left of it; closing, it comes out again until it reaches its far end. A door that is
 * closing stops while a ship or a loose object is in its way, and goes on when the way is clear, so
 * that it never closes on anything and nothing is ever left inside it (FX_R04.19). A ship landed on
 * a door that opens lets go and falls.
 */
final class Doors {

  private static final double DT = SimConstants.TICK_SECONDS;

  /**
   * How deep a circle may lie in the place a door comes out to and still only touch it, in e: what
   * rests against a door does not hold it.
   */
  private static final double TOUCH = 1e-6;

  final int count;
  private final DoorDef[] defs;
  private final Walls walls;

  /** How much of each door's length stands out of its frame: 1 closed, 0 open. */
  private final double[] out;

  /** Whether each door is closing, or closed; false when opening, or open. */
  private final boolean[] closing;

  /** Whether each door moved in the latest step. */
  private final boolean[] moved;

  /**
   * Makes the doors, each as the level starts it: closed or open.
   *
   * @param walls the walls, whose last walls are the doors' slabs, closed, in the level's order
   */
  Doors(List<DoorDef> doors, Walls walls) {
    this.count = doors.size();
    this.defs = doors.toArray(new DoorDef[0]);
    this.walls = walls;
    this.out = new double[count];
    this.closing = new boolean[count];
    this.moved = new boolean[count];
    for (int d = 0; d < count; d++) {
      closing[d] = !defs[d].open();
      out[d] = closing[d] ? 1 : 0;
      walls.door(d, out[d]);
    }
  }

  /**
   * The slabs of doors, closed: four corners each, the first two along one side from the frame end
   * to the far end. They are walls of the standard material.
   *
   * @param doors the level's doors
   * @return one wall per door, named as the door
   */
  static List<WallDef> slabs(List<DoorDef> doors) {
    List<WallDef> slabs = new ArrayList<>();
    for (DoorDef door : doors) {
      double dx = door.toX() - door.x();
      double dy = door.toY() - door.y();
      double length = StrictMath.sqrt(dx * dx + dy * dy);
      double nx = -dy / length * door.width() / 2;
      double ny = dx / length * door.width() / 2;
      slabs.add(
          new WallDef(
              door.id(),
              List.of(
                  new Point(door.x() + nx, door.y() + ny),
                  new Point(door.toX() + nx, door.toY() + ny),
                  new Point(door.toX() - nx, door.toY() - ny),
                  new Point(door.x() - nx, door.y() - ny))));
    }
    return slabs;
  }

  /**
   * The level's walls, and its doors as walls closed, for judging where things may be placed:
   * nothing may start where a door can come, nor be put there.
   *
   * @param level the level
   * @return the walls, none of them a door that moves
   */
  static Walls placing(LevelDef level) {
    List<WallDef> all = new ArrayList<>(level.walls());
    all.addAll(slabs(level.doors()));
    return new Walls(all, level.width(), level.height());
  }

  /** The index of a door by its name, or -1. */
  int index(String id) {
    for (int d = 0; d < count; d++) {
      if (defs[d].id().equals(id)) {
        return d;
      }
    }
    return -1;
  }

  /** Sets a door opening or closing (FX_R10.04.24); it moves from the next step on. */
  void set(int d, boolean open) {
    closing[d] = !open;
  }

  /**
   * Moves every door a step toward open or closed. A closing door is held while a ship or a loose
   * object would lie in the place it comes out to.
   */
  void step(Ships ships, FreeBodies free, Tuning tuning) {
    for (int d = 0; d < count; d++) {
      double target = closing[d] ? 1 : 0;
      moved[d] = false;
      if (out[d] == target) {
        continue;
      }
      double length = length(d);
      double reach = defs[d].speed() * DT / length;
      double next =
          closing[d] ? StrictMath.min(1, out[d] + reach) : StrictMath.max(0, out[d] - reach);
      if (closing[d] && inTheWay(d, next, ships, free, tuning)) {
        continue;
      }
      if (!closing[d]) {
        letGo(d, next, ships, tuning);
      }
      out[d] = next;
      moved[d] = true;
      walls.door(d, next);
    }
  }

  private double length(int d) {
    double dx = defs[d].toX() - defs[d].x();
    double dy = defs[d].toY() - defs[d].y();
    return StrictMath.sqrt(dx * dx + dy * dy);
  }

  /** Tells whether a ship or a loose object lies in a door as far out as given. */
  private boolean inTheWay(int d, double share, Ships ships, FreeBodies free, Tuning tuning) {
    for (int i = 0; i < ships.count; i++) {
      if (!ships.destroyed[i]
          && distance(d, share, ships.x[i], ships.y[i]) < ships.radius(i, tuning) - TOUCH) {
        return true;
      }
    }
    for (int f = 0; f < free.count; f++) {
      if (distance(d, share, free.x[f], free.y[f]) < free.defs[f].radius() - TOUCH) {
        return true;
      }
    }
    return false;
  }

  /**
   * A ship landed on or against a door that opens lets go once the door draws back from under it:
   * when the door, as far out as it is going, is farther from the ship than it was. A ship that
   * stands beside the door, on the floor, stays landed (flight-lab review W7, tether, finding 2).
   */
  private void letGo(int d, double next, Ships ships, Tuning tuning) {
    for (int i = 0; i < ships.count; i++) {
      if (ships.destroyed[i] || ships.landedOn[i] != Ships.ON_WALL) {
        continue;
      }
      double now = distance(d, out[d], ships.x[i], ships.y[i]);
      if (now < ships.radius(i, tuning) + 1
          && distance(d, next, ships.x[i], ships.y[i]) > now + TOUCH) {
        ships.landedOn[i] = Ships.NOT_LANDED;
      }
    }
  }

  /**
   * The distance from a point to a door as far out as given: 0 inside it, and infinity for a door
   * that is not out at all.
   */
  private double distance(int d, double share, double px, double py) {
    if (!(share > 0)) {
      return Double.POSITIVE_INFINITY;
    }
    DoorDef door = defs[d];
    double length = length(d);
    double ux = (door.toX() - door.x()) / length;
    double uy = (door.toY() - door.y()) / length;
    double along = (px - door.x()) * ux + (py - door.y()) * uy;
    double across = StrictMath.abs(-(px - door.x()) * uy + (py - door.y()) * ux);
    double beyondEnd = StrictMath.max(-along, along - length * share);
    double beyondSide = across - door.width() / 2;
    double a = StrictMath.max(0, beyondEnd);
    double b = StrictMath.max(0, beyondSide);
    return StrictMath.sqrt(a * a + b * b);
  }

  DoorState state(int d) {
    DoorDef door = defs[d];
    return new DoorState(
        door.id(),
        door.x(),
        door.y(),
        door.toX(),
        door.toY(),
        door.width(),
        out[d],
        closing[d],
        moved[d]);
  }

  /** Adds the doors to a state sum; nothing for a level without doors. */
  long hash(long hash) {
    long h = hash;
    for (int d = 0; d < count; d++) {
      h = StateHash.mix(h, Double.doubleToLongBits(out[d]));
      h = StateHash.mix(h, closing[d] ? 1 : 0);
    }
    return h;
  }
}
