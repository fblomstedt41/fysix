package net.force2dev.fysix2.sim;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.ShipDef;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.sim.api.Simulations;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/** The engine's jet pushes what lies behind a ship that uses its engine (W4). */
class JetTest {

  private static final double DT = 1.0 / 120;

  /**
   * A ship of a class at (10 000, 10 000) pointing right, so its jet points left from its nozzle at
   * x = 9994; stones of mass 10 at the given places.
   */
  private static Simulation stones(ShipDef ship, double[]... places) {
    TestWorlds.Builder builder = TestWorlds.level(100_000, 100_000).spawn(10_000, 10_000, 0);
    for (int k = 0; k < places.length; k++) {
      builder.free("stone" + k, places[k][0], places[k][1], 0, 0, 3, 10);
    }
    LevelDef level = builder.build();
    return Simulations.create(TestWorlds.match(level, TestWorlds.modern(), ship));
  }

  @Test
  @Krav("FX_R05.05")
  void whatLiesInTheJetIsPushedBackByTheEngineFallingToNothingAtItsEnd() {
    // On the axis 30 e behind the nozzle; 30 degrees off it; and 70 e behind, past the end.
    double off = Math.toRadians(30);
    Simulation sim =
        stones(
            TestWorlds.fighter(),
            new double[] {9994 - 30, 10_000},
            new double[] {9994 - 30 * Math.cos(off), 10_000 + 30 * Math.sin(off)},
            new double[] {9994 - 70, 10_000});
    TestWorlds.runAll(sim, 1, List.of(TestWorlds.thrust()));
    // The fighter's 2200 at the nozzle, falling along a 60 e jet to the stone's nearest point 27 e
    // out (its centre 30 e, its radius 3), over a mass of 10.
    assertEquals(-2200 * (1 - 27.0 / 60) / 10 * DT, sim.view().freeBody(0).velocityX(), 1e-3);
    assertEquals(0.0, sim.view().freeBody(0).velocityY(), 1e-9, "straight back");
    assertEquals(0.0, sim.view().freeBody(1).velocityX(), 0.0, "outside the cone");
    assertEquals(0.0, sim.view().freeBody(2).velocityX(), 0.0, "past its end");
    // Without the engine, no jet.
    Simulation idle = stones(TestWorlds.fighter(), new double[] {9994 - 30, 10_000});
    TestWorlds.runAll(idle, 10, List.of(PlayerInput.NONE));
    assertEquals(0.0, idle.view().freeBody(0).velocityX(), 0.0);
  }

  @Test
  @Krav("FX_R05.05")
  void aStrongerEngineHasALongerJet() {
    // Twice the fighter's engine on twice the mass: the same acceleration, a jet of 120 e.
    ShipDef strong = TestWorlds.shipClass("strong", 6, 20, 4400, 300);
    Simulation sim = stones(strong, new double[] {9994 - 90, 10_000});
    TestWorlds.runAll(sim, 1, List.of(TestWorlds.thrust()));
    assertEquals(
        -4400 * (1 - 87.0 / 120) / 10 * DT,
        sim.view().freeBody(0).velocityX(),
        1e-3,
        "the nearest point 87 of 120 e");
    Simulation fighter = stones(TestWorlds.fighter(), new double[] {9994 - 90, 10_000});
    TestWorlds.runAll(fighter, 1, List.of(TestWorlds.thrust()));
    assertEquals(0.0, fighter.view().freeBody(0).velocityX(), 0.0, "past the fighter's 60 e");
  }

  @Test
  @Krav({"FX_R05.05", "FX_R04.15"})
  void whatTheJetPushesIsHeldToTheHardCap() {
    // An engine far beyond the format's bound, as an own class had it before the bound (flight-lab
    // judge, W9b gate, B3): its jet would throw a stone at 800 000 e/s, and a fighter at 600 000.
    ShipDef heavy = TestWorlds.shipClass("heavy", 6, 1_000_000, 1e9, 300);
    Simulation sim = stones(heavy, new double[] {9994 - 30, 10_000});
    TestWorlds.runAll(sim, 1, List.of(TestWorlds.thrust()));
    // Held to the cap by the push, it then moves as it may: no faster.
    double stone = -sim.view().freeBody(0).velocityX();
    assertTrue(stone > 1400 && stone <= 1500, "the stone at the hard cap: " + stone);
    LevelDef level =
        TestWorlds.level(100_000, 100_000)
            .spawn(10_000, 10_000, 0)
            .spawn(9994 - 26, 10_000, 90)
            .build();
    Simulation ships =
        Simulations.create(
            TestWorlds.match(level, TestWorlds.modern(), heavy, TestWorlds.fighter()));
    TestWorlds.runAll(ships, 1, List.of(TestWorlds.thrust(), PlayerInput.NONE));
    double speed = Math.hypot(ships.view().ship(1).velocityX(), ships.view().ship(1).velocityY());
    assertEquals(1500, speed, 1e-9, "the fighter at the hard cap, as the world reports it");
  }

