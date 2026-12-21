package net.force2dev.fysix2.sim;

import static net.force2dev.fysix2.sim.MissionKit.counter;
import static net.force2dev.fysix2.sim.MissionKit.goal;
import static net.force2dev.fysix2.sim.MissionKit.mission;
import static net.force2dev.fysix2.sim.MissionKit.on;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.SplittableRandom;
import net.force2dev.fysix2.format.api.FormatVersion;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.MissionDef;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.format.api.ShipDef;
import net.force2dev.fysix2.sim.api.Ability;
import net.force2dev.fysix2.sim.api.MatchSetup;
import net.force2dev.fysix2.sim.api.Pilot;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.SimEvent;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.sim.api.Simulations;
import net.force2dev.fysix2.sim.api.TickInput;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/** The mode Mission as a match: what the simulation's check asks of it, and its determinism. */
class MissionMatchTest {

  private static final Point NONE = new Point(0, 0);

  private static LevelDef level() {
    return MissionKit.level()
        .zone("top", 250, 300, 350, 400, NONE, 0, NONE, 0, false)
        .enemy(MissionKit.enemy("raider", 1500, 1500, "raid"))
        .build();
  }

  /** The same level without its computer ship. */
  private static LevelDef plain() {
    return MissionKit.level().zone("top", 250, 300, 350, 400, NONE, 0, NONE, 0, false).build();
  }

  private static MissionDef reachTop() {
    return mission()
        .goal(goal("top", MissionDef.Goal.REACH).place("top"))
        .event(on("raid", MissionKit.every(5), MissionKit.send("raid")))
        .build();
  }

  private static MatchSetup with(
      MatchSetup s, List<Pilot> pilots, MissionDef mission, String difficulty) {
    return new MatchSetup(
        s.level(),
        s.tuning(),
        s.rules(),
        s.weapons(),
        pilots,
        s.seed(),
        s.mode(),
        s.ships(),
        mission,
        difficulty);
  }

  @Test
  @Krav({"FX_R09.01.03", "FX_R10.01"})
  void aMissionIsPlayedByOnePlayerFlyingWhatTheMissionStartsItWith() {
    MatchSetup setup = MissionKit.setup(level(), reachTop());
    assertEquals(List.of(), Simulations.check(setup));
    Pilot pilot = setup.pilots().get(0);
    assertEquals(3, pilot.lives());
    assertEquals(Ability.NONE, pilot.ability());
    assertEquals(Pilot.fullLoad(TestWorlds.fighter()), pilot.rounds());
    Simulation sim = Simulations.create(setup);
    assertEquals(3, sim.view().status(0).lives());
    assertEquals(
        2, sim.view().shipCount(), "the player and a slot for the group the mission sends");
    // A group sent only by the mission is not sent by the level alone; the mission's check knows.
    assertTrue(
        Simulations.check(level(), TestWorlds.tuning(), 1).stream()
            .anyMatch(p -> p.contains("enemies[raider].group")));
  }

