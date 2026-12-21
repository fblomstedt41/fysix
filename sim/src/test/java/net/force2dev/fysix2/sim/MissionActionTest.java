package net.force2dev.fysix2.sim;

import static net.force2dev.fysix2.sim.MissionKit.coast;
import static net.force2dev.fysix2.sim.MissionKit.counter;
import static net.force2dev.fysix2.sim.MissionKit.goal;
import static net.force2dev.fysix2.sim.MissionKit.mission;
import static net.force2dev.fysix2.sim.MissionKit.on;
import static net.force2dev.fysix2.sim.MissionKit.only;
import static net.force2dev.fysix2.sim.MissionKit.play;
import static net.force2dev.fysix2.sim.MissionKit.run;
import static net.force2dev.fysix2.sim.MissionKit.state;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.MissionDef;
import net.force2dev.fysix2.format.api.PickupDef;
import net.force2dev.fysix2.format.api.TurretDef;
import net.force2dev.fysix2.sim.api.GoalStatus;
import net.force2dev.fysix2.sim.api.MissionStatus;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.SimEvent;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/** What the events of a mission do (FX_R10.04.20–.36): one test per action. */
class MissionActionTest {

  private static final PlayerInput UP = TestWorlds.thrust();

  /** A mission whose one event, at the start, does the given. */
  private static MissionDef atStart(MissionDef.Action... actions) {
    return mission().event(on("go", MissionKit.start(), actions)).build();
  }

  @Test
  @Krav({"FX_R10.04.20", "FX_R18.19"})
  void showTextToldWithItsWords() {
    MissionDef mission =
        mission()
            .text("hello", "Välkommen till uppdraget")
            .event(on("go", MissionKit.start(), MissionKit.text("hello")))
            .build();
    List<SimEvent> events = coast(play(MissionKit.level().build(), mission), 1);
    assertEquals(
        List.of(new SimEvent.MissionText(0, "hello", "Välkommen till uppdraget")),
        only(events, SimEvent.MissionText.class));
  }

  @Test
  @Krav({"FX_R10.04.21", "FX_R10.08"})
  void showOrHideAGoalChangesTheGoalsShown() {
    MissionDef mission =
        mission()
            .goal(goal("a", MissionDef.Goal.SURVIVE).seconds(30))
            .goal(goal("b", MissionDef.Goal.SURVIVE).seconds(30).optional().hidden())
            .event(
                on(
                    "swap",
                    MissionKit.every(1),
                    MissionKit.showGoal("a", false),
                    MissionKit.showGoal("b", true)))
            .build();
    Simulation sim = play(MissionKit.level().build(), mission);
    coast(sim, 1);
    assertEquals(
        List.of("a"),
        sim.view().mission().goals().stream()
            .filter(GoalStatus::shown)
            .map(GoalStatus::id)
            .toList());
    List<SimEvent> events = coast(sim, 120);
    assertEquals(
        List.of("b"),
        sim.view().mission().goals().stream()
            .filter(GoalStatus::shown)
            .map(GoalStatus::id)
            .toList());
    assertEquals(
        List.of(
            new SimEvent.GoalChanged(119, "a", GoalStatus.State.PENDING, false),
            new SimEvent.GoalChanged(119, "b", GoalStatus.State.PENDING, true)),
        only(events, SimEvent.GoalChanged.class));
  }

  @Test
  @Krav({"FX_R10.04.22", "FX_R10.03"})
  void setAGoalReachedOrFailed() {
    MissionDef reached =
        mission()
            .goal(goal("far", MissionDef.Goal.REACH).place("far"))
            .event(on("give", MissionKit.every(1), MissionKit.setGoal("far", true)))
            .build();
    LevelDef level =
        MissionKit.level()
            .zone(
                "far",
                1800,
                1800,
                1900,
                1900,
                new net.force2dev.fysix2.format.api.Point(0, 0),
                0,
                new net.force2dev.fysix2.format.api.Point(0, 0),
                0,
                false)
            .build();
    Simulation won = play(level, reached);
    coast(won, 120);
    assertEquals(GoalStatus.State.DONE, state(won, "far"));
    assertTrue(won.view().mission().won());
    MissionDef failed =
        mission()
            .goal(goal("far", MissionDef.Goal.REACH).place("far"))
            .event(on("take", MissionKit.every(1), MissionKit.setGoal("far", false)))
            .build();
    Simulation lost = play(level, failed);
    coast(lost, 120);
    assertEquals(GoalStatus.State.FAILED, state(lost, "far"));
    assertTrue(lost.view().mission().over());
    assertFalse(lost.view().mission().won());
  }

