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
import net.force2dev.fysix2.format.api.FreeBodyDef;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.format.api.RuleSet;
import net.force2dev.fysix2.format.api.ShipDef;
import net.force2dev.fysix2.format.api.SpawnDef;
import net.force2dev.fysix2.format.api.TuningSet;
import net.force2dev.fysix2.format.api.WallDef;
import net.force2dev.fysix2.format.api.WeaponDef;
import net.force2dev.fysix2.sim.api.Command;
import net.force2dev.fysix2.sim.api.FreeBodyState;
import net.force2dev.fysix2.sim.api.MatchSetup;
import net.force2dev.fysix2.sim.api.Pilot;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.SimEvent;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.sim.api.Simulations;
import net.force2dev.fysix2.sim.api.TickInput;

/**
 * The pushes of W4 as they ship, which no scene measured (the W4 gate's report, point 1; flight lab
 * B4): a shockwave of each size and the size an exploding asteroid's mass gives it, the engine's
 * jet, and loose objects that collide with each other and with a ship.
 */
final class ForcesScene implements Scene {

  private static final double DT = 1.0 / 120;
  private static final PlayerInput IDLE = PlayerInput.NONE;
  private static final PlayerInput THRUST = new PlayerInput(0f, 1f, 0, Float.NaN);

  private static <T> T read(Path assets, String path, BiFunction<InputStream, String, T> reader) {
    Path file = assets.resolve(path);
    try (InputStream in = Files.newInputStream(file)) {
      return reader.apply(in, file.toString());
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }

  /** The shipped data a match needs. */
  private record Data(TuningSet tuning, ShipDef fighter, RuleSet rules, List<WeaponDef> weapons) {

    /** A match in empty space: a fighter at a place, nose along x, and one far off. */
    Simulation match(double x, double y, List<FreeBodyDef> objects) {
      LevelDef level =
          new LevelDef(
              FormatVersion.LEVEL,
              "labbet",
              100_000,
              100_000,
              List.of(),
              List.of(),
              objects,
              List.of(new SpawnDef(x, y, 0), new SpawnDef(90_000, 90_000, 0)),
              new Point(0, 0),
              false);
      return Simulations.create(
          new MatchSetup(
              level,
              tuning,
              rules,
              weapons,
              List.of(new Pilot(fighter, 0, 3), new Pilot(fighter, 1, 3)),
              0L));
    }

    /**
     * The fighter alone, upright over a floor, under a uniform pull of 100 e/s², from the height
     * that makes it meet the floor at a speed.
     */
    Simulation dropped(double speed) {
      double gravity = 100;
      double floor = 40;
      LevelDef level =
          new LevelDef(
              FormatVersion.LEVEL,
              "labbet",
              4000,
              4000,
              List.of(
                  new WallDef(
                      "golv",
                      List.of(
                          new Point(0, 0),
                          new Point(4000, 0),
                          new Point(4000, floor),
                          new Point(0, floor)))),
              List.of(),
              List.of(),
              List.of(
                  new SpawnDef(2000, floor + fighter.radius() + speed * speed / (2 * gravity), 90)),
              new Point(0, -gravity),
              false);
      return Simulations.create(
          new MatchSetup(level, tuning, rules, weapons, List.of(new Pilot(fighter, 0, 3)), 0L));
    }
  }

  private static List<SimEvent> step(Simulation sim, PlayerInput first, List<Command> commands) {
    List<SimEvent> events = new ArrayList<>();
    sim.step(new TickInput(sim.tick(), List.of(first, IDLE), commands), events::add);
    return events;
  }

  private static List<SimEvent> run(Simulation sim, int ticks) {
    List<SimEvent> events = new ArrayList<>();
    for (int t = 0; t < ticks; t++) {
      events.addAll(step(sim, IDLE, List.of()));
    }
    return events;
  }

  @Override
  public SceneResult run(TuningSet tuning, Path assets) {
    Data data =
        new Data(
            tuning,
            read(assets, "data/ships/fighter.json", Formats::readShip),
            read(assets, "data/rules/modern.json", Formats::readRules),
            List.of(
                read(assets, "data/weapons/cannon.json", Formats::readWeapon),
                read(assets, "data/weapons/bomb.json", Formats::readWeapon),
                read(assets, "data/weapons/shrapnel.json", Formats::readWeapon)));
    List<Measurement> measurements = new ArrayList<>();
    waves(data, measurements);
    jet(data, measurements);
    collisions(data, measurements);
    touchdowns(data, measurements);
    return new SceneResult(
        "krafter-w4",
        "Tryckvågor, motorstrålen, lösa föremål (W4) och nedslag",
        "En tryckvåg av varje storlek knuffar en Fighter i vila med sin knuff vid centrum, avtagande"
            + " till noll vid räckvidden, delad med massan; en asteroid som sprängs får vågens"
            + " storlek efter sin massa. Motorstrålen trycker bakåt det som ligger i konen, avtagande"
            + " till noll vid strålens slut. Lösa föremål som krockar med varandra och med ett skepp"
            + " behåller rörelsemängden och studsar som skepp gör (`docs/adr/0039`–`0045`). En"
            + " Fighter som slår ner på ett golv strax under landningsgränsen landar utan skada;"
            + " strax över den studsar den och skadas, så landning och väggskada möts vid gränsen"
            + " (FX_R02.11, `docs/adr/0132`).",
        measurements,
        List.of());
  }

  private static final String[] SIZES = {"small", "medium", "large"};
  private static final String[] NAMES = {"liten", "medel", "stor"};

  /**
   * A wave of each size set off 2 000 e from a fighter at rest: halfway out and just beyond the
   * reach. And an asteroid of each size's mass broken by a little wave beside it: the size of the
   * wave it explodes with.
   */
  private static void waves(Data data, List<Measurement> out) {
    for (int k = 0; k < SIZES.length; k++) {
      double impulse = data.tuning().value("wave." + SIZES[k] + "Impulse");
      double reach = data.tuning().value("wave." + SIZES[k] + "Radius");
      for (double share : new double[] {0.5, 1.01}) {
        Simulation sim = data.match(50_000, 50_000, List.of());
        double mass = sim.view().status(0).mass();
        step(
            sim,
            IDLE,
            List.of(new Command.Explode(50_000 - share * reach, 50_000, impulse, reach)));
        run(sim, (int) (reach / 100 * 120) + 240);
        double pushed = sim.view().ship(0).velocityX();
        String name = "Våg " + NAMES[k] + ": knuff på en Fighter i vila ";
        if (share < 1) {
          out.add(
              Measurement.near(
                  name + "halvvägs ut",
                  pushed,
                  "e/s",
                  impulse * (1 - share) / mass,
                  1e-6,
                  "FX_R14.02"));
        } else {
          out.add(
              Measurement.atMost(name + "strax bortom räckvidden", pushed, "e/s", 0, "FX_R14.02"));
        }
      }
    }
    double[] masses = {
      data.tuning().value("wave.mediumMass") / 2,
      data.tuning().value("wave.mediumMass"),
      data.tuning().value("wave.largeMass")
    };
    for (int k = 0; k < masses.length; k++) {
      Simulation sim =
          data.match(
              50_000,
              50_000,
              List.of(new FreeBodyDef("sten", 30_000, 30_000, 0, 0, 20, masses[k], 1, List.of())));
      double little = 20;
      List<SimEvent> events =
          step(sim, IDLE, List.of(new Command.Explode(30_000 - 3, 30_000, 1000, little)));
      events.addAll(run(sim, 2));
      double size = 0;
      for (SimEvent event : events) {
        if (event instanceof SimEvent.Exploded wave && wave.reach() != little) {
          size = wave.reach();
        }
      }
      out.add(
          Measurement.near(
              "En asteroid av massa " + Measurement.number(masses[k]) + " sprängs: vågens räckvidd",
              size,
              "e",
              data.tuning().value("wave." + SIZES[k] + "Radius"),
              1e-9,
              "FX_R14.05"));
    }
  }

  /**
   * A fighter at full thrust for one step, at rest, with stones of mass 10 behind it: of radius 3
   * on the axis halfway down the jet and beyond its end, and of radius 1 halfway down, one degree
   * outside the cone's edge, its half angle widened by the angle the stone fills, so that a cone a
   * degree wider is seen.
   */
  private static void jet(Data data, List<Measurement> out) {
    double force = data.fighter().engineForce();
    double range =
        data.tuning().value("jet.range") * force / data.tuning().value("jet.referenceForce");
    double nozzle = 50_000 - data.fighter().radius();
    double half = range / 2;
    double off =
        Math.toRadians(data.tuning().value("jet.halfAngle") + 1) + Math.asin(SIDE_RADIUS / half);
    Simulation sim =
        data.match(
            50_000,
            50_000,
            List.of(
                new FreeBodyDef("mitt", nozzle - half, 50_000, 0, 0, 3, 10),
                new FreeBodyDef(
                    "sidan",
                    nozzle - half * Math.cos(off),
                    50_000 + half * Math.sin(off),
                    0,
                    0,
                    SIDE_RADIUS,
                    10),
                new FreeBodyDef("bortom", nozzle - range - 10, 50_000, 0, 0, 3, 10)));
    step(sim, THRUST, List.of());
    // The ship has moved its first step's way before its jet pushes: the nozzle is where it is now.
    double near = sim.view().ship(0).x() - data.fighter().radius() - (nozzle - half) - 3;
    out.add(Measurement.info("Strålens räckvidd för en Fighter", range, "e"));
    out.add(
        Measurement.near(
            "Strålen: knuff på en sten mitt i strålen, ett steg",
            -stone(sim, "mitt").velocityX(),
            "e/s",
            force * (1 - near / range) / 10 * DT,
            1e-9,
            "FX_R05.05"));
    out.add(
        Measurement.atMost(
            "Strålen: knuff "
                + Measurement.number(Math.toDegrees(off))
                + "° från axeln, en grad utanför konen",
            Math.hypot(stone(sim, "sidan").velocityX(), stone(sim, "sidan").velocityY()),
            "e/s",
            0,
            "FX_R05.05"));
    out.add(
        Measurement.atMost(
            "Strålen: knuff bortom strålens slut",
            Math.abs(stone(sim, "bortom").velocityX()),
            "e/s",
            0,
            "FX_R05.05"));
  }

  /** The radius of the stone beside the jet's cone. */
  private static final double SIDE_RADIUS = 1;

  private static FreeBodyState stone(Simulation sim, String id) {
    for (int i = 0; i < sim.view().freeBodyCount(); i++) {
      if (sim.view().freeBody(i).id().equals(id)) {
        return sim.view().freeBody(i);
      }
    }
    throw new IllegalStateException("no stone " + id);
  }

  /**
   * A light stone at 200 e/s meets a heavy one at rest; a stone at 300 e/s meets the fighter at
   * rest. Momentum before and after, and the closing speed kept.
   */
  private static void collisions(Data data, List<Measurement> out) {
    double restitution = data.tuning().value("ship.restitution");
    Simulation stones =
        data.match(
            50_000,
            50_000,
            List.of(
                new FreeBodyDef("lätt", 30_000, 30_000, 200, 0, 5, 10),
                new FreeBodyDef("tung", 30_100, 30_000, 0, 0, 10, 40)));
    run(stones, 120);
    double light = stone(stones, "lätt").velocityX();
    double heavy = stone(stones, "tung").velocityX();
    out.add(
        Measurement.atMost(
            "Två stenar krockar: rörelsemängd före minus efter",
            Math.abs(10 * 200 - (10 * light + 40 * heavy)),
            "",
            1e-6,
            "FX_R05.13"));
    out.add(
        Measurement.near(
            "Två stenar krockar: farten isär genom farten ihop",
            (heavy - light) / 200,
            "",
            restitution,
            1e-9,
            "FX_R05.13"));
    Simulation thrown =
        data.match(50_000, 50_000, List.of(new FreeBodyDef("sten", 49_900, 50_000, 300, 0, 8, 50)));
    double fighter = thrown.view().status(0).mass();
    run(thrown, 120);
    double ship = thrown.view().ship(0).velocityX();
    double rock = stone(thrown, "sten").velocityX();
    out.add(
        Measurement.atMost(
            "En sten kastas mot en Fighter: rörelsemängd före minus efter",
            Math.abs(50 * 300 - (fighter * ship + 50 * rock)),
            "",
            1e-6,
            "FX_R05.13"));
    out.add(
        Measurement.near(
            "En sten kastas mot en Fighter: skeppets fart efteråt",
            ship,
            "e/s",
            (1 + restitution) * 50 * 300 / (50 + fighter),
            1e-6,
            "FX_R05.13"));
  }

  /**
   * The fighter dropped upright onto a floor, meeting it a speed a little under and a little over
   * the landing's limit: under it, it lands at the first contact and loses nothing; over it, it
   * bounces and loses the wall's damage for the speed over the limit (FX_R02.11).
   */
  private static void touchdowns(Data data, List<Measurement> out) {
    double limit = data.tuning().value("landing.maxSpeed");
    double factor = data.tuning().value("damage.wallFactor");
    for (double speed : new double[] {limit - 1, limit + 1}) {
      Simulation sim = data.dropped(speed);
      double whole = sim.view().status(0).hull() + sim.view().status(0).shield();
      List<SimEvent> events = new ArrayList<>();
      // Until the first contact, and one step more.
      while (events.stream().noneMatch(SimEvent.Collided.class::isInstance) && sim.tick() < 1200) {
        sim.step(new TickInput(sim.tick(), List.of(IDLE), List.of()), events::add);
      }
      sim.step(new TickInput(sim.tick(), List.of(IDLE), List.of()), events::add);
      double touch =
          events.stream()
              .filter(SimEvent.Collided.class::isInstance)
              .map(SimEvent.Collided.class::cast)
              .findFirst()
              .map(SimEvent.Collided::impactSpeed)
              .orElse(0.0);
      double landed = events.stream().filter(SimEvent.Landed.class::isInstance).count();
      double lost = whole - sim.view().status(0).hull() - sim.view().status(0).shield();
      String name = "Nedslag " + Measurement.number(touch) + " e/s på ett golv, ";
      if (speed < limit) {
        out.add(Measurement.atLeast(name + "under gränsen: landar", landed, "", 1, "FX_R02.11"));
        out.add(
            Measurement.atMost(
                name + "under gränsen: förlorad sköld och skrov", lost, "", 0, "FX_R02.11"));
      } else {
        out.add(Measurement.atMost(name + "över gränsen: landar", landed, "", 0, "FX_R02.11"));
        out.add(
            Measurement.near(
                name + "över gränsen: förlorad sköld och skrov",
                lost,
                "",
                factor * (touch - limit),
                1e-6,
                "FX_R02.11"));
      }
    }
  }
}
