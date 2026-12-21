package net.force2dev.fysix2.sim.internal;

import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.format.api.EnemyDef;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.MotherDef;
import net.force2dev.fysix2.format.api.MotherShipDef;
import net.force2dev.fysix2.format.api.PartDef;
import net.force2dev.fysix2.format.api.PathDef;
import net.force2dev.fysix2.format.api.ShipDef;
import net.force2dev.fysix2.format.api.TurretDef;
import net.force2dev.fysix2.sim.api.Crew;
import net.force2dev.fysix2.sim.api.MotherShipState;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.SimConstants;
import net.force2dev.fysix2.sim.api.SimEvent;

/**
 * The level's mother ships (FX_R03.12, FX_R07.03.17, FX_R12.08, docs/adr/0084): large ships in
 * parts that the simulation itself moves, as it moves doors, and that no slot flies.
 *
 * <p><b>Its shape.</b> A mother ship is one rigid body whose parts are circles fixed in its frame.
 * Each part is a loose object of the kind {@code PART} while it stands: anchored, so that nothing
 * pushes it, moved by its ship each step with the ship's velocity at that point. So ships, loose
 * objects, shots, beams and shockwaves meet the parts as they meet any anchored object: a ship
 * bounces off a part by their relative velocity, a shot or a beam stops at the first part on its
 * way, a wave hurts the parts near its centre. A part's hull is its own; when it is used up the
 * part explodes as an object of its mass, with no shrapnel, and its wave spares the rest of its
 * ship.
 *
 * <p><b>Its motion.</b> Gravity, waves, shots and collisions do not move it: it holds its course by
 * its engine. It turns at its class's turn rate at most, and its velocity changes by at most its
 * acceleration, the engine's force over its mass, toward the speed its behaviour asks along its
 * nose, up to its top speed: it is sluggish. It moves only to where every part it has left lies in
 * the field, clear of every wall, of every body where the body will be after the step and of the
 * path of a body circling a centre that stands still, and of every other anchored object; when the
 * move does not fit it turns where it stands if that fits, and stops. One at the helm keeps, once
 * it has it, the room to turn round where it stands: it does not move to where the circle its parts
 * sweep as it turns would not lie as clear as each part must. Where its step would not fit, or
 * would leave that room, it slides: it takes as much of the step as runs along the edge it meets,
 * so that it follows a wall, the field's edge or a body rather than stopping at it. Should it be
 * held all the same, by something that moves or where it has no room, it steps straight away from
 * whatever touches its parts: another mother ship, a body, a wall or the field's edge; so that two
 * at the helm cannot hold each other, nor can a body, a wall or a corner hold one wedged without
 * its room. Where that step does not fit either, it goes on along its nose without the turn, or,
 * asked to turn, backs away along its tail, or goes on along its nose, to make room for the turn.
 *
 * <p><b>What each part's loss does.</b> A hull section covers what lies behind it, and its loss
 * opens the way in. A turret's loss silences that turret. While a shield generator stands, the
 * shield takes the damage of every part first and recharges after a pause, and the core takes no
 * damage at all; when the last generator is lost the shield is gone for good and the core can be
 * hurt. When the last engine is lost the ship brakes to a halt and moves and turns no more. When
 * the last hangar is lost it launches no more fighters. When the core is lost the whole ship is
 * destroyed: every part left breaks up, and the ship explodes as an object of its class's mass.
 *
 * <p><b>Its fighters.</b> While a hangar stands and fighters are left, it readies one in {@code
 * launchEvery} seconds of seeing a ship of another team within its sight, and launches it when
 * fewer of its fighters are in play than it may have: through its first standing hangar's door,
 * into the first of its slots that is free, with the mother ship's velocity. So the first comes a
 * launch's time after it first sees an enemy. A fighter hunts; the bots fly it.
 *
 * <p>Ships of the mother ship's own team do not hurt its parts, unless the rules let teammates hurt
 * each other.
 *
 * <p><b>Its crew</b> (FX_R03.13, docs/adr/0117). Two players may be aboard, out of their own ships
 * with their lives kept. The one at the helm flies it in place of its behaviour, within the same
 * sluggish limits: the throttle asks a speed along the nose, up to its top speed, so that letting
 * go brakes it to a halt; turning, or pointing, turns it at its turn rate. The one at the guns
 * turns one aim, at the fastest of its turrets' turn rates, or points it; each standing turret
 * turns toward the aim within its view and fires while the trigger is held and its barrel is on the
 * aim. When the ship is destroyed each player aboard loses a life, booked on the one who destroyed
 * the core, and comes back in a ship of its own after the delay.
 */
final class MotherShips {

  private static final double DT = SimConstants.TICK_SECONDS;

  /** How far beyond a hangar's circle and a fighter's a launched fighter comes out, in e. */
  private static final double DOOR_GAP = 4;

  /**
   * The angle by which a helm's slide along what holds it turns its step at a time, in radians: 3
   * degrees. Along a wall or a body, the first angle that fits may lie up to this much beyond the
   * wall's, so a step's slide may keep a little less of its speed than running exactly along it.
   * The field's edges are slid along exactly.
   */
  private static final double SLIDE_STEP = StrictMath.toRadians(3);

  /**
   * How many of {@link #SLIDE_STEP} a slide may turn its step, either way: to 87 degrees. A helm
   * pointed within 3 degrees of straight at a wall or a body stops rather than creeps along it.
   */
  private static final int SLIDE_STEPS = 29;

  private final MotherShipDef[] defs;
  private final ShipDef[] classes;
  private final MotherDef[] kinds;
  private final PathDef[] paths;

  /** How many mother ships the match has. */
  final int count;

  final double[] x;
  final double[] y;
  final double[] heading;
  final double[] vx;
  final double[] vy;

  /** How far each turned in the latest step, in radians. */
  private final double[] turned;

  private final double[] shield;
  private final double[] sinceHurt;
  final boolean[] destroyed;

  /** Whether each part of each mother ship is lost. */
  private final boolean[][] lost;

  /** The loose object each standing part is, found anew each step; -1 for a lost part. */
  private final int[][] body;

  /** The match's turret each part carries; -1 for a part that is no turret. */
  private final int[][] turretOf;

