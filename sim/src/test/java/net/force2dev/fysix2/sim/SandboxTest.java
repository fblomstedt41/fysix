package net.force2dev.fysix2.sim;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.sim.api.Command;
import net.force2dev.fysix2.sim.api.FreeBodyState;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.SimConstants;
import net.force2dev.fysix2.sim.api.SimEvent;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.sim.api.Simulations;
import net.force2dev.fysix2.sim.api.TickInput;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/** Putting out objects and setting off explosions while the game runs (FX_R09.13). */
class SandboxTest {

  /** Empty space with a wall and a planet, and the ship at rest at (2000, 2000). */
  private static Simulation world() {
    LevelDef level =
        TestWorlds.level(20_000, 20_000)
            .box("wall", 5000, 1000, 5040, 9000)
            .body("planet", 12_000, 12_000, 300, 80, 1500)
            .spawn(2000, 2000, 0)
            .build();
    return Simulations.create(level, TestWorlds.tuning(), 1);
  }

  private static List<SimEvent> step(Simulation sim, Command... commands) {
    List<SimEvent> events = new ArrayList<>();
    sim.step(new TickInput(sim.tick(), List.of(PlayerInput.NONE), List.of(commands)), events::add);
    return events;
  }

  @Test
  @Krav({"FX_R09.13", "FX_R18.20"})
  void anObjectPutOutIsThereFromTheSameStepWithTheGivenSizeAndMotion() {
    Simulation sim = world();
    assertEquals(0, sim.view().freeBodyCount());
    step(sim, new Command.SpawnFreeBody(3000, 2000, 60, -30, 14, 400));
    assertEquals(1, sim.view().freeBodyCount());
    FreeBodyState stone = sim.view().freeBody(0);
    assertEquals("nr-1", stone.id());
    assertEquals(14.0, stone.radius(), 0.0);
    assertEquals(400.0, stone.mass(), 0.0);
    // It has already moved one step with its velocity.
    assertEquals(3000 + 60.0 / 120, stone.x(), 1e-9);
    assertEquals(2000 - 30.0 / 120, stone.y(), 1e-9);
    step(
        sim,
        new Command.SpawnFreeBody(3000, 3000, 0, 0, 5, 1),
        new Command.SpawnFreeBody(3000, 4000, 0, 0, 5, 1));
    assertEquals(3, sim.view().freeBodyCount());
    assertEquals("nr-3", sim.view().freeBody(2).id());
  }

  @Test
  @Krav("FX_R09.13")
  void anObjectCannotBePutInAWallInABodyOutsideTheFieldOrWithoutSize() {
    Simulation sim = world();
    long before = sim.stateHash();
    Command[] refused = {
      new Command.SpawnFreeBody(5020, 5000, 0, 0, 5, 1),
      new Command.SpawnFreeBody(4997, 5000, 0, 0, 5, 1),
      new Command.SpawnFreeBody(12_000, 12_100, 0, 0, 5, 1),
      new Command.SpawnFreeBody(-10, 100, 0, 0, 5, 1),
      new Command.SpawnFreeBody(3000, 3000, 0, 0, 0, 1),
      new Command.SpawnFreeBody(3000, 3000, 0, 0, 5, 0),
      new Command.SpawnFreeBody(3000, 3000, Double.NaN, 0, 5, 1),
      new Command.SpawnFreeBody(Double.NaN, 3000, 0, 0, 5, 1),
    };
    for (Command command : refused) {
      assertThrows(IllegalArgumentException.class, () -> step(sim, command), command.toString());
      assertEquals(before, sim.stateHash(), "a refused command leaves the world as it was");
      assertEquals(0, sim.tick());
    }
    assertEquals("in or touching a wall", sim.view().placementProblem(5020, 5000, 5));
    assertEquals("inside the body 'planet'", sim.view().placementProblem(12_000, 12_100, 5));
    assertEquals("outside the playing field", sim.view().placementProblem(-10, 100, 5));
    assertEquals("", sim.view().placementProblem(3000, 3000, 5));
  }

  @Test
  @Krav("FX_R09.13")
  void theWorldHoldsALimitedNumberOfObjectsAndRefusesOneMore() {
    Simulation sim = world();
    for (int i = 0; i < SimConstants.MAX_FREE_BODIES; i++) {
      step(
          sim, new Command.SpawnFreeBody(6000 + (i % 100) * 30, 3000 + (i / 100) * 30, 0, 0, 5, 1));
    }
    assertEquals(SimConstants.MAX_FREE_BODIES, sim.view().freeBodyCount());
    assertFalse(sim.view().placementProblem(3000, 3000, 5).isEmpty());
    assertThrows(
        IllegalArgumentException.class,
        () -> step(sim, new Command.SpawnFreeBody(3000, 3000, 0, 0, 5, 1)));
    // Two in one step when there is room for one: the whole step is refused.
    Simulation almost = world();
    for (int i = 0; i < SimConstants.MAX_FREE_BODIES - 1; i++) {
      step(
          almost,
          new Command.SpawnFreeBody(6000 + (i % 100) * 30, 3000 + (i / 100) * 30, 0, 0, 5, 1));
    }
    long tick = almost.tick();
    assertThrows(
        IllegalArgumentException.class,
        () ->
            step(
                almost,
                new Command.SpawnFreeBody(3000, 3000, 0, 0, 5, 1),
                new Command.SpawnFreeBody(3000, 3100, 0, 0, 5, 1)));
    assertEquals(tick, almost.tick());
    assertEquals(SimConstants.MAX_FREE_BODIES - 1, almost.view().freeBodyCount());
  }

