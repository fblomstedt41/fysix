package net.force2dev.fysix2.lab;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiFunction;
import net.force2dev.fysix2.format.api.BodyDef;
import net.force2dev.fysix2.format.api.ContainerDef;
import net.force2dev.fysix2.format.api.FormatVersion;
import net.force2dev.fysix2.format.api.Formats;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.MineDef;
import net.force2dev.fysix2.format.api.PickupDef;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.format.api.RuleSet;
import net.force2dev.fysix2.format.api.ShipDef;
import net.force2dev.fysix2.format.api.SpawnDef;
import net.force2dev.fysix2.format.api.StarDef;
import net.force2dev.fysix2.format.api.TuningSet;
import net.force2dev.fysix2.format.api.TurretDef;
import net.force2dev.fysix2.format.api.WallDef;
import net.force2dev.fysix2.format.api.WeaponDef;
import net.force2dev.fysix2.sim.api.Ability;
import net.force2dev.fysix2.sim.api.Command;
import net.force2dev.fysix2.sim.api.MatchSetup;
import net.force2dev.fysix2.sim.api.Pilot;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.SimEvent;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.sim.api.Simulations;
import net.force2dev.fysix2.sim.api.TickInput;

/**
 * The objects of W6 as they ship: the star's pull and heat, the turret's aim with and without
 * gravity and its turning, the chain of containers and mines, a mine that falls and one anchored,
 * and a pickup's change of mass and size (`docs/adr/0062`).
 */
final class ObjectsScene implements Scene {

  private static final double DT = 1.0 / 120;