  /** The slot that destroyed each mother ship's core in the step, until the ship breaks up. */
  private final int[] coreBy;

  private final boolean[] coreLost;
  private final int[] waypoint;
  private final int[] way;
  private final int[] cooldown;
  private final int[] launchedCount;

  /** The slot at each ship's helm and at its guns; {@link Crew#NONE} for none. */
  private final int[] helm;

  private final int[] gunner;

  /** Where each ship's gunner aims, in radians. */
  private final double[] aim;

  /** The helm's controls in the step: turn, throttle and pointing (NaN for none). */
  private final double[] helmTurn;

  private final double[] helmThrust;
  private final double[] helmPoint;

  /** Whether any ship has a crew: only then is a crew summed. */
  private boolean crewed;

  /** The turrets the mother ships carry, as turrets of the match, after the level's. */
  private final List<TurretDef> mounted = new ArrayList<>();

  private final LevelDef level;
  private final Ships ships;
  private final FreeBodies free;
  private final Walls walls;
  private final Bodies bodies;
  private final Rules rules;
  private final Tuning tuning;
  private Turrets turrets;
  private Computers computers;
  private Waves waves;

  /**
   * Makes the level's mother ships and puts their parts into the world as loose objects.
   *
   * @param motherShips the level's mother ships; empty in the flight lab
   * @param classes the match's ship classes, which hold the mother ships'
   * @param firstTurret the match's index of the first turret a mother ship carries: the level's
   *     turrets come first
   */
  MotherShips(
      LevelDef level,
      List<MotherShipDef> motherShips,
      List<ShipDef> classes,
      int firstTurret,
      Ships ships,
      FreeBodies free,
      Walls walls,
      Bodies bodies,
      Rules rules,
      Tuning tuning) {
    this.level = level;
    this.ships = ships;
    this.free = free;
    this.walls = walls;
    this.bodies = bodies;
    this.rules = rules;
    this.tuning = tuning;
    count = motherShips.size();
    defs = motherShips.toArray(new MotherShipDef[0]);
    this.classes = new ShipDef[count];
    kinds = new MotherDef[count];
    paths = new PathDef[count];
    x = new double[count];
    y = new double[count];
    heading = new double[count];
    vx = new double[count];
    vy = new double[count];
    turned = new double[count];
    shield = new double[count];
    sinceHurt = new double[count];
    destroyed = new boolean[count];
    lost = new boolean[count][];
    body = new int[count][];
    turretOf = new int[count][];
    coreBy = new int[count];
    coreLost = new boolean[count];
    waypoint = new int[count];
    way = new int[count];
    cooldown = new int[count];
    launchedCount = new int[count];
    helm = new int[count];
    gunner = new int[count];
    aim = new double[count];
    helmTurn = new double[count];
    helmThrust = new double[count];
    helmPoint = new double[count];
    java.util.Arrays.fill(helm, Crew.NONE);
    java.util.Arrays.fill(gunner, Crew.NONE);
    for (int m = 0; m < count; m++) {
      MotherShipDef def = defs[m];
      for (ShipDef ship : classes) {
        if (ship.id().equals(def.ship())) {
          this.classes[m] = ship;
        }
      }
      kinds[m] = this.classes[m].mother();
      for (PathDef path : level.paths()) {
        if (path.id().equals(def.path())) {
          paths[m] = path;
        }
      }
      x[m] = def.x();
      y[m] = def.y();
      heading[m] = StrictMath.toRadians(def.headingDegrees());
      shield[m] = this.classes[m].shield();
      way[m] = 1;
      // Its first fighter comes a launch's time after it first sees a ship of another team.
      cooldown[m] = (int) StrictMath.round(kinds[m].launchEvery() * SimConstants.TICKS_PER_SECOND);
      List<PartDef> parts = kinds[m].parts();
      lost[m] = new boolean[parts.size()];
      body[m] = new int[parts.size()];
      turretOf[m] = new int[parts.size()];
      double area = 0;
      for (PartDef part : parts) {
        area += part.radius() * part.radius();
      }
      for (int p = 0; p < parts.size(); p++) {
        PartDef part = parts.get(p);
        double cos = StrictMath.cos(heading[m]);
        double sin = StrictMath.sin(heading[m]);
        double px = x[m] + cos * part.x() - sin * part.y();
        double py = y[m] + sin * part.x() + cos * part.y();
        String name = MotherShipDef.partName(def.id(), part.id());
        turretOf[m][p] = -1;
        if (PartDef.TURRET.equals(part.kind())) {
          turretOf[m][p] = firstTurret + mounted.size();
          mounted.add(
              new TurretDef(
                  name,
                  px,
                  py,
                  def.team(),
                  part.weapon(),
                  def.headingDegrees() + part.directionDegrees(),
                  part.fieldOfViewDegrees(),
                  part.turnRate(),
                  part.hull()));
        }
        // Its mass is its share of the class's by its area: it sizes its explosion.
        double mass = this.classes[m].mass() * part.radius() * part.radius() / area;
        free.addPart(
            name, px, py, part.radius(), mass, part.hull(), def.team(), m, p, turretOf[m][p]);
      }
    }
  }

  /** The turrets the mother ships carry, in the order of the ships and their parts. */
  List<TurretDef> turrets() {
    return List.copyOf(mounted);
  }

  /** Gives the mother ships the match's turrets, whose mounted ones they move. */
  void mountWith(Turrets matchTurrets) {
    this.turrets = matchTurrets;
  }

  /** Gives the mother ships the computer's slots, where their fighters fly, and the waves. */
  void launchWith(Computers matchComputers, Waves matchWaves) {
    this.computers = matchComputers;
    this.waves = matchWaves;
  }

  /**
   * Puts the players aboard (FX_R03.13): their own ships leave play at once, with their lives kept,
   * and come back only when their mother ship is destroyed.
   *
   * @param crews the match's crews, which the check has found sound
   */
  void crew(List<Crew> crews) {
    for (Crew c : crews) {
      int m = c.motherShip();
      helm[m] = c.helm();
      gunner[m] = c.gunner();
      aim[m] = heading[m];
      crewed = true;
      for (int slot : new int[] {c.helm(), c.gunner()}) {
        if (slot != Crew.NONE) {
          ships.destroyed[slot] = true;
          ships.landedOn[slot] = Ships.NOT_LANDED;
          ships.vx[slot] = 0;
          ships.vy[slot] = 0;
          ships.thrust[slot] = 0;
          ships.respawnIn[slot] = 0;
        }
      }
    }
  }