  @Test
  @Krav("FX_R10.04.23")
  void sendInAGroupBringsItsShipsInAndOnlyThoseNotInPlay() {
    LevelDef level =
        MissionKit.level()
            .enemy(MissionKit.enemy("still", 1500, 400, ""))
            .enemy(MissionKit.enemy("a", 300, 280, "raid"))
            .enemy(MissionKit.enemy("b", 1500, 1500, "raid"))
            .build();
    MissionDef mission =
        mission()
            .event(on("raid", MissionKit.every(1), MissionKit.send("raid")))
            .event(
                on(
                    "again",
                    MissionKit.destroyed("a"),
                    List.of(),
                    false,
                    1,
                    MissionKit.send("raid")))
            .build();
    Simulation sim = play(level, mission);
    assertEquals(4, sim.view().shipCount(), "the player, one from the start, two of the group");
    assertTrue(sim.view().status(2).destroyed(), "not yet sent");
    coast(sim, 120);
    assertFalse(sim.view().status(2).destroyed());
    assertFalse(sim.view().status(3).destroyed());
    assertEquals("a", sim.view().enemy(2).id());
    assertEquals(1500, sim.view().ship(3).x(), 1e-9);
    // The ship in the line of fire is shot down; sent again, it alone comes back.
    PlayerInput fire = new PlayerInput(0f, 0f, PlayerInput.BUTTON_FIRE, Float.NaN);
    for (int t = 0; t < 1200 && !sim.view().status(2).destroyed(); t++) {
      run(sim, 1, fire);
    }
    assertTrue(sim.view().status(2).destroyed());
    double bx = sim.view().ship(3).x();
    double by = sim.view().ship(3).y();
    coast(sim, 110);
    assertTrue(sim.view().status(2).destroyed(), "not before the delay");
    coast(sim, 10);
    assertFalse(sim.view().status(2).destroyed());
    assertEquals(300, sim.view().ship(2).x(), 1e-9);
    assertEquals(280, sim.view().ship(2).y(), 1e-9);
    assertEquals(bx, sim.view().ship(3).x(), 1e-9, "the ship still in play stays");
    assertEquals(by, sim.view().ship(3).y(), 1e-9);
    assertEquals(
        0, sim.view().status(3).invulnerable(), "not brought in, and not protected, again");
  }

  @Test
  @Krav("FX_R10.04.23")
  void ofTwoGroupsOnlyTheOneSentComesIn() {
    LevelDef level =
        MissionKit.level()
            .enemy(MissionKit.enemy("a", 1500, 400, "raid"))
            .enemy(MissionKit.enemy("b", 1500, 1500, "rear"))
            .build();
    // The groups have their slots in the order the mission first names them: raid's, then rear's.
    MissionDef mission =
        mission()
            .event(on("raid", MissionKit.every(2), MissionKit.send("raid")))
            .event(on("rear", MissionKit.every(1), MissionKit.send("rear")))
            .build();
    Simulation sim = play(level, mission);
    coast(sim, 119);
    assertTrue(sim.view().status(1).destroyed());
    assertTrue(sim.view().status(2).destroyed());
    coast(sim, 1);
    assertTrue(sim.view().status(1).destroyed(), "the group raid is not sent yet");
    assertFalse(sim.view().status(2).destroyed());
    assertEquals("b", sim.view().enemy(2).id());
    coast(sim, 120);
    assertFalse(sim.view().status(1).destroyed());
    assertEquals("a", sim.view().enemy(1).id());
  }

  @Test
  @Krav({"FX_R10.04.25", "FX_R10.06"})
  void aGravityPointIsTurnedOffUpAndOnAgain() {
    LevelDef level = MissionKit.level().point("well", 1700, 1700, 20, 50, 200).build();
    MissionDef mission =
        mission()
            .event(on("off", MissionKit.every(1), MissionKit.gravity("well", 0)))
            .event(on("up", MissionKit.every(2), MissionKit.gravity("well", 2)))
            .event(on("on", MissionKit.every(3), MissionKit.gravity("well", 1)))
            .build();
    Simulation sim = play(level, mission);
    double before = sim.view().gravityAt(1700, 1750).y();
    assertTrue(before < 0);
    coast(sim, 120);
    assertEquals(0, sim.view().gravityAt(1700, 1750).y());
    coast(sim, 120);
    assertEquals(2 * before, sim.view().gravityAt(1700, 1750).y(), 1e-9);
    coast(sim, 120);
    assertEquals(before, sim.view().gravityAt(1700, 1750).y(), 1e-9);
  }