  private static <T> T read(Path assets, String path, BiFunction<InputStream, String, T> reader) {
    Path file = assets.resolve(path);
    try (InputStream in = Files.newInputStream(file)) {
      return reader.apply(in, file.toString());
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }

  /** A level of the objects given, with no edge to speak of. */
  private static LevelDef level(
      List<WallDef> walls,
      List<BodyDef> bodies,
      List<SpawnDef> spawns,
      Point pull,
      List<TurretDef> turrets,
      List<PickupDef> pickups,
      List<ContainerDef> containers,
      List<MineDef> mines) {
    return new LevelDef(
        FormatVersion.LEVEL,
        "föremålen",
        20_000,
        20_000,
        walls,
        bodies,
        List.of(),
        spawns,
        pull,
        false,
        "",
        "",
        LevelDef.EDGE_WALL,
        0,
        LevelDef.FUEL_UNLIMITED,
        List.of("duel"),
        "none",
        LevelDef.DEFAULT_MIN_VIEW,
        LevelDef.DEFAULT_MAX_VIEW,
        List.of(),
        List.of(),
        List.of(),
        List.of(),
        turrets,
        pickups,
        containers,
        mines);
  }

  /** The shipped data a match needs. */
  private record Data(TuningSet tuning, ShipDef fighter, RuleSet rules, List<WeaponDef> weapons) {

    Simulation match(LevelDef level) {
      return match(level, weapons);
    }

    Simulation match(LevelDef level, List<WeaponDef> with) {
      return Simulations.create(
          new MatchSetup(
              level, tuning, rules, with, List.of(new Pilot(fighter, 0, 3, Ability.NONE)), 0L));
    }
  }

  private static List<SimEvent> step(Simulation sim, PlayerInput input, Command... commands) {
    List<SimEvent> events = new ArrayList<>();
    sim.step(new TickInput(sim.tick(), List.of(input), List.of(commands)), events::add);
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
    star(data, measurements);
    turret(data, measurements);
    explosives(data, measurements);
    pickup(data, measurements);
    return new SceneResult(
        "foremal",
        "Föremålen i W6",
        "Stjärnan drar som en planet och bränner nära sig, kanontornet leder för skottets fart men"
            + " inte för gravitationen, behållare och minor sätter av varandra i en kedja, en mina"
            + " faller eller står ankrad, och ett plock ändrar skeppets massa och storlek"
            + " (`docs/adr/0062`).",
        measurements,
        List.of());
  }

  /** A star at (10 000, 10 000), radius 200, pull 80 to 3 000, heat 30 reaching 600. */
  private static void star(Data data, List<Measurement> out) {
    StarDef heat = new StarDef(30, 600);
    BodyDef sun = new BodyDef("sol", 10_000, 10_000, 200, 80, 2, 3000, null, 0, heat);
    BodyDef planet = new BodyDef("sol", 10_000, 10_000, 200, 80, 2, 3000, null, 0);
    Simulation withStar =
        data.match(
            level(
                List.of(),
                List.of(sun),
                List.of(new SpawnDef(2000, 2000, 0)),
                new Point(0, 0),
                List.of(),
                List.of(),
                List.of(),
                List.of()));
    Simulation withPlanet =
        data.match(
            level(
                List.of(),
                List.of(planet),
                List.of(new SpawnDef(2000, 2000, 0)),
                new Point(0, 0),
                List.of(),
                List.of(),
                List.of(),
                List.of()));
    double most = 0;
    for (double d : new double[] {200, 400, 1000, 2500}) {
      most =
          Math.max(
              most,
              Math.abs(
                  withStar.view().gravityAt(10_000 + d, 10_000).length()
                      - withPlanet.view().gravityAt(10_000 + d, 10_000).length()));
    }
    out.add(
        Measurement.near(
            "Stjärna mot planet av samma storlek: största skillnad i dragning",
            most,
            "e/s²",
            0,
            0,
            "FX_R07.03.02"));
    for (double share : new double[] {0, 0.25, 0.5, 0.75, 1.1}) {
      double d = 200 + 8 + share * (600 - 200);
      Simulation sim =
          data.match(
              level(
                  List.of(),
                  List.of(sun),
                  List.of(new SpawnDef(10_000 + d, 10_000, 0)),
                  new Point(0, 0),
                  List.of(),
                  List.of(),
                  List.of(),
                  List.of()));
      double lost = 0;
      for (SimEvent e : step(sim, PlayerInput.NONE)) {
        if (e instanceof SimEvent.Damaged damage && damage.cause() == SimEvent.DamageCause.STAR) {
          lost += damage.shieldLoss() + damage.hullLoss();
        }
      }
      double at = sim.view().ship(0).x() - 10_000;
      out.add(
          Measurement.near(
              "Stjärnans hetta "
                  + Measurement.number(at - 200)
                  + " e från ytan (hetta 30, räckvidd 600)",
              lost / DT,
              "per s",
              30 * Math.max(0, 1 - (at - 200) / 400),
              1e-9,
              "FX_R07.03.02"));
    }
    Simulation touch =
        data.match(
            level(
                List.of(),
                List.of(sun),
                List.of(new SpawnDef(10_000, 10_000 + 220, 90)),
                new Point(0, 0),
                List.of(),
                List.of(),
                List.of(),
                List.of()));
    boolean destroyed = false;
    for (int t = 0; t < 240 && !destroyed; t++) {
      for (SimEvent e : step(touch, PlayerInput.NONE)) {
        destroyed |= e instanceof SimEvent.Destroyed d && d.cause() == SimEvent.DamageCause.STAR;
      }
    }
    out.add(
        Measurement.atLeast(
            "Ett skepp som faller mot stjärnans yta förstörs (1 = ja)",
            destroyed ? 1 : 0,
            "",
            1,
            "FX_R07.03.02"));
  }

  /** The turret's aim without and with gravity, and how fast its barrel turns. */
  private static void turret(Data data, List<Measurement> out) {
    WeaponDef shipped = data.weapons().get(0);
    // The cannon with a shot that weighs nothing, so that a hit does not push the target off its
    // place and the aim alone is measured.
    WeaponDef cannon =
        new WeaponDef(
            shipped.formatVersion(),
            shipped.id(),
            shipped.muzzleSpeed(),
            shipped.fireRate(),
            0,
            shipped.shotRadius(),
            shipped.damage(),
            0,
            shipped.life(),
            shipped.gravityFactor(),
            shipped.energyCost(),
            shipped.ammoCost(),
            shipped.maxLive());
    for (boolean gravity : new boolean[] {false, true}) {
      // A fighter standing on a floor, the turret level with it 600 e off.
      Simulation sim =
          data.match(
              level(
                  List.of(
                      new WallDef(
                          "golv",
                          List.of(
                              new Point(0, 0),
                              new Point(20_000, 0),
                              new Point(20_000, 100),
                              new Point(0, 100)))),
                  List.of(),
                  List.of(new SpawnDef(1500, 106.5, 90)),
                  gravity ? new Point(0, -100) : new Point(0, 0),
                  List.of(new TurretDef("torn", 900, 109, 1, "cannon", 0, 360, 180, 0)),
                  List.of(),
                  List.of(),
                  List.of()),
              List.of(cannon, data.weapons().get(1), data.weapons().get(2)));
      // Shot by shot: each paired in order with a hit after the time a shot takes to the ship's
      // edge, 592.5 e at the muzzle speed, give or take three steps.
      List<Long> fired = new ArrayList<>();
      List<Long> hit = new ArrayList<>();
      for (int t = 0; t < 300; t++) {
        for (SimEvent e : step(sim, PlayerInput.NONE)) {
          if (e instanceof SimEvent.TurretFired) {
            fired.add(e.tick());
          } else if (e instanceof SimEvent.Damaged d && d.cause() == SimEvent.DamageCause.SHOT) {
            hit.add(e.tick());
          }
        }
      }
      double flight = 592.5 / cannon.muzzleSpeed() / DT;
      int arrived = 0;
      for (long t : fired) {
        arrived += t + flight + 3 <= sim.tick() ? 1 : 0;
      }
      int matched = 0;
      for (int k = 0; k < Math.min(arrived, hit.size()); k++) {
        matched += Math.abs(hit.get(k) - fired.get(k) - flight) <= 3 ? 1 : 0;
      }
      double share = arrived == 0 ? 0 : (double) matched / arrived;
      if (gravity) {
        double time = 600 / cannon.muzzleSpeed();
        out.add(
            Measurement.atMost(
                "Kanontorn, mål stilla 600 e bort i dragning 100 e/s², skott utan massa: andel träffar",
                share,
                "",
                0,
                "FX_R06.10"));
        out.add(
            Measurement.info(
                "Skottets fall på vägen, som tornet inte räknar med",
                0.5 * 100 * time * time,
                "e",
                "FX_R06.10: lägsta svårighetsgraden"));
      } else {
        out.add(
            Measurement.near(
                "Kanontorn, mål stilla 600 e bort utan gravitation, skott utan massa: andel träffar",
                share,
                "",
                1,
                1e-9,
                "FX_R06.10"));
      }
    }
    // The barrel turns half a turn at its 90 degrees a second.
    Simulation turn =
        data.match(
            level(
                List.of(),
                List.of(),
                List.of(new SpawnDef(1500, 1500, 0)),
                new Point(0, 0),
                List.of(new TurretDef("torn", 2000, 1500, 1, "cannon", 0, 360, 90, 0)),
                List.of(),
                List.of(),
                List.of()));
    double before = turn.view().turret(0).heading();
    double most = 0;
    for (int t = 0; t < 120 * 3; t++) {
      step(turn, PlayerInput.NONE);
      double heading = turn.view().turret(0).heading();
      most = Math.max(most, Math.abs(Math.IEEEremainder(heading - before, 2 * Math.PI)));
      before = heading;
    }
    out.add(
        Measurement.atMost(
            "Kanontornets pipa, vridfart 90°/s: mest per sekund",
            Math.toDegrees(most) / DT,
            "°/s",
            90 + 1e-6,
            "FX_R06.10"));
    out.add(
        Measurement.info(
            "Kanontornets räckvidd med kanonen",
            cannon.muzzleSpeed() * cannon.life(),
            "e",
            "skottets fart gånger dess livstid"));
  }

  /** The chain of containers and mines, and a mine that falls beside one anchored. */
  private static void explosives(Data data, List<Measurement> out) {
    double perImpulse = data.tuning().value("explosive.reachPerImpulse");
    double trigger = data.tuning().value("explosive.waveTrigger");
    double front = data.tuning().value("wave.frontSpeed");
    for (double strength : new double[] {800, 1500, 2500}) {
      out.add(
          Measurement.info(
              "Styrka " + Measurement.number(strength) + ": avstånd inom vilket nästa sätts av",
              strength * perImpulse * (1 - trigger / strength),
              "e",
              "räckvidd gånger (1 − explosive.waveTrigger / styrka)"));
    }
    Simulation chain =
        data.match(
            level(
                List.of(),
                List.of(),
                List.of(new SpawnDef(15_000, 15_000, 0)),
                new Point(0, 0),
                List.of(),
                List.of(),
                List.of(
                    new ContainerDef("a", 5000, 5000, 8, 20, 10, 1500),
                    new ContainerDef("b", 5500, 5000, 8, 20, 10, 1500),
                    new ContainerDef("d", 6100, 5000, 8, 20, 10, 1500)),
                List.of(new MineDef("c", 5900, 5000, true, -1, 20, 800))));
    List<Long> when = new ArrayList<>();
    List<SimEvent> first =
        step(chain, PlayerInput.NONE, new Command.Explode(4950, 5000, 1000, 500));
    for (SimEvent e : first) {
      if (e instanceof SimEvent.ObjectDestroyed) {
        when.add(e.tick());
      }
    }
    for (int t = 0; t < 240; t++) {
      for (SimEvent e : step(chain, PlayerInput.NONE)) {
        if (e instanceof SimEvent.ObjectDestroyed) {
          when.add(e.tick());
        }
      }
    }
    out.add(
        Measurement.near(
            "Kedja av tre behållare och en mina: antal som gick av",
            when.size(),
            "",
            4,
            0,
            "FX_R05.10"));
    if (when.size() >= 2) {
      out.add(
          Measurement.near(
              "Kedjan: tid från första till andra behållaren, 500 e isär",
              (when.get(1) - when.get(0)) * DT,
              "s",
              500 / front,
              2 * DT,
              "FX_R05.10"));
    }
    Simulation fall =
        data.match(
            level(
                List.of(),
                List.of(),
                List.of(new SpawnDef(15_000, 15_000, 0)),
                new Point(0, -50),
                List.of(),
                List.of(),
                List.of(),
                List.of(
                    new MineDef("fri", 5000, 10_000, false, -1, 20, 800),
                    new MineDef("ankrad", 6000, 10_000, true, -1, 20, 800))));
    for (int t = 0; t < 120; t++) {
      step(fall, PlayerInput.NONE);
    }
    out.add(
        Measurement.near(
            "Lös mina efter en sekund i dragning 50 e/s²: fart nedåt",
            -fall.view().freeBody(0).velocityY(),
            "e/s",
            50,
            1e-9,
            "FX_R06.04.06"));
    out.add(
        Measurement.near(
            "Ankrad mina efter en sekund: förflyttning",
            Math.abs(fall.view().freeBody(1).y() - 10_000),
            "e",
            0,
            0,
            "FX_R06.04.06"));
  }

  /** A pickup that doubles the mass and makes the ship half again as large. */
  private static void pickup(Data data, List<Measurement> out) {
    Simulation sim =
        data.match(
            level(
                List.of(),
                List.of(),
                List.of(new SpawnDef(5000, 5000, 0)),
                new Point(0, 0),
                List.of(),
                List.of(new PickupDef("tung", 5000, 5000, 0, 0, "", 0, 2, 1.5)),
                List.of(),
                List.of()));
    double before = sim.view().status(0).acceleration();
    double radius = data.fighter().radius();
    step(sim, PlayerInput.NONE);
    out.add(
        Measurement.near(
            "Plock med massa ×2: accelerationen före delad med efter",
            before / sim.view().status(0).acceleration(),
            "",
            2,
            1e-9,
            "FX_R03.10"));
    out.add(
        Measurement.near(
            "Plock med storlek ×1,5: skeppets radie",
            sim.view().ship(0).radius(),
            "e",
            radius * 1.5,
            1e-9,
            "FX_R03.10"));
  }
}
