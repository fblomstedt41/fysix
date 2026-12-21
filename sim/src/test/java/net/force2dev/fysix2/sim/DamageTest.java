package net.force2dev.fysix2.sim;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.IntFunction;
import net.force2dev.fysix2.format.api.FormatVersion;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.RuleSet;
import net.force2dev.fysix2.format.api.ShipDef;
import net.force2dev.fysix2.sim.api.BodyState;
import net.force2dev.fysix2.sim.api.MatchSetup;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.ShipState;
import net.force2dev.fysix2.sim.api.SimConstants;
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
  void anObliqueHitIsHurtByTheSpeedTowardTheWallOnly() {
    // The requirements auditor's P1b: a ship hits the wall at 30° from head-on, at about 200 e/s.
    // Only the part toward the wall, about 173 e/s, counts; above the threshold too.
    LevelDef level =
        TestWorlds.level(100_000, 100_000)
            .wall("wall", 11_000, 9_000, 11_100, 9_000, 11_100, 12_000, 11_000, 12_000)
            .spawn(10_000, 10_000, 30)
            .build();
    Simulation sim =
        Simulations.create(TestWorlds.match(level, TestWorlds.modern(), TestWorlds.fighter()));
    List<SimEvent> events = runInto(sim, 120);
    double impact = only(events, SimEvent.Collided.class).get(0).impactSpeed();
    assertEquals(200 * Math.cos(Math.toRadians(30)), impact, 2.0, "the speed toward the wall");
    List<SimEvent.Damaged> hurt = only(events, SimEvent.Damaged.class);
    assertEquals(1, hurt.size());
    assertEquals((impact - 80) * 0.5, hurt.get(0).shieldLoss() + hurt.get(0).hullLoss(), 1e-9);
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
  @Krav({"FX_R04.20", "FX_R05.12", "FX_R01.03"})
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
    for (SimEvent.Damaged damaged : hurt) {
      assertEquals(1 - damaged.slot(), damaged.by(), "each is hurt by the other: " + damaged);
    }
    List<SimEvent.Destroyed> lost = only(events, SimEvent.Destroyed.class);
    assertEquals(2, lost.size());
    for (SimEvent.Destroyed destroyed : lost) {
      assertEquals(1 - destroyed.slot(), destroyed.by(), "booked on the other: " + destroyed);
    }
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

  @Test
  @Krav({"FX_R04.20", "FX_R05.12"})
  void aShipPushingAnotherMovesBothAndMakesNoSpeedFromNothing() {
    // The physics judge's H1: two fighters nose to tail, nearly touching; the one behind holds
    // full thrust for three seconds. Together they weigh 22, so the engine's 2200 gives them 100
    // e/s² between them: 300 e/s and 450 e after three seconds.
    LevelDef level =
        TestWorlds.level(100_000, 100_000)
            .spawn(50_000, 50_000, 0)
            .spawn(49_987.5, 50_000, 0)
            .build();
    Simulation sim =
        Simulations.create(
            TestWorlds.match(
                level, TestWorlds.modern(), TestWorlds.fighter(), TestWorlds.fighter()));
    TestWorlds.runAll(sim, 360, List.of(IDLE, TestWorlds.thrust()));
    ShipState pushed = sim.view().ship(0);
    ShipState pusher = sim.view().ship(1);
    assertEquals(450, pushed.x() - 50_000, 5, "how far the pushed ship has gone");
    assertEquals(300, pushed.velocityX(), 2, "the pushed ship's speed");
    assertTrue(pushed.x() > pusher.x(), "still in front");
    // What it moved fits its speed: no speed is kept that the motion did not use.
    TestWorlds.runAll(sim, 120, List.of(IDLE, IDLE));
    assertEquals(
        pushed.velocityX(),
        sim.view().ship(0).x() - pushed.x(),
        1e-6,
        "a second later it has gone as far as its speed says");
  }

  @Test
  @Krav("FX_R04.20")
  void aShipRammedAgainstAPlanetIsNeverLeftInsideIt() {
    // One fighter sits on a planet; another dives onto it from above at full thrust.
    LevelDef level =
        TestWorlds.level(100_000, 100_000)
            .body("planet", 50_000, 50_000, 300, 80, 1500)
            .spawn(50_000, 50_320, 90)
            .spawn(50_000, 51_200, -90)
            .build();
    Simulation sim =
        Simulations.create(
            TestWorlds.match(
                level, TestWorlds.modern(), TestWorlds.fighter(), TestWorlds.fighter()));
    boolean met = false;
    for (int t = 0; t < 120 * 6; t++) {
      List<SimEvent> events =
          TestWorlds.runAll(sim, 1, List.of(IDLE, t < 120 ? TestWorlds.thrust() : IDLE));
      met |= !only(events, SimEvent.ShipsCollided.class).isEmpty();
      for (int slot = 0; slot < 2; slot++) {
        ShipState ship = sim.view().ship(slot);
        double out = Math.hypot(ship.x() - 50_000, ship.y() - 50_000) - 306;
        assertTrue(
            out > -1e-6, "ship " + slot + " is " + -out + " e inside the planet at step " + t);
      }
    }
    assertTrue(met, "they met");
  }

  @Test
  @Krav("FX_R04.20")
  void aShipKnockedByAMovingMoonIntoAnotherIsNeverLeftInsideTheMoon() {
    // The physics judge's B1: two fighters side by side, half a unit apart, fall into the path of a
    // moon that moves left at about 126 e/s. The moon strikes the right-hand one and knocks it into
    // the other in the same step.
    LevelDef level =
        TestWorlds.level(100_000, 100_000)
            .orbiting("moon", 150, 0, 600, 50_000, 30_000, 20_000, 1000, 88.5)
            .uniformGravity(0, -40)
            .spawn(50_000, 50_166, 90)
            .spawn(49_987.5, 50_166, 90)
            .build();
    Simulation sim =
        Simulations.create(
            TestWorlds.match(
                level, TestWorlds.modern(), TestWorlds.fighter(), TestWorlds.fighter()));
    long struck = -1;
    long met = -1;
    for (int t = 0; t < 120 * 5; t++) {
      List<SimEvent> events = TestWorlds.runAll(sim, 1, List.of(IDLE, IDLE));
      if (struck < 0 && !only(events, SimEvent.Collided.class).isEmpty()) {
        struck = t;
      }
      if (met < 0 && !only(events, SimEvent.ShipsCollided.class).isEmpty()) {
        met = t;
      }
      BodyState moon = sim.view().body(0);
      for (int slot = 0; slot < 2; slot++) {
        ShipState ship = sim.view().ship(slot);
        double out = Math.hypot(ship.x() - moon.x(), ship.y() - moon.y()) - 150 - 6;
        assertTrue(out > -1e-6, "ship " + slot + " is " + -out + " e inside the moon at step " + t);
      }
    }
    assertTrue(struck >= 0, "the moon struck a ship");
    assertEquals(struck, met, "the ships met in the step the moon struck");
  }

  @Test
  @Krav("FX_R04.20")
  void aShipDroppedOnAnotherBesideAWallDoesNotSinkIntoIt() {
    // The physics judge's B5, as in Grottan: a floor, a wall, a pull of 40 down. One fighter stands
    // on the floor close to the wall; another falls onto it from 34 e above, a little nearer the
    // wall, so that the one below is pushed toward the wall and cannot give way.
    for (double gap : new double[] {0.1, 0.3, 1, 3}) {
      LevelDef level =
          TestWorlds.level(10_000, 10_000)
              .box("floor", 0, 0, 2_000, 100)
              .box("wall", 0, 100, 100, 2_000)
              .uniformGravity(0, -40)
              .spawn(106 + gap, 106, 90)
              .spawn(106, 140, 90)
              .build();
      Simulation sim =
          Simulations.create(
              TestWorlds.match(
                  level, TestWorlds.modern(), TestWorlds.fighter(), TestWorlds.fighter()));
      boolean met = false;
      for (int t = 0; t < 120 * 10; t++) {
        met |=
            !only(TestWorlds.runAll(sim, 1, List.of(IDLE, IDLE)), SimEvent.ShipsCollided.class)
                .isEmpty();
        double overlap = overlap(sim);
        assertTrue(
            overlap <= 0.1,
            gap + " e from the wall: the ships overlap by " + overlap + " e at step " + t);
      }
      assertTrue(met, gap + " e from the wall: they met");
    }
  }

  @Test
  @Krav("FX_R04.20")
  void aShipPushedIntoACornerByAnotherDoesNotSinkIntoIt() {
    // The physics judge's B5 without gravity: one fighter holds full thrust for three seconds
    // against another in a corner, and then both let go.
    LevelDef level =
        TestWorlds.level(10_000, 10_000)
            .box("floor", 0, 0, 2_000, 100)
            .box("wall", 0, 100, 100, 2_000)
            .spawn(111, 111, 225)
            .spawn(131, 131, 225)
            .build();
    Simulation sim =
        Simulations.create(
            TestWorlds.match(
                level, TestWorlds.modern(), TestWorlds.fighter(), TestWorlds.fighter()));
    boolean met = false;
    for (int t = 0; t < 120 * 13; t++) {
      PlayerInput pusher = t < 120 * 3 ? TestWorlds.thrust() : IDLE;
      met |=
          !only(TestWorlds.runAll(sim, 1, List.of(IDLE, pusher)), SimEvent.ShipsCollided.class)
              .isEmpty();
      double overlap = overlap(sim);
      assertTrue(overlap <= 0.1, "the ships overlap by " + overlap + " e at step " + t);
    }
    assertTrue(met, "they met");
  }

  @Test
  @Krav("FX_R04.20")
  void aShipRammedAgainstAThinWallIsNeverPushedIntoOrThroughIt() {
    // The physics judge's N13: a ship of mass 31 rams a fighter that sits against a wall 1 e thick,
    // at up to 1 500 e/s; the rest of the step after the collision must not carry the fighter on
    // through the wall. Pure mechanics: no damage, no deadly walls, no soft cap.
    RuleSet mechanics =
        new RuleSet(
            FormatVersion.RULES,
            "mechanics",
            "Mechanics",
            List.of(),
            3,
            0,
            true,
            0,
            1,
            false,
            false,
            false,
            false,
            false,
            false,
            1,
            true,
            false);
    // A strong engine, so that the heavy ship is up to speed within a second.
    ShipDef heavy = TestWorlds.shipClass("heavy", 6, 30, 62_000, 300);
    double face = 50_006.001;
    for (int k = 0; k < 64; k++) {
      LevelDef level =
          TestWorlds.level(100_000, 100_000)
              .box("thin", face, 49_000, face + 1, 51_000)
              .spawn(50_000, 50_000, 0)
              .spawn(50_000 - 900 - k * 12.5 / 64, 50_000, 0)
              .build();
      Simulation sim =
          Simulations.create(TestWorlds.match(level, mechanics, TestWorlds.fighter(), heavy));
      boolean met = false;
      for (int t = 0; t < 120 * 3; t++) {
        PlayerInput rammer = sim.view().ship(1).velocityX() < 1500 ? TestWorlds.thrust() : IDLE;
        met |=
            !only(TestWorlds.runAll(sim, 1, List.of(IDLE, rammer)), SimEvent.ShipsCollided.class)
                .isEmpty();
        double x = sim.view().ship(0).x();
        assertTrue(x <= face - 6 + 1e-6, "case " + k + ": the fighter is at x " + x + " at " + t);
      }
      assertTrue(met, "case " + k + ": they met");
    }
  }

  @Test
  @Krav("FX_R04.20")
  void threeShipsStackedAgainstAWallDoNotSinkIntoEachOther() {
    // The physics judge's B6, as in Grottan: three fighters stand on each other in the corner of a
    // floor and a wall, untouched, for forty seconds. Pushing the middle one out of the bottom one
    // must not push it into the top one for good. Both slot orders, bottom first and top first.
    for (boolean bottomFirst : new boolean[] {true, false}) {
      TestWorlds.Builder level = corner();
      for (int k = 0; k < 3; k++) {
        level.spawn(106, 106 + 12 * (bottomFirst ? k : 2 - k), 90);
      }
      Simulation sim = Simulations.create(fighters(level.build(), 3));
      watchPile(sim, 120 * 40, t -> List.of(IDLE, IDLE, IDLE), "bottom first " + bottomFirst);
    }
  }

  @Test
  @Krav("FX_R04.20")
  void aShipLandingOnAStackAgainstAWallDoesNotSinkIntoIt() {
    // The physics judge's N22: a fourth fighter falls 400 e onto three that stand on each other in
    // the corner of a floor and a wall. The blow travels down the stack and back, which one or two
    // rounds of pushing apart do not settle. Both slot orders, the falling one last and first.
    for (boolean fallerLast : new boolean[] {true, false}) {
      TestWorlds.Builder level = corner();
      if (!fallerLast) {
        level.spawn(106, 542, 90);
      }
      for (int k = 0; k < 3; k++) {
        level.spawn(106, 106 + 12 * k, 90);
      }
      if (fallerLast) {
        level.spawn(106, 542, 90);
      }
      Simulation sim = Simulations.create(fighters(level.build(), 4));
      boolean met =
          watchPile(
              sim, 120 * 10, t -> List.of(IDLE, IDLE, IDLE, IDLE), "faller last " + fallerLast);
      assertTrue(met, "faller last " + fallerLast + ": they met");
    }
  }

  @Test
  @Krav("FX_R04.20")
  void shipsPushedInARowAgainstAWallKeepTheirOrderAndDoNotSinkIntoEachOther() {
    // The physics judge's B6: four fighters in a row on a floor, the first against the wall; the
    // three behind hold full thrust toward the wall for ten seconds, and then let go. Both slot
    // orders, the one at the wall first and last.
    for (boolean wallFirst : new boolean[] {true, false}) {
      TestWorlds.Builder level = corner();
      for (int k = 0; k < 4; k++) {
        level.spawn(106 + 12 * (wallFirst ? k : 3 - k), 106, 180);
      }
      Simulation sim = Simulations.create(fighters(level.build(), 4));
      int atWall = wallFirst ? 0 : 3;
      boolean met =
          watchPile(
              sim,
              120 * 15,
              t -> {
                List<PlayerInput> inputs = new ArrayList<>();
                for (int slot = 0; slot < 4; slot++) {
                  inputs.add(slot != atWall && t < 120 * 10 ? TestWorlds.thrust() : IDLE);
                }
                return inputs;
              },
              "wall first " + wallFirst);
      assertTrue(met, "wall first " + wallFirst + ": they met");
      for (int k = 0; k < 3; k++) {
        int near = wallFirst ? k : 3 - k;
        int far = wallFirst ? k + 1 : 2 - k;
        assertTrue(
            sim.view().ship(near).x() < sim.view().ship(far).x(),
            "wall first " + wallFirst + ": ship " + near + " is still nearer the wall than " + far);
      }
    }
  }

  @Test
  @Krav("FX_R04.20")
  void shipsLeftInsideEachOtherArePushedApartWithoutAnImpact() {
    // Two fighters parked half a unit inside each other on a floor: out in the open, and with the
    // first or the second in the corner against the wall. They do not close in, so there is no
    // impact, but they are apart after one step; the one that can give way takes what the other
    // cannot.
    double[][] layouts = {{511.5, 500}, {117.5, 106}, {106, 117.5}};
    for (double[] x : layouts) {
      LevelDef level = corner().spawn(x[0], 106, 90).spawn(x[1], 106, 90).build();
      Simulation sim = Simulations.create(fighters(level, 2));
      List<SimEvent> events = TestWorlds.runAll(sim, 1, List.of(IDLE, IDLE));
      String where = "at x " + x[0] + " and " + x[1];
      assertTrue(overlap(sim) <= 1e-6, where + ": the ships overlap by " + overlap(sim));
      assertTrue(only(events, SimEvent.ShipsCollided.class).isEmpty(), where + ": no impact");
    }
  }

  /** A floor and a wall meeting in a corner, with Grottan's pull of 40 down. */
  private static TestWorlds.Builder corner() {
    return TestWorlds.level(10_000, 10_000)
        .box("floor", 0, 0, 2_000, 100)
        .box("wall", 0, 100, 100, 2_000)
        .uniformGravity(0, -40);
  }

  private static MatchSetup fighters(LevelDef level, int count) {
    ShipDef[] ships = new ShipDef[count];
    Arrays.fill(ships, TestWorlds.fighter());
    return TestWorlds.match(level, TestWorlds.modern(), ships);
  }

  /**
   * Steps a pile of ships and checks after every step that no two overlap by more than 0.1 e, and
   * that no ship has jumped: moved further than its speed carries it in a step, plus 0.1 e. Tells
   * whether any two met.
   */
  private static boolean watchPile(
      Simulation sim, int steps, IntFunction<List<PlayerInput>> inputs, String what) {
    int n = sim.view().shipCount();
    boolean met = false;
    for (int t = 0; t < steps; t++) {
      ShipState[] before = new ShipState[n];
      for (int i = 0; i < n; i++) {
        before[i] = sim.view().ship(i);
      }
      met |=
          !only(TestWorlds.runAll(sim, 1, inputs.apply(t)), SimEvent.ShipsCollided.class).isEmpty();
      for (int i = 0; i < n; i++) {
        ShipState a = sim.view().ship(i);
        double moved = Math.hypot(a.x() - before[i].x(), a.y() - before[i].y());
        double speed =
            Math.max(
                Math.hypot(a.velocityX(), a.velocityY()),
                Math.hypot(before[i].velocityX(), before[i].velocityY()));
        assertTrue(
            moved <= speed * SimConstants.TICK_SECONDS + 0.1,
            what + ": ship " + i + " jumped " + moved + " e at step " + t);
        for (int j = i + 1; j < n; j++) {
          ShipState b = sim.view().ship(j);
          double overlap = a.radius() + b.radius() - Math.hypot(a.x() - b.x(), a.y() - b.y());
          assertTrue(
              overlap <= 0.1,
              what + ": ships " + i + " and " + j + " overlap by " + overlap + " e at step " + t);
        }
      }
    }
    return met;
  }

  private static double overlap(Simulation sim) {
    ShipState a = sim.view().ship(0);
    ShipState b = sim.view().ship(1);
    return a.radius() + b.radius() - Math.hypot(a.x() - b.x(), a.y() - b.y());
  }
}
