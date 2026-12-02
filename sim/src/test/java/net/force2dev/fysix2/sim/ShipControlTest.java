package net.force2dev.fysix2.sim;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import net.force2dev.fysix2.format.api.FormatVersion;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.format.api.ShipDef;
import net.force2dev.fysix2.sim.api.Command;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.ShipState;
import net.force2dev.fysix2.sim.api.ShipStatus;
import net.force2dev.fysix2.sim.api.SimEvent;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.sim.api.Simulations;
import net.force2dev.fysix2.sim.api.TickInput;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

class ShipControlTest {

  private static final double TURN_RATE = Math.toRadians(300);

  /** Empty space, no gravity, ship in the middle pointing right. */
  private static Simulation space() {
    LevelDef level = TestWorlds.level(100_000, 100_000).spawn(50_000, 50_000, 0).build();
    return Simulations.create(level, TestWorlds.tuning(), 1);
  }

  private static ShipState ship(Simulation sim) {
    return sim.view().ship(0);
  }

  @Test
  @Krav("FX_R02.01")
  void turningReachesFullRateWithinATenthOfASecondAndStopsWithinAHalfTenth() {
    Simulation sim = space();
    TestWorlds.run(sim, 11, TestWorlds.turn(1f));
    assertTrue(
        Math.abs(ship(sim).turnRate()) < TURN_RATE, "should still be ramping after 11 steps");
    TestWorlds.run(sim, 1, TestWorlds.turn(1f));
    assertEquals(-TURN_RATE, ship(sim).turnRate(), 1e-9, "full rate after 12 steps = 0.1 s");
    TestWorlds.run(sim, 60, TestWorlds.turn(1f));
    assertEquals(-TURN_RATE, ship(sim).turnRate(), 1e-9, "the rate never exceeds its maximum");
    TestWorlds.coast(sim, 6);
    assertEquals(0.0, ship(sim).turnRate(), 1e-9, "stopped 6 steps = 0.05 s after release");
  }

  @Test
  @Krav({"FX_R02.01", "FX_R04.29"})
  void rightIsClockwiseAndLeftIsCounterClockwise() {
    Simulation right = space();
    TestWorlds.run(right, 30, TestWorlds.turn(1f));
    assertTrue(ship(right).heading() < 0, "turning right decreases the angle");
    Simulation left = space();
    TestWorlds.run(left, 30, TestWorlds.turn(-1f));
    assertEquals(-ship(right).heading(), ship(left).heading(), 1e-12);
  }

  @Test
  @Krav("FX_R02.03")
  void rotationIsMeasuredPerSecondOfGameTime() {
    Simulation sim = space();
    // One second of full turn: 300 degrees, less what the 0.1 s ramp-up loses (about 13.75).
    TestWorlds.run(sim, 120, TestWorlds.turn(-1f));
    double heading = Math.toDegrees(ship(sim).heading());
    double unwrapped = heading < 0 ? heading + 360 : heading;
    assertEquals(300 - 13.75, unwrapped, 0.01);
  }

  @Test
  @Krav("FX_R02.02")
  void thrustIsAddedToTheVelocityAndNeverReplacesIt() {
    Simulation sim = space();
    // Get moving to the right, then turn to point straight up and thrust again.
    TestWorlds.run(sim, 120, TestWorlds.thrust());
    double sideways = ship(sim).velocityX();
    assertEquals(200.0, sideways, 1e-9, "one second at 200 e/s² from rest");
    TestWorlds.run(sim, 90, new PlayerInput(0f, 0f, 0, (float) (Math.PI / 2)));
    assertEquals(Math.PI / 2, ship(sim).heading(), 1e-4);
    TestWorlds.run(sim, 60, new PlayerInput(0f, 1f, 0, (float) (Math.PI / 2)));
    assertEquals(sideways, ship(sim).velocityX(), 1e-3, "the old motion is kept");
    assertEquals(100.0, ship(sim).velocityY(), 1e-3, "half a second of thrust upward is added");
  }

  @Test
  @Krav("FX_R04.02")
  void positionMovesWithTheNewVelocity() {
    Simulation sim = space();
    TestWorlds.run(sim, 1, TestWorlds.thrust());
    double dt = 1.0 / 120.0;
    assertEquals(200.0 * dt, ship(sim).velocityX(), 1e-12);
    // Semi-implicit Euler: the first step already moves with the velocity it just gained.
    assertEquals(50_000 + 200.0 * dt * dt, ship(sim).x(), 1e-9);
  }

