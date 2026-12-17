package net.force2dev.fysix2.sim.internal;

import java.util.List;
import net.force2dev.fysix2.format.api.ShipDef;
import net.force2dev.fysix2.format.api.SideThrustersDef;
import net.force2dev.fysix2.format.api.SpawnDef;
import net.force2dev.fysix2.format.api.WeaponDef;
import net.force2dev.fysix2.sim.api.Ability;
import net.force2dev.fysix2.sim.api.Pilot;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.ShipState;
import net.force2dev.fysix2.sim.api.SimConstants;

/**
 * The ships of the slots: where they are, how they move and turn, and what they sit on. The
 * players' slots come first; after them come the slots of the ships the computer flies (FX_R12.06),
 * which wait out of play until a ship of the level is put in them.
 */
final class Ships {

  /** A ship in flight. */
  static final int NOT_LANDED = -1;

  /** A ship landed on a wall. Otherwise {@link #landedOn} is the index of a body. */
  static final int ON_WALL = -2;

  private static final double DT = SimConstants.TICK_SECONDS;

  final int count;
  final double[] x;
  final double[] y;
  final double[] vx;
  final double[] vy;
  final double[] heading;
  final double[] turnRate;
  final double[] thrust;

  /**
   * Which way each ship's side thrusters push in the step: 1 to its left, -1 to its right, 0 not at
   * all (FX_R03.14, docs/adr/0112).
   */
  final int[] side;

  /**
   * How fast each ship turns from its side thrusters, in radians per second, counter-clockwise
   * positive: added to the turn its pilot steers, and stopped by the class's stabiliser once the
   * thrusters stop (docs/adr/0112).
   */
  final double[] sideSpin;

  /** What each ship sits landed on: {@link #NOT_LANDED}, {@link #ON_WALL}, or a body's index. */
  final int[] landedOn;

  /** A landed ship's place relative to the body it sits on, or its fixed place on a wall. */
  final double[] restX;

  final double[] restY;

  /** Whether each ship was left inside a body at the end of the latest step. */
  final boolean[] crushed;

  /**
   * The class each slot flies, or null for the flight lab's ship, which is made of the tuning
   * values so that the panel can change it while it flies (docs/adr/0021).
   */
  final ShipDef[] classes;

  /** The fuel in each ship's tank. */
  final double[] fuel;

  /** The share of a full tank a ship starts and comes back with: less on a scarce level. */
  private double tankShare = 1;

  /** Each slot's team. */
  final int[] team;

  /** What each ship of a class has left (FX_R03.08). */
  final double[] hull;

  final double[] shield;

  /**
   * The four parts of each ship's shield under rules that lay it in directions (FX_R06.11,
   * docs/adr/0114), in the order {@link #FRONT}, {@link #LEFT}, {@link #BACK}, {@link #RIGHT};
   * their sum is {@link #shield}. All zero for a ship whose shield is one whole.
   */
  final double[][] sectors;

  /** Whether the rules lay every shield in four parts (docs/adr/0114). */
  private final boolean inDirections;

  /** The parts of a shield in directions, counter-clockwise from the nose. */
  static final int FRONT = 0;

  static final int LEFT = 1;

  static final int BACK = 2;

  static final int RIGHT = 3;

  static final int SECTORS = 4;
  final double[] energy;

  /** Seconds since each ship was last hurt; the shield recharges after a pause (FX_R06.05). */
  final double[] sinceHurt;

  /**
   * Steps until each ship's primary weapon can fire again; in steps, so that a rate that divides
   * the step rate is exact.
   */
  final double[] cooldown;

  /** Steps until the second weapon may fire again (FX_R06.04.07). */
  final double[] secondCooldown;

  /** Whether each ship has been destroyed. */
  final boolean[] destroyed;

  /** Lives each slot has left, counting the ship in play (FX_R09.04). */
  final int[] lives;

  /** Steps until a destroyed ship comes back (FX_R02.10). */
  final int[] respawnIn;

  /** Steps a ship that came back cannot be hurt, unless it fires first (FX_R02.10). */
  final int[] invulnerable;

  /** Each slot's ability. */
  final Ability[] ability;

  /** Whether the ability button was held in the previous step, to tell a new press. */
  final boolean[] abilityHeld;

