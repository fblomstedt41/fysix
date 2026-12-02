package net.force2dev.fysix2.sim;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.format.api.LevelDef;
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
 * Explosive containers and mines (FX_R07.03.14, FX_R06.04.06, FX_R05.10): set off by damage, by a
 * strong enough shockwave, and a mine by a ship that comes near; and each other, in a chain.
 */
class ExplosiveTest {

  /** The shipped tuning: a blast reaches half its strength, a front of 300 sets one off. */
  private static final double REACH_PER_IMPULSE = 0.5;

  private static final double WAVE_TRIGGER = 300;

  private static final PlayerInput FIRE =
      new PlayerInput(0f, 0f, PlayerInput.BUTTON_FIRE, Float.NaN);

  private static Simulation lab(LevelDef level) {
    return Simulations.create(level, TestWorlds.tuning(), 1);
  }

  private static List<SimEvent> step(Simulation sim, PlayerInput input, Command... commands) {
    List<SimEvent> events = new ArrayList<>();
    sim.step(new TickInput(sim.tick(), List.of(input), List.of(commands)), events::add);
    return events;
  }

  private static int find(WorldView view, String id) {
    for (int i = 0; i < view.freeBodyCount(); i++) {
      if (view.freeBody(i).id().equals(id)) {
        return i;
      }
    }
    return -1;
  }

  private static List<SimEvent.ObjectDestroyed> destroyed(List<SimEvent> events) {
    return events.stream()
        .filter(e -> e instanceof SimEvent.ObjectDestroyed)
        .map(e -> (SimEvent.ObjectDestroyed) e)
        .toList();
  }

  @Test
  @Krav({"FX_R07.03.14", "FX_R05.10"})
  void aContainerBlowsUpWithAWaveOfItsStrengthOnceDamageHasUsedUpItsHull() {
    // Two cannon hits of 14.5 each: the first leaves 5.5 of a hull of 20, the second sets it off.
    LevelDef level =
        TestWorlds.level(4000, 4000)
            .container("fat", 1300, 1000, 8, 20, 20, 1500)
            .spawn(1000, 1000, 0)
            .spawn(3000, 3000, 0)
            .build();
    Simulation sim =
        Simulations.create(
            TestWorlds.match(
                level, TestWorlds.modern(), TestWorlds.fighter(), TestWorlds.fighter()));
    List<SimEvent> events = new ArrayList<>();
    double lowest = 20;
    for (int t = 0; t < 120 && destroyed(events).isEmpty(); t++) {
      sim.step(
          new TickInput(
              sim.tick(), List.of(t < 30 ? FIRE : PlayerInput.NONE, PlayerInput.NONE), List.of()),
          events::add);
      int at = find(sim.view(), "fat");
      if (at >= 0) {
        lowest = sim.view().freeBody(at).hull();
        assertEquals(FreeBodyState.Kind.CONTAINER, sim.view().freeBody(at).kind());
      }
    }
    assertEquals(20 - 14.5, lowest, 0.05, "the first hit left it standing");
    SimEvent.ObjectDestroyed gone = destroyed(events).get(0);
    assertEquals("fat", gone.id());
    assertEquals(0, gone.by(), "booked on the player who shot it");
    SimEvent.Exploded blast =
        events.stream()
            .filter(e -> e instanceof SimEvent.Exploded x && x.tick() == gone.tick())
            .map(e -> (SimEvent.Exploded) e)
            .findFirst()
            .orElseThrow();
    assertEquals(1500.0, blast.impulse());
    assertEquals(1500 * REACH_PER_IMPULSE, blast.reach());
    assertEquals(gone.x(), blast.x());
    assertEquals(-1, find(sim.view(), "fat"));
  }

