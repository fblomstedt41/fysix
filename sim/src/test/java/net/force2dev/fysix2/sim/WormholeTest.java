package net.force2dev.fysix2.sim;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.MissionDef;
import net.force2dev.fysix2.format.api.WormholeDef;
import net.force2dev.fysix2.sim.api.Command;
import net.force2dev.fysix2.sim.api.FreeBodyState;
import net.force2dev.fysix2.sim.api.GoalStatus;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.ShipState;
import net.force2dev.fysix2.sim.api.ShotState;
import net.force2dev.fysix2.sim.api.SimEvent;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.sim.api.Simulations;
import net.force2dev.fysix2.sim.api.TickInput;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * Wormholes (FX_R07.03.15, docs/adr/0115): what reaches a mouth comes out at its pair, where its
 * straight line would have left the mouth, scaled to the pair's size, with the velocity it had.
 */
class WormholeTest {

  private static final double ROOT = Math.sqrt(40 * 40 - 10 * 10);

  /** A mouth of radius 40 at (1000, 1000) and its pair of radius 20 at (3000, 2500). */
  private static TestWorlds.Builder pair() {
    return TestWorlds.level(4000, 4000)
        .wormhole("in", 1000, 1000, 40, "ut")
        .wormhole("ut", 3000, 2500, 20, "in");
  }

  private static List<SimEvent> run(Simulation sim, int ticks, PlayerInput first) {
    List<SimEvent> events = new ArrayList<>();
    for (int t = 0; t < ticks; t++) {
      List<PlayerInput> inputs = new ArrayList<>();
      inputs.add(first);
      for (int i = 1; i < sim.view().shipCount(); i++) {
        inputs.add(PlayerInput.NONE);
      }
      sim.step(new TickInput(sim.tick(), inputs, List.of()), events::add);
    }
    return events;
  }

  private static List<SimEvent.WentThrough> through(List<SimEvent> events) {
    return events.stream()
        .filter(SimEvent.WentThrough.class::isInstance)
        .map(SimEvent.WentThrough.class::cast)
        .toList();
  }

  /** A stone 10 e above the mouth's centre line, 200 e west of the centre, flying east at 200. */
  private static Simulation stone() {
    LevelDef level = pair().spawn(500, 3500, 0).free("sten", 800, 1010, 200, 0, 5, 2).build();
    return Simulations.create(level, TestWorlds.tuning(), 1);
  }

  @Test
  @Krav("FX_R07.03.15")
  void aStoneThatReachesAMouthComesOutAtItsPairWithItsVelocityAndGoesOn() {
    Simulation sim = stone();
    List<SimEvent> events = run(sim, 120, PlayerInput.NONE);
    List<SimEvent.WentThrough> passed = through(events);
    assertEquals(1, passed.size(), "once, and not back again: " + passed);
    SimEvent.WentThrough pass = passed.get(0);
    assertEquals(SimEvent.Mover.FREE_BODY, pass.mover());
    assertEquals("in", pass.mouth());
    assertEquals("ut", pass.pair());
    FreeBodyState after = sim.view().freeBody(0);
    assertEquals(200, after.velocityX(), 1e-9, "the speed it had");
    assertEquals(0, after.velocityY(), 1e-9);
    // It met the rim 200 - ROOT e on, and comes out where its line leaves the mouth, (ROOT, 10)
    // from the centre, at half the size: (ROOT / 2, 5) from the pair's. In 1 s it went 200 e.
    double gone = 200 - ROOT;
    assertEquals(3000 + ROOT / 2 + (200 - gone), after.x(), 1e-6);
    assertEquals(2505, after.y(), 1e-6);
    assertEquals(3000 + ROOT / 2, pass.toX() - (pass.fromX() - (1000 - ROOT)), 1e-6);
  }

  @Test
  @Krav("FX_R07.03.15")
  void theSamePassageComesOutTheSameEachTime() {
    Simulation first = stone();
    Simulation second = stone();
    run(first, 120, PlayerInput.NONE);
    run(second, 120, PlayerInput.NONE);
    assertEquals(first.view().freeBody(0), second.view().freeBody(0));
    assertEquals(first.stateHash(), second.stateHash());
  }

