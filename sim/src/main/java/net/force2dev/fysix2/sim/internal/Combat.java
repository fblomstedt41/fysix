package net.force2dev.fysix2.sim.internal;

import java.util.List;
import net.force2dev.fysix2.format.api.ShipDef;
import net.force2dev.fysix2.format.api.WeaponDef;
import net.force2dev.fysix2.sim.api.FreeBodyState;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.SimConstants;
import net.force2dev.fysix2.sim.api.SimEvent;

/**
 * Weapons and damage: firing, the flight of shots and what they hit, the shield and hull that take
 * the damage, and the energy and shield that recharge (FX_R06.01–06.09, FX_R03.08).
 */
final class Combat {

  private static final double DT = SimConstants.TICK_SECONDS;

  private final Ships ships;
  private final Shots shots;
  private final Walls walls;
  private final Bodies bodies;
  private final FreeBodies free;
  private final Gravity gravity;
  private final Rules rules;
  private final Tuning tuning;
  private final List<WeaponDef> weapons;

  /** How a destroyed ship explodes; set once the world has its waves. */
  private Explosions explosions;

  private final double[] pull = new double[2];
  private final double[] velocity = new double[2];
  private final int[] nearby;

  /** Where each ship was at the start of the step, for hits against a ship that moved. */
  final double[] startX;

  final double[] startY;

  Combat(
      Ships ships,
      Shots shots,
      Walls walls,
      Bodies bodies,
      FreeBodies free,
      Gravity gravity,
      Rules rules,
      Tuning tuning,
      List<WeaponDef> weapons) {
    this.ships = ships;
    this.shots = shots;
    this.walls = walls;
    this.bodies = bodies;
    this.free = free;
    this.gravity = gravity;
    this.rules = rules;
    this.tuning = tuning;
    this.weapons = weapons;
    this.nearby = new int[walls.edgeCount];
    this.startX = new double[ships.count];
    this.startY = new double[ships.count];
  }

  /** Notes where the ships are before they move. */
  void rememberStart() {
    for (int i = 0; i < ships.count; i++) {
      startX[i] = ships.x[i];
      startY[i] = ships.y[i];
    }
  }

  private WeaponDef primary(ShipDef ship) {
    return mounted(ship, 0);
  }

  /** The weapon a ship class carries in a mount, or null when it has none there. */
  private WeaponDef mounted(ShipDef ship, int mount) {
    if (ship.weapons().size() <= mount) {
      return null;
    }
    String id = ship.weapons().get(mount);
    for (WeaponDef weapon : weapons) {
      if (weapon.id().equals(id)) {
        return weapon;
      }
    }
    return null;
  }

  /**
   * Fires the primary weapon of every ship whose button is held and whose weapon is ready. A shot
   * leaves from the ship's centre with the ship's velocity plus the muzzle speed along the nose
   * (FX_R06.01), and moves from the next step on.
   */
  void fire(List<PlayerInput> inputs, long now, List<SimEvent> out) {
    for (int i = 0; i < ships.count; i++) {
      ShipDef ship = ships.classes[i];
      if (ship == null || ships.destroyed[i]) {
        continue;
      }
      ships.cooldown[i] = StrictMath.max(0, ships.cooldown[i] - 1);
      ships.secondCooldown[i] = StrictMath.max(0, ships.secondCooldown[i] - 1);
      if (fireForbidden(i)) {
        continue;
      }
      if (inputs.get(i).isHeld(PlayerInput.BUTTON_FIRE)
          && ships.cooldown[i] <= 0
          && fireOne(i, 0, primary(ship), now, out)) {
        ships.cooldown[i] += SimConstants.TICKS_PER_SECOND / primary(ship).fireRate();
      }
      // The second mount, such as the fighter's bomb, fires with its own button (FX_R06.04.07).
      if (inputs.get(i).isHeld(PlayerInput.BUTTON_SECONDARY)
          && ships.secondCooldown[i] <= 0
          && fireOne(i, 1, mounted(ship, 1), now, out)) {
        ships.secondCooldown[i] += SimConstants.TICKS_PER_SECOND / mounted(ship, 1).fireRate();
      }
    }
  }

