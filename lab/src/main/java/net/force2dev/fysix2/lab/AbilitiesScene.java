package net.force2dev.fysix2.lab;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.BiFunction;
import net.force2dev.fysix2.format.api.FormatVersion;
import net.force2dev.fysix2.format.api.Formats;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.MotherShipDef;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.format.api.RuleSet;
import net.force2dev.fysix2.format.api.ShipDef;
import net.force2dev.fysix2.format.api.SpawnDef;
import net.force2dev.fysix2.format.api.TuningSet;
import net.force2dev.fysix2.format.api.WallDef;
import net.force2dev.fysix2.format.api.WeaponDef;
import net.force2dev.fysix2.sim.api.Ability;
import net.force2dev.fysix2.sim.api.MatchSetup;
import net.force2dev.fysix2.sim.api.Pilot;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.ShipState;
import net.force2dev.fysix2.sim.api.SimEvent;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.sim.api.Simulations;
import net.force2dev.fysix2.sim.api.TickInput;
import net.force2dev.fysix2.sim.api.Vec2;

/**
 * What W8 added to the ships that moves things, measured against its values (flight-lab judge W8,
 * N8; docs/adr/0090): the jump's length, direction and charge, and its stop short of a thin wall
 * (FX_R06.04.11); the shield pulse's impulse and the push it gives a fighter at several distances
 * (FX_R06.04.12); and a mother ship's own weak pull, from its centre out past its range
 * (FX_R07.12).
 */
final class AbilitiesScene implements Scene {

  private static final double TPS = 120;

  private static final PlayerInput PRESS =
      new PlayerInput(0f, 0f, PlayerInput.BUTTON_ABILITY, Float.NaN);

