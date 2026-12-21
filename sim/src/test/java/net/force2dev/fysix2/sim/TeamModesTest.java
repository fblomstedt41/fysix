package net.force2dev.fysix2.sim;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.force2dev.fysix2.format.api.BodyDef;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.OrbitDef;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.sim.api.Command;
import net.force2dev.fysix2.sim.api.FlagStatus;
import net.force2dev.fysix2.sim.api.FreeBodyState;
import net.force2dev.fysix2.sim.api.MatchSetup;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.SimEvent;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.sim.api.Simulations;
import net.force2dev.fysix2.sim.api.TickInput;
import net.force2dev.fysix2.sim.api.ZoneStatus;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * The team modes of W8 besides the flag rule (docs/adr/0081): Strid, Samlarkamp, Boll and Håll
 * zonen, the objects they play with, and the teams' start points.
 */
class TeamModesTest {

  private static final PlayerInput FORWARD = new PlayerInput(0f, 1f, 0, Float.NaN);

  private static final PlayerInput FIRE =
      new PlayerInput(0f, 0f, PlayerInput.BUTTON_FIRE, Float.NaN);

  private static final PlayerInput TETHER =
      new PlayerInput(0f, 0f, PlayerInput.BUTTON_TETHER, Float.NaN);

  private static List<SimEvent> step(Simulation sim, List<Command> commands, PlayerInput... in) {
    List<SimEvent> events = new ArrayList<>();
    sim.step(new TickInput(sim.tick(), List.of(in), commands), events::add);
    return events;
  }

  private static List<SimEvent> steps(Simulation sim, int n, PlayerInput... in) {
    List<SimEvent> events = new ArrayList<>();
    for (int t = 0; t < n && !sim.view().match().over(); t++) {
      events.addAll(step(sim, List.of(), in));
    }
    return events;
  }

  private static List<SimEvent.Scored> scored(List<SimEvent> events) {
    List<SimEvent.Scored> scores = new ArrayList<>();
    for (SimEvent e : events) {
      if (e instanceof SimEvent.Scored s) {
        scores.add(s);
      }
    }
    return scores;
  }

  // ---- Strid (FX_R09.01.05) ----

  @Test
  @Krav("FX_R09.01.05")
  void inBattleEachShipDestroyedByAnotherTeamScoresAndTheFirstToTheLimitWins() {
    // Ship 0 sits 100 e from ship 1, its nose on it, and fires; ship 1 comes back where it was.
    Simulation sim =
        Simulations.create(
            TestWorlds.teamMatch(
                TestWorlds.level(2000, 2000)
                    .modes(LevelDef.MODE_BATTLE)
                    .spawn(900, 1000, 0)
                    .spawn(1000, 1000, 180)
                    .build(),
                MatchSetup.BATTLE,
                TestWorlds.modernFor(120),
                TestWorlds.tuning(),
                2,
                0,
                1));
    List<SimEvent> events = steps(sim, 120 * 60, FIRE, PlayerInput.NONE);
    List<SimEvent.Scored> scores = scored(events);
    assertEquals(2, scores.size(), "two kills to the limit");
    for (SimEvent.Scored s : scores) {
      assertEquals(0, s.team());
      assertEquals(SimEvent.Score.KILL, s.how());
      assertEquals(0, s.slot());
    }
    assertTrue(sim.view().match().over());
    assertEquals(0, sim.view().match().winner());
    assertEquals(List.of(2, 0), sim.view().teams().scores());
    assertTrue(sim.tick() < 120 * 60, "ended by the points, not the clock: " + sim.tick());
  }

  @Test
  @Krav({"FX_R09.01.05", "FX_R09.03"})
  void whenTheTimeIsOutTheMostPointsWinAndEvenPointsAreADraw() {
    LevelDef level =
        TestWorlds.level(2000, 2000)
            .modes(LevelDef.MODE_BATTLE)
            .spawn(900, 1000, 0)
            .spawn(1000, 1000, 180)
            .spawn(300, 300, 0)
            .build();
    // Three ships alone; ship 0 kills ship 1 once in the 5 s, ship 2 nothing.
    Simulation sim =
        Simulations.create(
            TestWorlds.teamMatch(
                level,
                MatchSetup.BATTLE,
                TestWorlds.modernFor(5),
                TestWorlds.tuning(),
                0,
                0,
                1,
                2));
    steps(sim, 120 * 60, FIRE, PlayerInput.NONE, PlayerInput.NONE);
    assertEquals(5 * 120, sim.tick(), "over when the time is out");
    assertEquals(0, sim.view().match().winner());
    assertEquals(1, (int) sim.view().teams().scores().get(0));
    // No one scores: a draw.
    Simulation still =
        Simulations.create(
            TestWorlds.teamMatch(
                level, MatchSetup.BATTLE, TestWorlds.modernFor(2), TestWorlds.tuning(), 0, 0, 1));
    steps(still, 120 * 60, PlayerInput.NONE, PlayerInput.NONE);
    assertTrue(still.view().match().over());
    assertEquals(-1, still.view().match().winner());
  }