  /**
   * Fires one shot of a mount's weapon if the ship can; tells whether it did. A weapon that takes
   * ammunition fires only while the rounds last (FX_R03.06).
   */
  private boolean fireOne(int i, int mount, WeaponDef weapon, long now, List<SimEvent> out) {
    if (weapon != null && weapon.laysMines()) {
      return layMine(i, mount, weapon, now, out);
    }
    if (weapon != null && weapon.firesBeam()) {
      return beam(i, mount, weapon, now, out);
    }
    // A spreader's volley fires only when all its shots fit under its most in the air
    // (FX_R06.04.02); any other weapon fires one shot.
    int volley = weapon == null ? 1 : weapon.volley();
    if (!rules.weapons
        || weapon == null
        || ships.energy[i] < weapon.energyCost()
        || ships.rounds[i][mount] < weapon.ammoCost()
        || shots.live(i, weapon) + volley > weapon.maxLive()) {
      return false;
    }
    // The round leaves the ship, which is lighter by it from now on, the recoil included.
    ships.rounds[i][mount] -= (int) weapon.ammoCost();
    double spread = volley > 1 ? StrictMath.toRadians(weapon.spread().angle()) : 0;
    for (int k = 0; k < volley; k++) {
      // Evenly over the spread, centred on the nose; one shot straight along it.
      double heading =
          volley > 1
              ? ships.heading[i] + spread * ((double) k / (volley - 1) - 0.5)
              : ships.heading[i];
      double cos = StrictMath.cos(heading);
      double sin = StrictMath.sin(heading);
      shots.add(
          ships.x[i],
          ships.y[i],
          ships.vx[i] + cos * weapon.muzzleSpeed(),
          ships.vy[i] + sin * weapon.muzzleSpeed(),
          i,
          weapon);
      // The gun recoils by the shot's momentum relative to the ship, once the shot has left
      // (FX_R05.04). A landed ship is held by the surface it sits on.
      if (!ships.landed(i)) {
        double recoil = weapon.shotMass() * weapon.muzzleSpeed() / ships.mass(i, tuning);
        ships.vx[i] -= cos * recoil;
        ships.vy[i] -= sin * recoil;
      }
    }
    ships.energy[i] -= weapon.energyCost();
    // Firing ends the protection a ship has when it comes back (FX_R02.10).
    ships.invulnerable[i] = 0;
    out.add(new SimEvent.Fired(now, i, weapon.id(), ships.x[i], ships.y[i]));
    return true;
  }

  /**
   * Fires a beam if the ship can (FX_R06.04.05): it hits at once the first wall, body, loose object
   * or ship of another team (or any, when teammates may hurt each other) on a straight line from
   * the ship's centre along the nose, within its range. Gravity does not bend it, and it pushes
   * nothing; a ship it hits takes the weapon's damage, a loose object the same. Like a shot, it
   * takes its energy and rounds, and ends the protection of a ship that came back.
   */
  private boolean beam(int i, int mount, WeaponDef weapon, long now, List<SimEvent> out) {
    if (!rules.weapons
        || ships.energy[i] < weapon.energyCost()
        || ships.rounds[i][mount] < weapon.ammoCost()) {
      return false;
    }
    ships.rounds[i][mount] -= (int) weapon.ammoCost();
    ships.energy[i] -= weapon.energyCost();
    ships.invulnerable[i] = 0;
    double px = ships.x[i];
    double py = ships.y[i];
    double dx = StrictMath.cos(ships.heading[i]) * weapon.beam().range();
    double dy = StrictMath.sin(ships.heading[i]) * weapon.beam().range();
    double first = blocked(px, py, dx, dy);
    int target = -1;
    int loose = -1;
    for (int f = 0; f < free.count; f++) {
      double t =
          Geometry.pathReachesCircle(px - free.x[f], py - free.y[f], dx, dy, free.defs[f].radius());
      if (t < first) {
        first = t;
        loose = f;
      }
    }
    for (int j = 0; j < ships.count; j++) {
      if (j == i
          || ships.classes[j] == null
          || ships.destroyed[j]
          || (!rules.friendlyFire && ships.team[j] == ships.team[i])) {
        continue;
      }
      double t =
          Geometry.pathReachesCircle(
              px - ships.x[j], py - ships.y[j], dx, dy, ships.radius(j, tuning));
      if (t < first) {
        first = t;
        target = j;
        loose = -1;
      }
    }
    int wall = blockedEdge;
    double reach = StrictMath.min(1, first);
    double endX = px + dx * reach;
    double endY = py + dy * reach;
    out.add(new SimEvent.Fired(now, i, weapon.id(), px, py));
    out.add(new SimEvent.Beamed(now, i, weapon.id(), px, py, endX, endY, target));
    if (target >= 0) {
      hurt(target, i, SimEvent.DamageCause.SHOT, weapon.damage(), endX, endY, now, out);
    } else if (loose >= 0) {
      hurtObject(loose, i, weapon.damage(), now, out);
    } else if (wall >= 0 && first <= 1 && terrain != null) {
      // A beam that ends on a wall wears it as a shot does (FX_R07.07).
      terrain.struck(wall, weapon.damage(), now, out);
    }
    return true;
  }

