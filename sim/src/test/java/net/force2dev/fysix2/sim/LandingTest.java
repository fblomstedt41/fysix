package net.force2dev.fysix2.sim;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.format.api.Formats;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.RuleSet;
import net.force2dev.fysix2.format.api.ShipDef;
import net.force2dev.fysix2.format.api.TuningSet;
import net.force2dev.fysix2.format.api.WeaponDef;
import net.force2dev.fysix2.sim.api.BodyState;
import net.force2dev.fysix2.sim.api.MatchSetup;
import net.force2dev.fysix2.sim.api.Pilot;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.ShipState;
import net.force2dev.fysix2.sim.api.SimEvent;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.sim.api.Simulations;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/** Coming down on a surface and staying there (FX_R02.11, FX_R04.26, FX_R04.27). */
class LandingTest {

  /** The landable planet of chapter 21 with the ship a given height above its top, nose up. */
  private static Simulation above(double height, double headingDegrees) {
    LevelDef level =
        TestWorlds.level(10_000, 10_000)
            .body("planet", 5000, 5000, 300, 80, 1500)
            .spawn(5000, 5306 + height, headingDegrees)
            .build();
    return Simulations.create(level, TestWorlds.tuning(), 1);
  }

  /** Steps with the nose held straight out from the first body, as a pilot landing on it would. */
  private static List<SimEvent> coastNoseOut(Simulation sim, int ticks) {
    List<SimEvent> events = new ArrayList<>();
    for (int i = 0; i < ticks; i++) {
      BodyState body = sim.view().body(0);
      ShipState ship = sim.view().ship(0);
      float out = (float) Math.atan2(ship.y() - body.y(), ship.x() - body.x());
      events.addAll(TestWorlds.run(sim, 1, new PlayerInput(0f, 0f, 0, out)));
    }
    return events;
  }

  private static List<SimEvent.Landed> landings(List<SimEvent> events) {
    List<SimEvent.Landed> found = new ArrayList<>();
    for (SimEvent event : events) {
      if (event instanceof SimEvent.Landed landed) {
        found.add(landed);
      }
    }
    return found;
  }

  @Test
  @Krav({"FX_R02.11", "FX_R04.11", "FX_R18.19"})
  void aSlowUprightTouchdownLandsTheShipAndItStaysWhereItTouched() {
    // Ten units up: it meets the ground at about 40 e/s, under the limit of 60.
    Simulation sim = above(10, 90);
    List<SimEvent> events = TestWorlds.coast(sim, 120 * 3);
    List<SimEvent.Landed> landed = landings(events);
    assertEquals(1, landed.size(), events.toString());
    assertEquals("planet", landed.get(0).surfaceId());
    assertEquals(SimEvent.Surface.BODY, landed.get(0).surface());
    assertTrue(landed.get(0).speed() > 30 && landed.get(0).speed() < 60, landed.toString());
    ShipState ship = sim.view().ship(0);
    assertTrue(ship.landed());
    assertEquals(5306.0, ship.y(), 1e-9, "it sits on the surface");
    assertEquals(0.0, ship.speed(), 0.0);
    assertEquals(List.of(), TestWorlds.coast(sim, 120 * 60), "and nothing more happens");
  }

  @Test
  @Krav("FX_R02.11")
  void aHardTouchdownBouncesInsteadOfLanding() {
    // A hundred units up: about 126 e/s at the ground, twice the limit.
    Simulation sim = above(100, 90);
    List<SimEvent> events = new ArrayList<>();
    while (events.isEmpty() && sim.tick() < 600) {
      events.addAll(TestWorlds.coast(sim, 1));
    }
    assertEquals(1, events.size(), events.toString());
    SimEvent.Collided hit = (SimEvent.Collided) events.get(0);
    assertTrue(hit.impactSpeed() > 90, "impact speed " + hit.impactSpeed());
    assertFalse(sim.view().ship(0).landed());
    assertTrue(sim.view().ship(0).velocityY() > 20, "it bounced: " + sim.view().ship(0));
    // The bounce is slower than the limit, so the next touchdown is a landing.
    List<SimEvent> later = TestWorlds.coast(sim, 120 * 20);
    assertEquals(1, landings(later).size(), later.toString());
    assertTrue(sim.view().ship(0).landed());
  }

