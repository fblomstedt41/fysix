package net.force2dev.fysix2.sim;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.format.api.FormatVersion;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.format.api.ShipDef;
import net.force2dev.fysix2.format.api.TurretDef;
import net.force2dev.fysix2.format.api.WeaponDef;
import net.force2dev.fysix2.sim.api.MatchSetup;
import net.force2dev.fysix2.sim.api.Pilot;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.ShotState;
import net.force2dev.fysix2.sim.api.SimEvent;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.sim.api.Simulations;
import net.force2dev.fysix2.sim.api.TickInput;
import net.force2dev.fysix2.sim.api.TurretState;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/** The cannon turret: a fixed weapon that aims by itself (FX_R07.03.07, FX_R06.10). */
class TurretTest {

  private static final double STEP = 1.0 / 120;

  /** A fighter whose hull lasts, so that every hit can be counted. */
  private static ShipDef tough() {
    ShipDef f = TestWorlds.fighter();
    return new ShipDef(
        FormatVersion.SHIP,
        "tough",
        f.shape(),
        f.radius(),
        f.mass(),
        f.engineForce(),
        f.turnRate(),
        1_000_000,
        0,
        f.shieldDelay(),
        f.shieldRate(),
        f.energy(),
        f.energyRate(),
        f.fuel(),
        f.fuelMass(),
        List.of("cannon"));
  }

  /**
   * The cannon with a shot that weighs nothing, so that a hit does not push the ship off its
   * straight course and the geometry of the aim alone is tested.
   */
  private static WeaponDef weightless() {
    return new WeaponDef(FormatVersion.WEAPON, "cannon", 600, 6, 0, 1.5, 10, 0, 3, 1, 4, 0, 12);
  }

  /** A match with one tough ship of team 0, and a turret aim of the given tolerance in degrees. */
  private static Simulation match(LevelDef level, double tolerance) {
    return Simulations.create(
        new MatchSetup(
            level,
            TestWorlds.tuning().with("turret.aimTolerance", tolerance),
            TestWorlds.modern(),
            List.of(weightless()),
            List.of(new Pilot(tough(), 0, 3)),
            0L));
  }

  private static TurretDef turret(
      double x, double y, int team, double direction, double view, double rate, double hull) {
    return new TurretDef("torn", x, y, team, "cannon", direction, view, rate, hull);
  }

  private static List<SimEvent> step(Simulation sim, PlayerInput input) {
    List<SimEvent> events = new ArrayList<>();
    sim.step(new TickInput(sim.tick(), List.of(input), List.of()), events::add);
    return events;
  }

  private static long count(List<SimEvent> events, Class<?> type) {
    return events.stream().filter(type::isInstance).count();
  }

  private static long hits(List<SimEvent> events) {
    return events.stream()
        .filter(e -> e instanceof SimEvent.Damaged d && d.cause() == SimEvent.DamageCause.SHOT)
        .count();
  }

  @Test
  @Krav({"FX_R07.03.07", "FX_R06.10"})
  void everyShotItFiresHitsAShipThatFliesStraightAtAConstantSpeedWithoutGravity() {
    // The ship speeds up below the turret's view, then coasts east across it at 200 e/s.
    LevelDef level =
        TestWorlds.level(4000, 3000)
            .turret(turret(2000, 1000, 1, 90, 120, 360, 0))
            .spawn(800, 1300, 0)
            .build();
    Simulation sim = match(level, 1e-6);
    List<SimEvent> events = new ArrayList<>();
    for (int t = 0; t < 120; t++) {
      events.addAll(step(sim, TestWorlds.thrust()));
    }
    assertEquals(0, count(events, SimEvent.TurretFired.class), "out of view while it speeds up");
    double speed = sim.view().ship(0).velocityX();
    for (int t = 0; t < 120 * 12; t++) {
      events.addAll(step(sim, PlayerInput.NONE));
      assertEquals(speed, sim.view().ship(0).velocityX(), "straight and at a constant speed");
    }
    long fired = count(events, SimEvent.TurretFired.class);
    assertTrue(fired >= 10, "it fired " + fired);
    assertEquals(fired, hits(events), "every shot it fired hit");
    assertTrue(
        events.stream()
            .filter(e -> e instanceof SimEvent.Damaged)
            .allMatch(e -> ((SimEvent.Damaged) e).by() == -1),
        "a turret's hit is no ship's");
  }