  // ---- Samlarkamp (FX_R09.01.07) ----

  private static TestWorlds.Builder crystalField() {
    return TestWorlds.level(3000, 2000)
        .modes(LevelDef.MODE_COLLECT)
        .base("hem", 1000, 1000, 100, -1)
        .crystal("k1", 1300, 1000, 5, 4)
        .crystal("k2", 1280, 1000, 5, 4)
        .crystal("k3", 2500, 1000, 5, 4);
  }

  @Test
  @Krav({"FX_R09.01.07", "FX_R09.08", "FX_R03.02"})
  void aCrystalBroughtHomeScoresAndItsCarrierIsHeavierUntilThen() {
    Simulation sim =
        Simulations.create(
            TestWorlds.teamMatch(
                crystalField().spawn(1290, 1000, 180).spawn(2000, 1500, 0).build(),
                MatchSetup.COLLECT,
                TestWorlds.modernFor(60),
                TestWorlds.tuning(),
                0,
                0,
                1));
    double mass = sim.view().status(0).mass();
    step(sim, List.of(), PlayerInput.NONE, PlayerInput.NONE);
    assertEquals(2, sim.view().teams().crystals().get(0), "both crystals it touches");
    assertEquals(mass + 8, sim.view().status(0).mass(), 1e-9, "the carrier is heavier");
    assertEquals(null, FlagRuleTest.find(sim, "k1"), "a carried crystal is no loose object");
    List<SimEvent> events = steps(sim, 600, FORWARD, PlayerInput.NONE);
    List<SimEvent.Scored> scores = scored(events);
    assertEquals(1, scores.size());
    assertEquals(SimEvent.Score.CRYSTAL, scores.get(0).how());
    assertEquals(2, scores.get(0).points(), "a point for each crystal brought home");
    assertEquals(List.of(2, 0), sim.view().teams().scores());
    assertEquals(mass, sim.view().status(0).mass(), 1e-9);
    // Both are back at home, anchored.
    step(sim, List.of(), PlayerInput.NONE, PlayerInput.NONE);
    FreeBodyState k1 = FlagRuleTest.find(sim, "k1");
    assertNotNull(k1);
    assertEquals(1300, k1.x(), 1e-9);
    assertEquals(FreeBodyState.Kind.CRYSTAL, k1.kind());
  }

  @Test
  @Krav("FX_R09.01.07")
  void crystalsScoreInABaseOfTheCarriersTeamAndNotInTheOtherTeamsBase() {
    // Two teams with a base each and none of every team. Ship 0 of team 0 takes a crystal between
    // the bases: flown through team 1's base, it scores nothing and keeps the crystal; flown into
    // its own, it scores.
    TestWorlds.Builder field =
        TestWorlds.level(3000, 2000)
            .modes(LevelDef.MODE_COLLECT)
            .base("hem-a", 1000, 1000, 100, 0)
            .base("hem-b", 2000, 1000, 100, 1)
            .crystal("k1", 1500, 1000, 5, 4);
    Simulation through =
        Simulations.create(
            TestWorlds.teamMatch(
                field.spawn(1490, 1000, 0, 0).spawn(2500, 1800, 0, 1).build(),
                MatchSetup.COLLECT,
                TestWorlds.modernFor(60),
                TestWorlds.tuning(),
                0,
                0,
                1));
    step(through, List.of(), PlayerInput.NONE, PlayerInput.NONE);
    assertEquals(1, through.view().teams().crystals().get(0));
    int inOtherBase = 0;
    List<SimEvent> events = new ArrayList<>();
    for (int t = 0; t < 600 && through.view().ship(0).x() < 2090; t++) {
      events.addAll(step(through, List.of(), FORWARD, PlayerInput.NONE));
      if (StrictMath.hypot(through.view().ship(0).x() - 2000, through.view().ship(0).y() - 1000)
          < 100) {
        inOtherBase++;
      }
    }
    assertTrue(inOtherBase > 0, "it flew through team 1's base");
    assertEquals(List.of(), scored(events), "the other team's base takes no crystals");
    assertEquals(1, through.view().teams().crystals().get(0), "it still carries the crystal");
    Simulation home =
        Simulations.create(
            TestWorlds.teamMatch(
                TestWorlds.level(3000, 2000)
                    .modes(LevelDef.MODE_COLLECT)
                    .base("hem-a", 1000, 1000, 100, 0)
                    .base("hem-b", 2000, 1000, 100, 1)
                    .crystal("k1", 1500, 1000, 5, 4)
                    .spawn(1510, 1000, 180, 0)
                    .spawn(2500, 1800, 0, 1)
                    .build(),
                MatchSetup.COLLECT,
                TestWorlds.modernFor(60),
                TestWorlds.tuning(),
                0,
                0,
                1));
    step(home, List.of(), PlayerInput.NONE, PlayerInput.NONE);
    List<SimEvent.Scored> scores = scored(steps(home, 600, FORWARD, PlayerInput.NONE));
    assertEquals(1, scores.size(), "its own base takes it");
    assertEquals(0, scores.get(0).team());
    assertEquals(SimEvent.Score.CRYSTAL, scores.get(0).how());
  }

