package net.force2dev.fysix2.sim;

import static net.force2dev.fysix2.sim.MissionKit.goal;
import static net.force2dev.fysix2.sim.MissionKit.mission;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.MissionDef;
import net.force2dev.fysix2.format.api.PickupDef;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.format.api.ShipDef;
import net.force2dev.fysix2.sim.api.GoalStatus;
import net.force2dev.fysix2.sim.api.MatchSetup;
import net.force2dev.fysix2.sim.api.MissionStatus;
import net.force2dev.fysix2.sim.api.Pilot;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.SimEvent;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.sim.api.Simulations;
import net.force2dev.fysix2.sim.api.TickInput;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * A mission played by two to four players together (FX_R09.12, FX_R09.01.03, docs/adr/0086): the
 * players' slots come first and share one team; a goal or trigger of "the player" is the players'
 * together, met by any of them; each has its own lives, and the mission is lost when none is left;
 * the fuel and the damage are the players' together, and a star's limits on them are the mission's
 * times the players.
 */
class MissionPlayersTest {

  private static final Point NONE = new Point(0, 0);
  private static final PlayerInput UP = new PlayerInput(0f, 1f, 0, Float.NaN);

  /** A mission level with four start points along the floor, pointing up. */
  private static TestWorlds.Builder level() {
    return TestWorlds.level(4000, 3000)
        .modes(LevelDef.MODE_MISSION)
        .box("floor", 0, 0, 4000, 40)
        .spawn(300, 100, 90)
        .spawn(700, 100, 90)
        .spawn(1100, 100, 90)
        .spawn(1500, 100, 90);
  }

  private static TestWorlds.Builder zone(
      TestWorlds.Builder level, String id, double x0, double y0, double x1, double y1) {
    return level.zone(id, x0, y0, x1, y1, NONE, 0, NONE, 0, false);
  }

  /** The match of a mission for some players, all on team 0, each flying the fighter. */
  private static MatchSetup setup(LevelDef level, MissionDef mission, int players) {
    ShipDef fighter = TestWorlds.fighter();
    List<Pilot> pilots = new ArrayList<>();
    for (int i = 0; i < players; i++) {
      pilots.add(Pilot.forMission(mission, fighter, 0));
    }
    return MatchSetup.mission(
        level,
        TestWorlds.tuning(),
        TestWorlds.modern(),
        List.of(TestWorlds.cannon(), TestWorlds.bomb()),
        pilots,
        7L,
        List.of(fighter),
        mission,
        MissionDef.MEDIUM);
  }

  private static MatchSetup with(MatchSetup setup, List<Pilot> pilots) {
    return new MatchSetup(
        setup.level(),
        setup.tuning(),
        setup.rules(),
        setup.weapons(),
        pilots,
        setup.seed(),
        MatchSetup.MISSION,
        setup.ships(),
        setup.mission(),
        setup.difficulty());
  }

  /** Steps a match with each player's input given, the rest idle. */
  private static List<SimEvent> run(Simulation sim, int ticks, PlayerInput... players) {
    List<SimEvent> events = new ArrayList<>();
    for (int t = 0; t < ticks; t++) {
      List<PlayerInput> inputs = new ArrayList<>(List.of(players));
      while (inputs.size() < sim.view().shipCount()) {
        inputs.add(PlayerInput.NONE);
      }
      sim.step(new TickInput(sim.tick(), inputs, List.of()), events::add);
    }
    return events;
  }

  /** Steps until something holds or the mission is over, at most a minute. */
  private static List<SimEvent> runUntil(
      Simulation sim, BooleanSupplier until, PlayerInput... players) {
    List<SimEvent> events = new ArrayList<>();
    for (int t = 0; t < 7200 && !until.getAsBoolean() && !sim.view().mission().over(); t++) {
      events.addAll(run(sim, 1, players));
    }
    return events;
  }