  /**
   * Where along a straight path from a point the first wall or body stands in the way: the share of
   * the path, 0 to 1, or infinity when nothing does.
   */
  private double blocked(double px, double py, double dx, double dy) {
    double first = Double.POSITIVE_INFINITY;
    blockedEdge = -1;
    int n =
        walls.query(
            StrictMath.min(px, px + dx),
            StrictMath.min(py, py + dy),
            StrictMath.max(px, px + dx),
            StrictMath.max(py, py + dy),
            nearby);
    for (int k = 0; k < n; k++) {
      int e = nearby[k];
      double t =
          Geometry.pathCrossesSegment(
              px, py, dx, dy, walls.ax[e], walls.ay[e], walls.bx[e], walls.by[e]);
      if (t < first) {
        first = t;
        blockedEdge = e;
      }
    }
    for (int b = 0; b < bodies.count; b++) {
      double t =
          Geometry.pathReachesCircle(
              px - bodies.x[b], py - bodies.y[b], dx, dy, bodies.defs[b].radius());
      if (t < first) {
        first = t;
        blockedEdge = -1;
      }
    }
    return first;
  }

  /**
   * Turns a seeking shot toward the nearest ship of another team than its owner's that it sees:
   * within its reach, inside its cone ahead, with no wall or body between (FX_R06.04.04). It turns
   * by at most its turn rate in the step and keeps its speed; gravity acts on it after, as on any
   * shot. Behind a body it loses its target and flies on as it was going.
   */
  private void seek(int s, WeaponDef weapon) {
    int owner = shots.owner[s];
    double vx = shots.vx[s];
    double vy = shots.vy[s];
    double speed = StrictMath.sqrt(vx * vx + vy * vy);
    if (owner < 0 || speed == 0) {
      return;
    }
    double px = shots.x[s];
    double py = shots.y[s];
    double heading = StrictMath.atan2(vy, vx);
    double cone = StrictMath.toRadians(weapon.homing().cone());
    double nearest = weapon.homing().seek() * weapon.homing().seek();
    double wanted = Double.NaN;
    for (int j = 0; j < ships.count; j++) {
      if (j == owner
          || ships.classes[j] == null
          || ships.destroyed[j]
          || ships.team[j] == ships.team[owner]) {
        continue;
      }
      double dx = ships.x[j] - px;
      double dy = ships.y[j] - py;
      double d2 = dx * dx + dy * dy;
      if (d2 >= nearest) {
        continue;
      }
      double toward = StrictMath.atan2(dy, dx);
      if (StrictMath.abs(StrictMath.IEEEremainder(toward - heading, 2 * StrictMath.PI)) > cone
          || blocked(px, py, dx, dy) <= 1) {
        continue;
      }
      nearest = d2;
      wanted = toward;
    }
    if (Double.isNaN(wanted)) {
      return;
    }
    double most = StrictMath.toRadians(weapon.homing().turnRate()) * DT;
    double turn =
        StrictMath.max(
            -most,
            StrictMath.min(most, StrictMath.IEEEremainder(wanted - heading, 2 * StrictMath.PI)));
    shots.vx[s] = speed * StrictMath.cos(heading + turn);
    shots.vy[s] = speed * StrictMath.sin(heading + turn);
  }

  /** How far behind a ship's circle, in e, a mine it lays is put: clear of the ship. */
  private static final double MINE_GAP = 1;

