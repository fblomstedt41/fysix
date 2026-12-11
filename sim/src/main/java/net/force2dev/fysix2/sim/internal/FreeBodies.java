package net.force2dev.fysix2.sim.internal;

import java.util.List;
import net.force2dev.fysix2.format.api.CargoDef;
import net.force2dev.fysix2.format.api.ContainerDef;
import net.force2dev.fysix2.format.api.FreeBodyDef;
import net.force2dev.fysix2.format.api.MineDef;
import net.force2dev.fysix2.format.api.TurretDef;
import net.force2dev.fysix2.format.api.WeaponDef;
import net.force2dev.fysix2.sim.api.FreeBodyState;
import net.force2dev.fysix2.sim.api.SimConstants;

/**
 * The loose objects: those the level starts with and those made while the game runs. Besides stones
 * and asteroids they are the level's explosive containers and mines (FX_R07.03.14, FX_R06.04.06)
 * and its cannon turrets (FX_R07.03.07), which collide, are hit and are pushed as loose objects
 * are. An anchored object stays where it is: nothing moves it, and it gives way to nothing.
 */
final class FreeBodies {

  /** The simulation names the objects it makes itself with this prefix and a running number. */
  private static final String MADE_PREFIX = "nr-";

  final FreeBodyDef[] defs = new FreeBodyDef[SimConstants.MAX_FREE_BODIES];
  final double[] x = new double[SimConstants.MAX_FREE_BODIES];
  final double[] y = new double[SimConstants.MAX_FREE_BODIES];
  final double[] vx = new double[SimConstants.MAX_FREE_BODIES];
  final double[] vy = new double[SimConstants.MAX_FREE_BODIES];

  /**
   * How far each object has turned, in radians counter clockwise, and how fast it turns, in radians
   * per second (FX_R04.25, docs/adr/0104). An object comes into the world at rest, unturned.
   */
  final double[] angle = new double[SimConstants.MAX_FREE_BODIES];

  final double[] spin = new double[SimConstants.MAX_FREE_BODIES];

  /**
   * Each object's drift: how fast it has moved against what it lies on ({@link #restsOn}), smoothed
   * over the last half second or so, in e/s. It tells an object at rest in a heap, whose speed
   * jitters from step to step though it goes nowhere (docs/adr/0104, addenda "a heap at rest stops
   * turning" and "a heap near a moving moon"; {@link LooseCollisions}).
   */
  final double[] driftX = new double[SimConstants.MAX_FREE_BODIES];

  final double[] driftY = new double[SimConstants.MAX_FREE_BODIES];

  /** What {@link #restsOn} holds for an object that lies on a wall or on nothing found yet. */
  static final int LEVEL = -1;

  /**
   * What each object lay on when its contacts last told: a body by its index, or {@link #LEVEL} for
   * a wall or nothing yet. Its drift is measured against it (docs/adr/0104, addendum "a heap near a
   * moving moon"; {@link LooseCollisions}).
   */
  final int[] restsOn = new int[SimConstants.MAX_FREE_BODIES];

  /** Whether each object was left inside a body at the end of the latest step. */
  final boolean[] crushed = new boolean[SimConstants.MAX_FREE_BODIES];

  /** What is left of each asteroid's hull; 0 for an object that cannot be destroyed. */
  final double[] hull = new double[SimConstants.MAX_FREE_BODIES];

  /** One bit for each shockwave that has pushed the object. */
  final long[] waved = new long[SimConstants.MAX_FREE_BODIES];

  /** What each object is. */
  final FreeBodyState.Kind[] kind = new FreeBodyState.Kind[SimConstants.MAX_FREE_BODIES];

  /** Whether each object stays where it is. */
  final boolean[] anchored = new boolean[SimConstants.MAX_FREE_BODIES];

  /** The impulse of a container's or a mine's blast; 0 for an object that does not explode. */
  final double[] strength = new double[SimConstants.MAX_FREE_BODIES];

  /** A mine's team, whose ships it lets pass, or a turret's; -1 for none. */
  final int[] team = new int[SimConstants.MAX_FREE_BODIES];

  /** How near a ship must come to set off a mine; 0 for any other object. */
  final double[] trigger = new double[SimConstants.MAX_FREE_BODIES];

  /** A turret's index among the level's turrets; -1 for any other object. */
  final int[] turret = new int[SimConstants.MAX_FREE_BODIES];