  @Test
  @Krav({"FX_R07.03.14", "FX_R05.10"})
  void aStrongEnoughShockwaveSetsOffAContainerAndAWeakerOneOnlyPushesIt() {
    for (double reach : new double[] {1000, 250}) {
      Simulation sim =
          lab(
              TestWorlds.level(4000, 4000)
                  .container("fat", 1200, 1000, 8, 20, 1000, 1500)
                  .spawn(3000, 3000, 0)
                  .build());
      // The front reaches the container 200 e out with 1,000 × (1 − 200 / reach) of its push.
      List<SimEvent> events =
          new ArrayList<>(
              step(sim, PlayerInput.NONE, new Command.Explode(1000, 1000, 1000, reach)));
      events.addAll(TestWorlds.coast(sim, 60));
      double at = 1000 * (1 - 200 / reach);
      if (at >= WAVE_TRIGGER) {
        assertEquals(List.of("fat"), destroyed(events).stream().map(e -> e.id()).toList());
        assertEquals(2, events.stream().filter(e -> e instanceof SimEvent.Exploded).count());
      } else {
        assertTrue(destroyed(events).isEmpty(), "a front of " + at + " does not set it off");
        FreeBodyState fat = sim.view().freeBody(find(sim.view(), "fat"));
        assertEquals(at / 20, fat.velocityX(), 1e-9, "pushed by its share over its mass");
        assertEquals(1000.0, fat.hull(), "the lab hurts nothing");
      }
    }
  }

  @Test
  @Krav({"FX_R05.10", "FX_R07.03.14", "FX_R06.04.06"})
  void containersAndMinesSetEachOtherOffOneAfterTheOtherInAChain() {
    // A, B, C a mine, D: each in the next one's blast; E beyond D's.
    Simulation sim =
        lab(
            TestWorlds.level(8000, 4000)
                .container("a", 1000, 2000, 8, 20, 50, 1500)
                .container("b", 1500, 2000, 8, 20, 50, 1500)
                .mine("c", 1900, 2000, true, -1, 20, 800)
                .container("d", 2100, 2000, 8, 20, 50, 1500)
                .container("e", 6000, 2000, 8, 20, 50, 1500)
                .spawn(4000, 3500, 0)
                .build());
    List<SimEvent> events =
        new ArrayList<>(step(sim, PlayerInput.NONE, new Command.Explode(950, 2000, 1000, 500)));
    events.addAll(TestWorlds.coast(sim, 240));
    List<SimEvent.ObjectDestroyed> chain = destroyed(events);
    assertEquals(List.of("a", "b", "c", "d"), chain.stream().map(e -> e.id()).toList());
    for (int k = 1; k < chain.size(); k++) {
      assertTrue(chain.get(k).tick() > chain.get(k - 1).tick(), "one after the other");
    }
    // The front travels at 800 e/s: from a to b, 500 e, is about 75 steps.
    long ab = chain.get(1).tick() - chain.get(0).tick();
    assertTrue(ab >= 70 && ab <= 80, "a to b in " + ab + " steps");
    assertTrue(find(sim.view(), "e") >= 0, "the last is out of reach");
    assertEquals(5, events.stream().filter(e -> e instanceof SimEvent.Exploded).count());
  }

  @Test
  @Krav("FX_R06.04.06")
  void aMineFallsInGravityAndAnAnchoredOneStaysWhereItIsLaidWhateverPushesIt() {
    Simulation sim =
        lab(
            TestWorlds.level(4000, 4000)
                .uniformGravity(0, -50)
                .mine("fri", 1000, 2000, false, -1, 20, 800)
                .mine("ankrad", 2000, 2000, true, -1, 20, 800)
                .spawn(3500, 3500, 0)
                .build());
    TestWorlds.coast(sim, 120);
    FreeBodyState free = sim.view().freeBody(find(sim.view(), "fri"));
    FreeBodyState anchored = sim.view().freeBody(find(sim.view(), "ankrad"));
    assertEquals(-50, free.velocityY(), 1e-9, "one second of falling");
    assertTrue(free.y() < 2000 - 24, "fell " + (2000 - free.y()));
    assertEquals(2000.0, anchored.y());
    assertEquals(0.0, anchored.velocityY());
    assertTrue(anchored.anchored());
    assertEquals(FreeBodyState.Kind.MINE, anchored.kind());
    assertEquals(5.0, anchored.radius(), "the mine's size of the tuning values");
    // A weak wave pushes the free mine but not the anchored one.
    step(sim, PlayerInput.NONE, new Command.Explode(1500, 1950, 200, 2000));
    TestWorlds.coast(sim, 120);
    assertEquals(2000.0, sim.view().freeBody(find(sim.view(), "ankrad")).x());
    assertTrue(sim.view().freeBody(find(sim.view(), "fri")).x() < 1000, "pushed away");
  }

