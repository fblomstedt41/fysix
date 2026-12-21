package net.force2dev.fysix2.sim.internal;

import java.util.List;
import net.force2dev.fysix2.format.api.SpawnDef;
import net.force2dev.fysix2.sim.api.SimConstants;
import net.force2dev.fysix2.sim.api.SimEvent;

/**
 * Brings destroyed ships back: after the delay, at the slot's own start point, with everything full
 * and a while of protection (FX_R02.10). A start point that is taken gives way to the next free
 * one; when none is free, what stands on the slot's own is pushed aside (FX_R07.14), into room and
 * never into a wall or a body (FX_R04.19).
 */
final class Respawns {

  /**
   * How many directions round a place are tried, evenly spread, for room to push something aside
   * into.
   */
  private static final int DIRECTIONS = 32;

  /**
   * How far clear of the incoming ship, in e, what it pushes aside is put. The match's check asks
   * for the same room round a race's gate and a computer ship's place ({@link LevelRules}), so that
   * on a level it passes the push goes straight away.
   */
  static final double GAP = 1;

  private final Ships ships;
  private final List<SpawnDef> spawns;
  private final Walls walls;
  private final Bodies bodies;
  private final FreeBodies free;
  private final Tuning tuning;
  private final int[] nearby;
  private final double[] aside = new double[2];

  /** Which start points serve a ship's team; every point, but in a match of two teams. */
  private TeamPlay teams;

  /** Gives the respawns the team mode, whose ships come back at their teams' start points. */
  void serveBy(TeamPlay teamPlay) {
    this.teams = teamPlay;
  }

  /** The mother ships, whose hulls a ship does not come back inside (docs/adr/0084). */
  private MotherShips motherShips;

  /** Gives the respawns the mother ships, so that a start point a mother ship covers is taken. */
  void avoid(MotherShips ships) {
    this.motherShips = ships.count > 0 ? ships : null;
  }

  /** Tells whether a start point serves a ship (FX_R07.03.16). */
  private boolean serves(int spawn, int slot) {
    return teams == null || teams.serves(spawns.get(spawn), ships.team[slot]);
  }

  Respawns(
      Ships ships,
      List<SpawnDef> spawns,
      Walls walls,
      Bodies bodies,
      FreeBodies free,
      Tuning tuning) {
    this.ships = ships;
    this.spawns = spawns;
    this.walls = walls;
    this.bodies = bodies;
    this.free = free;
    this.tuning = tuning;
    this.nearby = new int[walls.edgeCount];
  }

  /** Counts down the delays and the protection, and brings back the ships whose delay is over. */
  void step(long now, boolean matchOver, List<SimEvent> out) {
    for (int i = 0; i < ships.count; i++) {
      if (ships.destroyed[i]) {
        if (motherShips != null && motherShips.aboard(i) >= 0) {
          // Aboard a mother ship: it comes back only when that ship is destroyed (FX_R03.13).
          continue;
        }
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
      // A start point a mother ship lies over is taken too, between its parts as well: a ship
      // there would come back inside its hull (docs/adr/0084).
      if (serves(candidate, i)
          && !taken(i, spawns.get(candidate), radius)
          && (motherShips == null
              || !motherShips.covers(
                  spawns.get(candidate).x(), spawns.get(candidate).y(), radius))) {
        chosen = candidate;
      }
    }
    if (chosen < 0) {
      chosen = i % spawns.size();
      // In a match of two teams the ship's own point, the first of its team's from its slot on.
      for (int k = 0; k < spawns.size() && !serves(chosen, i); k++) {
        chosen = (i + k + 1) % spawns.size();
      }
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
    ships.side[i] = 0;
    ships.sideSpin[i] = 0;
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

  /**
   * Moves the ships and loose objects on a place aside until they clear it: straight away from it
   * when there is room there, and otherwise to the nearest direction round it where there is (see
   * {@link #aside}). One with room in no direction stays where it is, and the collisions then push
   * it and the ship that came apart, as they do two ships that overlap, never into a wall (flight
   * lab W6, H1).
   */
  private void pushAside(int i, SpawnDef spawn, double radius) {
    for (int j = 0; j < ships.count; j++) {
      if (j != i && !ships.destroyed[j]) {
        double r = ships.radius(j, tuning);
        if (overlaps(spawn, radius, ships.x[j], ships.y[j], r)
            && aside(spawn, ships.x[j], ships.y[j], radius + r, r)) {
          ships.x[j] = aside[0];
          ships.y[j] = aside[1];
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
      if (overlaps(spawn, radius, free.x[f], free.y[f], r)
          && aside(spawn, free.x[f], free.y[f], radius + r, r)) {
        free.x[f] = aside[0];
        free.y[f] = aside[1];
      }
    }
  }

  /**
   * Finds where something of a radius at a place beside a spawn is put aside: {@link #GAP} farther
   * from the spawn than the distance, straight away from it if that place has room, and otherwise
   * in the nearest of {@link #DIRECTIONS} directions round the spawn that has, trying either side
   * in turn. A place has room when it touches no wall and no body, and no wall lies between it and
   * the spawn. The place is left in {@link #aside}.
   *
   * @return whether a place with room was found
   */
  private boolean aside(SpawnDef spawn, double x, double y, double distance, double radius) {
    double dx = x - spawn.x();
    double dy = y - spawn.y();
    double length = StrictMath.sqrt(dx * dx + dy * dy);
    if (length == 0) {
      dx = 1;
      dy = 0;
      length = 1;
    }
    double ux = dx / length;
    double uy = dy / length;
    double reach = distance + GAP;
    for (int k = 0; k < DIRECTIONS; k++) {
      // 0, +1, -1, +2, -2 … steps round, and the opposite way last.
      int turns = k % 2 == 1 ? (k + 1) / 2 : -(k / 2);
      double angle = 2 * StrictMath.PI * turns / DIRECTIONS;
      double cos = StrictMath.cos(angle);
      double sin = StrictMath.sin(angle);
      double toX = spawn.x() + (k == 0 ? ux : ux * cos - uy * sin) * reach;
      double toY = spawn.y() + (k == 0 ? uy : ux * sin + uy * cos) * reach;
      if (room(spawn, toX, toY, radius)) {
        aside[0] = toX;
        aside[1] = toY;
        return true;
      }
    }
    return false;
  }

  /**
   * Tells whether a circle at a place touches no wall and no body, and no wall lies between the
   * place and a spawn.
   */
  private boolean room(SpawnDef spawn, double x, double y, double radius) {
    if (walls.contains(x, y)
        || walls.edgeWithin(x, y, radius, nearby)
        || walls.edgeCrosses(spawn.x(), spawn.y(), x, y, nearby)) {
      return false;
    }
    for (int b = 0; b < bodies.count; b++) {
      double dx = x - bodies.x[b];
      double dy = y - bodies.y[b];
      double reach = bodies.defs[b].radius() + radius;
      if (dx * dx + dy * dy < reach * reach) {
        return false;
      }
    }
    return true;
  }
}
