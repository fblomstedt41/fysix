package net.force2dev.fysix2.sim;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.format.api.FormatVersion;
import net.force2dev.fysix2.format.api.FreeBodyDef;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.format.api.WeaponDef;
import net.force2dev.fysix2.sim.api.Command;
import net.force2dev.fysix2.sim.api.FreeBodyState;
import net.force2dev.fysix2.sim.api.MatchSetup;
import net.force2dev.fysix2.sim.api.Pilot;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.SimEvent;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.sim.api.Simulations;
import net.force2dev.fysix2.sim.api.TickInput;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/** Asteroids: loose objects with a hull, destroyed when it runs out (W4). */
class AsteroidTest {

  private static final List<Point> ROCK =
      List.of(new Point(9, 0), new Point(-6, 7), new Point(-6, -7));

  private static final PlayerInput FIRE =
      new PlayerInput(0f, 0f, PlayerInput.BUTTON_FIRE, Float.NaN);

  /** A fighter at (10 000, 10 000) pointing right at an object 300 e in front of it. */
  private static Simulation range(FreeBodyDef object) {
    LevelDef level =
        TestWorlds.level(100_000, 100_000)
            .spawn(10_000, 10_000, 0)
            .spawn(60_000, 60_000, 0)
            .free(object)
            .build();
    WeaponDef shrapnel =
        new WeaponDef(
            FormatVersion.WEAPON, "shrapnel", 300, 1, 0.02, 1, 4, 0.0005, 1.5, 1, 0, 0, 64);
    return Simulations.create(
        new MatchSetup(
            level,
            TestWorlds.tuning(),
            TestWorlds.modern(),
            List.of(TestWorlds.cannon(), shrapnel),
            List.of(new Pilot(TestWorlds.fighter(), 0, 3), new Pilot(TestWorlds.fighter(), 1, 3)),
            0L));
  }

  /** Fires and waits until no shot is left in the air, a number of times. */
  private static List<SimEvent> shoot(Simulation sim, int times) {
    List<SimEvent> events = new ArrayList<>();
    for (int k = 0; k < times; k++) {
      events.addAll(TestWorlds.runAll(sim, 1, List.of(FIRE, PlayerInput.NONE)));
      for (int t = 0; t < 120 && sim.view().shotCount() > 0; t++) {
        events.addAll(TestWorlds.runAll(sim, 1, List.of(PlayerInput.NONE, PlayerInput.NONE)));
      }
    }
    return events;
  }

  @Test
  @Krav({"FX_R07.03.04", "FX_R05.13"})
  void anAsteroidIsWornDownByShotsAndExplodesWhenItsHullRunsOut() {
    // Hull 15: a cannon shot does 10 and a little for its energy, so the second one destroys it.
    Simulation sim = range(new FreeBodyDef("rock", 10_300, 10_000, 0, 0, 8, 40, 15, ROCK));
    FreeBodyState rock = sim.view().freeBody(0);
    assertEquals(15.0, rock.hull());
    assertEquals(ROCK, rock.shape());
    List<SimEvent> first = shoot(sim, 1);
    assertEquals(1, sim.view().freeBodyCount(), "still there after one shot");
    assertTrue(sim.view().freeBody(0).hull() < 15 && sim.view().freeBody(0).hull() > 0);
    assertTrue(sim.view().freeBody(0).velocityX() > 0, "and pushed");
    assertTrue(first.stream().noneMatch(e -> e instanceof SimEvent.ObjectDestroyed));
    List<SimEvent> second = shoot(sim, 1);
    List<SimEvent.ObjectDestroyed> gone =
        second.stream()
            .filter(e -> e instanceof SimEvent.ObjectDestroyed)
            .map(e -> (SimEvent.ObjectDestroyed) e)
            .toList();
    assertEquals(1, gone.size(), second.toString());
    assertEquals("rock", gone.get(0).id());
    assertEquals(0, gone.get(0).by(), "booked on the shooter");
    assertEquals(0, sim.view().freeBodyCount(), "gone from the world");
    // It exploded: a small wave, since its mass of 40 is below the medium mass, and shrapnel.
    List<SimEvent.Exploded> waves =
        second.stream()
            .filter(e -> e instanceof SimEvent.Exploded)
            .map(e -> (SimEvent.Exploded) e)
            .toList();
    assertEquals(1, waves.size());
    assertEquals(300.0, waves.get(0).reach());
    assertEquals(gone.get(0).x(), waves.get(0).x(), 1e-9);
  }

  /** A tall, narrow outline of an asteroid of radius 10: it reaches 60 e up and down. */
  private static final List<Point> SLIVER =
      List.of(new Point(-5, -60), new Point(5, -60), new Point(5, 60), new Point(-5, 60));