  @Test
  @Krav("FX_R07.03.15")
  void aShipThatFliesIntoAMouthComesOutAtItsPairAtTheSpeedItHad() {
    Simulation sim =
        Simulations.create(
            TestWorlds.match(
                pair().spawn(800, 1000, 0).spawn(3800, 300, 180).build(),
                TestWorlds.modern(),
                TestWorlds.fighter(),
                TestWorlds.fighter()));
    run(sim, 60, TestWorlds.thrust());
    ShipState before = sim.view().ship(0);
    assertTrue(before.x() < 960, "not there yet: " + before);
    List<SimEvent.WentThrough> passed = through(run(sim, 360, PlayerInput.NONE));
    assertEquals(1, passed.size(), passed.toString());
    assertEquals(SimEvent.Mover.SHIP, passed.get(0).mover());
    assertEquals(0, passed.get(0).moverIndex());
    ShipState after = sim.view().ship(0);
    assertEquals(before.velocityX(), after.velocityX(), 1e-9);
    assertEquals(before.velocityY(), after.velocityY(), 1e-9);
    assertEquals(2500, after.y(), 1e-6, "on the pair's centre line");
    assertTrue(after.x() > 3020, "beyond the pair: " + after);
  }

  @Test
  @Krav("FX_R07.03.15")
  void aShotPassesTooWithNoEvent() {
    Simulation sim =
        Simulations.create(
            TestWorlds.match(
                pair().spawn(900, 1000, 0).spawn(3800, 300, 180).build(),
                TestWorlds.modern(),
                TestWorlds.fighter(),
                TestWorlds.fighter()));
    List<SimEvent> events =
        run(sim, 1, new PlayerInput(0f, 0f, PlayerInput.BUTTON_FIRE, Float.NaN));
    boolean seen = false;
    for (int t = 0; t < 240 && !seen; t++) {
      events.addAll(run(sim, 1, PlayerInput.NONE));
      for (int s = 0; s < sim.view().shotCount(); s++) {
        ShotState shot = sim.view().shot(s);
        seen |= shot.x() > 3000 && Math.abs(shot.y() - 2500) < 1e-6 && shot.velocityX() > 0;
      }
    }
    assertTrue(seen, "a shot came out east of the pair, on its centre line");
    assertEquals(List.of(), through(events));
  }

  @Test
  @Krav("FX_R07.03.15")
  void aTetherDoesNotReachThroughAWormholeButSnaps() {
    Simulation sim =
        Simulations.create(
            TestWorlds.match(
                TestWorlds.level(4000, 4000)
                    .wormhole("in", 1000, 1300, 30, "ut")
                    .wormhole("ut", 3000, 2000, 30, "in")
                    .cargo("låda", 1000, 950, 6, 5, 1)
                    .spawn(1000, 1000, 90)
                    .spawn(3800, 300, 180)
                    .build(),
                TestWorlds.modern(),
                TestWorlds.fighter(),
                TestWorlds.fighter()));
    PlayerInput up = new PlayerInput(0f, 1f, PlayerInput.BUTTON_TETHER, Float.NaN);
    List<SimEvent> events = run(sim, 360, up);
    List<SimEvent.WentThrough> passed = through(events);
    assertTrue(!passed.isEmpty(), "the ship went through");
    long when = passed.get(0).tick();
    List<SimEvent.TetherReleased> snapped =
        events.stream()
            .filter(SimEvent.TetherReleased.class::isInstance)
            .map(SimEvent.TetherReleased.class::cast)
            .toList();
    assertEquals(1, snapped.size(), snapped.toString());
    assertEquals(when, snapped.get(0).tick());
    assertTrue(snapped.get(0).broke());
    assertEquals("låda", snapped.get(0).cargo());
    assertEquals(List.of(), sim.view().tethers());
  }

  @Test
  @Krav({"FX_R07.03.15", "FX_R07.09"})
  void aMouthWithoutRoomForAShipRoundItIsAnError() {
    TestWorlds.Builder base =
        TestWorlds.level(4000, 4000)
            .box("block", 1000, 1000, 1400, 1400)
            .body("planet", 3000, 3000, 300, 250, 1500)
            .spawn(500, 500, 0);
    LevelDef clear =
        TestWorlds.withWormholes(
            base.build(),
            List.of(
                new WormholeDef("in", 500, 2000, 40, "ut"),
                new WormholeDef("ut", 2000, 500, 40, "in")));
    assertEquals(List.of(), Simulations.check(clear, TestWorlds.tuning(), 1));
    // 40 e and a ship's 6 from the block's edge at x 1000 is touching it.
    LevelDef wall =
        TestWorlds.withWormholes(
            base.build(),
            List.of(
                new WormholeDef("in", 955, 1200, 40, "ut"),
                new WormholeDef("ut", 2000, 500, 40, "in")));
    List<String> problems = Simulations.check(wall, TestWorlds.tuning(), 1);
    assertEquals(1, problems.size(), problems.toString());
    assertTrue(
        problems.get(0).contains("wormholes[in]: inside or touching a wall"), problems.get(0));
    LevelDef body =
        TestWorlds.withWormholes(
            base.build(),
            List.of(
                new WormholeDef("in", 500, 2000, 40, "ut"),
                new WormholeDef("ut", 3000, 2680, 40, "in")));
    problems = Simulations.check(body, TestWorlds.tuning(), 1);
    assertEquals(1, problems.size(), problems.toString());
    assertTrue(
        problems.get(0).contains("wormholes[ut]: inside the body 'planet'"), problems.get(0));
  }

