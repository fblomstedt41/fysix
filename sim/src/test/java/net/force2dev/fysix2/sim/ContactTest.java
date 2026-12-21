package net.force2dev.fysix2.sim;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.sim.api.FreeBodyState;
import net.force2dev.fysix2.sim.api.MatchSetup;
import net.force2dev.fysix2.sim.api.Pilot;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.ShipState;
import net.force2dev.fysix2.sim.api.SimEvent;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.sim.api.Simulations;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/** Lying against a surface, sliding along it, and being caught between a body and a wall. */
class ContactTest {

  @Test
  @Krav("FX_R04.19")
  void aShipPressedAgainstAWallAtAnAngleSlidesAlongIt() {
    // Full throttle 45 degrees down into the floor: half the push is along the wall. Friction 0.1
    // takes a tenth of what presses the ship against the wall, so it gains about 127 e/s each
    // second along the wall. Three seconds keeps it under the soft speed cap.
    LevelDef level =
        TestWorlds.level(40_000, 2000).box("floor", 0, 0, 40_000, 40).spawn(500, 46, -45).build();
    Simulation sim = Simulations.create(level, TestWorlds.tuning(), 1);
    TestWorlds.run(sim, 120 * 3, TestWorlds.thrust());
    ShipState ship = sim.view().ship(0);
    double along = 200 * Math.cos(Math.toRadians(45));
    assertEquals((along - 0.1 * along) * 3, ship.velocityX(), 1.0);
    assertEquals(46.0, ship.y(), 1e-6, "it stays on the wall");
  }

  @Test
  @Krav("FX_R04.19")
  void frictionSlowsASlideAlongAWallButNeverTurnsItAround() {
    // Pressed straight down by the engine while sliding: the slide loses 0.1 * 200 e/s each second
    // and then stops; it does not start going backward.
    LevelDef level =
        TestWorlds.level(40_000, 2000).box("floor", 0, 0, 40_000, 40).spawn(500, 46, -45).build();
    Simulation sim = Simulations.create(level, TestWorlds.tuning(), 1);
    PlayerInput down = new PlayerInput(0f, 1f, 0, (float) (-Math.PI / 2));
    // Pick up speed along the wall, then point straight at it and let the turn settle.
    TestWorlds.run(sim, 120, TestWorlds.thrust());
    TestWorlds.run(sim, 60, down);
    double sliding = sim.view().ship(0).velocityX();
    assertTrue(sliding > 100, "the ship should be sliding: " + sliding);
    TestWorlds.run(sim, 120, down);
    assertEquals(
        sliding - 0.1 * 200, sim.view().ship(0).velocityX(), 0.5, "one second of friction");
    double previous = sim.view().ship(0).velocityX();
    for (int second = 0; second < 15; second++) {
      TestWorlds.run(sim, 120, down);
      double now = sim.view().ship(0).velocityX();
      assertTrue(now >= 0 && now <= previous, "from " + previous + " to " + now);
      previous = now;
    }
    assertEquals(0.0, previous, 1e-9, "the slide ends at rest");
  }

  @Test
  @Krav({"FX_R04.11", "FX_R18.19"})
  void anObjectLyingOnABodyIsNotReportedAsCollidingHoweverStrongThePull() {
    // The "slungkropp" of chapter 21 pulls 250 e/s² at the surface: 2 e/s every step.
    LevelDef level =
        TestWorlds.level(10_000, 10_000)
            .body("giant", 5000, 5000, 500, 250, 4000)
            .free("stone", 5000, 5520, 0, 0, 5)
            .spawn(100, 100, 0)
            .build();
    Simulation sim = Simulations.create(level, TestWorlds.tuning(), 1);
    List<SimEvent> landing = TestWorlds.coast(sim, 120 * 10);
    assertTrue(!landing.isEmpty() && landing.size() < 20, "a few bounces: " + landing.size());
    List<SimEvent> resting = TestWorlds.coast(sim, 120 * 60);
    assertEquals(List.of(), resting, "lying still is not a collision");
    FreeBodyState stone = sim.view().freeBody(0);
    assertEquals(505.0, Math.hypot(stone.x() - 5000, stone.y() - 5000), 1e-6);
    assertEquals(0.0, Math.hypot(stone.velocityX(), stone.velocityY()), 1e-9, "and it lies still");
  }