  /**
   * Lays a mine of a mount's weapon if the ship can (FX_R06.04.06): just behind the ship. An
   * anchored mine stays where it is laid, behind the ship's motion, or behind its nose when it is
   * still; any other leaves backward along the nose at the muzzle speed, from behind the nose. It
   * is laid only where it fits, touching no wall, body or loose object, while the ship has fewer of
   * the weapon's mines lying than it allows, and while level A has room; a mine that is not laid
   * takes nothing. Laying ends the protection of a ship that came back, as firing does.
   */
  private boolean layMine(int i, int mount, WeaponDef weapon, long now, List<SimEvent> out) {
    if (!rules.weapons
        || ships.energy[i] < weapon.energyCost()
        || ships.rounds[i][mount] < weapon.ammoCost()
        || free.laidBy(i, weapon) >= weapon.maxLive()
        || free.room() <= 0) {
      return false;
    }
    double cos = StrictMath.cos(ships.heading[i]);
    double sin = StrictMath.sin(ships.heading[i]);
    double radius = tuning.mineRadius;
    double back = ships.radius(i, tuning) + radius + MINE_GAP;
    boolean anchored = weapon.mine().anchored();
    double speed = StrictMath.sqrt(ships.vx[i] * ships.vx[i] + ships.vy[i] * ships.vy[i]);
    // An anchored mine stays where it is laid: behind the ship's motion, the ship moves away from
    // it, whichever way its nose points (flight lab W6, B1). One that leaves backward along the
    // nose at the muzzle speed moves away from the ship from behind the nose.
    double behindX = anchored && speed > 0 ? ships.vx[i] / speed : cos;
    double behindY = anchored && speed > 0 ? ships.vy[i] / speed : sin;
    double x = ships.x[i] - behindX * back;
    double y = ships.y[i] - behindY * back;
    if (!clear(x, y, radius, anchored)) {
      return false;
    }
    double vx = anchored ? 0 : ships.vx[i] - cos * weapon.muzzleSpeed();
    double vy = anchored ? 0 : ships.vy[i] - sin * weapon.muzzleSpeed();
    free.layMine(x, y, vx, vy, i, ships.team[i], weapon, tuning);
    ships.rounds[i][mount] -= (int) weapon.ammoCost();
    if (!anchored && !ships.landed(i)) {
      // Pushing the mine out backward pushes the ship forward (FX_R05.04).
      double recoil = weapon.shotMass() * weapon.muzzleSpeed() / ships.mass(i, tuning);
      ships.vx[i] += cos * recoil;
      ships.vy[i] += sin * recoil;
    }
    ships.energy[i] -= weapon.energyCost();
    ships.invulnerable[i] = 0;
    out.add(new SimEvent.Fired(now, i, weapon.id(), x, y));
    return true;
  }

  /**
   * Tells whether a circle touches no wall, body or loose object; and, for an anchored mine, lies
   * in no moving body's way, as the level's check asks of the level's own (flight lab W6, B3).
   */
  private boolean clear(double x, double y, double radius, boolean anchored) {
    if (walls.contains(x, y) || walls.distanceToNearestEdge(x, y) < radius) {
      return false;
    }
    for (int b = 0; b < bodies.count; b++) {
      double dx = x - bodies.x[b];
      double dy = y - bodies.y[b];
      double reach = bodies.defs[b].radius() + radius;
      if (dx * dx + dy * dy < reach * reach || (anchored && bodies.inPathOf(b, x, y, radius))) {
        return false;
      }
    }
    for (int f = 0; f < free.count; f++) {
      double dx = x - free.x[f];
      double dy = y - free.y[f];
      double reach = free.defs[f].radius() + radius;
      if (dx * dx + dy * dy < reach * reach) {
        return false;
      }
    }
    return true;
  }

  /**
   * Moves every shot one step under gravity (FX_R05.11) and ends it where it first meets a wall, a
   * body, a loose object or a ship it can hurt, or when its life is over.
   */
  void moveShots(long now, List<SimEvent> out) {
    shots.beginWalk();
    walk(now, out);
    shots.endWalk();
  }

