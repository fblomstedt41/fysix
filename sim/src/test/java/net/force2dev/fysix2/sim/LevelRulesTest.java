package net.force2dev.fysix2.sim;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.format.api.Formats;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.PadDef;
import net.force2dev.fysix2.format.api.TuningSet;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.sim.api.Simulations;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

class LevelRulesTest {

  private static TestWorlds.Builder base() {
    return TestWorlds.level(4000, 4000)
        .box("block", 1000, 1000, 1400, 1400)
        .body("planet", 3000, 3000, 300, 250, 1500);
  }

  private static void assertOneProblem(LevelDef level, String expected) {
    List<String> problems = Simulations.check(level, TestWorlds.tuning(), 1);
    assertEquals(1, problems.size(), problems.toString());
    assertTrue(problems.get(0).contains(expected), problems.toString());
    IllegalArgumentException error =
        assertThrows(
            IllegalArgumentException.class,
            () -> Simulations.create(level, TestWorlds.tuning(), 1));
    assertTrue(error.getMessage().contains(expected), error.getMessage());
  }

  @Test
  @Krav("FX_R07.09")
  void aPlayableLevelHasNoProblems() {
    LevelDef level = base().spawn(500, 500, 0).build();
    assertEquals(List.of(), Simulations.check(level, TestWorlds.tuning(), 1));
  }

  @Test
  @Krav({"FX_R07.09", "FX_R18.08"})
  void aStartPointInsideOrTouchingAWallIsAnError() {
    assertOneProblem(base().spawn(1200, 1200, 0).build(), "spawns[0]: inside or touching a wall");
    // The ship's radius is 6: 3 e outside the block's edge is still touching.
    assertOneProblem(base().spawn(997, 1200, 0).build(), "spawns[0]: inside or touching a wall");
  }

  @Test
  @Krav({"FX_R07.09", "FX_R04.19"})
  void aStartPointInTheWallRoundTheFieldOrInAPadIsAnError() {
    // The game puts a wall round a field whose edge is a wall, and a slab under each pad; the check
    // did not see them (flight lab W6, round 2, B4).
    assertOneProblem(
        TestWorlds.level(4000, 4000).spawn(3, 2000, 0).build(),
        "spawns[0]: inside or touching a wall");
    TestWorlds.Builder padded =
        TestWorlds.level(4000, 4000).pad("plattan", 2000, 1000, 200, -1, PadDef.FUEL);
    assertOneProblem(padded.spawn(2000, 1003, 90).build(), "spawns[0]: inside or touching a wall");
    // A radius from the frame, and standing on the pad, are no problem.
    assertEquals(
        List.of(),
        Simulations.check(
            TestWorlds.level(4000, 4000).spawn(6, 2000, 0).build(), TestWorlds.tuning(), 1));
    assertEquals(
        List.of(),
        Simulations.check(
            TestWorlds.level(4000, 4000)
                .pad("plattan", 2000, 1000, 200, -1, PadDef.FUEL)
                .spawn(2000, 1006, 90)
                .build(),
            TestWorlds.tuning(),
            1));
    // Where the edge wraps or is soft, there is no wall round the field.
    for (String edge : List.of(LevelDef.EDGE_WRAP, LevelDef.EDGE_SOFT)) {
      assertEquals(
          List.of(),
          Simulations.check(
              TestWorlds.level(4000, 4000).edge(edge).spawn(3, 2000, 0).build(),
              TestWorlds.tuning(),
              1),
          edge);
    }
  }

  @Test
  @Krav({"FX_R07.09", "FX_R18.08"})
  void aStartPointInsideABodyIsAnError() {
    List<String> problems =
        Simulations.check(base().spawn(3000, 3100, 0).build(), TestWorlds.tuning(), 1);
    assertTrue(
        problems.get(0).contains("spawns[0]: inside the body 'planet'"), problems.toString());
  }

  @Test
  @Krav("FX_R07.09")
  void aStartPointWhereGravityBeatsTheEngineIsAnError() {
    // 320 e from the centre the pull is 250 * (300/320)² = 220 e/s², more than the engine's 200.
    assertOneProblem(base().spawn(3320, 3000, 0).build(), "stronger than the ship's engine");
    // 400 e out it is 141 e/s²: playable.
    assertEquals(
        List.of(), Simulations.check(base().spawn(3400, 3000, 0).build(), TestWorlds.tuning(), 1));
  }

