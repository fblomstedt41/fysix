package net.force2dev.fysix2.sim;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import net.force2dev.fysix2.format.api.BodyDef;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.sim.api.Command;
import net.force2dev.fysix2.sim.api.FreeBodyState;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.sim.api.Simulations;
import net.force2dev.fysix2.sim.api.TickInput;
import net.force2dev.fysix2.sim.api.Vec2;
import net.force2dev.fysix2.sim.api.WorldView;
import net.force2dev.fysix2.testkit.Krav;
import net.force2dev.fysix2.testkit.Props;
import org.junit.jupiter.api.Test;

class GravityTest {

  private static Simulation world(LevelDef level) {
    return Simulations.create(level, TestWorlds.tuning(), 1);
  }

  /** A world with one body at (10000, 10000): radius 300, surface gravity 80, range 1500. */
  private static WorldView oneBody(double falloff) {
    LevelDef level =
        TestWorlds.level(20000, 20000)
            .body(new BodyDef("p", 10000, 10000, 300, 80, falloff, 1500, null, 0))
            .spawn(100, 100, 0)
            .build();
    return world(level).view();
  }

  private static double pullAt(double falloff, double distance) {
    return oneBody(falloff).gravityAt(10000 + distance, 10000).length();
  }

  @Test
  @Krav({"FX_R04.05", "FX_R07.03.01"})
  void pullFollowsSurfaceGravityRadiusAndFalloff() {
    // Inside the first four fifths of the range the formula applies without fading.
    assertEquals(80.0, pullAt(2, 300), 1e-9);
    assertEquals(80.0 * 0.25, pullAt(2, 600), 1e-9);
    assertEquals(80.0 * 0.5, pullAt(1, 600), 1e-9);
    assertEquals(80.0, pullAt(0, 600), 1e-9);
    assertEquals(80.0 / 27.0, pullAt(3, 900), 1e-9);
  }

  @Test
  @Krav("FX_R04.05")
  void pullPointsAtTheBody() {
    LevelDef level =
        TestWorlds.level(4000, 4000)
            .body("p", 2000, 2000, 300, 80, 1500)
            .spawn(100, 100, 0)
            .build();
    Vec2 right = world(level).view().gravityAt(2600, 2000);
    Vec2 below = world(level).view().gravityAt(2000, 1400);
    assertTrue(right.x() < 0 && Math.abs(right.y()) < 1e-12, right.toString());
    assertTrue(below.y() > 0 && Math.abs(below.x()) < 1e-12, below.toString());
  }

  @Test
  @Krav({"FX_R04.07", "FX_R04.08", "FX_R18.08"})
  void pullNeverExceedsSurfaceGravityAndFadesSmoothlyToZero() {
    Props.forAll(
        40,
        7L,
        random -> {
          WorldView view = oneBody(random.nextDouble(0, 3));
          double previous = Double.POSITIVE_INFINITY;
          for (double distance = 0.5; distance <= 1600; distance += 0.5) {
            double pull = view.gravityAt(10000 + distance, 10000).length();
            assertTrue(pull <= 80.0 + 1e-9, "pull " + pull + " exceeds surface gravity");
            assertTrue(pull <= previous + 1e-9, "pull grows with distance at " + distance);
            if (previous != Double.POSITIVE_INFINITY) {
              assertTrue(previous - pull < 1.0, "pull jumps at " + distance);
            }
            previous = pull;
          }
        });
    assertEquals(0.0, pullAt(2, 1500), 0.0);
    assertEquals(0.0, pullAt(2, 1500.0001), 0.0);
    assertTrue(pullAt(2, 1499.9) < 1e-4);
    assertTrue(pullAt(2, 1200) > 0, "the fade starts at four fifths of the range");
  }

