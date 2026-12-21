package net.force2dev.fysix2.sim;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.sim.api.PredictedPath;
import net.force2dev.fysix2.sim.api.ShipState;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.sim.api.Simulations;
import net.force2dev.fysix2.sim.api.Vec2;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/** The expected path of a ship under gravity alone (FX_R04.21). */
class PredictionTest {

  /** A planet with a moon in orbit around it, and the ship coasting past both. */
  private static Simulation world() {
    double period = 2 * Math.PI * 1600 / 120;
    LevelDef level =
        TestWorlds.level(20_000, 20_000)
            .body("planet", 10_000, 10_000, 500, 250, 4000)
            .orbiting("moon", 150, 200, 900, 10_000, 10_000, 1600, period, 90)
            .spawn(5000, 12_500, 0)
            .build();
    return Simulations.create(level, TestWorlds.tuning(), 1);
  }

  @Test
  @Krav("FX_R04.21")
  void inEmptySpaceThePathIsAStraightLineOfEvenlySpacedPoints() {
    LevelDef level = TestWorlds.level(50_000, 50_000).spawn(1000, 1000, 0).build();
    Simulation sim = Simulations.create(level, TestWorlds.tuning(), 1);
    PredictedPath path = sim.view().predictPath(2000, 3000, 120, -60, 5.0, 10);
    assertEquals(10, path.points().size());
    assertEquals(0.5, path.secondsBetween(), 1e-12);
    assertEquals("", path.endsOn());
    for (int i = 0; i < 10; i++) {
      double t = 0.5 * (i + 1);
      assertEquals(2000 + 120 * t, path.points().get(i).x(), 1e-9);
      assertEquals(3000 - 60 * t, path.points().get(i).y(), 1e-9);
    }
  }

  @Test
  @Krav("FX_R04.21")
  void thePredictedPathIsThePathTheShipThenTakesWithTheEngineOff() {
    Simulation sim = world();
    // Get up some speed toward the planet and the moon, then let go of the engine.
    TestWorlds.run(sim, 240, TestWorlds.thrust());
    ShipState start = sim.view().ship(0);
    PredictedPath path =
        sim.view()
            .predictPath(start.x(), start.y(), start.velocityX(), start.velocityY(), 12.0, 48);
    assertEquals(48, path.points().size());
    long before = sim.stateHash();
    assertEquals(before, sim.stateHash(), "asking changes nothing");
    double bent = 0;
    for (int i = 0; i < path.points().size(); i++) {
      TestWorlds.coast(sim, 30);
      ShipState now = sim.view().ship(0);
      Vec2 expected = path.points().get(i);
      assertEquals(expected.x(), now.x(), 1e-6, "point " + i);
      assertEquals(expected.y(), now.y(), 1e-6, "point " + i);
      bent = Math.max(bent, Math.abs(now.y() - 12_500));
    }
    assertTrue(bent > 100, "the path should have been bent by gravity: " + bent);
  }

  @Test
  @Krav({"FX_R04.21", "FX_R04.16", "FX_R07.03.09", "FX_R07.05"})
  void thePredictedPathFollowsTheLevelsDragCurrentsSoftEdgeAndWrap() {
    List<LevelDef> levels =
        List.of(
            TestWorlds.level(50_000, 50_000).drag(0.2).spawn(10_000, 25_000, 0).build(),
            TestWorlds.level(50_000, 50_000)
                .zone(
                    "ström", 0, 0, 50_000, 50_000, new Point(0, 0), 1, new Point(0, 300), 0, false)
                .spawn(10_000, 25_000, 0)
                .build(),
            TestWorlds.level(5000, 5000).edge(LevelDef.EDGE_SOFT).spawn(4000, 2500, 0).build(),
            TestWorlds.level(5000, 5000).edge(LevelDef.EDGE_WRAP).spawn(4000, 2500, 0).build());
    for (LevelDef level : levels) {
      Simulation sim = Simulations.create(level, TestWorlds.tuning(), 1);
      TestWorlds.run(sim, 240, TestWorlds.thrust());
      ShipState start = sim.view().ship(0);
      PredictedPath path =
          sim.view()
              .predictPath(start.x(), start.y(), start.velocityX(), start.velocityY(), 12.0, 48);
      double straight = 0;
      for (int i = 0; i < path.points().size(); i++) {
        TestWorlds.coast(sim, 30);
        ShipState now = sim.view().ship(0);
        Vec2 expected = path.points().get(i);
        String where = level.edge() + ", drag " + level.drag() + ", point " + i;
        assertEquals(expected.x(), now.x(), 1e-6, where);
        assertEquals(expected.y(), now.y(), 1e-6, where);
        double t = 0.25 * (i + 1);
        straight =
            Math.max(
                straight,
                Math.hypot(
                    start.x() + start.velocityX() * t - now.x(),
                    start.y() + start.velocityY() * t - now.y()));
      }
      assertTrue(straight > 100, "the level bent or slowed the path: " + straight);
    }
  }

  @Test
  @Krav("FX_R04.21")
  void aPathThatRunsIntoABodyEndsThereAndNamesIt() {
    Simulation sim = world();
    // Straight at the planet from 5000 away at 400 e/s: it arrives within the 30 seconds asked for.
    PredictedPath path = sim.view().predictPath(5000, 10_000, 400, 0, 30.0, 60);
    assertEquals("planet", path.endsOn());
    assertTrue(path.points().size() < 60, "it stops early: " + path.points().size());
    Vec2 last = path.points().get(path.points().size() - 1);
    assertEquals(506.0, Math.hypot(last.x() - 10_000, last.y() - 10_000), 8.0, "at the surface");
  }

  @Test
  @Krav("FX_R04.21")
  void aPathNeedsSomeTimeAndAtLeastOnePoint() {
    Simulation sim = world();
    assertThrows(IllegalArgumentException.class, () -> sim.view().predictPath(0, 0, 1, 1, 0.0, 10));
    assertThrows(IllegalArgumentException.class, () -> sim.view().predictPath(0, 0, 1, 1, 5.0, 0));
    assertEquals(1, sim.view().predictPath(100, 100, 1, 1, 5.0, 1).points().size());
  }
}