  /** The slot of the ship that laid a mine (FX_R06.04.06); -1 for any other object. */
  final int[] owner = new int[SimConstants.MAX_FREE_BODIES];

  /** Steps until a laid mine is armed: until then no ship coming near sets it off. */
  final int[] arming = new int[SimConstants.MAX_FREE_BODIES];

  /** Steps a laid mine has left to lie before it is gone; 0 for an object that lies for good. */
  final int[] lifeLeft = new int[SimConstants.MAX_FREE_BODIES];

  /** The weapon whose blast a laid mine has; null for any other object. */
  final WeaponDef[] blast = new WeaponDef[SimConstants.MAX_FREE_BODIES];

  /**
   * Where each object is put back to when it is lost, as an index among {@link Resets}' homes; -1
   * for an object that is not put back (FX_R07.13).
   */
  final int[] home = new int[SimConstants.MAX_FREE_BODIES];

  /** What the damage each object takes is multiplied by: a cargo's fragility, 1 for the rest. */
  final double[] fragility = new double[SimConstants.MAX_FREE_BODIES];

  /** The slot of the ship whose tether holds each object; -1 for none (FX_R04.24). */
  final int[] tetheredBy = new int[SimConstants.MAX_FREE_BODIES];

  /** The mother ship a part belongs to, by its index in the level; -1 for any other object. */
  final int[] mother = new int[SimConstants.MAX_FREE_BODIES];

