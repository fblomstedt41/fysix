package net.force2dev.fysix2.sim;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.format.api.ContainerDef;
import net.force2dev.fysix2.format.api.FreeBodyDef;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.MissionDef;
import net.force2dev.fysix2.sim.api.Command;
import net.force2dev.fysix2.sim.api.FreeBodyState;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.SimEvent;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.sim.api.Simulations;
import net.force2dev.fysix2.sim.api.TickInput;
import net.force2dev.fysix2.sim.api.WorldView;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * Objects that are anchored, and objects that are put back where they started when they are lost
 * (FX_R07.13, FX_R07.15).
 */
class ResetTest {

  private static final PlayerInput FIRE =
      new PlayerInput(0f, 0f, PlayerInput.BUTTON_FIRE, Float.NaN);

  private static FreeBodyDef stone(
      String id, double x, double y, double vx, boolean anchored, boolean resets) {
    return new FreeBodyDef(id, x, y, vx, 0, 10, 50, 0, List.of(), anchored, resets);
  }

  private static Simulation lab(LevelDef level) {
    return Simulations.create(level, TestWorlds.tuning(), 1);
  }

  private static FreeBodyState find(WorldView view, String id) {
    for (int i = 0; i < view.freeBodyCount(); i++) {
      if (view.freeBody(i).id().equals(id)) {
        return view.freeBody(i);
      }
    }
    return null;
  }

  private static List<SimEvent> step(Simulation sim, Command... commands) {
    List<SimEvent> events = new ArrayList<>();
    sim.step(new TickInput(sim.tick(), List.of(PlayerInput.NONE), List.of(commands)), events::add);
    return events;
  }

  private static List<String> reset(List<SimEvent> events) {
    return events.stream()
        .filter(e -> e instanceof SimEvent.ObjectReset)
        .map(e -> ((SimEvent.ObjectReset) e).id())
        .toList();
  }

  @Test
  @Krav("FX_R07.15")
  void anAnchoredObjectIsNotPushedNorPulledAndOneNotAnchoredIs() {
    LevelDef level =
        TestWorlds.level(2000, 2000)
            .uniformGravity(0, -40)
            .free(stone("fast", 1000, 1000, 0, true, false))
            .free(stone("lös", 1000, 1400, 0, false, false))
            .free(new FreeBodyDef("lådan", 1400, 1000, 0, 0, 10, 50, 0, List.of(), false, false))
            .container(new ContainerDef("fat", 300, 1700, 10, 50, 1000, 1500, true, false))
            .spawn(300, 300, 0)
            .build();
    Simulation sim = lab(level);
    step(sim, new Command.Explode(1000, 1200, 4000, 800));
    TestWorlds.coast(sim, 120);
    FreeBodyState anchored = find(sim.view(), "fast");
    assertEquals(1000, anchored.x(), "the wave did not push it");
    assertEquals(1000, anchored.y(), "gravity did not pull it");
    assertEquals(0, anchored.velocityX());
    assertTrue(anchored.anchored());
    assertEquals(1700, find(sim.view(), "fat").y(), "an anchored container stays too");
    assertTrue(find(sim.view(), "fat").anchored());
    assertTrue(find(sim.view(), "lös").y() > 1400, "the wave pushed the loose one up");
    assertTrue(find(sim.view(), "lådan").y() < 1000, "gravity pulled the other down");
  }

  @Test
  @Krav("FX_R07.15")
  void aShipThatRunsIntoAnAnchoredObjectBouncesOffAndDoesNotPushIt() {
    for (boolean anchored : new boolean[] {true, false}) {
      LevelDef level =
          TestWorlds.level(4000, 4000)
              .free(stone("sten", 1100, 1000, 0, anchored, false))
              .container(new ContainerDef("fat", 1100, 2000, 10, 50, 1000, 1500, anchored, false))
              .spawn(1000, 1000, 0)
              .spawn(1000, 2000, 0)
              .build();
      Simulation sim =
          Simulations.create(
              TestWorlds.match(
                  level, TestWorlds.modern(), TestWorlds.fighter(), TestWorlds.fighter()));
      PlayerInput thrust = TestWorlds.thrust();
      for (int t = 0; t < 180; t++) {
        sim.step(new TickInput(sim.tick(), List.of(thrust, thrust), List.of()), event -> {});
      }
      FreeBodyState stone = find(sim.view(), "sten");
      FreeBodyState barrel = find(sim.view(), "fat");
      if (anchored) {
        assertEquals(1100, stone.x(), "the ship did not push the anchored stone");
        assertEquals(1100, barrel.x(), "nor the anchored container");
        assertTrue(sim.view().ship(0).velocityX() < 100, "the ship bounced off");
      } else {
        assertTrue(stone.x() > 1110, "a stone not anchored is pushed: " + stone.x());
        assertTrue(barrel.x() > 1110, "and a container: " + barrel.x());
      }
    }
  }

