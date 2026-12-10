package net.force2dev.fysix2.sim.internal;

import java.util.List;
import net.force2dev.fysix2.format.api.TuningSet;

/** The tuning values the simulation uses, read once and updated by commands. */
public final class Tuning {

  double shipRadius;
  double shipThrustAccel;
  double shipTurnRate;
  double shipTurnRamp;
  double shipTurnStop;
  double gravityShipFactor;
  double gravityFreeBodyFactor;
  double wallRestitution;
  double wallFriction;
  double bodyRestitution;
  double bodyFriction;
  double hardSpeedCap;
  double softSpeedCap;
  double softCapSeconds;
  double landingSpeed;
  double landingTilt;
  double landingSlide;
  double selfHitDelay;
  double wallDamageThreshold;
  double wallDamageFactor;
  double shipDamageThreshold;
  double shipDamageFactor;
  double shipRestitution;
  double respawnDelay;
  double invulnerableTime;
  double afterburnerFactor;
  double afterburnerTime;
  double afterburnerFuelRate;

  /** Fuel the engine burns per second at full thrust, when the rules and the level use fuel. */
  double fuelEngineRate;

  /** The share of a full tank a ship has on a level with scarce fuel (FX_R03.09). */
  double fuelScarceShare;

  /** The push back toward the field per e beyond a soft edge, in e/s² (FX_R07.05). */
  double edgeSoftPush;

  /** Fuel a pad gives a landed ship per second (FX_R02.12). */
  double padFuelRate;

  /** Hull a pad mends per second (FX_R02.12). */
  double padRepairRate;

  /** Seconds added to a racer's time each time it is destroyed (FX_R09.05). */
  double raceRespawnPenalty;

  /**
   * Seconds a racer may go without coming nearer its next gate before it is brought back at its
   * last gate, with the penalty: a racer swept past a gate is never lost for good.
   */
  double raceLostTime;

  double waveFrontSpeed;
  double waveFrontWidth;
  double waveSmallRadius;
  double waveMediumRadius;
  double waveLargeRadius;
  double waveSmallImpulse;
  double waveMediumImpulse;
  double waveLargeImpulse;
  double waveDamageReach;
  double waveDamagePerImpulse;
  double waveMediumMass;
  double waveLargeMass;
  double shrapnelPerMass;
  double waveLeastMass;
  double jetRange;
  double jetHalfAngle;
  double jetReferenceForce;

  /** A mine's radius, mass and hull (FX_R06.04.06). */
  double mineRadius;

  double mineMass;
  double mineHull;

  /** How far a container's or a mine's blast reaches per unit of its strength, in e (FX_R05.10). */
  double explosiveReachPerImpulse;

  /** The least impulse of a shockwave that sets off a container or a mine it passes (FX_R05.10). */
  double explosiveWaveTrigger;

  /** A turret's radius and mass, which decides how large its explosion is (FX_R07.03.07). */
  double turretRadius;

  double turretMass;

  /** How near the barrel must point to where the shot will meet the ship, in radians. */
  double turretAimTolerance;

  /** How near a ship's circle must come to a pickup's middle to take it, in e (FX_R07.03.11). */
  double pickupRadius;

  /** How long a pickup's change of mass or size lasts, in seconds (FX_R03.10). */
  double pickupChangeTime;

  /**
   * The tether's length unstretched, in e: how near the ship's centre an object's must be for the
   * ship to hook it, and how far apart the two hang (FX_R04.24).
   */
  double tetherLength;

  /** How hard the tether pulls per e it is stretched, in mass units per s². */
  double tetherStiffness;

  /**
   * How much of the critical damping the tether has: how soon a bounce dies out; above 1 it creeps.
   */
  double tetherDamping;

  /** The pull of its stretch at which the tether breaks, in mass units times e/s². */
  double tetherBreakForce;

  /** The damage a cargo takes before it breaks, times its fragility (FX_R07.03.12). */
  double cargoHull;

