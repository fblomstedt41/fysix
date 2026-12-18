package net.force2dev.fysix2.lab;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.format.api.FormatVersion;
import net.force2dev.fysix2.format.api.FreeBodyDef;
import net.force2dev.fysix2.format.api.GravityPointDef;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.format.api.SpawnDef;
import net.force2dev.fysix2.format.api.TuningSet;
import net.force2dev.fysix2.format.api.WallDef;
import net.force2dev.fysix2.format.api.WormholeDef;
import net.force2dev.fysix2.format.api.ZoneDef;
import net.force2dev.fysix2.sim.api.Command;
import net.force2dev.fysix2.sim.api.FreeBodyState;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.SimEvent;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.sim.api.Simulations;
import net.force2dev.fysix2.sim.api.TickInput;

/**
 * How a level's world behaves (W5): drag, a gravity point's pull by distance, a zone's current, the
 * soft edge's push, and what fuel costs against what a sling gives; and W9b's wormholes.
 */
final class WorldScene implements Scene {

  private static LevelDef level(
      String edge,
      double drag,
      String fuel,
      List<FreeBodyDef> objects,
      List<GravityPointDef> points,
      List<ZoneDef> zones) {
    return new LevelDef(
        FormatVersion.LEVEL,
        "världen",
        40_000,
        40_000,
        List.of(),
        List.of(),
        objects,
        List.of(new SpawnDef(20_000, 20_000, 0)),
        new Point(0, 0),
        false,
        "",
        "",
        edge,
        drag,
        fuel,
        List.of("duel"),
        "none",
        LevelDef.DEFAULT_MIN_VIEW,
        LevelDef.DEFAULT_MAX_VIEW,
        points,
        List.of(),
        zones,
        List.of());
  }

