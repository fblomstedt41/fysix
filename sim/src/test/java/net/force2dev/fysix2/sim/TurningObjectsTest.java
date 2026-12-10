package net.force2dev.fysix2.sim;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import net.force2dev.fysix2.format.api.FreeBodyDef;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.sim.api.FreeBodyState;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.sim.api.Simulations;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * Loose objects turn (FX_R04.25, docs/adr/0104): each has an angle and a spin, and the friction of
 * a contact, against a wall, a body, a ship or another object, acts at the point where they touch,
 * so that it turns the object as well as slowing it. An object is a disc, of inertia {@code
 * spin.inertia} times its mass times its radius squared.
 */
class TurningObjectsTest {

  /** The tuning's share of m·r² that a loose object's inertia is. */
  private static final double INERTIA = 0.5;

  /** The angular momentum about the origin of a world's loose objects. */
  private static double angularMomentum(Simulation sim) {
    double sum = 0;
    for (int i = 0; i < sim.view().freeBodyCount(); i++) {
      FreeBodyState f = sim.view().freeBody(i);
      sum += f.mass() * (f.x() * f.velocityY() - f.y() * f.velocityX());
      sum += INERTIA * f.mass() * f.radius() * f.radius() * f.spin();
    }
    return sum;
  }

  @Test
  @Krav("FX_R04.25")
  void aStoneThatStrikesAWallAtASlantLeavesItTurningAndSlowerAlongIt() {
    // No gravity; a stone flies down and to the right at 45 degrees onto a floor.
    LevelDef level =
        TestWorlds.level(20_000, 4000)
            .box("floor", 0, 0, 20_000, 40)
            .spawn(500, 3500, 0)
            .free("stone", 1000, 300, 200, -200, 5, 2)
            .build();
    Simulation sim = Simulations.create(level, TestWorlds.tuning(), 1);
    assertEquals(0, sim.view().freeBody(0).spin());
    assertEquals(0, sim.view().freeBody(0).angle());
    TestWorlds.coast(sim, 240);
    FreeBodyState after = sim.view().freeBody(0);
    assertTrue(after.velocityY() > 0, "it bounced: " + after);
    // The floor's friction, 0.1 of the push across it (200 in and 100 out), took 30 e/s from the
    // speed along it and gave it to the turn: clockwise, as a wheel rolling to the right.
    assertEquals(200 - 0.1 * 300, after.velocityX(), 1e-6, after.toString());
    // The push of 30 e/s on a disc of inertia 0.5 m r² turns it by 30 / (0.5 · 5) rad/s.
    assertEquals(-30 / (INERTIA * 5), after.spin(), 1e-6);
    assertTrue(after.angle() < 0);
  }

  @Test
  @Krav("FX_R04.25")
  void aStoneLyingOnTheFloorIsTurnedUntilItRollsAndSlowedAsBefore() {
    // Gravity down, a floor, and a stone set down on it sliding to the right at 200 e/s.
    LevelDef level =
        TestWorlds.level(20_000, 2000)
            .uniformGravity(0, -100)
            .box("floor", 0, 0, 20_000, 40)
            .spawn(500, 1500, 0)
            .free("stone", 1000, 45, 200, 0, 5, 2)
            .build();
    Simulation sim = Simulations.create(level, TestWorlds.tuning(), 1);
    TestWorlds.coast(sim, 120);
    FreeBodyState early = sim.view().freeBody(0);
    // Pressed by gravity alone, the floor takes 0.1 of gravity's pull each second from its speed,
    // as before W9, and gives it to the turn: clockwise, but not yet rolling.
    assertEquals(190, early.velocityX(), 1, early.toString());
    assertTrue(early.spin() < -1, early.toString());
    assertTrue(early.velocityX() + early.spin() * 5 > 50, "its point of contact still slides");
    TestWorlds.coast(sim, 120 * 9);
    FreeBodyState late = sim.view().freeBody(0);
    // Rolling once the slip is gone: the point that touches the floor stands still, and what the
    // friction has left slows the rolling as it slowed the sliding.
    assertEquals(100, late.velocityX(), 1.5, late.toString());
    assertEquals(-late.velocityX() / 5, late.spin(), 1e-9, late.toString());
    assertTrue(late.angle() < -100, "turned through " + late.angle() + " radians");
  }

  @Test
  @Krav("FX_R04.25")
  void twoStonesThatMeetOffCentreSetEachOtherTurningAndKeepTheirMomentum() {
    // One stone runs into another a little off its centre, in open space.
    LevelDef level =
        TestWorlds.level(20_000, 20_000)
            .spawn(500, 500, 0)
            .free("runner", 10_000, 10_000, 200, 0, 10, 2)
            .free("struck", 10_060, 10_012, 0, 0, 10, 2)
            .build();
    Simulation sim = Simulations.create(level, TestWorlds.tuning(), 1);
    double before = angularMomentum(sim);
    TestWorlds.coast(sim, 60);
    FreeBodyState runner = sim.view().freeBody(0);
    FreeBodyState struck = sim.view().freeBody(1);
    assertTrue(Math.abs(runner.spin()) > 1, "the runner turns: " + runner.spin());
    assertTrue(Math.abs(struck.spin()) > 1, "the struck one turns: " + struck.spin());
    // Friction at one point pushes the two surfaces apart along it: both turn the same way.
    assertEquals(Math.signum(runner.spin()), Math.signum(struck.spin()));
    // Momentum and angular momentum are kept.
    assertEquals(400, 2 * runner.velocityX() + 2 * struck.velocityX(), 1e-6);
    assertEquals(0, 2 * runner.velocityY() + 2 * struck.velocityY(), 1e-6);
    assertEquals(before, angularMomentum(sim), Math.abs(before) * 1e-6);
    // In open space a turning stone turns on at its spin.
    double angle = struck.angle();
    TestWorlds.coast(sim, 60);
    assertEquals(struck.spin(), sim.view().freeBody(1).spin(), 1e-12);
    assertEquals(angle + struck.spin() * 0.5, sim.view().freeBody(1).angle(), 1e-9);
  }

  @Test
  @Krav("FX_R04.25")
  void aShipThatHitsAStoneOffCentreSetsItTurningAndAnAnchoredOneNeverTurns() {
    LevelDef level =
        TestWorlds.level(20_000, 20_000)
            .spawn(10_000, 10_000, 0)
            .free("stone", 9900, 10_008, 200, 0, 5, 2)
            .free(new FreeBodyDef("post", 10_000, 10_200, 0, 0, 10, 5, 0, List.of(), true, false))
            .free("thrown", 10_008, 10_100, 0, 200, 5, 2)
            .build();
    Simulation sim = Simulations.create(level, TestWorlds.tuning(), 1);
    TestWorlds.coast(sim, 60);
    assertTrue(Math.abs(sim.view().freeBody(0).spin()) > 1, "the stone the ship met turns");
    assertTrue(Math.abs(sim.view().freeBody(2).spin()) > 1, "the one that hit the post turns");
    assertEquals(0, sim.view().freeBody(1).spin(), "the anchored post does not");
    assertEquals(0, sim.view().freeBody(1).angle());
  }
}
