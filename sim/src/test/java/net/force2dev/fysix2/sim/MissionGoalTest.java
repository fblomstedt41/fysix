package net.force2dev.fysix2.sim;

import static net.force2dev.fysix2.sim.MissionKit.coast;
import static net.force2dev.fysix2.sim.MissionKit.goal;
import static net.force2dev.fysix2.sim.MissionKit.mission;
import static net.force2dev.fysix2.sim.MissionKit.on;
import static net.force2dev.fysix2.sim.MissionKit.play;
import static net.force2dev.fysix2.sim.MissionKit.run;
import static net.force2dev.fysix2.sim.MissionKit.state;
import static net.force2dev.fysix2.sim.MissionKit.status;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.MissionDef;
import net.force2dev.fysix2.format.api.PickupDef;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.sim.api.GoalStatus;
import net.force2dev.fysix2.sim.api.MatchStatus;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.SimEvent;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/** The goal types of a mission, and how they win and lose it (FX_R10.02, FX_R10.03). */
class MissionGoalTest {

  private static final Point NONE = new Point(0, 0);
  private static final PlayerInput UP = TestWorlds.thrust();
  private static final PlayerInput FIRE =
      new PlayerInput(0f, 0f, PlayerInput.BUTTON_FIRE, Float.NaN);

  /** The mission level with a square zone. */
  private static TestWorlds.Builder withZone(
      String id, double x0, double y0, double x1, double y1) {
    return MissionKit.level().zone(id, x0, y0, x1, y1, NONE, 0, NONE, 0, false);
  }

  /** A level where the ship falls gently onto a pad just under its start point. */
  private static TestWorlds.Builder overPad() {
    return TestWorlds.level(2000, 2000)
        .modes(LevelDef.MODE_MISSION)
        .box("floor", 0, 0, 2000, 40)
        .uniformGravity(0, -50)
        .pad("pad", 300, 60, 80, -1, "fuel")
        .spawn(300, 75, 90)
        .zone("by-pad", 250, 40, 350, 140, NONE, 0, NONE, 0, false);
  }

  @Test
  @Krav({"FX_R10.02.01", "FX_R10.03"})
  void reachIsDoneInTheZoneAndWinsTheMission() {
    Simulation sim =
        play(
            withZone("top", 250, 300, 350, 400).build(),
            mission().goal(goal("top", MissionDef.Goal.REACH).place("top")).build());
    run(sim, 100, UP);
    assertEquals(GoalStatus.State.PENDING, state(sim, "top"));
    List<SimEvent> events = run(sim, 120, UP);
    assertEquals(GoalStatus.State.DONE, state(sim, "top"));
    assertTrue(sim.view().mission().won());
    assertEquals(new MatchStatus(true, 0, sim.view().match().secondsLeft()), sim.view().match());
    assertEquals(1, MissionKit.only(events, SimEvent.MatchOver.class).size());
  }

  @Test
  @Krav("FX_R10.02.01")
  void reachAsksForItsSpeedsAndALanding() {
    // Through the zone at about 280 e/s: too fast for at most 100, fast enough for at least 250.
    LevelDef level = withZone("top", 250, 300, 350, 400).build();
    Simulation slow =
        play(
            level,
            mission().goal(goal("top", MissionDef.Goal.REACH).place("top").speeds(0, 100)).build());
    run(slow, 240, UP);
    assertEquals(GoalStatus.State.PENDING, state(slow, "top"));
    Simulation fast =
        play(
            level,
            mission().goal(goal("top", MissionDef.Goal.REACH).place("top").speeds(250, 0)).build());
    run(fast, 240, UP);
    assertEquals(GoalStatus.State.DONE, state(fast, "top"));
    Simulation tooSlow =
        play(
            level,
            mission().goal(goal("top", MissionDef.Goal.REACH).place("top").speeds(400, 0)).build());
    run(tooSlow, 240, UP);
    assertEquals(GoalStatus.State.PENDING, state(tooSlow, "top"), "not fast enough for 400");
    // Started in the zone by the pad: done only once landed.
    Simulation landing =
        play(
            overPad().build(),
            mission().goal(goal("down", MissionDef.Goal.REACH).place("by-pad").land()).build());
    coast(landing, 1);
    assertEquals(GoalStatus.State.PENDING, state(landing, "down"));
    coast(landing, 120);
    assertTrue(landing.view().ship(0).landed());
    assertEquals(GoalStatus.State.DONE, state(landing, "down"));
  }