  @Test
  @Krav("FX_R07.03.15")
  void aMouthThatLeadsNowhereOrNotBackIsAnErrorThatNamesIt() {
    LevelDef base = TestWorlds.level(4000, 4000).spawn(500, 500, 0).build();
    List<List<String>> found = new ArrayList<>();
    for (List<WormholeDef> mouths :
        List.of(
            List.of(new WormholeDef("in", 500, 2000, 40, "")),
            List.of(new WormholeDef("in", 500, 2000, 40, "in")),
            List.of(
                new WormholeDef("a", 500, 2000, 40, "b"),
                new WormholeDef("b", 2000, 500, 40, "c"),
                new WormholeDef("c", 2000, 2000, 40, "b")))) {
      found.add(Simulations.check(TestWorlds.withWormholes(base, mouths), TestWorlds.tuning(), 1));
    }
    assertEquals(List.of("wormholes[in].pair: no mouth named ''"), found.get(0));
    assertEquals(
        List.of("wormholes[in].pair: a mouth leads to another mouth, not to itself"), found.get(1));
    assertEquals(List.of("wormholes[a].pair: 'b' leads to 'c', not back"), found.get(2));
  }

  @Test
  @Krav("FX_R07.03.15")
  void aStoneThatGoesInAtASlantComesOutOnItsLineAtThePairsSize() {
    // East and north at 45 degrees, on a line 10 e to the right of the mouth's centre.
    double ux = Math.sqrt(0.5);
    double uy = Math.sqrt(0.5);
    double ox = 10 * uy;
    double oy = -10 * ux;
    double startX = 1000 + ox - 200 * ux;
    double startY = 1000 + oy - 200 * uy;
    LevelDef level =
        pair().spawn(500, 3500, 0).free("sten", startX, startY, 200 * ux, 200 * uy, 5, 2).build();
    Simulation sim = Simulations.create(level, TestWorlds.tuning(), 1);
    assertEquals(1, through(run(sim, 120, PlayerInput.NONE)).size());
    // In at the rim, out where the line leaves the circle, at half the size; in 1 s it went
    // 200 e, of which 200 - ROOT before the rim.
    FreeBodyState after = sim.view().freeBody(0);
    double on = 200 - (200 - ROOT);
    assertEquals(3000 + (ox + ROOT * ux) / 2 + on * ux, after.x(), 1e-6);
    assertEquals(2500 + (oy + ROOT * uy) / 2 + on * uy, after.y(), 1e-6);
    assertEquals(200 * ux, after.velocityX(), 1e-9);
    assertEquals(200 * uy, after.velocityY(), 1e-9);
  }

  @Test
  @Krav("FX_R07.03.15")
  void aStoneThatStartsInAMouthLeavesItWithoutPassing() {
    LevelDef level = pair().spawn(500, 3500, 0).free("sten", 1000, 1000, 200, 0, 5, 2).build();
    Simulation sim = Simulations.create(level, TestWorlds.tuning(), 1);
    assertEquals(List.of(), through(run(sim, 120, PlayerInput.NONE)));
    assertEquals(1200, sim.view().freeBody(0).x(), 1e-6);
  }

  @Test
  void aFastStoneComesOutAtAPairBesideAWallAndStopsAtItsRim() {
    // The pair's east rim at x 3020; a wall 7 e beyond it, as near as the level's check allows.
    LevelDef level =
        pair()
            .box("vägg", 3027, 2000, 3200, 3000)
            .spawn(500, 3500, 0)
            .free("sten", 700, 1000, 1500, 0, 5, 2)
            .build();
    assertEquals(List.of(), Simulations.check(level, TestWorlds.tuning(), 1));
    Simulation sim = Simulations.create(level, TestWorlds.tuning(), 1);
    List<SimEvent.WentThrough> passed = through(run(sim, 60, PlayerInput.NONE));
    // It passes, and comes out between the rim and the wall; it may bounce back in afterwards.
    assertTrue(!passed.isEmpty(), "at 1500 e/s it still passes");
    assertEquals("in", passed.get(0).mouth());
    assertTrue(passed.get(0).toX() >= 3020 - 1e-9 && passed.get(0).toX() <= 3022 + 1e-9);
  }

