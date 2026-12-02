package net.force2dev.fysix2.sim;

import static net.force2dev.fysix2.sim.MissionKit.coast;
import static net.force2dev.fysix2.sim.MissionKit.counter;
import static net.force2dev.fysix2.sim.MissionKit.fired;
import static net.force2dev.fysix2.sim.MissionKit.goal;
import static net.force2dev.fysix2.sim.MissionKit.mission;
import static net.force2dev.fysix2.sim.MissionKit.on;
import static net.force2dev.fysix2.sim.MissionKit.play;
import static net.force2dev.fysix2.sim.MissionKit.run;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.MissionDef;
import net.force2dev.fysix2.format.api.PickupDef;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.SimEvent;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * The events of a mission: when, if, do (FX_R10.04). One test per trigger and per condition; each
 * event counts how often it happened in a counter, or is seen in the simulation's events.
 */
class MissionEventTest {

  private static final Point NONE = new Point(0, 0);
  private static final PlayerInput UP = TestWorlds.thrust();
  private static final PlayerInput FIRE =
      new PlayerInput(0f, 0f, PlayerInput.BUTTON_FIRE, Float.NaN);

  private static TestWorlds.Builder withZone(
      TestWorlds.Builder level, String id, double x0, double y0, double x1, double y1) {
    return level.zone(id, x0, y0, x1, y1, NONE, 0, NONE, 0, false);
  }

  /** A mission that adds one to the counter "n" each time its one event happens. */
  private static MissionDef counting(MissionDef.Trigger when, boolean repeat) {
    return counting(when, repeat, List.of());
  }

  private static MissionDef counting(
      MissionDef.Trigger when, boolean repeat, List<MissionDef.Condition> conditions) {
    return mission()
        .counters("n")
        .event(on("count", when, conditions, repeat, 0, counter("n", "add", 1)))
        .build();
  }

  private static int count(Simulation sim) {
    return sim.view().mission().counters().get(0);
  }

  /** The ticks at which the event named happened. */
  private static List<Long> ticks(List<SimEvent> events, String event) {
    List<Long> at = new ArrayList<>();
    for (SimEvent.EventFired fired : MissionKit.only(events, SimEvent.EventFired.class)) {
      if (fired.event().equals(event)) {
        at.add(fired.tick());
      }
    }
    return at;
  }

  @Test
  @Krav("FX_R10.04.01")
  void startHappensInTheFirstStepOnly() {
    Simulation sim = play(MissionKit.level().build(), counting(MissionKit.start(), true));
    List<SimEvent> events = coast(sim, 240);
    assertEquals(List.of(0L), ticks(events, "count"));
    assertEquals(1, count(sim));
  }

  @Test
  @Krav({"FX_R10.04.02", "FX_R10.04"})
  void aTimeHappensEveryTimeItHasPassedOrOnlyOnce() {
    Simulation every = play(MissionKit.level().build(), counting(MissionKit.every(1), true));
    List<SimEvent> events = coast(every, 370);
    assertEquals(List.of(119L, 239L, 359L), ticks(events, "count"));
    Simulation once = play(MissionKit.level().build(), counting(MissionKit.every(1), false));
    assertEquals(List.of(119L), ticks(coast(once, 370), "count"));
  }

  @Test
  @Krav({"FX_R10.04.02", "FX_R10.04.30", "FX_R10.05"})
  void aTimerStartedByAnEventRunsOutAfterItsTime() {
    MissionDef mission =
        mission()
            .counters("n")
            .timers("clock")
            .event(on("set", MissionKit.start(), MissionKit.timer("clock", 0.5)))
            .event(on("rings", MissionKit.timerEnds("clock"), counter("n", "add", 1)))
            .build();
    Simulation sim = play(MissionKit.level().build(), mission);
    coast(sim, 1);
    assertEquals(0.5, sim.view().mission().timers().get(0), 1e-9);
    List<SimEvent> events = coast(sim, 100);
    assertEquals(List.of(60L), ticks(events, "rings"));
    assertEquals(-1, sim.view().mission().timers().get(0));
  }

  @Test
  @Krav("FX_R10.04.03")
  void aShipGoingIntoAZoneAndAnObjectLeavingOneSetEventsOff() {
    LevelDef level =
        withZone(
                withZone(MissionKit.level(), "top", 250, 300, 350, 400),
                "pen",
                900,
                900,
                1100,
                1100)
            .free("stone", 1000, 1000, 100, 0, 5)
            .build();
    MissionDef mission =
        mission()
            .counters("in", "out")
            .event(on("in", MissionKit.enters("", "top"), counter("in", "add", 1)))
            .event(on("out", MissionKit.leaves("stone", "pen"), counter("out", "add", 1)))
            .build();
    Simulation sim = play(level, mission);
    List<SimEvent> early = run(sim, 60, UP);
    assertEquals(List.of(), fired(early));
    List<SimEvent> later = run(sim, 200, UP);
    assertEquals(List.of("out", "in"), fired(later));
    assertEquals(List.of(1, 1), sim.view().mission().counters());
  }

