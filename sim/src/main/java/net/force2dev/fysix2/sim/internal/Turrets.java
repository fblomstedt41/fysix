package net.force2dev.fysix2.sim.internal;

import java.util.List;
import net.force2dev.fysix2.format.api.TurretDef;
import net.force2dev.fysix2.format.api.WeaponDef;
import net.force2dev.fysix2.sim.api.FreeBodyState;
import net.force2dev.fysix2.sim.api.SimConstants;
import net.force2dev.fysix2.sim.api.SimEvent;
import net.force2dev.fysix2.sim.api.TurretState;

/**
 * The level's cannon turrets (FX_R07.03.07, FX_R06.10): fixed weapons that aim by themselves. Each
 * step a turret picks, among the ships it may aim at, the one its shot would meet soonest: a ship
 * in play, not protected, not of its team, that a shot from the turret can reach within its life,
 * at a point within the field of view and with no wall or body between. It leads the ship for the
 * shot's speed as if the ship flies on straight, and the shot does too, slowed by the level's drag
 * as it is: it does not allow for gravity, which is the lowest of the difficulties FX_R06.10 names,
 * nor for a zone's drag or current along the way. Its barrel turns toward that point no faster than
 * the turn rate, never leaving the field of view, and it fires along the barrel when the barrel
 * points within the aim tolerance of the point and its weapon is ready.
 *
 * <p>A turret's body is a loose object, anchored, that shots hit and that a turret with a hull can
 * lose (see {@link FreeBodies}); once it is gone the turret is destroyed. Its shots carry an owner
 * below -1, so that they are no ship's, hurt no ship of the turret's team unless the rules let
 * shots hurt teammates, and do not hit the turret they leave.
 *
 * <p>A mother ship's turrets are turrets too, after the level's (docs/adr/0084): mounted, they are
 * moved and turned by their ship each step ({@link #mount}), see from its heading, lead a ship by
 * its velocity relative to theirs, and give their shots their own velocity. Their bodies are the
 * ship's parts; their shots hit no part of their own ship.
 *
 * <p>A crewed mother ship's gunner aims its turrets (FX_R03.13, docs/adr/0117): each step the ship
 * gives each of its turrets the gunner's aim and trigger ({@link #command}); such a turret picks no
 * target, turns its barrel toward the aim within its view, and fires along the barrel while the
 * trigger is held, the barrel within the aim tolerance of the aim and its weapon ready.
 */
final class Turrets {

  private static final double DT = SimConstants.TICK_SECONDS;

  private final TurretDef[] defs;

  /** How many of {@link #defs} are the level's own; a mother ship's mounted turrets follow. */
  private final int levelCount;

  /** Where each turret stands, and the velocity of what carries it: 0 for the level's. */
  private final double[] x;

  private final double[] y;
  private final double[] carrierVx;
  private final double[] carrierVy;

  /** Whether each turret is a mother ship's, which moves. */
  private final boolean[] mounted;

  private final WeaponDef[] weapons;
  private final double[] heading;
  private final double[] direction;
  private final double[] halfView;
  private final double[] cooldown;
  private final boolean[] destroyed;

  /** Each turret's team, which a mission's event can change (FX_R10.04.35). */
  private final int[] team;

  private final int[] body;

  /** Where the gunner aims each turret, in radians; NaN for a turret that aims by itself. */
  private final double[] commandAim;

  /** Whether the gunner holds the trigger of each turret it aims. */
  private final boolean[] commandFire;

  /** The radius the turrets' bodies were made with. */
  private final double radius;

  /** The level's drag, per second, which slows the shots on their way (FX_R04.16). */
  private final double drag;

  private final Ships ships;
  private final FreeBodies free;
  private final Shots shots;
  private final Walls walls;
  private final Bodies bodies;
  private final Rules rules;
  private final Tuning tuning;
  private final int[] nearby;