  @Test
  @Krav({"FX_R10.04.25", "FX_R10.06"})
  void aGravitySourceIsTurnedOffUpAndOn() {
    LevelDef level =
        MissionKit.level()
            .body("planet", 1000, 1000, 50, 100, 600)
            .point("well", 1700, 1700, 20, 50, 200)
            .build();
    MissionDef mission =
        mission()
            .event(
                on(
                    "off",
                    MissionKit.every(1),
                    MissionKit.gravity("planet", 0),
                    MissionKit.gravity("well", 0)))
            .event(on("up", MissionKit.every(2), MissionKit.gravity("planet", 2)))
            .build();
    Simulation sim = play(level, mission);
    double before = sim.view().gravityAt(1000, 1200).y();
    assertTrue(before < 0);
    assertTrue(sim.view().gravityAt(1700, 1750).y() < 0);
    coast(sim, 120);
    assertEquals(0, sim.view().gravityAt(1000, 1200).y());
    assertEquals(0, sim.view().gravityAt(1700, 1750).y());
    assertEquals(0, sim.view().escapeSpeedAt(1000, 1200));
    coast(sim, 120);
    assertEquals(2 * before, sim.view().gravityAt(1000, 1200).y(), 1e-9);
  }

  @Test
  @Krav({"FX_R10.04.25", "FX_R07.03.02"})
  void aStarWhoseGravityIsTurnedOffBurnsNoMoreAndItsSurfaceNoLongerDestroys() {
    // The levels review of W9, N5: Novan in Flykten still pulled and burnt after it exploded
    // (docs/adr/0132). A fighter 12 e above a star, its gravity off from the start and a pull of
    // the level's own of 50 e/s² down onto it: it comes down on the star as on a planet.
    LevelDef level =
        TestWorlds.level(2000, 2000)
            .modes(LevelDef.MODE_MISSION)
            .star("sol", 1000, 1000, 50, 100, 600, 30, 300)
            .uniformGravity(0, -50)
            .spawn(1000, 1000 + 50 + 6 + 12, 90)
            .build();
    MissionDef mission =
        mission().event(on("out", MissionKit.start(), MissionKit.gravity("sol", 0))).build();
    Simulation sim = play(level, mission);
    List<SimEvent> events = new java.util.ArrayList<>();
    for (int t = 0; t < 240; t++) {
      events.addAll(coast(sim, 1));
    }
    assertFalse(sim.view().body(0).star(), "the view tells it is no star now");
    assertEquals(0, sim.view().body(0).heat());
    assertEquals(-50, sim.view().gravityAt(1000, 1200).y(), "only the level's own pull is left");
    assertTrue(events.stream().anyMatch(e -> e instanceof SimEvent.Landed), events.toString());
    assertTrue(events.stream().noneMatch(e -> e instanceof SimEvent.Destroyed), events.toString());
    assertTrue(
        events.stream()
            .noneMatch(
                e ->
                    e instanceof SimEvent.Damaged d
                        && d.cause() == SimEvent.DamageCause.STAR
                        && d.tick() > 0),
        "no heat after the first step, the one the event turned it off in: " + events);
  }