  @Test
  @Krav("FX_R06.04.06")
  void aMineGoesOffWhenAShipComesWithinItsTriggerUnlessTheShipIsOfItsTeam() {
    // A ship flies past at 30 e from each mine's centre; the trigger is 50, the contact 11.
    for (int team : new int[] {-1, 1, 0}) {
      Simulation sim =
          lab(
              TestWorlds.level(4000, 4000)
                  .mine("mina", 1500, 1030, true, team, 50, 800)
                  .spawn(1000, 1000, 0)
                  .build());
      List<SimEvent> events = new ArrayList<>();
      double before = Double.NaN;
      for (int t = 0; t < 480 && destroyed(events).isEmpty(); t++) {
        before = Math.hypot(sim.view().ship(0).x() - 1500, sim.view().ship(0).y() - 1030);
        events.addAll(step(sim, TestWorlds.thrust()));
      }
      if (team == 0) {
        assertTrue(destroyed(events).isEmpty(), "the lab's ship is of team 0, and passes");
        assertTrue(sim.view().ship(0).x() > 1600, "it went by");
        continue;
      }
      SimEvent.ObjectDestroyed gone = destroyed(events).get(0);
      assertEquals("mina", gone.id());
      assertEquals(-1, gone.by(), "a mine of the level is no one's");
      double after = Math.hypot(sim.view().ship(0).x() - 1500, sim.view().ship(0).y() - 1030);
      assertTrue(
          after <= 50 && before > 50, "set off on coming within 50: " + before + ", " + after);
      SimEvent.Exploded blast =
          events.stream()
              .filter(e -> e instanceof SimEvent.Exploded)
              .map(e -> (SimEvent.Exploded) e)
              .findFirst()
              .orElseThrow();
      assertEquals(800.0, blast.impulse());
      assertEquals(400.0, blast.reach());
    }
  }

  @Test
  @Krav({"FX_R06.04.06", "FX_R05.10"})
  void aShotSetsOffAMineThatTheShipItselfWouldPass() {
    LevelDef level =
        TestWorlds.level(4000, 4000)
            .mine("mina", 1400, 1000, true, 0, 50, 800)
            .spawn(1000, 1000, 0)
            .spawn(3000, 3000, 0)
            .build();
    Simulation sim =
        Simulations.create(
            TestWorlds.match(
                level, TestWorlds.modern(), TestWorlds.fighter(), TestWorlds.fighter()));
    List<SimEvent> events = TestWorlds.runAll(sim, 120, List.of(FIRE, PlayerInput.NONE));
    assertEquals(List.of("mina"), destroyed(events).stream().map(e -> e.id()).toList());
    assertEquals(0, destroyed(events).get(0).by());
    assertFalse(sim.view().status(0).destroyed(), "far from its own blast");
  }

  @Test
  @Krav("FX_R06.04.06")
  void anAnchoredMineMayNotStandInTheWayOfAMoonNorHaveATriggerAShipCannotReach() {
    for (boolean anchored : new boolean[] {true, false}) {
      LevelDef level =
          TestWorlds.level(4000, 3000)
              .orbiting("måne", 50, 10, 200, 2000, 1500, 400, 30, 0)
              .mine("mina", 2000, 1900, anchored, -1, 40, 800)
              .spawn(500, 500, 0)
              .build();
      List<String> problems = Simulations.check(level, TestWorlds.tuning(), 1);
      assertEquals(
          anchored,
          problems.stream().anyMatch(p -> p.startsWith("mines[mina]: in the path of the body")),
          problems.toString());
    }
    // The lab's ship has a radius of 6 and a mine 5: a trigger under 11 is touched first.
    LevelDef tight =
        TestWorlds.level(4000, 3000)
            .mine("mina", 2000, 1900, true, -1, 10, 800)
            .spawn(500, 500, 0)
            .build();
    assertTrue(
        Simulations.check(tight, TestWorlds.tuning(), 1).stream()
            .anyMatch(p -> p.startsWith("mines[mina].trigger: shorter than a ship's reach")));
  }
}