  /**
   * How far beyond touching, in e, a ship's circle may be from a flag's or a crystal's and still
   * take it or bring it back (FX_R09.07, FX_R09.01.07): an object at home stands anchored, and a
   * ship that bumps it is pushed off before the circles overlap.
   */
  double modeReach;

  /** The most crystals a ship carries at once in Samlarkamp (FX_R09.01.07). */
  double collectCarry;

  /**
   * How long, in seconds, a ship of a team mode flies on an empty tank before it is brought back,
   * leaving what it carries; one that sits landed dry comes back after `respawn.delay` (flight-lab
   * judge W8, H1; docs/adr/0090).
   */
  double modeDryTime;

  /**
   * How near a ship's hull must come to a body's surface for a near pass (FX_R13.05), as a share of
   * the body's radius.
   */
  double featNearPass;

  /**
   * How far gravity must turn a shot that hits for the hit to be curved (FX_R13.05), in radians.
   */
  double featCurve;

  /** How far a jump moves a ship along its nose, in e (FX_R06.04.11). */
  double jumpDistance;

  /** Seconds after a jump before the next can be made (FX_R06.04.11). */
  double jumpCharge;

  /** The impulse of a shield pulse per point of shield it empties (FX_R06.04.12). */
  double pulseImpulsePerShield;

  /** How far a shield pulse's wave reaches, in e. */
  double pulseReach;

  /** What a shield pulse's wave does to a ship near its centre, per unit of impulse. */
  double pulseDamagePerImpulse;

  /**
   * The share of a wave's push that reaches what lies behind a wall or a body, seen from the wave's
   * centre (FX_R14.06, docs/adr/0104), 0 to 1.
   */
  double waveShadowShare;

  /**
   * How near a wave's centre, in e, a wall may be crossed without shading: the wall the blast
   * bursts on, its face or a hair inside it (FX_R14.06, docs/adr/0104, addendum).
   */
  double waveShadowGrace;

  /** The fastest a loose object turns, in radians a second (FX_R04.25). */
  double spinMost;

  /**
   * A loose object's moment of inertia as a share of its mass times its radius squared: 0.5 for a
   * disc (FX_R04.25, docs/adr/0104).
   */
  double spinInertia;

  /**
   * The friction between two things that collide when one of them is a loose object, 0 to 1: how
   * much of the speed along the contact a hit takes, as a share of the speed across it, which also
   * sets the object turning (FX_R04.25).
   */
  double objectFriction;

