package net.force2dev.fysix2.sim;

import static net.force2dev.fysix2.sim.MissionKit.coast;
import static net.force2dev.fysix2.sim.MissionKit.goal;
import static net.force2dev.fysix2.sim.MissionKit.mission;
import static net.force2dev.fysix2.sim.MissionKit.play;
import static net.force2dev.fysix2.sim.MissionKit.run;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.MissionDef;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.sim.api.MissionStatus;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * The stars a mission gives, by the limits its builder set for its time, the fuel burnt and the
 * damage taken (FX_R10.10, FX_R13.06).
 */
class MissionStarsTest {

  private static final Point NONE = new Point(0, 0);
  private static final PlayerInput UP = TestWorlds.thrust();

  /**
   * Straight up from the start point into the zone "top", on a level that burns fuel: the fighter
   * gets there in under two seconds, burning a unit of fuel a second.
   */
  private static TestWorlds.Builder level() {
    return MissionKit.level()
        .fuel(LevelDef.FUEL_PLENTY)
        .zone("top", 250, 300, 350, 400, NONE, 0, NONE, 0, false);
  }

  /** The same, with a zone on the way that hurts the ship as it passes. */
  private static LevelDef hurting() {
    return level().zone("burn", 250, 150, 350, 250, NONE, 0, NONE, 40, false).build();
  }

  private static MissionKit.Mission reachTop() {
    return mission().goal(goal("top", MissionDef.Goal.REACH).place("top"));
  }

  /** Flies up until the mission is over, at most five seconds. */
  private static MissionStatus flyUp(Simulation sim) {
    for (int i = 0; i < 600 && !sim.view().mission().over(); i++) {
      run(sim, 1, UP);
    }
    assertTrue(sim.view().mission().over(), "the mission ended");
    return sim.view().mission();
  }

  @Test
  @Krav({"FX_R10.10", "FX_R13.06"})
  void aMissionWonWithinEveryLimitOfAStarEarnsIt() {
    MissionStatus end =
        flyUp(play(level().build(), reachTop().star(0, 0, 0).star(10, 0, 0).star(5, 3, 1).build()));
    assertTrue(end.won());
    assertEquals(3, end.stars());
    assertTrue(end.seconds() > 1 && end.seconds() < 5, "seconds " + end.seconds());
    assertTrue(end.fuel() > 1 && end.fuel() < 3, "fuel " + end.fuel());
    assertEquals(0, end.damage());
  }

  @Test
  @Krav({"FX_R10.10", "FX_R13.06"})
  void eachOfTimeFuelAndDamageHoldsBackTheStarsThatLimitIt() {
    // Too slow for the third star: it asks a second.
    assertEquals(
        2,
        flyUp(play(level().build(), reachTop().star(0, 0, 0).star(10, 0, 0).star(1, 0, 0).build()))
            .stars());
    // Too much fuel for the third: it asks half a unit.
    assertEquals(
        2,
        flyUp(play(level().build(), reachTop().star(0, 0, 0).star(0, 5, 0).star(0, 0.5, 0).build()))
            .stars());
    // Too much damage for the second and the third: they ask one point at most.
    MissionStatus hurt =
        flyUp(play(hurting(), reachTop().star(0, 0, 0).star(0, 0, 1).star(0, 0, 1).build()));
    assertTrue(hurt.won());
    assertTrue(hurt.damage() > 1, "damage " + hurt.damage());
    assertEquals(1, hurt.stars());
    // Within a limit that allows it, the damage is no hindrance.
    assertEquals(
        2,
        flyUp(play(hurting(), reachTop().star(0, 0, 0).star(0, 0, 100).star(0, 0, 1).build()))
            .stars());
  }

  @Test
  @Krav({"FX_R10.10", "FX_R13.06"})
  void aLostMissionEarnsNoStarAndOneWithoutLimitsGivesNone() {
    // Lost: its time is up before the zone is reached.
    MissionStatus lost =
        flyUp(play(level().build(), reachTop().star(0, 0, 0).timeLimit(0.5).build()));
    assertFalse(lost.won());
    assertEquals(0, lost.stars());
    // Won, but the builder gave no stars.
    MissionStatus none = flyUp(play(level().build(), reachTop().build()));
    assertTrue(none.won());
    assertEquals(0, none.stars());
    // While it runs, it has earned none yet.
    Simulation running = play(level().build(), reachTop().star(0, 0, 0).build());
    run(running, 10, UP);
    assertEquals(0, running.view().mission().stars());
  }