  @Test
  @Krav("FX_R06.10")
  void itLeadsForTheLevelsDragOnItsShotAndHitsAShipThatHoldsItsSpeed() {
    // The level's drag slows the shot on its way, 600 e at 600 e/s, so a turret that led for the
    // muzzle speed alone shot behind a ship crossing at 200 e/s: none hit (flight lab W6, B2). The
    // ship holds its speed against the drag with its engine, so it flies straight at a constant
    // speed, as the turret assumes.
    double drag = 0.1;
    LevelDef level =
        TestWorlds.level(4000, 3000)
            .drag(drag)
            .turret(turret(2000, 1000, 1, 90, 120, 360, 0))
            .spawn(400, 1600, 0)
            .build();
    Simulation sim = match(level, 1e-6);
    List<SimEvent> events = new ArrayList<>();
    while (sim.view().ship(0).velocityX() < 200) {
      events.addAll(step(sim, TestWorlds.thrust()));
    }
    assertEquals(0, count(events, SimEvent.TurretFired.class), "out of view while it speeds up");
    double keep = StrictMath.exp(-drag * STEP);
    for (int t = 0; t < 120 * 15; t++) {
      double speed = sim.view().ship(0).velocityX();
      double hold = speed * (1 - keep) / (keep * sim.view().status(0).acceleration() * STEP);
      events.addAll(step(sim, new PlayerInput(0f, (float) hold, 0, Float.NaN)));
      assertEquals(speed, sim.view().ship(0).velocityX(), 0.01, "a constant speed");
    }
    long fired = count(events, SimEvent.TurretFired.class);
    assertTrue(fired >= 10, "it fired " + fired);
    assertEquals(fired, hits(events), "every shot it fired hit");
  }

  @Test
  @Krav({"FX_R07.03.07", "FX_R06.10"})
  void itAimsAtTheShipAsIfThereWereNoGravityAndSoMissesWhereGravityBendsTheShot() {
    // A ship standing on a floor; the turret level with it, 600 e off. Shot straight, the shot
    // falls short in a pull of 100 e/s²; without the pull it hits.
    for (boolean gravity : new boolean[] {false, true}) {
      TestWorlds.Builder builder =
          TestWorlds.level(3000, 2000)
              .box("golv", 0, 0, 3000, 100)
              .turret(turret(900, 109, 1, 0, 360, 360, 0))
              .spawn(1500, 106.5, 90);
      if (gravity) {
        builder.uniformGravity(0, -100);
      }
      Simulation sim = match(builder.build(), 1e-6);
      List<SimEvent> events = new ArrayList<>();
      for (int t = 0; t < 120 * 4; t++) {
        List<SimEvent> now = step(sim, PlayerInput.NONE);
        events.addAll(now);
        for (SimEvent e : now) {
          if (e instanceof SimEvent.TurretFired) {
            // Where it aimed: from the ship's state as the shot left, as if it flew on straight.
            double px = sim.view().ship(0).x() - 900;
            double py = sim.view().ship(0).y() - 109;
            double vx = sim.view().ship(0).velocityX();
            double vy = sim.view().ship(0).velocityY();
            double meet = lead(px, py, vx, vy, 600);
            double expected = StrictMath.atan2(py + vy * meet, px + vx * meet);
            ShotState shot = newest(sim);
            double angle = StrictMath.atan2(shot.velocityY(), shot.velocityX());
            assertEquals(expected, angle, 1e-9, "aimed for the shot's speed alone");
          }
        }
      }
      assertTrue(count(events, SimEvent.TurretFired.class) > 10);
      if (gravity) {
        assertTrue(sim.view().ship(0).landed(), "the ship stands on the floor");
        assertEquals(0, hits(events), "with gravity every shot falls short");
      } else {
        // Shot by shot: each hits after the time the shot takes to the ship's edge, 592.5 e at
        // 600 e/s, or 118.5 steps; only the last are still on their way.
        List<Long> fired =
            events.stream()
                .filter(e -> e instanceof SimEvent.TurretFired)
                .map(SimEvent::tick)
                .toList();
        List<Long> hit =
            events.stream()
                .filter(
                    e -> e instanceof SimEvent.Damaged d && d.cause() == SimEvent.DamageCause.SHOT)
                .map(SimEvent::tick)
                .toList();
        long end = sim.tick();
        int arrived = 0;
        for (long t : fired) {
          arrived += t + 121 <= end ? 1 : 0;
        }
        assertTrue(arrived > 10);
        assertTrue(hit.size() >= arrived, hit.size() + " hits of " + arrived + " shots");
        for (int k = 0; k < arrived; k++) {
          long flight = hit.get(k) - fired.get(k);
          assertTrue(
              flight >= 118 && flight <= 120, "shot " + k + " hit after " + flight + " steps");
        }
      }
    }
  }

