package net.force2dev.fysix2.sim;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.format.api.FormatVersion;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.RuleSet;
import net.force2dev.fysix2.format.api.ShipDef;
import net.force2dev.fysix2.sim.api.MatchSetup;
import net.force2dev.fysix2.sim.api.Pilot;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.SimEvent;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.sim.api.Simulations;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/** The race: gates in order, the way they point, and a destroyed racer back at its last gate. */
class RaceTest {

  private static final List<PlayerInput> GAS = List.of(TestWorlds.thrust());

  private static MatchSetup race(LevelDef level) {
    return new MatchSetup(
        level,
        TestWorlds.tuning(),
        TestWorlds.modern(),
        List.of(TestWorlds.cannon()),
        List.of(new Pilot(TestWorlds.fighter(), 0, 3)),
        0L,
        MatchSetup.RACE);
  }

  private static List<SimEvent> run(Simulation sim, int ticks, List<PlayerInput> inputs) {
    List<SimEvent> events = new ArrayList<>();
    for (int t = 0; t < ticks && !sim.view().match().over(); t++) {
      events.addAll(TestWorlds.runAll(sim, 1, inputs));
    }
    return events;
  }

  private static List<SimEvent.GatePassed> gates(List<SimEvent> events) {
    return events.stream()
        .filter(SimEvent.GatePassed.class::isInstance)
        .map(SimEvent.GatePassed.class::cast)
        .toList();
  }

  @Test
  @Krav({"FX_R09.01.02", "FX_R09.05", "FX_R07.03.10"})
  void aRaceIsWonByPassingTheGatesInOrderTheWayTheyPoint() {
    // Gate 2 stands first on the way and gate 1 after it: gate 2 does not count on the way out.
    // Gate 3 points back toward the start, so the ship counts it only on the way back.
    Simulation sim =
        Simulations.create(
            race(
                TestWorlds.level(100_000, 100_000)
                    .spawn(10_000, 50_000, 0)
                    .gate("andra", 2, 10_500, 50_000, 0, 200)
                    .gate("första", 1, 11_000, 50_000, 0, 200)
                    .gate("tredje", 3, 10_700, 50_000, 180, 200)
                    .modes("race")
                    .build()));
    // Four seconds at full gas take the ship 1,600 e, past all three.
    List<SimEvent> out = run(sim, 120 * 4, GAS);
    assertEquals(List.of(1), gates(out).stream().map(SimEvent.GatePassed::gate).toList());
    assertEquals(2, sim.view().race(0).nextGate(), "gate 2 is next");
    // Turn round and fly back: gate 2 (pointing right) is crossed leftward and does not count;
    // the race cannot be finished this way, and the time runs.
    assertFalse(sim.view().race(0).finished());
    assertTrue(sim.view().race(0).seconds() > 0);
  }

  @Test
  @Krav("FX_R07.03.10")
  void aGateCountsOnlyWhenTheShipPassesWithinItsWidth() {
    // The ship flies along y = 50,000; the gate is 200 e wide, so it reaches 100 e either side.
    for (double off : new double[] {95, -95, 105, -105, 300}) {
      Simulation sim =
          Simulations.create(
              race(
                  TestWorlds.level(100_000, 100_000)
                      .spawn(10_000, 50_000, 0)
                      .gate("port", 1, 10_500, 50_000 + off, 0, 200)
                      .gate("mål", 2, 20_000, 50_000, 0, 200)
                      .modes("race")
                      .build()));
      List<SimEvent> out = run(sim, 120 * 3, GAS);
      boolean within = Math.abs(off) < 100;
      assertEquals(
          within ? List.of(1) : List.of(),
          gates(out).stream().map(SimEvent.GatePassed::gate).toList(),
          "passing " + off + " e from the gate's middle");
    }
  }

  @Test
  @Krav({"FX_R09.01.02", "FX_R09.05", "FX_R07.03.10"})
  void passingTheLastGateFinishesTheRaceAndTheFastestWins() {
    Simulation sim =
        Simulations.create(
            race(
                TestWorlds.level(100_000, 100_000)
                    .spawn(10_000, 50_000, 0)
                    .gate("ett", 1, 10_400, 50_000, 0, 200)
                    .gate("mål", 2, 10_800, 50_000, 0, 200)
                    .modes("race")
                    .build()));
    List<SimEvent> out = run(sim, 120 * 10, GAS);
    List<SimEvent.GatePassed> passed = gates(out);
    assertEquals(List.of(1, 2), passed.stream().map(SimEvent.GatePassed::gate).toList());
    assertTrue(passed.get(1).last(), "the last gate");
    assertTrue(sim.view().match().over(), "the only racer has finished");
    assertEquals(0, sim.view().match().winner());
    assertTrue(sim.view().race(0).finished());
    assertEquals(passed.get(1).seconds(), sim.view().race(0).seconds(), 1e-12, "its time stands");
  }

