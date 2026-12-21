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
import net.force2dev.fysix2.format.api.EnemyDef;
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
  @Krav({"FX_R10.04.03", "FX_R07.03.09"})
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

  /** Two containers in the line of fire: the near one is shot down first, then the far one. */
  private static LevelDef twoCrates() {
    return MissionKit.level()
        .container("near", 300, 300, 8, 20, 5, 100)
        .container("far", 300, 520, 8, 20, 5, 100)
        .build();
  }

  /** Steps with the cannon firing until the counter at a place is no longer 0, or a time is up. */
  private static void fireUntilCounted(Simulation sim, int counter) {
    for (int t = 0; t < 1200 && sim.view().mission().counters().get(counter) == 0; t++) {
      run(sim, 1, FIRE);
    }
  }

  @Test
  @Krav("FX_R10.04.04")
  void ofTwoObjectsDestroyedEachSetsOffOnlyTheEventThatNamesIt() {
    MissionDef mission =
        mission()
            .counters("far", "near")
            .event(on("far", MissionKit.destroyed("far"), counter("far", "add", 1)))
            .event(on("near", MissionKit.destroyed("near"), counter("near", "add", 1)))
            .build();
    Simulation sim = play(twoCrates(), mission);
    fireUntilCounted(sim, 1);
    assertEquals(List.of(0, 1), sim.view().mission().counters(), "the near one alone is gone");
    fireUntilCounted(sim, 0);
    assertEquals(List.of(1, 1), sim.view().mission().counters());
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
  @Krav({"FX_R10.04.08", "FX_R10.05"})
  void ofTwoCountersAnEventWaitsForTheValueOfTheOneItNames() {
    // "fast" goes up twice a second and "slow" once: each reaches three at its own time.
    MissionDef mission =
        mission()
            .counters("fast", "slow", "rang")
            .event(on("f", MissionKit.every(0.5), List.of(), true, 0, counter("fast", "add", 1)))
            .event(on("s", MissionKit.every(1), List.of(), true, 0, counter("slow", "add", 1)))
            .event(on("slowThree", MissionKit.counterReaches("slow", 3), counter("rang", "add", 1)))
            .event(on("fastThree", MissionKit.counterReaches("fast", 3), counter("rang", "add", 1)))
            .build();
    Simulation sim = play(MissionKit.level().build(), mission);
    List<SimEvent> events = coast(sim, 370);
    assertEquals(List.of(179L), ticks(events, "fastThree"));
    assertEquals(List.of(359L), ticks(events, "slowThree"), "not when the other counter is 3");
    assertEquals(List.of(6, 3, 2), sim.view().mission().counters());
  }

  @Test
  @Krav({"FX_R10.04.08", "FX_R10.05"})
  void aCounterCountedDownToAValueSetsTheEventOffThatWaitsForIt() {
    // Three left at the start, one fewer each half second: none left at a second and a half.
    MissionDef mission =
        mission()
            .counters("left", "rang")
            .event(on("load", MissionKit.start(), counter("left", "set", 3)))
            .event(
                on("less", MissionKit.every(0.5), List.of(), true, 0, counter("left", "add", -1)))
            .event(
                on(
                    "none",
                    MissionKit.counterReaches("left", 0),
                    List.of(),
                    true,
                    0,
                    counter("rang", "add", 1)))
            .event(
                on(
                    "two",
                    MissionKit.counterReaches("left", 2),
                    List.of(),
                    true,
                    0,
                    counter("rang", "add", 10)))
            .build();
    Simulation sim = play(MissionKit.level().build(), mission);
    List<SimEvent> events = coast(sim, 250);
    assertEquals(List.of(59L), ticks(events, "two"), "on the way down");
    assertEquals(List.of(179L), ticks(events, "none"), "not at the start, when it was 0 unchanged");
    assertEquals(List.of(-1, 11), sim.view().mission().counters());
  }

  @Test
  @Krav({"FX_R10.04.08", "FX_R10.05"})
  void aCounterSetToAValueFromBelowOrFromAboveSetsTheEventOffThatWaitsForIt() {
    MissionDef mission =
        mission()
            .counters("up", "down", "rang")
            .event(on("high", MissionKit.start(), counter("down", "set", 9)))
            .event(on("setUp", MissionKit.every(1), counter("up", "set", 5)))
            .event(on("setDown", MissionKit.every(1.5), counter("down", "set", 5)))
            .event(on("upFive", MissionKit.counterReaches("up", 5), counter("rang", "add", 1)))
            .event(on("downFive", MissionKit.counterReaches("down", 5), counter("rang", "add", 1)))
            .build();
    Simulation sim = play(MissionKit.level().build(), mission);
    List<SimEvent> events = coast(sim, 250);
    assertEquals(List.of(119L), ticks(events, "upFive"));
    assertEquals(List.of(179L), ticks(events, "downFive"));
    assertEquals(List.of(5, 5, 2), sim.view().mission().counters());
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
  @Krav("FX_R10.04.10")
  void aComputerShipLandingSetsNoEventOffThatWaitsForThePlayerToLand() {
    // The player comes down on its pad at once; the computer's ship, from higher up, on another
    // pad later.
    LevelDef level =
        TestWorlds.level(2000, 2000)
            .modes(LevelDef.MODE_MISSION)
            .box("floor", 0, 0, 2000, 40)
            .uniformGravity(0, -50)
            .pad("pad", 300, 60, 80, -1, "fuel")
            .pad("other", 1000, 60, 80, -1, "fuel")
            .enemy(new EnemyDef("guest", "fighter", 1000, 95, 90, 1, EnemyDef.HUNT, "", "", "", ""))
            .spawn(300, 75, 90)
            .build();
    MissionDef mission =
        mission()
            .counters("pad", "other", "any")
            .event(
                on("pad", MissionKit.landed("pad"), List.of(), true, 0, counter("pad", "add", 1)))
            .event(
                on(
                    "other",
                    MissionKit.landed("other"),
                    List.of(),
                    true,
                    0,
                    counter("other", "add", 1)))
            .event(on("any", MissionKit.landed(""), List.of(), true, 0, counter("any", "add", 1)))
            .build();
    Simulation sim = play(level, mission);
    List<SimEvent> events = new ArrayList<>();
    for (int t = 0; t < 1200 && !sim.view().ship(1).landed(); t++) {
      events.addAll(coast(sim, 1));
    }
    List<SimEvent.Landed> landings = MissionKit.only(events, SimEvent.Landed.class);
    assertEquals(List.of(0, 1), landings.stream().map(SimEvent.Landed::slot).toList());
    assertEquals("pad", landings.get(0).surfaceId());
    assertEquals("other", landings.get(1).surfaceId());
    assertTrue(landings.get(1).tick() > landings.get(0).tick(), "the player's first");
    assertEquals(List.of(landings.get(0).tick()), ticks(events, "pad"));
    assertEquals(List.of(landings.get(0).tick()), ticks(events, "any"), "any surface, the player");
    assertEquals(List.of(), ticks(events, "other"), "the pad the computer's ship landed on");
    assertEquals(List.of(1, 0, 1), sim.view().mission().counters());
  }

  @Test
  @Krav("FX_R10.04.11")
  void aComputerShipDestroyedSetsNoEventOffThatWaitsForThePlayerToBe() {
    // Both fall onto a deadly floor, the computer's ship from lower down and so first.
    LevelDef level =
        MissionKit.level()
            .uniformGravity(0, -100)
            .deadlyWalls()
            .enemy(MissionKit.enemy("guest", 1000, 60, ""))
            .build();
    Simulation sim = play(level, counting(MissionKit.playerDestroyed(), true));
    List<SimEvent> events = new ArrayList<>();
    for (int t = 0; t < 600 && !sim.view().status(1).destroyed(); t++) {
      events.addAll(coast(sim, 1));
    }
    assertEquals(
        List.of(1),
        MissionKit.only(events, SimEvent.Destroyed.class).stream()
            .map(SimEvent.Destroyed::slot)
            .toList(),
        "the computer's ship, and not yet the player's");
    assertEquals(0, count(sim));
    for (int t = 0; t < 600 && !sim.view().status(0).destroyed(); t++) {
      coast(sim, 1);
    }
    assertTrue(sim.view().status(0).destroyed());
    assertEquals(1, count(sim));
  }

  /**
   * The landable planet of chapter 21 with the player ten units above its top, nose up, and a moon
   * far off; the planet is not the level's first body.
   */
  private static LevelDef aboveAPlanet() {
    return TestWorlds.level(10_000, 10_000)
        .modes(LevelDef.MODE_MISSION)
        .body("moon", 8000, 8000, 100, 1, 300)
        .body("planet", 5000, 5000, 300, 80, 1500)
        .spawn(5000, 5316, 90)
        .build();
  }

  /** An event for each of three surfaces, that happens every time, and one that happens once. */
  private static MissionDef countingLandings() {
    return mission()
        .counters("planet", "moon", "any", "once")
        .event(landing("planet", "planet", true))
        .event(landing("moon", "moon", true))
        .event(landing("any", "", true))
        .event(landing("once", "", false))
        .build();
  }

  private static MissionDef.Event landing(String counter, String surface, boolean repeat) {
    return on(
        counter, MissionKit.landed(surface), List.of(), repeat, 0, counter(counter, "add", 1));
  }

  private static List<SimEvent.Landed> landings(List<SimEvent> events) {
    return MissionKit.only(events, SimEvent.Landed.class);
  }

  @Test
  @Krav("FX_R10.04.10")
  void thePlayerLandingOnABodySetsOffTheEventThatNamesTheBodyAndTheOneForAnySurface() {
    Simulation sim = play(aboveAPlanet(), countingLandings());
    List<SimEvent> events = coast(sim, 360);
    assertEquals(1, landings(events).size(), events.toString());
    assertEquals(SimEvent.Surface.BODY, landings(events).get(0).surface());
    assertEquals("planet", landings(events).get(0).surfaceId());
    long at = landings(events).get(0).tick();
    assertEquals(List.of(at), ticks(events, "planet"));
    assertEquals(List.of(at), ticks(events, "any"));
    assertEquals(List.of(), ticks(events, "moon"), "the body it did not land on");
    assertEquals(List.of(1, 0, 1, 1), sim.view().mission().counters());
  }

  @Test
  @Krav("FX_R10.04.10")
  void thePlayerLandingASecondTimeSetsOffAgainAnEventThatHappensEveryTime() {
    Simulation sim = play(aboveAPlanet(), countingLandings());
    List<SimEvent> events = new ArrayList<>(coast(sim, 360));
    assertTrue(sim.view().ship(0).landed());
    // A short burn lifts the ship, and the planet takes it down again.
    events.addAll(run(sim, 12, UP));
    assertTrue(!sim.view().ship(0).landed(), "it has lifted");
    for (int t = 0; t < 1200 && landings(events).size() < 2; t++) {
      events.addAll(coast(sim, 1));
    }
    assertEquals(2, landings(events).size(), events.toString());
    List<Long> at = landings(events).stream().map(SimEvent.Landed::tick).toList();
    assertEquals(at, ticks(events, "planet"), "at each landing");
    assertEquals(at, ticks(events, "any"));
    assertEquals(
        List.of(at.get(0)), ticks(events, "once"), "an event that happens once: the first");
    assertEquals(List.of(2, 0, 2, 1), sim.view().mission().counters());
  }

  @Test
  @Krav("FX_R10.04.11")
  void thePlayerDestroyedASecondTimeSetsOffAgainAnEventThatHappensEveryTime() {
    // The player falls onto a deadly floor, comes back at the start point and falls again.
    LevelDef level = MissionKit.level().uniformGravity(0, -100).deadlyWalls().build();
    MissionDef mission =
        mission()
            .counters("every", "once")
            .event(
                on(
                    "every",
                    MissionKit.playerDestroyed(),
                    List.of(),
                    true,
                    0,
                    counter("every", "add", 1)))
            .event(on("once", MissionKit.playerDestroyed(), counter("once", "add", 1)))
            .build();
    Simulation sim = play(level, mission);
    List<SimEvent> events = new ArrayList<>();
    for (int t = 0; t < 2400 && MissionKit.only(events, SimEvent.Destroyed.class).size() < 2; t++) {
      events.addAll(coast(sim, 1));
    }
    List<Long> at =
        MissionKit.only(events, SimEvent.Destroyed.class).stream()
            .map(SimEvent.Destroyed::tick)
            .toList();
    assertEquals(2, at.size(), events.toString());
    assertEquals(1, MissionKit.only(events, SimEvent.Respawned.class).size(), "back in between");
    assertEquals(at, ticks(events, "every"), "at each loss");
    assertEquals(List.of(at.get(0)), ticks(events, "once"));
    assertEquals(List.of(2, 1), sim.view().mission().counters());
  }

  @Test
  @Krav("FX_R10.04.11")
  void thePlayerLostInADamagingZoneSetsTheEventOffAsALossAgainstAWallDoes() {
    // No wall is deadly here and nothing falls: the player hangs in a zone that burns it up.
    LevelDef level =
        MissionKit.level().zone("brand", 200, 50, 400, 300, NONE, 0, NONE, 400, false).build();
    Simulation sim = play(level, counting(MissionKit.playerDestroyed(), true));
    List<SimEvent> events = new ArrayList<>();
    for (int t = 0; t < 1200 && !sim.view().status(0).destroyed(); t++) {
      events.addAll(coast(sim, 1));
    }
    List<SimEvent.Destroyed> lost = MissionKit.only(events, SimEvent.Destroyed.class);
    assertEquals(1, lost.size(), events.toString());
    assertEquals(SimEvent.DamageCause.ZONE, lost.get(0).cause());
    assertEquals(List.of(lost.get(0).tick()), ticks(events, "count"), "in the step of the loss");
    assertEquals(1, count(sim));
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
  void ofTwoObjectsTheMissionNeedsAnEventThatNamesOneWaitsForThatOne() {
    MissionDef mission =
        mission()
            .counters("far", "needed")
            .goal(goal("keep", MissionDef.Goal.PROTECT).objects("far", "near").optional())
            .goal(goal("live", MissionDef.Goal.SURVIVE).seconds(30))
            .event(on("far", MissionKit.lost("far"), counter("far", "add", 1)))
            .event(
                on("needed", MissionKit.lost(""), List.of(), true, 0, counter("needed", "add", 1)))
            .build();
    Simulation sim = play(twoCrates(), mission);
    fireUntilCounted(sim, 1);
    assertEquals(List.of(0, 1), sim.view().mission().counters(), "the near one is lost, not far");
    fireUntilCounted(sim, 0);
    assertEquals(List.of(1, 2), sim.view().mission().counters());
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
  @Krav({"FX_R10.04.14", "FX_R10.05"})
  void ofTwoCountersAConditionReadsTheOneItNames() {
    // "still" is never changed; "n" goes up twice a second.
    MissionDef mission =
        mission()
            .counters("still", "n")
            .event(on("add", MissionKit.every(0.5), List.of(), true, 0, counter("n", "add", 1)))
            .event(
                on(
                    "n",
                    MissionKit.every(0.5),
                    List.of(MissionKit.counterIs("n", ">=", 2)),
                    true,
                    0))
            .event(
                on(
                    "still",
                    MissionKit.every(0.5),
                    List.of(MissionKit.counterIs("still", ">=", 2)),
                    true,
                    0))
            .event(
                on(
                    "stillNought",
                    MissionKit.every(1),
                    List.of(MissionKit.counterIs("still", "=", 0)),
                    true,
                    0))
            .build();
    Simulation sim = play(MissionKit.level().build(), mission);
    List<SimEvent> events = coast(sim, 250);
    assertEquals(List.of(119L, 179L, 239L), ticks(events, "n"));
    assertEquals(List.of(), ticks(events, "still"));
    assertEquals(List.of(119L, 239L), ticks(events, "stillNought"));
    assertEquals(List.of(0, 4), sim.view().mission().counters());
  }

  @Test
  @Krav({"FX_R10.04.02", "FX_R10.04.30", "FX_R10.05"})
  void ofTwoTimersEachRunsItsOwnTimeAndSetsOffTheEventThatNamesIt() {
    MissionDef mission =
        mission()
            .timers("long", "short")
            .event(
                on(
                    "set",
                    MissionKit.start(),
                    MissionKit.timer("short", 0.5),
                    MissionKit.timer("long", 1)))
            .event(on("longRings", MissionKit.timerEnds("long")))
            .event(on("shortRings", MissionKit.timerEnds("short")))
            .build();
    Simulation sim = play(MissionKit.level().build(), mission);
    coast(sim, 1);
    assertEquals(List.of(1.0, 0.5), sim.view().mission().timers());
    List<SimEvent> events = coast(sim, 70);
    assertEquals(List.of(60L), ticks(events, "shortRings"));
    assertEquals(List.of(), ticks(events, "longRings"), "the other timer still runs");
    assertEquals(-1, sim.view().mission().timers().get(1));
    assertTrue(sim.view().mission().timers().get(0) > 0);
    assertEquals(List.of(120L), ticks(coast(sim, 70), "longRings"));
    assertEquals(List.of(-1.0, -1.0), sim.view().mission().timers());
  }

  /** An event that asks every half second whether the counter "n" compares so with three. */
  private static MissionDef.Event asking(String id, String compare) {
    return on(id, MissionKit.every(0.5), List.of(MissionKit.counterIs("n", compare, 3)), true, 0);
  }

  @Test
  @Krav("FX_R10.04.14")
  void eachOfTheSixComparisonsHoldsOnItsOwnSideOfTheValueAndAtItOrNot() {
    // "n" is 1, 2, 3, 4 and 5 at the five half seconds: below three, at it and above it.
    MissionDef mission =
        mission()
            .counters("n")
            .event(on("add", MissionKit.every(0.5), List.of(), true, 0, counter("n", "add", 1)))
            .event(asking("less", "<"))
            .event(asking("atMost", "<="))
            .event(asking("equal", "="))
            .event(asking("other", "!="))
            .event(asking("atLeast", ">="))
            .event(asking("more", ">"))
            .build();
    Simulation sim = play(MissionKit.level().build(), mission);
    List<SimEvent> events = coast(sim, 310);
    assertEquals(List.of(59L, 119L, 179L, 239L, 299L), ticks(events, "add"));
    assertEquals(List.of(59L, 119L), ticks(events, "less"));
    assertEquals(List.of(59L, 119L, 179L), ticks(events, "atMost"));
    assertEquals(List.of(179L), ticks(events, "equal"));
    assertEquals(List.of(59L, 119L, 239L, 299L), ticks(events, "other"));
    assertEquals(List.of(179L, 239L, 299L), ticks(events, "atLeast"));
    assertEquals(List.of(239L, 299L), ticks(events, "more"));
  }

  @Test
  @Krav("FX_R10.05")
  void aTimerStartedWhileItRunsStartsItsTimeAgainAndRingsOnceWhenThatIsOut() {
    // What the game does today; the customer has not been asked (docs/adr/0067, the second audit).
    // A second's timer from the start is started again, for a second, at half a second.
    MissionDef mission =
        mission()
            .timers("clock")
            .event(on("set", MissionKit.start(), MissionKit.timer("clock", 1)))
            .event(on("again", MissionKit.every(0.5), MissionKit.timer("clock", 1)))
            .event(on("rings", MissionKit.timerEnds("clock"), List.of(), true, 0))
            .build();
    Simulation sim = play(MissionKit.level().build(), mission);
    List<SimEvent> events = coast(sim, 59);
    assertEquals(0.5 + 2.0 / 120, sim.view().mission().timers().get(0), 1e-9, "half of it left");
    events.addAll(coast(sim, 1));
    assertEquals(List.of(59L), ticks(events, "again"));
    assertEquals(1.0, sim.view().mission().timers().get(0), 1e-9, "its whole time again");
    events.addAll(coast(sim, 240));
    assertEquals(
        List.of(179L),
        ticks(events, "rings"),
        "not when it was started again, not a second from the start: a second from the new start");
    assertEquals(-1, sim.view().mission().timers().get(0));
  }

  @Test
  @Krav("FX_R10.05")
  void ofTwoFlagsEachActionChangesTheOneItNamesAndAConditionReadsTheOneItNames() {
    // "still" is never changed; "f" is set at one second, toggled off at two and on at three.
    MissionDef mission =
        mission()
            .flags("still", "f")
            .event(on("set", MissionKit.every(1), MissionKit.flag("f", "set")))
            .event(on("off", MissionKit.every(2), MissionKit.flag("f", "toggle")))
            .event(on("on", MissionKit.every(3), MissionKit.flag("f", "toggle")))
            .event(on("f", MissionKit.every(0.5), List.of(MissionKit.flagIs("f", true)), true, 0))
            .event(
                on(
                    "still",
                    MissionKit.every(0.5),
                    List.of(MissionKit.flagIs("still", true)),
                    true,
                    0))
            .event(
                on(
                    "stillClear",
                    MissionKit.every(1),
                    List.of(MissionKit.flagIs("still", false)),
                    true,
                    0))
            .build();
    Simulation sim = play(MissionKit.level().build(), mission);
    List<SimEvent> events = coast(sim, 450);
    assertEquals(List.of(119L, 179L, 359L, 419L), ticks(events, "f"), "while f is set");
    assertEquals(List.of(), ticks(events, "still"));
    assertEquals(List.of(119L, 239L, 359L), ticks(events, "stillClear"));
    assertEquals(List.of(false, true), sim.view().mission().flags());
  }

  @Test
  @Krav("FX_R10.04.15")
  void aFlagAskedForClearedHoldsUntilAnEventSetsIt() {
    MissionDef mission =
        mission()
            .flags("open")
            .event(on("open", MissionKit.every(1), MissionKit.flag("open", "set")))
            .event(
                on(
                    "closed",
                    MissionKit.every(0.25),
                    List.of(MissionKit.flagIs("open", false)),
                    true,
                    0))
            .build();
    Simulation sim = play(MissionKit.level().build(), mission);
    List<SimEvent> events = coast(sim, 250);
    assertEquals(List.of(29L, 59L, 89L), ticks(events, "closed"));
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
