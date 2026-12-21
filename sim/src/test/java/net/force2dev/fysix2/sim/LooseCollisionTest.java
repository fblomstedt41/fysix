package net.force2dev.fysix2.sim;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.format.api.FreeBodyDef;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.sim.api.MatchSetup;
import net.force2dev.fysix2.sim.api.Pilot;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.SimEvent;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.sim.api.Simulations;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/** Loose objects run into ships and into each other (W4, chapter 5). */
class LooseCollisionTest {

  private static final List<PlayerInput> IDLE = List.of(PlayerInput.NONE, PlayerInput.NONE);

  /** The fighter's mass with its full tank: 10 and 100 fuel at 0.01. */
  private static final double FIGHTER = 10 + 100 * 0.01;

  /** Two fighters at rest far apart in empty space, with loose objects. */
  private static Simulation space(FreeBodyDef... objects) {
    TestWorlds.Builder level =
        TestWorlds.level(100_000, 100_000).spawn(10_000, 10_000, 0).spawn(60_000, 60_000, 0);
    for (FreeBodyDef object : objects) {
      level.free(object);
    }
    return Simulations.create(
        new MatchSetup(
            level.build(),
            TestWorlds.tuning(),
            TestWorlds.modern(),
            List.of(TestWorlds.cannon()),
            List.of(new Pilot(TestWorlds.fighter(), 0, 3), new Pilot(TestWorlds.fighter(), 1, 3)),
            0L));
  }

  private static List<SimEvent> run(Simulation sim, int ticks, List<PlayerInput> inputs) {
    List<SimEvent> events = new ArrayList<>();
    for (int t = 0; t < ticks; t++) {
      events.addAll(TestWorlds.runAll(sim, 1, inputs));
    }
    return events;
  }

  private static <T extends SimEvent> List<T> only(List<SimEvent> events, Class<T> type) {
    return events.stream().filter(type::isInstance).map(type::cast).toList();
  }

  @Test
  @Krav({"FX_R01.03", "FX_R05.13", "FX_R04.20"})
  void aStoneThrownAtAShipPushesItByItsMomentumAndHurtsIt() {
    // A stone of mass 50 flies at 300 e/s at the first fighter, from 100 e to its left.
    Simulation sim = space(new FreeBodyDef("stone", 9_900, 10_000, 300, 0, 8, 50));
    double before = 50 * 300;
    List<SimEvent> events = run(sim, 120, IDLE);
    SimEvent.Collided hit = only(events, SimEvent.Collided.class).get(0);
    assertEquals(SimEvent.Mover.SHIP, hit.mover());
    assertEquals(0, hit.moverIndex());
    assertEquals(SimEvent.Surface.OBJECT, hit.surface());
    assertEquals("stone", hit.surfaceId());
    assertEquals(300, hit.impactSpeed(), 1e-9);
    double ship = sim.view().ship(0).velocityX();
    double stone = sim.view().freeBody(0).velocityX();
    assertTrue(ship > 300, "the light ship flies off faster than the stone came: " + ship);
    assertEquals(before, FIGHTER * ship + 50 * stone, 1e-6, "no momentum made or lost");
    // Half the closing speed is kept, as between ships (ship.restitution 0.5).
    assertEquals(0.5 * 300, ship - stone, 1e-9);
    List<SimEvent.Damaged> hurt = only(events, SimEvent.Damaged.class);
    assertEquals(1, hurt.size(), "the ship is hurt once");
    assertEquals(SimEvent.DamageCause.OBJECT, hurt.get(0).cause());
    assertEquals(-1, hurt.get(0).by(), "a stone belongs to no one");
    // The energy of the impact in thousands, over the threshold, times the factor.
    double reduced = FIGHTER * 50 / (FIGHTER + 50);
    double expected = (0.5 * reduced * 300 * 300 / 1000 - 20) * 0.3;
    assertEquals(expected, hurt.get(0).shieldLoss() + hurt.get(0).hullLoss(), 1e-9);
  }

  @Test
  @Krav({"FX_R01.03", "FX_R05.13", "FX_R04.20"})
  void aShipFlyingIntoAStonePushesItAway() {
    Simulation sim = space(new FreeBodyDef("stone", 10_040, 10_000, 0, 0, 8, 50));
    List<SimEvent> events = run(sim, 120, List.of(TestWorlds.thrust(), PlayerInput.NONE));
    assertEquals(1, only(events, SimEvent.Collided.class).size(), "one impact, then apart");
    assertTrue(sim.view().freeBody(0).velocityX() > 0, "the stone is pushed on");
    double apart = sim.view().freeBody(0).x() - sim.view().ship(0).x();
    assertTrue(apart >= 8 + TestWorlds.fighter().radius() - 1e-6, "never inside each other");
  }

  @Test
  @Krav({"FX_R01.03", "FX_R05.13", "FX_R04.20"})
  void twoStonesBounceOffEachOtherByMomentumAndMass() {
    // A light stone at 200 e/s meets a heavy one at rest.
    Simulation sim =
        space(
            new FreeBodyDef("light", 30_000, 30_000, 200, 0, 5, 10),
            new FreeBodyDef("heavy", 30_100, 30_000, 0, 0, 10, 40));
    List<SimEvent> events = run(sim, 120, IDLE);
    SimEvent.Collided hit = only(events, SimEvent.Collided.class).get(0);
    assertEquals(SimEvent.Mover.FREE_BODY, hit.mover());
    assertEquals("heavy", hit.surfaceId());
    double light = sim.view().freeBody(0).velocityX();
    double heavy = sim.view().freeBody(1).velocityX();
    assertEquals(10 * 200, 10 * light + 40 * heavy, 1e-6, "no momentum made or lost");
    assertEquals(0.5 * 200, heavy - light, 1e-9, "half the closing speed kept");
    assertTrue(light < 0, "the light one bounces back: " + light);
  }

