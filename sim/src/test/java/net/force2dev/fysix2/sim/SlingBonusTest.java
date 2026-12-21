package net.force2dev.fysix2.sim;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.ShipState;
import net.force2dev.fysix2.sim.api.SimEvent;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.sim.api.Simulations;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/** The slingshot bonus a body may give a ship that swings around it (FX_R04.14). */
class SlingBonusTest {

  /**
   * The "slungkropp" of chapter 21 at (20 000, 20 000) with a given bonus. The ship starts 6000 e
   * to its left and a given distance above its centre line, pointing right.
   */
  private static Simulation world(double bonus, double above) {
    LevelDef level =
        TestWorlds.level(40_000, 40_000)
            .body("giant", 20_000, 20_000, 500, 250, 4000, bonus)
            .spawn(14_000, 20_000 + above, 0)
            .build();
    return Simulations.create(level, TestWorlds.tuning(), 1);
  }

  /** Thrusts for a given time, then coasts past the giant; returns every bonus given. */
  private static List<SimEvent.SlingBonus> pass(Simulation sim, int thrustTicks) {
    List<SimEvent> events = new ArrayList<>(TestWorlds.run(sim, thrustTicks, TestWorlds.thrust()));
    events.addAll(TestWorlds.run(sim, 120 * 60, PlayerInput.NONE));
    List<SimEvent.SlingBonus> bonuses = new ArrayList<>();
    for (SimEvent event : events) {
      if (event instanceof SimEvent.SlingBonus bonus) {
        bonuses.add(bonus);
      }
    }
    return bonuses;
  }

  @Test
  @Krav({"FX_R04.14", "FX_R07.03.01"})
  void aShipThatSwingsAroundTheBodyGetsTheBonusOnceWhenItLeaves() {
    // 1.5 s of thrust gives 300 e/s. Aimed 1250 e above the centre the ship is pulled in, bends
    // around the giant without touching it, and leaves. (Aimed closer than about 1050 it hits.)
    Simulation with = world(0.15, 1250);
    Simulation without = world(0.0, 1250);
    List<SimEvent.SlingBonus> bonuses = pass(with, 180);
    assertEquals(List.of(), pass(without, 180));
    assertEquals(1, bonuses.size(), "once per passage: " + bonuses);
    SimEvent.SlingBonus bonus = bonuses.get(0);
    assertEquals("giant", bonus.bodyId());
    assertTrue(bonus.sweptDegrees() > 30 && bonus.sweptDegrees() <= 180, bonus.toString());
    // The gain is the bonus times the speed at the moment of leaving, times the share of half a
    // turn that the ship went around.
    ShipState a = with.view().ship(0);
    ShipState b = without.view().ship(0);
    assertTrue(bonus.gain() > 5, "a gain worth having: " + bonus.gain());
    assertTrue(bonus.gain() <= 0.15 * 1500, bonus.toString());
    assertTrue(a.speed() > b.speed() + 1, "faster with the bonus: " + a.speed() + ", " + b.speed());
    // In the ship's own direction of travel: the course out of the near zone is the same.
    double courseWith = Math.atan2(a.velocityY(), a.velocityX());
    double courseWithout = Math.atan2(b.velocityY(), b.velocityX());
    assertEquals(courseWithout, courseWith, 0.2);
  }

  @Test
  @Krav("FX_R04.14")
  void theBonusIsInProportionToHowFarAroundTheShipWent() {
    // A close pass goes farther around the giant than a wide one, and gets more for it.
    List<SimEvent.SlingBonus> close = pass(world(0.15, 1150), 180);
    List<SimEvent.SlingBonus> wide = pass(world(0.15, 1700), 180);
    assertEquals(1, close.size());
    assertEquals(1, wide.size());
    assertTrue(
        close.get(0).sweptDegrees() > wide.get(0).sweptDegrees() + 10,
        close.get(0) + " against " + wide.get(0));
    // Gain divided by degrees is the same for both, given their speeds are within a few percent.
    double perDegreeClose = close.get(0).gain() / close.get(0).sweptDegrees();
    double perDegreeWide = wide.get(0).gain() / wide.get(0).sweptDegrees();
    assertEquals(1.0, perDegreeClose / perDegreeWide, 0.25);
  }