  @Test
  @Krav("FX_R02.11")
  void withTheShippedValuesATouchdownTooHardToLandIsHurtAndOneSoftEnoughIsNot() throws IOException {
    // The game's own tuning, rules and fighter. A touchdown 2 e/s under the landing limit lands and
    // costs nothing; one 2 e/s over it bounces and hurts: no speed is too hard to land and yet
    // free.
    TuningSet tuning = read(ASSETS.resolve("data/tuning.json"), Formats::readTuning);
    double limit = tuning.value("landing.maxSpeed");
    Simulation soft = dropOntoAFloor(tuning, limit - 2);
    List<SimEvent> softly = coastUntilTouchdown(soft);
    assertEquals(limit - 2, touchdownSpeed(softly), 0.6, softly.toString());
    assertEquals(1, landings(softly).size(), softly.toString());
    assertTrue(softly.stream().noneMatch(SimEvent.Damaged.class::isInstance), softly.toString());
    Simulation hard = dropOntoAFloor(tuning, limit + 2);
    List<SimEvent> hardly = coastUntilTouchdown(hard);
    assertEquals(limit + 2, touchdownSpeed(hardly), 0.6, hardly.toString());
    assertEquals(List.of(), landings(hardly), hardly.toString());
    assertTrue(hardly.stream().anyMatch(SimEvent.Damaged.class::isInstance), hardly.toString());
    assertTrue(hard.view().ship(0).velocityY() > 0, "it bounced: " + hard.view().ship(0));
  }

  private static final Path ASSETS = Path.of("..", "assets");

  /**
   * The shipped fighter upright over a floor, under a uniform pull of 100 e/s², from the height
   * that makes it meet the floor at a speed.
   */
  private static Simulation dropOntoAFloor(TuningSet tuning, double speed) throws IOException {
    double gravity = 100;
    double radius = tuning.value("ship.radius");
    LevelDef level =
        TestWorlds.level(4000, 4000)
            .box("floor", 0, 0, 4000, 40)
            .uniformGravity(0, -gravity)
            .spawn(2000, 40 + radius + speed * speed / (2 * gravity), 90)
            .build();
    ShipDef fighter = read(ASSETS.resolve("data/ships/fighter.json"), Formats::readShip);
    List<WeaponDef> weapons = new ArrayList<>();
    try (var files = Files.list(ASSETS.resolve("data/weapons"))) {
      for (Path file : files.sorted().toList()) {
        weapons.add(read(file, Formats::readWeapon));
      }
    }
    RuleSet rules = read(ASSETS.resolve("data/rules/modern.json"), Formats::readRules);
    return Simulations.create(
        new MatchSetup(level, tuning, rules, weapons, List.of(new Pilot(fighter, 0, 3)), 0L));
  }

  /** Coasts until the first contact, and one step more. */
  private static List<SimEvent> coastUntilTouchdown(Simulation sim) {
    List<SimEvent> events = new ArrayList<>();
    while (events.stream().noneMatch(SimEvent.Collided.class::isInstance) && sim.tick() < 1200) {
      events.addAll(TestWorlds.coast(sim, 1));
    }
    events.addAll(TestWorlds.coast(sim, 1));
    return events;
  }

  private static double touchdownSpeed(List<SimEvent> events) {
    return events.stream()
        .filter(SimEvent.Collided.class::isInstance)
        .map(SimEvent.Collided.class::cast)
        .findFirst()
        .orElseThrow()
        .impactSpeed();
  }

  private interface Reader<T> {
    T read(InputStream in, String source);
  }

  private static <T> T read(Path file, Reader<T> reader) throws IOException {
    try (InputStream in = Files.newInputStream(file)) {
      return reader.read(in, file.toString());
    }
  }

  @Test
  @Krav("FX_R02.11")
  void aShipLeaningMoreThanTwentyDegreesFromTheSurfaceDoesNotLand() {
    Simulation leaning = above(5, 90 - 25);
    TestWorlds.coast(leaning, 120 * 5);
    assertFalse(leaning.view().ship(0).landed(), "25 degrees off the normal");
    Simulation within = above(5, 90 - 15);
    TestWorlds.coast(within, 120 * 5);
    assertTrue(within.view().ship(0).landed(), "15 degrees off the normal");
    // A ship on its side rights itself with the steering and then lands.
    TestWorlds.run(leaning, 120, new PlayerInput(0f, 0f, 0, (float) (Math.PI / 2)));
    assertTrue(leaning.view().ship(0).landed());
  }

