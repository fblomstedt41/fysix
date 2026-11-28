package net.force2dev.fysix2.sim;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.sim.api.FreeBodyState;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.ShipState;
import net.force2dev.fysix2.sim.api.SimEvent;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.sim.api.Simulations;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/** Lying against a surface, sliding along it, and being caught between a body and a wall. */
class ContactTest {

  @Test
  @Krav("FX_R04.19")
  void aShipPressedAgainstAWallAtAnAngleSlidesAlongIt() {
    // Full throttle 45 degrees down into the floor: half the push is along the wall. Friction 0.1
    // takes a tenth of what presses the ship against the wall, so it gains about 127 e/s each
    // second along the wall.
    LevelDef level =
        TestWorlds.level(40_000, 2000).box("floor", 0, 0, 40_000, 40).spawn(500, 46, -45).build();
    Simulation sim = Simulations.create(level, TestWorlds.tuning(), 1);
    TestWorlds.run(sim, 120 * 5, TestWorlds.thrust());
    ShipState ship = sim.view().ship(0);
    double along = 200 * Math.cos(Math.toRadians(45));
    assertEquals((along - 0.1 * along) * 5, ship.velocityX(), 1.0);
    assertEquals(46.0, ship.y(), 1e-6, "it stays on the wall");
  }

  @Test
  @Krav("FX_R04.19")
  void frictionSlowsASlideAlongAWallButNeverTurnsItAround() {
    // Pressed straight down by the engine while sliding: the slide loses 0.1 * 200 e/s each second
    // and then stops; it does not start going backward.
    LevelDef level =
        TestWorlds.level(40_000, 2000).box("floor", 0, 0, 40_000, 40).spawn(500, 46, -45).build();
    Simulation sim = Simulations.create(level, TestWorlds.tuning(), 1);
    PlayerInput down = new PlayerInput(0f, 1f, 0, (float) (-Math.PI / 2));
    // Pick up speed along the wall, then point straight at it and let the turn settle.
    TestWorlds.run(sim, 120, TestWorlds.thrust());
    TestWorlds.run(sim, 60, down);
    double sliding = sim.view().ship(0).velocityX();
    assertTrue(sliding > 100, "the ship should be sliding: " + sliding);
    TestWorlds.run(sim, 120, down);
    assertEquals(
        sliding - 0.1 * 200, sim.view().ship(0).velocityX(), 0.5, "one second of friction");
    double previous = sim.view().ship(0).velocityX();
    for (int second = 0; second < 15; second++) {
      TestWorlds.run(sim, 120, down);
      double now = sim.view().ship(0).velocityX();
      assertTrue(now >= 0 && now <= previous, "from " + previous + " to " + now);
      previous = now;
    }
    assertEquals(0.0, previous, 1e-9, "the slide ends at rest");
  }

  @Test
  @Krav({"FX_R04.11", "FX_R18.19"})
  void anObjectLyingOnABodyIsNotReportedAsCollidingHoweverStrongThePull() {
    // The "slungkropp" of chapter 21 pulls 250 e/s² at the surface: 2 e/s every step.
    LevelDef level =
        TestWorlds.level(10_000, 10_000)
            .body("giant", 5000, 5000, 500, 250, 4000)
            .free("stone", 5000, 5520, 0, 0, 5)
            .spawn(100, 100, 0)
            .build();
    Simulation sim = Simulations.create(level, TestWorlds.tuning(), 1);
    List<SimEvent> landing = TestWorlds.coast(sim, 120 * 10);
    assertTrue(!landing.isEmpty() && landing.size() < 20, "a few bounces: " + landing.size());
    List<SimEvent> resting = TestWorlds.coast(sim, 120 * 60);
    assertEquals(List.of(), resting, "lying still is not a collision");
    FreeBodyState stone = sim.view().freeBody(0);
    assertEquals(505.0, Math.hypot(stone.x() - 5000, stone.y() - 5000), 1e-6);
    assertEquals(0.0, Math.hypot(stone.velocityX(), stone.velocityY()), 1e-9, "and it lies still");
  }

  @Test
  @Krav("FX_R18.19")
  void aShipHeldAgainstAWallByItsEngineIsReportedOnceNotEveryStep() {
    LevelDef level =
        TestWorlds.level(4000, 2000).box("floor", 0, 0, 4000, 40).spawn(500, 300, -90).build();
    Simulation sim = Simulations.create(level, TestWorlds.tuning(), 1);
    List<SimEvent> events = TestWorlds.run(sim, 120 * 20, TestWorlds.thrust());
    assertTrue(
        !events.isEmpty() && events.size() < 20, "the impact and its bounces: " + events.size());
    assertEquals(List.of(), TestWorlds.run(sim, 120 * 10, TestWorlds.thrust()));
  }

  @Test
  @Krav({"FX_R04.18", "FX_R04.19"})
  void aMovingBodyNeverPushesAnObjectIntoOrThroughAWall() {
    // A moon sweeps at 120 e/s along a wall one unit thick, leaving a gap of 2 e where it passes
    // closest. Objects 4 e wide lie against the wall all along it: there is no room for those in
    // the middle, and they must still stay on their side of the wall.
    double period = 2 * Math.PI * 2000 / 120;
    TestWorlds.Builder world =
        TestWorlds.level(12_000, 12_000)
            .box("thin", 8152, 3000, 8153, 9000)
            .orbiting("moon", 150, 200, 900, 6000, 6000, 2000, period, -40)
            .spawn(100, 100, 0);
    for (int i = 0; i < 21; i++) {
      world.free("s" + i, 8150, 5000 + i * 100, 0, 0, 2);
    }
    Simulation sim = Simulations.create(world.build(), TestWorlds.tuning(), 1);
    boolean[] touched = new boolean[21];
    for (int tick = 0; tick < 120 * 30; tick++) {
      TestWorlds.step(sim);
      double moonX = sim.view().body(0).x();
      double moonY = sim.view().body(0).y();
      for (int i = 0; i < 21; i++) {
        FreeBodyState stone = sim.view().freeBody(i);
        boolean beside = stone.y() > 3000 && stone.y() < 9000;
        assertFalse(
            beside && stone.x() > 8152 - 2 + 1e-9,
            "object " + i + " at tick " + tick + " is in or beyond the wall: x=" + stone.x());
        touched[i] |= Math.hypot(stone.x() - moonX, stone.y() - moonY) < 150 + 2 + 1e-6;
      }
    }
    int reached = 0;
    for (boolean t : touched) {
      reached += t ? 1 : 0;
    }
    assertTrue(reached >= 5, "the moon should have reached several objects: " + reached);
  }
}