  @Test
  @Krav("FX_R04.17")
  void anAsteroidIsHitAsItsCircleAndNotAsItsOutline() {
    // 30 e above the line of fire, the outline crosses it but the circle does not: the shot
    // passes. 5 e above it, the circle is in the way: the shot hits.
    Simulation past = range(new FreeBodyDef("rock", 10_300, 10_030, 0, 0, 10, 40, 15, SLIVER));
    shoot(past, 1);
    assertEquals(15.0, past.view().freeBody(0).hull(), "the shot passed through the outline");
    assertEquals(0.0, past.view().freeBody(0).velocityX(), "and did not push it");
    Simulation in = range(new FreeBodyDef("rock", 10_300, 10_005, 0, 0, 10, 40, 15, SLIVER));
    shoot(in, 1);
    assertTrue(in.view().freeBody(0).hull() < 15, "the circle was hit");
  }

  @Test
  @Krav("FX_R04.17")
  void anAsteroidMeetsAWallWithItsCircleAndNotWithItsOutline() {
    // Lying on its side, the outline reaches 60 e ahead of the centre; the circle 10. Moving at
    // 100 e/s toward a wall 100 e ahead, the outline is at the wall after 0.4 s, the circle after
    // 0.9 s: until then it keeps its velocity.
    List<Point> lying =
        List.of(new Point(-60, -5), new Point(60, -5), new Point(60, 5), new Point(-60, 5));
    LevelDef level =
        TestWorlds.level(20_000, 20_000)
            .spawn(2000, 2000, 0)
            .spawn(18_000, 18_000, 0)
            .box("wall", 10_100, 9000, 10_300, 11_000)
            .free(new FreeBodyDef("rock", 10_000, 10_000, 100, 0, 10, 40, 15, lying))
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
    TestWorlds.runAll(sim, 96, List.of(PlayerInput.NONE, PlayerInput.NONE));
    FreeBodyState before = sim.view().freeBody(0);
    assertEquals(100.0, before.velocityX(), 1e-9, "past the outline's reach: " + before);
    assertTrue(before.x() > 10_070, "its outline is in the wall: " + before.x());
    TestWorlds.runAll(sim, 48, List.of(PlayerInput.NONE, PlayerInput.NONE));
    FreeBodyState after = sim.view().freeBody(0);
    assertTrue(after.velocityX() < 0, "the circle met the wall and it bounced: " + after);
    assertTrue(after.x() <= 10_090 + 1e-6, "the circle never entered the wall: " + after.x());
  }

  @Test
  @Krav("FX_R07.03.04")
  void aStoneWithoutAHullIsNeverDestroyed() {
    Simulation sim = range(new FreeBodyDef("stone", 10_300, 10_000, 0, 0, 8, 40));
    List<SimEvent> events = shoot(sim, 6);
    assertEquals(1, sim.view().freeBodyCount());
    assertTrue(events.stream().noneMatch(e -> e instanceof SimEvent.ObjectDestroyed));
    assertTrue(sim.view().freeBody(0).velocityX() > 0, "pushed, though");
  }

  @Test
  @Krav({"FX_R07.03.04", "FX_R14.02"})
  void aWaveNearItsCentreWearsAnAsteroidDownAndItsShrapnelHurtsAnyone() {
    // A wave of 1000 right beside a rock of hull 5: 0.02 per unit of impulse near the centre.
    Simulation sim = range(new FreeBodyDef("rock", 30_000, 30_000, 0, 0, 8, 40, 5, ROCK));
    List<SimEvent> events = new ArrayList<>();
    sim.step(
        new TickInput(
            sim.tick(),
            List.of(PlayerInput.NONE, PlayerInput.NONE),
            List.of(new Command.Explode(30_000 - 3, 30_000, 1000, 1000))),
        events::add);
    for (int t = 0; t < 5; t++) {
      events.addAll(TestWorlds.runAll(sim, 1, List.of(PlayerInput.NONE, PlayerInput.NONE)));
    }
    assertTrue(
        events.stream().anyMatch(e -> e instanceof SimEvent.ObjectDestroyed d && d.by() == -1),
        events.toString());
    assertEquals(0, sim.view().freeBodyCount());
    // Its shrapnel is no one's.
    assertTrue(sim.view().shotCount() > 0);
    assertEquals(-1, sim.view().shot(0).owner());
  }

  @Test
  @Krav({"FX_R14.02", "FX_R05.08"})
  void aShipThatShootsAHeavyAsteroidApartIsNotHitByItsOwnShotsInTheBlast() {
    // An asteroid of mass 600, 800 e in front: it explodes with a large wave, which throws the
    // ship back and pushes its shots in the air as if they weighed at least 50.
    Simulation sim = range(new FreeBodyDef("rock", 10_800, 10_000, 0, 0, 20, 600, 30, ROCK));
    List<SimEvent> events = new ArrayList<>();
    for (int t = 0; t < 120 * 10; t++) {
      events.addAll(TestWorlds.runAll(sim, 1, List.of(FIRE, PlayerInput.NONE)));
    }
    assertEquals(
        1,
        events.stream().filter(SimEvent.ObjectDestroyed.class::isInstance).count(),
        "shot apart");
    assertEquals(
        0,
        events.stream()
            .filter(
                e ->
                    e instanceof SimEvent.Damaged d
                        && d.slot() == 0
                        && d.by() == 0
                        && d.cause() == SimEvent.DamageCause.SHOT)
            .count(),
        "no own shot came back");
  }
}