  Turrets(
      List<TurretDef> turrets,
      List<TurretDef> onMotherShips,
      List<WeaponDef> matchWeapons,
      Ships ships,
      FreeBodies free,
      Shots shots,
      Walls walls,
      Bodies bodies,
      Rules rules,
      Tuning tuning,
      double drag) {
    List<TurretDef> all = new java.util.ArrayList<>(turrets);
    all.addAll(onMotherShips);
    this.defs = all.toArray(new TurretDef[0]);
    this.levelCount = turrets.size();
    this.drag = drag;
    this.bodies = bodies;
    this.ships = ships;
    this.free = free;
    this.shots = shots;
    this.walls = walls;
    this.rules = rules;
    this.tuning = tuning;
    this.nearby = new int[walls.edgeCount];
    this.radius = tuning.turretRadius;
    int n = defs.length;
    weapons = new WeaponDef[n];
    heading = new double[n];
    direction = new double[n];
    halfView = new double[n];
    cooldown = new double[n];
    destroyed = new boolean[n];
    team = new int[n];
    body = new int[n];
    x = new double[n];
    y = new double[n];
    carrierVx = new double[n];
    carrierVy = new double[n];
    mounted = new boolean[n];
    commandAim = new double[n];
    commandFire = new boolean[n];
    java.util.Arrays.fill(commandAim, Double.NaN);
    for (int t = 0; t < n; t++) {
      x[t] = defs[t].x();
      y[t] = defs[t].y();
      mounted[t] = t >= levelCount;
      for (WeaponDef weapon : matchWeapons) {
        if (weapon.id().equals(defs[t].weapon())) {
          weapons[t] = weapon;
        }
      }
      direction[t] = StrictMath.toRadians(defs[t].directionDegrees());
      heading[t] = direction[t];
      halfView[t] = StrictMath.toRadians(defs[t].fieldOfViewDegrees()) / 2;
      team[t] = defs[t].team();
    }
  }

  /** The owner a turret's shots carry: below -1, so that it is no ship's slot and not no one's. */
  static int owner(int turret) {
    return -2 - turret;
  }

  /** The turret a shot's owner names, or -1 when a ship or no one fired it. */
  static int turretOf(int owner) {
    return owner <= -2 ? -2 - owner : -1;
  }

  /** A turret's team, whose ships it does not aim at; -1 for none. */
  int team(int turret) {
    return team[turret];
  }

  /** Gives a turret a new team, as a mission's event does (FX_R10.04.35). */
  void setTeam(int turret, int newTeam) {
    team[turret] = newTeam;
    for (int f = 0; f < free.count; f++) {
      if (free.kind[f] == FreeBodyState.Kind.TURRET && free.turret[f] == turret) {
        free.team[f] = newTeam;
      }
    }
  }

  /** Adds the turrets' teams to a state sum: a mission's events change them. */
  long hashTeams(long hash) {
    long h = hash;
    for (int t : team) {
      h = StateHash.mix(h, t);
    }
    return h;
  }

  /** The index of the level's turret of a name, or -1 when the level has none of it. */
  int index(String id) {
    for (int t = 0; t < levelCount; t++) {
      if (defs[t].id().equals(id)) {
        return t;
      }
    }
    return -1;
  }

  /** How many turrets the level has of its own; a mother ship's are not counted. */
  int count() {
    return levelCount;
  }

  /** The index of the first of a mother ship's turrets: they follow the level's. */
  int firstMounted() {
    return levelCount;
  }

  /**
   * Moves a mother ship's turret with its ship (docs/adr/0084): to where it stands now, with the
   * ship's velocity there, its view's middle turned with the ship, and its barrel turned by as much
   * as the ship turned in the step.
   *
   * @param t the turret
   * @param direction the middle of its view now, in radians
   * @param turned how far the ship turned in the step, in radians
   */
  void mount(int t, double px, double py, double vx, double vy, double direction, double turned) {
    x[t] = px;
    y[t] = py;
    carrierVx[t] = vx;
    carrierVy[t] = vy;
    this.direction[t] = direction;
    heading[t] = StrictMath.IEEEremainder(heading[t] + turned, 2 * StrictMath.PI);
  }

  /**
   * Gives a turret its gunner's aim and trigger for the step, or lets it aim by itself again.
   *
   * @param aim where the gunner aims, in radians; NaN to let the turret aim by itself
   * @param fire whether the gunner holds the trigger
   */
  void command(int t, double aim, boolean fire) {
    commandAim[t] = aim;
    commandFire[t] = fire;
  }

  /** Tells whether a turret can point where a gunner aims: the aim lies within its view. */
  boolean bears(int t, double aim) {
    return StrictMath.abs(StrictMath.IEEEremainder(aim - direction[t], 2 * StrictMath.PI))
        <= halfView[t];
  }

  /** Where a turret's barrel points, in radians. */
  double barrel(int t) {
    return heading[t];
  }