  /** Steps left of an afterburner burst (FX_R06.04.09). */
  final int[] burst;

  /** Whether the brake was on in the latest step (FX_R06.04.10). */
  final boolean[] braking;

  /** Steps until the ability can be used again: the jump's charge (FX_R06.04.11). */
  final int[] charge;

  /**
   * Where each ship comes back once a checkpoint pad (FX_R07.03.08) or a race's gate (FX_R09.05)
   * has given it a place; until then, at the start points.
   */
  final boolean[] placed;

  final double[] placeX;
  final double[] placeY;
  final double[] placeHeading;

  /** The rounds of ammunition left, per slot and weapon mount (FX_R03.06). */
  final int[][] rounds;

  /** The rounds each slot's pilot chose to carry: what it comes back with and fills up to. */
  final int[][] load;

  /** What one round of each mount's weapon weighs: its shot's mass. */
  private final double[][] roundMass;

  /** What each ship's mass and size are multiplied by for a while after a pickup (FX_R03.10). */
  final double[] massFactor;

  final double[] sizeFactor;

  /**
   * The size factor each ship is to have; it takes it as soon as the larger circle fits where the
   * ship is, and at once when smaller.
   */
  final double[] sizeTarget;

  /** Steps left of a change of mass or size; 0 when there is none. */
  final int[] changeLeft;

  /**
   * The mass of what each ship carries in a team mode, a flag or crystals (FX_R09.08); 0 in every
   * other mode, so that a ship weighs what it did before W8.
   */
  final double[] modeMass;

  /**
   * The players' ships at their start points, and after them the computer's slots, out of play.
   *
   * @param computers how many slots the computer's ships have
   * @param inDirections whether the rules lay every shield in four parts (docs/adr/0114)
   */
  Ships(
      List<SpawnDef> spawns,
      int players,
      List<Pilot> pilots,
      List<WeaponDef> weapons,
      int computers,
      boolean inDirections) {
    this.inDirections = inDirections;
    int all = players + computers;
    count = all;
    x = new double[all];
    y = new double[all];
    vx = new double[all];
    vy = new double[all];
    heading = new double[all];
    turnRate = new double[all];
    thrust = new double[all];
    side = new int[all];
    sideSpin = new double[all];
    landedOn = new int[all];
    restX = new double[all];
    restY = new double[all];
    crushed = new boolean[all];
    classes = new ShipDef[all];
    fuel = new double[all];
    team = new int[all];
    hull = new double[all];
    shield = new double[all];
    sectors = new double[all][SECTORS];
    energy = new double[all];
    sinceHurt = new double[all];
    cooldown = new double[all];
    secondCooldown = new double[all];
    destroyed = new boolean[all];
    lives = new int[all];
    respawnIn = new int[all];
    invulnerable = new int[all];
    ability = new Ability[all];
    abilityHeld = new boolean[all];
    burst = new int[all];
    braking = new boolean[all];
    charge = new int[all];
    placed = new boolean[all];
    placeX = new double[all];
    placeY = new double[all];
    placeHeading = new double[all];
    rounds = new int[all][];
    load = new int[all][];
    roundMass = new double[all][];
    massFactor = new double[all];
    sizeFactor = new double[all];
    sizeTarget = new double[all];
    changeLeft = new int[all];
    modeMass = new double[all];
    for (int i = players; i < all; i++) {
      // A computer's slot waits out of play, with no class and no life, until a ship is put in it.
      massFactor[i] = 1;
      sizeFactor[i] = 1;
      sizeTarget[i] = 1;
      team[i] = -1;
      ability[i] = Ability.NONE;
      rounds[i] = new int[0];
      load[i] = new int[0];
      roundMass[i] = new double[0];
      landedOn[i] = NOT_LANDED;
      destroyed[i] = true;
    }
    for (int i = 0; i < players; i++) {
      massFactor[i] = 1;
      sizeFactor[i] = 1;
      sizeTarget[i] = 1;
      if (!pilots.isEmpty()) {
        classes[i] = pilots.get(i).ship();
        fuel[i] = classes[i].fuel();
        team[i] = pilots.get(i).team();
        hull[i] = classes[i].hull();
        fillShield(i);
        energy[i] = classes[i].energy();
        lives[i] = pilots.get(i).lives();
        ability[i] = pilots.get(i).ability();
        List<Integer> chosen = pilots.get(i).rounds();
        load[i] = new int[chosen.size()];
        roundMass[i] = new double[chosen.size()];
        for (int w = 0; w < chosen.size(); w++) {
          load[i][w] = chosen.get(w);
          roundMass[i][w] = shotMass(weapons, classes[i].weapons().get(w));
        }
        rounds[i] = load[i].clone();
      } else {
        team[i] = i;
        ability[i] = Ability.NONE;
        rounds[i] = new int[0];
        load[i] = new int[0];
        roundMass[i] = new double[0];
      }
      landedOn[i] = NOT_LANDED;
      SpawnDef spawn = spawns.get(i);
      x[i] = spawn.x();
      y[i] = spawn.y();
      heading[i] = StrictMath.toRadians(spawn.headingDegrees());
    }
  }