  /** A part's index among its mother ship's class's parts; -1 for any other object. */
  final int[] part = new int[SimConstants.MAX_FREE_BODIES];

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
    angle[count] = 0;
    spin[count] = 0;
    driftX[count] = 0;
    driftY[count] = 0;
    restsOn[count] = LEVEL;
    crushed[count] = false;
    hull[count] = def.hull();
    waved[count] = 0;
    kind[count] = FreeBodyState.Kind.LOOSE;
    anchored[count] = def.anchored();
    strength[count] = 0;
    team[count] = -1;
    trigger[count] = 0;
    turret[count] = -1;
    owner[count] = -1;
    arming[count] = 0;
    lifeLeft[count] = 0;
    blast[count] = null;
    home[count] = -1;
    fragility[count] = 1;
    tetheredBy[count] = -1;
    mother[count] = -1;
    part[count] = -1;
    count++;
  }

  /** Puts a level's explosive container into the world, at rest (FX_R07.03.14). */
  void addContainer(ContainerDef def) {
    add(
        new FreeBodyDef(
            def.id(), def.x(), def.y(), 0, 0, def.radius(), def.mass(), def.hull(), List.of()));
    kind[count - 1] = FreeBodyState.Kind.CONTAINER;
    anchored[count - 1] = def.anchored();
    strength[count - 1] = def.strength();
  }

  /**
   * Puts a level's cargo into the world, at rest, with the hull the tuning values give a cargo
   * (FX_R07.03.12).
   */
  void addCargo(CargoDef def, Tuning tuning) {
    add(
        new FreeBodyDef(
            def.id(),
            def.x(),
            def.y(),
            0,
            0,
            def.radius(),
            def.mass(),
            tuning.cargoHull,
            List.of()));
    kind[count - 1] = FreeBodyState.Kind.CARGO;
    fragility[count - 1] = def.fragility();
  }

  /**
   * Puts one of a team mode's objects into the world (FX_R07.03.13): a flag, the ball or a crystal,
   * anchored at its home or loose.
   *
   * @param team a flag's team; -1 for the ball and a crystal
   */
  void addModeObject(
      String id,
      double px,
      double py,
      double pvx,
      double pvy,
      double radius,
      double mass,
      FreeBodyState.Kind what,
      int team,
      boolean anchor) {
    add(new FreeBodyDef(id, px, py, pvx, pvy, radius, mass, 0, List.of()));
    kind[count - 1] = what;
    anchored[count - 1] = anchor;
    this.team[count - 1] = team;
  }

  /** Puts a level's mine into the world, at rest, of the size the tuning values give mines. */
  void addMine(MineDef def, Tuning tuning) {
    add(
        new FreeBodyDef(
            def.id(),
            def.x(),
            def.y(),
            0,
            0,
            tuning.mineRadius,
            tuning.mineMass,
            tuning.mineHull,
            List.of()));
    kind[count - 1] = FreeBodyState.Kind.MINE;
    anchored[count - 1] = def.anchored();
    strength[count - 1] = def.strength();
    team[count - 1] = def.team();
    trigger[count - 1] = def.trigger();
  }

  /**
   * Puts a level's turret into the world: anchored, of the size and mass the tuning values give
   * turrets (FX_R07.03.07).
   *
   * @param index the turret's index among the level's turrets
   */
  void addTurret(TurretDef def, int index, Tuning tuning) {
    add(
        new FreeBodyDef(
            def.id(),
            def.x(),
            def.y(),
            0,
            0,
            tuning.turretRadius,
            tuning.turretMass,
            def.hull(),
            List.of()));
    kind[count - 1] = FreeBodyState.Kind.TURRET;
    anchored[count - 1] = true;
    team[count - 1] = def.team();
    turret[count - 1] = index;
  }

  /**
   * Puts a part of a mother ship into the world (FX_R03.12, docs/adr/0084): anchored, moved by its
   * ship, with its own hull. Its mass is its share of its class's, by its area; it sizes the part's
   * explosion.
   *
   * @param id the part's name in the level
   * @param motherShip the mother ship's index in the level
   * @param index the part's index among its class's parts
   * @param turretIndex the turret it carries, among the match's turrets; -1 for none
   */
  void addPart(
      String id,
      double px,
      double py,
      double radius,
      double mass,
      double hull,
      int team,
      int motherShip,
      int index,
      int turretIndex) {
    add(new FreeBodyDef(id, px, py, 0, 0, radius, mass, hull, List.of()));
    int f = count - 1;
    kind[f] = FreeBodyState.Kind.PART;
    anchored[f] = true;
    this.team[f] = team;
    turret[f] = turretIndex;
    mother[f] = motherShip;
    part[f] = index;
  }

  /**
   * Lays a mine of a weapon that lays mines (FX_R06.04.06): a mine as a level's, of the size, mass
   * and hull the tuning values give mines, named by the running number, that lets the layer's team
   * pass and blows up with the weapon's blast. There must be room for it.
   *
   * @param layer the slot of the ship that lays it
   * @param team the layer's team
   */
  void layMine(
      double px,
      double py,
      double pvx,
      double pvy,
      int layer,
      int team,
      WeaponDef weapon,
      Tuning tuning) {
    made++;
    add(
        new FreeBodyDef(
            MADE_PREFIX + made,
            px,
            py,
            pvx,
            pvy,
            tuning.mineRadius,
            tuning.mineMass,
            tuning.mineHull,
            List.of()));
    int f = count - 1;
    kind[f] = FreeBodyState.Kind.MINE;
    anchored[f] = weapon.mine().anchored();
    strength[f] = weapon.blastImpulse();
    this.team[f] = team;
    trigger[f] = weapon.mine().trigger();
    owner[f] = layer;
    arming[f] = (int) StrictMath.round(weapon.mine().arming() * SimConstants.TICKS_PER_SECOND);
    lifeLeft[f] =
        StrictMath.max(1, (int) StrictMath.round(weapon.life() * SimConstants.TICKS_PER_SECOND));
    blast[f] = weapon;
  }

  /** How many mines of a weapon a ship has laid that still lie. */
  int laidBy(int layer, WeaponDef weapon) {
    int n = 0;
    for (int f = 0; f < count; f++) {
      n += owner[f] == layer && blast[f] != null && blast[f].id().equals(weapon.id()) ? 1 : 0;
    }
    return n;
  }

  /** Tells whether an object is an asteroid, which damage can destroy (FX_R07.03.04). */
  boolean destructible(int i) {
    return defs[i].hull() > 0;
  }

  /** Tells whether an object blows up when it is set off: a container or a mine (FX_R05.10). */
  boolean explosive(int i) {
    return strength[i] > 0;
  }

  /** Takes a destroyed object out of the world; the last one takes its place. */
  void remove(int i) {
    count--;
    defs[i] = defs[count];
    x[i] = x[count];
    y[i] = y[count];
    vx[i] = vx[count];
    vy[i] = vy[count];
    angle[i] = angle[count];
    spin[i] = spin[count];
    driftX[i] = driftX[count];
    driftY[i] = driftY[count];
    restsOn[i] = restsOn[count];
    crushed[i] = crushed[count];
    hull[i] = hull[count];
    waved[i] = waved[count];
    kind[i] = kind[count];
    anchored[i] = anchored[count];
    strength[i] = strength[count];
    team[i] = team[count];
    trigger[i] = trigger[count];
    turret[i] = turret[count];
    owner[i] = owner[count];
    arming[i] = arming[count];
    lifeLeft[i] = lifeLeft[count];
    blast[i] = blast[count];
    home[i] = home[count];
    fragility[i] = fragility[count];
    tetheredBy[i] = tetheredBy[count];
    mother[i] = mother[count];
    part[i] = part[count];
    defs[count] = null;
    kind[count] = null;
    blast[count] = null;
  }

  /** Makes a new object while the game runs, named by the running number. */
  void make(double px, double py, double pvx, double pvy, double radius, double mass) {
    made++;
    add(new FreeBodyDef(MADE_PREFIX + made, px, py, pvx, pvy, radius, mass));
  }

  FreeBodyState state(int i) {
    FreeBodyDef def = defs[i];
    return new FreeBodyState(
        def.id(),
        x[i],
        y[i],
        vx[i],
        vy[i],
        def.radius(),
        def.mass(),
        hull[i],
        def.shape(),
        kind[i],
        anchored[i],
        team[i],
        trigger[i],
        angle[i],
        spin[i]);
  }

  /**
   * The share of an object's mass times its radius squared that its moment of inertia is, from the
   * tuning (FX_R04.25); 0 for an anchored object, which does not turn.
   */
  double inertiaShare(int i, Tuning tuning) {
    return anchored[i] ? 0 : tuning.spinInertia;
  }

  /**
   * A spin held to the tuning's most, either way (docs/adr/0104, addendum): a spin of more than a
   * fraction of a turn a frame would be seen as flicker, not turning. What is taken is lost.
   */
  static double capped(double spin, Tuning tuning) {
    return StrictMath.max(-tuning.spinMost, StrictMath.min(tuning.spinMost, spin));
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
      if (angle[i] != 0 || spin[i] != 0) {
        // Only an object that has turned adds these (docs/adr/0104), so that a world in which
        // nothing turns sums as it did.
        h = StateHash.mix(h, Double.doubleToLongBits(angle[i]));
        h = StateHash.mix(h, Double.doubleToLongBits(spin[i]));
      }
      if (driftX[i] != 0 || driftY[i] != 0) {
        // Only an object that has moved adds these, so that a world in which nothing moves sums as
        // it did (docs/adr/0104, addendum "a heap at rest stops turning").
        h = StateHash.mix(h, Double.doubleToLongBits(driftX[i]));
        h = StateHash.mix(h, Double.doubleToLongBits(driftY[i]));
      }
      if (restsOn[i] != LEVEL) {
        // Only an object that has lain on a body adds it (docs/adr/0104, addendum "a heap near a
        // moving moon").
        h = StateHash.mix(h, restsOn[i]);
      }
      if (kind[i] == FreeBodyState.Kind.LOOSE && anchored[i]) {
        // Only an anchored stone adds it (FX_R07.15), so that a world of stones sums as it did.
        h = StateHash.mix(h, 1);
      }
      if (kind[i] != FreeBodyState.Kind.LOOSE) {
        // Only the objects of W6 add these, so that a world of stones sums as it always has.
        // A fixed number per kind, so that the sum does not follow the enum's order.
        h =
            StateHash.mix(
                h,
                switch (kind[i]) {
                  case LOOSE -> 0;
                  case CONTAINER -> 1;
                  case MINE -> 2;
                  case TURRET -> 3;
                  case CARGO -> 4;
                  case FLAG -> 5;
                  case BALL -> 6;
                  case CRYSTAL -> 7;
                  case PART -> 8;
                });
        h = StateHash.mix(h, Double.doubleToLongBits(fragility[i]));
        h = StateHash.mix(h, anchored[i] ? 1 : 0);
        h = StateHash.mix(h, Double.doubleToLongBits(strength[i]));
        h = StateHash.mix(h, team[i]);
        h = StateHash.mix(h, Double.doubleToLongBits(trigger[i]));
        h = StateHash.mix(h, turret[i]);
        if (mother[i] >= 0) {
          // Only a mother ship's part adds these (docs/adr/0084).
          h = StateHash.mix(h, mother[i]);
          h = StateHash.mix(h, part[i]);
        }
        if (owner[i] >= 0) {
          // Only a laid mine adds these, so that a level's objects sum as they did.
          h = StateHash.mix(h, owner[i]);
          h = StateHash.mix(h, arming[i]);
          h = StateHash.mix(h, lifeLeft[i]);
        }
      }
    }
    return h;
  }
}