  @Test
  @Krav({"FX_R10.04.25", "FX_R07.03.02"})
  void aShipLandedOnAStarTurnedOffLetsGoWhenAMissionLightsItAgainAndItsSurfaceDestroysIt() {
    // The release's flight-lab review, N4: a ship landed on a star a mission turned off stayed
    // landed when the mission lit it again, sitting on a burning star (docs/adr/0035, 0132).
    LevelDef level =
        TestWorlds.level(2000, 2000)
            .modes(LevelDef.MODE_MISSION)
            .star("sol", 1000, 1000, 50, 100, 600, 30, 300)
            .uniformGravity(0, -50)
            .spawn(1000, 1000 + 50 + 6 + 12, 90)
            .build();
    MissionDef mission =
        mission()
            .event(on("out", MissionKit.start(), MissionKit.gravity("sol", 0)))
            .event(on("lit", MissionKit.landed("sol"), MissionKit.gravity("sol", 1)))
            .build();
    Simulation sim = play(level, mission);
    List<SimEvent> events = new java.util.ArrayList<>();
    for (int t = 0; t < 240; t++) {
      events.addAll(coast(sim, 1));
    }
    long landed =
        events.stream()
            .filter(SimEvent.Landed.class::isInstance)
            .mapToLong(SimEvent::tick)
            .findFirst()
            .orElseThrow(() -> new AssertionError("it lands on the star turned off: " + events));
    assertTrue(sim.view().body(0).star(), "the star burns again");
    SimEvent.Destroyed burnt =
        events.stream()
            .filter(SimEvent.Destroyed.class::isInstance)
            .map(SimEvent.Destroyed.class::cast)
            .findFirst()
            .orElseThrow(() -> new AssertionError("not destroyed on the burning star: " + events));
    assertEquals(SimEvent.DamageCause.STAR, burnt.cause(), "by the star's surface");
    assertTrue(
        burnt.tick() <= landed + 3,
        "within a few steps of the star lighting: landed " + landed + ", " + burnt);
  }

  @Test
  @Krav({"FX_R04.15", "FX_R10.04.25"})
  void aPassagePastABodyWhoseGravityIsTurnedOffIsNotBrakedByTheSoftCap() {
    // A body a mission turns off is still a body to pass (docs/adr/0132): Novan in Flykten stops
    // pulling when it explodes, and the ships fleeing past it at twice the soft cap must not be
    // braked by it then. A fighter thrown to some 900 e/s 1 000 e from such a body keeps its
    // speed; thrown as far out in open space, it falls back toward the cap.
    double[] past = speedsAfterAThrow(5000, 5000);
    double[] open = speedsAfterAThrow(9500, 9500);
    assertTrue(past[0] > 800 && open[0] > 800, "thrown past the cap: " + past[0] + ", " + open[0]);
    assertEquals(past[0], past[1], 1e-9, "beside the body turned off: not braked");
    assertTrue(open[1] < open[0] - 50, "in open space: braked, " + open[0] + " to " + open[1]);
  }

  /**
   * A fighter 1 000 e below where a body might stand, thrown sideways by a wave: its speed half a
   * second after the throw, and one second after that. The body, of range 3 000, stands at a place
   * and is turned off from the start.
   */
  private static double[] speedsAfterAThrow(double bodyX, double bodyY) {
    LevelDef level =
        TestWorlds.level(10_000, 10_000)
            .modes(LevelDef.MODE_MISSION)
            .body("planet", bodyX, bodyY, 50, 100, 3000)
            .spawn(5000, 4000, 90)
            .build();
    MissionDef mission =
        mission().event(on("off", MissionKit.start(), MissionKit.gravity("planet", 0))).build();
    Simulation sim = play(level, mission);
    coast(sim, 1);
    double mass = sim.view().status(0).mass();
    List<PlayerInput> idle = new java.util.ArrayList<>();
    while (idle.size() < sim.view().shipCount()) {
      idle.add(PlayerInput.NONE);
    }
    sim.step(
        new net.force2dev.fysix2.sim.api.TickInput(
            sim.tick(),
            idle,
            List.of(
                new net.force2dev.fysix2.sim.api.Command.Explode(4800, 4000, 2 * 900 * mass, 400))),
        event -> {});
    coast(sim, 60);
    double first = sim.view().ship(0).speed();
    coast(sim, 120);
    return new double[] {first, sim.view().ship(0).speed()};
  }

  @Test
  @Krav({"FX_R10.04.26", "FX_R10.06"})
  void aBodysOrbitIsStoppedAndStartedFromWhereItStood() {
    LevelDef level =
        TestWorlds.level(4000, 4000)
            .modes(LevelDef.MODE_MISSION)
            .orbiting("moon", 20, 10, 200, 2000, 2000, 800, 8, 0)
            .spawn(500, 500, 90)
            .build();
    MissionDef mission =
        mission()
            .event(on("stop", MissionKit.every(1), MissionKit.orbit("moon", false)))
            .event(on("go", MissionKit.every(3), MissionKit.orbit("moon", true)))
            .build();
    Simulation sim = play(level, mission);
    coast(sim, 120);
    double x = sim.view().body(0).x();
    double y = sim.view().body(0).y();
    coast(sim, 120);
    assertEquals(x, sim.view().body(0).x(), 1e-9);
    assertEquals(y, sim.view().body(0).y(), 1e-9);
    assertEquals(0, sim.view().body(0).velocityX(), 1e-9);
    coast(sim, 120);
    // Started again after two seconds still: it has gone one second of its eight round, as a moon
    // never stopped would have after one second; and it moves on from there.
    Simulation never = play(level, mission().build());
    coast(never, 120);
    assertEquals(never.view().body(0).x(), x, 1e-9);
    coast(never, 1);
    coast(sim, 1);
    assertEquals(never.view().body(0).x(), sim.view().body(0).x(), 1e-9);
    assertEquals(never.view().body(0).y(), sim.view().body(0).y(), 1e-9);
  }

