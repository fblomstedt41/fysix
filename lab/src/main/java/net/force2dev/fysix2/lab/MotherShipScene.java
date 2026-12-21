package net.force2dev.fysix2.lab;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiFunction;
import net.force2dev.fysix2.format.api.FormatVersion;
import net.force2dev.fysix2.format.api.Formats;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.MotherShipDef;
import net.force2dev.fysix2.format.api.PathDef;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.format.api.RuleSet;
import net.force2dev.fysix2.format.api.ShipDef;
import net.force2dev.fysix2.format.api.SpawnDef;
import net.force2dev.fysix2.format.api.TuningSet;
import net.force2dev.fysix2.format.api.WeaponDef;
import net.force2dev.fysix2.sim.api.MatchSetup;
import net.force2dev.fysix2.sim.api.MotherShipState;
import net.force2dev.fysix2.sim.api.Pilot;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.ShipState;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.sim.api.Simulations;
import net.force2dev.fysix2.sim.api.TickInput;

/**
 * The mother ship's physics (docs/adr/0084): the shipped carrier moving along a path, how fast it
 * goes, speeds up and turns; a fighter firing at its nose, where the shield takes the hits first
 * and the core none; and a fighter at rest in its way, which the nose pushes ahead without the
 * mother ship slowing or the two overlapping.
 */
final class MotherShipScene implements Scene {

  private static final double TPS = 120;