  @Test
  @Krav("FX_R04.27")
  void aLandedShipStaysUntilTheEngineIsUsedAndThenLifts() {
    Simulation sim = above(0, 90);
    TestWorlds.coast(sim, 10);
    assertTrue(sim.view().ship(0).landed(), "standing on the surface at the start is landed");
    // Turning does not let go.
    TestWorlds.run(sim, 60, TestWorlds.turn(1f));
    assertTrue(sim.view().ship(0).landed());
    TestWorlds.run(sim, 120, new PlayerInput(0f, 0f, 0, (float) (Math.PI / 2)));
    TestWorlds.run(sim, 60, TestWorlds.thrust());
    ShipState ship = sim.view().ship(0);
    assertFalse(ship.landed());
    // Half a second at 200 e/s² upward against a pull of 80 that weakens with height.
    assertTrue(ship.velocityY() > 59 && ship.velocityY() < 66, "speed up: " + ship.velocityY());
    assertTrue(ship.y() > 5306 + 10);
  }

  @Test
  @Krav({"FX_R04.27", "FX_R04.26"})
  void aShipLandedOnAMoonInOrbitRidesAlongForTenMinutesWithoutMovingOnIt() {
    // The moon of chapter 21: radius 150, moving at 120 e/s. The ship starts at rest on the
    // moon's outer side, nose out, and the moon's surface slides past it at 120 e/s. Friction
    // carries it along until it lies still on the surface; the landing is then measured against
    // the moon's own motion, not against the world.
    double period = 2 * Math.PI * 1600 / 120;
    LevelDef level =
        TestWorlds.level(12_000, 12_000)
            .orbiting("moon", 150, 200, 900, 6000, 6000, 1600, period, 0)
            .spawn(7600 + 156, 6000, 0)
            .build();
    Simulation sim = Simulations.create(level, TestWorlds.tuning(), 1);
    // For the first seconds the ship slides: the surface passes under it faster than a ship may
    // land on, and friction speeds it up until it keeps pace. The pilot keeps the nose pointing
    // out from the moon meanwhile.
    assertEquals(List.of(), landings(coastNoseOut(sim, 60)), "not landed while it slides");
    List<SimEvent> first = coastNoseOut(sim, 120 * 20);
    assertEquals(1, landings(first).size(), first.toString());
    assertTrue(landings(first).get(0).speed() < 60, "measured against the moon, not the world");
    BodyState moon = sim.view().body(0);
    ShipState ship = sim.view().ship(0);
    double restX = ship.x() - moon.x();
    double restY = ship.y() - moon.y();
    assertEquals(156.0, Math.hypot(restX, restY), 1e-9);
    List<SimEvent> events = new ArrayList<>();
    for (int tick = 0; tick < 120 * 600; tick++) {
      events.addAll(TestWorlds.coast(sim, 1));
      moon = sim.view().body(0);
      ship = sim.view().ship(0);
      assertEquals(restX, ship.x() - moon.x(), 1e-9, "tick " + tick);
      assertEquals(restY, ship.y() - moon.y(), 1e-9, "tick " + tick);
    }
    assertEquals(List.of(), events, "ten minutes without a single event");
    assertTrue(ship.landed());
    assertEquals(120.0, ship.speed(), 0.01, "it has the moon's speed");
    // The moon has gone more than five times around and the ship with it.
    assertTrue(Math.hypot(ship.x() - 7756, ship.y() - 6000) > 100);
  }

  @Test
  @Krav("FX_R04.27")
  void aShipLandedOnAMoonInOrbitTakesNoDamageInTenMinutesUnderTheRulesOfADuel() {
    // The same moon as above, but under Modern, where walls, bodies and ships do damage. The
    // flight lab's rules have no damage at all, so the test above cannot show this.
    double period = 2 * Math.PI * 1600 / 120;
    LevelDef level =
        TestWorlds.level(12_000, 12_000)
            .orbiting("moon", 150, 200, 900, 6000, 6000, 1600, period, 0)
            .spawn(7600 + 156, 6000, 0)
            .build();
    Simulation sim =
        Simulations.create(TestWorlds.match(level, TestWorlds.modern(), TestWorlds.fighter()));
    List<SimEvent> settling = coastNoseOut(sim, 60 + 120 * 20);
    assertEquals(1, landings(settling).size(), settling.toString());
    double hull = sim.view().status(0).hull();
    double shield = sim.view().status(0).shield();
    List<SimEvent> events = new ArrayList<>();
    for (int tick = 0; tick < 120 * 600; tick++) {
      events.addAll(TestWorlds.coast(sim, 1));
    }
    assertEquals(List.of(), events, "ten minutes without a single event, damage among them");
    assertEquals(hull, sim.view().status(0).hull());
    assertEquals(shield, sim.view().status(0).shield());
    assertTrue(sim.view().ship(0).landed());
  }