  @Test
  @Krav("FX_R18.19")
  void aShipHeldAgainstAWallByItsEngineIsReportedOnceNotEveryStep() {
    LevelDef level =
        TestWorlds.level(4000, 2000).box("floor", 0, 0, 4000, 40).spawn(500, 300, -90).build();
    Simulation sim = Simulations.create(level, TestWorlds.tuning(), 1);
    List<SimEvent> events = TestWorlds.run(sim, 120 * 20, TestWorlds.thrust());
    assertTrue(
        !events.isEmpty() && events.size() < 20, "the impact and its bounces: " + events.size());
    assertEquals(List.of(), TestWorlds.run(sim, 120 * 10, TestWorlds.thrust()));
  }

  @Test
  @Krav({"FX_R04.18", "FX_R04.19"})
  void aMovingBodyNeverPushesAnObjectIntoOrThroughAWall() {
    // A moon sweeps at 120 e/s along a wall one unit thick, leaving a gap of 2 e where it passes
    // closest. Objects 4 e wide lie against the wall all along it: there is no room for those in
    // the middle, and they must still stay on their side of the wall.
    double period = 2 * Math.PI * 2000 / 120;
    TestWorlds.Builder world =
        TestWorlds.level(12_000, 12_000)
            .box("thin", 8152, 3000, 8153, 9000)
            .orbiting("moon", 150, 200, 900, 6000, 6000, 2000, period, -40)
            .spawn(100, 100, 0);
    for (int i = 0; i < 21; i++) {
      world.free("s" + i, 8150, 5000 + i * 100, 0, 0, 2);
    }
    Simulation sim = Simulations.create(world.build(), TestWorlds.tuning(), 1);
    boolean[] touched = new boolean[21];
    for (int tick = 0; tick < 120 * 30; tick++) {
      TestWorlds.step(sim);
      double moonX = sim.view().body(0).x();
      double moonY = sim.view().body(0).y();
      for (int i = 0; i < 21; i++) {
        FreeBodyState stone = sim.view().freeBody(i);
        boolean beside = stone.y() > 3000 && stone.y() < 9000;
        assertFalse(
            beside && stone.x() > 8152 - 2 + 1e-9,
            "object " + i + " at tick " + tick + " is in or beyond the wall: x=" + stone.x());
        touched[i] |= Math.hypot(stone.x() - moonX, stone.y() - moonY) < 150 + 2 + 1e-6;
      }
    }
    int reached = 0;
    for (boolean t : touched) {
      reached += t ? 1 : 0;
    }
    assertTrue(reached >= 5, "the moon should have reached several objects: " + reached);
  }

  @Test
  @Krav({"FX_R04.18", "FX_R04.19"})
  void aGapNarrowerThanTheObjectOrAFastMoonStillLeavesTheWallUnbroken() {
    // The cases the first version of the rule let through: a gap of half a unit for an object of
    // radius 2 at 120 e/s, and a ship-sized object with a moon at 400 e/s.
    double[][] cases = {{2, 0.5, 120}, {6, 7, 400}, {2, 0.5, 400}, {6, 1, 120}};
    for (double[] c : cases) {
      double radius = c[0];
      double gap = c[1];
      double speed = c[2];
      double wallX = 8000 + 150 + gap;
      TestWorlds.Builder world =
          TestWorlds.level(12_000, 12_000)
              .box("thin", wallX, 3000, wallX + 1, 9000)
              .orbiting("moon", 150, 200, 900, 6000, 6000, 2000, 2 * Math.PI * 2000 / speed, -40)
              .spawn(100, 100, 0);
      for (int i = 0; i < 41; i++) {
        world.free("s" + i, wallX - radius, 5000 + i * 50, 0, 0, radius);
      }
      Simulation sim = Simulations.create(world.build(), TestWorlds.tuning(), 1);
      int ticks = (int) (120 * 2 * Math.PI * 2000 / speed / 4);
      for (int tick = 0; tick < ticks; tick++) {
        TestWorlds.step(sim);
        for (int i = 0; i < 41; i++) {
          FreeBodyState stone = sim.view().freeBody(i);
          boolean beside = stone.y() > 3000 && stone.y() < 9000;
          assertFalse(
              beside && stone.x() > wallX - radius + 1e-9,
              "radius "
                  + radius
                  + ", gap "
                  + gap
                  + ", moon "
                  + speed
                  + " e/s: object "
                  + i
                  + " at tick "
                  + tick
                  + " is in or beyond the wall: x="
                  + stone.x());
        }
      }
    }
  }