  @Test
  @Krav({"FX_R09.13", "FX_R14.02", "FX_R05.08"})
  void anExplosionsFrontPushesEverythingWithinReachStraightAwayByItsMass() {
    Simulation sim = world();
    step(
        sim,
        new Command.SpawnFreeBody(3000, 2000, 0, 0, 5, 1),
        new Command.SpawnFreeBody(2500, 2500, 0, 0, 5, 4),
        new Command.SpawnFreeBody(2500, 3200, 0, 0, 5, 1));
    // An explosion at (2500, 2000) reaching 1000 e, with an impulse of 300 at its centre.
    List<SimEvent> events = step(sim, new Command.Explode(2500, 2000, 300, 1000));
    assertEquals(List.of(new SimEvent.Exploded(1, 2500, 2000, 300, 800, 60, 1000)), events);
    assertEquals(0.0, sim.view().freeBody(0).velocityX(), 0.0, "not before the front comes");
    // The front travels 800 e/s; 500 e takes 75 steps.
    TestWorlds.coast(sim, 80);
    // 500 e away: half the impulse, straight away from the centre, over the mass.
    assertEquals(150.0, sim.view().freeBody(0).velocityX(), 1e-9);
    assertEquals(0.0, sim.view().freeBody(0).velocityY(), 1e-9);
    assertEquals(0.0, sim.view().freeBody(1).velocityX(), 1e-9);
    assertEquals(150.0 / 4, sim.view().freeBody(1).velocityY(), 1e-9, "four times the mass");
    // 1200 e away: out of reach.
    TestWorlds.coast(sim, 120);
    assertEquals(0.0, sim.view().freeBody(2).velocityY(), 0.0);
    // The ship, 500 e to the left, is pushed left; in the flight lab it has a mass of 1.
    assertEquals(-150.0, sim.view().ship(0).velocityX(), 1e-9);
    assertEquals(0.0, sim.view().ship(0).velocityY(), 1e-9);
  }

  @Test
  @Krav("FX_R09.13")
  void anExplosionBlowsALandedShipOffWhatItSatOn() {
    LevelDef level =
        TestWorlds.level(10_000, 10_000)
            .body("planet", 5000, 5000, 300, 80, 1500)
            .spawn(5000, 5306, 90)
            .build();
    Simulation sim = Simulations.create(level, TestWorlds.tuning(), 1);
    TestWorlds.coast(sim, 10);
    assertTrue(sim.view().ship(0).landed());
    // 100 e right under the ship, inside the planet: when the front comes, the ship is thrown up.
    step(sim, new Command.Explode(5000, 5206, 400, 300));
    TestWorlds.coast(sim, 20);
    assertFalse(sim.view().ship(0).landed());
    assertTrue(sim.view().ship(0).velocityY() > 200, sim.view().ship(0).toString());
  }

  @Test
  @Krav("FX_R09.13")
  void anExplosionWithoutAPlaceOrAReachIsRefused() {
    Simulation sim = world();
    for (Command command :
        new Command[] {
          new Command.Explode(Double.NaN, 0, 300, 1000),
          new Command.Explode(100, 100, -1, 1000),
          new Command.Explode(100, 100, 300, 0),
          new Command.Explode(100, 100, 300, Double.POSITIVE_INFINITY)
        }) {
      assertThrows(IllegalArgumentException.class, () -> step(sim, command), command.toString());
    }
    assertEquals(0, sim.tick());
  }

  @Test
  @Krav({"FX_R18.20", "FX_R04.03"})
  void sandboxCommandsArePartOfTheStateAndGiveTheSameCourseEveryTime() {
    long[] sums = new long[2];
    for (int run = 0; run < 2; run++) {
      Simulation sim = world();
      for (int tick = 0; tick < 600; tick++) {
        if (tick % 40 == 0) {
          step(sim, new Command.SpawnFreeBody(3000 + tick, 2000, 0, 50, 8, 100));
        } else if (tick % 97 == 0) {
          step(sim, new Command.Explode(3200, 2300, 250, 900));
        } else {
          step(sim);
        }
      }
      sums[run] = sim.stateHash();
    }
    assertEquals(sums[0], sums[1]);
    Simulation plain = world();
    Simulation withObject = world();
    step(plain);
    step(withObject, new Command.SpawnFreeBody(9000, 2000, 0, 0, 8, 100));
    assertNotEquals(plain.stateHash(), withObject.stateHash());
  }
}