  Tuning(TuningSet set) {
    shipRadius = set.value("ship.radius");
    shipThrustAccel = set.value("ship.thrustAccel");
    shipTurnRate = StrictMath.toRadians(set.value("ship.turnRate"));
    shipTurnRamp = set.value("ship.turnRamp");
    shipTurnStop = set.value("ship.turnStop");
    gravityShipFactor = set.value("gravity.shipFactor");
    gravityFreeBodyFactor = set.value("gravity.freeBodyFactor");
    wallRestitution = set.value("wall.restitution");
    wallFriction = set.value("wall.friction");
    bodyRestitution = set.value("body.restitution");
    bodyFriction = set.value("body.friction");
    hardSpeedCap = set.value("speed.hardCap");
    softSpeedCap = set.value("speed.softCap");
    softCapSeconds = set.value("speed.softCapTime");
    landingSpeed = set.value("landing.maxSpeed");
    landingTilt = StrictMath.toRadians(set.value("landing.maxTilt"));
    landingSlide = set.value("landing.maxSlide");
    selfHitDelay = set.value("weapon.selfHitDelay");
    wallDamageThreshold = set.value("damage.wallThreshold");
    wallDamageFactor = set.value("damage.wallFactor");
    shipDamageThreshold = set.value("damage.shipThreshold");
    shipDamageFactor = set.value("damage.shipFactor");
    shipRestitution = set.value("ship.restitution");
    respawnDelay = set.value("respawn.delay");
    invulnerableTime = set.value("respawn.invulnerable");
    afterburnerFactor = set.value("afterburner.factor");
    afterburnerTime = set.value("afterburner.time");
    afterburnerFuelRate = set.value("afterburner.fuelRate");
    fuelEngineRate = set.value("fuel.engineRate");
    fuelScarceShare = set.value("fuel.scarceShare");
    edgeSoftPush = set.value("edge.softPush");
    padFuelRate = set.value("pad.fuelRate");
    padRepairRate = set.value("pad.repairRate");
    raceRespawnPenalty = set.value("race.respawnPenalty");
    raceLostTime = set.value("race.lostTime");
    waveFrontSpeed = set.value("wave.frontSpeed");
    waveFrontWidth = set.value("wave.frontWidth");
    waveSmallRadius = set.value("wave.smallRadius");
    waveMediumRadius = set.value("wave.mediumRadius");
    waveLargeRadius = set.value("wave.largeRadius");
    waveSmallImpulse = set.value("wave.smallImpulse");
    waveMediumImpulse = set.value("wave.mediumImpulse");
    waveLargeImpulse = set.value("wave.largeImpulse");
    waveDamageReach = set.value("wave.damageReach");
    waveDamagePerImpulse = set.value("wave.damagePerImpulse");
    waveMediumMass = set.value("wave.mediumMass");
    waveLargeMass = set.value("wave.largeMass");
    shrapnelPerMass = set.value("shrapnel.perMass");
    waveLeastMass = set.value("wave.leastMass");
    jetRange = set.value("jet.range");
    jetHalfAngle = set.value("jet.halfAngle");
    jetReferenceForce = set.value("jet.referenceForce");
    mineRadius = set.value("mine.radius");
    mineMass = set.value("mine.mass");
    mineHull = set.value("mine.hull");
    explosiveReachPerImpulse = set.value("explosive.reachPerImpulse");
    explosiveWaveTrigger = set.value("explosive.waveTrigger");
    turretRadius = set.value("turret.radius");
    turretMass = set.value("turret.mass");
    turretAimTolerance = StrictMath.toRadians(set.value("turret.aimTolerance"));
    pickupRadius = set.value("pickup.radius");
    pickupChangeTime = set.value("pickup.changeTime");
    tetherLength = set.value("tether.length");
    tetherStiffness = set.value("tether.stiffness");
    tetherDamping = set.value("tether.damping");
    tetherBreakForce = set.value("tether.breakForce");
    cargoHull = set.value("cargo.hull");
    modeReach = set.value("mode.reach");
    collectCarry = set.value("collect.carry");
    modeDryTime = set.value("mode.dryTime");
    featNearPass = set.value("feat.nearPass");
    featCurve = StrictMath.toRadians(set.value("feat.curveDegrees"));
    jumpDistance = set.value("jump.distance");
    jumpCharge = set.value("jump.charge");
    pulseImpulsePerShield = set.value("shieldPulse.impulsePerShield");
    pulseReach = set.value("shieldPulse.reach");
    pulseDamagePerImpulse = set.value("shieldPulse.damagePerImpulse");
    waveShadowShare = set.value("wave.shadowShare");
    waveShadowGrace = set.value("wave.shadowGrace");
    spinMost = set.value("spin.most");
    spinInertia = set.value("spin.inertia");
    objectFriction = set.value("object.friction");
  }

  /** A gravity factor scales the pull by 0 to 2 (FX_R04.06). */
  private static final double MAX_GRAVITY_FACTOR = 2.0;