  @Test
  @Krav("FX_R04.19")
  void anObjectSlidingAroundABodyMovesEveryStepAndStaysOnTheSurface() {
    // No friction, so the slide goes on: around the landable planet at 60 e/s, less than the 155
    // e/s at which it would lift off.
    LevelDef level =
        TestWorlds.level(10_000, 10_000)
            .body("planet", 5000, 5000, 300, 80, 1500)
            .free("stone", 5000, 5305, 60, 0, 5)
            .spawn(100, 100, 0)
            .build();
    Simulation sim = Simulations.create(level, TestWorlds.tuning().with("body.friction", 0.0), 1);
    double travelled = 0;
    int stalled = 0;
    List<SimEvent> events = new java.util.ArrayList<>();
    for (int tick = 0; tick < 120 * 20; tick++) {
      FreeBodyState before = sim.view().freeBody(0);
      events.addAll(TestWorlds.coast(sim, 1));
      FreeBodyState after = sim.view().freeBody(0);
      double moved = Math.hypot(after.x() - before.x(), after.y() - before.y());
      travelled += moved;
      stalled += moved < 0.25 ? 1 : 0;
      assertEquals(305.0, Math.hypot(after.x() - 5000, after.y() - 5000), 0.01, "tick " + tick);
    }
    assertEquals(0, stalled, "steps without movement");
    assertEquals(60.0 * 20, travelled, 12.0, "twenty seconds at 60 e/s");
    assertEquals(List.of(), events, "sliding is not colliding");
  }

  @Test
  @Krav({"FX_R04.11", "FX_R18.19"})
  void anObjectSlidingOnAMoonInOrbitIsCarriedAlongWithoutHopsOrFalseCollisions() {
    double period = 2 * Math.PI * 1600 / 120;
    LevelDef level =
        TestWorlds.level(12_000, 12_000)
            .orbiting("moon", 150, 200, 900, 6000, 6000, 1600, period, 0)
            .free("stone", 7600, 6000 + 155, 20, 120, 5)
            .spawn(100, 100, 0)
            .build();
    // The moon starts at (7600, 6000) moving straight up at 120 e/s; the stone lies on its leading
    // side, moving with it, and slides along its surface at 20 e/s.
    Simulation sim = Simulations.create(level, TestWorlds.tuning().with("body.friction", 0.0), 1);
    List<SimEvent> events = new java.util.ArrayList<>();
    double worst = 0;
    for (int tick = 0; tick < 120 * 6; tick++) {
      events.addAll(TestWorlds.coast(sim, 1));
      FreeBodyState stone = sim.view().freeBody(0);
      double height =
          Math.hypot(stone.x() - sim.view().body(0).x(), stone.y() - sim.view().body(0).y()) - 155;
      worst = Math.max(worst, Math.abs(height));
    }
    assertEquals(List.of(), events, "riding on the moon is not colliding with it");
    assertTrue(worst < 0.05, "the stone left the surface by " + worst);
  }

  private static int crushed(List<SimEvent> events) {
    int n = 0;
    for (SimEvent event : events) {
      n += event instanceof SimEvent.Crushed ? 1 : 0;
    }
    return n;
  }

