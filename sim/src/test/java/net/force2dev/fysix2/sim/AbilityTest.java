package net.force2dev.fysix2.sim;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.RuleSet;
import net.force2dev.fysix2.sim.api.Ability;
import net.force2dev.fysix2.sim.api.MatchSetup;
import net.force2dev.fysix2.sim.api.Pilot;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.ShipState;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.sim.api.Simulations;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/** The ability button: afterburner and brake (W3). */
class AbilityTest {

  private static final PlayerInput PRESS =
      new PlayerInput(0f, 0f, PlayerInput.BUTTON_ABILITY, Float.NaN);
  private static final PlayerInput IDLE = PlayerInput.NONE;

  private static Simulation ship(Ability ability, RuleSet rules) {
    return ship(ability, rules, LevelDef.FUEL_UNLIMITED);
  }

  /** A ship on a level whose fuel is burnt when the rules say so, as a shipped level's is. */
  private static Simulation fuelled(Ability ability, RuleSet rules) {
    return ship(ability, rules, LevelDef.FUEL_PLENTY);
  }

  private static Simulation ship(Ability ability, RuleSet rules, String fuel) {
    LevelDef level = TestWorlds.level(100_000, 100_000).spawn(10_000, 50_000, 0).fuel(fuel).build();
    return Simulations.create(
        new MatchSetup(
            level,
            TestWorlds.tuning(),
            rules,
            List.of(TestWorlds.cannon()),
            List.of(new Pilot(TestWorlds.fighter(), 0, 3, ability)),
            0L));
  }

  private static RuleSet withoutFuel() {
    RuleSet m = TestWorlds.modern();
    return new RuleSet(
        m.formatVersion(),
        "nofuel",
        "No fuel",
        List.of(),
        3,
        0,
        true,
        1,
        1,
        false,
        false,
        true,
        true,
        true,
        true,
        1,
        true,
        false);
  }

  @Test
  @Krav("FX_R06.04.09")
  void theAfterburnerGivesHalfASecondAtTwiceTheEngineAndDrawsFuel() {
    Simulation sim = fuelled(Ability.AFTERBURNER, TestWorlds.modern());
    // One press, held for a second: the burst burns half a second, whatever the button does.
    TestWorlds.runAll(sim, 1, List.of(PRESS));
    assertTrue(sim.view().status(0).afterburner());
    TestWorlds.runAll(sim, 119, List.of(PRESS));
    assertFalse(sim.view().status(0).afterburner());
    // Twice 2200 over a mass that falls from 11 to 10.9 as 10 units of fuel burn: a little over
    // 200 e/s in half a second, along the nose, with the gas never touched.
    double speed = sim.view().ship(0).velocityX();
    assertTrue(speed > 200 && speed < 202, "speed " + speed);
    assertEquals(0.0, sim.view().ship(0).velocityY(), 1e-9);
    assertEquals(90.0, sim.view().status(0).fuel(), 1e-9);
    // A new press gives a new burst.
    TestWorlds.runAll(sim, 1, List.of(IDLE));
    TestWorlds.runAll(sim, 60, List.of(PRESS));
    assertEquals(80.0, sim.view().status(0).fuel(), 1e-9);
    assertTrue(sim.view().ship(0).velocityX() > 400);
  }

  @Test
  @Krav({"FX_R06.04.09", "FX_R09.10"})
  void withoutFuelTheAfterburnerDoesNotLightAndWithoutTheFuelRuleItTakesNone() {
    Simulation sim = fuelled(Ability.AFTERBURNER, TestWorlds.modern());
    // Ten bursts empty the tank of 100.
    for (int burst = 0; burst < 10; burst++) {
      TestWorlds.runAll(sim, 60, List.of(PRESS));
      TestWorlds.runAll(sim, 1, List.of(IDLE));
    }
    assertEquals(0.0, sim.view().status(0).fuel(), 1e-9);
    double before = sim.view().ship(0).speed();
    TestWorlds.runAll(sim, 60, List.of(PRESS));
    assertFalse(sim.view().status(0).afterburner());
    assertEquals(before, sim.view().ship(0).speed(), 1e-9);
    Simulation free = fuelled(Ability.AFTERBURNER, withoutFuel());
    TestWorlds.runAll(free, 60, List.of(PRESS));
    assertEquals(100.0, free.view().status(0).fuel());
    // A ship without the afterburner does nothing with the button.
    Simulation none = ship(Ability.NONE, TestWorlds.modern());
    TestWorlds.runAll(none, 60, List.of(PRESS));
    assertEquals(0.0, none.view().ship(0).speed());
  }

