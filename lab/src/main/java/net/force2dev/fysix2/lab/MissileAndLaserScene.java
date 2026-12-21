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
import net.force2dev.fysix2.format.api.FormatVersion;
import net.force2dev.fysix2.format.api.Formats;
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
import net.force2dev.fysix2.sim.api.ShotState;
import net.force2dev.fysix2.sim.api.SimEvent;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.sim.api.Simulations;
import net.force2dev.fysix2.sim.api.TickInput;

/**
 * W8's weapons whose physics needs a look (docs/adr/0080): the homing missile led round a body,
 * which hides its target and bends its flight, and the laser in a strong pull, which a shot would
 * fall in and the beam does not.
 */
final class MissileAndLaserScene implements Scene {

  private static final double DT = 1.0 / 120;

  private static <T> T read(Path assets, String path, BiFunction<InputStream, String, T> reader) {
    try (InputStream in = Files.newInputStream(assets.resolve(path))) {
      return reader.apply(in, path);
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }

  private record Data(
      TuningSet tuning, ShipDef scout, ShipDef defender, RuleSet rules, List<WeaponDef> weapons) {

    /** A duel of a class against a fighter-sized target, on an open level. */
    Simulation match(
        ShipDef shooter, List<BodyDef> bodies, Point pull, SpawnDef from, SpawnDef target) {
      LevelDef level =
          new LevelDef(
              FormatVersion.LEVEL,
              "vapen",
              8_000,
              8_000,
              List.of(),
              bodies,
              List.of(),
              List.of(from, target),
              pull,
              false);
      return Simulations.create(
          new MatchSetup(
              level,
              tuning,
              rules,
              weapons,
              List.of(
                  new Pilot(shooter, 0, 3, Ability.NONE), new Pilot(defender, 1, 3, Ability.NONE)),
              0L));
    }
  }

  private static List<SimEvent> step(Simulation sim, PlayerInput first) {
    List<SimEvent> events = new ArrayList<>();
    sim.step(new TickInput(sim.tick(), List.of(first, PlayerInput.NONE), List.of()), events::add);
    return events;
  }

  @Override
  public SceneResult run(TuningSet tuning, Path assets) {
    List<WeaponDef> weapons = new ArrayList<>();
    for (String id : List.of("cannon", "missile", "laser", "spreader", "bomb", "shrapnel")) {
      weapons.add(read(assets, "data/weapons/" + id + ".json", Formats::readWeapon));
    }
    Data data =
        new Data(
            tuning,
            read(assets, "data/ships/scout.json", Formats::readShip),
            read(assets, "data/ships/defender.json", Formats::readShip),
            read(assets, "data/rules/modern.json", Formats::readRules),
            weapons);
    List<Measurement> measurements = new ArrayList<>();
    missile(data, weapons.get(1), measurements);
    laser(data, weapons.get(2), weapons.get(0), measurements);
    return new SceneResult(
        "vapen-w8",
        "Missilen runt en kropp och lasern i ett starkt drag",
        "En spanare skjuter en målsökande missil förbi en planet som skymmer målet: hur mycket"
            + " missilen svänger medan planeten skymmer, hur gravitationen böjer den, och om den"
            + " hittar målet när det syns igen. En försvarare skjuter lasern tvärs ett jämnt drag"
            + " på 100 e/s²: var strålen slutar, jämfört med ett kanonskott (`docs/adr/0080`).",
        measurements,
        List.of());
  }

  /**
   * The scout at (1000, 4000) with its nose 20 degrees above the line to a target at (3400, 4000)
   * behind a planet at (2200, 4000) of radius 250 that pulls 120 e/s² at its surface: the missile
   * flies past the planet's top, the planet hiding the target until it is past.
   */
  private static void missile(Data data, WeaponDef missile, List<Measurement> out) {
    BodyDef planet = new BodyDef("planet", 2200, 4000, 250, 120, 2.0, 1500, null, 0);
    Simulation sim =
        data.match(
            data.scout(),
            List.of(planet),
            new Point(0, 0),
            new SpawnDef(1000, 4000, 20),
            new SpawnDef(3400, 4000, 180));
    step(sim, new PlayerInput(0f, 0f, PlayerInput.BUTTON_SECONDARY, Float.NaN));
    double hiddenTurn = 0;
    double hiddenSeconds = 0;
    double lowest = Double.MAX_VALUE;
    double heading = heading(sim.view().shot(0));
    boolean hit = false;
    for (int t = 0; t < 120 * (int) missile.life() && sim.view().shotCount() > 0; t++) {
      boolean hidden = hidden(sim.view().shot(0), planet, 3400, 4000);
      List<SimEvent> events = step(sim, PlayerInput.NONE);
      for (SimEvent event : events) {
        hit |= event instanceof SimEvent.Damaged d && d.slot() == 1 && d.by() == 0;
      }
      if (sim.view().shotCount() == 0) {
        break;
      }
      ShotState shot = sim.view().shot(0);
      double now = heading(shot);
      if (hidden) {
        // The pull turns it a little each step; the missile's own turn would be far more.
        hiddenTurn = Math.max(hiddenTurn, Math.abs(Math.IEEEremainder(now - heading, 2 * Math.PI)));
        hiddenSeconds += DT;
      }
      heading = now;
      lowest = Math.min(lowest, Math.hypot(shot.x() - 2200, shot.y() - 4000) - 250);
    }
    double turnPerStep = Math.toRadians(missile.homing().turnRate()) * DT;
    out.add(Measurement.info("Tid som planeten skymmer målet", hiddenSeconds, "s"));
    out.add(
        Measurement.atMost(
            "Missilens största vridning på ett steg medan planeten skymmer, delad med svängfarten",
            hiddenTurn / turnPerStep,
            "",
            0.5,
            "FX_R06.04.04"));
    out.add(Measurement.info("Missilens närmaste avstånd till planetens yta", lowest, "e"));
    out.add(Measurement.info("Missilen träffade målet bakom planeten (1 = ja)", hit ? 1 : 0, ""));
  }

  private static double heading(ShotState shot) {
    return Math.atan2(shot.velocityY(), shot.velocityX());
  }

  /** Tells whether the planet stands on the line from a shot to the target. */
  private static boolean hidden(ShotState shot, BodyDef planet, double tx, double ty) {
    double dx = tx - shot.x();
    double dy = ty - shot.y();
    double length = Math.hypot(dx, dy);
    double along = ((planet.x() - shot.x()) * dx + (planet.y() - shot.y()) * dy) / length;
    if (along < 0 || along > length) {
      return false;
    }
    double across = Math.abs((planet.x() - shot.x()) * dy - (planet.y() - shot.y()) * dx) / length;
    return across < planet.radius();
  }

  /**
   * The defender at (1000, 4000) with its nose along x, the target 1000 e ahead, in a pull of 100
   * e/s² downward: the beam ends on the target in the step it is fired; a cannon shot along the
   * same line falls by half the pull times its flight time squared.
   */
  private static void laser(Data data, WeaponDef laser, WeaponDef cannon, List<Measurement> out) {
    Simulation sim =
        data.match(
            data.defender(),
            List.of(),
            new Point(0, -100),
            new SpawnDef(1000, 4000, 0),
            new SpawnDef(2000, 4000, 180));
    List<SimEvent> events = step(sim, new PlayerInput(0f, 0f, PlayerInput.BUTTON_FIRE, 0f));
    SimEvent.Beamed beam = null;
    double hurt = 0;
    for (SimEvent event : events) {
      if (event instanceof SimEvent.Beamed b) {
        beam = b;
      }
      if (event instanceof SimEvent.Damaged d && d.slot() == 1) {
        hurt += d.shieldLoss() + d.hullLoss();
      }
    }
    if (beam == null) {
      throw new IllegalStateException("the laser did not fire");
    }
    out.add(
        Measurement.near(
            "Strålens höjdskillnad över 1 000 e i draget",
            beam.toY() - beam.fromY(),
            "e",
            0,
            1e-9,
            "FX_R06.04.05"));
    out.add(
        Measurement.near(
            "Skada på målet i samma steg som strålen avfyras",
            hurt,
            "",
            laser.damage(),
            1e-9,
            "FX_R06.04.05"));
    double flight = 1000 / cannon.muzzleSpeed();
    out.add(
        Measurement.info(
            "Ett kanonskotts fall på samma sträcka", 0.5 * 100 * flight * flight, "e", "räknat"));
  }
}