  @Test
  @Krav({"FX_R09.12", "FX_R09.01.03"})
  void aMissionIsForOneToFourPlayersOnOneTeamAsManyAsItsLevelHasStartPointsFor() {
    MissionDef mission = mission().goal(goal("upp", MissionDef.Goal.SURVIVE).seconds(5)).build();
    LevelDef four = level().build();
    for (int n = 1; n <= 4; n++) {
      assertEquals(List.of(), Simulations.check(setup(four, mission, n)), n + " players");
    }
    // Five are too many for a mission, whatever the level holds.
    List<String> five = Simulations.check(setup(level().spawn(1900, 100, 90).build(), mission, 5));
    assertTrue(five.stream().anyMatch(p -> p.contains("one to four players")), five.toString());
    // A level with one start point takes one player.
    LevelDef one = MissionKit.level().build();
    assertEquals(List.of(), Simulations.check(setup(one, mission, 1)));
    List<String> two = Simulations.check(setup(one, mission, 2));
    assertTrue(
        two.stream().anyMatch(p -> p.contains("1 start points but 2 are needed")), two.toString());
    // The players fly together, on the first player's team.
    MatchSetup pair = setup(four, mission, 2);
    List<Pilot> pilots = new ArrayList<>(pair.pilots());
    pilots.set(1, Pilot.forMission(mission, TestWorlds.fighter(), 1));
    List<String> apart = Simulations.check(with(pair, pilots));
    assertTrue(
        apart.stream().anyMatch(p -> p.startsWith("pilots[1]") && p.contains("team")),
        apart.toString());
    // Each flies what the mission starts the players with.
    pilots.set(1, new Pilot(TestWorlds.fighter(), 0, 2));
    List<String> lives = Simulations.check(with(pair, pilots));
    assertTrue(
        lives.stream().anyMatch(p -> p.startsWith("pilots[1]") && p.contains("lives")),
        lives.toString());
  }

  @Test
  @Krav({"FX_R09.12", "FX_R09.01.03"})
  void aGoalOfThePlayerIsReachedByAnyOfThePlayersAndWinsTheMissionForAll() {
    // The zone is above the second start point only.
    LevelDef level = zone(level(), "mål", 600, 300, 800, 500).build();
    MissionDef mission = mission().goal(goal("dit", MissionDef.Goal.REACH).place("mål")).build();
    Simulation sim = Simulations.create(setup(level, mission, 3));
    // Player 1 rises beside it; player 2 rises into it; player 3 stays.
    List<SimEvent> events = runUntil(sim, () -> false, UP, UP, PlayerInput.NONE);
    assertEquals(GoalStatus.State.DONE, MissionKit.state(sim, "dit"));
    assertTrue(sim.view().mission().won());
    assertTrue(sim.view().ship(1).y() > 300 && sim.view().ship(1).y() < 520, "player 2 got there");
    SimEvent.MatchOver over = MissionKit.only(events, SimEvent.MatchOver.class).get(0);
    assertEquals(0, over.winner(), "won for the players' team");
  }

  @Test
  @Krav({"FX_R09.12", "FX_R09.01.03", "FX_R10.03"})
  void eachPlayerHasItsOwnLivesAndTheMissionIsLostWhenNoneIsLeft() {
    // One life each; a deadly floor under a pull, so that a ship that falls is lost.
    LevelDef level = level().uniformGravity(0, -100).deadlyWalls().build();
    MissionDef mission =
        mission().lives(1).goal(goal("upp", MissionDef.Goal.SURVIVE).seconds(60)).build();
    Simulation sim = Simulations.create(setup(level, mission, 2));
    // Player 2 climbs; player 1 falls and is lost, and the mission goes on.
    List<SimEvent> first =
        runUntil(sim, () -> sim.view().status(0).destroyed(), PlayerInput.NONE, UP);
    assertTrue(sim.view().status(0).destroyed());
    assertFalse(sim.view().status(1).destroyed());
    assertTrue(MissionKit.only(first, SimEvent.MatchOver.class).isEmpty());
    run(sim, 120, PlayerInput.NONE, UP);
    assertFalse(sim.view().mission().over(), "one player is still in it");
    assertEquals(0, sim.view().status(0).lives(), "the lost player has no life left");
    // Then player 2 lets go and falls too, and the mission is lost.
    List<SimEvent> events = runUntil(sim, () -> false, PlayerInput.NONE, PlayerInput.NONE);
    assertTrue(sim.view().mission().over());
    assertFalse(sim.view().mission().won());
    assertEquals(-1, MissionKit.only(events, SimEvent.MatchOver.class).get(0).winner());
  }