  /** The least positive time in which a shot from the origin at a speed meets a straight flier. */
  private static double lead(double px, double py, double vx, double vy, double speed) {
    double a = vx * vx + vy * vy - speed * speed;
    double b = 2 * (px * vx + py * vy);
    double c = px * px + py * py;
    double root = Math.sqrt(b * b - 4 * a * c);
    double first = (-b - root) / (2 * a);
    double second = (-b + root) / (2 * a);
    return first > 0 && (second <= 0 || first < second) ? first : second;
  }

  /** The shot that left last: the youngest. */
  private static ShotState newest(Simulation sim) {
    ShotState newest = sim.view().shot(0);
    for (int i = 1; i < sim.view().shotCount(); i++) {
      if (sim.view().shot(i).age() < newest.age()) {
        newest = sim.view().shot(i);
      }
    }
    return newest;
  }

  @Test
  @Krav({"FX_R07.03.07", "FX_R06.10"})
  void itsBarrelTurnsNoFasterThanItsRate() {
    // A ship stands behind the turret's barrel; the barrel turns half a turn to it at 45°/s.
    LevelDef level =
        TestWorlds.level(4000, 3000)
            .turret(turret(2000, 1500, 1, 0, 360, 45, 0))
            .spawn(1500, 1500, 0)
            .build();
    Simulation sim = match(level, 1);
    double before = sim.view().turret(0).heading();
    double most = Math.toRadians(45) * STEP;
    int firstShot = -1;
    for (int t = 0; t < 120 * 5; t++) {
      List<SimEvent> now = step(sim, PlayerInput.NONE);
      double heading = sim.view().turret(0).heading();
      double turned = Math.abs(Math.IEEEremainder(heading - before, 2 * Math.PI));
      assertTrue(turned <= most + 1e-12, "turned " + Math.toDegrees(turned) + "° in a step");
      before = heading;
      if (firstShot < 0 && count(now, SimEvent.TurretFired.class) > 0) {
        firstShot = t;
      }
    }
    // Half a turn at 45°/s takes 4 s; it fires once within a degree of the ship.
    assertTrue(firstShot >= 120 * 4 - 3 && firstShot <= 120 * 4, "first shot at step " + firstShot);
    assertEquals(Math.PI, Math.abs(sim.view().turret(0).heading()), 1e-9, "on the ship");
  }