  @Test
  @Krav("FX_R04.14")
  void aShipThatWasSlowWhenItCameIntoTheNearZoneGetsNothing() {
    // The ship starts at rest inside the near zone, 1400 e above the giant's centre: it "came in"
    // at no speed at all. It then thrusts sideways until it is fast enough to climb out of the
    // zone again, having gone a good way around the giant. No bonus: it never came in at half the
    // escape speed.
    LevelDef level =
        TestWorlds.level(40_000, 40_000)
            .body("giant", 20_000, 20_000, 500, 250, 4000, 0.15)
            .spawn(20_000, 21_400, 0)
            .build();
    Simulation sim = Simulations.create(level, TestWorlds.tuning(), 1);
    List<SimEvent> events = new ArrayList<>(TestWorlds.run(sim, 170, TestWorlds.thrust()));
    double farthest = 0;
    boolean touched = false;
    for (int tick = 0; tick < 120 * 60; tick++) {
      events.addAll(TestWorlds.run(sim, 1, PlayerInput.NONE));
      ShipState ship = sim.view().ship(0);
      farthest = Math.max(farthest, Math.hypot(ship.x() - 20_000, ship.y() - 20_000));
    }
    for (SimEvent event : events) {
      touched |= event instanceof SimEvent.Collided;
      assertTrue(!(event instanceof SimEvent.SlingBonus), "no bonus for a slow entry: " + event);
    }
    assertTrue(farthest > 1500, "the ship left the near zone: " + farthest);
    assertTrue(!touched, "and never touched the giant");
  }

  @Test
  @Krav("FX_R04.14")
  void aShipThatTouchesTheBodyDuringThePassageGetsNothing() {
    // Aimed 900 e above the giant's centre the ship grazes the surface, bounces, swings on and
    // leaves the near zone having gone a long way around. Without the rule about touching it
    // would be given about 43 e/s; with it, nothing.
    Simulation sim = world(0.15, 900);
    List<SimEvent> events = new ArrayList<>(TestWorlds.run(sim, 180, TestWorlds.thrust()));
    double farthestAfterTouch = 0;
    boolean hit = false;
    for (int tick = 0; tick < 120 * 40; tick++) {
      events.addAll(TestWorlds.run(sim, 1, PlayerInput.NONE));
      for (SimEvent event : events) {
        hit |= event instanceof SimEvent.Collided collided && "giant".equals(collided.surfaceId());
      }
      if (hit) {
        ShipState ship = sim.view().ship(0);
        farthestAfterTouch =
            Math.max(farthestAfterTouch, Math.hypot(ship.x() - 20_000, ship.y() - 20_000));
      }
    }
    assertTrue(hit, "the ship should have touched the giant");
    assertTrue(
        farthestAfterTouch > 1500, "it left the near zone after touching: " + farthestAfterTouch);
    for (SimEvent event : events) {
      assertTrue(!(event instanceof SimEvent.SlingBonus), "no bonus after touching: " + event);
    }
    assertTrue(!sim.view().ship(0).landed());
  }

  /** What one coasting pass of a giant looked like. */
  private record Pass(
      double closest, double entrySpeed, boolean touched, List<SimEvent.SlingBonus> bonuses) {}

  /**
   * Flies past a giant at (20 000, 20 000) whose pull reaches a given distance: thrusts for a
   * while, then coasts for a minute.
   */
  private static Pass fly(double range, double above, int thrustTicks) {
    LevelDef level =
        TestWorlds.level(40_000, 40_000)
            .body("giant", 20_000, 20_000, 500, 250, range, 0.15)
            .spawn(14_000, 20_000 + above, 0)
            .build();
    Simulation sim = Simulations.create(level, TestWorlds.tuning(), 1);
    double closest = Double.POSITIVE_INFINITY;
    double entrySpeed = Double.NaN;
    boolean touched = false;
    List<SimEvent.SlingBonus> bonuses = new ArrayList<>();
    for (int tick = 0; tick < thrustTicks + 120 * 60; tick++) {
      PlayerInput input = tick < thrustTicks ? TestWorlds.thrust() : PlayerInput.NONE;
      for (SimEvent event : TestWorlds.run(sim, 1, input)) {
        touched |= event instanceof SimEvent.Collided;
        if (event instanceof SimEvent.SlingBonus bonus) {
          bonuses.add(bonus);
        }
      }
      ShipState ship = sim.view().ship(0);
      double distance = Math.hypot(ship.x() - 20_000, ship.y() - 20_000);
      if (distance < 1500 && Double.isNaN(entrySpeed)) {
        entrySpeed = ship.speed();
      }
      closest = Math.min(closest, distance);
    }
    return new Pass(closest, entrySpeed, touched, bonuses);
  }