  @Test
  @Krav("FX_R09.01.07")
  void aShipCarriesNoMoreCrystalsThanTheTuningAllows() {
    Simulation sim =
        Simulations.create(
            TestWorlds.teamMatch(
                crystalField().spawn(1290, 1000, 180).spawn(2000, 1500, 0).build(),
                MatchSetup.COLLECT,
                TestWorlds.modernFor(60),
                TestWorlds.tuningWith(Map.of("collect.carry", 1.0)),
                0,
                0,
                1));
    step(sim, List.of(), PlayerInput.NONE, PlayerInput.NONE);
    assertEquals(1, sim.view().teams().crystals().get(0));
    // A ship carries whole crystals: a share of one has no meaning, and is refused, so that what
    // it takes and what the display says it may carry cannot differ (docs/adr/0088).
    assertEquals("", Simulations.tuningProblem("collect.carry", 3));
    assertTrue(
        Simulations.tuningProblem("collect.carry", 2.5).contains("whole"),
        Simulations.tuningProblem("collect.carry", 2.5));
    List<String> problems =
        Simulations.check(
            TestWorlds.teamMatch(
                crystalField().spawn(1290, 1000, 180).spawn(2000, 1500, 0).build(),
                MatchSetup.COLLECT,
                TestWorlds.modernFor(60),
                TestWorlds.tuningWith(Map.of("collect.carry", 2.5)),
                0,
                0,
                1));
    assertTrue(problems.stream().anyMatch(p -> p.contains("collect.carry")), problems.toString());
  }

  // ---- Flags, balls and crystals as objects (FX_R09.08) ----