  @Test
  @Krav("FX_R02.01")
  void pointThereSteeringTurnsTheShortWayAndSettlesOnTheAim() {
    Simulation sim = space();
    float aim = (float) Math.toRadians(-150);
    TestWorlds.run(sim, 120, new PlayerInput(0f, 0f, 0, aim));
    assertEquals(aim, ship(sim).heading(), 1e-4);
    assertEquals(0.0, ship(sim).turnRate(), 1e-3, "no wobble once on the aim");
    Simulation other = space();
    TestWorlds.run(other, 20, new PlayerInput(0f, 0f, 0, aim));
    assertTrue(ship(other).heading() < 0, "the short way to -150 degrees is clockwise");
  }

  @Test
  @Krav("FX_R04.04")
  void aFieldAHundredThousandWideKeepsFullPrecisionAtItsFarEdge() {
    LevelDef level = TestWorlds.level(100_000, 100_000).spawn(99_990, 99_990, 0).build();
    Simulation sim = Simulations.create(level, TestWorlds.tuning(), 1);
    double before = ship(sim).x();
    TestWorlds.run(sim, 1, TestWorlds.thrust());
    // The first step moves the ship 200 / 120² = 0.0139 e. In single precision at 100 000 the
    // smallest step is 0.0078 e; in double it is exact to many more digits.
    assertEquals(200.0 / 14400.0, ship(sim).x() - before, 1e-10);
  }

  @Test
  @Krav("FX_R04.15")
  void speedNeverExceedsTheHardCap() {
    // With the soft cap out of the way, the hard cap is what stops a very strong engine.
    LevelDef level = TestWorlds.level(100_000, 100_000).spawn(1000, 50_000, 0).build();
    Simulation sim =
        Simulations.create(
            level,
            TestWorlds.tuning().with("ship.thrustAccel", 5000.0).with("speed.softCap", 9000.0),
            1);
    TestWorlds.run(sim, 240, TestWorlds.thrust());
    assertEquals(1500.0, ship(sim).speed(), 1e-9);
  }

  @Test
  @Krav("FX_R04.15")
  void inOpenSpaceTheEngineTakesTheShipToTheSoftCapAndNoFurther() {
    Simulation sim = space();
    TestWorlds.run(sim, 120 * 10, TestWorlds.thrust());
    assertEquals(450.0, ship(sim).speed(), 1e-9, "ten seconds at 200 e/s² would give 2000");
    // The engine can still turn the velocity: thrust across the motion keeps the speed and bends
    // the course.
    double before = Math.atan2(ship(sim).velocityY(), ship(sim).velocityX());
    TestWorlds.run(sim, 120, new PlayerInput(0f, 1f, 0, (float) (Math.PI / 2)));
    assertEquals(450.0, ship(sim).speed(), 1e-9);
    double after = Math.atan2(ship(sim).velocityY(), ship(sim).velocityX());
    assertTrue(after - before > 0.2, "the course turned from " + before + " to " + after);
    // And it can brake: thrust against the motion is not held back.
    TestWorlds.run(sim, 120, new PlayerInput(0f, 1f, 0, (float) (after + Math.PI)));
    assertTrue(ship(sim).speed() < 330, "braking for a second: " + ship(sim).speed());
  }

  @Test
  @Krav({"FX_R04.15", "FX_R07.03.03", "FX_R07.03.09"})
  void aGravityPointsReachAndAZoneThatMovesThingsAreNotBrakedByTheSoftCap() {
    // Three loose objects at 750 e/s, 300 over the cap: one within the reach of a gravity point
    // too weak to matter, one in a zone with a current along its way, one in open space. Only the
    // last is braked; the zone's current carries its object at the current's own 1,200 e/s.
    LevelDef level =
        TestWorlds.level(100_000, 100_000)
            .point("svag", 20_000, 20_000, 10, 0.001, 20_000)
            .zone(
                "vind",
                0,
                45_000,
                100_000,
                55_000,
                new Point(0, 0),
                2,
                new Point(1200, 0),
                0,
                false)
            .free("vid-punkten", 15_000, 20_000, 750, 0, 5)
            .free("i-vinden", 10_000, 50_000, 750, 0, 5)
            .free("fri", 10_000, 80_000, 750, 0, 5)
            .spawn(1000, 1000, 0)
            .build();
    Simulation sim = Simulations.create(level, TestWorlds.tuning(), 1);
    TestWorlds.coast(sim, 360);
    assertEquals(750.0, sim.view().freeBody(0).velocityX(), 0.01, "within the point's reach");
    // The zone's drag of 2 closes all but e^-6 of the 450 e/s gap in three seconds.
    assertEquals(
        1200 - 450 * Math.exp(-6),
        sim.view().freeBody(1).velocityX(),
        0.01,
        "carried toward the current's speed");
    assertEquals(450 + 300 / Math.E, sim.view().freeBody(2).velocityX(), 0.01, "open space");
  }

