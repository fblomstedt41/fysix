package net.force2dev.fysix2.clientcore;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.force2dev.fysix2.clientcore.internal.ClientTuning;
import net.force2dev.fysix2.clientcore.internal.Texts;
import net.force2dev.fysix2.format.api.BodyDef;
import net.force2dev.fysix2.format.api.FreeBodyDef;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.format.api.ShipDef;
import net.force2dev.fysix2.format.api.SpawnDef;
import net.force2dev.fysix2.format.api.TuningSet;
import net.force2dev.fysix2.format.api.WallDef;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.sim.api.Simulations;
import net.force2dev.fysix2.sim.api.TickInput;

/** A world for the client tests: 100 000 wide, with the ship far out near the right edge. */
final class ClientFixtures {

  private ClientFixtures() {}

  /** Reads a file of the shipped assets; null when there is none. */
  @SuppressWarnings("ReturnsNullCollection") // null means no such file, as for the game.
  static byte[] asset(String path) {
    try {
      return java.nio.file.Files.readAllBytes(
          java.nio.file.Path.of(System.getProperty("fysix.assets")).resolve(path));
    } catch (java.io.IOException e) {
      return null;
    }
  }

  /** The shipped interface texts in one language. */
  static Texts texts(String language) {
    return Texts.read(ClientFixtures::asset).get(language);
  }

  static TuningSet tuning() {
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
    v.put("camera.fightDistance", 1200.0);
    v.put("camera.zoom", 1.0);
    v.put("camera.baseView", 240.0);
    v.put("camera.openView", 480.0);
    v.put("camera.maxView", 2400.0);
    v.put("camera.speedSeconds", 0.5);
    v.put("camera.gravityThreshold", 25.0);
    v.put("camera.zoomOutTime", 0.5);
    v.put("camera.zoomInTime", 2.0);
    v.put("assist.pathSeconds", 6.0);
    v.put("sandbox.distance", 150.0);
    v.put("sandbox.objectRadius", 14.0);
    v.put("sandbox.objectMass", 400.0);
    v.put("blast.push", 300.0);
    v.put("blast.radius", 1000.0);
    v.put("exhaust.rate", 240.0);
    v.put("exhaust.speed", 220.0);
    v.put("exhaust.spread", 12.0);
    v.put("exhaust.life", 0.6);
    v.put("exhaust.gravityFactor", 1.0);
    v.put("explosion.referenceImpulse", 600.0);
    v.put("explosion.sparks", 80.0);
    v.put("explosion.sparkSpeed", 260.0);
    v.put("explosion.sparkLife", 1.4);
    v.put("explosion.smoke", 30.0);
    v.put("explosion.smokeSpeed", 60.0);
    v.put("explosion.smokeLife", 3.0);
    v.put("explosion.flashRadius", 90.0);
    v.put("explosion.flashLife", 0.25);
    v.put("shake.amplitude", 0.04);
    v.put("shake.seconds", 0.35);
    v.put("contact.sparksPerSpeed", 0.1);
    v.put("shield.markLife", 0.35);
    v.put("waves.bannerSeconds", 3.0);
    v.put("board.charsPerSecond", 40.0);
    v.put("feat.slingPoints", 100.0);
    v.put("feat.nearPassPoints", 50.0);
    v.put("feat.lapPoints", 200.0);
    v.put("feat.curvedShotPoints", 150.0);
    v.put("feat.movingLandingPoints", 100.0);
    v.put("feat.shownSeconds", 2.5);
    // W9's glow and light (docs/adr/0100), as the game ships them.
    v.put("glow.tight", 0.9);
    v.put("glow.wide", 0.8);
    v.put("glow.threshold", 0.08);
    v.put("light.engine", 0.9);
    v.put("light.engineReach", 70.0);
    v.put("light.explosion", 1.0);
    v.put("light.explosionReach", 2.5);
    v.put("light.star", 0.7);
    v.put("light.starReach", 5.0);
    v.put("light.haze", 0.1);
    v.put("flash.calm", 0.3);
    v.put("light.nozzle", 1.2);
    v.put("light.explosionYellow", 0.4);
    v.put("flash.calmProtected", 0.55);
    v.put("backdrop.strength", 0.9);
    v.put("glow.tightSpread", 1.0);
    v.put("glow.wideSpread", 1.6);
    // W9 part E: the panes join below this share of the largest view (docs/adr/0106).
    v.put("camera.joinShare", 0.8);
    // The ghost of the best lap: kept ten times a second, drawn at 0.3.
    v.put("ghost.sampleSeconds", 0.1);
    v.put("ghost.strength", 0.3);
    v.put("particle.bounce", 0.4);
    v.put("particle.wakeReach", 4.0);
    v.put("particle.wakePush", 8.0);
    v.put("dust.most", 4000.0);
    v.put("dust.gravity", 0.6);
    v.put("dust.swirl", 0.5);
    v.put("dust.drag", 0.4);
    v.put("dust.jetReach", 220.0);
    v.put("dust.jetPush", 1200.0);
    v.put("dust.wavePush", 150.0);
    v.put("grid.spacing", 64.0);
    v.put("grid.bend", 1.5);
    v.put("grid.ripple", 40.0);
    v.put("lens.strength", 0.5);
    v.put("speedLines.seconds", 0.8);
    v.put("speedLines.fullOver", 400.0);
    v.put("slowdown.size", 3.5);
    v.put("slowdown.pace", 0.35);
    v.put("slowdown.seconds", 0.6);
    v.put("dry.noticeSeconds", 4.0);
    // Release 1.0's camera values that were numbers in the code (docs/adr/0137).
    v.put("camera.sharedMargin", 1.2);
    v.put("camera.zoomKeySeconds", 0.6);
    v.put("camera.classicFactor", 2.0);
    v.put("shake.fadeViews", 2.0);
    v.put("camera.ownMargin", 1.15);
    v.put("camera.wallViewPerFree", 1.5);
    v.put("grid.strength", 0.12);
    v.put("dust.strength", 0.45);
    v.put("dust.size", 1.5);
    v.put("dust.streak", 0.25);
    v.put("dust.longestStreak", 14.0);
    v.put("speedLines.count", 8.0);
    v.put("speedLines.strength", 0.55);
    v.put("speedLines.length", 46.0);
    return new TuningSet(1, v);
  }

