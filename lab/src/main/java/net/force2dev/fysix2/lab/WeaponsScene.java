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
import net.force2dev.fysix2.format.api.FreeBodyDef;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.format.api.RuleSet;
import net.force2dev.fysix2.format.api.ShipDef;
import net.force2dev.fysix2.format.api.SpawnDef;
import net.force2dev.fysix2.format.api.TuningSet;
import net.force2dev.fysix2.format.api.WeaponDef;
import net.force2dev.fysix2.sim.api.Ability;
import net.force2dev.fysix2.sim.api.MatchSetup;
import net.force2dev.fysix2.sim.api.Pilot;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.ShipStatus;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.sim.api.Simulations;
import net.force2dev.fysix2.sim.api.TickInput;

/**
 * The weapons and the load as they ship (W4, W5): the cannon's recoil and the push of its hit, the
 * bomb's thrower against its target, the same match twice with weapons and asteroids, and what the
 * load does to the fighter's acceleration. Written for the flight lab's review at the W4 gate (B4).
 */
final class WeaponsScene implements Scene {

  private static final double DT = 1.0 / 120;
  private static final PlayerInput FIRE =
      new PlayerInput(0f, 0f, PlayerInput.BUTTON_FIRE, Float.NaN);
  private static final PlayerInput BOMB =
      new PlayerInput(0f, 0f, PlayerInput.BUTTON_SECONDARY, Float.NaN);
  private static final PlayerInput IDLE = PlayerInput.NONE;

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

    Simulation match(List<SpawnDef> spawns, List<FreeBodyDef> objects, List<Pilot> pilots) {
      LevelDef level =
          new LevelDef(
              FormatVersion.LEVEL,
              "labbet",
              100_000,
              100_000,
              List.of(),
              List.of(),
              objects,
              spawns,
              new Point(0, 0),
              false);
      return Simulations.create(new MatchSetup(level, tuning, rules, weapons, pilots, 0L));
    }