  /** The names of the values the simulation uses, in a fixed order. */
  static final List<String> NAMES =
      List.of(
          "ship.radius",
          "ship.thrustAccel",
          "ship.turnRate",
          "ship.turnRamp",
          "ship.turnStop",
          "gravity.shipFactor",
          "gravity.freeBodyFactor",
          "wall.restitution",
          "wall.friction",
          "body.restitution",
          "body.friction",
          "speed.hardCap",
          "speed.softCap",
          "speed.softCapTime",
          "landing.maxSpeed",
          "landing.maxTilt",
          "landing.maxSlide",
          "weapon.selfHitDelay",
          "damage.wallThreshold",
          "damage.wallFactor",
          "damage.shipThreshold",
          "damage.shipFactor",
          "ship.restitution",
          "respawn.delay",
          "respawn.invulnerable",
          "afterburner.factor",
          "afterburner.time",
          "afterburner.fuelRate",
          "fuel.engineRate",
          "fuel.scarceShare",
          "edge.softPush",
          "pad.fuelRate",
          "pad.repairRate",
          "race.respawnPenalty",
          "race.lostTime",
          "wave.frontSpeed",
          "wave.frontWidth",
          "wave.smallRadius",
          "wave.mediumRadius",
          "wave.largeRadius",
          "wave.smallImpulse",
          "wave.mediumImpulse",
          "wave.largeImpulse",
          "wave.damageReach",
          "wave.damagePerImpulse",
          "wave.mediumMass",
          "wave.largeMass",
          "shrapnel.perMass",
          "wave.leastMass",
          "jet.range",
          "jet.halfAngle",
          "jet.referenceForce",
          "mine.radius",
          "mine.mass",
          "mine.hull",
          "explosive.reachPerImpulse",
          "explosive.waveTrigger",
          "turret.radius",
          "turret.mass",
          "turret.aimTolerance",
          "pickup.radius",
          "pickup.changeTime",
          "tether.length",
          "tether.stiffness",
          "tether.damping",
          "tether.breakForce",
          "cargo.hull",
          "feat.nearPass",
          "feat.curveDegrees",
          // The ships' and weapons' values of W8 (docs/adr/0080).
          "jump.distance",
          "jump.charge",
          "shieldPulse.impulsePerShield",
          "shieldPulse.reach",
          "shieldPulse.damagePerImpulse",
          // The team modes' values of W8 (docs/adr/0081), and the time a dry ship flies (0090).
          "mode.reach",
          "collect.carry",
          "mode.dryTime",
          // W9's waves damped behind walls and bodies, and loose objects that turn (0104).
          "wave.shadowShare",
          "spin.inertia",
          "object.friction",
          // The review's fixes of part C1 (0104, addendum).
          "wave.shadowGrace",
          "spin.most");

  /**
   * The values only the team modes use (docs/adr/0081): they are in a match's state sum only when
   * it is of such a mode, so that the sums of every other match are what they were before W8.
   */
  static final List<String> TEAM_NAMES = List.of("mode.reach", "collect.carry", "mode.dryTime");

  /**
   * The names of the values the simulation uses.
   *
   * @return the names, in a fixed order
   */
  public static List<String> names() {
    return NAMES;
  }

  /** Tells whether the simulation uses a value with this name. */
  static boolean isSimulationValue(String name) {
    return NAMES.contains(name);
  }

