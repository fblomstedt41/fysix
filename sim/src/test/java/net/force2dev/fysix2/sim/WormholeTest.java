package net.force2dev.fysix2.sim;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.WormholeDef;
import net.force2dev.fysix2.sim.api.FreeBodyState;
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
  @Krav({"FX_R07.03.15", "FX_R04.24"})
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
  @Krav({"FX_R07.03.15", "FX_R07.09"})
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
}