  /** A level as it is, with the given wormholes (docs/adr/0115). */
  private static LevelDef withWormholes(LevelDef level, List<WormholeDef> wormholes) {
    return new LevelDef(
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

  private static void run(Simulation sim, int ticks, PlayerInput input) {
    for (int t = 0; t < ticks; t++) {
      sim.step(new TickInput(sim.tick(), List.of(input), List.of()), event -> {});
    }
  }

  @Override
  public SceneResult run(TuningSet tuning, Path assets) {
    List<Measurement> measurements = new ArrayList<>();

    // Drag: a stone at 300 e/s in a level that takes a fifth of the speed each second.
    Simulation dragged =
        Simulations.create(
            level(
                LevelDef.EDGE_WALL,
                0.2,
                LevelDef.FUEL_PLENTY,
                List.of(new FreeBodyDef("sten", 5_000, 30_000, 300, 0, 5, 10)),
                List.of(),
                List.of()),
            tuning,
            1);
    run(dragged, 120, PlayerInput.NONE);
    measurements.add(
        Measurement.near(
            "Motstånd 0,2: en sten i 300 e/s efter en sekund",
            dragged.view().freeBody(0).velocityX(),
            "e/s",
            300 * Math.exp(-0.2),
            1e-6,
            "FX_R04.16"));

    // A gravity point of strength 100 with a core of 50 and a reach of 1,000.
    Simulation point =
        Simulations.create(
            level(
                LevelDef.EDGE_WALL,
                0,
                LevelDef.FUEL_PLENTY,
                List.of(),
                List.of(new GravityPointDef("punkt", 10_000, 10_000, 50, 100, 1_000)),
                List.of()),
            tuning,
            1);
    double[][] distances = {{50, 100}, {100, 25}, {400, 100 / 64.0}, {900, 100 / 324.0 / 2}};
    for (double[] d : distances) {
      measurements.add(
          Measurement.near(
              "Gravitationspunkt 100 e/s², kärna 50, räckvidd 1 000: dragning på "
                  + Measurement.number(d[0])
                  + " e",
              point.view().gravityAt(10_000 + d[0], 10_000).length(),
              "e/s²",
              d[1],
              1e-9,
              "FX_R07.03.03"));
    }
    measurements.add(
        Measurement.near(
            "Gravitationspunkten: dragning bortom räckvidden",
            point.view().gravityAt(11_100, 10_000).length(),
            "e/s²",
            0,
            0,
            "FX_R07.03.03"));

    // A zone with a current of 100 e/s to the right and a drag of 1: a stone at rest is carried.
    Simulation current =
        Simulations.create(
            level(
                LevelDef.EDGE_WALL,
                0,
                LevelDef.FUEL_PLENTY,
                List.of(new FreeBodyDef("sten", 5_000, 30_000, 0, 0, 5, 10)),
                List.of(),
                List.of(
                    new ZoneDef(
                        "ström",
                        List.of(
                            new Point(0, 25_000),
                            new Point(40_000, 25_000),
                            new Point(40_000, 35_000),
                            new Point(0, 35_000)),
                        new Point(0, 0),
                        1,
                        new Point(100, 0),
                        0,
                        false))),
            tuning,
            1);
    run(current, 120 * 3, PlayerInput.NONE);
    measurements.add(
        Measurement.near(
            "Zon med ström 100 e/s och motstånd 1: en sten i vila efter tre sekunder",
            current.view().freeBody(0).velocityX(),
            "e/s",
            100 * (1 - Math.exp(-3)),
            1e-6,
            "FX_R07.03.09"));

    // The soft edge: a stone flying out at 200 e/s is turned back.
    Simulation edge =
        Simulations.create(
            level(
                LevelDef.EDGE_SOFT,
                0,
                LevelDef.FUEL_PLENTY,
                List.of(new FreeBodyDef("sten", 39_900, 30_000, 200, 0, 5, 10)),
                List.of(),
                List.of()),
            tuning,
            1);
    double farthest = 0;
    for (int t = 0; t < 120 * 10; t++) {
      run(edge, 1, PlayerInput.NONE);
      farthest = Math.max(farthest, edge.view().freeBody(0).x() - 40_000);
    }
    measurements.add(
        Measurement.guide(
            "Mjuk kant: längst ut för en sten i 200 e/s",
            farthest,
            "e",
            200 / Math.sqrt(tuning.value("edge.softPush")),
            0.05,
            "fart delad med roten ur edge.softPush"));
    measurements.add(
        Measurement.atLeast(
            "Mjuk kant: stenen är tillbaka inne på banan efter tio sekunder",
            edge.view().freeBody(0).x() <= 40_000 ? 1 : 0,
            "",
            1,
            "FX_R07.05"));

    // Fuel against the sling: what the engine gives per unit of fuel, and what a sling gives free.
    double rate = tuning.value("fuel.engineRate");
    double perUnit = tuning.value("ship.thrustAccel") / rate;
    measurements.add(
        Measurement.info("Motorn: fart per bränsleenhet, full gas", perUnit, "e/s per enhet"));
    measurements.add(
        Measurement.info(
            "Knapp tank (jagarens 100 gånger fuel.scarceShare): fart den räcker till",
            100 * tuning.value("fuel.scarceShare") * perUnit,
            "e/s",
            "FX_R03.09: slungan ska vara billigast"));
    Track sling = SlingshotScene.bestPass(tuning, 250);
    measurements.add(
        Measurement.info(
            "Slungmånen, infart 250 e/s: fart vunnen utan bränsle",
            sling.exitSpeed - 250,
            "e/s",
            "motorn skulle ha tagit "
                + Measurement.number((sling.exitSpeed - 250) / perUnit)
                + " bränsleenheter"));

    // A wormhole (FX_R07.03.15): a stone at 300 e/s, 20 e off the centre line of a mouth of
    // radius 50, comes out at its pair of radius 25 as fast as it went in, and only once.
    Simulation hole =
        Simulations.create(
            withWormholes(
                level(
                    LevelDef.EDGE_WALL,
                    0,
                    LevelDef.FUEL_PLENTY,
                    List.of(new FreeBodyDef("sten", 9_700, 30_020, 300, 0, 5, 10)),
                    List.of(),
                    List.of()),
                List.of(
                    new WormholeDef("in", 10_000, 30_000, 50, "ut"),
                    new WormholeDef("ut", 30_000, 10_000, 25, "in"))),
            tuning,
            1);
    int passes = 0;
    for (int t = 0; t < 120 * 2; t++) {
      List<SimEvent> events = new ArrayList<>();
      hole.step(new TickInput(hole.tick(), List.of(PlayerInput.NONE), List.of()), events::add);
      passes += (int) events.stream().filter(SimEvent.WentThrough.class::isInstance).count();
    }
    FreeBodyState out = hole.view().freeBody(0);
    measurements.add(
        Measurement.near(
            "Maskhål: farten ut för en sten in i 300 e/s",
            Math.hypot(out.velocityX(), out.velocityY()),
            "e/s",
            300,
            1e-9,
            "FX_R07.03.15"));
    measurements.add(
        Measurement.near(
            "Maskhål: stenens avstånd från parets mittlinje, in 20 e från mynningens (radie 50"
                + " mot 25)",
            out.y() - 10_000,
            "e",
            10,
            1e-9,
            "FX_R07.03.15"));
    measurements.add(
        Measurement.near("Maskhål: passager på två sekunder", passes, "", 1, 0, "FX_R07.03.15"));

    // A wall that wears (FX_R07.07): a block of seghet 25, its pieces 16 e square. A stone of mass
    // 50 at 400 e/s strikes it 320 e/s over the threshold, 160 of harm: one piece breaks off. At
    // 70 e/s, under the threshold, none. A blast at its face breaks the pieces near it.
    measurements.add(
        Measurement.near(
            "Nött vägg: bitar en sten i 400 e/s bryter loss (seghet 25)",
            brokenBy(tuning, 400, null),
            "",
            1,
            0,
            "FX_R07.07"));
    measurements.add(
        Measurement.near(
            "Nött vägg: bitar en sten i 70 e/s bryter loss, under tröskeln",
            brokenBy(tuning, 70, null),
            "",
            0,
            0,
            "FX_R07.07"));
    measurements.add(
        Measurement.info(
            "Nött vägg: bitar en smäll med stöten 2500 och räckvidden 250 bryter loss vid väggen",
            brokenBy(tuning, 0, new Command.Explode(20_200, 20_000, 2500, 250)),
            "",
            "skadan avtar till noll på en fjärdedel av räckvidden, som för ett skepp"));

    return new SceneResult(
        "varlden",
        "Banans värld",
        "Det som W5 lade till i banan (`docs/adr/0052`, `0054`): motstånd över hela banan, en"
            + " gravitationspunkt som drar med kvadraten på avståndet och tonar ut sista femtedelen,"
            + " en zon som för med sig det som ligger i den, den mjuka kanten som vänder tillbaka,"
            + " och vad bränsle kostar mot vad en slunga ger. Och W9b:s maskhål (`0115`): det"
            + " som når en mynning kommer ut vid paret, lika fort, en gång. Och den nötbara väggen"
            + " (`0116`): vad en hård stöt och en smäll bryter loss.",
        measurements,
        List.of());
  }

  /**
   * How many pieces of a wall that wears, seghet 25, with its face at x 20 200, a stone of mass 50
   * flying straight at it breaks off in two seconds, or a blast at the start.
   */
  private static int brokenBy(TuningSet tuning, double speed, Command blast) {
    WallDef wall =
        new WallDef(
            "klippa",
            List.of(
                new Point(20_208, 19_904),
                new Point(20_400, 19_904),
                new Point(20_400, 20_096),
                new Point(20_208, 20_096)),
            new WallDef.Material(1, 1, 1, 25));
    List<FreeBodyDef> stone =
        speed > 0 ? List.of(new FreeBodyDef("sten", 20_000, 20_000, speed, 0, 5, 50)) : List.of();
    Simulation sim =
        Simulations.create(
            new LevelDef(
                FormatVersion.LEVEL,
                "slitage",
                40_000,
                40_000,
                List.of(wall),
                List.of(),
                stone,
                List.of(new SpawnDef(10_000, 10_000, 0)),
                new Point(0, 0),
                false),
            tuning,
            1);
    int broken = 0;
    for (int t = 0; t < 120 * 2; t++) {
      List<SimEvent> events = new ArrayList<>();
      List<Command> commands = t == 0 && blast != null ? List.of(blast) : List.of();
      sim.step(new TickInput(sim.tick(), List.of(PlayerInput.NONE), commands), events::add);
      broken += (int) events.stream().filter(SimEvent.BrokeOff.class::isInstance).count();
    }
    return broken;
  }
}