  /**
   * Gives a computer's slot a ship of a class, with full magazines, one life and no equipment, on a
   * team (FX_R12.06). It is still out of play: {@link Respawns#bringIn} puts it at its place.
   */
  void equip(int i, ShipDef ship, int shipTeam, List<WeaponDef> weapons) {
    classes[i] = ship;
    team[i] = shipTeam;
    lives[i] = 1;
    ability[i] = Ability.NONE;
    load[i] = new int[ship.weapons().size()];
    roundMass[i] = new double[ship.weapons().size()];
    for (int w = 0; w < load[i].length; w++) {
      load[i][w] = ship.magazine(ship.weapons().get(w));
      roundMass[i][w] = shotMass(weapons, ship.weapons().get(w));
    }
    rounds[i] = load[i].clone();
    placed[i] = false;
    abilityHeld[i] = false;
    respawnIn[i] = 0;
  }

  /** The radius of the ship's collision circle (FX_R03.03), times a pickup's change of size. */
  double radius(int i, Tuning tuning) {
    return classes[i] == null ? tuning.shipRadius : classes[i].radius() * sizeFactor[i];
  }

  /** The acceleration at full throttle: the engine's force over the total mass (FX_R03.02). */
  double acceleration(int i, Tuning tuning) {
    return classes[i] == null ? tuning.shipThrustAccel : classes[i].engineForce() / mass(i, tuning);
  }

  /**
   * The ship's total mass: hull, equipment, ammunition and fuel (FX_R03.02, FX_R03.06), times a
   * pickup's change of mass (FX_R03.10); the flight lab's ship weighs 1.
   */
  double mass(int i, Tuning tuning) {
    return classes[i] == null
        ? 1.0
        : (classes[i].totalMass(fuel[i]) + carried(i) + modeMass[i]) * massFactor[i];
  }

  /**
   * Changes a ship's mass and size for a while, in place of any change it had (FX_R03.10). The mass
   * changes at once; the size as {@link #resize} lets it.
   */
  void change(int i, double mass, double size, int steps) {
    massFactor[i] = mass;
    sizeTarget[i] = size;
    changeLeft[i] = steps;
  }

  /** Counts down a change of mass or size; when it is over the ship is to be as it was. */
  void wearOff(int i) {
    if (changeLeft[i] > 0 && --changeLeft[i] == 0) {
      massFactor[i] = 1;
      sizeTarget[i] = 1;
    }
  }

  /**
   * Gives a ship the size it is to have: at once when smaller, and when larger only if the larger
   * circle fits where the ship is, so that a ship never grows into a wall or a body (FX_R04.19). A
   * landed ship lets go of what it sits on, so that it settles anew at its new size.
   *
   * @param fits tells whether a circle of a radius fits at the ship's place
   */
  void resize(int i, java.util.function.DoublePredicate fits) {
    if (sizeFactor[i] == sizeTarget[i] || classes[i] == null) {
      return;
    }
    if (sizeTarget[i] < sizeFactor[i] || fits.test(classes[i].radius() * sizeTarget[i])) {
      sizeFactor[i] = sizeTarget[i];
      landedOn[i] = NOT_LANDED;
    }
  }