  @Test
  @Krav({"FX_R09.08", "FX_R07.03.13"})
  void droppedCrystalsAndTheBallFallInGravityAndArePushed() {
    // A pull downward; a floor. The crystals of a carrier blown up fall to the floor; the ball,
    // free from the start, falls too; a blast pushes them.
    LevelDef level =
        TestWorlds.level(3000, 2000)
            .modes(LevelDef.MODE_COLLECT)
            .uniformGravity(0, -50)
            .box("golv", 0, 0, 3000, 40)
            .base("hem", 2500, 60, 100, -1)
            .crystal("k1", 1300, 1000, 5, 4)
            .spawn(1290, 1000, 90)
            .spawn(400, 60, 90)
            .build();
    Simulation sim =
        Simulations.create(
            TestWorlds.teamMatch(
                level,
                MatchSetup.COLLECT,
                TestWorlds.modernFor(60),
                // The carrier stays away once destroyed, so that it does not fall onto the crystal.
                TestWorlds.tuningWith(Map.of("respawn.delay", 60.0)),
                0,
                0,
                1));
    step(sim, List.of(), PlayerInput.NONE, PlayerInput.NONE);
    assertEquals(1, sim.view().teams().crystals().get(0));
    double x0 = sim.view().ship(0).x();
    double y0 = sim.view().ship(0).y();
    List<SimEvent> events =
        step(
            sim,
            List.of(new Command.Explode(x0 - 3, y0, 20_000, 30)),
            PlayerInput.NONE,
            PlayerInput.NONE);
    assertTrue(
        events.stream()
            .anyMatch(e -> e instanceof SimEvent.ObjectDropped d && d.id().equals("k1")));
    assertEquals(0, sim.view().teams().crystals().get(0));
    FreeBodyState k1 = FlagRuleTest.find(sim, "k1");
    assertNotNull(k1, "a dropped crystal lies in the world");
    double y = k1.y();
    // Dropped from 1000 e, it bounces on the floor by half its speed each time until it lies.
    steps(sim, 3600, PlayerInput.NONE, PlayerInput.NONE);
    k1 = FlagRuleTest.find(sim, "k1");
    assertTrue(k1.y() < y - 500, "it fell: from " + y + " to " + k1.y());
    assertEquals(45, k1.y(), 1, "it lies on the floor");
    assertEquals(0, StrictMath.hypot(k1.velocityX(), k1.velocityY()), 1, "at rest");
    double x = k1.x();
    step(
        sim,
        List.of(new Command.Explode(x - 20, k1.y(), 2000, 100)),
        PlayerInput.NONE,
        PlayerInput.NONE);
    steps(sim, 60, PlayerInput.NONE, PlayerInput.NONE);
    assertTrue(FlagRuleTest.find(sim, "k1").x() > x + 5, "the blast pushed it");
    // The ball: free from the start, it falls as well.
    LevelDef ballLevel =
        TestWorlds.level(3000, 2000)
            .modes(LevelDef.MODE_BALL)
            .uniformGravity(0, -50)
            .box("golv", 0, 0, 3000, 40)
            .base("mal-a", 200, 1000, 80, 0)
            .base("mal-b", 2800, 1000, 80, 1)
            .ball("boll", 1500, 1000, 12, 40)
            .spawn(400, 1000, 0, 0)
            .spawn(2600, 1000, 180, 1)
            .build();
    Simulation ball =
        Simulations.create(
            TestWorlds.teamMatch(
                ballLevel,
                MatchSetup.BALL,
                TestWorlds.modernFor(60),
                TestWorlds.tuning(),
                0,
                0,
                1));
    steps(ball, 3600, PlayerInput.NONE, PlayerInput.NONE);
    FreeBodyState b = FlagRuleTest.find(ball, "boll");
    assertEquals(FreeBodyState.Kind.BALL, b.kind());
    assertEquals(40, b.mass());
    assertEquals(52, b.y(), 1, "the ball fell to the floor");
  }

  // ---- Boll (FX_R09.01.08) ----

  @Test
  @Krav({"FX_R09.01.08", "FX_R07.13"})
  void aBallPulledOnTheTetherIntoTheOtherTeamsGoalScoresAndGoesHome() {
    LevelDef level =
        TestWorlds.level(3000, 2000)
            .modes(LevelDef.MODE_BALL)
            .base("mal-a", 200, 1000, 80, 0)
            .base("mal-b", 2000, 1000, 80, 1)
            .ball("boll", 1500, 1000, 12, 40)
            .spawn(1560, 1000, 0, 0)
            .spawn(2600, 1500, 180, 1)
            .build();
    Simulation sim =
        Simulations.create(
            TestWorlds.teamMatch(
                level, MatchSetup.BALL, TestWorlds.modernFor(60), TestWorlds.tuning(), 0, 0, 1));
    step(sim, List.of(), TETHER, PlayerInput.NONE);
    assertEquals("boll", sim.view().tethers().get(0).cargo(), "the tether holds the ball");
    List<SimEvent> events = new ArrayList<>();
    for (int t = 0; t < 120 * 20 && scored(events).isEmpty(); t++) {
      events.addAll(step(sim, List.of(), FORWARD, PlayerInput.NONE));
    }
    events.addAll(step(sim, List.of(), PlayerInput.NONE, PlayerInput.NONE));
    List<SimEvent.Scored> scores = scored(events);
    assertEquals(1, scores.size(), "one goal");
    assertEquals(0, scores.get(0).team(), "for the team whose goal it is not");
    assertEquals(SimEvent.Score.GOAL, scores.get(0).how());
    assertEquals(0, scores.get(0).slot(), "the ship whose tether held it");
    assertTrue(sim.view().tethers().isEmpty(), "the tether let go");
    FreeBodyState b = FlagRuleTest.find(sim, "boll");
    assertNotNull(b, "the ball is back");
    assertEquals(1500, b.x(), 1e-9);
    assertEquals(0, b.velocityX(), 1e-9);
  }

  // ---- Håll zonen (FX_R09.01.09) ----

