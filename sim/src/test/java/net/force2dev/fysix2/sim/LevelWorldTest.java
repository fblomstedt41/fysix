package net.force2dev.fysix2.sim;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.format.api.FreeBodyDef;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.sim.api.MatchSetup;
import net.force2dev.fysix2.sim.api.Pilot;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.SimEvent;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.sim.api.Simulations;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/** How a level's world behaves: drag, its edge, and its fuel (W5, FX_R07.01). */
class LevelWorldTest {

  private static final List<PlayerInput> IDLE = List.of(PlayerInput.NONE);
  private static final List<PlayerInput> GAS = List.of(TestWorlds.thrust());

  /** The fighter's tank, and the fuel its engine burns per second at full gas. */
  private static final double TANK = 100;

  private static final double ENGINE_RATE = 1;

  private static Simulation one(TestWorlds.Builder level) {
    return Simulations.create(
        new MatchSetup(
            level.build(),
            TestWorlds.tuning(),
            TestWorlds.modern(),
            List.of(TestWorlds.cannon()),
            List.of(new Pilot(TestWorlds.fighter(), 0, 3)),
            0L));
  }

  private static List<SimEvent> run(Simulation sim, int ticks, List<PlayerInput> inputs) {
    List<SimEvent> events = new ArrayList<>();
    for (int t = 0; t < ticks; t++) {
      events.addAll(TestWorlds.runAll(sim, 1, inputs));
    }
    return events;
  }

  @Test
  @Krav({"FX_R04.16", "FX_R05.02"})
  void dragSlowsEverythingInFlightByItsSharePerSecondAndNoneMeansNone() {
    for (double drag : new double[] {0, 0.5}) {
      Simulation sim =
          one(
              TestWorlds.level(100_000, 100_000)
                  .spawn(10_000, 10_000, 0)
                  .free(new FreeBodyDef("sten", 50_000, 50_000, 200, 0, 10, 50))
                  .drag(drag));
      run(sim, 1, List.of(new PlayerInput(0f, 0f, PlayerInput.BUTTON_FIRE, Float.NaN)));
      double shot = sim.view().shot(0).velocityX();
      run(sim, 120, IDLE);
      // The stone has felt the drag in all 121 steps.
      double keep = Math.exp(-drag * 121 / 120);
      assertEquals(200 * keep, sim.view().freeBody(0).velocityX(), 1e-6, "the stone at " + drag);
      // The shot was slowed for every step after the one it was fired in.
      assertEquals(
          shot * Math.exp(-drag * 120.0 / 120),
          sim.view().shot(0).velocityX(),
          1e-6,
          "the shot at " + drag);
    }
  }

  @Test
  @Krav("FX_R07.05")
  void anEdgeThatIsAWallStopsAShipAtTheEdgeOfTheField() {
    // A ship drifting left at 300 e/s, 100 e from the left edge, in a field with no walls of its
    // own.
    Simulation sim =
        one(TestWorlds.level(5000, 5000).spawn(100, 2500, 180).edge(LevelDef.EDGE_WALL));
    List<SimEvent> events = run(sim, 240, GAS);
    assertTrue(
        events.stream()
            .anyMatch(
                e ->
                    e instanceof SimEvent.Collided c
                        && c.surface() == SimEvent.Surface.WALL
                        && c.surfaceId().equals("kant-vänster")),
        "it hit the wall at the edge");
    assertTrue(sim.view().ship(0).x() > 0, "and stayed in the field: " + sim.view().ship(0).x());
    assertEquals(4, sim.view().walls().size(), "the four walls round the field are walls");
  }

  @Test
  @Krav("FX_R07.05")
  void anEdgeThatWrapsLetsAShipOutOnOneSideAndInOnTheOther() {
    Simulation sim =
        one(TestWorlds.level(5000, 5000).spawn(100, 2500, 180).edge(LevelDef.EDGE_WRAP));
    double before = sim.view().ship(0).y();
    run(sim, 120, GAS);
    double x = sim.view().ship(0).x();
    assertTrue(x > 4000 && x < 5000, "it came in on the right: " + x);
    assertEquals(before, sim.view().ship(0).y(), 1e-9, "at the same height");
    assertTrue(sim.view().ship(0).velocityX() < 0, "still flying left");
    assertEquals(0, sim.view().walls().size(), "no walls round the field");
  }