  @Test
  @Krav("FX_R18.08")
  void twoObjectsOverlappingOnEitherSideOfACellBorderAreFound() {
    // 25 600 is a border of the walls' grid of 256 e, along x and along y. Each pair overlaps by
    // 4 e across it, at rest: the collision search finds them and pushes them apart.
    Simulation sim =
        space(
            new FreeBodyDef("west", 25_592, 30_000, 0, 0, 10, 40),
            new FreeBodyDef("east", 25_608, 30_000, 0, 0, 10, 40),
            new FreeBodyDef("south", 40_000, 25_592, 0, 0, 10, 40),
            new FreeBodyDef("north", 40_000, 25_608, 0, 0, 10, 40));
    run(sim, 1, IDLE);
    var view = sim.view();
    assertTrue(view.freeBody(0).x() < 25_592 && view.freeBody(1).x() > 25_608, "apart along x");
    assertTrue(view.freeBody(2).y() < 25_592 && view.freeBody(3).y() > 25_608, "apart along y");
    run(sim, 120, IDLE);
    assertTrue(view.freeBody(1).x() - view.freeBody(0).x() >= 20 - 1e-6, "never inside again");
    assertTrue(view.freeBody(3).y() - view.freeBody(2).y() >= 20 - 1e-6, "never inside again");
  }

  @Test
  @Krav({"FX_R05.13", "FX_R07.03.04"})
  void anAsteroidThatHitsAShipHardEnoughExplodesOnThatShipsAccount() {
    // An asteroid with little hull flies at the first fighter at 250 e/s: the impact wears it out,
    // and the ship's shield and hull take the rest.
    Simulation sim =
        space(
            new FreeBodyDef(
                "rock",
                9_700,
                10_000,
                250,
                0,
                8,
                40,
                1,
                List.of(new Point(8, 0), new Point(0, 8), new Point(-8, 0), new Point(0, -8))));
    List<SimEvent> events = run(sim, 240, IDLE);
    List<SimEvent.ObjectDestroyed> gone = only(events, SimEvent.ObjectDestroyed.class);
    assertEquals(1, gone.size(), "the asteroid explodes");
    assertEquals(0, sim.view().freeBodyCount());
    assertEquals(0, gone.get(0).by(), "the ship it hit is the one that destroyed it");
    assertEquals(1, only(events, SimEvent.Exploded.class).size(), "with its wave");
    assertEquals(0, only(events, SimEvent.Destroyed.class).size(), "the ship came through");
  }

  @Test
  @Krav("FX_R01.03")
  void aFastStoneNeverPassesThroughAShip() {
    // At the hard cap of 1500 e/s a stone moves 12.5 e in a step, more than the fighter's radius
    // and the pebble's together. It is light enough not to destroy the ship.
    Simulation sim = space(new FreeBodyDef("stone", 9_800, 10_000, 1500, 0, 2, 0.2));
    List<SimEvent> events = run(sim, 30, IDLE);
    assertEquals(1, only(events, SimEvent.Collided.class).size(), "it hit the ship");
    assertEquals(0, only(events, SimEvent.Destroyed.class).size());
    assertTrue(sim.view().freeBody(0).velocityX() < 1500, "and was slowed by it");
    assertTrue(sim.view().ship(0).velocityX() > 0, "the ship was pushed");
  }

  @Test
  @Krav("FX_R01.03")
  void aStoneNeverCarriesAShipThroughAWall() {
    // The ship lies a hair from a wall; a heavy stone hits it from behind at several moments
    // within a step, so that what is left of the step after the impact varies.
    for (int k = 0; k < 12; k++) {
      LevelDef level =
          TestWorlds.level(100_000, 100_000)
              .spawn(10_005, 10_000, 0)
              .spawn(60_000, 60_000, 0)
              .wall("w", 10_012, 9_000, 10_040, 9_000, 10_040, 11_000, 10_012, 11_000)
              .free(new FreeBodyDef("stone", 9_900 + k * 0.6, 10_000, 1200, 0, 8, 500))
              .build();
      Simulation sim =
          Simulations.create(
              new MatchSetup(
                  level,
                  TestWorlds.tuning(),
                  TestWorlds.modern(),
                  List.of(TestWorlds.cannon()),
                  List.of(
                      new Pilot(TestWorlds.fighter(), 0, 3), new Pilot(TestWorlds.fighter(), 1, 3)),
                  0L));
      boolean hit = false;
      for (int t = 0; t < 60; t++) {
        hit |=
            TestWorlds.runAll(sim, 1, IDLE).stream()
                .anyMatch(
                    e ->
                        e instanceof SimEvent.Collided c && c.surface() == SimEvent.Surface.OBJECT);
        double x = sim.view().ship(0).x();
        assertTrue(x < 10_012, "case " + k + ": the ship's centre stays out of the wall: " + x);
        assertTrue(sim.view().freeBody(0).x() < 10_012, "case " + k + ": and the stone's");
      }
      assertTrue(hit, "case " + k + ": the stone hit the ship");
    }
  }
}
