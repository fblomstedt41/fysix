package net.force2dev.fysix2.sim.internal;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.WormholeDef;
import net.force2dev.fysix2.sim.TestWorlds;
import net.force2dev.fysix2.sim.api.Pilot;
import net.force2dev.fysix2.sim.api.SimConstants;
import net.force2dev.fysix2.sim.api.SimEvent;
import org.junit.jupiter.api.Test;

/**
 * The rules of a wormhole that a level the simulation's check takes seldom or never meets
 * (docs/adr/0115): what does not pass, a rim with no room, a way out that is not clear, the first
 * mouth reached, and a shot fired in the step.
 */
class WormholeRulesTest {

  private static final LevelDef LEVEL =
      TestWorlds.level(4000, 4000).spawn(500, 500, 0).free("sten", 500, 3500, 0, 0, 5, 2).build();

  /** A world's parts with one ship and one stone, both still. */
  private final Tuning tuning = new Tuning(TestWorlds.tuning());

  private final Walls walls = new Walls(List.of(), 4000, 4000);
  private final Ships ships =
      new Ships(
          LEVEL.spawns(),
          1,
          List.of(new Pilot(TestWorlds.fighter(), 0, 3)),
          List.of(TestWorlds.cannon()),
          0,
          false);
  private final FreeBodies free = new FreeBodies(LEVEL.freeBodies(), 1);
  private final Shots shots = new Shots();
  private final Tethers tethers = new Tethers(ships, free, tuning, walls, LEVEL);
  private final List<String> told = new ArrayList<>();
  private final List<SimEvent> events = new ArrayList<>();
  private boolean rimFits = true;
  private boolean wayClear = true;
  private boolean onFits = true;

  private Wormholes wormholes(List<WormholeDef> mouths) {
    return new Wormholes(
        mouths,
        ships,
        free,
        shots,
        tethers,
        tuning,
        new Wormholes.Room() {
          @Override
          public boolean fits(double x, double y, double radius) {
            // The rim of the pair is at x 3000 ± 20; the way on from it is beyond.
            return Math.abs(x - 3000) > 20 + 1e-9 ? onFits : rimFits;
          }

          @Override
          public boolean clear(double fromX, double fromY, double toX, double toY) {
            return wayClear;
          }
        },
        new Wormholes.Moved() {
          @Override
          public void ship(int i) {
            told.add("ship " + i);
          }
        });
  }

  /** A mouth of radius 40 at (1000, 1000) and its pair of radius 20 at (3000, 2500). */
  private static final List<WormholeDef> PAIR =
      List.of(
          new WormholeDef("in", 1000, 1000, 40, "ut"), new WormholeDef("ut", 3000, 2500, 20, "in"));

  /** The ship 39 e west of the mouth's centre, flying east at 300 e/s: in it since this step. */
  private void shipAtTheMouth() {
    ships.x[0] = 961;
    ships.y[0] = 1000;
    ships.vx[0] = 300;
    ships.vy[0] = 0;
  }

  @Test
  void aFlyingShipThatReachedTheMouthInTheStepComesOutAtThePairAndIsTold() {
    shipAtTheMouth();
    wormholes(PAIR).step(7, events);
    // In at the rim 40 e west, 1 e back; out at the pair's east rim, and on by that 1 e.
    assertEquals(3021, ships.x[0], 1e-9);
    assertEquals(2500, ships.y[0], 1e-9);
    assertEquals(List.of("ship 0"), told);
    SimEvent.WentThrough through = (SimEvent.WentThrough) events.get(0);
    assertEquals(ships.radius(0, tuning), through.radius());
  }

  @Test
  void aDestroyedOrLandedShipDoesNotPass() {
    shipAtTheMouth();
    ships.destroyed[0] = true;
    wormholes(PAIR).step(7, events);
    assertEquals(961, ships.x[0], "destroyed");
    ships.destroyed[0] = false;
    ships.landedOn[0] = 0;
    wormholes(PAIR).step(7, events);
    assertEquals(961, ships.x[0], "landed");
    assertEquals(List.of(), told);
    assertEquals(List.of(), events);
  }

  @Test
  void aRimWithNoRoomLeavesItWhereItWasAndAWayNotClearLeavesItAtTheRim() {
    shipAtTheMouth();
    rimFits = false;
    wormholes(PAIR).step(7, events);
    assertEquals(961, ships.x[0], "no room at the pair's rim: it does not pass");
    assertEquals(List.of(), events);
    rimFits = true;
    wayClear = false;
    wormholes(PAIR).step(7, events);
    assertEquals(3020, ships.x[0], 1e-9, "a wall on the way on: it stays at the rim");
    assertEquals(2500, ships.y[0], 1e-9);
  }

  @Test
  void aWayOnThatEndsInAWallLeavesItAtTheRim() {
    // The way on crosses no edge, but where it ends the ship would overlap a wall beside it.
    shipAtTheMouth();
    onFits = false;
    wormholes(PAIR).step(7, events);
    assertEquals(3020, ships.x[0], 1e-9, "no room where the way on ends: it stays at the rim");
    assertEquals(2500, ships.y[0], 1e-9);
  }

  @Test
  void aMotherShipsPartDoesNotPassButALooseObjectDoes() {
    free.x[0] = 961;
    free.y[0] = 1000;
    free.vx[0] = 300;
    free.mother[0] = 0;
    wormholes(PAIR).step(7, events);
    assertEquals(961, free.x[0], "a part moves with its mother ship");
    free.mother[0] = -1;
    wormholes(PAIR).step(7, events);
    assertEquals(2500, free.y[0], 1e-9);
    assertEquals(List.of(), told, "only a ship's path is told to start anew");
  }

  @Test
  void aShotFiredInTheStepHasNotMovedAndDoesNotPass() {
    shots.add(961, 1000, 300, 0, 0, TestWorlds.cannon());
    Wormholes holes = wormholes(PAIR);
    holes.step(7, events);
    assertEquals(961, shots.x[0], "fired in the step, where the gun is");
    shots.age[0] = 1;
    holes.step(8, events);
    assertEquals(2500, shots.y[0], 1e-9, "having flown a step, it passes");
    assertEquals(List.of(), events, "a shot passes with no event");
  }

  @Test
  void theFirstMouthThePathReachesTakesItWhateverTheOrder() {
    // Two mouths on the ship's way, listed in either order: the one it reaches first takes it.
    List<WormholeDef> later =
        List.of(
            new WormholeDef("bortom", 1009, 1000, 10, "ut2"),
            new WormholeDef("ut2", 3000, 3000, 10, "bortom"));
    List<WormholeDef> nearer =
        List.of(
            new WormholeDef("nära", 1002, 1000, 4, "ut1"),
            new WormholeDef("ut1", 3000, 1000, 4, "nära"));
    for (boolean laterFirst : new boolean[] {true, false}) {
      ships.x[0] = 1000;
      ships.y[0] = 1000;
      ships.vx[0] = 300 / SimConstants.TICK_SECONDS / 100;
      ships.vy[0] = 0;
      events.clear();
      List<WormholeDef> mouths = new ArrayList<>(laterFirst ? later : nearer);
      mouths.addAll(laterFirst ? nearer : later);
      // A step of 3 e from x 997: "nära" is reached at x 998, "bortom" at x 999.
      wormholes(mouths).step(7, events);
      assertEquals("nära", ((SimEvent.WentThrough) events.get(0)).mouth(), mouths.toString());
      assertEquals(1000, ships.y[0], 1e-9);
    }
  }
}