  @Test
  @Krav("FX_R10.02.01")
  void reachIsAGatePassedTheWayItPointsOrAPadLandedOn() {
    LevelDef level = MissionKit.level().gate("gate", 1, 300, 300, 90, 100).build();
    Simulation through =
        play(level, mission().goal(goal("g", MissionDef.Goal.REACH).place("gate")).build());
    run(through, 240, UP);
    assertEquals(GoalStatus.State.DONE, state(through, "g"));
    LevelDef backwards = MissionKit.level().gate("gate", 1, 300, 300, -90, 100).build();
    Simulation wrongWay =
        play(backwards, mission().goal(goal("g", MissionDef.Goal.REACH).place("gate")).build());
    run(wrongWay, 240, UP);
    assertEquals(GoalStatus.State.PENDING, state(wrongWay, "g"));
    Simulation pad =
        play(
            overPad().build(),
            mission().goal(goal("p", MissionDef.Goal.REACH).place("pad")).build());
    coast(pad, 120);
    assertEquals(GoalStatus.State.DONE, state(pad, "p"));
  }

  @Test
  @Krav("FX_R18.19")
  void aGoalReachedIsToldAsAnEventInTheStepItIsReached() {
    LevelDef level = MissionKit.level().gate("gate", 1, 300, 300, 90, 100).build();
    Simulation sim =
        play(level, mission().goal(goal("g", MissionDef.Goal.REACH).place("gate")).build());
    List<SimEvent> events = new java.util.ArrayList<>();
    for (int t = 0; t < 240 && state(sim, "g") != GoalStatus.State.DONE; t++) {
      events = run(sim, 1, UP);
    }
    assertEquals(GoalStatus.State.DONE, state(sim, "g"));
    long reached = sim.tick() - 1;
    assertEquals(
        List.of(new SimEvent.GoalChanged(reached, "g", GoalStatus.State.DONE, true)),
        events.stream().filter(SimEvent.GoalChanged.class::isInstance).toList(),
        "told in the step that reached it");
  }

  /** A level with a container straight above the start point, in the cannon's line. */
  private static LevelDef crateAbove(double hull) {
    return MissionKit.level().container("crate", 300, 300, 8, 20, hull, 100).build();
  }

  @Test
  @Krav("FX_R10.02.02")
  void destroyIsDoneWhenTheObjectsNamedAreDestroyed() {
    Simulation sim =
        play(
            crateAbove(5),
            mission().goal(goal("hit", MissionDef.Goal.DESTROY).objects("crate")).build());
    assertEquals(0, status(sim, "hit").amount());
    assertEquals(1, status(sim, "hit").needed());
    coast(sim, 10);
    assertEquals(GoalStatus.State.PENDING, state(sim, "hit"));
    run(sim, 120, FIRE);
    assertEquals(GoalStatus.State.DONE, state(sim, "hit"));
    assertEquals(1, status(sim, "hit").amount());
  }

  @Test
  @Krav("FX_R10.02.02")
  void anObjectToDestroyThatIsLostOtherwiseCountsAsDestroyed() {
    // An asteroid drifting out over a soft edge can be shot no more: the goal must not lock.
    LevelDef soft =
        MissionKit.level()
            .edge(LevelDef.EDGE_SOFT)
            .free(
                new net.force2dev.fysix2.format.api.FreeBodyDef(
                    "rock", 1950, 1000, 400, 0, 5, 10, 5, List.of()))
            .build();
    Simulation sim =
        play(soft, mission().goal(goal("hit", MissionDef.Goal.DESTROY).objects("rock")).build());
    coast(sim, 60);
    assertEquals(GoalStatus.State.DONE, state(sim, "hit"));
  }