  /** What the equipment and the rounds a ship carries weigh. */
  private double carried(int i) {
    double mass = ability[i] == Ability.NONE ? 0 : classes[i].equipment().get(ability[i].item());
    for (int w = 0; w < rounds[i].length; w++) {
      mass += rounds[i][w] * roundMass[i][w];
    }
    return mass;
  }

  /** The mass of one round of a weapon, as the match has it; 0 for a weapon it lacks. */
  static double shotMass(List<WeaponDef> weapons, String id) {
    for (WeaponDef weapon : weapons) {
      if (weapon.id().equals(id)) {
        return weapon.shotMass();
      }
    }
    return 0;
  }

  /** The full rotation speed, in radians per second. */
  double maxTurnRate(int i, Tuning tuning) {
    return classes[i] == null ? tuning.shipTurnRate : StrictMath.toRadians(classes[i].turnRate());
  }

  /** Turns the ship: the turn rate ramps quickly to its maximum and stops quickly (FX_R02.01). */
  void steer(int i, PlayerInput input, Tuning tuning) {
    double rate = maxTurnRate(i, tuning);
    double target;
    double seconds;
    if (input.hasAim()) {
      // "Point there": turn the short way, as fast as allowed, but never faster than the ship
      // can brake before it reaches the aim, so that it settles without swinging past.
      double difference =
          StrictMath.IEEEremainder(input.aimAngle() - heading[i], 2.0 * StrictMath.PI);
      double distance = StrictMath.abs(difference);
      double braking = tuning.shipTurnRamp > 0 ? rate / tuning.shipTurnRamp : Double.MAX_VALUE;
      double wanted =
          StrictMath.min(
              rate, StrictMath.min(StrictMath.sqrt(2.0 * braking * distance) * 0.9, distance / DT));
      // The side thrusters' turn adds to the pilot's, so the pilot asks for what is left of it.
      target = StrictMath.signum(difference) * wanted - sideSpin[i];
      seconds = tuning.shipTurnRamp;
    } else {
      // A positive command turns right, which is clockwise: a decreasing angle.
      target = -input.turn() * rate;
      seconds = input.turn() != 0 ? tuning.shipTurnRamp : tuning.shipTurnStop;
    }
    double maxChange = seconds > 0 ? rate / seconds * DT : Double.MAX_VALUE;
    double change = target - turnRate[i];
    turnRate[i] += StrictMath.max(-maxChange, StrictMath.min(maxChange, change));
    heading[i] = StrictMath.IEEEremainder(heading[i] + turnRate[i] * DT, 2.0 * StrictMath.PI);
    thrust[i] = input.thrust();
    side[i] = 0;
    // A landed ship's thrusters do nothing until the engine lifts it, and so burn no fuel.
    if (classes[i] != null && classes[i].sideThrusters() != null && (!landed(i) || thrust[i] > 0)) {
      side[i] =
          (input.isHeld(PlayerInput.BUTTON_SIDE_LEFT) ? 1 : 0)
              - (input.isHeld(PlayerInput.BUTTON_SIDE_RIGHT) ? 1 : 0);
    }
  }

  /**
   * Turns a ship by its side thrusters in the step (FX_R03.14, docs/adr/0112). While they push,
   * their force, acting {@code offset} ahead of the centre of mass, turns the ship as it would a
   * disc of the ship's radius and its whole mass. Their turn and the pilot's together are never
   * faster than the class's full turn rate. The point of action scales with the ship's size. Once
   * they stop, the stabiliser takes the turn away at the full turn rate over the class's settling
   * time. A class without side thrusters is not touched.
   */
  void turnBySideThrusters(int i, Tuning tuning) {
    if (classes[i] == null || classes[i].sideThrusters() == null) {
      return;
    }
    SideThrustersDef thrusters = classes[i].sideThrusters();
    double most = maxTurnRate(i, tuning);
    double spin;
    if (side[i] != 0) {
      double r = radius(i, tuning);
      double inertia = mass(i, tuning) * r * r / 2;
      double turn = side[i] * thrusters.force() * thrusters.offset() * sizeFactor[i] / inertia;
      spin = sideSpin[i] + turn * DT;
    } else {
      double stop = most / thrusters.settle() * DT;
      spin =
          StrictMath.abs(sideSpin[i]) <= stop
              ? 0
              : sideSpin[i] - StrictMath.signum(sideSpin[i]) * stop;
    }
    double low = StrictMath.max(-most, -most - turnRate[i]);
    double high = StrictMath.min(most, most - turnRate[i]);
    sideSpin[i] = StrictMath.max(low, StrictMath.min(high, spin));
    heading[i] = StrictMath.IEEEremainder(heading[i] + sideSpin[i] * DT, 2.0 * StrictMath.PI);
  }

