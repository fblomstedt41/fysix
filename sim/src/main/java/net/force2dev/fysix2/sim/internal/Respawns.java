package net.force2dev.fysix2.sim.internal;

import java.util.List;
import net.force2dev.fysix2.format.api.SpawnDef;
import net.force2dev.fysix2.sim.api.SimConstants;
import net.force2dev.fysix2.sim.api.SimEvent;

/**
 * Brings destroyed ships back: after the delay, at the slot's own start point, with everything full
 * and a while of protection (FX_R02.10). A start point that is taken gives way to the next free
 * one; when none is free, what stands on the slot's own is pushed aside (FX_R07.14).
 */
final class Respawns {

  private final Ships ships;
  private final List<SpawnDef> spawns;
  private final Bodies bodies;
  private final FreeBodies free;
  private final Tuning tuning;

  Respawns(Ships ships, List<SpawnDef> spawns, Bodies bodies, FreeBodies free, Tuning tuning) {
    this.ships = ships;
    this.spawns = spawns;
    this.bodies = bodies;
    this.free = free;
    this.tuning = tuning;
  }

  /** Counts down the delays and the protection, and brings back the ships whose delay is over. */
  void step(long now, boolean matchOver, List<SimEvent> out) {
    for (int i = 0; i < ships.count; i++) {
      if (ships.destroyed[i]) {
        if (ships.lives[i] > 0 && !matchOver && --ships.respawnIn[i] <= 0) {
          comeBack(i, now, out);
        }
      } else if (ships.invulnerable[i] > 0) {
        ships.invulnerable[i]--;
      }
    }
  }

  /**
   * Brings a ship back at the place a checkpoint or a gate gave it, or at a start point, at rest,
   * with everything full.
   */
  void comeBack(int i, long now, List<SimEvent> out) {
    double radius = ships.radius(i, tuning);
    if (ships.placed[i]) {
      // At the place a checkpoint pad or a race's gate gave it (FX_R07.03.08, FX_R09.05).
      SpawnDef top =
          new SpawnDef(
              ships.placeX[i], ships.placeY[i], StrictMath.toDegrees(ships.placeHeading[i]));
      if (taken(i, top, radius)) {
        pushAside(i, top, radius);
      }
      place(i, top);
      out.add(new SimEvent.Respawned(now, i, -1, top.x(), top.y()));
      return;
    }
    int chosen = -1;
    for (int k = 0; k < spawns.size() && chosen < 0; k++) {
      int candidate = (i + k) % spawns.size();
      if (!taken(i, spawns.get(candidate), radius)) {
        chosen = candidate;
      }
    }
    if (chosen < 0) {
      chosen = i % spawns.size();
      pushAside(i, spawns.get(chosen), radius);
    }
    SpawnDef spawn = spawns.get(chosen);
    place(i, spawn);
    out.add(new SimEvent.Respawned(now, i, chosen, spawn.x(), spawn.y()));
  }

  /**
   * Puts a computer's ship in play at the place the level gives it, at rest and with everything
   * full (FX_R12.06); what stands there is pushed aside, as when a ship comes back. A ship of a
   * wave comes in with the protection of a ship that comes back; one in play from the start has
   * none, as the players' ships have none at the start.
   *
   * @param protect whether it comes in protected
   */
  void bringIn(int i, double x, double y, double headingDegrees, boolean protect) {
    SpawnDef at = new SpawnDef(x, y, headingDegrees);
    double radius = ships.radius(i, tuning);
    if (taken(i, at, radius)) {
      pushAside(i, at, radius);
    }
    place(i, at);
    if (!protect) {
      ships.invulnerable[i] = 0;
    }
  }

  /**
   * Puts a ship back in play at a place, at rest, with everything full and a while of protection.
   */
  private void place(int i, SpawnDef spawn) {
    ships.x[i] = spawn.x();
    ships.y[i] = spawn.y();
    ships.vx[i] = 0;
    ships.vy[i] = 0;
    ships.heading[i] = StrictMath.toRadians(spawn.headingDegrees());
    ships.turnRate[i] = 0;
    ships.thrust[i] = 0;
    ships.landedOn[i] = Ships.NOT_LANDED;
    ships.crushed[i] = false;
    ships.destroyed[i] = false;
    ships.refill(i);
    ships.invulnerable[i] =
        (int) StrictMath.round(tuning.invulnerableTime * SimConstants.TICKS_PER_SECOND);
  }

  /** Tells whether another ship, a loose object or a body is on a start point. */
  private boolean taken(int i, SpawnDef spawn, double radius) {
    for (int j = 0; j < ships.count; j++) {
      if (j != i
          && !ships.destroyed[j]
          && overlaps(spawn, radius, ships.x[j], ships.y[j], ships.radius(j, tuning))) {
        return true;
      }
    }
    for (int f = 0; f < free.count; f++) {
      if (overlaps(spawn, radius, free.x[f], free.y[f], free.defs[f].radius())) {
        return true;
      }
    }
    for (int b = 0; b < bodies.count; b++) {
      if (overlaps(spawn, radius, bodies.x[b], bodies.y[b], bodies.defs[b].radius())) {
        return true;
      }
    }
    return false;
  }

  private static boolean overlaps(SpawnDef spawn, double radius, double x, double y, double r) {
    double dx = x - spawn.x();
    double dy = y - spawn.y();
    double reach = radius + r;
    return dx * dx + dy * dy < reach * reach;
  }

  /** Moves the ships and loose objects on a start point straight away from it until they clear. */
  private void pushAside(int i, SpawnDef spawn, double radius) {
    for (int j = 0; j < ships.count; j++) {
      if (j != i && !ships.destroyed[j]) {
        double r = ships.radius(j, tuning);
        if (overlaps(spawn, radius, ships.x[j], ships.y[j], r)) {
          double[] to = away(spawn, ships.x[j], ships.y[j], radius + r);
          ships.x[j] = to[0];
          ships.y[j] = to[1];
          ships.landedOn[j] = Ships.NOT_LANDED;
        }
      }
    }
    for (int f = 0; f < free.count; f++) {
      if (free.anchored[f]) {
        // An anchored object stays; the ship is pushed out of it when the objects meet.
        continue;
      }
      double r = free.defs[f].radius();
      if (overlaps(spawn, radius, free.x[f], free.y[f], r)) {
        double[] to = away(spawn, free.x[f], free.y[f], radius + r);
        free.x[f] = to[0];
        free.y[f] = to[1];
      }
    }
  }

  private static double[] away(SpawnDef spawn, double x, double y, double distance) {
    double dx = x - spawn.x();
    double dy = y - spawn.y();
    double length = StrictMath.sqrt(dx * dx + dy * dy);
    if (length == 0) {
      dx = 1;
      dy = 0;
      length = 1;
    }
    double reach = distance + 1;
    return new double[] {spawn.x() + dx / length * reach, spawn.y() + dy / length * reach};
  }
}