  @Test
  @Krav("FX_R09.01.09")
  void aTeamAloneInAZoneScoresAPointEachSecondAndAZoneOfTwoTeamsScoresNothing() {
    LevelDef level =
        TestWorlds.level(3000, 2000)
            .modes(LevelDef.MODE_HOLD)
            .holdZone("ensam", 800, 1000, "", 50, 150)
            .holdZone("delad", 2000, 1000, "", 0, 150)
            .spawn(900, 1000, 90)
            .spawn(2000, 1000, 90)
            .spawn(2050, 1000, 90)
            .build();
    Simulation sim =
        Simulations.create(
            TestWorlds.teamMatch(
                level, MatchSetup.HOLD, TestWorlds.modernFor(60), TestWorlds.tuning(), 0, 0, 1, 0));
    List<SimEvent> events =
        steps(sim, 3 * 120, PlayerInput.NONE, PlayerInput.NONE, PlayerInput.NONE);
    assertEquals(List.of(3, 0), sim.view().teams().scores());
    assertEquals(3, scored(events).size());
    assertEquals(SimEvent.Score.HOLD, scored(events).get(0).how());
    assertEquals(0, sim.view().teams().zones().get(0).holder());
    assertEquals(-1, sim.view().teams().zones().get(1).holder(), "two teams: held by none");
  }

  @Test
  @Krav("FX_R09.01.09")
  void aZoneRoundAMoonGoesRoundWithIt() {
    BodyDef planet = new BodyDef("planet", 1500, 1000, 100, 0.001, 2, 300, null, 0);
    BodyDef moon =
        new BodyDef("mane", 0, 0, 30, 0.001, 2, 100, new OrbitDef("planet", 0, 0, 500, 20, 0), 0);
    LevelDef level =
        TestWorlds.level(3000, 2000)
            .modes(LevelDef.MODE_HOLD)
            .body(planet)
            .body(moon)
            .holdZone("bana", 0, 0, "mane", 40, 90)
            .spawn(300, 300, 90)
            .spawn(2700, 300, 90)
            .build();
    Simulation sim =
        Simulations.create(
            TestWorlds.teamMatch(
                level, MatchSetup.HOLD, TestWorlds.modernFor(60), TestWorlds.tuning(), 0, 0, 1));
    for (int k = 0; k < 4; k++) {
      steps(sim, 300, PlayerInput.NONE, PlayerInput.NONE);
      ZoneStatus zone = sim.view().teams().zones().get(0);
      assertEquals(sim.view().body(1).x(), zone.x(), 1e-9);
      assertEquals(sim.view().body(1).y(), zone.y(), 1e-9);
    }
  }

  @Test
  @Krav("FX_R09.01.09")
  void aZoneRoundAMoonScoresWhereTheMoonIsNotWhereTheFilePlacesTheZone() {
    // A moon without pull goes round (1500, 1000) at 10 e/s, from (2000, 1000) upward. Its zone,
    // a disc of 60 e, stands at (300, 1700) in the file. Team 0's ship waits 40 e to the right of
    // the moon's start: in the zone until the moon has carried it 45 e on, after 4.47 s. Team 1's
    // ship waits in the place the file gives the zone.
    LevelDef level =
        TestWorlds.level(3000, 2000)
            .modes(LevelDef.MODE_HOLD)
            .orbiting("mane", 20, 0, 30, 1500, 1000, 500, 2 * StrictMath.PI * 500 / 10, 0)
            .holdZone("bana", 300, 1700, "mane", 0, 60)
            .spawn(2040, 1000, 90, 0)
            .spawn(300, 1730, 90, 1)
            .build();
    Simulation sim =
        Simulations.create(
            TestWorlds.teamMatch(
                level, MatchSetup.HOLD, TestWorlds.modernFor(60), TestWorlds.tuning(), 0, 0, 1));
    steps(sim, 4 * 120, PlayerInput.NONE, PlayerInput.NONE);
    assertEquals(List.of(4, 0), sim.view().teams().scores(), "a point a second, round the moon");
    assertEquals(0, sim.view().teams().zones().get(0).holder());
    // The moon goes on and takes the zone with it: the ship, left behind, scores no more.
    steps(sim, 6 * 120, PlayerInput.NONE, PlayerInput.NONE);
    assertEquals(List.of(4, 0), sim.view().teams().scores(), "left behind by the zone");
    assertEquals(-1, sim.view().teams().zones().get(0).holder());
    assertEquals(2040, sim.view().ship(0).x(), 1e-6, "the ship stayed where it was");
  }

  // ---- The teams' start points (FX_R07.03.16) ----