  /** Every turret still standing turns toward its target and fires when it can. */
  void step(long now, List<SimEvent> out) {
    if (defs.length == 0) {
      return;
    }
    for (int t = 0; t < defs.length; t++) {
      body[t] = -1;
    }
    for (int f = 0; f < free.count; f++) {
      // A level's turret's body, or a mother ship's part that carries a turret.
      if (free.turret[f] >= 0) {
        body[free.turret[f]] = f;
      }
    }
    for (int t = 0; t < defs.length; t++) {
      destroyed[t] |= body[t] < 0;
      if (destroyed[t] || weapons[t] == null) {
        continue;
      }
      cooldown[t] = StrictMath.max(0, cooldown[t] - 1);
      boolean commanded = !Double.isNaN(commandAim[t]);
      double aim = commanded ? commandAim[t] : aim(t);
      if (Double.isNaN(aim)) {
        continue;
      }
      turn(t, aim);
      WeaponDef weapon = weapons[t];
      double off = StrictMath.abs(StrictMath.IEEEremainder(aim - heading[t], 2 * StrictMath.PI));
      if ((!commanded || commandFire[t])
          && rules.weapons
          && cooldown[t] <= 0
          && off <= tuning.turretAimTolerance
          && shots.live(owner(t), weapon) < weapon.maxLive()) {
        double cos = StrictMath.cos(heading[t]);
        double sin = StrictMath.sin(heading[t]);
        // A mother ship's turret gives its shot the ship's velocity there; a level's has none.
        shots.add(
            x[t],
            y[t],
            mounted[t] ? cos * weapon.muzzleSpeed() + carrierVx[t] : cos * weapon.muzzleSpeed(),
            mounted[t] ? sin * weapon.muzzleSpeed() + carrierVy[t] : sin * weapon.muzzleSpeed(),
            owner(t),
            weapon);
        cooldown[t] += SimConstants.TICKS_PER_SECOND / weapon.fireRate();
        out.add(new SimEvent.TurretFired(now, defs[t].id(), weapon.id(), x[t], y[t]));
      }
    }
  }

  /**
   * Where a turret should point to meet the ship its shot would meet soonest, in radians; NaN when
   * there is none it may aim at.
   */
  private double aim(int t) {
    WeaponDef weapon = weapons[t];
    double speed = weapon.muzzleSpeed();
    double best = Double.POSITIVE_INFINITY;
    double angle = Double.NaN;
    double tx = x[t];
    double ty = y[t];
    for (int i = 0; i < ships.count; i++) {
      if (ships.destroyed[i]
          || ships.invulnerable[i] > 0
          || (team[t] >= 0 && ships.team[i] == team[t])) {
        continue;
      }
      double px = ships.x[i] - tx;
      double py = ships.y[i] - ty;
      // A mother ship's turret leads by the ship's velocity relative to its own.
      double vx = mounted[t] ? ships.vx[i] - carrierVx[t] : ships.vx[i];
      double vy = mounted[t] ? ships.vy[i] - carrierVy[t] : ships.vy[i];
      double time =
          drag > 0 ? meeting(px, py, vx, vy, speed, drag) : meeting(px, py, vx, vy, speed);
      if (!(time < best) || time > weapon.life()) {
        continue;
      }
      double ax = px + vx * time;
      double ay = py + vy * time;
      double toward = StrictMath.atan2(ay, ax);
      if (inView(t, toward) && clear(tx, ty, ax, ay)) {
        best = time;
        angle = toward;
      }
    }
    return angle;
  }

  /**
   * The time in which a shot from the origin at a speed meets a ship at a place flying straight at
   * a velocity: the least positive root of |p + v·t| = speed·t; infinity when there is none.
   */
  static double meeting(double px, double py, double vx, double vy, double speed) {
    double a = vx * vx + vy * vy - speed * speed;
    double b = 2 * (px * vx + py * vy);
    double c = px * px + py * py;
    if (StrictMath.abs(a) < 1e-12) {
      return b < 0 ? -c / b : Double.POSITIVE_INFINITY;
    }
    double discriminant = b * b - 4 * a * c;
    if (discriminant < 0) {
      return Double.POSITIVE_INFINITY;
    }
    double root = StrictMath.sqrt(discriminant);
    double first = (-b - root) / (2 * a);
    double second = (-b + root) / (2 * a);
    double least = Double.POSITIVE_INFINITY;
    if (first > 0) {
      least = first;
    }
    if (second > 0 && second < least) {
      least = second;
    }
    return least;
  }

  /** Rounds of Newton's method for the meeting time under drag; each doubles the digits right. */
  private static final int NEWTON_ROUNDS = 32;

  /**
   * The share of the distance to the ship by which the shot may fall short and still meet it. Near
   * the root, rounding leaves a gap of about an ulp of the distance (1e-13 e at 1,000 e) that steps
   * of an ulp cannot close (flight lab W6, round 2, N2); this share is ten thousand times that. It
   * is a distance, so the time it moves the meeting by is that distance over the speed at which the
   * shot gains on the ship: well under a nanosecond in the flight lab's sweeps, and the aim moves
   * by less than a millionth of an e (flight lab W6, round 3, N11).
   */
  private static final double CLOSE_ENOUGH = 1e-12;