  /**
   * Says what is wrong with giving a value to a name: the name must be one the simulation uses, and
   * the value one it has a meaning for.
   *
   * @param name the name of the value
   * @param value the value
   * @return the problem, or null when there is none
   */
  public static String problem(String name, double value) {
    if (!isSimulationValue(name)) {
      return "unknown tuning value '" + name + "'";
    }
    if (!Double.isFinite(value) || value < 0) {
      return "tuning value '" + name + "' must be a number that is not negative: " + value;
    }
    if (name.startsWith("gravity.") && value > MAX_GRAVITY_FACTOR) {
      return "tuning value '" + name + "' must be within 0 to 2 (FX_R04.06): " + value;
    }
    if ((name.equals("ship.radius")
            || name.equals("speed.hardCap")
            || name.equals("wave.frontSpeed")
            || name.equals("wave.frontWidth")
            || name.equals("jet.referenceForce")
            || name.equals("fuel.scarceShare")
            || name.equals("mine.radius")
            || name.equals("mine.mass")
            || name.equals("mine.hull")
            || name.equals("explosive.reachPerImpulse")
            || name.equals("turret.radius")
            || name.equals("turret.mass")
            || name.equals("tether.length")
            || name.equals("tether.stiffness")
            || name.equals("tether.breakForce")
            || name.equals("cargo.hull")
            || name.equals("shieldPulse.reach")
            || name.equals("collect.carry")
            || name.equals("spin.inertia")
            || name.equals("spin.most"))
        && value == 0) {
      return "tuning value '" + name + "' must be greater than zero";
    }
    if ((name.equals("wave.shadowShare") || name.equals("object.friction")) && value > 1) {
      return "tuning value '" + name + "' must be within 0 to 1: " + value;
    }
    if (name.equals("collect.carry") && value != StrictMath.rint(value)) {
      // A ship carries whole crystals; a share would let it take one more than it shows
      // (docs/adr/0088).
      return "tuning value 'collect.carry' must be a whole number of crystals: " + value;
    }
    return null;
  }

  /** Reads one value, in the unit of the data file. */
  double get(String name) {
    return switch (name) {
      case "ship.radius" -> shipRadius;
      case "ship.thrustAccel" -> shipThrustAccel;
      case "ship.turnRate" -> StrictMath.toDegrees(shipTurnRate);
      case "ship.turnRamp" -> shipTurnRamp;
      case "ship.turnStop" -> shipTurnStop;
      case "gravity.shipFactor" -> gravityShipFactor;
      case "gravity.freeBodyFactor" -> gravityFreeBodyFactor;
      case "wall.restitution" -> wallRestitution;
      case "wall.friction" -> wallFriction;
      case "body.restitution" -> bodyRestitution;
      case "body.friction" -> bodyFriction;
      case "speed.hardCap" -> hardSpeedCap;
      case "speed.softCap" -> softSpeedCap;
      case "speed.softCapTime" -> softCapSeconds;
      case "landing.maxSpeed" -> landingSpeed;
      case "landing.maxTilt" -> StrictMath.toDegrees(landingTilt);
      case "landing.maxSlide" -> landingSlide;
      case "weapon.selfHitDelay" -> selfHitDelay;
      case "damage.wallThreshold" -> wallDamageThreshold;
      case "damage.wallFactor" -> wallDamageFactor;
      case "damage.shipThreshold" -> shipDamageThreshold;
      case "damage.shipFactor" -> shipDamageFactor;
      case "ship.restitution" -> shipRestitution;
      case "respawn.delay" -> respawnDelay;
      case "respawn.invulnerable" -> invulnerableTime;
      case "afterburner.factor" -> afterburnerFactor;
      case "afterburner.time" -> afterburnerTime;
      case "afterburner.fuelRate" -> afterburnerFuelRate;
      case "fuel.engineRate" -> fuelEngineRate;
      case "fuel.scarceShare" -> fuelScarceShare;
      case "edge.softPush" -> edgeSoftPush;
      case "pad.fuelRate" -> padFuelRate;
      case "pad.repairRate" -> padRepairRate;
      case "race.respawnPenalty" -> raceRespawnPenalty;
      case "race.lostTime" -> raceLostTime;
      case "wave.frontSpeed" -> waveFrontSpeed;
      case "wave.frontWidth" -> waveFrontWidth;
      case "wave.smallRadius" -> waveSmallRadius;
      case "wave.mediumRadius" -> waveMediumRadius;
      case "wave.largeRadius" -> waveLargeRadius;
      case "wave.smallImpulse" -> waveSmallImpulse;
      case "wave.mediumImpulse" -> waveMediumImpulse;
      case "wave.largeImpulse" -> waveLargeImpulse;
      case "wave.damageReach" -> waveDamageReach;
      case "wave.damagePerImpulse" -> waveDamagePerImpulse;
      case "wave.mediumMass" -> waveMediumMass;
      case "wave.largeMass" -> waveLargeMass;
      case "shrapnel.perMass" -> shrapnelPerMass;
      case "wave.leastMass" -> waveLeastMass;
      case "jet.range" -> jetRange;
      case "jet.halfAngle" -> jetHalfAngle;
      case "jet.referenceForce" -> jetReferenceForce;
      case "mine.radius" -> mineRadius;
      case "mine.mass" -> mineMass;
      case "mine.hull" -> mineHull;
      case "explosive.reachPerImpulse" -> explosiveReachPerImpulse;
      case "explosive.waveTrigger" -> explosiveWaveTrigger;
      case "turret.radius" -> turretRadius;
      case "turret.mass" -> turretMass;
      case "turret.aimTolerance" -> StrictMath.toDegrees(turretAimTolerance);
      case "pickup.radius" -> pickupRadius;
      case "pickup.changeTime" -> pickupChangeTime;
      case "tether.length" -> tetherLength;
      case "tether.stiffness" -> tetherStiffness;
      case "tether.damping" -> tetherDamping;
      case "tether.breakForce" -> tetherBreakForce;
      case "cargo.hull" -> cargoHull;
      case "mode.reach" -> modeReach;
      case "collect.carry" -> collectCarry;
      case "mode.dryTime" -> modeDryTime;
      case "feat.nearPass" -> featNearPass;
      case "feat.curveDegrees" -> StrictMath.toDegrees(featCurve);
      case "jump.distance" -> jumpDistance;
      case "jump.charge" -> jumpCharge;
      case "shieldPulse.impulsePerShield" -> pulseImpulsePerShield;
      case "shieldPulse.reach" -> pulseReach;
      case "shieldPulse.damagePerImpulse" -> pulseDamagePerImpulse;
      case "wave.shadowShare" -> waveShadowShare;
      case "spin.inertia" -> spinInertia;
      case "object.friction" -> objectFriction;
      case "wave.shadowGrace" -> waveShadowGrace;
      case "spin.most" -> spinMost;
      default -> throw new IllegalArgumentException("not a simulation tuning value: " + name);
    };
  }