  @Test
  @Krav("FX_R06.04.10")
  void theBrakePushesAgainstTheMotionWithoutTurningTheShipAndStopsAtRest() {
    Simulation sim = ship(Ability.BRAKE, TestWorlds.modern());
    // 300 e/s to the right, then the nose turned straight up.
    TestWorlds.runAll(sim, 180, List.of(TestWorlds.thrust()));
    PlayerInput up = new PlayerInput(0f, 0f, 0, (float) (Math.PI / 2));
    TestWorlds.runAll(sim, 120, List.of(up));
    ShipState before = sim.view().ship(0);
    assertEquals(300.0, before.velocityX(), 1e-6);
    PlayerInput brake = new PlayerInput(0f, 0f, PlayerInput.BUTTON_ABILITY, (float) (Math.PI / 2));
    TestWorlds.runAll(sim, 120, List.of(brake));
    ShipState after = sim.view().ship(0);
    assertTrue(sim.view().status(0).braking());
    assertEquals(300.0 - 200.0, after.velocityX(), 1e-6, "a second of the engine's 200 e/s²");
    assertEquals(0.0, after.velocityY(), 1e-6, "straight against the motion");
    assertEquals(before.heading(), after.heading(), 1e-9, "the nose did not turn");
    TestWorlds.runAll(sim, 120, List.of(brake));
    assertEquals(0.0, sim.view().ship(0).speed(), 1e-9, "it stops and does not back up");
    assertEquals(100.0, sim.view().status(0).fuel(), "the brake takes no fuel");
  }

  @Test
  @Krav("FX_R06.04.10")
  void theBrakeWorksAgainstMotionInAnyDirection() {
    Simulation sim = ship(Ability.BRAKE, TestWorlds.modern());
    // The nose turned up and to the right, then a second of thrust that way.
    float diagonal = (float) (Math.PI / 3);
    TestWorlds.runAll(sim, 60, List.of(new PlayerInput(0f, 0f, 0, diagonal)));
    TestWorlds.runAll(sim, 120, List.of(new PlayerInput(0f, 1f, 0, diagonal)));
    ShipState before = sim.view().ship(0);
    assertTrue(before.velocityY() > 150, "moving mostly upwards: " + before.velocityY());
    PlayerInput brake = new PlayerInput(0f, 0f, PlayerInput.BUTTON_ABILITY, diagonal);
    TestWorlds.runAll(sim, 60, List.of(brake));
    ShipState after = sim.view().ship(0);
    assertEquals(before.speed() - 100.0, after.speed(), 1e-6, "half a second of 200 e/s²");
    assertEquals(
        Math.atan2(before.velocityY(), before.velocityX()),
        Math.atan2(after.velocityY(), after.velocityX()),
        1e-9,
        "straight against the motion, whatever its direction");
  }

  @Test
  @Krav("FX_R06.04.10")
  void theBrakePushesWithTheShipsOwnEngine() {
    // A class with half the fighter's engine: 1100 / 11 = 100 e/s².
    net.force2dev.fysix2.format.api.ShipDef weak = TestWorlds.shipClass("weak", 6, 10, 1100, 300);
    LevelDef level = TestWorlds.level(100_000, 100_000).spawn(10_000, 50_000, 0).build();
    Simulation sim =
        Simulations.create(
            new MatchSetup(
                level,
                TestWorlds.tuning(),
                TestWorlds.modern(),
                List.of(TestWorlds.cannon()),
                List.of(new Pilot(weak, 0, 3, Ability.BRAKE)),
                0L));
    TestWorlds.runAll(sim, 240, List.of(TestWorlds.thrust()));
    double before = sim.view().ship(0).speed();
    TestWorlds.runAll(sim, 60, List.of(new PlayerInput(0f, 0f, PlayerInput.BUTTON_ABILITY, 0f)));
    assertEquals(before - 50.0, sim.view().ship(0).speed(), 1e-6, "half a second of 100 e/s²");
  }
}