  private static <T> T read(Path assets, String path, BiFunction<InputStream, String, T> reader) {
    try (InputStream in = Files.newInputStream(assets.resolve(path))) {
      return reader.apply(in, path);
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }

  /** The shipped classes, rules and weapons the scene's matches are played with. */
  private record Data(
      TuningSet tuning,
      ShipDef fighter,
      ShipDef carrier,
      ShipDef drone,
      RuleSet rules,
      List<WeaponDef> weapons) {

    /**
     * Two fighters of the shipped class on an open level without pull, the first with a piece of
     * equipment, and the given walls and mother ships.
     */
    Simulation match(
        SpawnDef first,
        Ability kit,
        SpawnDef second,
        List<WallDef> walls,
        List<MotherShipDef> mothers) {
      LevelDef bare =
          new LevelDef(
              FormatVersion.LEVEL,
              "formagor",
              10_000,
              8_000,
              walls,
              List.of(),
              List.of(),
              List.of(first, second),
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
              bare.paths(),
              bare.waves(),
              bare.doors(),
              bare.cargo(),
              bare.flags(),
              bare.balls(),
              bare.crystals(),
              bare.bases(),
              bare.holdZones(),
              mothers);
      return Simulations.create(
          new MatchSetup(
              level,
              tuning,
              rules,
              weapons,
              List.of(new Pilot(fighter, 0, 3, kit), new Pilot(fighter, 1, 3)),
              0L,
              MatchSetup.DUEL,
              List.of(carrier, drone)));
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
    for (String id : List.of("cannon", "bomb", "spreader", "shrapnel")) {
      weapons.add(read(assets, "data/weapons/" + id + ".json", Formats::readWeapon));
    }
    Data data =
        new Data(
            tuning,
            read(assets, "data/ships/fighter.json", Formats::readShip),
            read(assets, "data/ships/enemy-carrier.json", Formats::readShip),
            read(assets, "data/ships/enemy-drone.json", Formats::readShip),
            read(assets, "data/rules/modern.json", Formats::readRules),
            weapons);
    List<Measurement> measurements = new ArrayList<>();
    jump(data, measurements);
    jumpAtAWall(data, measurements);
    pulse(data, measurements);
    pulseInFlight(data, measurements);
    pull(data, measurements);
    return new SceneResult(
        "formagor-w8",
        "Hoppet, sköldstöten och moderskeppets drag",
        "Ett jaktskepp med hopp hoppar i öppen rymd med nosen 30° upp: hur långt och åt vilket håll,"
            + " och hur länge till nästa hopp går, mot `jump.distance` och `jump.charge`. Samma"
            + " skepp hoppar mot en vägg 1 e tjock 50 e framför sig och ska stanna före den. Ett"
            + " jaktskepp med sköldstöt tömmer skölden med ett annat jaktskepp 20, 80, 159 och 170 e"
            + " bort: knuffen ska vara impuls × (1 − d/räckvidd) / massa, och inget bortom"
            + " räckvidden. Samma skepp skickar stöten i fart: det egna skeppet ska varken knuffas"
            + " eller skadas. Det levererade moderskeppets eget drag mäts längs en linje från dess"
            + " centrum ut förbi räckvidden, mot klassens `pull` och `pullRange` (`docs/adr/0090`).",
        measurements,
        List.of());
  }

  /**
   * A fighter at rest, nose 30° up, jumps once, and then presses the button at every other step.
   */
  private static void jump(Data data, List<Measurement> out) {
    Simulation sim =
        data.match(
            new SpawnDef(3000, 3000, 30),
            Ability.JUMP,
            new SpawnDef(9000, 7000, 180),
            List.of(),
            List.of());
    ShipState before = sim.view().ship(0);
    step(sim, PRESS);
    ShipState after = sim.view().ship(0);
    double dx = after.x() - before.x();
    double dy = after.y() - before.y();
    double off =
        Math.toDegrees(
            Math.abs(Math.IEEEremainder(Math.atan2(dy, dx) - before.heading(), 2 * Math.PI)));
    double charge = Double.NaN;
    for (int t = 1; t <= 10 * TPS && Double.isNaN(charge); t++) {
      for (SimEvent e : step(sim, t % 2 == 0 ? PRESS : PlayerInput.NONE)) {
        if (e instanceof SimEvent.Jumped) {
          charge = t / TPS;
        }
      }
    }
    double length = data.tuning().value("jump.distance");
    out.add(
        Measurement.near("Hoppets längd", Math.hypot(dx, dy), "e", length, 1e-6, "FX_R06.04.11"));
    out.add(
        Measurement.atMost(
            "Hoppets avvikelse från nosens riktning", off, "°", 1e-6, "FX_R06.04.11"));
    out.add(Measurement.info("Fart efter hoppet (skeppet stod still)", after.speed(), "e/s"));
    out.add(
        Measurement.near(
            "Tid till nästa hopp",
            charge,
            "s",
            data.tuning().value("jump.charge"),
            1 / TPS + 1e-9,
            "FX_R06.04.11"));
  }

  /** The same fighter, nose toward a wall 1 e thick whose near face is 50 e ahead of its centre. */
  private static void jumpAtAWall(Data data, List<Measurement> out) {
    double face = 3050;
    WallDef wall =
        new WallDef(
            "vagg",
            List.of(
                new Point(face, 2000),
                new Point(face + 1, 2000),
                new Point(face + 1, 4000),
                new Point(face, 4000)));
    Simulation sim =
        data.match(
            new SpawnDef(3000, 3000, 0),
            Ability.JUMP,
            new SpawnDef(9000, 7000, 180),
            List.of(wall),
            List.of());
    double from = sim.view().ship(0).x();
    step(sim, PRESS);
    ShipState after = sim.view().ship(0);
    out.add(
        Measurement.info("Hopp mot en vägg 1 e tjock, 50 e bort: sträcka", after.x() - from, "e"));
    out.add(
        Measurement.atLeast(
            "Hopp mot en vägg: skeppets kant kvar framför väggen",
            face - after.x() - after.radius(),
            "e",
            0,
            "FX_R04.18"));
    out.add(
        Measurement.atMost(
            "Hopp mot en vägg: hamnade bortom den (1 = ja)",
            after.x() > face ? 1 : 0,
            "",
            0,
            "FX_R04.18"));
  }

  /** A fighter empties its shield with another fighter at rest a distance to its right. */
  private static void pulse(Data data, List<Measurement> out) {
    double reach = data.tuning().value("shieldPulse.reach");
    for (double distance : new double[] {20, 80, 159, 170}) {
      Simulation sim =
          data.match(
              new SpawnDef(3000, 3000, 90),
              Ability.SHIELD_PULSE,
              new SpawnDef(3000 + distance, 3000, 90),
              List.of(),
              List.of());
      double shield = sim.view().status(0).shield();
      double mass = sim.view().status(1).mass();
      double hullAndShield = sim.view().status(1).hull() + sim.view().status(1).shield();
      double impulse = Double.NaN;
      for (SimEvent e : step(sim, PRESS)) {
        if (e instanceof SimEvent.ShieldPulsed p) {
          impulse = p.impulse();
        }
      }
      // The front, at wave.frontSpeed, has passed the other ship well within half a second.
      for (int t = 0; t < TPS / 2; t++) {
        step(sim, PlayerInput.NONE);
      }
      double pushed = sim.view().ship(1).speed();
      String at = String.format(Locale.ROOT, "%.0f e bort", distance);
      if (distance == 20) {
        out.add(
            Measurement.near(
                "Sköldstötens impuls",
                impulse,
                "",
                shield * data.tuning().value("shieldPulse.impulsePerShield"),
                1e-9,
                "FX_R06.04.12"));
        out.add(
            Measurement.atMost(
                "Egna skölden efter stöten", sim.view().status(0).shield(), "", 0, "FX_R06.04.12"));
        out.add(
            Measurement.info(
                "Skada på jaktskeppet " + at,
                hullAndShield - sim.view().status(1).hull() - sim.view().status(1).shield(),
                ""));
      }
      if (distance < reach) {
        out.add(
            Measurement.near(
                "Knuff på ett jaktskepp " + at,
                pushed,
                "e/s",
                impulse * (1 - distance / reach) / mass,
                0.01,
                "FX_R06.04.12"));
      } else {
        out.add(
            Measurement.atMost(
                "Knuff på ett jaktskepp " + at + ", bortom räckvidden",
                pushed,
                "e/s",
                0,
                "FX_R06.04.12"));
      }
    }
  }

  /**
   * A fighter in flight sends the pulse, nothing near it: the front, faster than the ship, would
   * catch it at once if it did not spare it. A ship at rest stands where the front starts and is
   * not reached by it either way.
   */
  private static void pulseInFlight(Data data, List<Measurement> out) {
    Simulation sim =
        data.match(
            new SpawnDef(3000, 3000, 90),
            Ability.SHIELD_PULSE,
            new SpawnDef(9000, 7000, 180),
            List.of(),
            List.of());
    PlayerInput gas = new PlayerInput(0f, 1f, 0, Float.NaN);
    for (int t = 0; t < TPS / 4; t++) {
      step(sim, gas);
    }
    step(sim, PlayerInput.NONE);
    double vx = sim.view().ship(0).velocityX();
    double vy = sim.view().ship(0).velocityY();
    double hull = sim.view().status(0).hull();
    step(sim, PRESS);
    for (int t = 0; t < TPS / 2; t++) {
      step(sim, PlayerInput.NONE);
    }
    out.add(
        Measurement.info("Egna skeppets fart när det skickar stöten", Math.hypot(vx, vy), "e/s"));
    out.add(
        Measurement.atMost(
            "Egna skeppets fartändring av stöten",
            Math.hypot(sim.view().ship(0).velocityX() - vx, sim.view().ship(0).velocityY() - vy),
            "e/s",
            1e-9,
            "FX_R06.04.12"));
    out.add(
        Measurement.atMost(
            "Egna skeppets förlust av skrov",
            hull - sim.view().status(0).hull(),
            "",
            0,
            "FX_R06.04.12"));
  }

  /** The shipped carrier, guarding at rest; its pull along a line from its centre out. */
  private static void pull(Data data, List<Measurement> out) {
    double cx = 5000;
    double cy = 4000;
    Simulation sim =
        data.match(
            new SpawnDef(9800, 7800, 180),
            Ability.NONE,
            new SpawnDef(9800, 200, 180),
            List.of(),
            List.of(
                new MotherShipDef(
                    "moder", data.carrier().id(), cx, cy, 0, 1, MotherShipDef.GUARD, "")));
    double strength = data.carrier().mother().pull();
    double range = data.carrier().mother().pullRange();
    double radius = data.carrier().radius();
    double strongest = 0;
    double widest = 0;
    double beyond = 0;
    double offCentre = 0;
    double previous = Double.NaN;
    for (double r = 0.25; r <= range + 100; r += 0.25) {
      Vec2 g = sim.view().gravityAt(cx + r, cy);
      double size = Math.hypot(g.x(), g.y());
      strongest = Math.max(strongest, size);
      if (size > 0) {
        offCentre = Math.max(offCentre, Math.toDegrees(Math.abs(Math.atan2(g.y(), -g.x()))));
      }
      if (r >= range) {
        beyond = Math.max(beyond, size);
      }
      if (!Double.isNaN(previous)) {
        widest = Math.max(widest, Math.abs(size - previous));
      }
      previous = size;
    }
    out.add(
        Measurement.near(
            "Moderskeppets drag vid dess radie (" + Measurement.number(radius) + " e)",
            size(sim, cx + radius, cy),
            "e/s²",
            strength,
            1e-9,
            "FX_R07.12"));
    out.add(
        Measurement.near(
            "Draget vid dubbla radien: en fjärdedel",
            size(sim, cx + 2 * radius, cy),
            "e/s²",
            strength / 4,
            1e-9,
            "FX_R07.12"));
    out.add(Measurement.atMost("Starkaste draget", strongest, "e/s²", strength, "FX_R07.12"));
    out.add(
        Measurement.atMost(
            "Draget vid räckvidden och bortom (" + Measurement.number(range) + " e och ut)",
            beyond,
            "e/s²",
            0,
            "FX_R07.12"));
    out.add(
        Measurement.atMost(
            "Dragets avvikelse från riktningen mot centrum", offCentre, "°", 1e-9, "FX_R07.12"));
    out.add(
        Measurement.info("Draget vid 600 e, där det tonar ut", size(sim, cx + 600, cy), "e/s²"));
    out.add(Measurement.info("Största språng mellan prov en kvarts e isär", widest, "e/s²"));
  }

  private static double size(Simulation sim, double x, double y) {
    Vec2 g = sim.view().gravityAt(x, y);
    return Math.hypot(g.x(), g.y());
  }
}