  @Test
  void aShotFiredAtAMouthsRimHasNotFlownAStepAndDoesNotPassAsItIsFired() {
    // A ship just west of the mouth's rim fires east. Where its shot is fired in the mouth, it has
    // not come to the mouth from outside: it leaves it on the far side without passing. Tried at
    // every place from 20 e out to the rim; at least one fires into the mouth.
    int inside = 0;
    for (int x = 940; x <= 960; x++) {
      Simulation sim =
          Simulations.create(
              TestWorlds.match(
                  pair().spawn(x, 1000, 0).spawn(3800, 300, 180).build(),
                  TestWorlds.modern(),
                  TestWorlds.fighter(),
                  TestWorlds.fighter()));
      run(sim, 1, new PlayerInput(0f, 0f, PlayerInput.BUTTON_FIRE, Float.NaN));
      ShotState fired = sim.view().shot(0);
      if (Math.hypot(fired.x() - 1000, fired.y() - 1000) > 40) {
        // Fired outside the mouth, it may fly into it and pass.
        continue;
      }
      inside++;
      for (int t = 0; t < 30; t++) {
        for (int s = 0; s < sim.view().shotCount(); s++) {
          assertTrue(sim.view().shot(s).x() < 2000, x + ": not at the pair: " + sim.view().shot(s));
        }
        run(sim, 1, PlayerInput.NONE);
      }
    }
    assertTrue(inside > 0, "some shot is fired in the mouth");
  }

  @Test
  void aMouthThatReachesOverTheFieldsEdgeIsAnError() {
    double[][] overEdges = {{20, 2000}, {3980, 2000}, {2000, 20}, {2000, 3980}};
    for (String edge : List.of(LevelDef.EDGE_WALL, LevelDef.EDGE_WRAP)) {
      for (double[] at : overEdges) {
        List<String> problems =
            Simulations.check(edgeMouth(edge, at[0], at[1]), TestWorlds.tuning(), 1);
        assertTrue(
            problems.contains("wormholes[in]: reaches over the field's edge"),
            edge + " " + at[0] + "," + at[1] + problems);
      }
    }
    // A ship's room clear of the edge is enough by a wall; across a wrapping seam a step more is
    // needed, or what comes over the seam lands inside the mouth (flight-lab review, R2-B1).
    double room = 30 + 6 + 1;
    for (double[] at :
        new double[][] {{room, 2000}, {4000 - room, 2000}, {2000, room}, {2000, 4000 - room}}) {
      assertEquals(
          List.of(),
          Simulations.check(edgeMouth(LevelDef.EDGE_WALL, at[0], at[1]), TestWorlds.tuning(), 1),
          "by a wall: " + at[0] + "," + at[1]);
      assertTrue(
          Simulations.check(edgeMouth(LevelDef.EDGE_WRAP, at[0], at[1]), TestWorlds.tuning(), 1)
              .contains("wormholes[in]: reaches over the field's edge"),
          "by a seam: " + at[0] + "," + at[1]);
    }
  }

  /** A mouth "in" of radius 30 at a place, its pair in the middle of a 4000 field. */
  private static LevelDef edgeMouth(String edge, double x, double y) {
    return TestWorlds.level(4000, 4000)
        .edge(edge)
        .spawn(500, 500, 0)
        .wormhole("in", x, y, 30, "ut")
        .wormhole("ut", 2000, 2000, 30, "in")
        .build();
  }

  @Test
  void aStraightFlightThroughAPairAroundABodyIsNoSling() {
    // A sling body, and a pair on either side of it in its near zone: a ship flies straight in at
    // one and out at the other, half way round the body without flying round it.
    LevelDef level =
        TestWorlds.level(40_000, 40_000)
            .body("giant", 20_000, 20_000, 500, 250, 4000, 0.15)
            .spawn(14_000, 20_900, 0)
            .wormhole("in", 19_000, 20_900, 120, "ut")
            .wormhole("ut", 21_000, 19_100, 120, "in")
            .build();
    Simulation sim = Simulations.create(level, TestWorlds.tuning(), 1);
    List<SimEvent> events = new ArrayList<>(TestWorlds.run(sim, 180, TestWorlds.thrust()));
    events.addAll(TestWorlds.run(sim, 120 * 40, PlayerInput.NONE));
    assertEquals(1, through(events).size());
    for (SimEvent event : events) {
      if (event instanceof SimEvent.SlingBonus bonus) {
        assertTrue(bonus.sweptDegrees() < 10, "only what it flew after it came out: " + bonus);
      }
      // Nor is it an aerobatic sling or lap (FX_R13.05).
      assertFalse(event instanceof SimEvent.Aerobatics, event.toString());
    }
  }