  /** A level with a container of a hull straight above the start point. */
  private static LevelDef crate(double hull) {
    return MissionKit.level().container("crate", 300, 300, 8, 20, hull, 100).build();
  }

  @Test
  @Krav("FX_R10.04.04")
  void anObjectDestroyedSetsAnEventOff() {
    Simulation sim = play(crate(5), counting(MissionKit.destroyed("crate"), false));
    coast(sim, 30);
    assertEquals(0, count(sim));
    run(sim, 120, FIRE);
    assertEquals(1, count(sim));
  }

  @Test
  @Krav("FX_R10.04.05")
  void aHullGoingBelowALimitSetsAnEventOffOnce() {
    // The cannon takes 10 a shot: the crate of 30 goes to 20, then below 15, then to nothing.
    Simulation sim = play(crate(30), counting(MissionKit.hullBelow("crate", 15), true));
    run(sim, 1, FIRE);
    coast(sim, 60);
    assertEquals(0, count(sim));
    run(sim, 200, FIRE);
    assertEquals(1, count(sim), "below once, and it stays below");
  }

  private static PickupDef pickup(String id, double x, double y) {
    return new PickupDef(id, x, y, 1, 0, "", 0, 1, 1);
  }

  @Test
  @Krav("FX_R10.04.07")
  void aPickupTakenSetsAnEventOff() {
    LevelDef level =
        MissionKit.level().pickup(pickup("p1", 300, 200)).pickup(pickup("p2", 900, 900)).build();
    MissionDef mission =
        mission()
            .counters("one", "two", "any")
            .event(on("one", MissionKit.pickedUp("p1"), counter("one", "add", 1)))
            .event(on("two", MissionKit.pickedUp("p2"), counter("two", "add", 1)))
            .event(on("any", MissionKit.pickedUp(""), counter("any", "add", 1)))
            .build();
    Simulation sim = play(level, mission);
    run(sim, 150, UP);
    assertEquals(List.of(1, 0, 1), sim.view().mission().counters());
  }

  @Test
  @Krav({"FX_R10.04.08", "FX_R10.05"})
  void aCounterReachingAValueSetsAnEventOffInTheSameStep() {
    MissionDef mission =
        mission()
            .counters("n", "rang")
            .event(on("add", MissionKit.every(0.5), List.of(), true, 0, counter("n", "add", 1)))
            .event(on("three", MissionKit.counterReaches("n", 3), counter("rang", "add", 1)))
            .build();
    Simulation sim = play(MissionKit.level().build(), mission);
    List<SimEvent> events = coast(sim, 250);
    assertEquals(List.of(179L), ticks(events, "three"));
    assertEquals(List.of(4, 1), sim.view().mission().counters());
  }

  @Test
  @Krav("FX_R10.04.09")
  void aGoalReachedOrFailedSetsAnEventOff() {
    MissionDef mission =
        mission()
            .counters("done", "failed")
            .goal(goal("live", MissionDef.Goal.SURVIVE).seconds(1).optional())
            .goal(goal("far", MissionDef.Goal.REACH).place("far").timeLimit(0.5).optional())
            .event(on("done", MissionKit.goalSettles("live", true), counter("done", "add", 1)))
            .event(on("failed", MissionKit.goalSettles("far", false), counter("failed", "add", 1)))
            .event(on("wrongWay", MissionKit.goalSettles("far", true), counter("done", "add", 10)))
            .event(
                on("wrongWay2", MissionKit.goalSettles("live", false), counter("done", "add", 10)))
            .build();
    Simulation sim =
        play(withZone(MissionKit.level(), "far", 1800, 1800, 1900, 1900).build(), mission);
    List<SimEvent> events = coast(sim, 130);
    assertEquals(List.of(59L), ticks(events, "failed"));
    assertEquals(List.of(119L), ticks(events, "done"));
    assertEquals(List.of(), ticks(events, "wrongWay"), "far did not settle done");
    assertEquals(List.of(), ticks(events, "wrongWay2"), "live did not settle failed");
  }

  @Test
  @Krav("FX_R10.04.10")
  void thePlayerLandingSetsAnEventOff() {
    LevelDef level =
        TestWorlds.level(2000, 2000)
            .modes(LevelDef.MODE_MISSION)
            .box("floor", 0, 0, 2000, 40)
            .uniformGravity(0, -50)
            .pad("pad", 300, 60, 80, -1, "fuel")
            .spawn(300, 75, 90)
            .build();
    MissionDef mission =
        mission()
            .counters("pad", "floor")
            .event(on("pad", MissionKit.landed("pad"), counter("pad", "add", 1)))
            .event(on("floor", MissionKit.landed("floor"), counter("floor", "add", 1)))
            .build();
    Simulation sim = play(level, mission);
    coast(sim, 120);
    assertTrue(sim.view().ship(0).landed());
    assertEquals(List.of(1, 0), sim.view().mission().counters());
  }