  private void walk(long now, List<SimEvent> out) {
    for (int s = shots.count - 1; s >= 0; s--) {
      WeaponDef weapon = shots.weapon[s];
      if (weapon.seeks()) {
        seek(s, weapon);
      }
      gravity.at(shots.x[s], shots.y[s], pull);
      velocity[0] = shots.vx[s] + pull[0] * weapon.gravityFactor() * DT;
      velocity[1] = shots.vy[s] + pull[1] * weapon.gravityFactor() * DT;
      // A shot may go as fast as the hard cap plus its muzzle speed, so that it always leaves a
      // ship at the cap (docs/adr/0035).
      double speed = StrictMath.sqrt(velocity[0] * velocity[0] + velocity[1] * velocity[1]);
      double limit = tuning.hardSpeedCap + weapon.muzzleSpeed();
      if (speed > limit) {
        velocity[0] *= limit / speed;
        velocity[1] *= limit / speed;
      }
      shots.vx[s] = velocity[0];
      shots.vy[s] = velocity[1];
      double dx = velocity[0] * DT;
      double dy = velocity[1] * DT;
      double px = shots.x[s];
      double py = shots.y[s];
      double first = Double.POSITIVE_INFINITY;
      int target = -1;
      int loose = -1;
      int wall = -1;
      int n =
          walls.query(
              StrictMath.min(px, px + dx),
              StrictMath.min(py, py + dy),
              StrictMath.max(px, px + dx),
              StrictMath.max(py, py + dy),
              nearby);
      for (int k = 0; k < n; k++) {
        int e = nearby[k];
        double t =
            Geometry.pathCrossesSegment(
                px, py, dx, dy, walls.ax[e], walls.ay[e], walls.bx[e], walls.by[e]);
        if (t < first) {
          first = t;
          wall = e;
        }
      }
      double wallFirst = first;
      double radius = weapon.shotRadius();
      for (int b = 0; b < bodies.count; b++) {
        // Measured against the body's own motion in the step.
        double rx = px - bodies.x[b];
        double ry = py - bodies.y[b];
        double t =
            Geometry.pathReachesCircle(
                rx,
                ry,
                dx - (bodies.nextX[b] - bodies.x[b]),
                dy - (bodies.nextY[b] - bodies.y[b]),
                bodies.defs[b].radius() + radius);
        first = StrictMath.min(first, t);
      }
      int from = Turrets.turretOf(shots.owner[s]);
      // A mother ship's turret's shot hits no part of its own ship (docs/adr/0084).
      int carrier = from >= 0 && motherShips != null ? motherShips.carrierOf(from) : -1;
      for (int f = 0; f < free.count; f++) {
        if (from >= 0 && free.turret[f] == from) {
          // A turret's shot leaves from its middle and does not hit the turret itself.
          continue;
        }
        if (carrier >= 0 && free.mother[f] == carrier) {
          continue;
        }
        double t =
            Geometry.pathReachesCircle(
                px - free.x[f], py - free.y[f], dx, dy, free.defs[f].radius() + radius);
        if (t < first) {
          first = t;
          loose = f;
        }
      }
      for (int i = 0; i < ships.count; i++) {
        if (!canHit(s, i)) {
          continue;
        }
        double t =
            Geometry.pathReachesCircle(
                px - startX[i],
                py - startY[i],
                dx - (ships.x[i] - startX[i]),
                dy - (ships.y[i] - startY[i]),
                ships.radius(i, tuning) + radius);
        if (t < first) {
          first = t;
          target = i;
          loose = -1;
        }
      }
      if (first <= 1) {
        double hitX = px + dx * first;
        double hitY = py + dy * first;
        if (target >= 0 && first <= 1 && loose < 0) {
          // The side the shot strikes, from where the ship's centre was as they met.
          double towardX = hitX - (startX[target] + (ships.x[target] - startX[target]) * first);
          double towardY = hitY - (startY[target] + (ships.y[target] - startY[target]) * first);
          hit(s, target, now, hitX, hitY, towardX, towardY, out);
          push(s, target);
        } else if (loose >= 0) {
          // The shot's momentum relative to the object passes to it (FX_R05.03, FX_R05.13); an
          // anchored object stays where it is.
          if (!free.anchored[loose]) {
            double share = weapon.shotMass() / free.defs[loose].mass();
            free.vx[loose] += share * (shots.vx[s] - free.vx[loose]);
            free.vy[loose] += share * (shots.vy[s] - free.vy[loose]);
          }
          // An asteroid is hurt as a ship is: the damage and the energy of the hit.
          double rvx = shots.vx[s] - free.vx[loose];
          double rvy = shots.vy[s] - free.vy[loose];
          double energy = 0.5 * weapon.shotMass() * (rvx * rvx + rvy * rvy);
          hurtObject(
              loose,
              slotOf(shots.owner[s]),
              weapon.damage() + weapon.impactDamage() * energy,
              now,
              out);
        } else if (target < 0 && wall >= 0 && first == wallFirst && terrain != null) {
          // It struck a wall: one that wears loses the shot's damage (FX_R07.07).
          terrain.struck(wall, weapon.damage(), now, out);
        }
        if (weapon.explodes() && explosions != null) {
          explosions.blast(hitX, hitY, weapon, slotOf(shots.owner[s]), now, out);
        }
        shots.remove(s);
        continue;
      }
      shots.x[s] = px + dx;
      shots.y[s] = py + dy;
      shots.age[s]++;
      if (shots.age[s] >= weapon.life() * SimConstants.TICKS_PER_SECOND) {
        // A bomb's fuse has burnt down (FX_R06.04.07).
        if (weapon.explodes() && explosions != null) {
          explosions.blast(shots.x[s], shots.y[s], weapon, slotOf(shots.owner[s]), now, out);
        }
        shots.remove(s);
      }
    }
  }

  /**
   * Passes a shot's momentum relative to the ship it hit on to that ship (FX_R05.03). A landed ship
   * is held by the surface it sits on.
   */
  private void push(int s, int i) {
    if (ships.landed(i)) {
      return;
    }
    double share = shots.weapon[s].shotMass() / ships.mass(i, tuning);
    ships.vx[i] += share * (shots.vx[s] - ships.vx[i]);
    ships.vy[i] += share * (shots.vy[s] - ships.vy[i]);
  }

