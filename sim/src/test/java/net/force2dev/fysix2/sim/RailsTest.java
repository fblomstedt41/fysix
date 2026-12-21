package net.force2dev.fysix2.sim;

import static org.junit.jupiter.api.Assertions.assertEquals;

import net.force2dev.fysix2.format.api.BodyDef;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.OrbitDef;
import net.force2dev.fysix2.sim.api.BodyState;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.sim.api.Simulations;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

class RailsTest {

  private static LevelDef system() {
    return TestWorlds.level(10_000, 10_000)
        .body("sun", 5000, 5000, 200, 0, 300)
        .body(
            new BodyDef("planet", 0, 0, 100, 0, 2, 200, new OrbitDef("sun", 0, 0, 2000, 60, 90), 0))
        .body(new BodyDef("moon", 0, 0, 30, 0, 2, 60, new OrbitDef("planet", 0, 0, 400, -10, 0), 0))
        .spawn(500, 500, 0)
        .build();
  }

  @Test
  @Krav({"FX_R04.12", "FX_R07.03.01", "FX_R07.04"})
  void aBodyStartsWhereItsPhaseSaysAndFollowsItsCircle() {
    Simulation sim = Simulations.create(system(), TestWorlds.tuning(), 1);
    BodyState planet = sim.view().body(1);
    assertEquals(5000.0, planet.x(), 1e-9);
    assertEquals(7000.0, planet.y(), 1e-9);
    // A quarter of the 60 s period later, counter-clockwise: to the left of the sun.
    for (int i = 0; i < 15 * 120; i++) {
      TestWorlds.step(sim);
    }
    planet = sim.view().body(1);
    assertEquals(3000.0, planet.x(), 1e-6);
    assertEquals(5000.0, planet.y(), 1e-6);
    assertEquals(0.0, sim.view().body(0).velocityX(), 0.0, "the sun stands still");
  }

  @Test
  @Krav("FX_R04.12")
  void aMoonCirclesAMovingPlanetAndANegativePeriodRunsClockwise() {
    Simulation sim = Simulations.create(system(), TestWorlds.tuning(), 1);
    // After 2.5 s the moon has gone a quarter lap clockwise: from right of the planet to below.
    for (int i = 0; i < 300; i++) {
      TestWorlds.step(sim);
    }
    BodyState planet = sim.view().body(1);
    BodyState moon = sim.view().body(2);
    assertEquals(planet.x(), moon.x(), 1e-6);
    assertEquals(planet.y() - 400, moon.y(), 1e-6);
  }

  @Test
  @Krav("FX_R04.12")
  void positionsDependOnlyOnGameTime() {
    Simulation flown = Simulations.create(system(), TestWorlds.tuning(), 1);
    Simulation idle = Simulations.create(system(), TestWorlds.tuning(), 1);
    TestWorlds.run(flown, 1000, TestWorlds.thrust());
    TestWorlds.coast(idle, 1000);
    for (int i = 0; i < 3; i++) {
      assertEquals(idle.view().body(i), flown.view().body(i));
    }
    // One full lap of the planet later it is back where it started.
    for (int i = 0; i < 60 * 120 - 1000; i++) {
      TestWorlds.step(idle);
    }
    assertEquals(5000.0, idle.view().body(1).x(), 1e-6);
    assertEquals(7000.0, idle.view().body(1).y(), 1e-6);
  }

  @Test
  @Krav("FX_R04.12")
  void aBodysVelocityIsItsMotionOverTheComingStep() {
    Simulation sim = Simulations.create(system(), TestWorlds.tuning(), 1);
    BodyState before = sim.view().body(1);
    TestWorlds.step(sim);
    BodyState after = sim.view().body(1);
    assertEquals((after.x() - before.x()) * 120, before.velocityX(), 1e-9);
    assertEquals((after.y() - before.y()) * 120, before.velocityY(), 1e-9);
    // Speed on the circle: circumference over period.
    assertEquals(2 * Math.PI * 2000 / 60, Math.hypot(before.velocityX(), before.velocityY()), 0.01);
  }
}
