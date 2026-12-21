package net.force2dev.fysix2.sim;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.RuleSet;
import net.force2dev.fysix2.sim.api.Command;
import net.force2dev.fysix2.sim.api.MatchSetup;
import net.force2dev.fysix2.sim.api.MatchStatus;
import net.force2dev.fysix2.sim.api.Pilot;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.ShipStatus;
import net.force2dev.fysix2.sim.api.SimEvent;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.sim.api.Simulations;
import net.force2dev.fysix2.sim.api.TickInput;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/** Coming back after being destroyed, lives, and the end of a duel (W3). */
class RespawnTest {

  private static final PlayerInput FIRE =
      new PlayerInput(0f, 0f, PlayerInput.BUTTON_FIRE, Float.NaN);
  private static final PlayerInput IDLE = PlayerInput.NONE;

  /**
   * A shooter at its start point, a target 300 e to its right, a third ship's start point, and a
   * fourth start point that nobody starts at.
   */
  private static LevelDef range() {
    return TestWorlds.level(100_000, 100_000)
        .spawn(10_000, 10_000, 0)
        .spawn(10_300, 10_000, 180)
        .spawn(10_300, 12_000, 180)
        .spawn(10_300, 14_000, 180)
        .build();
  }

  private static MatchSetup setup(LevelDef level, RuleSet rules, int... lives) {
    List<Pilot> pilots = new ArrayList<>();
    for (int i = 0; i < lives.length; i++) {
      pilots.add(new Pilot(TestWorlds.fighter(), i, lives[i]));
    }
    return new MatchSetup(
        level, TestWorlds.tuning(), rules, List.of(TestWorlds.cannon()), pilots, 0L);
  }

  private static <T extends SimEvent> List<T> only(List<SimEvent> events, Class<T> type) {
    List<T> found = new ArrayList<>();
    for (SimEvent event : events) {
      if (type.isInstance(event)) {
        found.add(type.cast(event));
      }
    }
    return found;
  }

  /** Steps with the given inputs until an event of a type comes, at most a minute. */
  private static List<SimEvent> until(
      Simulation sim, Class<? extends SimEvent> type, List<PlayerInput> inputs) {
    List<SimEvent> events = new ArrayList<>();
    for (int t = 0; t < 120 * 60 && events.stream().noneMatch(type::isInstance); t++) {
      events.addAll(TestWorlds.runAll(sim, 1, inputs));
    }
    return events;
  }

  @Test
  @Krav({"FX_R02.10", "FX_R18.19"})
  void aDestroyedShipComesBackAfterTwoSecondsAtItsBaseAndIsProtectedUntilItFires() {
    Simulation sim = Simulations.create(setup(range(), TestWorlds.modern(), 3, 3, 3));
    List<SimEvent> events = until(sim, SimEvent.Destroyed.class, List.of(FIRE, IDLE, IDLE));
    SimEvent.Destroyed destroyed = only(events, SimEvent.Destroyed.class).get(0);
    assertEquals(1, destroyed.slot());
    assertEquals(2, sim.view().status(1).lives());
    events = until(sim, SimEvent.Respawned.class, List.of(IDLE, IDLE, IDLE));
    SimEvent.Respawned back = only(events, SimEvent.Respawned.class).get(0);
    assertEquals(240, back.tick() - destroyed.tick(), "two seconds later");
    assertEquals(1, back.spawn(), "at its own start point");
    assertEquals(10_300, sim.view().ship(1).x());
    ShipStatus status = sim.view().status(1);
    assertFalse(status.destroyed());
    assertEquals(100.0, status.hull());
    assertEquals(50.0, status.shield());
    assertEquals(2.0, status.invulnerable(), 1e-9);
    // Shots hit it for a second and a half and do nothing.
    List<SimEvent> protectedHits = TestWorlds.runAll(sim, 180, List.of(FIRE, IDLE, IDLE));
    assertTrue(only(protectedHits, SimEvent.Fired.class).size() > 5);
    assertEquals(List.of(), only(protectedHits, SimEvent.Damaged.class));
    // Firing itself ends the protection, and the next hit counts.
    TestWorlds.runAll(sim, 1, List.of(IDLE, FIRE, IDLE));
    assertEquals(0.0, sim.view().status(1).invulnerable());
    List<SimEvent> hurt = until(sim, SimEvent.Damaged.class, List.of(FIRE, IDLE, IDLE));
    assertEquals(1, only(hurt, SimEvent.Damaged.class).get(0).slot());
  }