  @Test
  @Krav("FX_R10.02.02")
  void destroyCountsTheShipsOfAGroup() {
    LevelDef level =
        MissionKit.level()
            .enemy(MissionKit.enemy("a", 300, 280, "raid"))
            .enemy(MissionKit.enemy("b", 1500, 1500, "raid"))
            .build();
    MissionDef one =
        mission()
            .goal(goal("one", MissionDef.Goal.DESTROY).group("raid", 1))
            .event(on("in", MissionKit.start(), MissionKit.send("raid")))
            .build();
    Simulation sim = play(level, one);
    assertEquals(1, status(sim, "one").needed());
    run(sim, 600, FIRE);
    assertTrue(sim.view().status(1).destroyed(), "the ship in the line of fire");
    assertFalse(sim.view().status(2).destroyed(), "the ship far off");
    assertEquals(GoalStatus.State.DONE, state(sim, "one"));
    MissionDef all =
        mission()
            .goal(goal("all", MissionDef.Goal.DESTROY).group("raid", 0))
            .event(on("in", MissionKit.start(), MissionKit.send("raid")))
            .build();
    Simulation every = play(level, all);
    assertEquals(2, status(every, "all").needed());
    run(every, 600, FIRE);
    assertEquals(1, status(every, "all").amount());
    assertEquals(GoalStatus.State.PENDING, state(every, "all"));
  }

  @Test
  @Krav({"FX_R10.02.03", "FX_R10.03"})
  void protectFailsWhenItsObjectIsDestroyedAndTheMissionIsLost() {
    MissionDef keep =
        mission()
            .goal(goal("keep", MissionDef.Goal.PROTECT).objects("crate"))
            .goal(goal("wait", MissionDef.Goal.SURVIVE).seconds(30))
            .build();
    Simulation sim = play(crateAbove(5), keep);
    run(sim, 120, FIRE);
    assertEquals(GoalStatus.State.FAILED, state(sim, "keep"));
    assertTrue(sim.view().mission().over());
    assertFalse(sim.view().mission().won());
    assertEquals(-1, sim.view().match().winner());
  }

  @Test
  @Krav({"FX_R10.02.03", "FX_R10.03"})
  void protectKeptToTheEndIsReachedWhenTheMissionIsWon() {
    MissionDef keep =
        mission()
            .goal(goal("keep", MissionDef.Goal.PROTECT).objects("crate").minHull(15))
            .goal(goal("wait", MissionDef.Goal.SURVIVE).seconds(1))
            .build();
    Simulation sim = play(crateAbove(20), keep);
    coast(sim, 60);
    assertEquals(GoalStatus.State.PENDING, state(sim, "keep"));
    assertFalse(sim.view().mission().over(), "a goal that holds does not end the mission");
    coast(sim, 70);
    assertTrue(sim.view().mission().won());
    assertEquals(GoalStatus.State.DONE, state(sim, "keep"));
    // One shot takes the hull from 20 to 10, below the least hull of 15: failed.
    Simulation hurt = play(crateAbove(20), keep);
    run(hurt, 1, FIRE);
    coast(hurt, 60);
    assertEquals(GoalStatus.State.FAILED, state(hurt, "keep"));
  }

  @Test
  @Krav("FX_R10.02.03")
  void protectFailsWhenAnyOfItsObjectsGoesBelowTheLeastHull() {
    // Two containers, the one named last in the line of fire: one shot takes it from 20 to 10.
    LevelDef level =
        MissionKit.level()
            .container("aside", 1500, 1500, 8, 20, 20, 100)
            .container("crate", 300, 300, 8, 20, 20, 100)
            .build();
    MissionDef keep =
        mission()
            .goal(goal("keep", MissionDef.Goal.PROTECT).objects("aside", "crate").minHull(15))
            .goal(goal("wait", MissionDef.Goal.SURVIVE).seconds(30))
            .build();
    Simulation sim = play(level, keep);
    coast(sim, 60);
    assertEquals(GoalStatus.State.PENDING, state(sim, "keep"));
    run(sim, 1, FIRE);
    coast(sim, 60);
    assertEquals(GoalStatus.State.FAILED, state(sim, "keep"));
  }

  private static PickupDef pickup(String id, double x, double y) {
    return new PickupDef(id, x, y, 1, 0, "", 0, 1, 1);
  }

  @Test
  @Krav("FX_R10.02.05")
  void collectCountsThePickupsTaken() {
    LevelDef level =
        MissionKit.level().pickup(pickup("p1", 300, 200)).pickup(pickup("p2", 300, 260)).build();
    Simulation sim =
        play(level, mission().goal(goal("take", MissionDef.Goal.COLLECT).count(2)).build());
    run(sim, 110, UP);
    assertEquals(1, status(sim, "take").amount());
    assertEquals(GoalStatus.State.PENDING, state(sim, "take"));
    run(sim, 40, UP);
    assertEquals(GoalStatus.State.DONE, state(sim, "take"));
    assertEquals(List.of("p1", "p2"), sim.view().mission().held());
  }