  @Test
  @Krav("FX_R07.09")
  void aStartPointInTheWayOfAMovingBodyIsAnError() {
    LevelDef level =
        TestWorlds.level(4000, 4000)
            .orbiting("moon", 100, 0, 200, 2000, 2000, 800, 30, 0)
            .spawn(2000, 2850, 0)
            .build();
    assertOneProblem(level, "spawns[0]: in the path of the body 'moon'");
  }

  @Test
  @Krav("FX_R07.09")
  void aStartPointOutsideTheFieldAndTooFewStartPointsAreErrors() {
    assertOneProblem(base().spawn(-10, 500, 0).build(), "spawns[0]: outside the playing field");
    List<String> problems =
        Simulations.check(base().spawn(500, 500, 0).build(), TestWorlds.tuning(), 2);
    assertEquals(1, problems.size(), problems.toString());
    assertTrue(problems.get(0).contains("1 start points but 2 are needed"), problems.toString());
  }

  @Test
  void aLooseObjectStartingInsideAWallIsAnError() {
    assertOneProblem(
        base().spawn(500, 500, 0).free("stone", 1200, 1200, 0, 0, 5).build(),
        "freeBodies[stone]: inside or touching a wall");
  }

  @Test
  @Krav({"FX_R07.09", "FX_R18.07"})
  void theShippedFlightLabLevelIsPlayableWithTheShippedTuning() throws IOException {
    Path assets = Path.of("..", "assets");
    LevelDef level;
    TuningSet tuning;
    try (InputStream in = Files.newInputStream(assets.resolve("levels/flyglabb.json"))) {
      level = Formats.readLevel(in, "flyglabb.json");
    }
    try (InputStream in = Files.newInputStream(assets.resolve("data/tuning.json"))) {
      tuning = Formats.readTuning(in, "tuning.json");
    }
    assertEquals(List.of(), Simulations.check(level, tuning, 1));
    Simulation sim = Simulations.create(level, tuning, 1);
    // The stone was placed in a circular orbit around "hemma": a minute later it still is.
    for (int i = 0; i < 120 * 60; i++) {
      TestWorlds.step(sim);
    }
    double fromHome =
        Math.hypot(sim.view().freeBody(0).x() - 2500, sim.view().freeBody(0).y() - 4000);
    assertEquals(600.0, fromHome, 30.0);
  }

  @Test
  @Krav({"FX_R04.19", "FX_R07.05"})
  void whereTheEdgeWrapsAFloorWithOpenSkyAcrossTheSeamIsAnError() {
    // A cave floor along the bottom edge: a ship flying out at the top would come in inside it.
    LevelDef floor =
        TestWorlds.level(4000, 4000)
            .edge("wrap")
            .box("floor", 0, 0, 4000, 200)
            .spawn(2000, 2000, 0)
            .build();
    assertOneProblem(
        floor, "a ship: what leaves through the top at x = 0 comes in inside a wall at the bottom");
    // The same along the left edge, the other way round.
    LevelDef side =
        TestWorlds.level(4000, 4000)
            .edge("wrap")
            .box("side", 3800, 0, 4000, 4000)
            .spawn(2000, 2000, 0)
            .build();
    assertOneProblem(
        side, "a ship: what leaves through the left at y = 0 comes in inside a wall at the right");
  }

  @Test
  @Krav({"FX_R04.19", "FX_R07.05"})
  void whereTheEdgeWrapsAShaftWhoseWallsGoOnAcrossTheSeamIsNoProblem() {
    LevelDef shaft =
        TestWorlds.level(4000, 4000)
            .edge("wrap")
            .box("left", 0, 0, 1500, 4000)
            .box("right", 2500, 0, 4000, 4000)
            .spawn(2000, 2000, 0)
            .build();
    assertEquals(List.of(), Simulations.check(shaft, TestWorlds.tuning(), 1));
    LevelDef walled =
        TestWorlds.level(4000, 4000).box("floor", 0, 0, 4000, 200).spawn(2000, 2000, 0).build();
    assertEquals(
        List.of(),
        Simulations.check(walled, TestWorlds.tuning(), 1),
        "an edge that does not wrap has no seam");
  }

