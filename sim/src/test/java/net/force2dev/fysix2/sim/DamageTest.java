package net.force2dev.fysix2.sim;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.RuleSet;
import net.force2dev.fysix2.format.api.ShipDef;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.ShipState;
import net.force2dev.fysix2.sim.api.SimEvent;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.sim.api.Simulations;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/** What hurts a ship besides shots: walls, bodies and other ships (W3). */
class DamageTest {

  private static final PlayerInput IDLE = PlayerInput.NONE;

  private static <T extends SimEvent> List<T> only(List<SimEvent> events, Class<T> type) {
    List<T> found = new ArrayList<>();
    for (SimEvent event : events) {
      if (type.isInstance(event)) {
        found.add(type.cast(event));
      }
    }
    return found;
  }

  /** A ship pointing right at a wall 1000 e away. */
  private static LevelDef wallAhead(boolean deadly) {
    TestWorlds.Builder level =
        TestWorlds.level(100_000, 100_000)
            .wall("wall", 11_000, 9_000, 11_100, 9_000, 11_100, 11_000, 11_000, 11_000)
            .spawn(10_000, 10_000, 0);
    if (deadly) {
      level.deadlyWalls();
    }
    return level.build();
  }

  /** Thrusts for a given number of steps, then coasts until the ship has met the wall. */
  private static List<SimEvent> runInto(Simulation sim, int thrustSteps) {
    List<SimEvent> events =
        new ArrayList<>(TestWorlds.runAll(sim, thrustSteps, List.of(TestWorlds.thrust())));
    for (int t = 0; t < 120 * 60 && only(events, SimEvent.Collided.class).isEmpty(); t++) {
      events.addAll(TestWorlds.runAll(sim, 1, List.of(IDLE)));
    }
    events.addAll(TestWorlds.runAll(sim, 10, List.of(IDLE)));
    return events;
  }

  @Test
  @Krav("FX_R02.08")
  void aWallIsFreeToTouchSlowlyAndHurtsMoreTheHarderItIsHit() {
    Simulation slow =
        Simulations.create(
            TestWorlds.match(wallAhead(false), TestWorlds.modern(), TestWorlds.fighter()));
    List<SimEvent> soft = runInto(slow, 30);
    assertEquals(1, only(soft, SimEvent.Collided.class).size());
    assertTrue(only(soft, SimEvent.Collided.class).get(0).impactSpeed() < 80);
    assertEquals(List.of(), only(soft, SimEvent.Damaged.class), "below the threshold it is free");
    assertTrue(slow.view().ship(0).velocityX() < 0, "it bounced");
    Simulation fast =
        Simulations.create(
            TestWorlds.match(wallAhead(false), TestWorlds.modern(), TestWorlds.fighter()));
    List<SimEvent> hard = runInto(fast, 120);
    double impact = only(hard, SimEvent.Collided.class).get(0).impactSpeed();
    assertEquals(200.0, impact, 1.0);
    List<SimEvent.Damaged> hurt = only(hard, SimEvent.Damaged.class);
    assertEquals(1, hurt.size());
    assertEquals(SimEvent.DamageCause.WALL, hurt.get(0).cause());
    assertEquals(-1, hurt.get(0).by());
    // Half a point for every e/s above 80 toward the wall.
    assertEquals((impact - 80) * 0.5, hurt.get(0).shieldLoss() + hurt.get(0).hullLoss(), 1e-9);
    assertTrue(fast.view().ship(0).velocityX() < 0, "it bounced");
  }

  @Test
  @Krav("FX_R02.08")
  void aPlanetHurtsLikeAWall() {
    LevelDef level =
        TestWorlds.level(100_000, 100_000)
            .body("rock", 12_000, 10_000, 500, 1, 600)
            .spawn(10_000, 10_000, 0)
            .build();
    Simulation sim =
        Simulations.create(TestWorlds.match(level, TestWorlds.modern(), TestWorlds.fighter()));
    List<SimEvent> events = runInto(sim, 120);
    List<SimEvent.Damaged> hurt = only(events, SimEvent.Damaged.class);
    assertEquals(1, hurt.size());
    assertEquals(SimEvent.DamageCause.BODY, hurt.get(0).cause());
  }