  @Test
  @Krav({"FX_R09.12", "FX_R10.10"})
  void theFuelIsThePlayersTogetherAndAStarsLimitGrowsWithTheirNumber() {
    // A star asks for at most 1.5 fuel burnt; with two players, for at most 3 together.
    LevelDef level = zone(level().fuel(LevelDef.FUEL_PLENTY), "mål", 0, 1500, 4000, 1600).build();
    MissionDef mission =
        mission().star(0, 1.5, 0).goal(goal("dit", MissionDef.Goal.REACH).place("mål")).build();
    // Two players each burn about a unit, more than the limit for one together.
    Simulation two = Simulations.create(setup(level, mission, 2));
    double[] burnt = {0, 0};
    while (!two.view().mission().over() && two.tick() < 7200) {
      double[] before = {two.view().status(0).fuel(), two.view().status(1).fuel()};
      run(two, 1, burnt[0] < 1 ? UP : PlayerInput.NONE, burnt[1] < 1 ? UP : PlayerInput.NONE);
      burnt[0] += before[0] - two.view().status(0).fuel();
      burnt[1] += before[1] - two.view().status(1).fuel();
    }
    MissionStatus end = two.view().mission();
    assertTrue(end.won(), end.goals().toString());
    assertEquals(burnt[0] + burnt[1], end.fuel(), 1e-9, "the fuel burnt by both");
    assertTrue(end.fuel() > 1.5 && end.fuel() <= 3, "beyond one player's limit: " + end.fuel());
    assertEquals(1, end.stars(), "within the limit for two");
    // One player burning as much alone is beyond the star's limit.
    Simulation one = Simulations.create(setup(level, mission, 1));
    double alone = 0;
    while (!one.view().mission().over() && one.tick() < 7200) {
      double before = one.view().status(0).fuel();
      run(one, 1, alone < 2 ? UP : PlayerInput.NONE);
      alone += before - one.view().status(0).fuel();
    }
    assertTrue(one.view().mission().won());
    assertTrue(one.view().mission().fuel() > 1.5, "fuel " + one.view().mission().fuel());
    assertEquals(0, one.view().mission().stars());
  }

  @Test
  @Krav({"FX_R09.12", "FX_R10.10"})
  void theDamageIsThePlayersTogetherAndAStarsLimitGrowsWithTheirNumber() {
    // A star asks for at most 30 points of damage; the mission is won by holding out 2 seconds in
    // a zone over both start points that hurts 12.5 points a second.
    MissionDef mission =
        mission().star(0, 0, 30).goal(goal("upp", MissionDef.Goal.SURVIVE).seconds(2)).build();
    LevelDef level = level().zone("het", 0, 40, 1000, 400, NONE, 0, NONE, 12.5, false).build();
    Simulation sim = Simulations.create(setup(level, mission, 2));
    List<SimEvent> events = runUntil(sim, () -> false, PlayerInput.NONE, PlayerInput.NONE);
    double[] hurt = {0, 0};
    for (SimEvent.Damaged damaged : MissionKit.only(events, SimEvent.Damaged.class)) {
      hurt[damaged.slot()] += damaged.shieldLoss() + damaged.hullLoss();
    }
    assertTrue(hurt[0] > 0 && hurt[1] > 0, "both were hurt: " + hurt[0] + ", " + hurt[1]);
    MissionStatus end = sim.view().mission();
    assertEquals(hurt[0] + hurt[1], end.damage(), 1e-9, "the damage both took");
    assertTrue(end.won());
    assertTrue(end.damage() > 30 && end.damage() <= 60, "damage " + end.damage());
    assertEquals(1, end.stars(), "within the limit for two, 60");
  }

  @Test
  @Krav({"FX_R09.12", "FX_R10.02.05"})
  void aPickupIsTheTeamsAndIsBroughtHomeOnlyByThePlayerWhoHoldsIt() {
    MissionDef mission =
        mission().goal(goal("hem", MissionDef.Goal.COLLECT).place("bas").count(1)).build();
    // The crystal lies above player 1, the base above player 2: each rises through its own.
    LevelDef apart = zone(level().pickup(crystal(300, 400)), "bas", 600, 800, 800, 1000).build();
    Simulation sim = Simulations.create(setup(apart, mission, 2));
    runUntil(sim, () -> sim.view().ship(1).y() > 1100, UP, UP);
    assertEquals(List.of("kristall"), sim.view().mission().held(), "held by the players");
    assertEquals(
        GoalStatus.State.PENDING,
        MissionKit.state(sim, "hem"),
        "player 2 went through the base holding nothing");
    // The crystal and the base above player 2: it brings home what it took.
    LevelDef together = zone(level().pickup(crystal(700, 400)), "bas", 600, 800, 800, 1000).build();
    Simulation home = Simulations.create(setup(together, mission, 2));
    runUntil(home, () -> home.view().ship(1).y() > 1100, PlayerInput.NONE, UP);
    assertEquals(GoalStatus.State.DONE, MissionKit.state(home, "hem"));
    assertTrue(home.view().mission().won());
  }