  /**
   * The time in which a shot from the origin at a speed, slowed by a drag, meets a ship at a place
   * flying straight at a velocity: the least positive root of |p + v·t| = speed·(1 − e^(−drag·t)) /
   * drag; infinity when there is none. The shot's way is concave in time and the ship's distance
   * convex, so their difference is concave: Newton's method from the moment of firing climbs to its
   * first root from below, and finds none if the difference turns down before reaching it, or if it
   * has not reached it in its rounds.
   */
  static double meeting(double px, double py, double vx, double vy, double speed, double drag) {
    double t = 0;
    for (int round = 0; round < NEWTON_ROUNDS; round++) {
      double ax = px + vx * t;
      double ay = py + vy * t;
      double apart = StrictMath.sqrt(ax * ax + ay * ay);
      double fade = StrictMath.exp(-drag * t);
      double gap = speed * (1 - fade) / drag - apart;
      if (gap >= -CLOSE_ENOUGH * apart) {
        return t;
      }
      double slope = speed * fade - (ax * vx + ay * vy) / apart;
      if (!(slope > 0)) {
        return Double.POSITIVE_INFINITY;
      }
      double next = t - gap / slope;
      if (next == t) {
        return t;
      }
      t = next;
    }
    return Double.POSITIVE_INFINITY;
  }

  /** Tells whether a direction lies within a turret's field of view. */
  private boolean inView(int t, double angle) {
    return StrictMath.abs(StrictMath.IEEEremainder(angle - direction[t], 2 * StrictMath.PI))
        <= halfView[t] + 1e-12;
  }

  /**
   * Tells whether no wall and no body lies on the straight way from a turret to a point, given from
   * it, the bodies being where they are now.
   */
  private boolean clear(double tx, double ty, double dx, double dy) {
    for (int b = 0; b < bodies.count; b++) {
      if (Geometry.pathReachesCircle(
              tx - bodies.x[b], ty - bodies.y[b], dx, dy, bodies.defs[b].radius())
          <= 1) {
        return false;
      }
    }
    int n =
        walls.query(
            StrictMath.min(tx, tx + dx),
            StrictMath.min(ty, ty + dy),
            StrictMath.max(tx, tx + dx),
            StrictMath.max(ty, ty + dy),
            nearby);
    for (int k = 0; k < n; k++) {
      int e = nearby[k];
      if (Geometry.pathCrossesSegment(
              tx, ty, dx, dy, walls.ax[e], walls.ay[e], walls.bx[e], walls.by[e])
          <= 1) {
        return false;
      }
    }
    return true;
  }

  /**
   * Turns a barrel toward a direction by at most the turn rate in a step. A turret that sees all
   * round turns the short way; any other turns within its field of view, never across its back.
   */
  private void turn(int t, double aim) {
    double most = StrictMath.toRadians(defs[t].turnRate()) * DT;
    if (halfView[t] >= StrictMath.PI) {
      double delta = StrictMath.IEEEremainder(aim - heading[t], 2 * StrictMath.PI);
      heading[t] =
          StrictMath.IEEEremainder(
              heading[t] + StrictMath.max(-most, StrictMath.min(most, delta)), 2 * StrictMath.PI);
      return;
    }
    double off = StrictMath.IEEEremainder(heading[t] - direction[t], 2 * StrictMath.PI);
    double want = StrictMath.IEEEremainder(aim - direction[t], 2 * StrictMath.PI);
    off += StrictMath.max(-most, StrictMath.min(most, want - off));
    off = StrictMath.max(-halfView[t], StrictMath.min(halfView[t], off));
    heading[t] = StrictMath.IEEEremainder(direction[t] + off, 2 * StrictMath.PI);
  }

  TurretState state(int t) {
    boolean gone = destroyed[t];
    if (!gone) {
      // Its body may have gone since this step's aim, to a wave or a shot after it.
      gone = true;
      for (int f = 0; f < free.count; f++) {
        gone &= free.turret[f] != t;
      }
    }
    return new TurretState(
        defs[t].id(), x[t], y[t], radius, heading[t], team[t], direction[t], halfView[t] * 2, gone);
  }

  /** Adds the turrets' state to a state sum; a level without turrets adds nothing. */
  long hash(long hash) {
    long h = hash;
    for (int t = 0; t < defs.length; t++) {
      h = StateHash.mix(h, Double.doubleToLongBits(heading[t]));
      h = StateHash.mix(h, Double.doubleToLongBits(cooldown[t]));
      h = StateHash.mix(h, destroyed[t] ? 1 : 0);
    }
    return h;
  }
}