  @Test
  @Krav({"FX_R02.09", "FX_R09.14"})
  void aDeadlyWallDestroysAShipThatTouchesItHoweverSlowly() {
    Simulation level =
        Simulations.create(
            TestWorlds.match(wallAhead(true), TestWorlds.modern(), TestWorlds.fighter()));
    List<SimEvent> events = runInto(level, 30);
    List<SimEvent.Destroyed> destroyed = only(events, SimEvent.Destroyed.class);
    assertEquals(1, destroyed.size());
    assertEquals(SimEvent.DamageCause.WALL, destroyed.get(0).cause());
    assertTrue(level.view().status(0).destroyed());
    // Classic makes every wall deadly, on any level.
    Simulation classic =
        Simulations.create(
            TestWorlds.match(wallAhead(false), TestWorlds.classic(), TestWorlds.fighter()));
    assertEquals(1, only(runInto(classic, 30), SimEvent.Destroyed.class).size());
    // The flight lab's ship has nothing to lose: the wall only bounces it.
    Simulation lab = Simulations.create(wallAhead(true), TestWorlds.tuning(), 1);
    assertEquals(List.of(), only(runInto(lab, 30), SimEvent.Destroyed.class));
  }

  @Test
  @Krav({"FX_R04.20", "FX_R05.12"})
  void shipsBounceApartByMassAndTheHeavyOneIsMovedLess() {
    ShipDef heavy = TestWorlds.shipClass("heavy", 6, 30, 2200, 300);
    LevelDef level =
        TestWorlds.level(100_000, 100_000)
            .spawn(10_000, 10_000, 0)
            .spawn(10_400, 10_000, 180)
            .build();
    Simulation sim =
        Simulations.create(
            TestWorlds.match(level, TestWorlds.modern(), TestWorlds.fighter(), heavy));
    // A fifth of a second of thrust toward each other: the fighter gets 40 e/s, the heavy one less.
    TestWorlds.runAll(sim, 24, List.of(TestWorlds.thrust(), TestWorlds.thrust()));
    ShipState a = sim.view().ship(0);
    ShipState b = sim.view().ship(1);
    double ma = 11;
    double mb = 31;
    double momentum = ma * a.velocityX() + mb * b.velocityX();
    double closing = a.velocityX() - b.velocityX();
    List<SimEvent> events = new ArrayList<>();
    for (int t = 0; t < 120 * 20 && only(events, SimEvent.ShipsCollided.class).isEmpty(); t++) {
      events.addAll(TestWorlds.runAll(sim, 1, List.of(IDLE, IDLE)));
    }
    assertEquals(1, only(events, SimEvent.ShipsCollided.class).size());
    SimEvent.ShipsCollided hit = only(events, SimEvent.ShipsCollided.class).get(0);
    assertEquals(closing, hit.impactSpeed(), 1e-9);
    ShipState a2 = sim.view().ship(0);
    ShipState b2 = sim.view().ship(1);
    assertEquals(momentum, ma * a2.velocityX() + mb * b2.velocityX(), 1e-9, "momentum is kept");
    assertEquals(-0.5 * closing, a2.velocityX() - b2.velocityX(), 1e-9, "they part at half speed");
    double changeA = Math.abs(a2.velocityX() - a.velocityX());
    double changeB = Math.abs(b2.velocityX() - b.velocityX());
    assertEquals(
        mb / ma, changeA / changeB, 1e-9, "the light one is moved more, by the mass ratio");
    assertTrue(Math.hypot(a2.x() - b2.x(), a2.y() - b2.y()) >= 12 - 1e-9, "not overlapping");
    // The energy of the impact, half of 11·31/42 times about 54², is below the threshold of 20
    // thousand.
    assertEquals(List.of(), only(events, SimEvent.Damaged.class));
  }