  @Test
  @Krav({"FX_R09.03", "FX_R09.01.02"})
  void whenARacesTimeRunsOutTheFastestFinisherWinsAndWithoutOneNobody() {
    RuleSet m = TestWorlds.modern();
    RuleSet timed =
        new RuleSet(
            m.formatVersion(),
            "timed",
            "Timed",
            List.of(),
            m.lives(),
            5,
            m.weapons(),
            m.damageFactor(),
            m.gravityFactor(),
            m.fuel(),
            m.deadlyWalls(),
            m.slingBonus(),
            m.softCap(),
            m.predictedPath(),
            m.autoZoom(),
            m.gameSpeed(),
            m.selfHit(),
            m.friendlyFire());
    LevelDef level =
        TestWorlds.level(100_000, 100_000)
            .spawn(10_000, 50_000, 0)
            .spawn(10_000, 60_000, 0)
            .gate("ett", 1, 10_400, 50_000, 0, 200)
            .gate("mål", 2, 10_800, 50_000, 0, 200)
            .modes("race")
            .build();
    for (boolean anyoneFlies : new boolean[] {true, false}) {
      Simulation sim =
          Simulations.create(
              new MatchSetup(
                  level,
                  TestWorlds.tuning(),
                  timed,
                  List.of(TestWorlds.cannon()),
                  List.of(
                      new Pilot(TestWorlds.fighter(), 0, 3), new Pilot(TestWorlds.fighter(), 1, 3)),
                  0L,
                  MatchSetup.RACE));
      PlayerInput first = anyoneFlies ? TestWorlds.thrust() : PlayerInput.NONE;
      List<SimEvent> out = run(sim, 120 * 4, List.of(first, PlayerInput.NONE));
      assertEquals(anyoneFlies, sim.view().race(0).finished(), "the first racer finished");
      assertFalse(sim.view().match().over(), "the other has not, and there is time left");
      out.addAll(run(sim, 120 * 2, List.of(PlayerInput.NONE, PlayerInput.NONE)));
      SimEvent.MatchOver over =
          out.stream()
              .filter(SimEvent.MatchOver.class::isInstance)
              .map(SimEvent.MatchOver.class::cast)
              .findFirst()
              .orElseThrow();
      assertEquals(120 * 5 - 1, over.tick(), "over when the five seconds are up");
      assertEquals(anyoneFlies ? 0 : -1, over.winner());
      assertEquals(0.0, sim.view().match().secondsLeft());
    }
  }

  @Test
  @Krav("FX_R09.01.02")
  void firstToTheFinishEndsTheRaceWhenOneShipHasPassedTheLastGate() {
    LevelDef level =
        TestWorlds.level(100_000, 100_000)
            .spawn(10_000, 50_000, 0)
            .spawn(10_000, 50_050, 0)
            .gate("ett", 1, 10_400, 50_000, 0, 200)
            .gate("mål", 2, 10_800, 50_000, 0, 200)
            .modes("race")
            .build();
    for (String mode : List.of(MatchSetup.RACE_FIRST, MatchSetup.RACE)) {
      Simulation sim =
          Simulations.create(
              new MatchSetup(
                  level,
                  TestWorlds.tuning(),
                  TestWorlds.modern(),
                  List.of(TestWorlds.cannon()),
                  List.of(
                      new Pilot(TestWorlds.fighter(), 0, 3), new Pilot(TestWorlds.fighter(), 1, 3)),
                  0L,
                  mode));
      List<SimEvent> out = run(sim, 120 * 4, List.of(TestWorlds.thrust(), PlayerInput.NONE));
      assertTrue(sim.view().race(0).finished(), mode);
      boolean first = MatchSetup.RACE_FIRST.equals(mode);
      assertEquals(first, sim.view().match().over(), mode + ": over when the first is past");
      if (first) {
        SimEvent.GatePassed last = gates(out).get(1);
        SimEvent.MatchOver over =
            (SimEvent.MatchOver)
                out.stream().filter(SimEvent.MatchOver.class::isInstance).findFirst().orElseThrow();
        assertEquals(last.tick(), over.tick(), "in the step it passed the last gate");
        assertEquals(0, over.winner());
        // Nothing counts after the end: the other ship flies through every gate in vain, and the
        // clock has stopped for it.
        double stopped = sim.view().race(1).seconds();
        List<SimEvent> after = new ArrayList<>();
        for (int t = 0; t < 120 * 6; t++) {
          after.addAll(TestWorlds.runAll(sim, 1, List.of(PlayerInput.NONE, TestWorlds.thrust())));
        }
        assertTrue(sim.view().ship(1).x() > 10_800, "past the last gate's line");
        assertEquals(List.of(), gates(after), "no gate after the end");
        assertFalse(sim.view().race(1).finished());
        assertEquals(stopped, sim.view().race(1).seconds(), "its time stood still");
      }
    }
    // A race of either kind is played on the levels made for races.
    assertEquals(MatchSetup.RACE, MatchSetup.levelMode(MatchSetup.RACE_FIRST));
    assertTrue(
        Simulations.check(
                new MatchSetup(
                    level,
                    TestWorlds.tuning(),
                    TestWorlds.modern(),
                    List.of(TestWorlds.cannon()),
                    List.of(new Pilot(TestWorlds.fighter(), 0, 3)),
                    0L,
                    MatchSetup.RACE_FIRST))
            .isEmpty());
  }