  /**
   * Hurts a loose object: an asteroid, a container or a mine loses hull, and when it runs out it
   * explodes and is gone (FX_R07.03.04, FX_R05.10). An object that cannot be destroyed takes no
   * harm.
   *
   * @param by the slot of the player who hurt it, or -1
   */
  void hurtObject(int f, int by, double damage, long now, List<SimEvent> out) {
    if (!free.destructible(f) || damage <= 0) {
      return;
    }
    // A cargo takes its fragility's share; anything else all of it (FX_R07.03.12).
    double amount = damage * rules.damageFactor * free.fragility[f];
    if (free.kind[f] == FreeBodyState.Kind.PART) {
      // A mother ship's part: its team's ships spare it, and its shield takes the damage first.
      amount = motherShips.absorb(f, by, amount);
      if (!(amount > 0)) {
        return;
      }
    }
    free.hull[f] -= amount;
    if (free.hull[f] <= 0) {
      setOff(f, by, now, out);
    }
  }

  /**
   * A loose object explodes where it is and is gone: an asteroid by its mass, a container or a mine
   * by its strength (FX_R05.10). The last object takes its place.
   *
   * @param by the slot of the player it is booked on, or -1
   */
  void setOff(int f, int by, long now, List<SimEvent> out) {
    if (explosions != null) {
      explosions.object(f, by, now, out);
    }
    out.add(new SimEvent.ObjectDestroyed(now, free.defs[f].id(), free.x[f], free.y[f], by));
    if (free.kind[f] == FreeBodyState.Kind.PART) {
      motherShips.lose(f, by);
    }
    free.remove(f);
  }

  /**
   * Tells whether a shot can hurt a ship: not one that is destroyed or made of the tuning values;
   * its own only after the delay and when the rules allow it (FX_R06.08); a teammate only when the
   * rules allow it.
   */
  private boolean canHit(int s, int i) {
    if (ships.classes[i] == null || ships.destroyed[i]) {
      return false;
    }
    int from = shots.owner[s];
    if (from < 0) {
      int turret = Turrets.turretOf(from);
      if (turret < 0) {
        // An asteroid's shrapnel is no one's, and hurts anyone.
        return true;
      }
      // A turret's shot hurts a ship of the turret's team only when the rules let teammates hurt.
      int team = turrets.team(turret);
      return team < 0 || rules.friendlyFire || ships.team[i] != team;
    }
    if (from == i) {
      return rules.selfHit && shots.age[s] >= tuning.selfHitDelay * SimConstants.TICKS_PER_SECOND;
    }
    return rules.friendlyFire || ships.team[from] != ships.team[i];
  }

  /**
   * A shot hits a ship: the weapon's damage plus a share for the kinetic energy of the hit,
   * measured against the ship's own motion (FX_R06.06).
   */
  private void hit(
      int s,
      int i,
      long now,
      double x,
      double y,
      double towardX,
      double towardY,
      List<SimEvent> out) {
    WeaponDef weapon = shots.weapon[s];
    double rvx = shots.vx[s] - ships.vx[i];
    double rvy = shots.vy[s] - ships.vy[i];
    double energy = 0.5 * weapon.shotMass() * (rvx * rvx + rvy * rvy);
    double damage = weapon.damage() + weapon.impactDamage() * energy;
    // Shrapnel is no hit in the rules' sense: a wreck's or a rock's pieces hurt by their damage
    // (docs/adr/0113).
    hurt(
        i,
        slotOf(shots.owner[s]),
        SimEvent.DamageCause.SHOT,
        damage,
        x,
        y,
        towardX,
        towardY,
        now,
        out,
        rules.oneHit && !weapon.id().equals(Explosions.SHRAPNEL));
    // A hit with a shot gravity has turned is aerobatics of the one who fired it (FX_R13.05); a
    // seeking shot turns itself, so its hit is none.
    if (!weapon.seeks()) {
      Feats.hit(shots, s, i, tuning, now, out);
    }
  }

  /**
   * Hurts a ship: the shield takes the damage first and the hull what is left (FX_R06.05). When the
   * hull runs out the ship is destroyed. A player's ship of a mission that is won is not hurt (see
   * {@link Mission#spares}).
   */
  void hurt(
      int i,
      int by,
      SimEvent.DamageCause cause,
      double damage,
      double x,
      double y,
      long now,
      List<SimEvent> out) {
    hurtFrom(i, by, cause, damage, x, y, x - ships.x[i], y - ships.y[i], now, out);
  }

  /**
   * Hurts a ship from a side: as {@link #hurt}, with the direction from the ship's centre toward
   * where the hit came from, which decides the part of a shield in directions that takes it
   * (FX_R06.11, docs/adr/0114).
   */
  void hurtFrom(
      int i,
      int by,
      SimEvent.DamageCause cause,
      double damage,
      double x,
      double y,
      double towardX,
      double towardY,
      long now,
      List<SimEvent> out) {
    hurt(
        i,
        by,
        cause,
        damage,
        x,
        y,
        towardX,
        towardY,
        now,
        out,
        rules.oneHit && cause == SimEvent.DamageCause.SHOT);
  }