  @Test
  @Krav("FX_R05.12")
  void aHardCrashHurtsBothShipsByTheEnergyOfTheImpactAndCannotBeSkippedOver() {
    // Classic has no soft cap: four seconds of thrust gives 800 e/s each, 1600 e/s together. In one
    // step they close 13 e, more than the 12 e that two fighters measure together.
    LevelDef level =
        TestWorlds.level(100_000, 100_000)
            .spawn(10_000, 10_000, 0)
            .spawn(14_000, 10_000, 180)
            .build();
    RuleSet classic = TestWorlds.classic();
    Simulation sim =
        Simulations.create(
            TestWorlds.match(level, classic, TestWorlds.fighter(), TestWorlds.fighter()));
    List<SimEvent> events = new ArrayList<>();
    for (int t = 0; t < 120 * 6 && only(events, SimEvent.ShipsCollided.class).isEmpty(); t++) {
      events.addAll(TestWorlds.runAll(sim, 1, List.of(TestWorlds.thrust(), TestWorlds.thrust())));
    }
    List<SimEvent.ShipsCollided> hits = only(events, SimEvent.ShipsCollided.class);
    assertEquals(1, hits.size());
    double impact = hits.get(0).impactSpeed();
    assertTrue(impact > 1400, "they met at full speed: " + impact);
    List<SimEvent.Damaged> hurt = only(events, SimEvent.Damaged.class);
    assertEquals(2, hurt.size());
    assertEquals(SimEvent.DamageCause.SHIP, hurt.get(0).cause());
    assertEquals(1, hurt.get(0).by() + hurt.get(1).by(), "each is hurt by the other");
    assertTrue(sim.view().status(0).destroyed() && sim.view().status(1).destroyed());
    // A mild bump: the same two ships closing at 80 e/s hurt nobody.
    Simulation mild =
        Simulations.create(
            TestWorlds.match(
                level, TestWorlds.modern(), TestWorlds.fighter(), TestWorlds.fighter()));
    List<SimEvent> bump =
        new ArrayList<>(
            TestWorlds.runAll(mild, 24, List.of(TestWorlds.thrust(), TestWorlds.thrust())));
    for (int t = 0; t < 120 * 60 && only(bump, SimEvent.ShipsCollided.class).isEmpty(); t++) {
      bump.addAll(TestWorlds.runAll(mild, 1, List.of(IDLE, IDLE)));
    }
    assertEquals(1, only(bump, SimEvent.ShipsCollided.class).size());
    assertEquals(List.of(), only(bump, SimEvent.Damaged.class));
  }

  @Test
  @Krav("FX_R02.08")
  void onlyTheSpeedTowardTheWallHurtsNotTheSpeedAlongIt() {
    // A ship skims down onto a long floor at 300 e/s along it and about 30 e/s toward it.
    LevelDef level =
        TestWorlds.level(100_000, 100_000)
            .wall("floor", 1_000, 9_900, 60_000, 9_900, 60_000, 10_000, 1_000, 10_000)
            .uniformGravity(0, -20)
            .spawn(2_000, 10_030, 0)
            .build();
    Simulation sim =
        Simulations.create(TestWorlds.match(level, TestWorlds.modern(), TestWorlds.fighter()));
    List<SimEvent> events =
        new ArrayList<>(TestWorlds.runAll(sim, 180, List.of(TestWorlds.thrust())));
    for (int t = 0; t < 600 && only(events, SimEvent.Collided.class).isEmpty(); t++) {
      events.addAll(TestWorlds.runAll(sim, 1, List.of(IDLE)));
    }
    List<SimEvent.Collided> touches = only(events, SimEvent.Collided.class);
    assertTrue(!touches.isEmpty(), "it reached the floor");
    assertTrue(
        sim.view().ship(0).speed() > 250, "fast along the floor: " + sim.view().ship(0).speed());
    assertTrue(touches.get(0).impactSpeed() < 80, "slow toward it: " + touches.get(0));
    assertEquals(List.of(), only(events, SimEvent.Damaged.class));
  }

  @Test
  @Krav("FX_R05.12")
  void crashDamageGrowsWithTheEnergyOfTheImpact() {
    double[] damage = new double[2];
    double[] speed = new double[2];
    int[] thrustSteps = {60, 90};
    for (int k = 0; k < 2; k++) {
      LevelDef level =
          TestWorlds.level(100_000, 100_000)
              .spawn(10_000, 10_000, 0)
              .spawn(11_000, 10_000, 180)
              .build();
      Simulation sim =
          Simulations.create(
              TestWorlds.match(
                  level, TestWorlds.modern(), TestWorlds.fighter(), TestWorlds.fighter()));
      List<SimEvent> events =
          new ArrayList<>(
              TestWorlds.runAll(
                  sim, thrustSteps[k], List.of(TestWorlds.thrust(), TestWorlds.thrust())));
      for (int t = 0; t < 120 * 20 && only(events, SimEvent.ShipsCollided.class).isEmpty(); t++) {
        events.addAll(TestWorlds.runAll(sim, 1, List.of(IDLE, IDLE)));
      }
      speed[k] = only(events, SimEvent.ShipsCollided.class).get(0).impactSpeed();
      SimEvent.Damaged hurt = only(events, SimEvent.Damaged.class).get(0);
      damage[k] = hurt.shieldLoss() + hurt.hullLoss();
      // Half the reduced mass, 11·11/22, times the closing speed squared, in thousands; what is
      // over 20 thousand, times 0.3.
      double energy = 0.5 * 5.5 * speed[k] * speed[k] / 1000;
      assertEquals((energy - 20) * 0.3, damage[k], 1e-6, "at " + speed[k] + " e/s");
    }
    assertTrue(speed[1] > speed[0] && damage[1] > damage[0]);
  }
}