  @Test
  @Krav({"FX_R09.01.03", "FX_R09.02", "FX_R10.12"})
  void theCheckRefusesAMissionThatCannotBePlayed() {
    MatchSetup good = MissionKit.setup(level(), reachTop());
    ShipDef fighter = TestWorlds.fighter();
    ShipDef other = TestWorlds.shipClass("scout", 5, 8, 2000, 300);
    List<Object[]> cases = new ArrayList<>();
    cases.add(new Object[] {with(good, good.pilots(), null, "medium"), "needs its mission"});
    cases.add(new Object[] {with(good, good.pilots(), reachTop(), "nightmare"), "difficulty"});
    cases.add(
        new Object[] {
          new MatchSetup(
              good.level(),
              good.tuning(),
              good.rules(),
              good.weapons(),
              good.pilots(),
              good.seed(),
              MatchSetup.DUEL,
              good.ships(),
              reachTop(),
              "medium"),
          "it would not be played"
        });
    // Two players on a level with one start point; five, more than a mission takes (FX_R09.12).
    cases.add(
        new Object[] {
          with(good, List.of(good.pilots().get(0), new Pilot(fighter, 0, 3)), reachTop(), "medium"),
          "1 start points but 2 are needed"
        });
    cases.add(
        new Object[] {
          with(good, java.util.Collections.nCopies(5, good.pilots().get(0)), reachTop(), "medium"),
          "one to four players"
        });
    cases.add(
        new Object[] {
          with(good, List.of(new Pilot(other, 0, 3)), reachTop(), "medium"), "'scout'"
        });
    cases.add(
        new Object[] {
          with(good, List.of(new Pilot(fighter, 0, 1)), reachTop(), "medium"), "1 lives"
        });
    MissionDef nowhere = mission().goal(goal("top", MissionDef.Goal.REACH).place("bottom")).build();
    cases.add(
        new Object[] {with(good, good.pilots(), nowhere, "medium"), "mission: goals[top].place"});
    MissionDef inWall =
        mission()
            .goal(goal("top", MissionDef.Goal.REACH).place("top"))
            .event(on("save", MissionKit.start(), MissionKit.checkpoint(1000, 20, 90)))
            .build();
    cases.add(
        new Object[] {MissionKit.setup(plain(), inWall), "actions[0]: inside or touching a wall"});
    MissionDef outside =
        mission()
            .goal(goal("top", MissionDef.Goal.REACH).place("top"))
            .event(on("look", MissionKit.start(), MissionKit.camera(5000, 100, 2)))
            .build();
    cases.add(new Object[] {MissionKit.setup(plain(), outside), "outside the playing field"});
    MatchSetup notForMissions =
        MissionKit.setup(
            TestWorlds.level(2000, 2000).box("floor", 0, 0, 2000, 40).spawn(300, 100, 90).build(),
            mission().goal(goal("x", MissionDef.Goal.SURVIVE).seconds(1)).build());
    cases.add(new Object[] {notForMissions, "not for the mode 'mission'"});
    for (Object[] bad : cases) {
      List<String> problems = Simulations.check((MatchSetup) bad[0]);
      assertTrue(
          problems.stream().anyMatch(p -> p.contains((String) bad[1])),
          bad[1] + " not in " + problems);
    }
  }

  @Test
  @Krav("FX_R10.12")
  void theCheckOfAMissionNeverThrows() {
    MatchSetup good = MissionKit.setup(level(), reachTop());
    MissionDef broken =
        new MissionDef(
            FormatVersion.MISSION,
            null,
            null,
            null,
            null,
            Double.NaN,
            null,
            null,
            null,
            null,
            null,
            null,
            null,
            null,
            null);
    List<String> problems =
        assertDoesNotThrow(() -> Simulations.check(with(good, good.pilots(), broken, "medium")));
    assertTrue(problems.get(0).startsWith("mission: the mission: name"), problems.toString());
    assertTrue(
        assertDoesNotThrow(() -> Simulations.check(with(good, good.pilots(), reachTop(), null)))
            .stream()
            .anyMatch(p -> p.contains("difficulty")));
    MissionDef huge = mission().goal(goal("live", MissionDef.Goal.SURVIVE).seconds(1e300)).build();
    assertTrue(
        assertDoesNotThrow(() -> Simulations.check(with(good, good.pilots(), huge, "medium")))
            .stream()
            .anyMatch(p -> p.contains("seconds")));
  }