  @Test
  @Krav("FX_R04.15")
  void speedAboveTheSoftCapInOpenSpaceFallsBackWithTheTimeConstant() {
    // A loose object starts at 750 e/s in empty space: 300 over the cap. After three seconds, one
    // time constant, 300/e is left; it never goes below the cap.
    LevelDef level =
        TestWorlds.level(100_000, 100_000)
            .free("fast", 10_000, 50_000, 750, 0, 5)
            .free("slow", 10_000, 60_000, 400, 0, 5)
            .spawn(1000, 1000, 0)
            .build();
    Simulation sim = Simulations.create(level, TestWorlds.tuning(), 1);
    TestWorlds.coast(sim, 360);
    assertEquals(450 + 300 / Math.E, sim.view().freeBody(0).velocityX(), 0.01);
    assertEquals(400.0, sim.view().freeBody(1).velocityX(), 0.0, "below the cap nothing is taken");
    TestWorlds.coast(sim, 120 * 60);
    assertEquals(450.0, sim.view().freeBody(0).velocityX(), 1e-6);
  }

  @Test
  @Krav("FX_R18.20")
  void aTuningCommandTakesEffectFromItsStepAndIsPartOfTheInput() {
    Simulation sim = space();
    sim.step(
        new TickInput(
            0,
            List.of(TestWorlds.thrust()),
            List.of(new Command.SetTuning("ship.thrustAccel", 480))),
        event -> {});
    assertEquals(480.0 / 120.0, ship(sim).velocityX(), 1e-12);
  }

  @Test
  @Krav("FX_R18.20")
  void aBadStepIsRefusedAndLeavesTheWorldUnchanged() {
    Simulation sim = space();
    TestWorlds.run(sim, 5, TestWorlds.thrust());
    long hash = sim.stateHash();
    assertThrows(
        IllegalArgumentException.class,
        () -> sim.step(new TickInput(3, List.of(PlayerInput.NONE), List.of()), event -> {}));
    assertThrows(
        IllegalArgumentException.class,
        () ->
            sim.step(
                new TickInput(5, List.of(PlayerInput.NONE, PlayerInput.NONE), List.of()),
                event -> {}));
    assertThrows(
        IllegalArgumentException.class,
        () ->
            sim.step(
                new TickInput(
                    5,
                    List.of(PlayerInput.NONE),
                    List.of(
                        new Command.SetTuning("ship.thrustAccel", 1),
                        new Command.SetTuning("camera.zoom", 2))),
                event -> {}));
    assertEquals(hash, sim.stateHash());
    assertEquals(5, sim.tick());
    TestWorlds.run(sim, 1, TestWorlds.thrust());
    assertEquals(
        200.0 * 6 / 120.0, ship(sim).velocityX(), 1e-9, "the refused tuning was not applied");
  }

  @Test
  @Krav("FX_R02.02")
  void underClassicRulesThrustIsAddedToTheVelocityToo() {
    // Classic has no soft cap, so the engine's push takes another way through the simulation.
    LevelDef level = TestWorlds.level(100_000, 100_000).spawn(50_000, 50_000, 0).build();
    Simulation sim =
        Simulations.create(TestWorlds.match(level, TestWorlds.classic(), TestWorlds.fighter()));
    // Half a second of thrust to the right: 100 e/s. Then the nose turned straight up.
    TestWorlds.runAll(sim, 60, List.of(TestWorlds.thrust()));
    TestWorlds.runAll(sim, 120, List.of(new PlayerInput(0f, 0f, 0, (float) (Math.PI / 2))));
    ShipState before = ship(sim);
    TestWorlds.runAll(sim, 60, List.of(new PlayerInput(0f, 1f, 0, (float) (Math.PI / 2))));
    ShipState after = ship(sim);
    assertEquals(before.velocityX(), after.velocityX(), 1e-3, "the sideways motion is kept");
    assertEquals(before.velocityY() + 100, after.velocityY(), 1e-3, "half a second of 200 e/s²");
  }

