package net.force2dev.fysix2.lab;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiFunction;
import net.force2dev.fysix2.format.api.CargoDef;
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
import net.force2dev.fysix2.sim.api.Ability;
import net.force2dev.fysix2.sim.api.FreeBodyState;
import net.force2dev.fysix2.sim.api.MatchSetup;
import net.force2dev.fysix2.sim.api.Pilot;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.SimEvent;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.sim.api.Simulations;
import net.force2dev.fysix2.sim.api.TickInput;

/**
 * The tether and the cargo as they ship (FX_R04.24, docs/adr/0068): how far a hanging cargo
 * stretches it, how a cargo swings under the ship, how it drags the ship, and how hard a yank must
 * be to break it.
 */
final class TetherScene implements Scene {

  private static final double DT = 1.0 / 120;

  private static final PlayerInput TETHER =
      new PlayerInput(0f, 0f, PlayerInput.BUTTON_TETHER, Float.NaN);

  private static final PlayerInput THRUST = new PlayerInput(0f, 1f, 0, Float.NaN);

  private static final PlayerInput AFTERBURNER =
      new PlayerInput(0f, 1f, PlayerInput.BUTTON_ABILITY, Float.NaN);

  /** The pull downward the swinging and hanging cargo are measured under, in e/s². */
  private static final double GRAVITY = 80;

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

    /** A match of two fighters, the first at a place, the second idle in a far corner. */
    Simulation match(
        List<WallDef> walls, List<CargoDef> cargo, Point pull, double x, double y, double heading) {
      return match(walls, cargo, pull, x, y, heading, Ability.NONE);
    }