  @Test
  @Krav("FX_R04.28")
  void anObjectSqueezedAgainstAWallIsMovedAlongItToWhereThereIsRoom() {
    // A long wall with the moon sweeping past, 2 e from it where it is closest. A ship-sized
    // object lying against the wall has the whole length of the wall to get away along: it is
    // pushed along the wall and never run over.
    double period = 2 * Math.PI * 2000 / 120;
    TestWorlds.Builder world =
        TestWorlds.level(12_000, 12_000)
            .box("wall", 8152, 3000, 8153, 9000)
            .orbiting("moon", 150, 0, 900, 6000, 6000, 2000, period, -30)
            .spawn(100, 100, 0);
    for (int i = 0; i < 9; i++) {
      world.free("s" + i, 8146, 5600 + i * 100, 0, 0, 6);
    }
    Simulation sim = Simulations.create(world.build(), TestWorlds.tuning(), 1);
    List<SimEvent> events = new java.util.ArrayList<>();
    double deepest = 0;
    for (int tick = 0; tick < 120 * 25; tick++) {
      events.addAll(TestWorlds.coast(sim, 1));
      for (int i = 0; i < 9; i++) {
        FreeBodyState stone = sim.view().freeBody(i);
        double depth =
            156
                - Math.hypot(
                    stone.x() - sim.view().body(0).x(), stone.y() - sim.view().body(0).y());
        deepest = Math.max(deepest, depth);
        assertFalse(stone.x() > 8146 + 1e-9, "object " + i + " went into the wall at tick " + tick);
      }
    }
    assertEquals(0, crushed(events), "nothing was run over: " + events);
    assertTrue(deepest < 0.5, "deepest inside the moon: " + deepest);
    double moved = 0;
    for (int i = 0; i < 9; i++) {
      moved = Math.max(moved, Math.abs(sim.view().freeBody(i).y() - (5600 + i * 100)));
    }
    assertTrue(moved > 50, "the moon pushed objects along the wall: " + moved);
  }

  @Test
  @Krav("FX_R04.28")
  void aShipSqueezedAgainstAWallIsMovedAlongItAndTakesDamageFromTheBody() {
    // The long wall of the test above, and a ship that a weak pull lays against it some 21 s in;
    // the moon, twice as fast as above, sweeps past it about 25 s in. There is room along the
    // wall: the ship is moved along it, is hurt by the moon as by any impact above the damage
    // threshold (Combat.impact), and lives.
    double period = 2 * Math.PI * 2000 / 240;
    LevelDef level =
        TestWorlds.level(12_000, 12_000)
            .box("wall", 8152, 3000, 8153, 9000)
            .orbiting("moon", 150, 0, 900, 6000, 6000, 2000, period, -170)
            .uniformGravity(2, 0)
            .spawn(7700, 5950, 180)
            .build();
    Simulation sim =
        Simulations.create(
            new MatchSetup(
                level,
                TestWorlds.tuning(),
                TestWorlds.modern(),
                List.of(TestWorlds.cannon()),
                List.of(new Pilot(TestWorlds.fighter(), 0, 3)),
                0L));
    List<SimEvent> events = new java.util.ArrayList<>();
    double lowest = Double.MAX_VALUE;
    double highest = -Double.MAX_VALUE;
    for (int tick = 0; tick < 120 * 34; tick++) {
      events.addAll(TestWorlds.coast(sim, 1));
      ShipState ship = sim.view().ship(0);
      assertFalse(ship.x() > 8146 + 1e-9, "into the wall at tick " + tick);
      if (ship.x() > 8140) {
        lowest = Math.min(lowest, ship.y());
        highest = Math.max(highest, ship.y());
      }
    }
    assertEquals(0, crushed(events), "it had room: " + events);
    assertFalse(sim.view().status(0).destroyed(), events.toString());
    assertTrue(highest - lowest > 50, "moved along the wall: " + (highest - lowest));
    assertTrue(
        events.stream()
            .anyMatch(
                e ->
                    e instanceof SimEvent.Damaged d
                        && d.slot() == 0
                        && d.cause() == SimEvent.DamageCause.BODY),
        "hurt by the moon: " + events);
  }