  /**
   * Hurts a ship; when {@code destroys}, the hurt destroys it whatever its shield and hull, as one
   * hit does under the rules (FX_R06.12, docs/adr/0113).
   */
  private void hurt(
      int i,
      int by,
      SimEvent.DamageCause cause,
      double damage,
      double x,
      double y,
      double towardX,
      double towardY,
      long now,
      List<SimEvent> out,
      boolean destroys) {
    double amount = damage * rules.damageFactor;
    if (ships.classes[i] == null
        || ships.destroyed[i]
        || ships.invulnerable[i] > 0
        || spared(i)
        || !(amount > 0)) {
      return;
    }
    if (destroys) {
      // One hit destroys, whatever the shield and the hull (FX_R06.12, docs/adr/0113).
      destroy(i, by, cause, now, out);
      return;
    }
    double shieldLoss;
    if (ships.directional(i) && fromNoSide(cause)) {
      // Damage from no side (a zone, a star's heat): each part of a shield in directions takes a
      // quarter of it, as far as it holds (docs/adr/0114).
      shieldLoss = 0;
      for (int part = 0; part < Ships.SECTORS; part++) {
        double take = StrictMath.min(ships.sectors[i][part], amount / Ships.SECTORS);
        ships.sectors[i][part] -= take;
        shieldLoss += take;
      }
    } else if (ships.directional(i)) {
      // Only the part of the shield that faces the hit takes it (FX_R06.11, docs/adr/0114).
      int part = ships.sectorFacing(i, towardX, towardY);
      shieldLoss = StrictMath.min(ships.sectors[i][part], amount);
      ships.sectors[i][part] -= shieldLoss;
    } else {
      shieldLoss = StrictMath.min(ships.shield[i], amount);
    }
    double hullLoss = StrictMath.min(ships.hull[i], amount - shieldLoss);
    ships.shield[i] -= shieldLoss;
    ships.hull[i] -= hullLoss;
    ships.sinceHurt[i] = 0;
    out.add(new SimEvent.Damaged(now, i, by, cause, shieldLoss, hullLoss, x, y));
    if (ships.hull[i] <= 0) {
      ships.hull[i] = 0;
      wreck(i, by, cause, now, out);
    }
  }

  /** Damage that surrounds a ship rather than striking one side of it: a zone, a star's heat. */
  private static boolean fromNoSide(SimEvent.DamageCause cause) {
    return cause == SimEvent.DamageCause.ZONE || cause == SimEvent.DamageCause.STAR;
  }

  /**
   * A ship hit a wall or a body: free below the threshold, then damage that grows with the speed
   * toward the surface (FX_R02.08), times the wall's material (FX_R07.06).
   *
   * @param material the wall's damage factor; 1 for a body
   * @param normalX the surface's normal at the contact, toward the ship
   */
  void impact(
      int i,
      boolean body,
      double material,
      double speed,
      double x,
      double y,
      double normalX,
      double normalY,
      long now,
      List<SimEvent> out) {
    double over = speed - tuning.wallDamageThreshold;
    if (over > 0) {
      SimEvent.DamageCause cause = body ? SimEvent.DamageCause.BODY : SimEvent.DamageCause.WALL;
      // The side that struck the surface takes it (docs/adr/0114).
      hurtFrom(
          i,
          -1,
          cause,
          over * tuning.wallDamageFactor * material,
          x,
          y,
          -normalX,
          -normalY,
          now,
          out);
    }
  }

  /**
   * Destroys a ship outright, whatever is left of its shield and hull (FX_R02.09); not a player's
   * ship of a mission that is won.
   */
  void destroy(int i, int by, SimEvent.DamageCause cause, long now, List<SimEvent> out) {
    if (ships.classes[i] == null || ships.destroyed[i] || ships.invulnerable[i] > 0 || spared(i)) {
      return;
    }
    out.add(
        new SimEvent.Damaged(
            now, i, by, cause, ships.shield[i], ships.hull[i], ships.x[i], ships.y[i]));
    ships.emptyShield(i);
    ships.hull[i] = 0;
    ships.sinceHurt[i] = 0;
    wreck(i, by, cause, now, out);
  }

  /** The match's mission, which spares the players' ships once it is won; set once it is made. */
  private Mission mission;

  /** Gives the combat the mission, which needs the combat. */
  void judgeWith(Mission mission) {
    this.mission = mission;
  }

  private boolean spared(int i) {
    return mission != null && mission.spares(i);
  }