    /** The same, the first fighter carrying a piece of equipment. */
    Simulation match(
        List<WallDef> walls,
        List<CargoDef> cargo,
        Point pull,
        double x,
        double y,
        double heading,
        Ability ability) {
      LevelDef level =
          new LevelDef(
              FormatVersion.LEVEL,
              "vajern",
              6_000,
              6_000,
              walls,
              List.of(),
              List.<FreeBodyDef>of(),
              List.of(new SpawnDef(x, y, heading), new SpawnDef(5_800, 5_800, 0)),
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
              List.of(),
              List.of(),
              List.of(),
              List.of(),
              List.of(),
              List.of(),
              List.of(),
              List.of(),
              cargo);
      return Simulations.create(
          new MatchSetup(
              level,
              tuning,
              rules,
              weapons,
              List.of(new Pilot(fighter, 0, 3, ability), new Pilot(fighter, 1, 3, Ability.NONE)),
              0L));
    }
  }

  private static List<SimEvent> step(Simulation sim, PlayerInput first) {
    List<SimEvent> events = new ArrayList<>();
    sim.step(new TickInput(sim.tick(), List.of(first, PlayerInput.NONE), List.of()), events::add);
    return events;
  }

  private static FreeBodyState cargo(Simulation sim) {
    return sim.view().freeBody(0);
  }

  private static double apart(Simulation sim) {
    FreeBodyState c = cargo(sim);
    return Math.hypot(c.x() - sim.view().ship(0).x(), c.y() - sim.view().ship(0).y());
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
    double length = tuning.value("tether.length");
    double stiffness = tuning.value("tether.stiffness");
    double limit = tuning.value("tether.breakForce");
    measurements.add(Measurement.info("Vajerns längd", length, "e"));
    measurements.add(Measurement.info("Vajerns styvhet", stiffness, "massa/s²"));
    measurements.add(Measurement.info("Vajerns brottgräns", limit, "massa·e/s²"));
    hanging(data, length, stiffness, measurements);
    swinging(data, length, measurements);
    dragging(data, measurements);
    breaking(data, length, measurements);
    return new SceneResult(
        "vajer",
        "Vajern och lasten",
        "Ett skepp på en bom med en last på 5 i vajern under 80 e/s²: hur långt lasten sträcker"
            + " vajern när den hänger still, hur den svänger, hur den drar skeppet när det gasar,"
            + " och hur stort slack som får vajern att brista när skeppet gasar ifrån lasten"
            + " (`docs/adr/0068`).",
        measurements,
        List.of());
  }

  /**
   * The ship landed across a gap of 2 e between two beams, at (1090, 1020), the tether hooked
   * through the gap; the beam to the right ends at 1120, so that a cargo swings under it.
   */
  private static Simulation onTheBeam(Data data, double cargoX, double cargoY) {
    Simulation sim =
        data.match(
            List.of(beam("vänster", 1000, 1089), beam("höger", 1091, 1120)),
            List.of(new CargoDef("låda", cargoX, cargoY, 6, 5, 1)),
            new Point(0, -GRAVITY),
            1090,
            1020,
            90);
    step(sim, TETHER);
    return sim;
  }

  private static WallDef beam(String id, double from, double to) {
    return new WallDef(
        id,
        List.of(
            new Point(from, 1000),
            new Point(to, 1000),
            new Point(to, 1010),
            new Point(from, 1010)));
  }

  private static void hanging(Data data, double length, double stiffness, List<Measurement> out) {
    Simulation sim = onTheBeam(data, 1090, 946);
    for (int t = 0; t < 600; t++) {
      step(sim, PlayerInput.NONE);
    }
    double stretch = apart(sim) - length;
    double expected = 5 * GRAVITY / stiffness;
    out.add(
        Measurement.near(
            "Sträckning med en last på 5 hängande stilla",
            stretch,
            "e",
            expected,
            0.01,
            "FX_R04.24: vikten genom styvheten"));
    out.add(
        Measurement.near(
            "Vajerns drag som andel av brottgränsen, hängande",
            sim.view().tethers().get(0).tension(),
            "",
            5 * GRAVITY / data.tuning().value("tether.breakForce"),
            0.001,
            "FX_R04.24: lastens tyngd"));
  }

  private static void swinging(Data data, double length, List<Measurement> out) {
    Simulation sim = onTheBeam(data, 1150, 1025);
    for (int t = 0; t < 120; t++) {
      step(sim, PlayerInput.NONE);
    }
    double shipX = sim.view().ship(0).x();
    double widest = 0;
    List<Long> crossings = new ArrayList<>();
    boolean right = cargo(sim).x() > shipX;
    for (int t = 0; t < 1800; t++) {
      step(sim, PlayerInput.NONE);
      FreeBodyState c = cargo(sim);
      widest =
          Math.max(widest, Math.abs(Math.atan2(c.x() - shipX, sim.view().ship(0).y() - c.y())));
      boolean nowRight = c.x() > shipX;
      if (nowRight != right) {
        crossings.add(sim.tick());
        right = nowRight;
      }
    }
    double period = crossings.size() >= 4 ? (crossings.get(3) - crossings.get(1)) * DT : 0;
    double wide = 1 + widest * widest / 16 + 11 * Math.pow(widest, 4) / 3072;
    double expected = 2 * Math.PI * Math.sqrt(length / GRAVITY) * wide;
    out.add(Measurement.info("Svängens vidd åt vardera hållet", Math.toDegrees(widest), "°"));
    out.add(
        Measurement.near(
            "Svängningstid",
            period,
            "s",
            expected,
            0.03 * expected,
            "FX_R04.24: pendel med vajerns längd, för svängens vidd"));
  }

  private static void dragging(Data data, List<Measurement> out) {
    Simulation alone = data.match(List.of(), List.of(), new Point(0, 0), 500, 3000, 0);
    Simulation laden =
        data.match(
            List.of(),
            List.of(new CargoDef("låda", 425, 3000, 6, 5, 1)),
            new Point(0, 0),
            500,
            3000,
            0);
    step(laden, TETHER);
    double ship = laden.view().status(0).mass();
    for (int t = 0; t < 240; t++) {
      step(alone, THRUST);
      step(laden, THRUST);
    }
    double ratio = laden.view().ship(0).velocityX() / alone.view().ship(0).velocityX();
    out.add(Measurement.info("Skeppets massa", ship, "massa"));
    out.add(
        Measurement.near(
            "Fart med last genom fart utan, efter 2 s gas",
            ratio,
            "",
            ship / (ship + 5),
            0.05,
            "FX_R04.24: motorn drar båda massorna"));
  }

  /**
   * For cargo of 5 and of 20: the most slack, from 0 to 65 e in steps of 5, that a fighter at full
   * thrust, and with its afterburner, takes up without breaking the tether; and two yanks, one that
   * must break it and one that must not. The cargo lies behind the ship, where its jet also pushes
   * it back.
   */
  private static void breaking(Data data, double length, List<Measurement> out) {
    for (boolean burner : new boolean[] {false, true}) {
      for (double mass : new double[] {5, 20}) {
        double most = -1;
        for (double slack = 0; slack <= length - 15 + 1e-9; slack += 5) {
          if (!breaks(data, mass, length - slack, burner)) {
            most = slack;
          } else {
            break;
          }
        }
        out.add(
            Measurement.info(
                "Största slack som tas upp "
                    + (burner ? "med efterbrännare" : "med full gas")
                    + " utan brott, last "
                    + (int) mass,
                most,
                "e",
                "upp till " + (int) (length - 15) + " e prövat; -1 för inget"));
      }
    }
    out.add(
        Measurement.atLeast(
            "Brott vid ryck med 65 e slack och last 20",
            breaks(data, 20, 15, false) ? 1 : 0,
            "",
            1,
            "FX_R04.24: brottgräns"));
    out.add(
        Measurement.atMost(
            "Brott vid drag med 2 e slack och last 20",
            breaks(data, 20, length - 2, false) ? 1 : 0,
            "",
            0,
            "FX_R04.24: brottgräns"));
  }

  /**
   * Whether the tether breaks when a fighter at full thrust, or with its afterburner, takes up the
   * slack to a cargo.
   */
  private static boolean breaks(Data data, double mass, double gap, boolean burner) {
    Simulation sim =
        data.match(
            List.of(),
            List.of(new CargoDef("låda", 1000 - gap, 3000, 6, mass, 1)),
            new Point(0, 0),
            1000,
            3000,
            0,
            burner ? Ability.AFTERBURNER : Ability.NONE);
    step(sim, TETHER);
    for (int t = 0; t < 120; t++) {
      for (SimEvent event : step(sim, burner ? AFTERBURNER : THRUST)) {
        if (event instanceof SimEvent.TetherReleased released && released.broke()) {
          return true;
        }
      }
    }
    return false;
  }
}