  @Test
  @Krav("FX_R04.09")
  void pullFromSeveralBodiesIsAdded() {
    LevelDef both =
        TestWorlds.level(6000, 4000)
            .body("a", 1500, 2000, 300, 80, 1500)
            .body("b", 3500, 2000, 200, 120, 1500)
            .spawn(100, 100, 0)
            .build();
    LevelDef onlyA =
        TestWorlds.level(6000, 4000)
            .body("a", 1500, 2000, 300, 80, 1500)
            .spawn(100, 100, 0)
            .build();
    LevelDef onlyB =
        TestWorlds.level(6000, 4000)
            .body("b", 3500, 2000, 200, 120, 1500)
            .spawn(100, 100, 0)
            .build();
    Vec2 sum = world(both).view().gravityAt(2400, 2300);
    Vec2 a = world(onlyA).view().gravityAt(2400, 2300);
    Vec2 b = world(onlyB).view().gravityAt(2400, 2300);
    assertEquals(a.x() + b.x(), sum.x(), 1e-12);
    assertEquals(a.y() + b.y(), sum.y(), 1e-12);
  }

  @Test
  @Krav("FX_R04.06")
  void objectsFallAlikeWhateverTheirMass() {
    LevelDef level =
        TestWorlds.level(6000, 6000)
            .body("p", 3000, 3000, 300, 80, 2500)
            .free("light", 3000, 4000, 0, 0, 5, 1)
            .free("heavy", 4000, 3000, 0, 0, 5, 5000)
            .spawn(100, 100, 0)
            .build();
    Simulation sim = world(level);
    TestWorlds.coast(sim, 240);
    FreeBodyState light = sim.view().freeBody(0);
    FreeBodyState heavy = sim.view().freeBody(1);
    // Both started 1000 e from the centre; they must have fallen equally far.
    assertEquals(4000 - light.y(), 4000 - heavy.x(), 1e-9);
    assertTrue(4000 - light.y() > 1.0, "the objects should have fallen");
    assertEquals(1.0, light.mass(), 0.0);
    assertEquals(5000.0, heavy.mass(), 0.0);
  }

  @Test
  @Krav("FX_R04.06")
  void theShipHasItsOwnGravityFactor() {
    LevelDef level =
        TestWorlds.level(6000, 6000)
            .body("p", 3000, 3000, 300, 80, 2500)
            .free("stone", 4000, 3000, 0, 0, 5)
            .spawn(3000, 4000, 0)
            .build();
    Simulation normal = Simulations.create(level, TestWorlds.tuning(), 1);
    Simulation halved =
        Simulations.create(level, TestWorlds.tuning().with("gravity.shipFactor", 0.5), 1);
    TestWorlds.coast(normal, 1);
    TestWorlds.coast(halved, 1);
    double pull = normal.view().gravityAt(3000, 4000).length();
    assertEquals(-pull / 120, normal.view().ship(0).velocityY(), 1e-12);
    assertEquals(-pull / 240, halved.view().ship(0).velocityY(), 1e-12);
    assertEquals(
        normal.view().freeBody(0).velocityX(),
        halved.view().freeBody(0).velocityX(),
        0.0,
        "the ship's factor does not touch loose objects");
  }

  @Test
  @Krav("FX_R04.06")
  void aGravityFactorOutsideZeroToTwoIsRefused() {
    LevelDef level =
        TestWorlds.level(6000, 6000)
            .body("p", 3000, 3000, 300, 80, 2500)
            .spawn(100, 100, 0)
            .build();
    for (String name : new String[] {"gravity.shipFactor", "gravity.freeBodyFactor"}) {
      for (double bad : new double[] {-0.1, 2.01, Double.NaN}) {
        IllegalArgumentException atStart =
            assertThrows(
                IllegalArgumentException.class,
                () -> Simulations.create(level, TestWorlds.tuning().with(name, bad), 1));
        assertTrue(atStart.getMessage().contains(name), atStart.getMessage());
        Simulation sim = Simulations.create(level, TestWorlds.tuning(), 1);
        long before = sim.stateHash();
        assertThrows(
            IllegalArgumentException.class,
            () ->
                sim.step(
                    new TickInput(
                        0, List.of(PlayerInput.NONE), List.of(new Command.SetTuning(name, bad))),
                    event -> {}));
        assertEquals(before, sim.stateHash(), "a refused step leaves the world as it was");
      }
      Simulations.create(level, TestWorlds.tuning().with(name, 0.0), 1);
      Simulations.create(level, TestWorlds.tuning().with(name, 2.0), 1);
    }
  }