  @Test
  @Krav("FX_R02.11")
  void aShipCanLandOnAWallToo() {
    // A floor, and a pull toward it from a body far below.
    LevelDef level =
        TestWorlds.level(4000, 6000)
            .box("floor", 0, 3000, 4000, 3040)
            .body("below", 2000, 1000, 300, 80, 3000)
            .spawn(2000, 3056, 90)
            .build();
    Simulation sim = Simulations.create(level, TestWorlds.tuning(), 1);
    List<SimEvent> events = TestWorlds.coast(sim, 120 * 5);
    List<SimEvent.Landed> landed = landings(events);
    assertEquals(1, landed.size(), events.toString());
    assertEquals(SimEvent.Surface.WALL, landed.get(0).surface());
    assertEquals("floor", landed.get(0).surfaceId());
    assertEquals(3046.0, sim.view().ship(0).y(), 1e-9);
    assertEquals(List.of(), TestWorlds.coast(sim, 120 * 30));
  }

  @Test
  @Krav("FX_R02.11")
  void aShipUsingItsEngineDoesNotLand() {
    // Thrusting straight down into the planet: pressed against it, but not landed.
    Simulation sim = above(0, -90);
    TestWorlds.run(sim, 240, TestWorlds.thrust());
    assertFalse(sim.view().ship(0).landed());
    assertEquals(5306.0, sim.view().ship(0).y(), 1e-6);
  }

  @Test
  @Krav("FX_R02.11")
  void aShipSlidingFastAlongASurfaceDoesNotLandUntilFrictionHasSlowedIt() {
    // A floor above a large body that pulls 73 e/s² there. The ship stands on the floor right
    // above the body's centre and is thrown along the floor at 300 e/s by an explosion beside it.
    LevelDef level =
        TestWorlds.level(40_000, 12_000)
            .box("floor", 10_000, 6100, 30_000, 6140)
            .body("below", 20_000, 3000, 3000, 80, 9000)
            .spawn(20_000, 6146, 90)
            .build();
    Simulation sim = Simulations.create(level, TestWorlds.tuning(), 1);
    TestWorlds.coast(sim, 10);
    assertTrue(sim.view().ship(0).landed(), "landed on the floor to begin with");
    sim.step(
        new net.force2dev.fysix2.sim.api.TickInput(
            sim.tick(),
            List.of(PlayerInput.NONE),
            // 5 e beside the ship, so that the front reaches it in the first step (0040).
            List.of(
                new net.force2dev.fysix2.sim.api.Command.Explode(
                    19_995, 6146, 300 / (1 - 5.0 / 1000), 1000))),
        event -> {});
    ShipState thrown = sim.view().ship(0);
    assertTrue(thrown.velocityX() > 250, "thrown along the floor: " + thrown);
    // It is not landed again in the next step, though it touches the floor slowly: it slides.
    TestWorlds.coast(sim, 30);
    ShipState sliding = sim.view().ship(0);
    assertTrue(!sliding.landed(), "still sliding at " + sliding.velocityX());
    assertTrue(
        sliding.velocityX() > 100 && sliding.velocityX() < thrown.velocityX(),
        "from " + thrown.velocityX() + " to " + sliding.velocityX());
    assertEquals(6146.0, sliding.y(), 1.0, "along the floor, not off it");
    // Friction slows it, and when it slides no faster than 20 e/s it lands.
    double speedAtLanding = Double.NaN;
    for (int tick = 0; tick < 120 * 120 && Double.isNaN(speedAtLanding); tick++) {
      double before = sim.view().ship(0).velocityX();
      if (!landings(TestWorlds.coast(sim, 1)).isEmpty()) {
        speedAtLanding = before;
      }
    }
    assertTrue(
        speedAtLanding <= 20.5 && speedAtLanding > 5, "slide when it landed: " + speedAtLanding);
    assertTrue(sim.view().ship(0).landed());
    assertEquals(0.0, sim.view().ship(0).speed(), 0.0);
  }

  @Test
  @Krav("FX_R04.28")
  void aLandedShipLetsGoWhenWhatItRidesOnCarriesItIntoAWall() {
    for (double speed : new double[] {30, 120}) {
      carriedIntoAWall(speed);
    }
  }