  /**
   * The push of a ship's side thrusters in the step, as an acceleration to its left in e/s²: their
   * force over the ship's mass, negative to its right, 0 when they do not push.
   */
  double sidePush(int i, Tuning tuning) {
    return side[i] == 0 ? 0 : side[i] * classes[i].sideThrusters().force() / mass(i, tuning);
  }

  /** Tells whether a slot is still in the match: in play, or destroyed with a life left. */
  boolean inMatch(int i) {
    return !destroyed[i] || lives[i] > 0;
  }

  /**
   * Fills every tank to a share of its class's full tank, as a level with scarce fuel does
   * (FX_R03.09); the ships come back with the same share.
   */
  void fillTanks(double share) {
    tankShare = share;
    for (int i = 0; i < count; i++) {
      if (classes[i] != null) {
        fuel[i] = classes[i].fuel() * share;
      }
    }
  }

  /**
   * The fuel a full tank holds on this level: the class's tank, or the share of it a level with
   * scarce fuel gives (FX_R03.09).
   */
  double tank(int i) {
    return classes[i].fuel() * tankShare;
  }

  /** Gives a ship a place to come back at, pointing a way, in radians. */
  void placeAt(int i, double px, double py, double headingRadians) {
    placed[i] = true;
    placeX[i] = px;
    placeY[i] = py;
    placeHeading[i] = headingRadians;
  }

  /**
   * Whether a ship's shield lies in four parts, one to each side (FX_R06.11): under rules that say
   * so, for a ship whose class has a shield and is no mother ship, whose shield is its parts'.
   */
  boolean directional(int i) {
    return inDirections
        && classes[i] != null
        && classes[i].shield() > 0
        && classes[i].mother() == null;
  }

  /** The most shield a ship holds: its class's, in each of the four parts when it has them. */
  double fullShield(int i) {
    return classes[i].shield() * (directional(i) ? SECTORS : 1);
  }

  /** Fills a ship's shield, every part of it. */
  void fillShield(int i) {
    for (int s = 0; s < SECTORS; s++) {
      sectors[i][s] = directional(i) ? classes[i].shield() : 0;
    }
    shield[i] = fullShield(i);
  }

  /** Empties a ship's shield, every part of it. */
  void emptyShield(int i) {
    for (int s = 0; s < SECTORS; s++) {
      sectors[i][s] = 0;
    }
    shield[i] = 0;
  }

  /**
   * The part of a ship's shield that faces a direction from its centre: the front within 45 degrees
   * of the nose, the back within 45 degrees of the tail, and the left or the right between them.
   */
  int sectorFacing(int i, double towardX, double towardY) {
    double towards = StrictMath.atan2(towardY, towardX);
    double off = StrictMath.IEEEremainder(towards - heading[i], 2.0 * StrictMath.PI);
    double quarter = StrictMath.PI / 4;
    if (StrictMath.abs(off) <= quarter) {
      return FRONT;
    }
    if (StrictMath.abs(off) >= 3 * quarter) {
      return BACK;
    }
    return off > 0 ? LEFT : RIGHT;
  }

  /** Gives a ship of a class everything it had when it was new. */
  void refill(int i) {
    hull[i] = classes[i].hull();
    fillShield(i);
    energy[i] = classes[i].energy();
    fuel[i] = tank(i);
    sinceHurt[i] = 0;
    cooldown[i] = 0;
    secondCooldown[i] = 0;
    burst[i] = 0;
    braking[i] = false;
    charge[i] = 0;
    rounds[i] = load[i].clone();
    massFactor[i] = 1;
    sizeFactor[i] = 1;
    sizeTarget[i] = 1;
    changeLeft[i] = 0;
  }

  boolean landed(int i) {
    return landedOn[i] != NOT_LANDED;
  }