  /** The mother ship a player's slot is aboard, at its helm or its guns, or -1. */
  int aboard(int slot) {
    for (int m = 0; m < count; m++) {
      if (!destroyed[m] && (helm[m] == slot || gunner[m] == slot)) {
        return m;
      }
    }
    return -1;
  }

  /**
   * Takes the crews' controls for the step, before the ships move (FX_R03.13): the helm's for its
   * ship's motion, and the gunner's aim and trigger, which it gives each of its ship's turrets.
   */
  void steer(List<PlayerInput> players) {
    if (!crewed) {
      return;
    }
    for (int m = 0; m < count; m++) {
      if (destroyed[m]) {
        continue;
      }
      if (helm[m] != Crew.NONE) {
        PlayerInput input = players.get(helm[m]);
        helmTurn[m] = input.turn();
        helmThrust[m] = input.thrust();
        helmPoint[m] = input.hasAim() ? input.aimAngle() : Double.NaN;
      }
      if (gunner[m] == Crew.NONE) {
        continue;
      }
      PlayerInput input = players.get(gunner[m]);
      if (input.hasAim()) {
        aim[m] = input.aimAngle();
      } else {
        aim[m] -= input.turn() * StrictMath.toRadians(fastestTurret(m)) * DT;
      }
      aim[m] = StrictMath.IEEEremainder(aim[m], 2 * StrictMath.PI);
      boolean fire = input.isHeld(PlayerInput.BUTTON_FIRE);
      for (int t : turretOf[m]) {
        if (t >= 0) {
          turrets.command(t, aim[m], fire);
        }
      }
    }
  }

  /** The fastest turn rate among a ship's turrets, in degrees a second: its gunner's aim's. */
  private double fastestTurret(int m) {
    double most = 0;
    for (PartDef part : kinds[m].parts()) {
      if (PartDef.TURRET.equals(part.kind())) {
        most = StrictMath.max(most, part.turnRate());
      }
    }
    return most;
  }

  /** The slot at a mother ship's guns, or {@link Crew#NONE}. */
  int gunnerOf(int m) {
    return gunner[m];
  }

  /** The mother ship a turret of the match is on, or -1 for a level's turret. */
  int carrierOf(int turret) {
    for (int m = 0; m < count; m++) {
      for (int t : turretOf[m]) {
        if (t == turret) {
          return m;
        }
      }
    }
    return -1;
  }

  /** The index of the mother ship of a name, or -1 when the level has none of it. */
  int index(String id) {
    for (int m = 0; m < count; m++) {
      if (defs[m].id().equals(id)) {
        return m;
      }
    }
    return -1;
  }

  /** The hull of a mother ship's core: what a mission sees as its hull. */
  double hull(int m) {
    locate();
    int core = core(m);
    return core < 0 || body[m][core] < 0 ? 0 : free.hull[body[m][core]];
  }

  private int core(int m) {
    List<PartDef> parts = kinds[m].parts();
    for (int p = 0; p < parts.size(); p++) {
      if (PartDef.CORE.equals(parts.get(p).kind())) {
        return p;
      }
    }
    return -1;
  }

  /** Finds the loose object of each standing part: objects move in their list when one goes. */
  private void locate() {
    for (int m = 0; m < count; m++) {
      java.util.Arrays.fill(body[m], -1);
    }
    for (int f = 0; f < free.count; f++) {
      if (free.mother[f] >= 0) {
        body[free.mother[f]][free.part[f]] = f;
      }
    }
  }

  /** Tells whether a mother ship has a part of a kind left. */
  private boolean standing(int m, String kind) {
    List<PartDef> parts = kinds[m].parts();
    for (int p = 0; p < parts.size(); p++) {
      if (!lost[m][p] && kind.equals(parts.get(p).kind())) {
        return true;
      }
    }
    return false;
  }

  /**
   * What reaches a part's hull of the damage that hits it: none from a ship of its own team unless
   * the rules let teammates hurt each other; and while a shield generator stands, what the shield
   * cannot take, and nothing at all of a hit on the core.
   *
   * @param f the part's loose object
   * @param by the slot of the ship that hurt it, or -1
   * @param amount the damage, the rules' factor applied
   * @return what the part's hull loses
   */
  double absorb(int f, int by, double amount) {
    int m = free.mother[f];
    if (by >= 0 && ships.team[by] == defs[m].team() && !rules.friendlyFire) {
      return 0;
    }
    if (!standing(m, PartDef.SHIELD)) {
      return amount;
    }
    sinceHurt[m] = 0;
    double taken = StrictMath.min(shield[m], amount);
    shield[m] -= taken;
    boolean core = PartDef.CORE.equals(kinds[m].parts().get(free.part[f]).kind());
    return core ? 0 : amount - taken;
  }

  /**
   * A part is lost (FX_R03.12): it is gone from its ship's shape, and its ship changes as its kind
   * says. The core's loss breaks the ship up at the end of the step, so that no list of objects
   * shrinks under a loop that walks it.
   *
   * @param f the part's loose object, about to be taken out of the world
   * @param by the slot it is booked on, or -1
   */
  void lose(int f, int by) {
    int m = free.mother[f];
    int p = free.part[f];
    lost[m][p] = true;
    String kind = kinds[m].parts().get(p).kind();
    if (PartDef.SHIELD.equals(kind) && !standing(m, PartDef.SHIELD)) {
      shield[m] = 0;
    }
    if (PartDef.CORE.equals(kind)) {
      coreLost[m] = true;
      coreBy[m] = by;
    }
  }