  @Test
  @Krav("FX_R04.14")
  void theBonusCountsAtMostHalfATurnAroundTheBody() {
    // These two passes go more than half way around the giant while they are close to it. Both
    // are counted as exactly half a turn, and get the whole bonus: 15 % of their speed.
    for (double above : new double[] {1100, 1200}) {
      Pass pass = fly(4000, above, 150);
      assertEquals(1, pass.bonuses().size(), "above " + above);
      SimEvent.SlingBonus bonus = pass.bonuses().get(0);
      assertEquals(180.0, bonus.sweptDegrees(), 0.0, "above " + above);
      assertTrue(!pass.touched());
    }
    // The gain of a whole bonus is 0.15 of the speed the ship had when it left: about 333 e/s
    // here. A pass that went 108 degrees around gets 108/180 of 0.15 of its speed.
    List<SimEvent.SlingBonus> whole = pass(world(0.15, 1100), 150);
    double speedOfWhole = whole.get(0).gain() / 0.15;
    assertTrue(speedOfWhole > 320 && speedOfWhole < 345, "speed at leaving: " + speedOfWhole);
    Pass partial = fly(4000, 1500, 180);
    SimEvent.SlingBonus part = partial.bonuses().get(0);
    assertTrue(part.sweptDegrees() > 100 && part.sweptDegrees() < 115, part.toString());
    double speedOfPart = part.gain() / (0.15 * part.sweptDegrees() / 180.0);
    assertTrue(speedOfPart > 350 && speedOfPart < 390, "speed at leaving: " + speedOfPart);
  }

  @Test
  @Krav("FX_R04.14")
  void theNearZoneReachesTwoSurfaceRadiiOutFromTheSurface() {
    // The giant's radius is 500, so its near zone ends 1500 from its centre. A pass gets a bonus
    // exactly when it came closer than that.
    int inside = 0;
    int outside = 0;
    for (double above = 1500; above <= 3100; above += 100) {
      Pass pass = fly(4000, above, 210);
      assertTrue(!pass.touched(), "above " + above);
      if (pass.closest() < 1500) {
        assertEquals(1, pass.bonuses().size(), "closest " + pass.closest());
        inside++;
      } else {
        assertEquals(List.of(), pass.bonuses(), "closest " + pass.closest());
        outside++;
      }
    }
    assertTrue(
        inside >= 3 && outside >= 3, inside + " inside the zone and " + outside + " outside");
  }

  @Test
  @Krav("FX_R04.14")
  void onlyAShipThatCameInAtHalfTheBodysEscapeSpeedGetsTheBonus() {
    // With a pull that reaches no farther than 1600 the ship gains almost no speed before the
    // near zone, so its speed there is the speed it was given. The giant's escape speed from its
    // surface is then about 430 e/s, and half of that is the limit.
    double limit = Double.NaN;
    int slow = 0;
    int fast = 0;
    StringBuilder seen = new StringBuilder();
    for (int thrust = 60; thrust <= 200; thrust += 6) {
      Pass pass = fly(1600, 1350, thrust);
      seen.append(
          String.format(
              "%d:%.0f/%.0f%s%s ",
              thrust,
              pass.entrySpeed(),
              pass.closest(),
              pass.touched() ? "T" : "",
              pass.bonuses().isEmpty() ? "" : "B"));
      if (pass.touched() || Double.isNaN(pass.entrySpeed())) {
        continue;
      }
      if (pass.bonuses().isEmpty()) {
        slow++;
        assertTrue(Double.isNaN(limit) || pass.entrySpeed() < limit, "slower passes get nothing");
      } else {
        fast++;
        if (Double.isNaN(limit)) {
          limit = pass.entrySpeed();
        }
        assertTrue(pass.entrySpeed() >= limit);
      }
    }
    assertTrue(slow >= 2 && fast >= 2, slow + " slow and " + fast + " fast clean passes: " + seen);
    assertTrue(limit > 190 && limit < 240, "the limit lies near half the escape speed: " + limit);
  }