  private static <T> T read(Path assets, String path, BiFunction<InputStream, String, T> reader) {
    try (InputStream in = Files.newInputStream(assets.resolve(path))) {
      return reader.apply(in, path);
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }

  /** The shipped classes and weapons the scene's matches are played with. */
  private record Data(
      TuningSet tuning,
      ShipDef carrier,
      ShipDef drone,
      ShipDef fighter,
      RuleSet rules,
      List<WeaponDef> weapons) {

    /** A match of a fighter, at a place and heading, and the carrier, behaving as asked. */
    Simulation match(SpawnDef fighterAt, MotherShipDef mother, List<PathDef> paths) {
      return match(fighterAt, mother, paths, 0);
    }

    /**
     * The same, the fighters of a team: of the mother ship's own, its turrets spare them and it
     * launches nothing at them, so that only the collision acts.
     */
    Simulation match(SpawnDef fighterAt, MotherShipDef mother, List<PathDef> paths, int team) {
      LevelDef bare =
          new LevelDef(
              FormatVersion.LEVEL,
              "moderskepp",
              10_000,
              8_000,
              List.of(),
              List.of(),
              List.of(),
              List.of(fighterAt, new SpawnDef(9_800, 7_800, 0)),
              new Point(0, 0),
              false);
      LevelDef level =
          new LevelDef(
              bare.formatVersion(),
              bare.name(),
              bare.width(),
              bare.height(),
              bare.walls(),
              bare.bodies(),
              bare.freeBodies(),
              bare.spawns(),
              bare.uniformGravity(),
              bare.deadlyWalls(),
              bare.description(),
              bare.builder(),
              bare.edge(),
              bare.drag(),
              bare.fuel(),
              bare.modes(),
              bare.gravityRole(),
              bare.minView(),
              bare.maxView(),
              bare.gravityPoints(),
              bare.pads(),
              bare.zones(),
              bare.gates(),
              bare.turrets(),
              bare.pickups(),
              bare.containers(),
              bare.mines(),
              bare.enemies(),
              paths,
              bare.waves(),
              bare.doors(),
              bare.cargo(),
              bare.flags(),
              bare.balls(),
              bare.crystals(),
              bare.bases(),
              bare.holdZones(),
              List.of(mother));
      return Simulations.create(
          new MatchSetup(
              level,
              tuning,
              rules,
              weapons,
              List.of(new Pilot(fighter, team, 3), new Pilot(fighter, team, 3)),
              0L,
              MatchSetup.DUEL,
              List.of(carrier, drone)));
    }
  }

  private static void step(Simulation sim, PlayerInput first) {
    List<PlayerInput> inputs = new ArrayList<>();
    inputs.add(first);
    for (int i = 1; i < sim.view().shipCount(); i++) {
      inputs.add(PlayerInput.NONE);
    }
    sim.step(new TickInput(sim.tick(), inputs, List.of()), event -> {});
  }

  @Override
  public SceneResult run(TuningSet tuning, Path assets) {
    List<WeaponDef> weapons = new ArrayList<>();
    for (String id : List.of("cannon", "bomb", "spreader", "shrapnel")) {
      weapons.add(read(assets, "data/weapons/" + id + ".json", Formats::readWeapon));
    }
    Data data =
        new Data(
            tuning,
            read(assets, "data/ships/enemy-carrier.json", Formats::readShip),
            read(assets, "data/ships/enemy-drone.json", Formats::readShip),
            read(assets, "data/ships/fighter.json", Formats::readShip),
            read(assets, "data/rules/modern.json", Formats::readRules),
            weapons);
    List<Measurement> measurements = new ArrayList<>();
    motion(data, measurements);
    hit(data, measurements);
    bump(data, measurements);
    return new SceneResult(
        "moderskepp",
        "Moderskeppet: trög rörelse, träffad del och en krock med ett jaktskepp",
        "Det levererade moderskeppet följer en väg genom en sväng: hur fort det går, hur hårt det"
            + " ökar farten och hur fort det vrider sig, mot klassens värden. Ett jaktskepp skjuter"
            + " på bogen: skölden tar träffarna först, kärnan ingen. Ett jaktskepp står still i"
            + " vägen: bogen knuffar det framför sig utan att sakta in, och de går aldrig in i"
            + " varandra (`docs/adr/0084`).",
        measurements,
        List.of());
  }

  /** Along a path with a right angle in it, far from the fighter: nothing slows it but itself. */
  private static void motion(Data data, List<Measurement> out) {
    PathDef path =
        new PathDef(
            "vägen",
            List.of(new Point(1000, 4000), new Point(6000, 4000), new Point(6000, 7000)),
            false);
    Simulation sim =
        data.match(
            new SpawnDef(1000, 7000, 0),
            new MotherShipDef("moder", data.carrier().id(), 1000, 4000, 0, 1, "path", "vägen"),
            List.of(path));
    MotherShipState before = sim.view().motherShips().get(0);
    double fastest = 0;
    double hardest = 0;
    double sharpest = 0;
    for (int t = 0; t < 360 * TPS; t++) {
      step(sim, PlayerInput.NONE);
      MotherShipState now = sim.view().motherShips().get(0);
      fastest = Math.max(fastest, Math.hypot(now.velocityX(), now.velocityY()));
      hardest =
          Math.max(
              hardest,
              Math.hypot(now.velocityX() - before.velocityX(), now.velocityY() - before.velocityY())
                  * TPS);
      sharpest =
          Math.max(
              sharpest,
              Math.toDegrees(
                      Math.abs(Math.IEEEremainder(now.heading() - before.heading(), 2 * Math.PI)))
                  * TPS);
      before = now;
    }
    MotherShipState end = sim.view().motherShips().get(0);
    double accel = data.carrier().engineForce() / data.carrier().mass();
    out.add(
        Measurement.atMost(
            "Högsta fart", fastest, "e/s", data.carrier().mother().maxSpeed() + 1e-9, "FX_R12.08"));
    out.add(Measurement.atMost("Största fartökning", hardest, "e/s²", accel + 1e-6, "FX_R12.08"));
    out.add(
        Measurement.atMost(
            "Snabbaste vridning", sharpest, "°/s", data.carrier().turnRate() + 1e-6, "FX_R12.08"));
    out.add(Measurement.info("Var det står efter sex minuter, x", end.x(), "e"));
    out.add(Measurement.info("Var det står efter sex minuter, y", end.y(), "e"));
  }

  /** A fighter 700 e ahead of the guarding carrier, firing its cannon at the nose. */
  private static void hit(Data data, List<Measurement> out) {
    Simulation sim =
        data.match(
            new SpawnDef(5000 + 150 + 700, 4000, 180),
            new MotherShipDef("moder", data.carrier().id(), 5000, 4000, 0, 1, "guard", ""),
            List.of());
    PlayerInput fire = new PlayerInput(0f, 0f, PlayerInput.BUTTON_FIRE, Float.NaN);
    double shieldDown = Double.NaN;
    double noseGone = Double.NaN;
    double noseAtShieldDown = Double.NaN;
    double coreHurt = 0;
    for (int t = 0; t < 30 * TPS && Double.isNaN(noseGone); t++) {
      step(sim, fire);
      MotherShipState mother = sim.view().motherShips().get(0);
      MotherShipState.Part nose = part(mother, "bog");
      MotherShipState.Part core = part(mother, "kärna");
      coreHurt = Math.max(coreHurt, core.fullHull() - core.hull());
      if (Double.isNaN(shieldDown) && mother.shield() <= 0) {
        shieldDown = t / TPS;
        noseAtShieldDown = nose.hull();
      }
      if (nose.destroyed()) {
        noseGone = t / TPS;
      }
    }
    out.add(Measurement.info("Tid tills skölden är slut", shieldDown, "s"));
    out.add(
        Measurement.atLeast(
            "Bogens skrov när skölden tog slut", noseAtShieldDown, "", 150 - 10, "FX_R03.12"));
    out.add(Measurement.info("Tid tills bogen är förstörd", noseGone, "s"));
    out.add(
        Measurement.atMost("Skada på kärnan medan generatorn står", coreHurt, "", 0, "FX_R12.08"));
  }

  /** A fighter at rest 400 e ahead of the carrier, which comes along its path at full speed. */
  private static void bump(Data data, List<Measurement> out) {
    PathDef path =
        new PathDef("vägen", List.of(new Point(1000, 4000), new Point(9000, 4000)), false);
    Simulation sim =
        data.match(
            new SpawnDef(2200, 4000, 90),
            new MotherShipDef("moder", data.carrier().id(), 1000, 4000, 0, 1, "path", "vägen"),
            List.of(path),
            1);
    double deepest = 0;
    double slowest = Double.MAX_VALUE;
    double fastestFighter = 0;
    boolean touched = false;
    boolean died = false;
    for (int t = 0; t < 120 * TPS; t++) {
      step(sim, PlayerInput.NONE);
      MotherShipState mother = sim.view().motherShips().get(0);
      ShipState ship = sim.view().ship(0);
      died |= sim.view().status(0).destroyed();
      for (MotherShipState.Part part : mother.parts()) {
        double gap =
            Math.hypot(ship.x() - part.x(), ship.y() - part.y()) - part.radius() - ship.radius();
        deepest = Math.max(deepest, -gap);
        touched |= gap < 1;
      }
      if (touched) {
        slowest = Math.min(slowest, mother.velocityX());
        fastestFighter = Math.max(fastestFighter, ship.velocityX());
      }
    }
    out.add(Measurement.info("Bogen nådde jaktskeppet (1 = ja)", touched ? 1 : 0, ""));
    out.add(
        Measurement.atMost("Jaktskeppet förstördes (1 = ja)", died ? 1 : 0, "", 0, "FX_R03.12"));
    out.add(
        Measurement.atMost(
            "Största överlapp mellan jaktskepp och del", deepest, "e", 0.5, "FX_R03.12"));
    out.add(
        Measurement.atLeast(
            "Moderskeppets fart efter krocken", slowest, "e/s", 25 - 1e-6, "FX_R12.08"));
    out.add(Measurement.info("Jaktskeppets högsta fart framför bogen", fastestFighter, "e/s"));
  }

  private static MotherShipState.Part part(MotherShipState mother, String id) {
    for (MotherShipState.Part part : mother.parts()) {
      if (part.id().equals(mother.id() + "." + id)) {
        return part;
      }
    }
    throw new IllegalStateException("no part " + id);
  }
}