  /**
   * The ship rides on the right-hand side of a moon that goes around (6000, 6000) at a given speed.
   * A small wall stands just outside the path of the moon's surface, in the way of the ship: twelve
   * degrees into the orbit the moon carries the ship straight at it. The ship must let go and be
   * pushed aside, never end up in the wall, and never sit landed where it overlaps the wall (the
   * fault the physics reviewer found at slow speeds).
   */
  private static void carriedIntoAWall(double speed) {
    double period = 2 * Math.PI * 1600 / speed;
    LevelDef level =
        TestWorlds.level(12_000, 12_000)
            .orbiting("moon", 150, 200, 900, 6000, 6000, 1600, period, 0)
            .box("wall", 7719, 6330, 7760, 6340)
            .spawn(7600 + 156, 6000, 0)
            .build();
    Simulation sim = Simulations.create(level, TestWorlds.tuning(), 1);
    // An explosion straight behind the ship gives it the moon's own speed, so that it settles on
    // the moon's outer side with its nose out.
    sim.step(
        new net.force2dev.fysix2.sim.api.TickInput(
            0,
            List.of(PlayerInput.NONE),
            // 5 e behind it, so that the front reaches it in the first step (0040).
            List.of(
                new net.force2dev.fysix2.sim.api.Command.Explode(
                    7756, 5995, speed / (1 - 5.0 / 1000), 1000))),
        event -> {});
    coastNoseOut(sim, 180);
    ShipState riding = sim.view().ship(0);
    assertTrue(riding.landed(), speed + " e/s: riding on the moon before the wall: " + riding);
    boolean letGo = false;
    int landedInWall = 0;
    for (int tick = 0; tick < (int) (120 * 30 * 120 / speed); tick++) {
      coastNoseOut(sim, 1);
      ShipState ship = sim.view().ship(0);
      letGo |= !ship.landed();
      double nearestX = Math.max(7719, Math.min(7760, ship.x()));
      double nearestY = Math.max(6330, Math.min(6340, ship.y()));
      double overlap = 6 - Math.hypot(ship.x() - nearestX, ship.y() - nearestY);
      assertTrue(
          overlap < 0.5,
          speed
              + " e/s: the ship is "
              + overlap
              + " e into the wall at tick "
              + tick
              + ": "
              + ship);
      landedInWall += ship.landed() && overlap > 1e-6 ? 1 : 0;
    }
    assertTrue(letGo, speed + " e/s: the ship should have let go of the moon at the wall");
    assertEquals(0, landedInWall, speed + " e/s: steps landed while overlapping the wall");
  }

  @Test
  @Krav("FX_R04.26")
  void aMoonThatRunsIntoAShipHitsItAtItsOwnSpeedAndTheShipDoesNotLand() {
    // A moon without pull, moving at 120 e/s around (6000, 6000). The ship starts outside the
    // moon's path, 73 degrees ahead of it, drifts slowly inward into the path and turns its nose
    // the way the moon is going, so that the moon's front meets the ship's tail end on.
    // Measured against the world the ship hardly moves toward the surface and would land; measured
    // against the moon's surface it is struck at about 120 e/s and is thrown forward.
    double period = 2 * Math.PI * 1600 / 120;
    double ahead = Math.toRadians(73);
    double startX = 6000 + 1770 * Math.cos(ahead);
    double startY = 6000 + 1770 * Math.sin(ahead);
    LevelDef level =
        TestWorlds.level(12_000, 12_000)
            .orbiting("moon", 150, 0, 900, 6000, 6000, 1600, period, 0)
            .spawn(startX, startY, Math.toDegrees(ahead) + 180)
            .build();
    Simulation sim = Simulations.create(level, TestWorlds.tuning(), 1);
    TestWorlds.run(sim, 6, TestWorlds.thrust());
    float along = (float) (ahead + Math.PI / 2);
    List<SimEvent> events = new ArrayList<>();
    for (int tick = 0; tick < 120 * 40 && events.isEmpty(); tick++) {
      events.addAll(TestWorlds.run(sim, 1, new PlayerInput(0f, 0f, 0, along)));
    }
    assertTrue(!events.isEmpty(), "the moon should have reached the ship");
    assertTrue(events.get(0) instanceof SimEvent.Collided, events.toString());
    SimEvent.Collided hit = (SimEvent.Collided) events.get(0);
    assertEquals("moon", hit.surfaceId());
    assertTrue(hit.impactSpeed() > 90, "struck at the moon's speed: " + hit.impactSpeed());
    assertTrue(!sim.view().ship(0).landed());
    assertTrue(sim.view().ship(0).speed() > 120, "thrown ahead of the moon: " + sim.view().ship(0));
  }