  @Test
  @Krav("FX_R10.05")
  void aCounterFlagOrTimerTheMissionLacksIsListedByTheCheckAndNeverPlayed() {
    // Each of these names would be looked up among the mission's own while it is played.
    List<Object[]> cases = new ArrayList<>();
    cases.add(
        new Object[] {
          on("e", MissionKit.every(1), List.of(MissionKit.counterIs("lost", ">=", 1)), true, 0),
          "events[e].conditions[0].name: the mission has no counter named 'lost'"
        });
    cases.add(
        new Object[] {
          on("e", MissionKit.start(), counter("lost", "add", 1)),
          "events[e].actions[0].name: the mission has no counter named 'lost'"
        });
    cases.add(
        new Object[] {
          on("e", MissionKit.counterReaches("lost", 1)),
          "events[e].when.name: the mission has no counter named 'lost'"
        });
    cases.add(
        new Object[] {
          on("e", MissionKit.every(1), List.of(MissionKit.flagIs("lost", true)), true, 0),
          "events[e].conditions[0].name: the mission has no flag named 'lost'"
        });
    cases.add(
        new Object[] {
          on("e", MissionKit.start(), MissionKit.flag("lost", "set")),
          "events[e].actions[0].name: the mission has no flag named 'lost'"
        });
    cases.add(
        new Object[] {
          on("e", MissionKit.start(), MissionKit.timer("lost", 1)),
          "events[e].actions[0].name: the mission has no timer named 'lost'"
        });
    cases.add(
        new Object[] {
          on("e", MissionKit.timerEnds("lost")),
          "events[e].when.name: the mission has no timer named 'lost'"
        });
    for (Object[] bad : cases) {
      MissionDef mission =
          mission()
              .counters("n")
              .flags("f")
              .timers("t")
              .goal(goal("top", MissionDef.Goal.REACH).place("top"))
              .event((MissionDef.Event) bad[0])
              .build();
      MatchSetup setup = MissionKit.setup(plain(), mission);
      List<String> problems = assertDoesNotThrow(() -> Simulations.check(setup));
      assertEquals(List.of("mission: the mission: " + bad[1]), problems);
      IllegalArgumentException refused =
          assertThrows(IllegalArgumentException.class, () -> Simulations.create(setup));
      assertTrue(refused.getMessage().contains((String) bad[1]), refused.getMessage());
    }
  }

  /** Plays a mission with seeded random controls, and the state sum after each step. */
  private static List<Long> sums(MatchSetup setup, long seed, int steps, List<SimEvent> events) {
    Simulation sim = Simulations.create(setup);
    SplittableRandom random = new SplittableRandom(seed);
    List<Long> sums = new ArrayList<>();
    for (int t = 0; t < steps; t++) {
      List<PlayerInput> inputs = new ArrayList<>();
      for (int i = 0; i < sim.view().shipCount(); i++) {
        inputs.add(
            new PlayerInput(
                (float) random.nextDouble(-1, 1),
                (float) random.nextDouble(),
                random.nextInt(2) == 0 ? 0 : PlayerInput.BUTTON_FIRE,
                Float.NaN));
      }
      sim.step(new TickInput(sim.tick(), inputs, List.of()), events::add);
      sums.add(sim.stateHash());
    }
    return sums;
  }

  @Test
  @Krav("FX_R10.13")
  void theMissionRunsInTheSimulationAndTheSameInputGivesTheSameMission() {
    MissionDef busy =
        mission()
            .counters("n")
            .flags("f")
            .timers("t")
            .goal(goal("top", MissionDef.Goal.REACH).place("top"))
            .goal(goal("live", MissionDef.Goal.SURVIVE).seconds(4).optional())
            .event(on("raid", MissionKit.every(1), MissionKit.send("raid")))
            .event(
                on(
                    "tick",
                    MissionKit.every(0.25),
                    List.of(),
                    true,
                    0.5,
                    counter("n", "add", 1),
                    MissionKit.flag("f", "toggle"),
                    MissionKit.timer("t", 0.3)))
            .build();
    MatchSetup setup = MissionKit.setup(level(), busy);
    List<SimEvent> first = new ArrayList<>();
    List<SimEvent> second = new ArrayList<>();
    assertEquals(sums(setup, 3, 900, first), sums(setup, 3, 900, second));
    assertEquals(first, second);
    assertTrue(first.stream().anyMatch(e -> e instanceof SimEvent.EventFired));
  }