  /**
   * Moves every mother ship by its behaviour, before the loose objects move, so that what meets a
   * part in the step meets it where it moved to.
   */
  void move() {
    if (count == 0) {
      return;
    }
    locate();
    for (int m = 0; m < count; m++) {
      if (destroyed[m]) {
        continue;
      }
      ShipDef ship = classes[m];
      MotherDef kind = kinds[m];
      double accel = ship.engineForce() / ship.mass();
      double turn = 0;
      double speed = 0;
      if (standing(m, PartDef.ENGINE) && helm[m] != Crew.NONE) {
        // At the helm: the throttle asks a speed along the nose; turning or pointing turns it.
        double most = StrictMath.toRadians(ship.turnRate()) * DT;
        turn =
            Double.isNaN(helmPoint[m])
                ? -helmTurn[m] * most
                : StrictMath.max(
                    -most,
                    StrictMath.min(
                        most,
                        StrictMath.IEEEremainder(helmPoint[m] - heading[m], 2 * StrictMath.PI)));
        speed = helmThrust[m] * kind.maxSpeed();
      } else if (standing(m, PartDef.ENGINE)) {
        double want = Double.NaN;
        double toward = Double.NaN;
        double far = 0;
        switch (defs[m].behaviour()) {
          case MotherShipDef.PATH -> {
            PathDef path = paths[m];
            if (path != null) {
              next(m, path, ship.radius());
              var point = path.points().get(waypoint[m]);
              toward = StrictMath.atan2(point.y() - y[m], point.x() - x[m]);
              far = Double.POSITIVE_INFINITY;
            }
          }
          case MotherShipDef.HUNT -> {
            int target = target(m);
            if (target >= 0) {
              double dx = ships.x[target] - x[m];
              double dy = ships.y[target] - y[m];
              toward = StrictMath.atan2(dy, dx);
              far = StrictMath.sqrt(dx * dx + dy * dy) - kind.standoff();
            }
          }
          default -> {
            // Guard: it stays where it is, keeping its heading.
          }
        }
        if (!Double.isNaN(toward)) {
          double most = StrictMath.toRadians(ship.turnRate()) * DT;
          double off = StrictMath.IEEEremainder(toward - heading[m], 2 * StrictMath.PI);
          turn = StrictMath.max(-most, StrictMath.min(most, off));
          want = StrictMath.cos(off - turn);
          if (far > 0 && want > 0) {
            // Along its nose as far as it faces the way, slowing in time to stop at its standoff.
            speed = StrictMath.min(kind.maxSpeed(), StrictMath.sqrt(2 * accel * far)) * want;
          }
        }
      }
      double newHeading = heading[m] + turn;
      double wantX = StrictMath.cos(newHeading) * speed;
      double wantY = StrictMath.sin(newHeading) * speed;
      double dx = wantX - vx[m];
      double dy = wantY - vy[m];
      double change = StrictMath.sqrt(dx * dx + dy * dy);
      double most = accel * DT;
      if (change > most) {
        dx *= most / change;
        dy *= most / change;
      }
      double nvx = vx[m] + dx;
      double nvy = vy[m] + dy;
      double nx = x[m] + nvx * DT;
      double ny = y[m] + nvy * DT;
      if (turn == 0 && nvx == 0 && nvy == 0) {
        // Still: nothing to judge or move.
        vx[m] = 0;
        vy[m] = 0;
        turned[m] = 0;
        place(m);
        continue;
      }
      // At the helm it keeps the room it has to turn round where it stands (gate review W9b, B1).
      boolean steered = helm[m] != Crew.NONE && standing(m, PartDef.ENGINE);
      boolean keepRoom = steered && roomToTurn(m, x[m], y[m]);
      if (fits(m, nx, ny, newHeading) && (!keepRoom || roomToTurn(m, nx, ny))) {
        x[m] = nx;
        y[m] = ny;
        vx[m] = nvx;
        vy[m] = nvy;
        heading[m] = newHeading;
        turned[m] = turn;
      } else if (steered && slides(m, nvx, nvy, newHeading, turn, keepRoom)) {
        // Slid along what held it.
      } else if (turn != 0 && fits(m, x[m], y[m], newHeading)) {
        vx[m] = 0;
        vy[m] = 0;
        heading[m] = newHeading;
        turned[m] = turn;
      } else if (!(steered
          && (drawsApart(m, accel, keepRoom)
              || getsAway(m, newHeading, turn, speed, accel, keepRoom)))) {
        vx[m] = 0;
        vy[m] = 0;
        turned[m] = 0;
      }
      place(m);
    }
  }

  /**
   * How a mother ship at the helm gets away from a wall or a corner that holds it (gate review W9b,
   * B1), when neither the move with the turn nor the turn where it stands fits. Unless it is
   * backing, it goes on along its nose without the turn. Asked to turn, it makes room for the turn
   * by moving at up to its top speed: back along its tail, or, when that has no room or it is
   * already moving ahead, on along its nose; each with the turn if that fits, and without it if
   * not. Tells whether it moved.
   */
  private boolean getsAway(
      int m, double newHeading, double turn, double speed, double accel, boolean keepRoom) {
    double along = vx[m] * StrictMath.cos(heading[m]) + vy[m] * StrictMath.sin(heading[m]);
    if (speed > 0 && along >= 0 && tryStep(m, heading[m], speed, 0, accel, keepRoom)) {
      return true;
    }
    if (turn == 0) {
      return false;
    }
    double first = along > 0 ? kinds[m].maxSpeed() : -kinds[m].maxSpeed();
    return tryStep(m, newHeading, first, turn, accel, keepRoom)
        || tryStep(m, heading[m], first, 0, accel, keepRoom)
        || tryStep(m, newHeading, -first, turn, accel, keepRoom)
        || tryStep(m, heading[m], -first, 0, accel, keepRoom);
  }