  @Test
  @Krav("FX_R10.10")
  void theFuelIsWhatTheEngineBurntAndTheDamageWhatTheShieldAndHullLost() {
    Simulation sim = play(hurting(), reachTop().star(0, 0, 0).build());
    run(sim, 120, UP);
    MissionStatus status = sim.view().mission();
    // A unit a second at full thrust, for a second.
    assertEquals(1.0, status.fuel(), 0.02);
    double lost =
        TestWorlds.fighter().shield()
            + TestWorlds.fighter().hull()
            - sim.view().status(0).shield()
            - sim.view().status(0).hull();
    assertTrue(lost > 0, "the zone hurt the ship");
    assertEquals(lost, status.damage(), 1e-9);
  }

  /**
   * What a star's fuel measures at a pad (docs/adr/0070): the fuel burnt, which the fuel taken on
   * does not take off. The ship hops off a fuel pad, comes down on it and is filled again.
   */
  @Test
  @Krav("FX_R10.10")
  void fuelTakenOnAtAPadDoesNotCountBackAndHoldsTheStarBackAllTheSame() {
    LevelDef level =
        TestWorlds.level(2000, 2000)
            .modes(LevelDef.MODE_MISSION)
            .box("floor", 0, 0, 2000, 40)
            .uniformGravity(0, -50)
            .pad("pad", 300, 60, 80, -1, "fuel")
            .spawn(300, 75, 90)
            .fuel(LevelDef.FUEL_PLENTY)
            .build();
    double full = TestWorlds.fighter().fuel();
    for (double limit : new double[] {0.15, 0.5}) {
      Simulation sim =
          play(
              level,
              mission()
                  .goal(goal("live", MissionDef.Goal.SURVIVE).seconds(8))
                  .star(0, 0, 0)
                  .star(0, limit, 0)
                  .build());
      coast(sim, 120);
      assertTrue(sim.view().ship(0).landed(), "down on the pad");
      assertEquals(0, sim.view().mission().fuel());
      // A hop: 0.3 s of thrust, a unit of fuel a second.
      run(sim, 36, UP);
      double burnt = sim.view().mission().fuel();
      assertEquals(0.3, burnt, 0.01);
      assertEquals(full - burnt, sim.view().status(0).fuel(), 1e-9);
      for (int i = 0; i < 600 && sim.view().status(0).fuel() < full; i++) {
        coast(sim, 1);
      }
      assertTrue(sim.view().ship(0).landed(), "down on the pad again");
      assertEquals(full, sim.view().status(0).fuel(), "the pad filled the tank");
      assertEquals(burnt, sim.view().mission().fuel(), 1e-9, "taken on, not counted back");
      for (int i = 0; i < 1200 && !sim.view().mission().over(); i++) {
        coast(sim, 1);
      }
      MissionStatus end = sim.view().mission();
      assertTrue(end.won());
      assertEquals(burnt, end.fuel(), 1e-9);
      // Half a unit allows the hop; 0.15 does not, though the tank is full at the end.
      assertEquals(limit > burnt ? 2 : 1, end.stars(), "the star asking at most " + limit);
    }
  }

  /**
   * What a star's damage measures over several lives (docs/adr/0070): what the player's ships lost
   * in every life. The first ship drifts into the zone that hurts and is lost there; the second
   * flies through it and wins.
   */
  @Test
  @Krav("FX_R10.10")
  void damageIsCountedInEveryLifeAndHoldsTheStarBackInTheLifeThatWins() {
    double whole = TestWorlds.fighter().shield() + TestWorlds.fighter().hull();
    for (double limit : new double[] {100, 1000}) {
      Simulation sim = play(hurting(), reachTop().lives(3).star(0, 0, 0).star(0, 0, limit).build());
      run(sim, 12, UP);
      for (int i = 0; i < 1800 && !sim.view().status(0).destroyed(); i++) {
        coast(sim, 1);
      }
      assertTrue(sim.view().status(0).destroyed(), "lost in the zone");
      assertFalse(sim.view().mission().over());
      assertEquals(whole, sim.view().mission().damage(), 1e-6, "all the first ship had");
      for (int i = 0; i < 600 && sim.view().status(0).destroyed(); i++) {
        coast(sim, 1);
      }
      assertEquals(2, sim.view().status(0).lives());
      // The new ship cannot be hurt at first (respawn.invulnerable); it waits that out.
      coast(sim, 300);
      assertEquals(whole, sim.view().mission().damage(), 1e-6, "the new life forgets nothing");
      MissionStatus end = flyUp(sim);
      assertTrue(end.won());
      double second = whole - sim.view().status(0).shield() - sim.view().status(0).hull();
      assertTrue(second > 1 && second < 100, "the second ship lost " + second);
      assertEquals(whole + second, end.damage(), 1e-6);
      // The second life alone is within 100 points; the two together are not.
      assertEquals(limit > whole + second ? 2 : 1, end.stars(), "the star asking at most " + limit);
    }
  }
}