  /**
   * The slot a shot's owner books what it does on: the ship that fired it, the gunner of the mother
   * ship whose turret fired it (FX_R03.13, docs/adr/0117), or no one (-1).
   */
  private int slotOf(int owner) {
    if (owner >= 0) {
      return owner;
    }
    int turret = Turrets.turretOf(owner);
    int carrier = turret >= 0 && motherShips != null ? motherShips.carrierOf(turret) : -1;
    return carrier >= 0 ? motherShips.gunnerOf(carrier) : -1;
  }

  /** The level's turrets, whose shots know their team. */
  private Turrets turrets;

  /** Gives the combat the turrets, which need the shots and the walls the combat has. */
  void aimWith(Turrets turrets) {
    this.turrets = turrets;
  }

  /** The level's mother ships, whose parts take damage through their shield. */
  private MotherShips motherShips;

  /** Gives the combat the mother ships, which need the turrets that need the combat. */
  void carryWith(MotherShips ships) {
    this.motherShips = ships;
  }

  /** Gives the combat its explosions, which need the waves that need the combat. */
  void explodeWith(Explosions explosions) {
    this.explosions = explosions;
  }

  /** The walls that wear, which shots and beams wear where they strike (FX_R07.07). */
  private Terrain terrain;

  /** Gives the walls that wear, which shots and beams wear where they strike. */
  void wearWith(Terrain terrain) {
    this.terrain = terrain;
  }

  /** The wall edge that {@link #blocked} found first, or -1 when a body or nothing was first. */
  private int blockedEdge = -1;

  /** The level's zones, some of which forbid firing. */
  private Zones zones;

  void forbidFireIn(Zones zones) {
    this.zones = zones;
  }

  /**
   * Tells whether a ship stands in a zone that forbids firing, where no weapon fires
   * (FX_R07.03.09), nor the shield pulse (flight-lab judge W8, B1; docs/adr/0090).
   */
  boolean fireForbidden(int i) {
    return zones != null && zones.noFire(ships.x[i], ships.y[i]);
  }

  /**
   * Takes a ship out of play: it explodes, loses a life, and comes back after the delay if it has
   * one left (FX_R02.10, FX_R09.04, FX_R06.07).
   */
  private void wreck(int i, int by, SimEvent.DamageCause cause, long now, List<SimEvent> out) {
    // The explosion starts where the ship was, with the velocity it had (FX_R06.07).
    if (explosions != null) {
      explosions.ship(i, by, now, out);
    }
    ships.destroyed[i] = true;
    // What the other parts of a shield in directions held goes with the ship (docs/adr/0114).
    ships.emptyShield(i);
    ships.landedOn[i] = Ships.NOT_LANDED;
    ships.vx[i] = 0;
    ships.vy[i] = 0;
    ships.thrust[i] = 0;
    ships.lives[i]--;
    ships.respawnIn[i] =
        ships.lives[i] > 0
            ? (int) StrictMath.round(tuning.respawnDelay * SimConstants.TICKS_PER_SECOND)
            : 0;
    out.add(new SimEvent.Destroyed(now, i, by, cause, ships.x[i], ships.y[i]));
  }

  /**
   * Recharges energy, and after a pause without damage the shield, which draws on the energy. The
   * amounts are counted with decimals, so they work at any step length (FX_R06.05).
   */
  void recharge() {
    for (int i = 0; i < ships.count; i++) {
      ShipDef ship = ships.classes[i];
      if (ship == null || ships.destroyed[i]) {
        continue;
      }
      ships.energy[i] = StrictMath.min(ship.energy(), ships.energy[i] + ship.energyRate() * DT);
      ships.sinceHurt[i] += DT;
      double full = ships.fullShield(i);
      if (ships.sinceHurt[i] >= ship.shieldDelay() && ships.shield[i] < full) {
        double add =
            StrictMath.min(
                ship.shieldRate() * DT, StrictMath.min(full - ships.shield[i], ships.energy[i]));
        ships.shield[i] += add;
        ships.energy[i] -= add;
        if (ships.directional(i)) {
          fillWeakestFirst(i, ship.shield(), add);
        }
      }
    }
  }

  /**
   * Puts recharged shield into a ship's parts, the weakest first (the first of equal ones), each up
   * to the class's shield: a part knocked out comes back before the others (docs/adr/0114).
   */
  private void fillWeakestFirst(int i, double most, double amount) {
    double left = amount;
    while (left > 0) {
      int weakest = 0;
      for (int s = 1; s < Ships.SECTORS; s++) {
        if (ships.sectors[i][s] < ships.sectors[i][weakest]) {
          weakest = s;
        }
      }
      double room = most - ships.sectors[i][weakest];
      if (!(room > 0)) {
        return;
      }
      double put = StrictMath.min(room, left);
      ships.sectors[i][weakest] += put;
      left -= put;
    }
  }
}