  @Test
  @Krav("FX_R07.05")
  void beyondASoftEdgeAGrowingPullBringsTheShipBack() {
    Simulation sim =
        one(TestWorlds.level(5000, 5000).spawn(100, 2500, 180).edge(LevelDef.EDGE_SOFT));
    // Out at full gas for a second, then hands off.
    run(sim, 120, GAS);
    double out = sim.view().ship(0).x();
    assertTrue(out < 0, "it went beyond the edge: " + out);
    double deepest = out;
    for (int t = 0; t < 120 * 20 && sim.view().ship(0).x() < 0; t++) {
      run(sim, 1, IDLE);
      deepest = Math.min(deepest, sim.view().ship(0).x());
    }
    assertTrue(sim.view().ship(0).x() >= 0, "the pull brought it back in");
    assertTrue(deepest > -2000, "before it went far: " + deepest);
    assertEquals(0, sim.view().walls().size(), "no walls round the field");
  }

  @Test
  @Krav({"FX_R03.15", "FX_R03.09"})
  void theEngineBurnsFuelByItsGasAndADryEngineGivesNothing() {
    Simulation sim =
        one(TestWorlds.level(100_000, 100_000).spawn(10_000, 50_000, 0).fuel(LevelDef.FUEL_PLENTY));
    assertEquals(TANK, sim.view().status(0).fuel());
    run(sim, 120, GAS);
    assertEquals(TANK - ENGINE_RATE, sim.view().status(0).fuel(), 1e-9, "a second at full gas");
    run(sim, 120, List.of(new PlayerInput(0f, 0.5f, 0, Float.NaN)));
    assertEquals(TANK - 1.5 * ENGINE_RATE, sim.view().status(0).fuel(), 1e-9, "a second at half");
    run(sim, 120, IDLE);
    assertEquals(TANK - 1.5 * ENGINE_RATE, sim.view().status(0).fuel(), 1e-9, "none without gas");
    // Burn the rest, then the gas does nothing.
    run(sim, (int) (120 * (TANK - 1.5)) + 2, GAS);
    assertEquals(0, sim.view().status(0).fuel(), 1e-9);
    double speed = sim.view().ship(0).velocityX();
    run(sim, 120, GAS);
    assertEquals(speed, sim.view().ship(0).velocityX(), 1e-9, "a dry engine pushes nothing");
    assertEquals(0f, sim.view().ship(0).thrust(), "and gives no exhaust");
  }

  @Test
  @Krav("FX_R03.09")
  void unlimitedFuelNeverRunsOutAndScarceFuelIsAShareOfTheTank() {
    Simulation unlimited =
        one(
            TestWorlds.level(100_000, 100_000)
                .spawn(10_000, 50_000, 0)
                .fuel(LevelDef.FUEL_UNLIMITED));
    run(unlimited, 120 * 5, GAS);
    assertEquals(TANK, unlimited.view().status(0).fuel(), "unlimited: never burnt");
    Simulation scarce =
        one(TestWorlds.level(100_000, 100_000).spawn(10_000, 50_000, 0).fuel(LevelDef.FUEL_SCARCE));
    // fuel.scarceShare 0.3 of the tank.
    assertEquals(0.3 * TANK, scarce.view().status(0).fuel(), 1e-9, "scarce");
  }

  @Test
  @Krav("FX_R03.09")
  void aShipComesBackWithTheShareOfATankItStartedWith() {
    // Scarce fuel, and a deadly wall right in front: the ship dies at once and comes back.
    Simulation sim =
        one(
            TestWorlds.level(100_000, 100_000)
                .spawn(10_000, 50_000, 0)
                .wall("w", 10_020, 49_000, 10_100, 49_000, 10_100, 51_000, 10_020, 51_000)
                .deadlyWalls()
                .fuel(LevelDef.FUEL_SCARCE));
    run(sim, 60, GAS);
    assertTrue(sim.view().status(0).destroyed(), "into the wall");
    for (int t = 0; t < 120 * 5 && sim.view().status(0).destroyed(); t++) {
      run(sim, 1, IDLE);
    }
    assertEquals(0.3 * TANK, sim.view().status(0).fuel(), 1e-9, "back with the scarce share");
  }
}
