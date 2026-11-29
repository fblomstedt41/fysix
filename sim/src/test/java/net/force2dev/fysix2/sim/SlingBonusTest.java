package net.force2dev.fysix2.sim;

import static org.junit.jupiter.api.Assertions.assertEquals;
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
  @Krav("FX_R04.14")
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
    // Aimed straight at the giant: it hits the surface, bounces, and leaves without a bonus.
    Simulation sim = world(0.15, 200);
    List<SimEvent> events = new ArrayList<>(TestWorlds.run(sim, 180, TestWorlds.thrust()));
    events.addAll(TestWorlds.run(sim, 120 * 40, PlayerInput.NONE));
    boolean hit = false;
    for (SimEvent event : events) {
      hit |= event instanceof SimEvent.Collided;
      assertTrue(!(event instanceof SimEvent.SlingBonus), "no bonus after touching: " + event);
    }
    assertTrue(hit, "the ship should have hit the giant");
  }
}