  @Test
  @Krav({"FX_R09.12", "FX_R10.02.05", "FX_R10.04.37"})
  void whatAShipHoldsIsLostWithItAndOnlyItsOwnLoadIsLost() {
    // The W8 gate's mission review, D1 (docs/adr/0091): Samlaren counted what was on board for
    // all its players at once, so a teammate's empty crash lost the mission, and a ship that the
    // giant took came back at the base with its crystals. Now what a player's ship holds and has
    // not brought home is lost with that ship, and nothing else is.
    MissionDef mission =
        mission()
            .counters("förlorade")
            .goal(goal("hem", MissionDef.Goal.COLLECT).place("bas").count(1))
            .event(
                MissionKit.on(
                    "lasten förlorad",
                    MissionKit.lost(""),
                    List.of(),
                    true,
                    0,
                    MissionKit.counter("förlorade", "add", 1)))
            .build();
    // A deadly floor under a pull; the crystal above player 1, whose start point is in the base.
    // A spare lies far out of the way, so that the goal can still be reached when one is lost.
    LevelDef level =
        zone(level().pickup(crystal(300, 400)).pickup(spare()), "bas", 200, 50, 400, 300)
            .uniformGravity(0, -100)
            .deadlyWalls()
            .build();
    Simulation sim = Simulations.create(setup(level, mission, 2));
    runUntil(sim, () -> !sim.view().mission().held().isEmpty(), UP, UP);
    assertEquals(List.of("kristall"), sim.view().mission().held(), "player 1 took it");
    // Player 2, holding nothing, falls onto the floor while player 1 climbs with the crystal.
    runUntil(sim, () -> sim.view().status(1).destroyed(), UP, PlayerInput.NONE);
    assertTrue(sim.view().status(1).destroyed(), "player 2 was lost");
    assertEquals(List.of(0), sim.view().mission().counters(), "nothing was lost with it");
    assertEquals(List.of("kristall"), sim.view().mission().held(), "player 1 still holds it");
    // Player 1 falls with it: the crystal is lost with the ship, and it does not come home when
    // the ship comes back at its start point in the base.
    runUntil(sim, () -> sim.view().status(0).destroyed(), PlayerInput.NONE, UP);
    assertTrue(sim.view().status(0).destroyed(), "player 1 was lost");
    assertEquals(List.of(1), sim.view().mission().counters(), "the crystal was lost with it");
    assertEquals(List.of(), sim.view().mission().held());
    runUntil(sim, () -> !sim.view().status(0).destroyed(), UP, UP);
    run(sim, 30, PlayerInput.NONE, UP);
    assertFalse(sim.view().status(0).destroyed(), "player 1 is back");
    assertEquals(GoalStatus.State.PENDING, MissionKit.state(sim, "hem"), "brought nothing home");
    assertFalse(sim.view().mission().over());
  }

  private static PickupDef crystal(double x, double y) {
    return new PickupDef("kristall", x, y, 1, 0, "", 0, 1, 1);
  }

  /** A crystal far up in a corner, out of the way of the ships that climb and fall. */
  private static PickupDef spare() {
    return new PickupDef("reserv", 3800, 2800, 1, 0, "", 0, 1, 1);
  }