  /**
   * How a mother ship at the helm gets apart from what holds it (levels review of the W9b gate,
   * R3-B2 and R4-B1), when the move, the slide and the turn in place have failed, before it tries
   * to get away along its nose or tail: it steps straight away from everything that touches its
   * parts, without turning, toward its top speed, its velocity changing by its acceleration at
   * most. What touches is what {@link #clear} keeps its parts from: the field's edge, the walls,
   * the bodies where they will be after the step and the path of a body circling a still centre,
   * and every other anchored object, the parts of other mother ships among them. The way is the sum
   * of the directions, one for each part and each thing that touches it, straight away from the
   * thing at its nearest to the part's centre. A part touches a thing when the gap between them is
   * less than its ship's farthest part moves in a step at its top speed and its turn rate. Two
   * ships at the helm, each inside the other's room to turn round, can thus not hold each other,
   * and a ship without its room, wedged against a body, a wall or the edge, cannot be held there:
   * its helm alone draws it apart. Tells whether it moved.
   */
  private boolean drawsApart(int m, double accel, boolean keepRoom) {
    double touch =
        (kinds[m].maxSpeed() + reach(m) * StrictMath.toRadians(classes[m].turnRate())) * DT;
    double cos = StrictMath.cos(heading[m]);
    double sin = StrictMath.sin(heading[m]);
    double[] away = new double[2];
    List<PartDef> parts = kinds[m].parts();
    for (int p = 0; p < parts.size(); p++) {
      if (lost[m][p]) {
        continue;
      }
      PartDef part = parts.get(p);
      double r = part.radius();
      double cx = x[m] + cos * part.x() - sin * part.y();
      double cy = y[m] + sin * part.x() + cos * part.y();
      away[0] += (cx - r < touch ? 1 : 0) - (cx + r > level.width() - touch ? 1 : 0);
      away[1] += (cy - r < touch ? 1 : 0) - (cy + r > level.height() - touch ? 1 : 0);
      walls.addAway(cx, cy, r + touch, away);
      for (int b = 0; b < bodies.count; b++) {
        if (bodies.defs[b].orbit() != null && bodies.circlesStillCentre(b)) {
          bodies.addAwayFromPath(b, cx, cy, r + touch, away);
        } else {
          addAway(
              cx - bodies.nextX[b], cy - bodies.nextY[b], r + bodies.defs[b].radius(), touch, away);
        }
      }
      for (int f = 0; f < free.count; f++) {
        if (free.anchored[f] && free.mother[f] != m) {
          addAway(cx - free.x[f], cy - free.y[f], r + free.defs[f].radius(), touch, away);
        }
      }
    }
    double awayX = away[0];
    double awayY = away[1];
    double length = StrictMath.sqrt(awayX * awayX + awayY * awayY);
    if (length == 0) {
      return false;
    }
    double dx = awayX / length * kinds[m].maxSpeed() - vx[m];
    double dy = awayY / length * kinds[m].maxSpeed() - vy[m];
    double change = StrictMath.sqrt(dx * dx + dy * dy);
    double most = accel * DT;
    if (change > most) {
      dx *= most / change;
      dy *= most / change;
    }
    double nvx = vx[m] + dx;
    double nvy = vy[m] + dy;
    double nx = x[m] + nvx * DT;
    double ny = y[m] + nvy * DT;
    if (!fits(m, nx, ny, heading[m]) || (keepRoom && !roomToTurn(m, nx, ny))) {
      return false;
    }
    x[m] = nx;
    y[m] = ny;
    vx[m] = nvx;
    vy[m] = nvy;
    turned[m] = 0;
    return true;
  }

  /**
   * Adds to a sum the direction, of length one, of an offset from a circle's centre, when the gap
   * between the circles, the offset's length less their radii, is less than a distance.
   */
  private static void addAway(double ox, double oy, double radii, double touch, double[] sum) {
    double apart = StrictMath.sqrt(ox * ox + oy * oy);
    if (apart > 0 && apart - radii < touch) {
      sum[0] += ox / apart;
      sum[1] += oy / apart;
    }
  }

  /**
   * How a mother ship at the helm slides along what holds it (gate review W9b, rounds 2 and 3),
   * when the step it asks would not fit, or would take it out of the room it has to turn round: it
   * takes, of the steps that fit, the one that keeps most of the step's velocity along its way. The
   * steps tried are the velocity along x alone and along y alone, which is the slide along the
   * field's edge or a wall along an axis exactly, and the velocity turned from its way by {@link
   * #SLIDE_STEP} at a time, either way, shortened by the cosine of the angle, which is the part of
   * it along that way, up to {@link #SLIDE_STEPS} times, which is the slide along a slanted face or
   * round a body. Each with the heading and the turn the step asked. Of two that keep as much, the
   * one tried first. Tells whether it moved.
   */
  private boolean slides(int m, double nvx, double nvy, double h, double turn, boolean keepRoom) {
    boolean xFirst = StrictMath.abs(nvx) >= StrictMath.abs(nvy);
    double bestX = 0;
    double bestY = 0;
    double best = 0;
    double[] axes = {
      xFirst ? nvx : 0, xFirst ? 0 : nvy, xFirst ? 0 : nvx, xFirst ? nvy : 0,
    };
    for (int i = 0; i < axes.length; i += 2) {
      double kept = axes[i] * nvx + axes[i + 1] * nvy;
      if (kept > best && allows(m, axes[i], axes[i + 1], h, keepRoom)) {
        bestX = axes[i];
        bestY = axes[i + 1];
        best = kept;
      }
    }
    // Turned further, a step keeps less, so the first turned step that fits is the best of them.
    for (int k = 1; k <= SLIDE_STEPS; k++) {
      double cos = StrictMath.cos(k * SLIDE_STEP);
      double sin = StrictMath.sin(k * SLIDE_STEP);
      double kept = cos * cos * (nvx * nvx + nvy * nvy);
      if (kept <= best) {
        break;
      }
      double ax = cos * (nvx * cos - nvy * sin);
      double ay = cos * (nvx * sin + nvy * cos);
      double bx = cos * (nvx * cos + nvy * sin);
      double by = cos * (-nvx * sin + nvy * cos);
      if (allows(m, ax, ay, h, keepRoom)) {
        bestX = ax;
        bestY = ay;
        best = kept;
        break;
      }
      if (allows(m, bx, by, h, keepRoom)) {
        bestX = bx;
        bestY = by;
        best = kept;
        break;
      }
    }
    if (best <= 0) {
      return false;
    }
    x[m] += bestX * DT;
    y[m] += bestY * DT;
    vx[m] = bestX;
    vy[m] = bestY;
    heading[m] = h;
    turned[m] = turn;
    return true;
  }