  @Test
  @Krav("FX_R10.04.11")
  void thePlayerDestroyedSetsAnEventOff() {
    LevelDef level = MissionKit.level().uniformGravity(0, -100).deadlyWalls().build();
    Simulation sim = play(level, counting(MissionKit.playerDestroyed(), true));
    coast(sim, 100);
    assertEquals(0, count(sim));
    coast(sim, 140);
    assertEquals(1, count(sim));
    assertTrue(sim.view().status(0).destroyed());
  }

  @Test
  @Krav("FX_R10.04.12")
  void aSpeedReachedInAZoneSetsAnEventOff() {
    LevelDef level = withZone(MissionKit.level(), "top", 250, 300, 350, 400).build();
    MissionDef mission =
        mission()
            .counters("fast", "faster")
            .event(on("fast", MissionKit.fastIn("top", 250), counter("fast", "add", 1)))
            .event(on("faster", MissionKit.fastIn("top", 400), counter("faster", "add", 1)))
            .build();
    Simulation sim = play(level, mission);
    run(sim, 240, UP);
    assertEquals(List.of(1, 0), sim.view().mission().counters());
  }

  @Test
  @Krav({"FX_R10.04.13", "FX_R10.04.27", "FX_R10.06"})
  void aShockwaveReachingAZoneSetsAnEventOff() {
    // A wave from the middle; its front runs 800 e/s and the zone's near side is 800 e away.
    LevelDef level = withZone(MissionKit.level(), "far", 1800, 900, 1900, 1100).build();
    MissionDef mission =
        mission()
            .counters("n")
            .event(
                on("blast", MissionKit.start(), MissionKit.explode(false, 1000, 1000, 500, 2000)))
            // Every time it happens: the front reaches the zone once, not every step it is there.
            .event(
                on(
                    "reached",
                    MissionKit.shockwaveReaches("far"),
                    List.of(),
                    true,
                    0,
                    counter("n", "add", 1)))
            .build();
    Simulation sim = play(level, mission);
    List<SimEvent> start = coast(sim, 1);
    assertEquals(1, MissionKit.only(start, SimEvent.Exploded.class).size());
    List<SimEvent> events = coast(sim, 200);
    List<Long> at = ticks(events, "reached");
    assertEquals(1, at.size());
    assertTrue(at.get(0) >= 119 && at.get(0) <= 122, "about a second after: " + at);
  }

  @Test
  @Krav("FX_R10.04.37")
  void anObjectTheMissionNeedsLostSetsAnEventOff() {
    MissionDef mission =
        mission()
            .counters("named", "needed")
            .goal(goal("keep", MissionDef.Goal.PROTECT).objects("crate").optional())
            .goal(goal("live", MissionDef.Goal.SURVIVE).seconds(30))
            .event(on("named", MissionKit.lost("crate"), counter("named", "add", 1)))
            .event(on("needed", MissionKit.lost(""), counter("needed", "add", 1)))
            .build();
    Simulation sim = play(crate(5), mission);
    coast(sim, 30);
    assertEquals(List.of(0, 0), sim.view().mission().counters());
    run(sim, 120, FIRE);
    assertEquals(List.of(1, 1), sim.view().mission().counters());
  }

  @Test
  @Krav("FX_R10.04.37")
  void anObjectCaughtInABodyOrBeyondASoftEdgeIsLost() {
    // A stone drifting out over a soft edge.
    LevelDef soft =
        MissionKit.level().edge(LevelDef.EDGE_SOFT).free("stone", 1950, 1000, 400, 0, 5).build();
    Simulation out = play(soft, counting(MissionKit.lost("stone"), true));
    coast(out, 60);
    assertEquals(1, count(out));
  }

  @Test
  @Krav("FX_R10.04.14")
  void aCounterComparedWithAValueHoldsOrNot() {
    MissionDef mission =
        mission()
            .counters("n", "seen")
            .event(on("add", MissionKit.every(0.5), List.of(), true, 0, counter("n", "add", 1)))
            .event(
                on(
                    "look",
                    MissionKit.every(0.5),
                    List.of(MissionKit.counterIs("n", ">=", 2)),
                    true,
                    0,
                    counter("seen", "add", 1)))
            .build();
    Simulation sim = play(MissionKit.level().build(), mission);
    List<SimEvent> events = coast(sim, 250);
    assertEquals(List.of(119L, 179L, 239L), ticks(events, "look"));
  }