  @Test
  @Krav({"FX_R10.02.05", "FX_R10.03"})
  void aGoalToCollectThatALostLoadLeavesShortFailsAndOnlyThen() {
    // The full check's chaos run (docs/adr/0097): a goal that needed every crystal of the level
    // went on after one was lost with the ship that held it, neither won nor lost, for ever. Now
    // a goal to collect fails, and a required one loses the mission, when fewer pickups than it
    // asks for can still count; while enough are left, it goes on.
    MissionDef mission =
        mission().goal(goal("hem", MissionDef.Goal.COLLECT).place("bas").count(1)).build();
    for (boolean spare : new boolean[] {true, false}) {
      TestWorlds.Builder pickups = level().pickup(crystal(300, 400));
      LevelDef level =
          zone(spare ? pickups.pickup(spare()) : pickups, "bas", 200, 50, 400, 300)
              .uniformGravity(0, -100)
              .deadlyWalls()
              .build();
      Simulation sim = Simulations.create(setup(level, mission, 1));
      runUntil(sim, () -> !sim.view().mission().held().isEmpty(), UP);
      assertEquals(List.of("kristall"), sim.view().mission().held(), "the player took it");
      // It climbs on into the deadly ceiling, never back through the base.
      List<SimEvent> fall = runUntil(sim, () -> sim.view().status(0).destroyed(), UP);
      assertTrue(sim.view().status(0).destroyed(), "the player struck the ceiling with it");
      assertEquals(List.of(), sim.view().mission().held(), "it was lost with the ship");
      if (spare) {
        run(sim, 120, PlayerInput.NONE);
        assertEquals(GoalStatus.State.PENDING, MissionKit.state(sim, "hem"), "the spare is left");
        assertFalse(sim.view().mission().over(), "a spare left: the mission goes on");
      } else {
        fall.addAll(run(sim, 1, PlayerInput.NONE));
        assertEquals(GoalStatus.State.FAILED, MissionKit.state(sim, "hem"), "none is left");
        assertTrue(sim.view().mission().over(), "the mission ends, not locked");
        assertFalse(sim.view().mission().won(), "lost");
        assertTrue(
            fall.stream()
                .anyMatch(
                    e ->
                        e instanceof SimEvent.GoalChanged changed
                            && changed.goal().equals("hem")
                            && changed.state() == GoalStatus.State.FAILED
                            && changed.shown()),
            "the player is told the goal failed");
      }
    }
  }

  @Test
  @Krav({"FX_R09.12", "FX_R10.04.11"})
  void aTriggerOfThePlayerIsSetOffByAnyOfThem() {
    // Counted each time a player is destroyed; the first over the deadly floor falls.
    LevelDef level = level().uniformGravity(0, -100).deadlyWalls().build();
    MissionDef mission =
        mission()
            .counters("förlorade")
            .goal(goal("upp", MissionDef.Goal.SURVIVE).seconds(60))
            .event(
                MissionKit.on(
                    "förlust",
                    MissionKit.playerDestroyed(),
                    List.of(),
                    true,
                    0,
                    MissionKit.counter("förlorade", "add", 1)))
            .build();
    Simulation sim = Simulations.create(setup(level, mission, 2));
    runUntil(sim, () -> sim.view().status(1).destroyed(), UP, PlayerInput.NONE);
    assertTrue(sim.view().status(1).destroyed(), "player 2 fell");
    assertFalse(sim.view().status(0).destroyed(), "player 1 climbs");
    assertEquals(List.of(1), sim.view().mission().counters());
  }

  @Test
  @Krav({"FX_R09.12", "FX_R10.09"})
  void aCheckpointIsEveryPlayersPlaceToComeBackAt() {
    LevelDef level = level().uniformGravity(0, -100).deadlyWalls().build();
    MissionDef mission =
        mission()
            .goal(goal("upp", MissionDef.Goal.SURVIVE).seconds(60))
            .event(
                MissionKit.on("spara", MissionKit.start(), MissionKit.checkpoint(2000, 1500, 90)))
            .build();
    Simulation sim = Simulations.create(setup(level, mission, 2));
    // Player 2 falls onto the deadly floor and comes back.
    List<SimEvent> events =
        runUntil(sim, () -> sim.view().status(1).destroyed(), UP, PlayerInput.NONE);
    events.addAll(runUntil(sim, () -> !sim.view().status(1).destroyed(), UP, PlayerInput.NONE));
    List<SimEvent.Respawned> back = MissionKit.only(events, SimEvent.Respawned.class);
    assertEquals(1, back.size(), back.toString());
    assertEquals(1, back.get(0).slot());
    assertEquals(2000, back.get(0).x(), 1e-9, "player 2 came back at the checkpoint");
    assertEquals(1500, back.get(0).y(), 1e-9);
  }
}