  @Test
  @Krav({"FX_R07.03.07", "FX_R06.10"})
  void itFiresOnlyAtAShipWithinItsFieldOfViewAndTheBarrelNeverLeavesIt() {
    // The turret looks up with a view of 60°. A ship to its right is in reach but out of view.
    for (double[] place : new double[][] {{2600, 1000, 0}, {2100, 1500, 1}}) {
      LevelDef level =
          TestWorlds.level(4000, 3000)
              .turret(turret(2000, 1000, -1, 90, 60, 360, 0))
              .spawn(place[0], place[1], 0)
              .build();
      Simulation sim = match(level, 2);
      List<SimEvent> events = new ArrayList<>();
      for (int t = 0; t < 240; t++) {
        events.addAll(step(sim, PlayerInput.NONE));
        TurretState turret = sim.view().turret(0);
        double off = Math.IEEEremainder(turret.heading() - Math.PI / 2, 2 * Math.PI);
        assertTrue(Math.abs(off) <= Math.toRadians(30) + 1e-12, "the barrel stays in view");
      }
      if (place[2] == 0) {
        assertEquals(0, count(events, SimEvent.TurretFired.class), "out of view: not a shot");
        assertEquals(Math.PI / 2, sim.view().turret(0).heading(), 1e-12, "nor a turn");
      } else {
        assertTrue(count(events, SimEvent.TurretFired.class) > 0, "in view: it fires");
      }
    }
  }

  @Test
  @Krav("FX_R07.03.07")
  void itNeverAimsAtAShipOfItsOwnTeamNorThroughAWall() {
    for (int variant = 0; variant < 2; variant++) {
      TestWorlds.Builder builder =
          TestWorlds.level(4000, 3000)
              .turret(turret(2000, 1000, variant == 0 ? 0 : 1, 90, 360, 360, 0))
              .spawn(2000, 1500, 0);
      if (variant == 1) {
        builder.box("skärm", 1900, 1200, 2100, 1250);
      }
      Simulation sim = match(builder.build(), 2);
      List<SimEvent> events = new ArrayList<>();
      for (int t = 0; t < 240; t++) {
        events.addAll(step(sim, PlayerInput.NONE));
      }
      assertEquals(0, count(events, SimEvent.TurretFired.class), "variant " + variant);
    }
  }

  @Test
  @Krav("FX_R07.03.07")
  void aTurretWithAHullIsDestroyedByShotsAndFiresNoMore() {
    // The ship faces the turret, which faces the ship; both fire.
    LevelDef level =
        TestWorlds.level(4000, 3000)
            .turret(turret(2400, 1500, 1, 180, 360, 360, 30))
            .spawn(2000, 1500, 0)
            .build();
    Simulation sim = match(level, 2);
    PlayerInput fire = new PlayerInput(0f, 0f, PlayerInput.BUTTON_FIRE, Float.NaN);
    List<SimEvent> events = new ArrayList<>();
    for (int t = 0; t < 120 * 3; t++) {
      events.addAll(step(sim, fire));
    }
    SimEvent.ObjectDestroyed gone =
        events.stream()
            .filter(e -> e instanceof SimEvent.ObjectDestroyed)
            .map(e -> (SimEvent.ObjectDestroyed) e)
            .findFirst()
            .orElseThrow();
    assertEquals("torn", gone.id());
    assertEquals(0, gone.by(), "booked on the ship that shot it");
    assertTrue(sim.view().turret(0).destroyed());
    assertFalse(
        events.stream()
            .anyMatch(e -> e instanceof SimEvent.TurretFired f && f.tick() > gone.tick()),
        "no shot after it was destroyed");
    assertEquals(0, sim.view().freeBodyCount(), "its body is gone");
    assertEquals(new Point(2400, 1500), new Point(gone.x(), gone.y()));
  }