  @Test
  @Krav("FX_R07.15")
  void anAnchoredObjectStartsAtRestAndOutOfAMovingBodysPath() {
    LevelDef moving =
        TestWorlds.level(2000, 2000)
            .free(stone("fast", 1000, 1000, 30, true, false))
            .spawn(300, 300, 0)
            .build();
    List<String> problems = Simulations.check(moving, TestWorlds.tuning(), 1);
    assertEquals(1, problems.size(), problems.toString());
    assertTrue(problems.get(0).contains("freeBodies[fast].anchored"), problems.toString());
    LevelDef inThePath =
        TestWorlds.level(4000, 4000)
            .orbiting("moon", 20, 10, 200, 2000, 2000, 800, 8, 0)
            .free(stone("fast", 2000, 2800, 0, true, false))
            .free(stone("lös", 2000, 1200, 0, false, false))
            .spawn(300, 300, 0)
            .build();
    assertEquals(
        List.of("freeBodies[fast]: in the path of the body 'moon'"),
        Simulations.check(inThePath, TestWorlds.tuning(), 1));
  }

  @Test
  @Krav({"FX_R07.13", "FX_R07.15"})
  void anObjectThatResetsIsPutBackWhereItStartedWhenItIsDestroyed() {
    LevelDef level =
        TestWorlds.level(4000, 4000)
            .free(new FreeBodyDef("åter", 1300, 1000, 0, 0, 10, 50, 1, List.of(), false, true))
            .free(new FreeBodyDef("borta", 1300, 2000, 0, 0, 10, 50, 1, List.of(), false, false))
            .spawn(1000, 1000, 0)
            .spawn(1000, 2000, 0)
            .build();
    Simulation sim =
        Simulations.create(
            TestWorlds.match(
                level, TestWorlds.modern(), TestWorlds.fighter(), TestWorlds.fighter()));
    List<SimEvent> events = new ArrayList<>();
    long destroyedAt = -1;
    for (int t = 0; t < 240; t++) {
      List<SimEvent> now = new ArrayList<>();
      sim.step(
          new TickInput(
              sim.tick(),
              List.of(t < 20 ? FIRE : PlayerInput.NONE, t < 20 ? FIRE : PlayerInput.NONE),
              List.of()),
          now::add);
      for (SimEvent e : now) {
        if (e instanceof SimEvent.ObjectDestroyed d && d.id().equals("åter") && destroyedAt < 0) {
          destroyedAt = d.tick();
          assertEquals(List.of(), reset(now), "not back in the step it was lost");
        }
      }
      events.addAll(now);
    }
    assertTrue(destroyedAt >= 0, "it was shot to pieces");
    assertTrue(
        events.stream()
            .anyMatch(e -> e instanceof SimEvent.ObjectDestroyed d && d.id().equals("borta")),
        "so was the other");
    SimEvent.ObjectReset back =
        events.stream()
            .filter(e -> e instanceof SimEvent.ObjectReset)
            .map(e -> (SimEvent.ObjectReset) e)
            .findFirst()
            .orElseThrow();
    assertEquals("åter", back.id());
    assertEquals(destroyedAt + 1, back.tick(), "back the step after, its place being clear");
    FreeBodyState again = find(sim.view(), "åter");
    assertEquals(1300, again.x(), 1e-9, "where it started");
    assertEquals(1000, again.y(), 1e-9);
    assertEquals(0, again.velocityX());
    assertEquals(1, again.hull(), "whole");
    assertEquals(null, find(sim.view(), "borta"), "an object that does not reset stays gone");
  }