  /**
   * The wall and a block on either side of a place 20 e high: the moon, starting a phase before the
   * pocket, closes it.
   */
  private static TestWorlds.Builder pocket(double phaseDegrees) {
    double period = 2 * Math.PI * 2000 / 120;
    return TestWorlds.level(12_000, 12_000)
        .box("wall", 8152, 3000, 8153, 9000)
        .box("above", 8100, 6010, 8152, 6020)
        .box("below", 8100, 5980, 8152, 5990)
        .orbiting("moon", 150, 0, 900, 6000, 6000, 2000, period, phaseDegrees);
  }

  @Test
  @Krav({"FX_R04.28", "FX_R04.18"})
  void anObjectWithNowhereToGoIsCrushedAndDestroyedNeverLeftInsideTheMoonOrTheWalls() {
    LevelDef level = pocket(-20).free("caught", 8146, 6000, 0, 0, 6).spawn(100, 100, 0).build();
    Simulation sim = Simulations.create(level, TestWorlds.tuning(), 1);
    List<SimEvent> events = new java.util.ArrayList<>();
    for (int tick = 0; tick < 120 * 25; tick++) {
      events.addAll(TestWorlds.coast(sim, 1));
      if (sim.view().freeBodyCount() == 0) {
        continue;
      }
      FreeBodyState stone = sim.view().freeBody(0);
      assertFalse(stone.x() > 8146 + 1e-9, "into the wall at tick " + tick);
      assertTrue(
          stone.y() < 6004 + 1e-9 && stone.y() > 5996 - 1e-9, "into a block at tick " + tick);
    }
    assertEquals(1, crushed(events), events.toString());
    long crushedAt = -1;
    for (SimEvent event : events) {
      if (event instanceof SimEvent.Crushed crush) {
        assertEquals("moon", crush.bodyId());
        assertEquals(SimEvent.Mover.FREE_BODY, crush.mover());
        crushedAt = crush.tick();
      }
    }
    List<SimEvent.ObjectDestroyed> gone =
        events.stream()
            .filter(SimEvent.ObjectDestroyed.class::isInstance)
            .map(SimEvent.ObjectDestroyed.class::cast)
            .toList();
    assertEquals(1, gone.size(), events.toString());
    assertEquals("caught", gone.get(0).id());
    assertEquals(crushedAt, gone.get(0).tick(), "destroyed in the step it was crushed");
    assertEquals(0, sim.view().freeBodyCount(), "nothing is left inside the moon");
  }

  @Test
  @Krav({"FX_R04.28", "FX_R04.18"})
  void aShipWithNowhereToGoIsDestroyedLosesALifeAndComesBack() {
    // A start point may not lie in the moon's path: the ship falls into the pocket from outside it,
    // by a weak pull toward the wall, and lies against the wall when the moon comes 25 s later.
    LevelDef level = pocket(-86).uniformGravity(2, 0).spawn(7700, 6000, 180).build();
    Simulation sim =
        Simulations.create(
            new MatchSetup(
                level,
                TestWorlds.tuning(),
                TestWorlds.modern(),
                List.of(TestWorlds.cannon()),
                List.of(new Pilot(TestWorlds.fighter(), 0, 3)),
                0L));
    List<SimEvent> events = new java.util.ArrayList<>();
    for (int tick = 0; tick < 120 * 40; tick++) {
      events.addAll(TestWorlds.coast(sim, 1));
      ShipState ship = sim.view().ship(0);
      assertFalse(ship.x() > 8146 + 1e-9, "into the wall at tick " + tick);
    }
    SimEvent.Crushed crush =
        events.stream()
            .filter(SimEvent.Crushed.class::isInstance)
            .map(SimEvent.Crushed.class::cast)
            .findFirst()
            .orElseThrow(() -> new AssertionError("not crushed: " + events));
    assertEquals(SimEvent.Mover.SHIP, crush.mover());
    assertEquals("moon", crush.bodyId());
    List<SimEvent.Destroyed> destroyed =
        events.stream()
            .filter(SimEvent.Destroyed.class::isInstance)
            .map(SimEvent.Destroyed.class::cast)
            .toList();
    assertEquals(1, destroyed.size(), events.toString());
    assertEquals(crush.tick(), destroyed.get(0).tick(), "destroyed in the step it was crushed");
    assertEquals(SimEvent.DamageCause.BODY, destroyed.get(0).cause());
    assertEquals(-1, destroyed.get(0).by(), "no ship did it");
    assertEquals(2, sim.view().status(0).lives(), "it cost one of its three lives");
    assertTrue(
        events.stream().anyMatch(e -> e instanceof SimEvent.Respawned r && r.tick() > crush.tick()),
        "and it came back: " + events);
    assertFalse(sim.view().status(0).destroyed());
  }