  @Test
  @Krav("FX_R07.03.16")
  void inTwoTeamsEachShipStartsAndComesBackAtAStartPointOfItsTeam() {
    LevelDef level =
        TestWorlds.level(3000, 2000)
            .modes(LevelDef.MODE_BATTLE)
            .spawn(500, 500, 0, 1)
            .spawn(2500, 500, 0, 0)
            .spawn(500, 1500, 0, 1)
            .spawn(2500, 1500, 0, 0)
            .build();
    Simulation sim =
        Simulations.create(
            TestWorlds.teamMatch(
                level,
                MatchSetup.BATTLE,
                TestWorlds.modernFor(60),
                TestWorlds.tuning(),
                0,
                0,
                0,
                1,
                1));
    assertEquals(2500, sim.view().ship(0).x());
    assertEquals(500, sim.view().ship(0).y());
    assertEquals(2500, sim.view().ship(1).x());
    assertEquals(1500, sim.view().ship(1).y());
    assertEquals(500, sim.view().ship(2).x());
    assertEquals(500, sim.view().ship(3).x());
    assertEquals(1500, sim.view().ship(3).y());
    // Ship 2, of team 1, is blown up and comes back at one of its team's start points.
    step(
        sim,
        List.of(new Command.Explode(497, 500, 20_000, 30)),
        PlayerInput.NONE,
        PlayerInput.NONE,
        PlayerInput.NONE,
        PlayerInput.NONE);
    assertTrue(sim.view().status(2).destroyed());
    steps(sim, 3 * 120, PlayerInput.NONE, PlayerInput.NONE, PlayerInput.NONE, PlayerInput.NONE);
    assertTrue(!sim.view().status(2).destroyed(), "it came back: lives are endless");
    assertEquals(500, sim.view().ship(2).x(), 1, "at a start point of team 1");
  }

  // ---- What a match of each mode is for ----

  @Test
  @Krav({"FX_R09.01.05", "FX_R09.01.06", "FX_R09.01.07", "FX_R09.01.08", "FX_R09.01.09"})
  void eachTeamModeIsForTheNumberOfPlayersAndTheTeamsItNames() {
    TestWorlds.Builder field = TestWorlds.level(4000, 4000);
    for (int i = 0; i < 17; i++) {
      field.spawn(200 + 200 * i, 2000, 0);
    }
    LevelDef level =
        field
            .modes(
                LevelDef.MODE_BATTLE,
                LevelDef.MODE_FLAG,
                LevelDef.MODE_COLLECT,
                LevelDef.MODE_BALL,
                LevelDef.MODE_HOLD)
            .base("a", 500, 500, 100, 0)
            .base("b", 3500, 500, 100, 1)
            .base("alla", 2000, 500, 100, -1)
            .flag("fa", 500, 500, 6, 3, 0)
            .flag("fb", 3500, 500, 6, 3, 1)
            .ball("boll", 2000, 3000, 12, 40)
            .crystal("k", 2000, 1000, 5, 2)
            .holdZone("z", 2000, 3500, "", 0, 200)
            .build();
    Object[][] cases = {
      {MatchSetup.BATTLE, 2, 16},
      {MatchSetup.FLAG, 2, 16},
      {MatchSetup.COLLECT, 2, 8},
      {MatchSetup.BALL, 2, 16},
      {MatchSetup.HOLD, 2, 8},
    };
    for (Object[] c : cases) {
      String mode = (String) c[0];
      int least = (int) c[1];
      int most = (int) c[2];
      for (int n : new int[] {least - 1, least, most, most + 1}) {
        int[] teams = new int[n];
        for (int i = 0; i < n; i++) {
          teams[i] = i % 2;
        }
        List<String> problems =
            Simulations.check(
                TestWorlds.teamMatch(
                    level, mode, TestWorlds.modernFor(60), TestWorlds.tuning(), 0, teams));
        boolean fits = n >= least && n <= most;
        assertEquals(fits, problems.isEmpty(), mode + " with " + n + ": " + problems);
      }
    }
    // Alone: every mode but Erövra flaggan and Boll, which are played by two teams.
    for (String mode : List.of(MatchSetup.BATTLE, MatchSetup.COLLECT, MatchSetup.HOLD)) {
      assertEquals(
          List.of(),
          Simulations.check(
              TestWorlds.teamMatch(
                  level, mode, TestWorlds.modernFor(60), TestWorlds.tuning(), 0, 0, 1, 2)),
          mode + " alone");
    }
    for (String mode : List.of(MatchSetup.FLAG, MatchSetup.BALL)) {
      assertTrue(
          Simulations.check(
                  TestWorlds.teamMatch(
                      level, mode, TestWorlds.modernFor(60), TestWorlds.tuning(), 0, 0, 1, 2))
              .stream()
              .anyMatch(p -> p.contains("two teams")),
          mode + " is for two teams");
    }
    // A team mode without a time limit would not end: refused (FX_R09.03).
    assertTrue(
        Simulations.check(
                TestWorlds.teamMatch(
                    level, MatchSetup.BATTLE, TestWorlds.modern(), TestWorlds.tuning(), 0, 0, 1))
            .stream()
            .anyMatch(p -> p.contains("time limit")));
  }