  @Test
  @Krav("FX_R10.02.05")
  void inAMissionOnlyThePlayerTakesPickups() {
    // A computer ship starts on a pickup: in a duel it would take it; the mission's goal would
    // then lock (the chaos run found it).
    LevelDef level =
        MissionKit.level()
            .pickup(pickup("p1", 1500, 1500))
            .enemy(MissionKit.enemy("thief", 1500, 1500, ""))
            .build();
    Simulation sim =
        play(level, mission().goal(goal("take", MissionDef.Goal.COLLECT).count(1)).build());
    coast(sim, 120);
    assertEquals(1, sim.view().pickups().size());
  }

  @Test
  @Krav("FX_R10.02.05")
  void collectWithABaseCountsOnlyWhatIsBroughtHome() {
    LevelDef level =
        withZone("base", 250, 600, 350, 700)
            .pickup(pickup("p1", 300, 200))
            .pickup(pickup("p2", 300, 260))
            .build();
    Simulation sim =
        play(
            level,
            mission().goal(goal("home", MissionDef.Goal.COLLECT).place("base").count(2)).build());
    run(sim, 150, UP);
    assertEquals(2, sim.view().mission().held().size());
    assertEquals(0, status(sim, "home").amount());
    run(sim, 150, UP);
    assertEquals(GoalStatus.State.DONE, state(sim, "home"));
  }

  @Test
  @Krav({"FX_R10.02.06", "FX_R10.03"})
  void surviveIsDoneWhenItsTimeHasPassed() {
    Simulation sim =
        play(
            MissionKit.level().build(),
            mission().goal(goal("live", MissionDef.Goal.SURVIVE).seconds(2)).build());
    coast(sim, 239);
    assertEquals(GoalStatus.State.PENDING, state(sim, "live"));
    assertEquals(239.0 / 120, status(sim, "live").amount(), 1e-9);
    coast(sim, 1);
    assertEquals(GoalStatus.State.DONE, state(sim, "live"));
    assertTrue(sim.view().mission().won());
  }

  @Test
  @Krav("FX_R10.02.07")
  void holdCountsTheTimeInTheZoneInAll() {
    LevelDef level = withZone("home", 250, 50, 350, 150).build();
    MissionDef hold =
        mission().goal(goal("hold", MissionDef.Goal.HOLD).place("home").seconds(1)).build();
    Simulation stays = play(level, hold);
    coast(stays, 119);
    assertEquals(GoalStatus.State.PENDING, state(stays, "hold"));
    coast(stays, 2);
    assertEquals(GoalStatus.State.DONE, state(stays, "hold"));
    // Leaving after half a second: the time held stops there.
    Simulation leaves = play(level, hold);
    run(leaves, 60, UP);
    run(leaves, 240, PlayerInput.NONE);
    assertEquals(GoalStatus.State.PENDING, state(leaves, "hold"));
    assertTrue(status(leaves, "hold").amount() < 1);
    // Up through a band and, under a pull, back down through it: the time adds up.
    LevelDef band =
        MissionKit.level()
            .uniformGravity(0, -50)
            .zone("band", 250, 300, 350, 350, NONE, 0, NONE, 0, false)
            .build();
    MissionDef twice =
        mission().goal(goal("hold", MissionDef.Goal.HOLD).place("band").seconds(0.8)).build();
    Simulation through = play(band, twice);
    run(through, 120, UP);
    coast(through, 240);
    double once = status(through, "hold").amount();
    assertTrue(once > 0.3 && once < 0.8, "one way through: " + once);
    assertEquals(GoalStatus.State.PENDING, state(through, "hold"));
    coast(through, 360);
    assertEquals(GoalStatus.State.DONE, state(through, "hold"), "both ways through, in all");
  }

  @Test
  @Krav("FX_R10.02.08")
  void aerobaticsIsASpeedReached() {
    Simulation sim =
        play(
            MissionKit.level().build(),
            mission().goal(goal("fast", MissionDef.Goal.AEROBATICS).speeds(250, 0)).build());
    run(sim, 120, UP);
    assertEquals(GoalStatus.State.PENDING, state(sim, "fast"));
    run(sim, 60, UP);
    assertEquals(GoalStatus.State.DONE, state(sim, "fast"));
  }

