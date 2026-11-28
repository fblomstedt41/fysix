package net.force2dev.fysix2.sim;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import net.force2dev.fysix2.format.api.Formats;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.TuningSet;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.sim.api.Simulations;
import net.force2dev.fysix2.testkit.Krav;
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
  @Krav("FX_R07.09")
  void aStartPointInsideOrTouchingAWallIsAnError() {
    assertOneProblem(base().spawn(1200, 1200, 0).build(), "spawns[0]: inside or touching a wall");
    // The ship's radius is 6: 3 e outside the block's edge is still touching.
    assertOneProblem(base().spawn(997, 1200, 0).build(), "spawns[0]: inside or touching a wall");
  }

  @Test
  @Krav("FX_R07.09")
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
  @Krav("FX_R07.09")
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
}
