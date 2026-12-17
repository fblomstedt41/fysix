package net.force2dev.fysix2.sim;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import net.force2dev.fysix2.format.api.FormatVersion;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.ShipDef;
import net.force2dev.fysix2.format.api.SideThrustersDef;
import net.force2dev.fysix2.sim.api.MatchSetup;
import net.force2dev.fysix2.sim.api.Pilot;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.ShipState;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.sim.api.Simulations;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * Side thrusters push a ship sideways, and as their force does not act through its centre of mass
 * they turn it too, until its stabiliser stops the turn (FX_R03.14, docs/adr/0112).
 */
class SideThrustersTest {

  private static final double DT = 1.0 / 120;

  private static final PlayerInput LEFT =
      new PlayerInput(0f, 0f, PlayerInput.BUTTON_SIDE_LEFT, Float.NaN);

  private static final PlayerInput RIGHT =
      new PlayerInput(0f, 0f, PlayerInput.BUTTON_SIDE_RIGHT, Float.NaN);

  private static final PlayerInput BOTH =
      new PlayerInput(
          0f, 0f, PlayerInput.BUTTON_SIDE_LEFT | PlayerInput.BUTTON_SIDE_RIGHT, Float.NaN);

  /** The fighter (radius 6, mass 10 and 1 of fuel, 300 degrees a second) with side thrusters. */
  private static ShipDef withThrusters(double force, double offset, double settle) {
    ShipDef f = TestWorlds.fighter();
    return new ShipDef(
        FormatVersion.SHIP,
        "sidewise",
        f.shape(),
        f.radius(),
        f.mass(),
        f.engineForce(),
        f.turnRate(),
        f.hull(),
        f.shield(),
        f.shieldDelay(),
        f.shieldRate(),
        f.energy(),
        f.energyRate(),
        f.fuel(),
        f.fuelMass(),
        f.weapons(),
        f.equipment(),
        f.magazines(),
        null,
        new SideThrustersDef(force, offset, settle));
  }

  /** One ship in open space, pointing along x, with no pull. */
  private static Simulation alone(ShipDef ship) {
    return alone(ship, LevelDef.FUEL_UNLIMITED);
  }

  /** One ship in open space, pointing along x, with no pull, and the level's fuel. */
  private static Simulation alone(ShipDef ship, String fuel) {
    return Simulations.create(
        new MatchSetup(
            TestWorlds.level(100_000, 100_000).fuel(fuel).spawn(50_000, 50_000, 0).build(),
            TestWorlds.tuning(),
            TestWorlds.modern(),
            List.of(TestWorlds.cannon()),
            List.of(new Pilot(ship, 0, 3)),
            0L));
  }

  private static void hold(Simulation sim, int ticks, PlayerInput input) {
    TestWorlds.run(sim, ticks, input);
  }

  @Test
  @Krav("FX_R03.14")
  void heldLeftTheThrustersPushTheShipToItsLeftAndTurnItAsTheirForceActsAheadOfTheCentre() {
    Simulation sim = alone(withThrusters(1000, 2, 0.5));
    double mass = sim.view().status(0).mass();
    hold(sim, 1, LEFT);
    ShipState ship = sim.view().ship(0);
    // A force of 1 000 acting 2 e ahead of the centre of a disc of radius 6: the ship's moment of
    // inertia is its mass times 36 over 2.
    double turn = 1000 * 2 / (mass * 6 * 6 / 2) * DT;
    assertEquals(turn, ship.turnRate(), 1e-12, "a turn to the left, counter-clockwise");
    assertEquals(turn * DT, ship.heading(), 1e-12);
    double push = 1000 / mass * DT;
    assertEquals(push * Math.cos(ship.heading()), ship.velocityY(), 1e-12, "pushed to the left");
    assertEquals(-push * Math.sin(ship.heading()), ship.velocityX(), 1e-12);
    assertEquals(1000 / 2200.0, ship.side(), 1e-15, "the push as a share of the engine's force");
    hold(sim, 1, RIGHT);
    assertEquals(-1000 / 2200.0, sim.view().ship(0).side(), 1e-15);
    hold(sim, 1, PlayerInput.NONE);
    assertEquals(0, sim.view().ship(0).side());
  }