  @Test
  @Krav("FX_R10.13")
  void theMissionsStateIsPartOfTheStateSum() {
    // Two missions alike but for what one event does to a counter: the world is the same, the sum
    // is not.
    MissionDef one =
        mission().counters("n").event(on("a", MissionKit.every(1), counter("n", "set", 1))).build();
    MissionDef two =
        mission().counters("n").event(on("a", MissionKit.every(1), counter("n", "set", 2))).build();
    Simulation a = MissionKit.play(plain(), one);
    Simulation b = MissionKit.play(plain(), two);
    MissionKit.coast(a, 119);
    MissionKit.coast(b, 119);
    assertEquals(a.stateHash(), b.stateHash());
    MissionKit.coast(a, 1);
    MissionKit.coast(b, 1);
    assertNotEquals(a.stateHash(), b.stateHash());
  }

  @Test
  @Krav("FX_R10.13")
  void aMatchThatIsNoMissionSumsAsItDid() {
    // The same level and pilot as a duel: the mission adds nothing to a sum it is not part of.
    LevelDef level =
        TestWorlds.level(2000, 2000).box("floor", 0, 0, 2000, 40).spawn(300, 100, 90).build();
    MatchSetup duel =
        new MatchSetup(
            level,
            TestWorlds.tuning(),
            TestWorlds.modern(),
            List.of(TestWorlds.cannon()),
            List.of(new Pilot(TestWorlds.fighter(), 0, 3)),
            7L);
    Simulation sim = Simulations.create(duel);
    assertEquals(net.force2dev.fysix2.sim.api.MissionStatus.NONE, sim.view().mission());
    assertEquals(List.of(), sim.view().mission().goals());
  }

  /** A mission that sets off a world wave at the start and is won, or lost, at a time. */
  private static Simulation endedAt(double seconds, boolean won) {
    // A field of 8 000 by 4 000; the wave from (1 000, 2 000) reaches its far corner and hurts
    // within a quarter of that, 1 820 e. The player's ship and a computer's ship stand 1 000 e
    // from its centre, where it takes 180, more than a fighter's hull and shield.
    LevelDef level =
        TestWorlds.level(8000, 4000)
            .modes(LevelDef.MODE_MISSION)
            .spawn(2000, 2000, 90)
            .enemy(MissionKit.enemy("raider", 1000, 3000, ""))
            .build();
    MissionDef mission =
        mission()
            .event(
                on(
                    "go",
                    MissionKit.start(),
                    new MissionDef.Action(
                        MissionDef.Action.EXPLODE, "", "", "world", 1000, 2000, 20_000, 0)))
            .event(on("won", MissionKit.every(seconds), MissionKit.end(won)))
            .build();
    return MissionKit.play(level, mission);
  }

  @Test
  void aPlayersShipIsNotHurtOnceTheMissionIsWonButTheComputersShipsStillAre() {
    // The W9 gate's levels review, D1: the world goes on after a mission's end while the game
    // shows it, and the wave a mission had set off took a ship that had won (Flykten). Once the
    // mission is won the players' ships are hurt no more; the computer's are, as before, and so is
    // a player's when the mission was lost.
    Simulation late = endedAt(3, true);
    List<SimEvent> before = MissionKit.coast(late, 4 * 120);
    assertTrue(late.view().mission().won());
    assertTrue(
        MissionKit.only(before, SimEvent.Destroyed.class).stream().anyMatch(d -> d.slot() == 0),
        "won after the wave passed: the wave took the ship on its way");
    Simulation early = endedAt(0.5, true);
    List<SimEvent> after = MissionKit.coast(early, 4 * 120);
    assertTrue(early.view().mission().won());
    assertTrue(
        MissionKit.only(after, SimEvent.Damaged.class).stream().noneMatch(d -> d.slot() == 0),
        "won before the wave came: the ship is not hurt");
    assertFalse(early.view().status(0).destroyed());
    assertTrue(
        MissionKit.only(after, SimEvent.Destroyed.class).stream().anyMatch(d -> d.slot() == 1),
        "the computer's ship is taken as before");
    // A lost mission spares nothing.
    Simulation lost = endedAt(0.5, false);
    List<SimEvent> afterLoss = MissionKit.coast(lost, 4 * 120);
    assertFalse(lost.view().mission().won());
    assertTrue(
        MissionKit.only(afterLoss, SimEvent.Destroyed.class).stream().anyMatch(d -> d.slot() == 0),
        "lost before the wave came: the wave takes the ship");
  }
}