  @Test
  @Krav({"FX_R07.13", "FX_R07.15"})
  void aContainerThatResetsIsBackAfterItBlowsUp() {
    LevelDef level =
        TestWorlds.level(4000, 4000)
            .container(new ContainerDef("fat", 1200, 1000, 8, 20, 1000, 1500, false, true))
            .container(new ContainerDef("tunna", 1000, 1200, 8, 20, 1000, 1500, false, false))
            .spawn(3000, 3000, 0)
            .build();
    Simulation sim = lab(level);
    List<SimEvent> events = new ArrayList<>(step(sim, new Command.Explode(1000, 1000, 1000, 1000)));
    events.addAll(TestWorlds.coast(sim, 240));
    assertTrue(
        events.stream()
            .anyMatch(e -> e instanceof SimEvent.ObjectDestroyed d && d.id().equals("tunna")),
        "both blew up");
    assertFalse(reset(events).isEmpty(), "the one that resets came back");
    assertTrue(reset(events).stream().allMatch("fat"::equals), reset(events).toString());
    assertEquals(1200, find(sim.view(), "fat").x(), 1e-9);
    assertEquals(FreeBodyState.Kind.CONTAINER, find(sim.view(), "fat").kind());
    assertEquals(null, find(sim.view(), "tunna"));
  }

  @Test
  @Krav({"FX_R07.13", "FX_R07.15"})
  void anObjectGoneBeyondASoftEdgeIsPutBackWhenItsPlaceIsClear() {
    LevelDef level =
        TestWorlds.level(2000, 2000)
            .edge(LevelDef.EDGE_SOFT)
            .free(stone("åter", 200, 1000, -600, false, true))
            .free(stone("ute", 200, 1500, -600, false, false))
            .spawn(1000, 300, 0)
            .build();
    Simulation sim = lab(level);
    List<SimEvent> events = new ArrayList<>(TestWorlds.coast(sim, 6));
    // A stone of the sandbox drops onto the place, which is then taken.
    events.addAll(step(sim, new Command.SpawnFreeBody(200, 1000, 0, 0, 10, 50)));
    events.addAll(TestWorlds.coast(sim, 120));
    assertEquals(List.of(), reset(events), "its place is taken");
    assertEquals(null, find(sim.view(), "åter"), "out of the world while it waits");
    assertTrue(find(sim.view(), "ute").x() < 0, "the other is beyond the edge, and stays a stone");
    // A wave pushes the sandbox's stone off the place.
    events.addAll(step(sim, new Command.Explode(260, 1000, 3000, 400)));
    events.addAll(TestWorlds.coast(sim, 120));
    assertEquals(List.of("åter"), reset(events));
    FreeBodyState again = find(sim.view(), "åter");
    assertEquals(200, again.x(), 1e-9, "back where it started");
    assertEquals(0, again.velocityX(), "at rest");
  }

  /**
   * A level whose stone has its place in the way of a body in orbit, and leaves it at a speed. The
   * body in orbit is the level's body 0, or, with a still body far off listed before it, body 1.
   */
  private static LevelDef inTheWayOfABody(double stoneSpeed, int body) {
    TestWorlds.Builder level = TestWorlds.level(4000, 4000).edge(LevelDef.EDGE_SOFT);
    if (body == 1) {
      level.body("fjärran", 3500, 500, 50, 1, 100);
    }
    return level
        .orbiting("klot", 100, 1, 150, 700, 2000, 500, 120, 145)
        .free(stone("åter", 200, 2000, stoneSpeed, false, true))
        .spawn(3000, 3000, 0)
        .build();
  }

  private static double bodyFromThePlace(Simulation sim, int body) {
    return Math.hypot(sim.view().body(body).x() - 200, sim.view().body(body).y() - 2000);
  }

  /** The stone is lost while the body in orbit lies over its place, and is put back after. */
  private static void lostWithTheBodyOverItsPlace(int body) {
    // The stone's place lies in the way of a body in orbit, as a mission may have it (flyglabb
    // W7, B2). When is the body's middle on the place?
    Simulation probe = lab(inTheWayOfABody(-600, body));
    int over = 0;
    double nearest = Double.MAX_VALUE;
    for (int t = 1; t <= 120 * 125; t++) {
      TestWorlds.coast(probe, 1);
      if (bodyFromThePlace(probe, body) < nearest) {
        nearest = bodyFromThePlace(probe, body);
        over = t;
      }
    }
    assertTrue(nearest < 5, "the body passes over the place: " + nearest);
    // The stone drifts off over the soft edge, 200 e away, and is lost just then.
    Simulation sim = lab(inTheWayOfABody(-200 / (over / 120.0), body));
    int lostAt = -1;
    int backAt = -1;
    for (int t = 1; t <= over + 120 * 30 && backAt < 0; t++) {
      List<SimEvent> events = TestWorlds.coast(sim, 1);
      if (lostAt < 0 && find(sim.view(), "åter") == null) {
        lostAt = t;
        assertTrue(bodyFromThePlace(sim, body) < 100, "lost with the body over its place");
      }
      if (!reset(events).isEmpty()) {
        backAt = t;
      }
    }
    assertTrue(lostAt > 0, "the stone was lost");
    assertTrue(backAt > lostAt, "and put back");
    // The body's radius is 100 and the stone's 10: they do not touch.
    assertTrue(
        bodyFromThePlace(sim, body) >= 100 + 10,
        "when the body had left its place: "
            + bodyFromThePlace(sim, body)
            + " e at step "
            + backAt);
    FreeBodyState again = find(sim.view(), "åter");
    assertEquals(200, again.x(), 1e-9, "back where it started");
  }

