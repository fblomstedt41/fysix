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
    // The fighter's 2200 at the nozzle, half of it 30 e along a 60 e jet, over a mass of 10.
    assertEquals(-2200 * 0.5 / 10 * DT, sim.view().freeBody(0).velocityX(), 1e-3);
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
    assertEquals(-4400 * 0.25 / 10 * DT, sim.view().freeBody(0).velocityX(), 1e-3, "90 of 120 e");
    Simulation fighter = stones(TestWorlds.fighter(), new double[] {9994 - 90, 10_000});
    TestWorlds.runAll(fighter, 1, List.of(TestWorlds.thrust()));
    assertEquals(0.0, fighter.view().freeBody(0).velocityX(), 0.0, "past the fighter's 60 e");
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
    assertEquals(-2200 * (1 - 26.0 / 60) / 11 * DT, pushed, 1e-3, "over the second ship's mass");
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
    double d = Math.hypot(26, 5);
    assertEquals(-2200 * (1 - d / 60) / 5 * DT, sim.view().shot(0).velocityX(), 0.05);
  }
}