  @Test
  @Krav({"FX_R10.04.27", "FX_R10.06"})
  void anExplosionHurtsNearItsCentreAndAShockwaveOnlyPushes() {
    LevelDef level = MissionKit.level().free("stone", 600, 100, 0, 0, 5, 10).build();
    Simulation blast = play(level, atStart(MissionKit.explode(true, 330, 100, 2000, 600)));
    List<SimEvent> events = coast(blast, 60);
    assertEquals(1, only(events, SimEvent.Exploded.class).size());
    assertTrue(only(events, SimEvent.Damaged.class).stream().anyMatch(d -> d.slot() == 0));
    assertTrue(blast.view().freeBody(0).velocityX() > 0, "the stone is pushed away");
    Simulation wave = play(level, atStart(MissionKit.explode(false, 330, 100, 2000, 600)));
    List<SimEvent> pushed = coast(wave, 60);
    assertTrue(only(pushed, SimEvent.Damaged.class).isEmpty());
    assertTrue(wave.view().freeBody(0).velocityX() > 0);
    assertTrue(wave.view().ship(0).velocityX() < 0, "the ship is pushed away");
  }

  @Test
  @Krav({"FX_R10.04.28", "FX_R10.04.17"})
  void aPickupIsGivenAndTakenAway() {
    // A pickup that makes the ship twice as heavy for a while: what it gives is plain to see.
    LevelDef level =
        MissionKit.level().pickup(new PickupDef("tank", 1500, 1500, 0, 0, "", 0, 2, 1)).build();
    MissionDef mission =
        mission()
            .counters("had")
            .event(on("give", MissionKit.every(1), MissionKit.give("tank")))
            .event(on("take", MissionKit.every(2), MissionKit.take("tank")))
            .event(
                on(
                    "look",
                    MissionKit.every(0.5),
                    List.of(MissionKit.has("tank")),
                    true,
                    0,
                    counter("had", "add", 1)))
            .build();
    Simulation sim = play(level, mission);
    assertEquals(1, sim.view().status(0).massChange());
    coast(sim, 120);
    assertEquals(2, sim.view().status(0).massChange());
    assertEquals(List.of("tank"), sim.view().mission().held());
    assertTrue(sim.view().pickups().isEmpty(), "taken from where it lay");
    coast(sim, 120);
    assertEquals(List.of(), sim.view().mission().held());
    assertEquals(2, sim.view().mission().counters().get(0), "held at 1 and 1.5 s");
  }

  @Test
  @Krav({"FX_R10.04.29", "FX_R10.05"})
  void aCounterIsSetOrAddedToAndAFlagSetClearedOrToggled() {
    MissionDef mission =
        mission()
            .counters("n")
            .flags("f")
            .event(
                on("a", MissionKit.every(1), counter("n", "set", 10), MissionKit.flag("f", "set")))
            .event(
                on(
                    "b",
                    MissionKit.every(2),
                    counter("n", "add", -3),
                    MissionKit.flag("f", "toggle")))
            .event(on("c", MissionKit.every(3), MissionKit.flag("f", "toggle")))
            .event(on("d", MissionKit.every(4), MissionKit.flag("f", "clear")))
            .build();
    Simulation sim = play(MissionKit.level().build(), mission);
    coast(sim, 120);
    assertEquals(List.of(10), sim.view().mission().counters());
    assertEquals(List.of(true), sim.view().mission().flags());
    coast(sim, 120);
    assertEquals(List.of(7), sim.view().mission().counters());
    assertEquals(List.of(false), sim.view().mission().flags());
    coast(sim, 120);
    assertEquals(List.of(true), sim.view().mission().flags());
    coast(sim, 120);
    assertEquals(List.of(false), sim.view().mission().flags());
  }