  /**
   * Whether a step of a steered mother ship at a velocity, with a heading, fits and, when it is to
   * keep its room to turn, keeps it.
   */
  private boolean allows(int m, double nvx, double nvy, double h, boolean keepRoom) {
    if (nvx == 0 && nvy == 0) {
      return false;
    }
    double nx = x[m] + nvx * DT;
    double ny = y[m] + nvy * DT;
    return (!keepRoom || roomToTurn(m, nx, ny)) && fits(m, nx, ny, h);
  }

  /**
   * Tries a step of a steered mother ship toward a speed along a heading, negative for along its
   * tail, its velocity changing by its acceleration at most: it takes the step, with the heading
   * and the turn, when the ship then fits, keeping its room to turn when it is to, and tells
   * whether it did.
   */
  private boolean tryStep(
      int m, double h, double speed, double turn, double accel, boolean keepRoom) {
    double dx = StrictMath.cos(h) * speed - vx[m];
    double dy = StrictMath.sin(h) * speed - vy[m];
    double change = StrictMath.sqrt(dx * dx + dy * dy);
    double most = accel * DT;
    if (change > most) {
      dx *= most / change;
      dy *= most / change;
    }
    double nvx = vx[m] + dx;
    double nvy = vy[m] + dy;
    double nx = x[m] + nvx * DT;
    double ny = y[m] + nvy * DT;
    if (!fits(m, nx, ny, h) || (keepRoom && !roomToTurn(m, nx, ny))) {
      return false;
    }
    x[m] = nx;
    y[m] = ny;
    vx[m] = nvx;
    vy[m] = nvy;
    heading[m] = h;
    turned[m] = turn;
    return true;
  }

  /** Takes a path's next point when the ship is within its radius of the one it flies to. */
  private void next(int m, PathDef path, double reach) {
    int n = path.points().size();
    var point = path.points().get(waypoint[m]);
    double dx = point.x() - x[m];
    double dy = point.y() - y[m];
    if (dx * dx + dy * dy > reach * reach) {
      return;
    }
    if (path.loop()) {
      waypoint[m] = (waypoint[m] + 1) % n;
    } else {
      if (waypoint[m] + way[m] < 0 || waypoint[m] + way[m] >= n) {
        way[m] = -way[m];
      }
      waypoint[m] += way[m];
    }
  }

  /** The nearest ship of another team in play within a mother ship's sight, or -1. */
  private int target(int m) {
    int best = -1;
    double nearest = kinds[m].sight() * kinds[m].sight();
    for (int i = 0; i < ships.count; i++) {
      if (ships.classes[i] == null || ships.destroyed[i] || ships.team[i] == defs[m].team()) {
        continue;
      }
      double dx = ships.x[i] - x[m];
      double dy = ships.y[i] - y[m];
      double d2 = dx * dx + dy * dy;
      if (d2 < nearest) {
        nearest = d2;
        best = i;
      }
    }
    return best;
  }

  /**
   * Tells whether a mother ship may stand at a place with a heading: every part it has left lies in
   * the field, clear of the walls, of the bodies where they will be after the step and of the path
   * of a body circling a still centre, and of every other anchored object.
   */
  private boolean fits(int m, double px, double py, double h) {
    double cos = StrictMath.cos(h);
    double sin = StrictMath.sin(h);
    List<PartDef> parts = kinds[m].parts();
    for (int p = 0; p < parts.size(); p++) {
      if (lost[m][p]) {
        continue;
      }
      PartDef part = parts.get(p);
      double cx = px + cos * part.x() - sin * part.y();
      double cy = py + sin * part.x() + cos * part.y();
      if (!clear(m, cx, cy, part.radius())) {
        return false;
      }
    }
    return true;
  }

  /**
   * Tells whether a mother ship at a place has room to turn round where it stands (gate review W9b,
   * B1): the circle its standing parts sweep as it turns, about its centre, lies as clear as each
   * part must. A ship with that room can always turn, so that a helm that keeps it is never held in
   * a corner or against a wall.
   */
  private boolean roomToTurn(int m, double px, double py) {
    return clear(m, px, py, reach(m));
  }

  /** How far a mother ship's standing parts reach from its centre, in e. */
  private double reach(int m) {
    double reach = 0;
    List<PartDef> parts = kinds[m].parts();
    for (int p = 0; p < parts.size(); p++) {
      if (!lost[m][p]) {
        PartDef part = parts.get(p);
        reach = StrictMath.max(reach, StrictMath.hypot(part.x(), part.y()) + part.radius());
      }
    }
    return reach;
  }

  /**
   * Tells whether a circle of a mother ship lies in the field, clear of the walls, of the bodies
   * where they will be after the step and of the path of a body circling a still centre, and of
   * every anchored object that is not its own.
   */
  private boolean clear(int m, double cx, double cy, double r) {
    if (cx - r < 0 || cy - r < 0 || cx + r > level.width() || cy + r > level.height()) {
      return false;
    }
    if (walls.contains(cx, cy) || walls.distanceToNearestEdge(cx, cy) < r) {
      return false;
    }
    for (int b = 0; b < bodies.count; b++) {
      double reach = bodies.defs[b].radius() + r;
      if (bodies.defs[b].orbit() != null && bodies.circlesStillCentre(b)) {
        if (bodies.inPathOf(b, cx, cy, r)) {
          return false;
        }
      } else {
        double bx = cx - bodies.nextX[b];
        double by = cy - bodies.nextY[b];
        if (bx * bx + by * by < reach * reach) {
          return false;
        }
      }
    }
    for (int f = 0; f < free.count; f++) {
      if (!free.anchored[f] || free.mother[f] == m) {
        continue;
      }
      double ox = cx - free.x[f];
      double oy = cy - free.y[f];
      double reach = free.defs[f].radius() + r;
      if (ox * ox + oy * oy < reach * reach) {
        return false;
      }
    }
    return true;
  }