  @Test
  @Krav({"FX_R10.04.15", "FX_R10.04.29"})
  void aFlagSetHoldsOnlyOnceAnEventHasSetIt() {
    MissionDef mission =
        mission()
            .counters("n")
            .flags("open")
            .event(on("open", MissionKit.every(1), MissionKit.flag("open", "set")))
            .event(
                on(
                    "pass",
                    MissionKit.every(0.25),
                    List.of(MissionKit.flagIs("open", true)),
                    true,
                    0,
                    counter("n", "add", 1)))
            .build();
    Simulation sim = play(MissionKit.level().build(), mission);
    coast(sim, 119);
    assertEquals(0, count(sim));
    assertEquals(List.of(false), sim.view().mission().flags());
    coast(sim, 1);
    assertEquals(List.of(true), sim.view().mission().flags());
    assertEquals(1, count(sim));
  }

  @Test
  @Krav("FX_R10.04.16")
  void anObjectStillThereHoldsUntilItIsGone() {
    MissionDef mission =
        counting(MissionKit.every(0.25), true, List.of(MissionKit.exists("crate")));
    Simulation sim = play(crate(5), mission);
    coast(sim, 30);
    assertEquals(1, count(sim));
    run(sim, 30, FIRE);
    int afterShot = count(sim);
    coast(sim, 120);
    assertEquals(afterShot, count(sim), "gone: it no longer holds");
  }

  @Test
  @Krav("FX_R10.04.17")
  void thePlayerHoldingAPickupHolds() {
    LevelDef level = MissionKit.level().pickup(pickup("key", 300, 200)).build();
    MissionDef mission = counting(MissionKit.every(0.25), true, List.of(MissionKit.has("key")));
    Simulation sim = play(level, mission);
    coast(sim, 120);
    assertEquals(0, count(sim));
    run(sim, 120, UP);
    assertTrue(count(sim) > 0);
  }

  @Test
  @Krav("FX_R10.04.18")
  void theTimeBeforeOrAfterALimitHolds() {
    MissionDef before = counting(MissionKit.every(0.5), true, List.of(MissionKit.timeIs("<", 1)));
    MissionDef after = counting(MissionKit.every(0.5), true, List.of(MissionKit.timeIs(">=", 1)));
    Simulation early = play(MissionKit.level().build(), before);
    Simulation late = play(MissionKit.level().build(), after);
    assertEquals(List.of(59L), ticks(coast(early, 250), "count"));
    assertEquals(List.of(119L, 179L, 239L), ticks(coast(late, 250), "count"));
  }

  @Test
  @Krav("FX_R10.04.19")
  void theLevelOfDifficultyHoldsWhenItIsTheOnePlayed() {
    MissionDef mission =
        counting(MissionKit.start(), false, List.of(MissionKit.difficultyIs(MissionDef.HARD)));
    Simulation hard = play(MissionKit.level().build(), mission, MissionDef.HARD);
    Simulation easy = play(MissionKit.level().build(), mission, MissionDef.EASY);
    coast(hard, 2);
    coast(easy, 2);
    assertEquals(1, count(hard));
    assertEquals(0, count(easy));
  }

  @Test
  @Krav("FX_R10.04")
  void everyConditionMustHoldAndASpentEventWaitsNoMore() {
    MissionDef both =
        mission()
            .counters("n")
            .flags("a", "b")
            .event(on("a", MissionKit.every(1), MissionKit.flag("a", "set")))
            .event(on("b", MissionKit.every(2), MissionKit.flag("b", "set")))
            .event(
                on(
                    "both",
                    MissionKit.every(0.5),
                    List.of(MissionKit.flagIs("a", true), MissionKit.flagIs("b", true)),
                    false,
                    0,
                    counter("n", "add", 1)))
            .build();
    Simulation sim = play(MissionKit.level().build(), both);
    List<SimEvent> events = coast(sim, 400);
    // At 0.5, 1 and 1.5 s one flag or none is set: the event waits; at 2 s both are, and it
    // happens once.
    assertEquals(List.of(239L), ticks(events, "both"));
    assertEquals(1, count(sim));
  }

  @Test
  @Krav("FX_R10.04")
  void anEventWithADelayDoesItsActionsAfterIt() {
    MissionDef mission =
        mission()
            .counters("n")
            .event(on("later", MissionKit.start(), List.of(), false, 1, counter("n", "add", 1)))
            .build();
    Simulation sim = play(MissionKit.level().build(), mission);
    List<SimEvent> first = coast(sim, 1);
    assertEquals(List.of("later"), fired(first));
    coast(sim, 119);
    assertEquals(0, count(sim));
    coast(sim, 1);
    assertEquals(1, count(sim));
  }
}