  @Test
  @Krav({"FX_R10.04.29", "FX_R10.05"})
  void aCounterSetTakesTheValueWhateverItHeldAndOnlyTheCounterNamed() {
    MissionDef mission =
        mission()
            .counters("other", "n")
            .event(
                on("add", MissionKit.every(1), counter("n", "add", 5), counter("other", "add", 2)))
            .event(on("set", MissionKit.every(2), counter("n", "set", 10)))
            .build();
    Simulation sim = play(MissionKit.level().build(), mission);
    coast(sim, 120);
    assertEquals(List.of(2, 5), sim.view().mission().counters());
    coast(sim, 120);
    assertEquals(List.of(2, 10), sim.view().mission().counters(), "set to 10, not 5 and 10 more");
  }

  @Test
  @Krav({"FX_R10.04.31", "FX_R08.13"})
  void moveTheCameraIsToldWithThePlaceAndTheTime() {
    List<SimEvent> events =
        coast(play(MissionKit.level().build(), atStart(MissionKit.camera(1500, 800, 3))), 1);
    assertEquals(
        List.of(new SimEvent.CameraMoved(0, 1500, 800, 3)),
        only(events, SimEvent.CameraMoved.class));
  }

  @Test
  @Krav("FX_R10.04.32")
  void playASoundOrChangeTheMusicIsTold() {
    List<SimEvent> events =
        coast(
            play(
                MissionKit.level().build(),
                atStart(MissionKit.sound("explosion", false), MissionKit.sound("tension", true))),
            1);
    assertEquals(
        List.of(
            new SimEvent.MissionSound(0, "explosion", false),
            new SimEvent.MissionSound(0, "tension", true)),
        only(events, SimEvent.MissionSound.class));
  }

  @Test
  @Krav({"FX_R10.04.33", "FX_R10.09", "FX_R02.10"})
  void aCheckpointSavesTheMissionAndTheShipComesBackThere() {
    LevelDef level =
        MissionKit.level()
            .uniformGravity(0, -100)
            .deadlyWalls()
            .box("ledge", 1000, 1000, 1200, 1040)
            .build();
    MissionDef mission =
        mission()
            .counters("n")
            .flags("f")
            .timers("t")
            .event(
                on(
                    "save",
                    MissionKit.start(),
                    counter("n", "set", 5),
                    MissionKit.timer("t", 100),
                    MissionKit.checkpoint(1100, 1060, 90)))
            .event(
                MissionKit.on(
                    "later", MissionKit.every(0.5), List.of(), true, 0, counter("n", "add", 1)))
            .event(on("raise", MissionKit.every(0.25), MissionKit.flag("f", "set")))
            .build();
    Simulation sim = play(level, mission);
    List<SimEvent> start = coast(sim, 1);
    assertEquals(
        List.of(new SimEvent.CheckpointSaved(0, 1100, 1060)),
        only(start, SimEvent.CheckpointSaved.class));
    MissionStatus saved = sim.view().mission().checkpoint();
    assertEquals(List.of(5), saved.counters());
    assertNull(saved.checkpoint());
    // The ship falls onto the deadly floor, and comes back at the checkpoint, not its start.
    List<SimEvent> events = coast(sim, 600);
    List<SimEvent.Respawned> back = only(events, SimEvent.Respawned.class);
    assertFalse(back.isEmpty());
    assertEquals(1100, back.get(0).x(), 1e-9);
    assertEquals(1060, back.get(0).y(), 1e-9);
    assertEquals(List.of(5), sim.view().mission().checkpoint().counters(), "kept as saved");
    // The mission goes on as it stands: the counter raised since the checkpoint, the flag set
    // after it, and the timer started with it all keep their state after the comeback.
    List<SimEvent> all = new java.util.ArrayList<>(start);
    all.addAll(events);
    long raised =
        only(all, SimEvent.EventFired.class).stream()
            .filter(e -> e.event().equals("later"))
            .count();
    assertTrue(raised >= 10, "raised every half second: " + raised);
    MissionStatus now = sim.view().mission();
    assertEquals(List.of((int) (5 + raised)), now.counters(), "the live counter goes on");
    assertEquals(List.of(true), now.flags(), "the flag set after the checkpoint stands");
    assertEquals(100 - 600 / 120.0, now.timers().get(0), 1e-6, "the timer runs on");
  }