  @Test
  @Krav("FX_R03.01")
  void aShipClassUnlikeTheFighterFliesByTheValuesInItsOwnFile() {
    // Every value differs from the fighter's: radius 8, mass 14, engine 3000, 200 degrees a second,
    // hull 70, shield 30, energy 40, fuel 60 at 0.02 each, and no weapon.
    ShipDef heavy =
        new ShipDef(
            FormatVersion.SHIP,
            "heavy",
            List.of(new Point(9, 0), new Point(-7, 6), new Point(-7, -6)),
            8,
            14,
            3000,
            200,
            70,
            30,
            3,
            10,
            40,
            20,
            60,
            0.02,
            List.of());
    LevelDef level = TestWorlds.level(100_000, 100_000).spawn(50_000, 50_000, 0).build();
    Simulation sim = Simulations.create(TestWorlds.match(level, TestWorlds.modern(), heavy));
    ShipStatus status = sim.view().status(0);
    assertEquals(70.0, status.hull());
    assertEquals(30.0, status.shield());
    assertEquals(40.0, status.energy());
    assertEquals(60.0, status.fuel());
    assertEquals(8.0, ship(sim).radius());
    // A step of thrust: 3000 / (14 + 60 * 0.02) e/s² for 1/120 s.
    TestWorlds.runAll(sim, 1, List.of(TestWorlds.thrust()));
    assertEquals(3000 / 15.2 / 120, ship(sim).velocityX(), 1e-9, "engine and mass");
    // Turning at full rate.
    TestWorlds.runAll(sim, 30, List.of(TestWorlds.turn(1f)));
    assertEquals(Math.toRadians(200), Math.abs(ship(sim).turnRate()), 1e-9, "turn rate");
    // No weapon mounted: the trigger does nothing.
    List<SimEvent> events =
        TestWorlds.runAll(
            sim, 60, List.of(new PlayerInput(0f, 0f, PlayerInput.BUTTON_FIRE, Float.NaN)));
    assertTrue(events.stream().noneMatch(e -> e instanceof SimEvent.Fired), events.toString());
  }

  @Test
  @Krav("FX_R03.01")
  void aShipClassFiresItsOwnWeaponRechargesToItsOwnEnergyAndComesBackWithItsOwnHull() {
    ShipDef heavy =
        new ShipDef(
            FormatVersion.SHIP,
            "heavy",
            List.of(new Point(9, 0), new Point(-7, 6), new Point(-7, -6)),
            8,
            14,
            3000,
            200,
            70,
            30,
            3,
            10,
            40,
            20,
            60,
            0.02,
            List.of("cannon"));
    net.force2dev.fysix2.format.api.WeaponDef c = TestWorlds.cannon();
    net.force2dev.fysix2.format.api.WeaponDef spare =
        new net.force2dev.fysix2.format.api.WeaponDef(
            FormatVersion.WEAPON, "spare", 300, 2, 0.05, 1.5, 5, 0, 1, 1, 4, 0, 4);
    // A wall that destroys a ship which touches it, right in front of the ship.
    LevelDef level =
        TestWorlds.level(100_000, 100_000)
            .box("wall", 50_200, 49_000, 50_300, 51_000)
            .spawn(50_000, 50_000, 0)
            .deadlyWalls()
            .build();
    Simulation sim =
        Simulations.create(
            new net.force2dev.fysix2.sim.api.MatchSetup(
                level,
                TestWorlds.tuning(),
                TestWorlds.classic(),
                List.of(spare, c),
                List.of(new net.force2dev.fysix2.sim.api.Pilot(heavy, 0, 3)),
                0L));
    PlayerInput fire = new PlayerInput(0f, 0f, PlayerInput.BUTTON_FIRE, Float.NaN);
    List<SimEvent> events = TestWorlds.runAll(sim, 1, List.of(fire));
    SimEvent.Fired fired =
        (SimEvent.Fired) events.stream().filter(e -> e instanceof SimEvent.Fired).findFirst().get();
    assertEquals("cannon", fired.weaponId(), "its own weapon, not the match's first");
    // Spent, and a step's recharge at its own 20 a second.
    assertEquals(40.0 - c.energyCost() + 20.0 / 120, sim.view().status(0).energy(), 1e-9);
    TestWorlds.runAll(sim, 120 * 3, List.of(PlayerInput.NONE));
    assertEquals(40.0, sim.view().status(0).energy(), 1e-9, "recharged to its own energy");
    // Into the wall, and back after the wait.
    List<SimEvent> crash = TestWorlds.runAll(sim, 120 * 3, List.of(TestWorlds.thrust()));
    assertTrue(crash.stream().anyMatch(e -> e instanceof SimEvent.Destroyed), "destroyed");
    TestWorlds.runAll(sim, 120 * 3, List.of(PlayerInput.NONE));
    assertTrue(!sim.view().status(0).destroyed(), "back again");
    assertEquals(70.0, sim.view().status(0).hull(), 1e-9, "its own hull");
    assertEquals(30.0, sim.view().status(0).shield(), 1e-9, "its own shield");
    assertEquals(40.0, sim.view().status(0).energy(), 1e-9, "its own energy");
    assertEquals(60.0, sim.view().status(0).fuel(), 1e-9, "its own fuel");
  }
}