  @Test
  @Krav("FX_R04.15")
  void insideABodysRangeTheSoftCapTakesNothingSoAPassageIsNeverBraked() {
    // A pass close by the giant at 700 e/s where it is fastest: well above the cap of 450. With
    // the cap far away the path must be exactly the same for as long as the object is in range.
    TestWorlds.Builder world =
        TestWorlds.level(40_000, 40_000)
            .body("giant", 20_000, 20_000, 500, 250, 4000)
            .free("probe", 20_600, 20_000, 0, 700, 3)
            .spawn(100, 100, 0);
    Simulation capped = Simulations.create(world.build(), TestWorlds.tuning(), 1);
    Simulation free =
        Simulations.create(world.build(), TestWorlds.tuning().with("speed.softCap", 9000.0), 1);
    int inRange = 0;
    while (Math.hypot(free.view().freeBody(0).x() - 20_000, free.view().freeBody(0).y() - 20_000)
        < 4000) {
      TestWorlds.coast(capped, 1);
      TestWorlds.coast(free, 1);
      assertEquals(free.view().freeBody(0), capped.view().freeBody(0), "tick " + inRange);
      inRange++;
    }
    assertTrue(inRange > 300, "steps in range: " + inRange);
    double leaving =
        Math.hypot(capped.view().freeBody(0).velocityX(), capped.view().freeBody(0).velocityY());
    assertTrue(leaving > 500, "it leaves the range faster than the cap: " + leaving);
    // Out in open space the excess then falls away.
    TestWorlds.coast(capped, 120 * 30);
    assertEquals(
        450.0,
        Math.hypot(capped.view().freeBody(0).velocityX(), capped.view().freeBody(0).velocityY()),
        0.1);
  }

  @Test
  @Krav("FX_R04.15")
  void closeToABodyTheEngineMayTakeTheShipAsFarAboveTheCapAsTheEscapeSpeedThere() {
    // Skimming the giant's surface the escape speed is over 400 e/s: the engine can push the ship
    // well past 450 there, though it could not in open space.
    LevelDef level =
        TestWorlds.level(40_000, 40_000)
            .body("giant", 20_000, 20_000, 500, 250, 4000)
            .spawn(20_000, 20_000 + 520, 0)
            .build();
    // The engine is made strong enough to start so close to the giant.
    Simulation sim =
        Simulations.create(
            level,
            TestWorlds.tuning().with("body.friction", 0.0).with("ship.thrustAccel", 400.0),
            1);
    double fastest = 0;
    for (int tick = 0; tick < 120 * 8; tick++) {
      ShipState ship = sim.view().ship(0);
      // Keep the nose along the direction of travel around the giant.
      float along = (float) (Math.atan2(ship.y() - 20_000, ship.x() - 20_000) - Math.PI / 2);
      TestWorlds.run(sim, 1, new PlayerInput(0f, 1f, 0, along));
      ShipState now = sim.view().ship(0);
      // The engine never takes the ship past the limit where it is. Above the limit only gravity
      // adds speed: at most 250 e/s² here, for one step.
      double limit = 450 + sim.view().escapeSpeedAt(ship.x(), ship.y());
      assertTrue(
          now.speed() <= Math.max(limit, ship.speed()) + 250.0 / 120 + 1e-6,
          "tick " + tick + ": from " + ship.speed() + " to " + now.speed() + ", limit " + limit);
      assertFalse(now.landed());
      fastest = Math.max(fastest, now.speed());
    }
    assertTrue(fastest > 600, "fastest near the giant: " + fastest);
  }
}