  @Test
  @Krav("FX_R03.14")
  void behindTheCentreTheThrustersTurnTheShipTheOtherWayAndThroughItNotAtAll() {
    Simulation behind = alone(withThrusters(1000, -2, 0.5));
    hold(behind, 12, LEFT);
    assertTrue(
        behind.view().ship(0).turnRate() < 0, "pushed left behind the centre, it turns right");
    assertTrue(behind.view().ship(0).velocityY() > 0, "and still goes left");

    Simulation through = alone(withThrusters(1000, 0, 0.5));
    hold(through, 12, LEFT);
    assertEquals(0, through.view().ship(0).turnRate());
    assertEquals(0, through.view().ship(0).heading());
    assertEquals(0, through.view().ship(0).velocityX(), 1e-12, "straight sideways");
    assertTrue(through.view().ship(0).velocityY() > 0);

    Simulation right = alone(withThrusters(1000, 2, 0.5));
    hold(right, 12, RIGHT);
    assertTrue(right.view().ship(0).turnRate() < 0, "pushed right ahead of the centre: right");
    assertTrue(right.view().ship(0).velocityY() < 0, "and to the right");

    Simulation both = alone(withThrusters(1000, 2, 0.5));
    hold(both, 12, BOTH);
    assertEquals(0, both.view().ship(0).turnRate(), "both sides at once push neither way");
    assertEquals(0, both.view().ship(0).velocityY());
  }

  @Test
  @Krav("FX_R03.14")
  void onceTheThrustersStopTheStabiliserStopsTheTurnAtTheClassesTurnRateOverItsSettlingTime() {
    Simulation sim = alone(withThrusters(1000, 2, 0.5));
    hold(sim, 12, LEFT);
    double spin = sim.view().ship(0).turnRate();
    double full = Math.toRadians(300);
    double stop = full / 0.5 * DT;
    hold(sim, 1, PlayerInput.NONE);
    assertEquals(spin - stop, sim.view().ship(0).turnRate(), 1e-12);
    int left = (int) Math.ceil((spin - stop) / stop);
    hold(sim, left, PlayerInput.NONE);
    assertEquals(0, sim.view().ship(0).turnRate(), "stopped");
    double heading = sim.view().ship(0).heading();
    hold(sim, 60, PlayerInput.NONE);
    assertEquals(heading, sim.view().ship(0).heading(), "and it turns no more");
  }

  @Test
  @Krav("FX_R03.14")
  void theTurnFromTheThrustersIsNeverFasterThanTheClassesTurnRate() {
    Simulation sim = alone(withThrusters(1000, 6, 0.5));
    hold(sim, 240, LEFT);
    assertEquals(Math.toRadians(300), sim.view().ship(0).turnRate(), 1e-12);
  }

  @Test
  @Krav({"FX_R03.14", "FX_R02.01"})
  void aClassWithoutSideThrustersTakesNoNoticeOfTheirButtons() {
    Simulation sim = alone(TestWorlds.fighter());
    hold(sim, 60, LEFT);
    ShipState ship = sim.view().ship(0);
    assertEquals(0, ship.turnRate());
    assertEquals(0, ship.heading());
    assertEquals(0, ship.velocityX());
    assertEquals(0, ship.velocityY());
  }

  @Test
  @Krav("FX_R03.14")
  void theThrustersBurnFuelByTheirShareOfTheEngineAndAreDeadOnAnEmptyTank() {
    Simulation sim = alone(withThrusters(1100, 2, 0.5), LevelDef.FUEL_PLENTY);
    double fuel = sim.view().status(0).fuel();
    hold(sim, 1, LEFT);
    // The test tuning burns 1 unit a second at full throttle; 1 100 is half the engine's 2 200.
    assertEquals(fuel - 0.5 * DT, sim.view().status(0).fuel(), 1e-12);
    hold(sim, (int) Math.ceil(fuel / (0.5 * DT)), LEFT);
    assertEquals(0, sim.view().status(0).fuel());
    double vy = sim.view().ship(0).velocityY();
    double vx = sim.view().ship(0).velocityX();
    hold(sim, 10, LEFT);
    assertEquals(vy, sim.view().ship(0).velocityY(), 1e-12, "an empty tank pushes no more");
    assertEquals(vx, sim.view().ship(0).velocityX(), 1e-12);
  }
}
