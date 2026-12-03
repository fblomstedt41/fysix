package net.force2dev.fysix2.sim;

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
}