  /**
   * Puts a mother ship's standing parts where its pose has them, each with the ship's velocity at
   * its centre, and its turrets with them.
   */
  private void place(int m) {
    double cos = StrictMath.cos(heading[m]);
    double sin = StrictMath.sin(heading[m]);
    double spin = turned[m] / DT;
    List<PartDef> parts = kinds[m].parts();
    for (int p = 0; p < parts.size(); p++) {
      int f = body[m][p];
      if (f < 0) {
        continue;
      }
      PartDef part = parts.get(p);
      double rx = cos * part.x() - sin * part.y();
      double ry = sin * part.x() + cos * part.y();
      free.x[f] = x[m] + rx;
      free.y[f] = y[m] + ry;
      free.vx[f] = vx[m] - spin * ry;
      free.vy[f] = vy[m] + spin * rx;
      if (turretOf[m][p] >= 0 && turrets != null) {
        turrets.mount(
            turretOf[m][p],
            free.x[f],
            free.y[f],
            free.vx[f],
            free.vy[f],
            heading[m] + StrictMath.toRadians(part.directionDegrees()),
            turned[m]);
      }
    }
  }

  /**
   * After everything has fired and every wave has passed: a mother ship whose core was lost breaks
   * up; the shields recharge; and the hangars launch.
   */
  void step(long now, List<SimEvent> out) {
    if (count == 0) {
      return;
    }
    for (int m = 0; m < count; m++) {
      if (coreLost[m] && !destroyed[m]) {
        breakUp(m, now, out);
      }
    }
    for (int m = 0; m < count; m++) {
      if (destroyed[m]) {
        continue;
      }
      ShipDef ship = classes[m];
      if (standing(m, PartDef.SHIELD)) {
        sinceHurt[m] += DT;
        if (sinceHurt[m] >= ship.shieldDelay()) {
          shield[m] = StrictMath.min(ship.shield(), shield[m] + ship.shieldRate() * DT);
        }
      }
      launch(m);
    }
  }

  /**
   * The core is lost: every part left breaks up, each told of as destroyed, and the ship explodes
   * once at its centre, as an object of its class's mass, booked on the one who destroyed the core.
   */
  private void breakUp(int m, long now, List<SimEvent> out) {
    destroyed[m] = true;
    int by = coreBy[m];
    for (int f = free.count - 1; f >= 0; f--) {
      if (free.mother[f] == m) {
        lost[m][free.part[f]] = true;
        out.add(new SimEvent.ObjectDestroyed(now, free.defs[f].id(), free.x[f], free.y[f], by));
        free.remove(f);
      }
    }
    shield[m] = 0;
    vx[m] = 0;
    vy[m] = 0;
    double mass = classes[m].mass();
    if (mass >= tuning.waveLargeMass) {
      waves.start(x[m], y[m], tuning.waveLargeImpulse, tuning.waveLargeRadius, by, now, out);
    } else if (mass >= tuning.waveMediumMass) {
      waves.start(x[m], y[m], tuning.waveMediumImpulse, tuning.waveMediumRadius, by, now, out);
    } else {
      waves.start(x[m], y[m], tuning.waveSmallImpulse, tuning.waveSmallRadius, by, now, out);
    }
    out.add(new SimEvent.ObjectDestroyed(now, defs[m].id(), x[m], y[m], by));
    // Its crew lose a life each and come back in ships of their own (FX_R03.13).
    for (int slot : new int[] {helm[m], gunner[m]}) {
      if (slot == Crew.NONE) {
        continue;
      }
      ships.lives[slot]--;
      ships.respawnIn[slot] =
          ships.lives[slot] > 0
              ? (int) StrictMath.round(tuning.respawnDelay * SimConstants.TICKS_PER_SECOND)
              : 0;
      ships.x[slot] = x[m];
      ships.y[slot] = y[m];
      out.add(new SimEvent.Destroyed(now, slot, by, SimEvent.DamageCause.WAVE, x[m], y[m]));
    }
    helm[m] = Crew.NONE;
    gunner[m] = Crew.NONE;
  }

  /** Launches a fighter when the hangar may (see the class's comment). */
  private void launch(int m) {
    MotherDef kind = kinds[m];
    if (kind.launchShip().isEmpty()
        || computers == null
        || launchedCount[m] >= kind.launchTotal()
        || !standing(m, PartDef.HANGAR)
        || target(m) < 0) {
      return;
    }
    // The hangar readies its next fighter while it sees a ship of another team.
    cooldown[m] = StrictMath.max(0, cooldown[m] - 1);
    if (cooldown[m] > 0) {
      return;
    }
    int slot = -1;
    int first = computers.motherSlot(m);
    for (int k = 0; k < kind.launchMost() && slot < 0; k++) {
      if (ships.destroyed[first + k]) {
        slot = first + k;
      }
    }
    if (slot < 0) {
      return;
    }
    List<PartDef> parts = kind.parts();
    for (int p = 0; p < parts.size(); p++) {
      PartDef part = parts.get(p);
      if (lost[m][p] || !PartDef.HANGAR.equals(part.kind())) {
        continue;
      }
      ShipDef fighter = null;
      for (ShipDef each : computers.classes()) {
        if (each.id().equals(kind.launchShip())) {
          fighter = each;
        }
      }
      double cos = StrictMath.cos(heading[m]);
      double sin = StrictMath.sin(heading[m]);
      double door = heading[m] + StrictMath.toRadians(part.directionDegrees());
      double out = part.radius() + fighter.radius() + DOOR_GAP;
      double px = x[m] + cos * part.x() - sin * part.y() + StrictMath.cos(door) * out;
      double py = y[m] + sin * part.x() + cos * part.y() + StrictMath.sin(door) * out;
      if (!clearForFighter(px, py, fighter.radius())) {
        // Its first standing hangar's door is blocked: it waits.
        return;
      }
      launchedCount[m]++;
      cooldown[m] = (int) StrictMath.round(kind.launchEvery() * SimConstants.TICKS_PER_SECOND);
      computers.launch(
          slot,
          new EnemyDef(
              defs[m].id() + "-" + launchedCount[m],
              kind.launchShip(),
              px,
              py,
              StrictMath.toDegrees(door),
              defs[m].team(),
              EnemyDef.HUNT,
              "",
              "",
              "",
              ""));
      ships.vx[slot] = vx[m];
      ships.vy[slot] = vy[m];
      return;
    }
  }