  @Test
  @Krav({"FX_R07.13", "FX_R07.15"})
  void anObjectIsNotPutBackWhileABodyLiesOverItsPlace() {
    lostWithTheBodyOverItsPlace(0);
  }

  @Test
  @Krav({"FX_R07.13", "FX_R07.15"})
  void anObjectIsNotPutBackWhileABodyThatIsNotTheLevelsFirstLiesOverItsPlace() {
    lostWithTheBodyOverItsPlace(1);
  }

  @Test
  @Krav({"FX_R07.13", "FX_R07.15"})
  void anObjectIsNotPutBackInTheStepThatBringsABodyOverItsPlace() {
    // The body comes toward the place. Which step is the first to leave it touching the place's
    // stone: nearer than its radius of 100 and the stone's 10?
    Simulation probe = lab(inTheWayOfABody(-600, 0));
    int comes = 0;
    for (int t = 1; comes == 0 && t <= 120 * 60; t++) {
      TestWorlds.coast(probe, 1);
      if (bodyFromThePlace(probe, 0) < 100 + 10) {
        comes = t;
      }
    }
    assertTrue(comes > 2, "the body comes over the place: step " + comes);
    // The stone drifts off over the soft edge, 200 e away, and is lost in the step before that
    // one. The place is asked for in the next step, which starts with the body clear of it and
    // ends with the body on it.
    Simulation sim = lab(inTheWayOfABody(-200 / ((comes - 1.5) / 120.0), 0));
    TestWorlds.coast(sim, comes - 2);
    assertTrue(find(sim.view(), "åter") != null, "the stone is still in the field");
    TestWorlds.coast(sim, 1);
    assertEquals(null, find(sim.view(), "åter"), "lost in the step before the body comes");
    assertTrue(bodyFromThePlace(sim, 0) >= 100 + 10, "the body is clear of the place as yet");
    List<SimEvent> bringsItOver = TestWorlds.coast(sim, 1);
    assertTrue(bodyFromThePlace(sim, 0) < 100 + 10, "and after the step it is not");
    assertEquals(List.of(), reset(bringsItOver), "not put back under the body that comes");
    // It waits while the body passes, and comes back when the body has left.
    int backAt = -1;
    for (int t = comes + 1; t <= comes + 120 * 30 && backAt < 0; t++) {
      if (!reset(TestWorlds.coast(sim, 1)).isEmpty()) {
        backAt = t;
      }
    }
    assertTrue(backAt > comes, "put back in the end");
    assertTrue(
        bodyFromThePlace(sim, 0) >= 100 + 10,
        "when the body had left its place: " + bodyFromThePlace(sim, 0) + " e at step " + backAt);
  }

  @Test
  @Krav({"FX_R10.04.37", "FX_R07.13"})
  void anObjectPutBackCanBeLostAgainAndTheMissionSeesItEachTime() {
    LevelDef level =
        MissionKit.level()
            .edge(LevelDef.EDGE_SOFT)
            .free(stone("sten", 60, 1000, 0, false, true))
            .build();
    MissionDef mission =
        MissionKit.mission()
            .counters("n")
            .event(
                MissionKit.on(
                    "push",
                    MissionKit.every(2),
                    List.of(),
                    true,
                    0,
                    MissionKit.explode(false, 140, 1000, 6000, 300)))
            .event(
                MissionKit.on(
                    "lost",
                    MissionKit.lost("sten"),
                    List.of(),
                    true,
                    0,
                    MissionKit.counter("n", "add", 1)))
            .build();
    Simulation sim = MissionKit.play(level, mission);
    List<SimEvent> events = MissionKit.coast(sim, 720);
    assertTrue(reset(events).size() >= 2, "put back each time: " + reset(events));
    assertEquals(reset(events).size(), sim.view().mission().counters().get(0), "lost each time");
    assertNotEquals(0, sim.view().mission().counters().get(0));
    assertFalse(sim.view().mission().over());
  }
}