  @Test
  @Krav("FX_R10.04.34")
  void anObjectIsMovedToAPlaceAtRestUnlessThePlaceIsInAWall() {
    LevelDef level = MissionKit.level().free("stone", 600, 600, 50, 0, 5).build();
    Simulation sim = play(level, atStart(MissionKit.move("stone", 1500, 1500)));
    coast(sim, 1);
    assertEquals(1500, sim.view().freeBody(0).x(), 1e-9);
    assertEquals(1500, sim.view().freeBody(0).y(), 1e-9);
    assertEquals(0, sim.view().freeBody(0).velocityX());
    Simulation wall = play(level, atStart(MissionKit.move("stone", 1000, 20)));
    coast(wall, 1);
    assertTrue(wall.view().freeBody(0).x() < 700, "left where it was");
  }

  @Test
  @Krav("FX_R10.04.35")
  void aTurretChangesTeamAndSparesItsNewTeam() {
    LevelDef level =
        MissionKit.level()
            .turret(new TurretDef("gun", 300, 600, 1, "cannon", 270, 360, 360, 0))
            .build();
    MissionDef mission =
        mission().event(on("turn", MissionKit.every(1), MissionKit.turret("gun", 0))).build();
    Simulation sim = play(level, mission);
    List<SimEvent> before = coast(sim, 119);
    assertFalse(only(before, SimEvent.TurretFired.class).isEmpty(), "it fires at the player");
    coast(sim, 61);
    assertEquals(0, sim.view().turret(0).team());
    List<SimEvent> after = coast(sim, 240);
    assertTrue(only(after, SimEvent.TurretFired.class).isEmpty(), "the player is of its team now");
  }

  @Test
  @Krav("FX_R10.04.35")
  void aTurretMovedToAThirdTeamIsOfThatTeamAndStillFiresAtThePlayer() {
    LevelDef level =
        MissionKit.level()
            .turret(new TurretDef("gun", 300, 600, 1, "cannon", 270, 360, 360, 0))
            .build();
    MissionDef mission =
        mission().event(on("turn", MissionKit.every(1), MissionKit.turret("gun", 2))).build();
    Simulation sim = play(level, mission);
    assertEquals(1, sim.view().turret(0).team());
    coast(sim, 180);
    assertEquals(2, sim.view().turret(0).team());
    List<SimEvent> after = coast(sim, 240);
    assertFalse(only(after, SimEvent.TurretFired.class).isEmpty(), "the player is not of team 2");
  }

  @Test
  @Krav({"FX_R10.04.36", "FX_R10.03"})
  void endTheMissionWonOrLost() {
    Simulation won = play(MissionKit.level().build(), atStart(MissionKit.end(true)));
    List<SimEvent> events = coast(won, 1);
    assertTrue(won.view().mission().won());
    assertEquals(List.of(new SimEvent.MatchOver(0, 0)), only(events, SimEvent.MatchOver.class));
    Simulation lost = play(MissionKit.level().build(), atStart(MissionKit.end(false)));
    coast(lost, 1);
    assertTrue(lost.view().mission().over());
    assertFalse(lost.view().mission().won());
    assertEquals(-1, lost.view().match().winner());
  }

  @Test
  @Krav("FX_R10.05")
  void namedCountersFlagsAndTimersStartAtNothingAndAreShownByName() {
    MissionStatus status =
        play(
                MissionKit.level().build(),
                mission().counters("a", "b").flags("f").timers("t").build())
            .view()
            .mission();
    assertEquals(List.of(0, 0), status.counters());
    assertEquals(List.of(false), status.flags());
    assertEquals(List.of(-1.0), status.timers());
  }

  @Test
  @Krav("FX_R10.04")
  void theActionsOfAnEventAreDoneInOrderAndStopWhenOneEndsTheMission() {
    MissionDef mission =
        mission()
            .counters("n")
            .event(
                on(
                    "go",
                    MissionKit.start(),
                    counter("n", "set", 1),
                    counter("n", "add", 1),
                    MissionKit.end(true),
                    counter("n", "add", 10)))
            .build();
    Simulation sim = play(MissionKit.level().build(), mission);
    coast(sim, 5);
    assertEquals(List.of(2), sim.view().mission().counters());
    run(sim, 5, UP);
    assertEquals(List.of(2), sim.view().mission().counters());
  }
}