  @Test
  @Krav("FX_R09.05")
  void aRacerThatComesNoNearerItsNextGateForAWhileIsBroughtBackToTheLastGate() {
    // Past gate 1 the racer flies on, away from gate 2 behind it: lost, as one swept past a gate
    // by a wind would be. Unlimited fuel, so the dry rule plays no part.
    Simulation sim =
        Simulations.create(
            race(
                TestWorlds.level(100_000, 100_000)
                    .spawn(10_000, 50_000, 0)
                    .gate("ett", 1, 10_400, 50_000, 0, 200)
                    .gate("bakom", 2, 9_000, 52_000, 90, 200)
                    .modes("race")
                    .build()));
    List<SimEvent> out = new ArrayList<>();
    for (int t = 0; t < 120 * 2; t++) {
      out.addAll(TestWorlds.runAll(sim, 1, GAS));
    }
    assertEquals(List.of(1), gates(out).stream().map(SimEvent.GatePassed::gate).toList());
    double lost = TestWorlds.tuning().value("race.lostTime");
    long from = sim.tick();
    SimEvent.Respawned back = null;
    for (int t = 0; t < 120 * 30 && back == null; t++) {
      for (SimEvent e : TestWorlds.runAll(sim, 1, GAS)) {
        if (e instanceof SimEvent.Respawned r) {
          back = r;
        }
      }
    }
    assertTrue(back != null, "a racer flying away is not left lost");
    assertTrue(
        (back.tick() - from) / 120.0 <= lost + 1 && (back.tick() - from) / 120.0 >= lost - 1,
        "after about race.lostTime: " + (back.tick() - from) / 120.0);
    assertEquals(-1, back.spawn(), "at its last gate");
    assertEquals(10_400, back.x(), 50, "gate 1");
    assertEquals(
        5, sim.view().race(0).seconds() - sim.tick() / 120.0, 1e-9, "with the race's penalty");
  }

  @Test
  @Krav({"FX_R09.05", "FX_R07.05"})
  void whereTheEdgeWrapsFallingThroughItTowardTheGateCountsAsComingNearer() {
    // Gate 1 is near the top; the racer falls slowly through the bottom edge to reach it from
    // above: straight up it grows farther for some 14 s, across the edge it comes nearer.
    Simulation sim =
        Simulations.create(
            race(
                TestWorlds.level(4_000, 4_000)
                    .spawn(2_000, 1_000, 270)
                    .uniformGravity(0, -10)
                    .edge(LevelDef.EDGE_WRAP)
                    .gate("uppe", 1, 2_000, 3_700, 270, 400)
                    .modes("race")
                    .build()));
    List<SimEvent> out = run(sim, 120 * 20, List.of(PlayerInput.NONE));
    assertTrue(out.stream().noneMatch(SimEvent.Respawned.class::isInstance), "not taken back");
    assertEquals(List.of(1), gates(out).stream().map(SimEvent.GatePassed::gate).toList());
  }