  @Test
  @Krav({"FX_R04.19", "FX_R07.05"})
  void aSeamIsJudgedAlongItsWholeLengthWhereverItsSidesDiffer() {
    // A wall on the bottom edge from 1,000 to 2,000 and one on the top edge from 1,500 to 2,500:
    // out at the top from 996 comes in inside the lower wall, and out at the bottom from 2,007
    // inside the upper one. Each place is judged, also after the seam has passed a wall's edge.
    LevelDef level =
        TestWorlds.level(4000, 4000)
            .edge("wrap")
            .box("nere", 1000, 0, 2000, 300)
            .box("uppe", 1500, 3700, 2500, 4000)
            .spawn(3000, 2000, 0)
            .build();
    assertEquals(
        List.of(
            "a ship: what leaves through the top at x = 996 comes in inside a wall at the bottom",
            "a ship: what leaves through the bottom at x = 2007 comes in inside a wall at the top"),
        Simulations.check(level, TestWorlds.tuning(), 1));
  }

  @Test
  @Krav({"FX_R04.19", "FX_R07.05"})
  void aLooseObjectIsCheckedAcrossTheSeamWithItsOwnSize() {
    // A ledge 30 e above the bottom edge: a ship of radius 6 comes in under it, a stone of 50 not.
    LevelDef level =
        TestWorlds.level(4000, 4000)
            .edge("wrap")
            .box("ledge", 1000, 30, 1100, 60)
            .free("sten", 3000, 2000, 0, 0, 50)
            .spawn(2000, 2000, 0)
            .build();
    assertOneProblem(
        level,
        "freeBodies[sten]: what leaves through the top at x = 975 comes in inside a wall at the"
            + " bottom");
  }

  @Test
  @Krav("FX_R09.05")
  void aRaceGateWhoseCentreIsInAWallIsAnErrorSinceRacersComeBackThere() {
    LevelDef level =
        base()
            .modes("race")
            .gate("g1", 1, 1200, 1200, 0, 600)
            .gate("g2", 2, 500, 2000, 0, 300)
            .spawn(500, 500, 0)
            .build();
    assertOneProblem(level, "gates[g1] (where a racer comes back): inside or touching a wall");
  }

  @Test
  @Krav({"FX_R09.05", "FX_R07.09"})
  void aRaceGateNeedsRoomForAPushedRacerAndAnEngineThatCanLeave() {
    // 15 e from the block's side: room for one racer, but not for one already there and pushed
    // two radii aside (flight lab W5, round 2, D2).
    LevelDef near =
        base().modes("race").gate("g1", 1, 1415, 1200, 0, 100).spawn(500, 500, 0).build();
    assertOneProblem(near, "gates[g1] (where a racer comes back): inside or touching a wall");
    // 320 e from the planet's centre the pull is 220 e/s², more than the engine's 200 (D3).
    LevelDef pulled =
        base().modes("race").gate("g1", 1, 3320, 3000, 90, 100).spawn(500, 500, 0).build();
    assertOneProblem(pulled, "gates[g1] (where a racer comes back): gravity here is 220 e/s²");
  }

  @Test
  @Tag("timed")
  @Krav({"FX_R04.19", "FX_R07.05"})
  void theSeamsOfTheLargestWrappingLevelAreCheckedInAMomentWhateverItHolds() {
    // The architecture review's slow cases: 200,000 e each way, a thousand walls, and loose
    // objects as small as half an e. Asking every wall at every place took 29 s (W5, rounds 2 and
    // 3, D4).
    TestWorlds.Builder builder = TestWorlds.level(200_000, 200_000).edge("wrap");
    for (int i = 0; i < 1000; i++) {
      double x = 2000 + (i % 40) * 4900;
      double y = 2000 + (i / 40) * 7800;
      builder.box("vägg-" + i, x, y, x + 800, y + 300);
    }
    double[] radii = {0.5, 1, 2, 5, 25};
    for (int i = 0; i < radii.length; i++) {
      builder.free("sten-" + i, 3000 + i * 1000, 199_000, 0, 0, radii[i]);
    }
    // A floor along the bottom edge: the seam check must still find it.
    LevelDef level = builder.box("golv", 0, 0, 200_000, 100).spawn(100_000, 100_000, 0).build();
    List<String> problems =
        assertTimeoutPreemptively(
            java.time.Duration.ofSeconds(2),
            () -> Simulations.check(level, TestWorlds.tuning(), 1));
    assertEquals(6, problems.size(), problems.toString());
    assertTrue(
        problems.get(0).startsWith("a ship: what leaves through the top at x = 0"),
        problems.toString());
  }