  @Test
  @Krav("FX_R07.03.07")
  void itFiresTheWeaponItNamesAndAMatchWithoutThatWeaponIsRefused() {
    LevelDef level =
        TestWorlds.level(4000, 3000)
            .turret(new TurretDef("torn", 2000, 1000, 1, "bomb", 90, 360, 360, 0))
            .spawn(2000, 1300, 0)
            .build();
    List<WeaponDef> both = List.of(weightless(), TestWorlds.bomb());
    Simulation sim =
        Simulations.create(
            new MatchSetup(
                level,
                TestWorlds.tuning(),
                TestWorlds.modern(),
                both,
                List.of(new Pilot(tough(), 0, 3)),
                0L));
    List<SimEvent> events = new ArrayList<>();
    for (int t = 0; t < 120; t++) {
      events.addAll(step(sim, PlayerInput.NONE));
    }
    List<String> fired =
        events.stream()
            .filter(e -> e instanceof SimEvent.TurretFired)
            .map(e -> ((SimEvent.TurretFired) e).weaponId())
            .toList();
    assertFalse(fired.isEmpty());
    assertTrue(fired.stream().allMatch("bomb"::equals), "the second weapon of the match: " + fired);
    List<String> problems =
        Simulations.check(
            new MatchSetup(
                level,
                TestWorlds.tuning(),
                TestWorlds.modern(),
                List.of(weightless()),
                List.of(new Pilot(tough(), 0, 3)),
                0L));
    assertTrue(
        problems.stream().anyMatch(p -> p.startsWith("turrets[torn]: fires the weapon 'bomb'")),
        problems.toString());
  }

  @Test
  @Krav("FX_R07.03.07")
  void itDoesNotAimThroughAPlanetAndMayNotStandInTheWayOfAMoon() {
    // The ship stands behind a planet, seen from the turret.
    LevelDef behind =
        TestWorlds.level(4000, 3000)
            .body("klot", 2000, 1500, 100, 10, 300)
            .turret(turret(2000, 1300, 1, 90, 360, 360, 0))
            .spawn(2000, 1700, 0)
            .build();
    Simulation sim = match(behind, 2);
    List<SimEvent> events = new ArrayList<>();
    for (int t = 0; t < 240; t++) {
      events.addAll(step(sim, PlayerInput.NONE));
    }
    assertEquals(0, count(events, SimEvent.TurretFired.class), "the planet is in the way");
    // A turret on a moon's circle would be run over: nothing pushes an anchored object aside.
    LevelDef inTheWay =
        TestWorlds.level(4000, 3000)
            .orbiting("måne", 50, 10, 200, 2000, 1500, 400, 30, 0)
            .turret(turret(2000, 1900, 1, 90, 360, 360, 0))
            .spawn(500, 500, 0)
            .build();
    List<String> problems = Simulations.check(inTheWay, TestWorlds.tuning(), 1);
    assertTrue(
        problems.stream().anyMatch(p -> p.startsWith("turrets[torn]: in the path of the body")),
        problems.toString());
  }

  @Test
  @Krav({"FX_R07.03.07", "FX_R07.04"})
  void aTurretGivenAWeaponThatLaysMinesIsRefusedAndEveryOtherShippedWeaponIsTaken()
      throws java.io.IOException {
    // A turret fires shots; given the minelayer's weapon it fired shots that never went off, of no
    // effect (architecture review W6, N1).
    List<WeaponDef> shipped = new ArrayList<>();
    try (var files = java.nio.file.Files.list(java.nio.file.Path.of("..", "assets/data/weapons"))) {
      for (java.nio.file.Path file : files.sorted().toList()) {
        try (var in = java.nio.file.Files.newInputStream(file)) {
          shipped.add(
              net.force2dev.fysix2.format.api.Formats.readWeapon(
                  in, file.getFileName().toString()));
        }
      }
    }
    assertTrue(shipped.stream().anyMatch(WeaponDef::laysMines), "a shipped weapon lays mines");
    for (WeaponDef weapon : shipped) {
      LevelDef level =
          TestWorlds.level(3000, 3000)
              .turret(new TurretDef("torn", 1500, 1500, 1, weapon.id(), 90, 360, 90, 0))
              .spawn(500, 500, 0)
              .build();
      List<String> problems =
          Simulations.check(
              new MatchSetup(
                  level,
                  TestWorlds.tuning(),
                  TestWorlds.modern(),
                  shipped,
                  List.of(new Pilot(TestWorlds.fighter(), 0, 3)),
                  0L));
      assertEquals(
          weapon.laysMines()
              ? List.of(
                  "turrets[torn].weapon: '"
                      + weapon.id()
                      + "' lays mines, and a turret fires shots")
              : List.of(),
          problems,
          weapon.id());
    }
  }
}