  @Test
  @Krav("FX_R10.02.08")
  void aerobaticsCountsLapsRoundABody() {
    // A moon circles the ship's start point every two seconds, far enough not to touch it, so the
    // ship goes round the moon as the moon goes round it.
    LevelDef level =
        TestWorlds.level(4000, 4000)
            .modes(LevelDef.MODE_MISSION)
            .orbiting("moon", 10, 0.5, 2000, 2000, 2000, 400, 2, 0)
            .spawn(2000, 2000, 90)
            .build();
    Simulation sim =
        play(
            level,
            mission().goal(goal("laps", MissionDef.Goal.AEROBATICS).laps("moon", 2)).build());
    coast(sim, 250);
    assertEquals(1, status(sim, "laps").amount());
    assertEquals(GoalStatus.State.PENDING, state(sim, "laps"));
    coast(sim, 240);
    assertEquals(GoalStatus.State.DONE, state(sim, "laps"));
  }

  @Test
  @Krav("FX_R10.02.08")
  void aerobaticsIsASlingPastABody() {
    // Up past a small planet 30 e to its left: a third of a turn round it within three radii.
    LevelDef level =
        TestWorlds.level(4000, 4000)
            .modes(LevelDef.MODE_MISSION)
            .body("planet", 1000, 1000, 20, 1, 400)
            .spawn(970, 700, 90)
            .build();
    Simulation sim =
        play(
            level,
            mission().goal(goal("sling", MissionDef.Goal.AEROBATICS).sling("planet")).build());
    run(sim, 120, UP);
    coast(sim, 60);
    assertEquals(GoalStatus.State.PENDING, state(sim, "sling"), "not yet past it");
    coast(sim, 120);
    assertEquals(GoalStatus.State.DONE, state(sim, "sling"));
    // Straight at it from below: it lands on it, and that is no sling.
    LevelDef headOn =
        TestWorlds.level(4000, 4000)
            .modes(LevelDef.MODE_MISSION)
            .body("planet", 1000, 1000, 20, 1, 400)
            .spawn(1000, 700, 90)
            .build();
    Simulation crash =
        play(
            headOn,
            mission().goal(goal("sling", MissionDef.Goal.AEROBATICS).sling("planet")).build());
    run(crash, 60, UP);
    coast(crash, 400);
    assertEquals(GoalStatus.State.PENDING, state(crash, "sling"));
    // Past it so close that it glances off the surface and goes on: touched, no sling.
    LevelDef grazing =
        TestWorlds.level(4000, 4000)
            .modes(LevelDef.MODE_MISSION)
            .body("planet", 1000, 1000, 20, 120, 400)
            .spawn(976, 700, 90)
            .build();
    Simulation graze =
        play(
            grazing,
            mission().goal(goal("sling", MissionDef.Goal.AEROBATICS).sling("planet")).build());
    List<SimEvent> grazed = run(graze, 90, UP);
    grazed.addAll(coast(graze, 300));
    assertTrue(
        MissionKit.only(grazed, SimEvent.Collided.class).stream()
            .anyMatch(c -> c.surfaceId().equals("planet")),
        "it touched the planet");
    assertTrue(
        Math.hypot(graze.view().ship(0).x() - 1000, graze.view().ship(0).y() - 1000) > 60,
        "and went on, out of its near zone");
    assertEquals(GoalStatus.State.PENDING, state(graze, "sling"));
  }

  /** A guard 500 e above the start point, idle; maybe a wall between them. */
  private static LevelDef guarded(boolean wall) {
    TestWorlds.Builder level = MissionKit.level().enemy(MissionKit.enemy("guard", 300, 600, ""));
    if (wall) {
      level.box("screen", 200, 300, 400, 340);
    }
    return level.build();
  }

  @Test
  @Krav("FX_R10.02.09")
  void unseenFailsWhenAGuardSeesTheShipAndItsEngineIsSeenFarther() {
    MissionDef sneak =
        mission()
            .goal(goal("unseen", MissionDef.Goal.UNSEEN).objects("guard").sight(200, 600))
            .goal(goal("wait", MissionDef.Goal.SURVIVE).seconds(30))
            .build();
    Simulation gliding = play(guarded(false), sneak);
    coast(gliding, 120);
    assertEquals(GoalStatus.State.PENDING, state(gliding, "unseen"), "500 e off, gliding");
    Simulation burning = play(guarded(false), sneak);
    run(burning, 2, UP);
    assertEquals(GoalStatus.State.FAILED, state(burning, "unseen"), "500 e off, the engine on");
    assertTrue(burning.view().mission().over());
    Simulation hidden = play(guarded(true), sneak);
    run(hidden, 2, UP);
    assertEquals(GoalStatus.State.PENDING, state(hidden, "unseen"), "a wall between");
  }