  @Test
  @Krav({"FX_R04.19", "FX_R07.05"})
  void aSmallObjectIsJudgedAlongTheWholeSeamToo() {
    // An object of radius 1 is tried at places 1 e apart, no nearer than its radius: whether a
    // place is inside a wall must still follow the walls the seam passes through.
    LevelDef level =
        TestWorlds.level(4000, 4000)
            .edge("wrap")
            .box("nere", 1000, 0, 2000, 300)
            .box("uppe", 1500, 3700, 2500, 4000)
            .free("korn", 3000, 3000, 0, 0, 1)
            .spawn(3000, 2000, 0)
            .build();
    List<String> problems = Simulations.check(level, TestWorlds.tuning(), 1);
    assertTrue(
        problems.contains(
            "freeBodies[korn]: what leaves through the bottom at x = 2001 comes in inside a wall"
                + " at the top"),
        problems.toString());
  }

  @Test
  @Tag("timed")
  @Krav({"FX_R04.22", "FX_R19.05"})
  void aWallOfLongSlantingEdgesAcrossTheLargestFieldIsCheckedWithoutFillingTheGrid() {
    // 400 corners zigzagging from one corner of a 200,000 e field to the other: listed in every
    // cell of its bounding box, each edge filled the whole grid, and the check ran out of memory
    // (architecture review W5, round 3, D7).
    List<Double> corners = new ArrayList<>();
    for (int k = 0; k < 200; k++) {
      corners.add(0.0);
      corners.add(1000.0 + k * 10);
      corners.add(200_000.0);
      corners.add(199_000.0 - k * 10);
    }
    double[] xy = new double[corners.size()];
    for (int i = 0; i < xy.length; i++) {
      xy[i] = corners.get(i);
    }
    LevelDef level =
        TestWorlds.level(200_000, 200_000).wall("sicksack", xy).spawn(500, 100_000, 0).build();
    List<String> problems =
        assertTimeoutPreemptively(
            java.time.Duration.ofSeconds(5),
            () -> Simulations.check(level, TestWorlds.tuning(), 1));
    assertTrue(problems.stream().noneMatch(p -> p.contains("Memory")), problems.toString());
  }

  @Test
  @Krav("FX_R19.05")
  void aMatchWithAWeaponWithoutANameIsRefusedNamingItAndTheCheckDoesNotThrow() {
    // The format refuses such a weapon in a file; made in memory, it made the check throw
    // (architecture review W6, N5).
    net.force2dev.fysix2.format.api.WeaponDef nameless =
        new net.force2dev.fysix2.format.api.WeaponDef(
            net.force2dev.fysix2.format.api.FormatVersion.WEAPON,
            null,
            600,
            6,
            0.05,
            1.5,
            10,
            0.0005,
            3,
            1,
            4,
            0,
            12);
    LevelDef level = TestWorlds.level(4000, 4000).spawn(500, 500, 0).spawn(3500, 500, 0).build();
    List<String> problems =
        Simulations.check(
            new net.force2dev.fysix2.sim.api.MatchSetup(
                level,
                TestWorlds.tuning(),
                TestWorlds.modern(),
                List.of(nameless, TestWorlds.cannon()),
                List.of(
                    new net.force2dev.fysix2.sim.api.Pilot(TestWorlds.fighter(), 0, 3),
                    new net.force2dev.fysix2.sim.api.Pilot(TestWorlds.fighter(), 1, 3)),
                0L));
    assertEquals(List.of("weapons[0].id: must not be empty"), problems);
  }
}