  @Test
  @Krav("FX_R04.14")
  void aShipDestroyedInTheNearZoneGetsNoBonusWhenItComesBack() {
    // A fast ship heads for the giant a little beside its centre, so that it sweeps an angle, and
    // meets a deadly wall 1100 e from the centre, inside the near zone, without touching the giant.
    // It comes back at its start point, outside the zone.
    LevelDef level =
        TestWorlds.level(40_000, 40_000)
            .body("giant", 20_000, 20_000, 500, 250, 4000, 0.15)
            .wall("slab", 21_100, 20_000, 21_150, 20_000, 21_150, 20_600, 21_100, 20_600)
            .deadlyWalls()
            .spawn(23_000, 20_300, 180)
            .build();
    Simulation sim =
        Simulations.create(TestWorlds.match(level, TestWorlds.modern(), TestWorlds.fighter()));
    List<SimEvent> events =
        new ArrayList<>(TestWorlds.runAll(sim, 180, List.of(TestWorlds.thrust())));
    for (int t = 0; t < 120 * 10; t++) {
      events.addAll(TestWorlds.runAll(sim, 1, List.of(PlayerInput.NONE)));
    }
    assertTrue(events.stream().anyMatch(e -> e instanceof SimEvent.Destroyed), "it hit the slab");
    assertTrue(events.stream().anyMatch(e -> e instanceof SimEvent.Respawned), "and came back");
    assertEquals(List.of(), events.stream().filter(e -> e instanceof SimEvent.SlingBonus).toList());
  }

  @Test
  @Krav("FX_R04.14")
  void theSpeedNeededForTheBonusIsHalfTheEscapeSpeedFromTheSurface() {
    LevelDef level =
        TestWorlds.level(40_000, 40_000)
            .body("giant", 20_000, 20_000, 500, 250, 1600, 0.15)
            .spawn(14_000, 21_350, 0)
            .build();
    double half =
        Simulations.create(level, TestWorlds.tuning(), 1).view().escapeSpeedAt(20_500, 20_000) / 2;
    int below = 0;
    int above = 0;
    for (int thrust = 100; thrust <= 160; thrust += 4) {
      Pass pass = fly(1600, 1350, thrust);
      // Within a step's change of the limit, the speed measured here and the one the simulation
      // saw may lie on either side of it.
      if (pass.touched()
          || Double.isNaN(pass.entrySpeed())
          || Math.abs(pass.entrySpeed() - half) < 3) {
        continue;
      }
      if (pass.entrySpeed() < half) {
        below++;
        assertTrue(pass.bonuses().isEmpty(), "under half: " + pass.entrySpeed() + " < " + half);
      } else {
        above++;
        assertFalse(pass.bonuses().isEmpty(), "over half: " + pass.entrySpeed() + " > " + half);
      }
    }
    assertTrue(below >= 2 && above >= 2, below + " under and " + above + " over " + half);
  }

  @Test
  @Krav("FX_R04.14")
  void theBonusIsGivenExactlyAlongTheShipsDirectionOfTravel() {
    // Two runs that differ only in the bonus are alike up to the step it is given; in that step
    // their velocities differ by the gain, along the direction the ship is going.
    Simulation with = world(0.15, 1250);
    Simulation without = world(0.0, 1250);
    TestWorlds.run(with, 180, TestWorlds.thrust());
    TestWorlds.run(without, 180, TestWorlds.thrust());
    for (int tick = 0; tick < 120 * 60; tick++) {
      List<SimEvent> events = TestWorlds.run(with, 1, PlayerInput.NONE);
      TestWorlds.run(without, 1, PlayerInput.NONE);
      for (SimEvent event : events) {
        if (event instanceof SimEvent.SlingBonus bonus) {
          ShipState a = with.view().ship(0);
          ShipState b = without.view().ship(0);
          double dvx = a.velocityX() - b.velocityX();
          double dvy = a.velocityY() - b.velocityY();
          assertEquals(bonus.gain(), Math.hypot(dvx, dvy), 1e-9, "the gain");
          assertEquals(
              Math.atan2(b.velocityY(), b.velocityX()), Math.atan2(dvy, dvx), 1e-9, "along");
          return;
        }
      }
    }
    throw new AssertionError("no bonus was given");
  }
}