  /** The giant and the pair round it, in a mission level, the ship heading east at the pair. */
  private static TestWorlds.Builder roundTheGiant() {
    return TestWorlds.level(40_000, 40_000)
        .modes(LevelDef.MODE_MISSION)
        .body("giant", 20_000, 20_000, 500, 250, 4000, 0.15)
        .spawn(14_000, 20_900, 0)
        .wormhole("in", 19_000, 20_900, 120, "ut")
        .wormhole("ut", 21_000, 19_100, 120, "in");
  }

  @Test
  void aStraightFlightThroughAPairAroundABodyIsNoMissionSlingOrLap() {
    Simulation sim =
        MissionKit.play(
            roundTheGiant().build(),
            MissionKit.mission()
                .goal(MissionKit.goal("sling", MissionDef.Goal.AEROBATICS).sling("giant"))
                .goal(MissionKit.goal("lap", MissionDef.Goal.AEROBATICS).laps("giant", 1))
                .build());
    List<SimEvent> events = new ArrayList<>(MissionKit.run(sim, 180, TestWorlds.thrust()));
    events.addAll(MissionKit.coast(sim, 120 * 40));
    assertEquals(1, through(events).size());
    assertEquals(GoalStatus.State.PENDING, MissionKit.state(sim, "sling"));
    assertEquals(GoalStatus.State.PENDING, MissionKit.state(sim, "lap"));
  }

  @Test
  void aGateBetweenAPairsMouthsIsNotPassedByGoingThrough() {
    // The gate stands on the straight line from one mouth to the other, the way the ship goes; the
    // field is wide enough that the jump is not taken for one across a wrapping edge.
    Simulation sim =
        MissionKit.play(
            TestWorlds.level(8000, 4000)
                .modes(LevelDef.MODE_MISSION)
                .wormhole("in", 1000, 1000, 40, "ut")
                .wormhole("ut", 3000, 1000, 40, "in")
                .gate("gate", 1, 2000, 1000, 0, 200)
                .spawn(800, 1000, 0)
                .build(),
            MissionKit.mission()
                .goal(MissionKit.goal("g", MissionDef.Goal.REACH).place("gate"))
                .build());
    List<SimEvent> events = new ArrayList<>(MissionKit.run(sim, 60, TestWorlds.thrust()));
    events.addAll(MissionKit.coast(sim, 360));
    assertEquals(1, through(events).size());
    assertTrue(sim.view().ship(0).x() > 3040, "out beyond the pair: " + sim.view().ship(0));
    assertEquals(GoalStatus.State.PENDING, MissionKit.state(sim, "g"));
  }

  @Test
  void aStoneHeldByATetherSnapsItWhenItGoesThrough() {
    // A ship holds a cargo; a blast below the cargo throws it down into a mouth beside the ship.
    Simulation sim =
        Simulations.create(
            TestWorlds.match(
                TestWorlds.level(4000, 4000)
                    .wormhole("in", 950, 950, 20, "ut")
                    .wormhole("ut", 3000, 3000, 20, "in")
                    .cargo("låda", 950, 1000, 6, 5, 0)
                    .spawn(1000, 1000, 90)
                    .spawn(3800, 300, 180)
                    .build(),
                TestWorlds.modern(),
                TestWorlds.fighter(),
                TestWorlds.fighter()));
    run(sim, 1, new PlayerInput(0f, 0f, PlayerInput.BUTTON_TETHER, Float.NaN));
    assertEquals(1, sim.view().tethers().size(), "hooked");
    List<SimEvent> events = new ArrayList<>();
    List<PlayerInput> idle = List.of(PlayerInput.NONE, PlayerInput.NONE);
    sim.step(
        new TickInput(sim.tick(), idle, List.of(new Command.Explode(950, 1060, 300, 200))),
        events::add);
    events.addAll(run(sim, 120, PlayerInput.NONE));
    List<SimEvent.WentThrough> passed = through(events);
    assertEquals(1, passed.size(), passed.toString());
    assertEquals(SimEvent.Mover.FREE_BODY, passed.get(0).mover());
    List<SimEvent.TetherReleased> snapped =
        events.stream()
            .filter(SimEvent.TetherReleased.class::isInstance)
            .map(SimEvent.TetherReleased.class::cast)
            .toList();
    assertEquals(1, snapped.size(), snapped.toString());
    assertEquals(passed.get(0).tick(), snapped.get(0).tick());
    assertTrue(snapped.get(0).broke());
    assertEquals(List.of(), sim.view().tethers());
  }
}