  /** Changes one value. The name must be one the simulation uses. */
  void set(String name, double value) {
    switch (name) {
      case "ship.radius" -> shipRadius = value;
      case "ship.thrustAccel" -> shipThrustAccel = value;
      case "ship.turnRate" -> shipTurnRate = StrictMath.toRadians(value);
      case "ship.turnRamp" -> shipTurnRamp = value;
      case "ship.turnStop" -> shipTurnStop = value;
      case "gravity.shipFactor" -> gravityShipFactor = value;
      case "gravity.freeBodyFactor" -> gravityFreeBodyFactor = value;
      case "wall.restitution" -> wallRestitution = value;
      case "wall.friction" -> wallFriction = value;
      case "body.restitution" -> bodyRestitution = value;
      case "body.friction" -> bodyFriction = value;
      case "speed.hardCap" -> hardSpeedCap = value;
      case "speed.softCap" -> softSpeedCap = value;
      case "speed.softCapTime" -> softCapSeconds = value;
      case "landing.maxSpeed" -> landingSpeed = value;
      case "landing.maxTilt" -> landingTilt = StrictMath.toRadians(value);
      case "landing.maxSlide" -> landingSlide = value;
      case "weapon.selfHitDelay" -> selfHitDelay = value;
      case "damage.wallThreshold" -> wallDamageThreshold = value;
      case "damage.wallFactor" -> wallDamageFactor = value;
      case "damage.shipThreshold" -> shipDamageThreshold = value;
      case "damage.shipFactor" -> shipDamageFactor = value;
      case "ship.restitution" -> shipRestitution = value;
      case "respawn.delay" -> respawnDelay = value;
      case "respawn.invulnerable" -> invulnerableTime = value;
      case "afterburner.factor" -> afterburnerFactor = value;
      case "afterburner.time" -> afterburnerTime = value;
      case "afterburner.fuelRate" -> afterburnerFuelRate = value;
      case "fuel.engineRate" -> fuelEngineRate = value;
      case "fuel.scarceShare" -> fuelScarceShare = value;
      case "edge.softPush" -> edgeSoftPush = value;
      case "pad.fuelRate" -> padFuelRate = value;
      case "pad.repairRate" -> padRepairRate = value;
      case "race.respawnPenalty" -> raceRespawnPenalty = value;
      case "race.lostTime" -> raceLostTime = value;
      case "wave.frontSpeed" -> waveFrontSpeed = value;
      case "wave.frontWidth" -> waveFrontWidth = value;
      case "wave.smallRadius" -> waveSmallRadius = value;
      case "wave.mediumRadius" -> waveMediumRadius = value;
      case "wave.largeRadius" -> waveLargeRadius = value;
      case "wave.smallImpulse" -> waveSmallImpulse = value;
      case "wave.mediumImpulse" -> waveMediumImpulse = value;
      case "wave.largeImpulse" -> waveLargeImpulse = value;
      case "wave.damageReach" -> waveDamageReach = value;
      case "wave.damagePerImpulse" -> waveDamagePerImpulse = value;
      case "wave.mediumMass" -> waveMediumMass = value;
      case "wave.largeMass" -> waveLargeMass = value;
      case "shrapnel.perMass" -> shrapnelPerMass = value;
      case "wave.leastMass" -> waveLeastMass = value;
      case "jet.range" -> jetRange = value;
      case "jet.halfAngle" -> jetHalfAngle = value;
      case "jet.referenceForce" -> jetReferenceForce = value;
      case "mine.radius" -> mineRadius = value;
      case "mine.mass" -> mineMass = value;
      case "mine.hull" -> mineHull = value;
      case "explosive.reachPerImpulse" -> explosiveReachPerImpulse = value;
      case "explosive.waveTrigger" -> explosiveWaveTrigger = value;
      case "turret.radius" -> turretRadius = value;
      case "turret.mass" -> turretMass = value;
      case "turret.aimTolerance" -> turretAimTolerance = StrictMath.toRadians(value);
      case "pickup.radius" -> pickupRadius = value;
      case "pickup.changeTime" -> pickupChangeTime = value;
      case "tether.length" -> tetherLength = value;
      case "tether.stiffness" -> tetherStiffness = value;
      case "tether.damping" -> tetherDamping = value;
      case "tether.breakForce" -> tetherBreakForce = value;
      case "cargo.hull" -> cargoHull = value;
      case "mode.reach" -> modeReach = value;
      case "collect.carry" -> collectCarry = value;
      case "mode.dryTime" -> modeDryTime = value;
      case "feat.nearPass" -> featNearPass = value;
      case "feat.curveDegrees" -> featCurve = StrictMath.toRadians(value);
      case "jump.distance" -> jumpDistance = value;
      case "jump.charge" -> jumpCharge = value;
      case "shieldPulse.impulsePerShield" -> pulseImpulsePerShield = value;
      case "shieldPulse.reach" -> pulseReach = value;
      case "shieldPulse.damagePerImpulse" -> pulseDamagePerImpulse = value;
      case "wave.shadowShare" -> waveShadowShare = value;
      case "spin.inertia" -> spinInertia = value;
      case "object.friction" -> objectFriction = value;
      case "wave.shadowGrace" -> waveShadowGrace = value;
      case "spin.most" -> spinMost = value;
      default -> throw new IllegalArgumentException("not a simulation tuning value: " + name);
    }
  }
}