  @Test
  @Krav("FX_R07.13")
  void aBallCrushedByAMovingBodyIsPutBackAtHomeWhenThePlaceIsClear() {
    // The ball lies in a pocket against a wall, in the path of a moon going round (6000, 6000) at
    // 120 e/s: the moon closes the pocket and crushes it (as ContactTest's stone). Lost so, it is
    // put back at home once the moon has passed.
    LevelDef level =
        TestWorlds.level(12_000, 12_000)
            .modes(LevelDef.MODE_BALL)
            .box("wall", 8152, 3000, 8153, 9000)
            .box("above", 8100, 6010, 8152, 6020)
            .box("below", 8100, 5980, 8152, 5990)
            .orbiting("moon", 150, 0, 900, 6000, 6000, 2000, 2 * StrictMath.PI * 2000 / 120, -20)
            .base("mal-a", 2000, 2000, 80, 0)
            .base("mal-b", 10_000, 10_000, 80, 1)
            .ball("boll", 8146, 6000, 6, 40)
            .spawn(1000, 1000, 0, 0)
            .spawn(11_000, 11_000, 180, 1)
            .build();
    Simulation sim =
        Simulations.create(
            TestWorlds.teamMatch(
                level, MatchSetup.BALL, TestWorlds.modernFor(60), TestWorlds.tuning(), 0, 0, 1));
    boolean crushed = false;
    boolean gone = false;
    SimEvent.ObjectReset back = null;
    for (int t = 0; t < 120 * 25 && back == null; t++) {
      List<SimEvent> events = step(sim, List.of(), PlayerInput.NONE, PlayerInput.NONE);
      crushed |=
          events.stream()
              .anyMatch(e -> e instanceof SimEvent.Crushed c && c.bodyId().equals("moon"));
      gone |= FlagRuleTest.find(sim, "boll") == null;
      for (SimEvent e : events) {
        if (e instanceof SimEvent.ObjectReset r && r.id().equals("boll")) {
          back = r;
        }
      }
    }
    assertTrue(crushed, "the moon crushed the ball");
    assertTrue(gone, "the crushed ball was taken out");
    assertNotNull(back, "and put back");
    double clear = StrictMath.hypot(sim.view().body(0).x() - 8146, sim.view().body(0).y() - 6000);
    assertTrue(clear >= 150 + 6, "when the moon had left its place: " + clear);
    FreeBodyState b = FlagRuleTest.find(sim, "boll");
    assertEquals(8146, b.x(), 1e-9);
    assertEquals(6000, b.y(), 1e-9);
    assertEquals(0, StrictMath.hypot(b.velocityX(), b.velocityY()), 1e-9);
  }