  @Test
  @Krav("FX_R02.10")
  void theProtectionRunsOutAfterTwoSeconds() {
    Simulation sim = Simulations.create(setup(range(), TestWorlds.modern(), 3, 3, 3));
    until(sim, SimEvent.Destroyed.class, List.of(FIRE, IDLE, IDLE));
    until(sim, SimEvent.Respawned.class, List.of(IDLE, IDLE, IDLE));
    TestWorlds.runAll(sim, 240, List.of(IDLE, IDLE, IDLE));
    assertEquals(0.0, sim.view().status(1).invulnerable());
    List<SimEvent> hurt = until(sim, SimEvent.Damaged.class, List.of(FIRE, IDLE, IDLE));
    assertEquals(1, only(hurt, SimEvent.Damaged.class).size());
  }

  @Test
  @Krav("FX_R07.14")
  void aTakenStartPointGivesWayToTheNextFreeOneAndWithNoneFreeTheWayIsCleared() {
    Simulation sim = Simulations.create(setup(range(), TestWorlds.modern(), 3, 3, 3));
    until(sim, SimEvent.Destroyed.class, List.of(FIRE, IDLE, IDLE));
    // Once the target's explosion has passed (0041), a loose object lands on its start point.
    TestWorlds.runAll(sim, 60, List.of(IDLE, IDLE, IDLE));
    sim.step(
        new TickInput(
            sim.tick(),
            List.of(IDLE, IDLE, IDLE),
            List.of(new Command.SpawnFreeBody(10_300, 10_000, 0, 0, 10, 50))),
        e -> {});
    SimEvent.Respawned next =
        only(
                until(sim, SimEvent.Respawned.class, List.of(IDLE, IDLE, IDLE)),
                SimEvent.Respawned.class)
            .get(0);
    // The third ship stands on the next start point; the one after that is free.
    assertEquals(3, next.spawn(), "the next free start point");
    // Now every start point is taken: the third ship on its own, stones on the other three. The
    // shooter's gun has pushed it back off its own point, so a stone takes that too. The target
    // comes back at its own and the stone there is pushed aside.
    Simulation full = Simulations.create(setup(range(), TestWorlds.modern(), 3, 3, 3));
    until(full, SimEvent.Destroyed.class, List.of(FIRE, IDLE, IDLE));
    TestWorlds.runAll(full, 60, List.of(IDLE, IDLE, IDLE));
    full.step(
        new TickInput(
            full.tick(),
            List.of(IDLE, IDLE, IDLE),
            List.of(
                new Command.SpawnFreeBody(10_300, 10_000, 0, 0, 10, 50),
                new Command.SpawnFreeBody(10_300, 14_000, 0, 0, 10, 50),
                new Command.SpawnFreeBody(10_000, 10_000, 0, 0, 10, 50))),
        e -> {});
    SimEvent.Respawned own =
        only(
                until(full, SimEvent.Respawned.class, List.of(IDLE, IDLE, IDLE)),
                SimEvent.Respawned.class)
            .get(0);
    assertEquals(1, own.spawn());
    double gap =
        Math.hypot(full.view().freeBody(0).x() - 10_300, full.view().freeBody(0).y() - 10_000);
    assertTrue(gap >= 6 + 10, "the stone was pushed clear: " + gap);
  }

  @Test
  @Krav({"FX_R09.04", "FX_R09.01.01"})
  void livesCanDifferAsAHandicapAndTheLastOneInTheMatchWins() {
    // The target has one life, the shooter three: one kill ends the duel.
    LevelDef two =
        TestWorlds.level(100_000, 100_000)
            .spawn(10_000, 10_000, 0)
            .spawn(10_300, 10_000, 180)
            .build();
    Simulation sim = Simulations.create(setup(two, TestWorlds.modern(), 3, 1));
    assertEquals(new MatchStatus(false, -1, -1), sim.view().match());
    List<SimEvent> events = until(sim, SimEvent.MatchOver.class, List.of(FIRE, IDLE));
    assertEquals(1, only(events, SimEvent.Destroyed.class).size());
    SimEvent.MatchOver over = only(events, SimEvent.MatchOver.class).get(0);
    assertEquals(0, over.winner());
    assertEquals(over.tick(), only(events, SimEvent.Destroyed.class).get(0).tick());
    assertEquals(new MatchStatus(true, 0, -1), sim.view().match());
    assertEquals(0, sim.view().status(1).lives());
    // It does not come back, and the match ends only once.
    List<SimEvent> after = TestWorlds.runAll(sim, 600, List.of(IDLE, IDLE));
    assertEquals(List.of(), only(after, SimEvent.Respawned.class));
    assertEquals(List.of(), only(after, SimEvent.MatchOver.class));
    // With two lives the target comes back once and is out the second time.
    Simulation twice = Simulations.create(setup(two, TestWorlds.modern(), 3, 2));
    List<SimEvent> all = until(twice, SimEvent.MatchOver.class, List.of(FIRE, IDLE));
    assertEquals(2, only(all, SimEvent.Destroyed.class).size());
    assertEquals(1, only(all, SimEvent.Respawned.class).size());
    assertEquals(0, only(all, SimEvent.MatchOver.class).get(0).winner());
  }

