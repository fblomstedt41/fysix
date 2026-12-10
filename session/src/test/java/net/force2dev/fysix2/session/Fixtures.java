package net.force2dev.fysix2.session;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.force2dev.fysix2.format.api.BodyDef;
import net.force2dev.fysix2.format.api.FreeBodyDef;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.format.api.SpawnDef;
import net.force2dev.fysix2.format.api.TuningSet;
import net.force2dev.fysix2.format.api.WallDef;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.sim.api.Simulations;

/** A small world for the session tests: a floor, a planet, a stone and one ship. */
public final class Fixtures {

  private Fixtures() {}

  /** Tuning values for the simulation. */
  public static TuningSet tuning() {
    Map<String, Double> v = new LinkedHashMap<>();
    v.put("ship.radius", 6.0);
    v.put("ship.thrustAccel", 200.0);
    v.put("ship.turnRate", 300.0);
    v.put("ship.turnRamp", 0.1);
    v.put("ship.turnStop", 0.05);
    v.put("gravity.shipFactor", 1.0);
    v.put("gravity.freeBodyFactor", 1.0);
    v.put("wall.restitution", 0.5);
    v.put("wall.friction", 0.1);
    v.put("body.restitution", 0.3);
    v.put("body.friction", 0.2);
    v.put("speed.hardCap", 1500.0);
    v.put("speed.softCap", 450.0);
    v.put("speed.softCapTime", 3.0);
    v.put("landing.maxSpeed", 60.0);
    v.put("landing.maxTilt", 20.0);
    v.put("landing.maxSlide", 20.0);
    v.put("weapon.selfHitDelay", 0.5);
    v.put("damage.wallThreshold", 80.0);
    v.put("damage.wallFactor", 0.5);
    v.put("damage.shipThreshold", 20.0);
    v.put("damage.shipFactor", 0.3);
    v.put("ship.restitution", 0.5);
    v.put("respawn.delay", 2.0);
    v.put("respawn.invulnerable", 2.0);
    v.put("afterburner.factor", 2.0);
    v.put("afterburner.time", 0.5);
    v.put("afterburner.fuelRate", 20.0);
    v.put("fuel.engineRate", 1.0);
    v.put("fuel.scarceShare", 0.3);
    v.put("edge.softPush", 2.0);
    v.put("pad.fuelRate", 25.0);
    v.put("pad.repairRate", 20.0);
    v.put("race.respawnPenalty", 5.0);
    v.put("race.lostTime", 12.0);
    v.put("wave.frontSpeed", 800.0);
    v.put("wave.frontWidth", 60.0);
    v.put("wave.smallRadius", 300.0);
    v.put("wave.mediumRadius", 1000.0);
    v.put("wave.largeRadius", 4000.0);
    v.put("wave.smallImpulse", 600.0);
    v.put("wave.mediumImpulse", 2000.0);
    v.put("wave.largeImpulse", 8000.0);
    v.put("wave.damageReach", 0.25);
    v.put("wave.damagePerImpulse", 0.02);
    v.put("wave.mediumMass", 50.0);
    v.put("wave.largeMass", 500.0);
    v.put("shrapnel.perMass", 1.0);
    v.put("wave.leastMass", 5.0);
    v.put("jet.range", 60.0);
    v.put("jet.halfAngle", 15.0);
    v.put("jet.referenceForce", 2200.0);
    v.put("mine.radius", 5.0);
    v.put("mine.mass", 2.0);
    v.put("mine.hull", 1.0);
    v.put("explosive.reachPerImpulse", 0.5);
    v.put("explosive.waveTrigger", 300.0);
    v.put("turret.radius", 8.0);
    v.put("turret.mass", 20.0);
    v.put("turret.aimTolerance", 2.0);
    v.put("pickup.radius", 10.0);
    v.put("pickup.changeTime", 10.0);
    v.put("tether.length", 80.0);
    v.put("tether.stiffness", 800.0);
    v.put("tether.damping", 0.3);
    v.put("tether.breakForce", 8000.0);
    v.put("cargo.hull", 100.0);
    v.put("feat.nearPass", 0.25);
    v.put("feat.curveDegrees", 30.0);
    v.put("jump.distance", 120.0);
    v.put("jump.charge", 6.0);
    v.put("shieldPulse.impulsePerShield", 15.0);
    v.put("shieldPulse.reach", 160.0);
    v.put("shieldPulse.damagePerImpulse", 0.012);
    v.put("mode.reach", 4.0);
    v.put("collect.carry", 3.0);
    v.put("mode.dryTime", 10.0);
    v.put("wave.shadowShare", 0.4);
    v.put("spin.inertia", 0.5);
    v.put("object.friction", 0.2);
    v.put("wave.shadowGrace", 1.0);
    v.put("spin.most", 25.0);
    return new TuningSet(1, v);
  }

  /** The level. */
  public static LevelDef level() {
    return new LevelDef(
        1,
        "session",
        4000,
        4000,
        List.of(
            new WallDef(
                "floor",
                List.of(
                    new Point(0, 0), new Point(4000, 0), new Point(4000, 40), new Point(0, 40)))),
        List.of(new BodyDef("planet", 2600, 2000, 300, 80, 2, 1500, null, 0)),
        List.of(new FreeBodyDef("stone", 2600, 2600, -109.5, 0, 8, 100)),
        List.of(new SpawnDef(600, 2000, 0)),
        new Point(0, 0),
        false);
  }

  /** A fresh simulation of the level with one player. */
  public static Simulation simulation() {
    return Simulations.create(level(), tuning(), 1);
  }
}