  @Test
  @Krav({"FX_R04.08", "FX_R07.03.01"})
  void theFadeCoversExactlyTheLastFifthOfTheRange() {
    // Range 1500: the formula holds untouched up to 1200, and halfway through the fade, at 1350,
    // exactly half of it is left.
    double unfaded1200 = 80.0 * (300.0 / 1200) * (300.0 / 1200);
    double unfaded1350 = 80.0 * (300.0 / 1350) * (300.0 / 1350);
    assertEquals(unfaded1200, pullAt(2, 1200), 1e-12);
    assertEquals(80.0 * (300.0 / 1199) * (300.0 / 1199), pullAt(2, 1199), 1e-12);
    assertTrue(pullAt(2, 1201) < 80.0 * (300.0 / 1201) * (300.0 / 1201), "fading has begun");
    assertEquals(unfaded1350 / 2, pullAt(2, 1350), 1e-12);
    assertTrue(pullAt(2, 1499.9) > 0, "still pulling just inside the range");
    assertEquals(0.0, pullAt(2, 1500), 0.0);
  }

  @Test
  @Krav("FX_R04.06")
  void theGravityFactorScalesThePull() {
    LevelDef level =
        TestWorlds.level(6000, 6000)
            .body("p", 3000, 3000, 300, 80, 2500)
            .free("stone", 3000, 4000, 0, 0, 5)
            .spawn(100, 100, 0)
            .build();
    Simulation normal = Simulations.create(level, TestWorlds.tuning(), 1);
    Simulation doubled =
        Simulations.create(level, TestWorlds.tuning().with("gravity.freeBodyFactor", 2.0), 1);
    Simulation none =
        Simulations.create(level, TestWorlds.tuning().with("gravity.freeBodyFactor", 0.0), 1);
    TestWorlds.coast(normal, 1);
    TestWorlds.coast(doubled, 1);
    TestWorlds.coast(none, 1);
    assertEquals(
        2 * normal.view().freeBody(0).velocityY(), doubled.view().freeBody(0).velocityY(), 1e-12);
    assertEquals(0.0, none.view().freeBody(0).velocityY(), 0.0);
  }

  @Test
  @Krav({"FX_R04.23", "FX_R18.08"})
  void aCircularOrbitAtTwoSurfaceRadiiHoldsForTenMinutes() {
    double surface = 300;
    double gravity = 80;
    double orbit = 2 * surface;
    double pull = gravity * (surface / orbit) * (surface / orbit);
    double speed = Math.sqrt(pull * orbit);
    LevelDef level =
        TestWorlds.level(8000, 8000)
            .body("p", 4000, 4000, surface, gravity, 3000)
            .free("stone", 4000, 4000 + orbit, -speed, 0, 5)
            .spawn(100, 100, 0)
            .build();
    Simulation sim = world(level);
    double nearest = orbit;
    double farthest = orbit;
    double swept = 0;
    double lastAngle = Math.PI / 2;
    for (int tick = 0; tick < 120 * 600; tick++) {
      TestWorlds.step(sim);
      FreeBodyState stone = sim.view().freeBody(0);
      double r = Math.hypot(stone.x() - 4000, stone.y() - 4000);
      nearest = Math.min(nearest, r);
      farthest = Math.max(farthest, r);
      double angle = Math.atan2(stone.y() - 4000, stone.x() - 4000);
      swept += Math.IEEEremainder(angle - lastAngle, 2 * Math.PI);
      lastAngle = angle;
    }
    assertTrue(nearest > orbit * 0.95, "orbit decayed to " + nearest);
    assertTrue(farthest < orbit * 1.05, "orbit grew to " + farthest);
    assertTrue(
        swept / (2 * Math.PI) > 15, "the stone made only " + swept / (2 * Math.PI) + " laps");
  }
}