  @Test
  @Krav({"FX_R09.01.01", "FX_R09.10", "FX_R09.03"})
  void whenTheTimeIsUpTheTeamWithTheMostLivesWinsAndEqualLivesAreADraw() {
    RuleSet m = TestWorlds.modern();
    RuleSet timed =
        new RuleSet(
            m.formatVersion(),
            "timed",
            "Timed",
            List.of(),
            3,
            5,
            true,
            1,
            1,
            true,
            false,
            true,
            true,
            true,
            true,
            1,
            true,
            false);
    LevelDef far =
        TestWorlds.level(100_000, 100_000)
            .spawn(10_000, 10_000, 0)
            .spawn(50_000, 50_000, 180)
            .build();
    Simulation quiet = Simulations.create(setup(far, timed, 3, 3));
    assertEquals(5.0, quiet.view().match().secondsLeft(), 1e-9);
    List<SimEvent> events = until(quiet, SimEvent.MatchOver.class, List.of(IDLE, IDLE));
    SimEvent.MatchOver over = only(events, SimEvent.MatchOver.class).get(0);
    assertEquals(599, over.tick(), "after five seconds of steps");
    assertEquals(-1, over.winner(), "as many lives each: a draw");
    assertEquals(0.0, quiet.view().match().secondsLeft());
    // Lose a life before the time is up and the other side wins.
    LevelDef near =
        TestWorlds.level(100_000, 100_000)
            .spawn(10_000, 10_000, 0)
            .spawn(10_300, 10_000, 180)
            .build();
    Simulation shot = Simulations.create(setup(near, timed, 3, 3));
    List<SimEvent> fight = until(shot, SimEvent.MatchOver.class, List.of(FIRE, IDLE));
    assertTrue(only(fight, SimEvent.Destroyed.class).size() >= 1);
    assertEquals(0, only(fight, SimEvent.MatchOver.class).get(0).winner());
  }

  @Test
  @Krav("FX_R09.01.01")
  void twoShipsLostInTheSameStepWithTheirLastLivesAreADraw() {
    LevelDef level =
        TestWorlds.level(100_000, 100_000)
            .spawn(10_000, 10_000, 0)
            .spawn(14_000, 10_000, 180)
            .build();
    Simulation sim = Simulations.create(setup(level, TestWorlds.classic(), 1, 1));
    List<SimEvent> events =
        until(sim, SimEvent.MatchOver.class, List.of(TestWorlds.thrust(), TestWorlds.thrust()));
    assertEquals(2, only(events, SimEvent.Destroyed.class).size());
    assertEquals(-1, only(events, SimEvent.MatchOver.class).get(0).winner());
  }

  @Test
  @Krav("FX_R09.01.01")
  void theFlightLabNeverEnds() {
    Simulation lab = Simulations.create(range(), TestWorlds.tuning(), 1);
    TestWorlds.runAll(lab, 600, List.of(TestWorlds.thrust()));
    assertEquals(new MatchStatus(false, -1, -1), lab.view().match());
  }

  @Test
  @Krav("FX_R09.01.01")
  void withThreePlayersTheDuelGoesOnUntilOnlyOneIsLeft() {
    // In a row: the shooter, then two who keep still, one life each.
    LevelDef row =
        TestWorlds.level(100_000, 100_000)
            .spawn(10_000, 10_000, 0)
            .spawn(10_300, 10_000, 180)
            .spawn(10_600, 10_000, 180)
            .build();
    Simulation sim = Simulations.create(setup(row, TestWorlds.modern(), 3, 1, 1));
    List<SimEvent> events = new ArrayList<>();
    while (only(events, SimEvent.Destroyed.class).isEmpty()) {
      events.addAll(TestWorlds.runAll(sim, 1, List.of(FIRE, IDLE, IDLE)));
    }
    assertEquals(1, only(events, SimEvent.Destroyed.class).get(0).slot());
    assertFalse(sim.view().match().over(), "two are still in the match");
    events.addAll(until(sim, SimEvent.MatchOver.class, List.of(FIRE, IDLE, IDLE)));
    assertEquals(0, only(events, SimEvent.MatchOver.class).get(0).winner());
    assertEquals(2, only(events, SimEvent.Destroyed.class).get(1).slot());
  }