  static ClientTuning clientTuning() {
    return new ClientTuning(tuning());
  }

  static ShipDef ship() {
    return new ShipDef(
        2,
        "fighter",
        List.of(new Point(7, 0), new Point(-5, 4.5), new Point(-5, -4.5)),
        6,
        10,
        2200,
        300,
        100,
        50,
        3,
        10,
        100,
        20,
        100,
        0.01,
        List.of("cannon"));
  }

  /** Ship at (99 000, 50 000) pointing right; a planet below it; a wall and a stone nearby. */
  static Simulation simulation() {
    return Simulations.create(simulationLevel(), tuning(), 1);
  }

  /** The level of {@link #simulation()}. */
  static LevelDef simulationLevel() {
    return new LevelDef(
        1,
        "client",
        100_000,
        100_000,
        List.of(
            new WallDef(
                "block",
                List.of(
                    new Point(99_200, 50_100),
                    new Point(99_300, 50_100),
                    new Point(99_300, 50_200)))),
        List.of(new BodyDef("planet", 99_000, 49_000, 300, 80, 2, 2000, null, 0)),
        List.of(new FreeBodyDef("stone", 99_100, 50_050, 0, 0, 8, 100)),
        List.of(new SpawnDef(99_000, 50_000, 0)),
        new Point(0, 0),
        false);
  }

  static void step(Simulation sim, int ticks, PlayerInput input) {
    for (int i = 0; i < ticks; i++) {
      sim.step(new TickInput(sim.tick(), List.of(input), List.of()), event -> {});
    }
  }

  /** A logger that keeps what it is given. */
  static final class Kept implements System.Logger {
    final List<String> lines = new java.util.ArrayList<>();

    @Override
    public String getName() {
      return "kept";
    }

    @Override
    public boolean isLoggable(Level level) {
      return true;
    }

    @Override
    public void log(
        Level level, java.util.ResourceBundle bundle, String message, Throwable thrown) {
      lines.add(level + " " + message);
    }

    @Override
    public void log(Level level, java.util.ResourceBundle bundle, String format, Object... params) {
      lines.add(level + " " + format);
    }

    int count(String start) {
      int n = 0;
      for (String line : lines) {
        n += line.startsWith(start) ? 1 : 0;
      }
      return n;
    }
  }

  /**
   * A level with other decor (docs/adr/0106).
   *
   * @param level the level
   * @param decor its decor instead of its own
   * @return the level with the decor
   */
  static net.force2dev.fysix2.format.api.LevelDef withDecor(
      net.force2dev.fysix2.format.api.LevelDef level,
      List<net.force2dev.fysix2.format.api.DecorDef> decor) {
    return new net.force2dev.fysix2.format.api.LevelDef(
        level.formatVersion(),
        level.name(),
        level.width(),
        level.height(),
        level.walls(),
        level.bodies(),
        level.freeBodies(),
        level.spawns(),
        level.uniformGravity(),
        level.deadlyWalls(),
        level.description(),
        level.builder(),
        level.edge(),
        level.drag(),
        level.fuel(),
        level.modes(),
        level.gravityRole(),
        level.minView(),
        level.maxView(),
        level.gravityPoints(),
        level.pads(),
        level.zones(),
        level.gates(),
        level.turrets(),
        level.pickups(),
        level.containers(),
        level.mines(),
        level.enemies(),
        level.paths(),
        level.waves(),
        level.doors(),
        level.cargo(),
        level.flags(),
        level.balls(),
        level.crystals(),
        level.bases(),
        level.holdZones(),
        level.motherShips(),
        level.music(),
        decor,
        level.dust());
  }

  static net.force2dev.fysix2.format.api.LevelDef withWormholes(
      net.force2dev.fysix2.format.api.LevelDef level,
      List<net.force2dev.fysix2.format.api.WormholeDef> wormholes) {
    return new net.force2dev.fysix2.format.api.LevelDef(
        level.formatVersion(),
        level.name(),
        level.width(),
        level.height(),
        level.walls(),
        level.bodies(),
        level.freeBodies(),
        level.spawns(),
        level.uniformGravity(),
        level.deadlyWalls(),
        level.description(),
        level.builder(),
        level.edge(),
        level.drag(),
        level.fuel(),
        level.modes(),
        level.gravityRole(),
        level.minView(),
        level.maxView(),
        level.gravityPoints(),
        level.pads(),
        level.zones(),
        level.gates(),
        level.turrets(),
        level.pickups(),
        level.containers(),
        level.mines(),
        level.enemies(),
        level.paths(),
        level.waves(),
        level.doors(),
        level.cargo(),
        level.flags(),
        level.balls(),
        level.crystals(),
        level.bases(),
        level.holdZones(),
        level.motherShips(),
        level.music(),
        level.decor(),
        level.dust(),
        wormholes);
  }
}