  @Test
  @Krav("FX_R09.05")
  void aRacerSlowlyNearingAFarGateIsNotTakenBack() {
    // Two minutes at a gentle gas toward a gate 30,000 e off: always nearer, never brought back.
    Simulation sim =
        Simulations.create(
            race(
                TestWorlds.level(100_000, 100_000)
                    .spawn(10_000, 50_000, 0)
                    .gate("fjärran", 1, 40_000, 50_000, 0, 400)
                    .modes("race")
                    .build()));
    PlayerInput gentle = new PlayerInput(0f, 0.05f, 0, Float.NaN);
    List<SimEvent> out = run(sim, 120 * 120, List.of(gentle));
    assertTrue(out.stream().noneMatch(SimEvent.Respawned.class::isInstance), "never taken back");
    assertEquals(0, sim.view().race(0).seconds() - sim.tick() / 120.0, 1e-9, "and no penalty");
  }

  @Test
  @Krav({"FX_R09.05", "FX_R03.09"})
  void aDryRacerGlidingTowardItsNextGateFliesOnAndFinishes() {
    // Scarce fuel: 30 units, a unit a second at full gas. The tank runs dry long before gate 2,
    // but the racer glides on toward it, nearer every step, and is not taken back.
    Simulation sim =
        Simulations.create(
            race(
                TestWorlds.level(200_000, 100_000)
                    .spawn(10_000, 50_000, 0)
                    .gate("ett", 1, 10_400, 50_000, 0, 200)
                    .gate("bort", 2, 190_000, 50_000, 0, 200)
                    .fuel(LevelDef.FUEL_SCARCE)
                    .modes("race")
                    .build()));
    List<SimEvent> out = new ArrayList<>();
    for (int t = 0; t < 120 * 60 && sim.view().status(0).fuel() > 0; t++) {
      out.addAll(TestWorlds.runAll(sim, 1, GAS));
    }
    assertEquals(0, sim.view().status(0).fuel(), "dry, far past gate 1");
    // The speed cap holds it at 450 e/s; the 148,000 e left take it some 330 s.
    out.addAll(run(sim, 120 * 450, List.of(PlayerInput.NONE)));
    assertEquals(
        List.of(),
        out.stream().filter(SimEvent.Respawned.class::isInstance).toList(),
        "never taken back");
    assertEquals(
        List.of(1, 2),
        gates(out).stream().map(SimEvent.GatePassed::gate).toList(),
        "at " + sim.view().ship(0) + " after " + sim.tick() / 120.0 + " s");
    assertTrue(sim.view().race(0).finished(), "it glided to the finish");
  }

  @Test
  @Krav({"FX_R09.05", "FX_R03.09"})
  void aRacerLandedWithAnEmptyTankComesBackAtItsLastGateWithThePenaltyAndAFullTank() {
    // A fighter with a tank of 1, so a scarce 0.3: 0.3 s of full gas against a pull of 50 lifts it
    // some 27 e, through gate 1 above its start, and it settles back on the floor dry. The gate
    // is 20 e above the floor: room for a racer pushed aside there.
    ShipDef f = TestWorlds.fighter();
    ShipDef small =
        new ShipDef(
            FormatVersion.SHIP,
            "liten",
            f.shape(),
            f.radius(),
            f.mass(),
            f.engineForce(),
            f.turnRate(),
            f.hull(),
            f.shield(),
            f.shieldDelay(),
            f.shieldRate(),
            f.energy(),
            f.energyRate(),
            1,
            f.fuelMass(),
            f.weapons(),
            f.equipment(),
            f.magazines());
    LevelDef level =
        TestWorlds.level(20_000, 20_000)
            .uniformGravity(0, -50)
            .box("golv", 0, 0, 20_000, 1000)
            .spawn(10_000, 1010, 90)
            .gate("ett", 1, 10_000, 1020, 90, 200)
            .gate("högt", 2, 10_000, 15_000, 90, 200)
            .fuel(LevelDef.FUEL_SCARCE)
            .modes("race")
            .build();
    Simulation sim =
        Simulations.create(
            new MatchSetup(
                level,
                TestWorlds.tuning(),
                TestWorlds.modern(),
                List.of(TestWorlds.cannon()),
                List.of(new Pilot(small, 0, 3)),
                0L,
                MatchSetup.RACE));
    List<SimEvent> out = new ArrayList<>();
    PlayerInput gentle = new PlayerInput(0f, 1f, 0, Float.NaN);
    for (int t = 0; t < 120 * 5 && sim.view().status(0).fuel() > 0; t++) {
      out.addAll(TestWorlds.runAll(sim, 1, List.of(gentle)));
    }
    assertEquals(0, sim.view().status(0).fuel(), "dry");
    double delay = TestWorlds.tuning().value("respawn.delay");
    long landed = -1;
    SimEvent.Respawned back = null;
    for (int t = 0; t < 120 * 60 && back == null; t++) {
      for (SimEvent e : TestWorlds.runAll(sim, 1, List.of(PlayerInput.NONE))) {
        out.add(e);
        if (e instanceof SimEvent.Respawned r) {
          back = r;
        }
      }
      if (back == null && sim.view().ship(0).landed() && landed < 0) {
        landed = sim.tick();
      } else if (back == null && !sim.view().ship(0).landed()) {
        landed = -1;
      }
    }
    assertEquals(List.of(1), gates(out).stream().map(SimEvent.GatePassed::gate).toList());
    assertTrue(back != null, "a dry racer is not left stuck");
    assertTrue(
        landed >= 0,
        "it was landed when taken back at "
            + back.tick()
            + ": "
            + out.stream().map(e -> e.getClass().getSimpleName() + "@" + e.tick()).toList());
    assertEquals(delay, (back.tick() - landed + 2) / 120.0, 2.0 / 120, "after the respawn delay");
    assertEquals(-1, back.spawn(), "at its last gate");
    assertEquals(1020, back.y(), 1, "gate 1");
    assertEquals(0.3, sim.view().status(0).fuel(), 1e-9, "the tank it started with");
    assertFalse(sim.view().status(0).destroyed(), "brought back, not destroyed");
  }