  @Test
  @Krav({"FX_R02.09", "FX_R02.10"})
  void aProtectedShipDoesNotLandOnADeadlyWallAndIsDestroyedWhenItsProtectionEnds() {
    // A deadly floor 30 e below the start point and a strong pull down: the ship falls onto the
    // floor before its protection is over, and must not settle there for good.
    LevelDef level =
        TestWorlds.level(100_000, 100_000)
            .wall("floor", 9_000, 9_900, 11_000, 9_900, 11_000, 10_000, 9_000, 10_000)
            .uniformGravity(0, -100)
            .deadlyWalls()
            .spawn(10_000, 10_030, 90)
            .spawn(20_000, 50_000, 90)
            .build();
    Simulation sim = Simulations.create(setup(level, TestWorlds.modern(), 3, 3));
    List<SimEvent> events = new ArrayList<>();
    for (int t = 0; t < 120 * 8; t++) {
      events.addAll(TestWorlds.runAll(sim, 1, List.of(IDLE, TestWorlds.thrust())));
    }
    assertEquals(
        List.of(),
        only(events, SimEvent.Landed.class).stream().filter(l -> l.slot() == 0).toList(),
        "never landed on the deadly floor");
    long lost = only(events, SimEvent.Destroyed.class).stream().filter(d -> d.slot() == 0).count();
    assertTrue(lost >= 2, "destroyed again once its protection was over: " + lost);
  }

  @Test
  @Krav({"FX_R07.14", "FX_R04.19"})
  void aShipPushedOffAStartPointBesideAWallGoesWhereThereIsRoomNotIntoTheWall() {
    // Two start points 3 e apart, 10 and 7 e from a wall's face at x 1000, and a pull toward the
    // wall. The ships push apart at the start: the second against the wall, where it stays, the
    // first into a fire that burns it. When the first comes back, both points are taken, and the
    // second is pushed off the first's: straight away from it would be 3 e into the wall (flight
    // lab W6, H1).
    LevelDef level =
        TestWorlds.level(4000, 4000)
            .box("vägg", 1000, 1000, 1100, 3000)
            .uniformGravity(50, 0)
            .zone(
                "eld",
                0,
                1500,
                987,
                2500,
                new net.force2dev.fysix2.format.api.Point(0, 0),
                0,
                new net.force2dev.fysix2.format.api.Point(0, 0),
                500,
                false)
            .spawn(990, 2000, 90)
            .spawn(993, 2000, 90)
            .build();
    Simulation sim = Simulations.create(setup(level, TestWorlds.modern(), 3, 3));
    List<SimEvent> events = until(sim, SimEvent.Respawned.class, List.of(IDLE, IDLE));
    SimEvent.Respawned back = only(events, SimEvent.Respawned.class).get(0);
    assertEquals(0, back.slot());
    assertEquals(0, back.spawn(), "at its own start point, with none free");
    // Pushed aside into room, it lies clear of the ship that came back, which stays on its start
    // point. The old push, straight into the wall and led out again across the wall's face, left
    // the two overlapping, and their collision knocked the returning ship 8 e off its start point
    // toward the fire (requirements review W6 round 2, B2).
    double apart =
        StrictMath.hypot(
            sim.view().ship(1).x() - sim.view().ship(0).x(),
            sim.view().ship(1).y() - sim.view().ship(0).y());
    assertTrue(apart >= 2 * 6 - 1e-6, "the two ships lie " + apart + " e apart");
    assertEquals(990, sim.view().ship(0).x(), 0.5, "the ship that came back, on its start point");
    assertEquals(2000, sim.view().ship(0).y(), 0.5, "the ship that came back, on its start point");
    for (int t = 0; t < 120; t++) {
      double x = sim.view().ship(1).x();
      assertTrue(x <= 1000 - 6 + 1e-6, "the second ship touches the wall at x " + x);
      TestWorlds.runAll(sim, 1, List.of(IDLE, IDLE));
    }
  }
}