  @Test
  @Krav("FX_R10.02.09")
  void onlyTheGuardsTheGoalNamesKeepWatch() {
    // Another computer ship, close by and seeing the ship, is no guard of this goal.
    LevelDef level =
        MissionKit.level()
            .enemy(MissionKit.enemy("guard", 300, 600, ""))
            .enemy(MissionKit.enemy("bystander", 400, 100, ""))
            .build();
    MissionDef named =
        mission()
            .goal(goal("unseen", MissionDef.Goal.UNSEEN).objects("guard").sight(200, 600))
            .goal(goal("wait", MissionDef.Goal.SURVIVE).seconds(30))
            .build();
    Simulation sim = play(level, named);
    coast(sim, 120);
    assertEquals(GoalStatus.State.PENDING, state(sim, "unseen"));
    MissionDef everyone =
        mission()
            .goal(goal("unseen", MissionDef.Goal.UNSEEN).sight(200, 600))
            .goal(goal("wait", MissionDef.Goal.SURVIVE).seconds(30))
            .build();
    Simulation all = play(level, everyone);
    coast(all, 2);
    assertEquals(GoalStatus.State.FAILED, state(all, "unseen"), "with no guard named, all watch");
  }

  @Test
  @Krav("FX_R10.03")
  void oneRequiredGoalReachedOfTwoDoesNotWinTheMission() {
    MissionDef two =
        mission()
            .goal(goal("live", MissionDef.Goal.SURVIVE).seconds(1))
            .goal(goal("far", MissionDef.Goal.REACH).place("far"))
            .build();
    Simulation sim = play(withZone("far", 1800, 1800, 1900, 1900).build(), two);
    coast(sim, 240);
    assertEquals(GoalStatus.State.DONE, state(sim, "live"));
    assertFalse(sim.view().mission().over(), "the other required goal is still to reach");
    assertFalse(sim.view().match().over());
  }

  @Test
  @Krav("FX_R10.02.09")
  void unseenWithATimeLimitIsReachedWhenTheTimeIsUpUnseen() {
    MissionDef sneak =
        mission().goal(goal("unseen", MissionDef.Goal.UNSEEN).sight(200, 600).timeLimit(1)).build();
    Simulation sim = play(guarded(false), sneak);
    coast(sim, 121);
    assertEquals(GoalStatus.State.DONE, state(sim, "unseen"));
    assertTrue(sim.view().mission().won());
  }

  @Test
  @Krav("FX_R10.03")
  void anOptionalGoalNeitherHoldsBackNorLosesTheMission() {
    MissionDef mixed =
        mission()
            .goal(goal("live", MissionDef.Goal.SURVIVE).seconds(1))
            .goal(goal("hit", MissionDef.Goal.DESTROY).objects("crate").optional().timeLimit(0.5))
            .build();
    Simulation sim = play(crateAbove(5), mixed);
    coast(sim, 61);
    assertEquals(GoalStatus.State.FAILED, state(sim, "hit"));
    assertFalse(sim.view().mission().over());
    coast(sim, 60);
    assertTrue(sim.view().mission().won());
  }

  @Test
  @Krav("FX_R10.03")
  void theMissionIsLostWhenThePlayerHasNoLifeLeft() {
    // A deadly floor under a pull: the one life is gone on the first touch.
    LevelDef level = MissionKit.level().uniformGravity(0, -100).deadlyWalls().build();
    Simulation sim =
        play(
            level,
            mission().lives(1).goal(goal("live", MissionDef.Goal.SURVIVE).seconds(30)).build());
    List<SimEvent> events = coast(sim, 240);
    assertTrue(sim.view().mission().over());
    assertFalse(sim.view().mission().won());
    assertEquals(GoalStatus.State.PENDING, state(sim, "live"));
    assertEquals(-1, MissionKit.only(events, SimEvent.MatchOver.class).get(0).winner());
  }