  @Test
  @Krav("FX_R07.13")
  void aDroppedFlagCrushedByAMovingBodyIsPutBackAtHomeWhenThePlaceIsClear() {
    // The W8 gate's requirements audit, round 2, N3: as the ball above, a flag. The pocket and
    // the moon are the ball's; the moon comes round later. Team 1's ship takes team 0's flag at
    // once, flies toward the pocket and is blown up; the flag drifts on into the pocket, where a
    // zone pulls it against the wall and holds it, until the moon closes the pocket and crushes
    // it. It is put back at home.
    LevelDef level =
        TestWorlds.level(12_000, 12_000)
            .modes(LevelDef.MODE_FLAG)
            .box("wall", 8152, 3000, 8153, 9000)
            .box("above", 8100, 6010, 8152, 6020)
            .box("below", 8100, 5980, 8152, 5990)
            .orbiting("moon", 150, 0, 900, 6000, 6000, 2000, 2 * StrictMath.PI * 2000 / 120, -60)
            .zone("ficka", 8000, 5990, 8152, 6010, new Point(200, 0), 5, new Point(0, 0), 0, false)
            .base("bas-a", 7000, 6000, 80, 0)
            .flag("flagga-a", 7000, 6000, 4, 3, 0)
            .base("bas-b", 2000, 2000, 80, 1)
            .flag("flagga-b", 2000, 2000, 6, 3, 1)
            .spawn(1000, 1000, 0, 0)
            .spawn(7000 + 4 + 6 + 2, 6000, 0, 1)
            .build();
    Simulation sim =
        Simulations.create(
            TestWorlds.teamMatch(
                level,
                MatchSetup.FLAG,
                TestWorlds.modernFor(120),
                TestWorlds.tuningWith(Map.of("respawn.delay", 100.0)),
                0,
                0,
                1));
    PlayerInput forward = new PlayerInput(0f, 1f, 0, Float.NaN);
    for (int t = 0; t < 120; t++) {
      step(sim, List.of(), PlayerInput.NONE, forward);
    }
    assertEquals(1, FlagRuleTest.flag(sim, "flagga-a").carrier(), "ship 1 carries the flag");
    double x1 = sim.view().ship(1).x();
    step(
        sim,
        List.of(new Command.Explode(x1 - 3, 6000, 20_000, 30)),
        PlayerInput.NONE,
        PlayerInput.NONE);
    assertEquals(FlagStatus.Where.DROPPED, FlagRuleTest.flag(sim, "flagga-a").where());
    boolean inPocket = false;
    boolean crushed = false;
    boolean gone = false;
    SimEvent.ObjectReset back = null;
    for (int t = 0; t < 120 * 40 && back == null; t++) {
      List<SimEvent> events = step(sim, List.of(), PlayerInput.NONE, PlayerInput.NONE);
      FreeBodyState f = FlagRuleTest.find(sim, "flagga-a");
      inPocket |= f != null && f.x() > 8100;
      crushed |=
          events.stream()
              .anyMatch(e -> e instanceof SimEvent.Crushed c && c.bodyId().equals("moon"));
      gone |= f == null;
      for (SimEvent e : events) {
        if (e instanceof SimEvent.ObjectReset r && r.id().equals("flagga-a")) {
          back = r;
        }
      }
    }
    assertTrue(inPocket, "the dropped flag lay in the pocket");
    assertTrue(crushed, "the moon crushed the flag");
    assertTrue(gone, "the crushed flag was taken out");
    assertNotNull(back, "and put back");
    FreeBodyState f = FlagRuleTest.find(sim, "flagga-a");
    assertEquals(7000, f.x(), 1e-9);
    assertEquals(6000, f.y(), 1e-9);
    assertTrue(f.anchored(), "it stands anchored at home");
    assertEquals(FlagStatus.Where.HOME, FlagRuleTest.flag(sim, "flagga-a").where());
  }

  @Test
  @Krav({"FX_R07.13", "FX_R09.01.08"})
  void aBallThatLeavesTheFieldIsPutBackAtHome() {
    LevelDef level =
        TestWorlds.level(3000, 2000)
            .modes(LevelDef.MODE_BALL)
            .edge(LevelDef.EDGE_SOFT)
            .base("mal-a", 200, 1000, 80, 0)
            .base("mal-b", 2800, 1000, 80, 1)
            .ball("boll", 1500, 1900, 12, 40)
            .spawn(400, 1000, 0, 0)
            .spawn(2600, 1000, 180, 1)
            .build();
    Simulation sim =
        Simulations.create(
            TestWorlds.teamMatch(
                level, MatchSetup.BALL, TestWorlds.modernFor(60), TestWorlds.tuning(), 0, 0, 1));
    // A blast under the ball throws it up beyond the soft edge.
    List<SimEvent> events =
        new ArrayList<>(
            step(
                sim,
                List.of(new Command.Explode(1500, 1880, 40_000, 100)),
                PlayerInput.NONE,
                PlayerInput.NONE));
    boolean out = false;
    boolean back = false;
    for (int t = 0; t < 120 * 20 && !back; t++) {
      events = step(sim, List.of(), PlayerInput.NONE, PlayerInput.NONE);
      FreeBodyState b = FlagRuleTest.find(sim, "boll");
      out |= b == null || b.y() > 2000;
      back |=
          events.stream()
              .anyMatch(e -> e instanceof SimEvent.ObjectReset r && r.id().equals("boll"));
    }
    assertTrue(out, "the ball went beyond the edge");
    assertTrue(back, "and was put back");
    FreeBodyState b = FlagRuleTest.find(sim, "boll");
    assertEquals(1500, b.x(), 1e-9);
    assertEquals(1900, b.y(), 1e-9);
    assertEquals(List.of(0, 0), sim.view().teams().scores(), "a ball lost scores nothing");
  }
}