  @Test
  @Krav("FX_R09.05")
  void aDestroyedRacerComesBackAtItsLastGateWithAPenalty() {
    // A deadly wall right after gate 1.
    Simulation sim =
        Simulations.create(
            race(
                TestWorlds.level(100_000, 100_000)
                    .spawn(10_000, 50_000, 0)
                    .gate("ett", 1, 10_200, 50_000, 0, 200)
                    .gate("två", 2, 20_000, 50_000, 0, 200)
                    .wall("w", 10_300, 49_000, 10_400, 49_000, 10_400, 51_000, 10_300, 51_000)
                    .deadlyWalls()
                    .modes("race")
                    .build()));
    List<SimEvent> out = new ArrayList<>();
    for (int t = 0; t < 120 * 5 && !sim.view().status(0).destroyed(); t++) {
      out.addAll(TestWorlds.runAll(sim, 1, GAS));
    }
    assertTrue(sim.view().status(0).destroyed(), "into the wall");
    double atDeath = sim.view().race(0).seconds();
    for (int t = 0; t < 120 * 5 && sim.view().status(0).destroyed(); t++) {
      out.addAll(TestWorlds.runAll(sim, 1, List.of(PlayerInput.NONE)));
    }
    SimEvent.Respawned back =
        out.stream()
            .filter(SimEvent.Respawned.class::isInstance)
            .map(SimEvent.Respawned.class::cast)
            .findFirst()
            .orElseThrow();
    assertEquals(10_200, back.x(), 1e-9, "at gate 1");
    assertEquals(50_000, back.y(), 1e-9);
    // race.respawnPenalty 5 s on top of the time that has gone, from the step it died in.
    double elapsed = sim.view().tick() * 1.0 / 120;
    assertEquals(5, sim.view().race(0).seconds() - elapsed, 1e-9, "the penalty");
    assertTrue(atDeath > 5, "already in the step it died: " + atDeath);
    assertFalse(sim.view().match().over(), "a racer always comes back");
  }

  @Test
  @Krav("FX_R07.03.10")
  void aGatePassedTheWrongWayDoesNotCount() {
    // Gate 1 points right; the ship flies left through it.
    Simulation sim =
        Simulations.create(
            race(
                TestWorlds.level(100_000, 100_000)
                    .spawn(10_000, 50_000, 180)
                    .gate("ett", 1, 9_600, 50_000, 0, 200)
                    .gate("två", 2, 5_000, 50_000, 180, 200)
                    .modes("race")
                    .build()));
    List<SimEvent> out = run(sim, 120 * 3, GAS);
    assertTrue(sim.view().ship(0).x() < 9_500, "it went through: " + sim.view().ship(0).x());
    assertEquals(List.of(), gates(out), "against its direction: no gate");
    assertEquals(1, sim.view().race(0).nextGate());
  }

  @Test
  @Krav("FX_R09.02")
  void aRaceIsRefusedOnALevelThatIsNotForRaces() {
    LevelDef duelOnly = TestWorlds.level(100_000, 100_000).spawn(10_000, 50_000, 0).build();
    List<String> problems = Simulations.check(race(duelOnly));
    assertTrue(problems.stream().anyMatch(p -> p.contains("mode 'race'")), problems.toString());
  }
}