  @Test
  @Krav({"FX_R10.03", "FX_R09.03"})
  void whenItsTimeIsUpTheMissionIsLostWithARequiredGoalStillToReach() {
    Simulation sim =
        play(
            withZone("far", 1800, 1800, 1900, 1900).build(),
            mission().timeLimit(2).goal(goal("far", MissionDef.Goal.REACH).place("far")).build());
    assertEquals(2, sim.view().match().secondsLeft(), 1e-9);
    coast(sim, 239);
    assertFalse(sim.view().mission().over());
    coast(sim, 1);
    assertTrue(sim.view().mission().over());
    assertFalse(sim.view().mission().won());
  }

  @Test
  @Krav({"FX_R10.02", "FX_R10.04.21"})
  void aHiddenGoalIsNotJudgedUntilShownAndItsLimitsCountFromThen() {
    MissionDef later =
        mission()
            .goal(goal("live", MissionDef.Goal.SURVIVE).seconds(1).hidden())
            .event(on("show", MissionKit.every(2), MissionKit.showGoal("live", true)))
            .build();
    Simulation sim = play(MissionKit.level().build(), later);
    coast(sim, 200);
    assertFalse(status(sim, "live").shown());
    assertEquals(GoalStatus.State.PENDING, state(sim, "live"));
    assertEquals(0, status(sim, "live").amount());
    coast(sim, 40);
    assertTrue(status(sim, "live").shown());
    coast(sim, 119);
    assertEquals(GoalStatus.State.PENDING, state(sim, "live"));
    coast(sim, 1);
    assertEquals(GoalStatus.State.DONE, state(sim, "live"));
  }

  @Test
  @Krav({"FX_R10.02", "FX_R10.04.21"})
  void aHiddenGoalsFuelLimitCountsTheFuelBurntSinceItWasShown() {
    // The fighter burns a unit of fuel a second at full thrust; the goal allows half a unit.
    LevelDef level = withZone("far", 1800, 1800, 1900, 1900).fuel(LevelDef.FUEL_PLENTY).build();
    MissionDef mission =
        mission()
            .goal(
                goal("far", MissionDef.Goal.REACH).place("far").fuelLimit(0.5).optional().hidden())
            .goal(goal("live", MissionDef.Goal.SURVIVE).seconds(30))
            .event(on("show", MissionKit.every(2), MissionKit.showGoal("far", true)))
            .build();
    Simulation sim = play(level, mission);
    run(sim, 120, UP);
    coast(sim, 130);
    assertTrue(status(sim, "far").shown());
    assertEquals(1, sim.view().mission().fuel(), 0.01, "a unit burnt before the goal was shown");
    assertEquals(GoalStatus.State.PENDING, state(sim, "far"));
    run(sim, 30, UP);
    assertEquals(GoalStatus.State.PENDING, state(sim, "far"), "a quarter of a unit since");
    run(sim, 60, UP);
    assertEquals(GoalStatus.State.FAILED, state(sim, "far"));
  }

  @Test
  @Krav("FX_R10.02")
  void aGoalFailsWhenItsTimeOrItsFuelRunsOut() {
    LevelDef level = withZone("far", 1800, 1800, 1900, 1900).fuel(LevelDef.FUEL_PLENTY).build();
    Simulation late =
        play(
            level,
            mission()
                .goal(goal("far", MissionDef.Goal.REACH).place("far").timeLimit(1).optional())
                .goal(goal("live", MissionDef.Goal.SURVIVE).seconds(30))
                .build());
    coast(late, 119);
    assertEquals(GoalStatus.State.PENDING, state(late, "far"));
    coast(late, 1);
    assertEquals(GoalStatus.State.FAILED, state(late, "far"));
    // The fighter burns a unit of fuel a second at full thrust (fuel.engineRate).
    Simulation thirsty =
        play(
            level,
            mission()
                .goal(goal("far", MissionDef.Goal.REACH).place("far").fuelLimit(0.5).optional())
                .goal(goal("live", MissionDef.Goal.SURVIVE).seconds(30))
                .build());
    run(thirsty, 30, UP);
    assertEquals(GoalStatus.State.PENDING, state(thirsty, "far"));
    run(thirsty, 60, UP);
    assertEquals(GoalStatus.State.FAILED, state(thirsty, "far"));
  }
}