    Pilot pilot(int team) {
      return new Pilot(fighter, team, 3, Ability.AFTERBURNER);
    }
  }

  private static void run(Simulation sim, int ticks, List<PlayerInput> inputs) {
    for (int t = 0; t < ticks; t++) {
      sim.step(new TickInput(sim.tick(), inputs, List.of()), event -> {});
    }
  }

  private static double damage(ShipStatus before, ShipStatus after) {
    return before.hull() + before.shield() - after.hull() - after.shield();
  }

  @Override
  public SceneResult run(TuningSet tuning, Path assets) {
    Data data =
        new Data(
            tuning,
            read(
                assets,
                "data/ships/fighter.json",
                net.force2dev.fysix2.format.api.Formats::readShip),
            read(
                assets,
                "data/rules/modern.json",
                net.force2dev.fysix2.format.api.Formats::readRules),
            List.of(
                read(
                    assets,
                    "data/weapons/cannon.json",
                    net.force2dev.fysix2.format.api.Formats::readWeapon),
                read(
                    assets,
                    "data/weapons/bomb.json",
                    net.force2dev.fysix2.format.api.Formats::readWeapon),
                read(
                    assets,
                    "data/weapons/shrapnel.json",
                    net.force2dev.fysix2.format.api.Formats::readWeapon)));
    WeaponDef cannon = data.weapons().get(0);
    List<Measurement> measurements = new ArrayList<>();

    // The cannon: the shooter recoils, and the hit pushes the target by the shot's momentum.
    Simulation duel =
        data.match(
            List.of(new SpawnDef(10_000, 10_000, 0), new SpawnDef(10_300, 10_000, 180)),
            List.of(),
            List.of(data.pilot(0), data.pilot(1)));
    run(duel, 1, List.of(FIRE, IDLE));
    double momentum = cannon.shotMass() * cannon.muzzleSpeed();
    measurements.add(
        Measurement.near(
            "Kanonen, skytten i vila: rekyl",
            -duel.view().ship(0).velocityX(),
            "e/s",
            momentum / duel.view().status(0).mass(),
            1e-9,
            "FX_R05.04"));
    for (int t = 0; t < 120 && duel.view().ship(1).velocityX() == 0; t++) {
      run(duel, 1, List.of(IDLE, IDLE));
    }
    measurements.add(
        Measurement.near(
            "Kanonen: träffen knuffar målet i vila",
            duel.view().ship(1).velocityX(),
            "e/s",
            momentum / duel.view().status(1).mass(),
            1e-9,
            "FX_R05.03"));

    // The bomb, thrown from rest at a target 60, 150 and 280 e away.
    boolean thrownSafely = true;
    for (double distance : new double[] {60, 150, 280}) {
      Simulation bombed =
          data.match(
              List.of(
                  new SpawnDef(10_000, 10_000, 0), new SpawnDef(10_000 + distance, 10_000, 180)),
              List.of(),
              List.of(data.pilot(0), data.pilot(1)));
      ShipStatus thrower = bombed.view().status(0);
      ShipStatus target = bombed.view().status(1);
      run(bombed, 1, List.of(BOMB, IDLE));
      run(bombed, 120 * 3, List.of(IDLE, IDLE));
      String name = "Bomben mot ett mål " + Measurement.number(distance) + " e bort";
      double thrown = damage(thrower, bombed.view().status(0));
      double hit = damage(target, bombed.view().status(1));
      measurements.add(Measurement.info(name + ": målets skada", hit, "p"));
      measurements.add(Measurement.info(name + ": kastarens skada", thrown, "p"));
      measurements.add(
          Measurement.info(
              name + ": målets fart", Math.abs(bombed.view().ship(1).velocityX()), "e/s"));
      measurements.add(
          Measurement.info(
              name + ": kastarens fart", Math.abs(bombed.view().ship(0).velocityX()), "e/s"));
      thrownSafely &= thrown <= hit;
    }
    measurements.add(
        new Measurement(
            "Bomben skadar inte kastaren mer än målet, på 60, 150 och 280 e",
            thrownSafely ? 1 : 0,
            "",
            "1 (FX_R06.04.07; docs/adr/0055)",
            Measurement.Kind.REQUIREMENT,
            thrownSafely));

    // Four fighters firing cannon and bombs among two asteroids, twice: the same state each second.
    List<Long> first = weaponsMatch(data);
    List<Long> second = weaponsMatch(data);
    int differing = 0;
    for (int i = 0; i < first.size(); i++) {
      differing += first.get(i).equals(second.get(i)) ? 0 : 1;
    }
    measurements.add(
        Measurement.atMost(
            "Fyra skjutande skepp bland asteroider, två körningar: sekunder som skiljer sig",
            differing,
            "st",
            0,
            "FX_R04.03"));

    // The load: a bare fighter and one with the afterburner and full magazines.
    Simulation load =
        data.match(
            List.of(new SpawnDef(10_000, 10_000, 0), new SpawnDef(10_000, 60_000, 0)),
            List.of(),
            List.of(
                new Pilot(data.fighter(), 0, 3, Ability.NONE, java.util.Collections.nCopies(2, 0)),
                data.pilot(1)));
    PlayerInput gas = new PlayerInput(0f, 1f, 0, Float.NaN);
    run(load, 1, List.of(gas, gas));
    double bare = load.view().ship(0).velocityX() / DT;
    double laden = load.view().ship(1).velocityX() / DT;
    measurements.add(
        Measurement.near(
            "Jagaren utan last: acceleration",
            bare,
            "e/s²",
            data.fighter().engineForce() / load.view().status(0).mass(),
            1e-6,
            "FX_R03.02"));
    measurements.add(
        Measurement.near(
            "Jagaren med efterbrännare och fulla magasin: acceleration",
            laden,
            "e/s²",
            data.fighter().engineForce() / load.view().status(1).mass(),
            1e-6,
            "FX_R03.06"));
    measurements.add(
        Measurement.info("Full last gör jagaren långsammare med", (1 - laden / bare) * 100, "%"));

    return new SceneResult(
        "vapen",
        "Vapen, bomben och lasten",
        "Det som W4 och W5 lade till: skottets rörelsemängd går över i rekyl och träff, bomben"
            + " knuffar och skadar målet mer än kastaren, en match med vapen och asteroider går"
            + " likadant två gånger, och utrustning och skott väger (`docs/adr/0039`, `0044`,"
            + " `0055`, `0060`).",
        measurements,
        List.of());
  }

  /** Twenty seconds of four fighters turning, firing and bombing among two asteroids. */
  private static List<Long> weaponsMatch(Data data) {
    List<Point> rock =
        List.of(new Point(20, 0), new Point(0, 20), new Point(-20, 0), new Point(0, -20));
    Simulation sim =
        data.match(
            List.of(
                new SpawnDef(10_000, 10_000, 45),
                new SpawnDef(10_600, 10_000, 135),
                new SpawnDef(10_600, 10_600, 225),
                new SpawnDef(10_000, 10_600, 315)),
            List.of(
                new FreeBodyDef("sten", 10_250, 10_300, 0, 0, 20, 400, 60, rock),
                new FreeBodyDef("block", 10_350, 10_300, 0, 0, 20, 400, 60, rock)),
            List.of(data.pilot(0), data.pilot(1), data.pilot(2), data.pilot(3)));
    List<Long> sums = new ArrayList<>();
    for (int second = 0; second < 20; second++) {
      for (int t = 0; t < 120; t++) {
        List<PlayerInput> inputs = new ArrayList<>();
        for (int slot = 0; slot < 4; slot++) {
          int buttons = PlayerInput.BUTTON_FIRE;
          if ((t + slot * 30) % 240 == 0) {
            buttons |= PlayerInput.BUTTON_SECONDARY;
          }
          inputs.add(new PlayerInput(slot % 2 == 0 ? 0.3f : -0.3f, 0.2f, buttons, Float.NaN));
        }
        sim.step(new TickInput(sim.tick(), inputs, List.of()), event -> {});
      }
      sums.add(sim.stateHash());
    }
    return sums;
  }
}