  @Test
  @Krav("FX_R04.28")
  void aShipRidingOnAMoonPastAWallItBrushesNeverSitsLandedInTheWall() {
    // The physics reviewer's case: a ship 12 e across rides on a moon that passes a wall 11 e
    // outside its surface, so the ship brushes the wall by 1 e. At 30 e/s it used to let go and
    // land again in the same step, back in the wall, for four seconds on end.
    for (double speed : new double[] {30, 120}) {
      ridePastWall(speed, 11);
      ridePastWall(speed, 9);
    }
  }

  private static String where(double speed, double gap) {
    return speed + " e/s, gap " + gap + ": ";
  }

  private static TestWorlds.Builder moonWorld(double speed) {
    double start = Math.toRadians(-30);
    double moonX = 10_000 + 2000 * Math.cos(start);
    double moonY = 10_000 + 2000 * Math.sin(start);
    return TestWorlds.level(20_000, 20_000)
        .orbiting("moon", 150, 200, 900, 10_000, 10_000, 2000, 2 * Math.PI * 2000 / speed, -30)
        .spawn(moonX + 158 * Math.cos(start), moonY + 158 * Math.sin(start), -30);
  }

  /** Coasts with the nose out from the moon until the ship has landed; returns the steps taken. */
  private static int landOnMoon(Simulation sim) {
    for (int tick = 0; tick < 120 * 30; tick++) {
      if (sim.view().ship(0).landed()) {
        return tick;
      }
      coastNoseOut(sim, 1);
    }
    throw new AssertionError("the ship never landed on the moon");
  }

  private static void ridePastWall(double speed, double gap) {
    // A first flight finds where on the moon the ship comes to sit.
    Simulation probe = Simulations.create(moonWorld(speed).build(), TestWorlds.tuning(), 1);
    landOnMoon(probe);
    ShipState sat = probe.view().ship(0);
    BodyState moon = probe.view().body(0);
    double side = Math.atan2(sat.y() - moon.y(), sat.x() - moon.x());
    // The wall stands across the orbit in that direction from the orbit's centre: when the moon
    // gets there, the ship is at its outermost and reaches 1 e (or 3 e) past the wall's face.
    double nx = Math.cos(side);
    double ny = Math.sin(side);
    double tx = -ny;
    double ty = nx;
    double face = 2000 + 150 + gap;
    double cx = 10_000 + nx * face;
    double cy = 10_000 + ny * face;
    // The wall is kept short enough not to touch the start point, which lies in the same ring.
    double apart = Math.abs(Math.IEEEremainder(side - Math.toRadians(-30), 2 * Math.PI)) * 2158;
    double half = Math.min(200, apart - 20);
    assertTrue(half > 10, where(speed, gap) + "the ship sat too close to its start: " + apart);
    Simulation sim =
        Simulations.create(
            moonWorld(speed)
                .wall(
                    "wall",
                    cx - tx * half,
                    cy - ty * half,
                    cx + nx - tx * half,
                    cy + ny - ty * half,
                    cx + nx + tx * half,
                    cy + ny + ty * half,
                    cx + tx * half,
                    cy + ty * half)
                .build(),
            TestWorlds.tuning(),
            1);
    landOnMoon(sim);
    int landedInWall = 0;
    double deepest = -100;
    int orbit = (int) (120 * 2 * Math.PI * 2000 / speed);
    for (int tick = 0; tick < orbit + 120 * 10; tick++) {
      TestWorlds.coast(sim, 1);
      ShipState ship = sim.view().ship(0);
      double relX = ship.x() - cx;
      double relY = ship.y() - cy;
      if (Math.abs(relX * tx + relY * ty) > half) {
        continue;
      }
      double overlap = 6 + relX * nx + relY * ny;
      deepest = Math.max(deepest, overlap);
      landedInWall += ship.landed() && overlap > 1e-6 ? 1 : 0;
    }
    String where = where(speed, gap);
    assertTrue(deepest > -2, where + "the moon should have carried the ship to the wall");
    assertEquals(0, landedInWall, where + "steps landed while in the wall");
    assertTrue(deepest < 0.25, where + "deepest into the wall " + deepest);
  }
}
