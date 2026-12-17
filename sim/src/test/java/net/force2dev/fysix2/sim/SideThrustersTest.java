package net.force2dev.fysix2.sim;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.format.api.FormatVersion;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.ShipDef;
import net.force2dev.fysix2.format.api.SideThrustersDef;
import net.force2dev.fysix2.sim.api.Ability;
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
  void thePilotsTurnAndTheThrustersTurnTogetherAreNeverFasterThanTheClassesTurnRate() {
    Simulation sim = alone(withThrusters(1000, 6, 0.5));
    double full = Math.toRadians(300);
    // The thrusters build a turn to the left of their own, the pilot then turns left (a negative
    // command) with them, and then, with them let go, while their turn dies away.
    PlayerInput both = new PlayerInput(-1f, 0f, PlayerInput.BUTTON_SIDE_LEFT, Float.NaN);
    PlayerInput turnOnly = TestWorlds.turn(-1f);
    List<PlayerInput> script = new ArrayList<>();
    for (PlayerInput input : List.of(LEFT, both, PlayerInput.NONE, LEFT, turnOnly)) {
      for (int t = 0; t < 120; t++) {
        script.add(input);
      }
    }
    double fastest = 0;
    for (PlayerInput input : script) {
      hold(sim, 1, input);
      fastest = Math.max(fastest, sim.view().ship(0).turnRate());
    }
    assertEquals(full, fastest, 1e-12, "the class's turn rate, reached and never passed");
    assertEquals(full, sim.view().ship(0).turnRate(), 1e-12, "the pilot's own turn is left");
  }

  /** A floor with a weak pull, and a fighter with side thrusters just above it, nose up. */
  private static Simulation aboveAFloor(double offset, double settle, double height) {
    return Simulations.create(
        new MatchSetup(
            TestWorlds.level(4000, 4000)
                .box("floor", 0, 0, 4000, 100)
                .uniformGravity(0, -5)
                .fuel(LevelDef.FUEL_PLENTY)
                .spawn(2000, height, 90)
                .build(),
            TestWorlds.tuning(),
            TestWorlds.modern(),
            List.of(TestWorlds.cannon()),
            List.of(new Pilot(withThrusters(1000, offset, settle), 0, 3)),
            0L));
  }

  @Test
  void aLandedShipsThrustersNeitherMoveItNorBurnFuel() {
    Simulation sim = aboveAFloor(2, 0.5, 110);
    for (int t = 0; t < 120 * 10 && !sim.view().ship(0).landed(); t++) {
      hold(sim, 1, PlayerInput.NONE);
    }
    assertTrue(sim.view().ship(0).landed(), "landed on the floor");
    ShipState before = sim.view().ship(0);
    double fuel = sim.view().status(0).fuel();
    hold(sim, 120, LEFT);
    ShipState after = sim.view().ship(0);
    assertTrue(after.landed(), "still landed");
    assertEquals(before.x(), after.x());
    assertEquals(before.y(), after.y());
    assertEquals(before.heading(), after.heading());
    assertEquals(0, after.side(), "no exhaust");
    assertEquals(fuel, sim.view().status(0).fuel(), "no fuel burnt");
  }

  @Test
  void aShipThatTouchesDownWhileTheThrustersTurnItKeepsNoTurnOnceLandedNorAfterLiftOff() {
    // A stabiliser so slow that the turn of a short push is still there when the ship touches down.
    Simulation sim = aboveAFloor(2, 100, 110);
    hold(sim, 2, LEFT);
    for (int t = 0; t < 120 * 10 && !sim.view().ship(0).landed(); t++) {
      assertTrue(sim.view().ship(0).turnRate() > 0, "still turning before it lands");
      hold(sim, 1, PlayerInput.NONE);
    }
    assertTrue(sim.view().ship(0).landed(), "landed on the floor");
    // The step of the touchdown reports the turn it had; from the next, the ship sits still.
    hold(sim, 1, PlayerInput.NONE);
    assertEquals(0, sim.view().ship(0).turnRate(), "no turn once landed");
    double heading = sim.view().ship(0).heading();
    hold(sim, 30, PlayerInput.NONE);
    assertEquals(heading, sim.view().ship(0).heading(), "nor while it sits");
    hold(sim, 30, TestWorlds.thrust());
    assertTrue(!sim.view().ship(0).landed(), "lifted off by the engine");
    assertEquals(heading, sim.view().ship(0).heading(), 1e-12, "and with no turn left over");
  }

  @Test
  void theThrustersBurnTheirShareInAnAfterburnerBurstToo() {
    Simulation sim =
        Simulations.create(
            new MatchSetup(
                TestWorlds.level(100_000, 100_000)
                    .fuel(LevelDef.FUEL_PLENTY)
                    .spawn(50_000, 50_000, 0)
                    .build(),
                TestWorlds.tuning(),
                TestWorlds.modern(),
                List.of(TestWorlds.cannon()),
                List.of(new Pilot(withThrusters(1100, 0, 0.5), 0, 3, Ability.AFTERBURNER)),
                0L));
    double fuel = sim.view().status(0).fuel();
    hold(
        sim,
        60,
        new PlayerInput(
            0f, 0f, PlayerInput.BUTTON_ABILITY | PlayerInput.BUTTON_SIDE_LEFT, Float.NaN));
    // The burst's 10 units in half a second, and the thrusters' half of the engine's rate as well.
    assertEquals(fuel - 10 - 0.5 * 0.5, sim.view().status(0).fuel(), 1e-9);
  }

  @Test
  void withAimSteeringTheNoseStaysOnTheAimWhileTheThrustersPush() {
    Simulation sim = alone(withThrusters(1000, 2, 0.5));
    hold(sim, 240, new PlayerInput(0f, 0f, PlayerInput.BUTTON_SIDE_LEFT, 0f));
    double off = Math.abs(Math.IEEEremainder(sim.view().ship(0).heading(), 2 * Math.PI));
    assertTrue(off < Math.toRadians(1), "the nose is " + Math.toDegrees(off) + "° off the aim");
  }

  @Test
  void withAimSteeringTheShipComesToRestOnTheAimWithoutPassingItOnceTheThrustersStop() {
    Simulation sim = alone(withThrusters(1000, 6, 0.5));
    float aim = (float) Math.toRadians(-170);
    // The thrusters turn the ship left while the aim lies far to its right.
    hold(sim, 60, new PlayerInput(0f, 0f, PlayerInput.BUTTON_SIDE_LEFT, aim));
    // Let go: the whole turn stays within the class's rate, and the ship comes to rest on the aim
    // without passing it.
    hold(sim, 60, new PlayerInput(0f, 0f, 0, aim));
    double full = Math.toRadians(300);
    double before = Math.IEEEremainder(sim.view().ship(0).heading() - aim, 2 * Math.PI);
    for (int t = 0; t < 240; t++) {
      hold(sim, 1, new PlayerInput(0f, 0f, 0, aim));
      ShipState ship = sim.view().ship(0);
      assertTrue(Math.abs(ship.turnRate()) <= full + 1e-12, "step " + t + ": " + ship.turnRate());
      double off = Math.IEEEremainder(ship.heading() - aim, 2 * Math.PI);
      assertTrue(Math.signum(off) != -Math.signum(before), "passed the aim at step " + t);
    }
    double off = Math.IEEEremainder(sim.view().ship(0).heading() - aim, 2 * Math.PI);
    assertEquals(0, off, 1e-6, "on the aim");
    assertEquals(0, sim.view().ship(0).turnRate(), 1e-9, "and still");
  }

  @Test
  void unusedThrustersLeaveTheStateSumAsAClassWithoutThemHasIt() {
    Simulation with = alone(withThrusters(1000, 2, 0.5));
    Simulation without = alone(TestWorlds.fighter());
    PlayerInput[] script = {
      TestWorlds.thrust(),
      TestWorlds.turn(1f),
      new PlayerInput(-0.5f, 0.7f, PlayerInput.BUTTON_FIRE, Float.NaN),
      new PlayerInput(0f, 0f, 0, 2f),
      PlayerInput.NONE
    };
    for (int t = 0; t < 1200; t++) {
      PlayerInput input = script[(t / 37) % script.length];
      hold(with, 1, input);
      hold(without, 1, input);
      assertEquals(without.stateHash(), with.stateHash(), "step " + t);
    }
  }

  @Test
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
  void theThrustersBurnFuelByTheirShareOfTheEngineAndAreDeadOnAnEmptyTank() {
    // Through the centre, so that the ship does not turn and the empty tank's push shows plainly.
    Simulation sim = alone(withThrusters(1100, 0, 0.5), LevelDef.FUEL_PLENTY);
    double fuel = sim.view().status(0).fuel();
    hold(sim, 1, LEFT);
    // The test tuning burns 1 unit a second at full throttle; 1 100 is half the engine's 2 200.
    assertEquals(fuel - 0.5 * DT, sim.view().status(0).fuel(), 1e-12);
    // Left and right in turn burn the tank without taking the ship out of the level.
    for (int t = (int) Math.ceil(fuel / (0.5 * DT)); t > 0; t--) {
      hold(sim, 1, t % 2 == 0 ? LEFT : RIGHT);
    }
    assertEquals(0, sim.view().status(0).fuel());
    double vy = sim.view().ship(0).velocityY();
    double vx = sim.view().ship(0).velocityX();
    hold(sim, 10, LEFT);
    assertEquals(vy, sim.view().ship(0).velocityY(), 1e-12, "an empty tank pushes no more");
    assertEquals(vx, sim.view().ship(0).velocityX(), 1e-12);
  }
}