  ShipState state(int i, double radius) {
    return new ShipState(
        x[i],
        y[i],
        vx[i],
        vy[i],
        heading[i],
        turnRate[i] + sideSpin[i],
        thrust[i],
        radius,
        landed(i),
        side[i] == 0 ? 0 : side[i] * classes[i].sideThrusters().force() / classes[i].engineForce());
  }

  /** Adds one ship's state to a state sum, in a fixed order. */
  long hash(long hash, int i) {
    long h = hash;
    h = StateHash.mix(h, Double.doubleToLongBits(x[i]));
    h = StateHash.mix(h, Double.doubleToLongBits(y[i]));
    h = StateHash.mix(h, Double.doubleToLongBits(vx[i]));
    h = StateHash.mix(h, Double.doubleToLongBits(vy[i]));
    h = StateHash.mix(h, Double.doubleToLongBits(heading[i]));
    h = StateHash.mix(h, Double.doubleToLongBits(turnRate[i]));
    h = StateHash.mix(h, landedOn[i]);
    h = StateHash.mix(h, Double.doubleToLongBits(restX[i]));
    h = StateHash.mix(h, Double.doubleToLongBits(restY[i]));
    h = StateHash.mix(h, crushed[i] ? 1 : 0);
    if (side[i] != 0 || sideSpin[i] != 0) {
      // Only while the side thrusters act, so that every sum of a match without them holds.
      h = StateHash.mix(h, side[i]);
      h = StateHash.mix(h, Double.doubleToLongBits(sideSpin[i]));
    }
    if (classes[i] != null) {
      // The flight lab's ship has no tank; its state is what it was before ship classes came.
      h = StateHash.mix(h, Double.doubleToLongBits(fuel[i]));
      h = StateHash.mix(h, Double.doubleToLongBits(hull[i]));
      h = StateHash.mix(h, Double.doubleToLongBits(shield[i]));
      if (directional(i)) {
        // Only under rules that lay shields in directions are there parts, so every other sum
        // holds.
        for (int s = 0; s < SECTORS; s++) {
          h = StateHash.mix(h, Double.doubleToLongBits(sectors[i][s]));
        }
      }
      h = StateHash.mix(h, Double.doubleToLongBits(energy[i]));
      h = StateHash.mix(h, Double.doubleToLongBits(sinceHurt[i]));
      h = StateHash.mix(h, Double.doubleToLongBits(cooldown[i]));
      h = StateHash.mix(h, Double.doubleToLongBits(secondCooldown[i]));
      h = StateHash.mix(h, destroyed[i] ? 1 : 0);
      h = StateHash.mix(h, lives[i]);
      h = StateHash.mix(h, respawnIn[i]);
      h = StateHash.mix(h, invulnerable[i]);
      h = StateHash.mix(h, abilityHeld[i] ? 1 : 0);
      h = StateHash.mix(h, burst[i]);
      h = StateHash.mix(h, braking[i] ? 1 : 0);
      h = StateHash.mix(h, placed[i] ? 1 : 0);
      h = StateHash.mix(h, Double.doubleToLongBits(placeX[i]));
      h = StateHash.mix(h, Double.doubleToLongBits(placeY[i]));
      h = StateHash.mix(h, Double.doubleToLongBits(placeHeading[i]));
      // A fixed number per piece of equipment, so that the sum does not follow the enum's order.
      h =
          StateHash.mix(
              h,
              switch (ability[i]) {
                case NONE -> 0;
                case AFTERBURNER -> 1;
                case BRAKE -> 2;
                case JUMP -> 3;
                case SHIELD_PULSE -> 4;
              });
      if (charge[i] != 0 || ability[i] == Ability.JUMP) {
        // Only a ship that has jumped has a charge: the sum of any other is what it was.
        h = StateHash.mix(h, charge[i]);
      }
      for (int r : rounds[i]) {
        h = StateHash.mix(h, r);
      }
      h = StateHash.mix(h, Double.doubleToLongBits(massFactor[i]));
      h = StateHash.mix(h, Double.doubleToLongBits(sizeFactor[i]));
      h = StateHash.mix(h, Double.doubleToLongBits(sizeTarget[i]));
      h = StateHash.mix(h, changeLeft[i]);
    }
    return h;
  }
}