  /** Tells whether a fighter fits outside a hangar's door: in the field, in no wall or body. */
  private boolean clearForFighter(double px, double py, double r) {
    if (px - r < 0 || py - r < 0 || px + r > level.width() || py + r > level.height()) {
      return false;
    }
    if (walls.contains(px, py) || walls.distanceToNearestEdge(px, py) < r) {
      return false;
    }
    for (int b = 0; b < bodies.count; b++) {
      double dx = px - bodies.x[b];
      double dy = py - bodies.y[b];
      double reach = bodies.defs[b].radius() + r;
      if (dx * dx + dy * dy < reach * reach) {
        return false;
      }
    }
    for (int f = 0; f < free.count; f++) {
      if (free.anchored[f]) {
        double dx = px - free.x[f];
        double dy = py - free.y[f];
        double reach = free.defs[f].radius() + r;
        if (dx * dx + dy * dy < reach * reach) {
          return false;
        }
      }
    }
    return true;
  }

  /**
   * Adds the mother ships' own weak gravity at a place to a pull (FX_R07.12): as a gravity point's,
   * its class's pull at its radius, falling with the square of the distance beyond it, and fading
   * to nothing at its range. A destroyed ship pulls no more.
   */
  void addPull(double px, double py, double[] out) {
    for (int m = 0; m < count; m++) {
      MotherDef kind = kinds[m];
      if (destroyed[m] || kind.pull() == 0) {
        continue;
      }
      double dx = x[m] - px;
      double dy = y[m] - py;
      double distance = StrictMath.sqrt(dx * dx + dy * dy);
      if (distance == 0 || distance >= kind.pullRange()) {
        continue;
      }
      double core = classes[m].radius();
      double r = StrictMath.max(distance, core);
      double pull = kind.pull() * (core / r) * (core / r);
      double fadeStart = kind.pullRange() * 0.8;
      if (r > fadeStart) {
        double s = (kind.pullRange() - r) / (kind.pullRange() - fadeStart);
        pull *= s * s * (3.0 - 2.0 * s);
      }
      out[0] += dx / distance * pull;
      out[1] += dy / distance * pull;
    }
  }

  /**
   * Tells whether a circle lies within a mother ship's radius of its centre: over its hull, where
   * its parts are or between them.
   */
  boolean covers(double px, double py, double r) {
    for (int m = 0; m < count; m++) {
      if (destroyed[m]) {
        continue;
      }
      double dx = x[m] - px;
      double dy = y[m] - py;
      double reach = classes[m].radius() + r;
      if (dx * dx + dy * dy < reach * reach) {
        return true;
      }
    }
    return false;
  }

  /** Tells whether a mother ship's pull reaches a place. */
  boolean pulls(double px, double py) {
    for (int m = 0; m < count; m++) {
      if (destroyed[m] || kinds[m].pull() == 0) {
        continue;
      }
      double dx = x[m] - px;
      double dy = y[m] - py;
      if (dx * dx + dy * dy < kinds[m].pullRange() * kinds[m].pullRange()) {
        return true;
      }
    }
    return false;
  }

  /** The mother ships as they are now. */
  List<MotherShipState> states() {
    locate();
    List<MotherShipState> states = new ArrayList<>();
    for (int m = 0; m < count; m++) {
      List<PartDef> parts = kinds[m].parts();
      List<MotherShipState.Part> shown = new ArrayList<>();
      double cos = StrictMath.cos(heading[m]);
      double sin = StrictMath.sin(heading[m]);
      for (int p = 0; p < parts.size(); p++) {
        PartDef part = parts.get(p);
        int f = body[m][p];
        double barrel =
            turretOf[m][p] >= 0 && turrets != null ? turrets.barrel(turretOf[m][p]) : Double.NaN;
        shown.add(
            new MotherShipState.Part(
                MotherShipDef.partName(defs[m].id(), part.id()),
                part.kind(),
                x[m] + cos * part.x() - sin * part.y(),
                y[m] + sin * part.x() + cos * part.y(),
                part.radius(),
                f < 0 ? 0 : free.hull[f],
                part.hull(),
                f < 0,
                barrel));
      }
      states.add(
          new MotherShipState(
              defs[m].id(),
              classes[m].id(),
              x[m],
              y[m],
              heading[m],
              vx[m],
              vy[m],
              defs[m].team(),
              classes[m].radius(),
              kinds[m].length(),
              shield[m],
              classes[m].shield(),
              destroyed[m],
              !destroyed[m] && standing(m, PartDef.ENGINE),
              standing(m, PartDef.HANGAR) && !destroyed[m]
                  ? StrictMath.max(0, kinds[m].launchTotal() - launchedCount[m])
                  : 0,
              shown,
              helm[m],
              gunner[m],
              gunner[m] == Crew.NONE ? Double.NaN : aim[m]));
    }
    return states;
  }

  /** Adds the mother ships' state to a state sum; a level without them adds nothing. */
  long hash(long hash) {
    long h = hash;
    for (int m = 0; m < count; m++) {
      h = StateHash.mix(h, Double.doubleToLongBits(x[m]));
      h = StateHash.mix(h, Double.doubleToLongBits(y[m]));
      h = StateHash.mix(h, Double.doubleToLongBits(heading[m]));
      h = StateHash.mix(h, Double.doubleToLongBits(vx[m]));
      h = StateHash.mix(h, Double.doubleToLongBits(vy[m]));
      h = StateHash.mix(h, Double.doubleToLongBits(shield[m]));
      h = StateHash.mix(h, Double.doubleToLongBits(sinceHurt[m]));
      h = StateHash.mix(h, destroyed[m] ? 1 : 0);
      h = StateHash.mix(h, waypoint[m]);
      h = StateHash.mix(h, way[m]);
      h = StateHash.mix(h, cooldown[m]);
      h = StateHash.mix(h, launchedCount[m]);
      for (boolean gone : lost[m]) {
        h = StateHash.mix(h, gone ? 1 : 0);
      }
      if (crewed) {
        h = StateHash.mix(h, helm[m]);
        h = StateHash.mix(h, gunner[m]);
        h = StateHash.mix(h, Double.doubleToLongBits(aim[m]));
      }
    }
    return h;
  }
}