  @Test
  @Krav({"FX_R05.05", "FX_R05.13"})
  void theJetPushesAnotherShipByItsMass() {
    // A second fighter 20 e behind the first one's nozzle, pointing up; it fires a shot that
    // crosses the jet.
    LevelDef level =
        TestWorlds.level(100_000, 100_000)
            .spawn(10_000, 10_000, 0)
            .spawn(9994 - 26, 10_000, 90)
            .build();
    Simulation sim =
        Simulations.create(
            TestWorlds.match(
                level, TestWorlds.modern(), TestWorlds.fighter(), TestWorlds.fighter()));
    TestWorlds.runAll(sim, 1, List.of(TestWorlds.thrust(), PlayerInput.NONE));
    double pushed = sim.view().ship(1).velocityX();
    // Its nearest point is 20 e out: 26 to its centre less its radius of 6.
    assertEquals(-2200 * (1 - 20.0 / 60) / 11 * DT, pushed, 1e-3, "over the second ship's mass");
    assertTrue(pushed < 0, "pushed back");
  }

  @Test
  @Krav({"FX_R05.05", "FX_R05.02"})
  void theJetPushesAShotAsIfItWeighedAtLeastTheLeastMass() {
    // The second ship fires straight up while the first is idle; then the first uses its engine
    // and the shot, 5 e up, lies in its jet.
    LevelDef level =
        TestWorlds.level(100_000, 100_000)
            .spawn(10_000, 10_000, 0)
            .spawn(9994 - 26, 10_000, 90)
            .build();
    Simulation sim =
        Simulations.create(
            TestWorlds.match(
                level, TestWorlds.modern(), TestWorlds.fighter(), TestWorlds.fighter()));
    PlayerInput fire = new PlayerInput(0f, 0f, PlayerInput.BUTTON_FIRE, Float.NaN);
    TestWorlds.runAll(sim, 1, List.of(PlayerInput.NONE, fire));
    assertEquals(0.0, sim.view().shot(0).velocityX(), 1e-9);
    TestWorlds.runAll(sim, 1, List.of(TestWorlds.thrust(), PlayerInput.NONE));
    // The shot's nearest point: its centre less its radius of 1.5.
    double d = Math.hypot(26, 5) - 1.5;
    assertEquals(-2200 * (1 - d / 60) / 50 * DT, sim.view().shot(0).velocityX(), 0.005);
  }

  @Test
  @Krav({"FX_R05.05", "FX_R05.13"})
  void aBigObjectIsPushedByThePartOfItThatReachesIntoTheJet() {
    // A rock of radius 50 whose centre lies 60 e behind the nozzle, past the jet's end: its near
    // side is 10 e out.
    Simulation rock =
        Simulations.create(
            TestWorlds.match(
                TestWorlds.level(100_000, 100_000)
                    .spawn(10_000, 10_000, 0)
                    .free("rock", 9994 - 60, 10_000, 0, 0, 50, 400)
                    .build(),
                TestWorlds.modern(),
                TestWorlds.fighter()));
    TestWorlds.runAll(rock, 1, List.of(TestWorlds.thrust()));
    assertEquals(
        -2200 * (1 - 10.0 / 60) / 400 * DT,
        rock.view().freeBody(0).velocityX(),
        1e-4,
        "the rock (the nozzle moved a little in the step)");
    // A stone 9 e off the axis 20 e behind: its centre is outside the cone, its side inside.
    Simulation stone =
        Simulations.create(
            TestWorlds.match(
                TestWorlds.level(100_000, 100_000)
                    .spawn(10_000, 10_000, 0)
                    .free("stone", 9994 - 20, 10_000 + 9, 0, 0, 5, 10)
                    .build(),
                TestWorlds.modern(),
                TestWorlds.fighter()));
    TestWorlds.runAll(stone, 1, List.of(TestWorlds.thrust()));
    assertTrue(stone.view().freeBody(0).velocityX() < 0, "the stone at the edge of the cone");
  }
}
