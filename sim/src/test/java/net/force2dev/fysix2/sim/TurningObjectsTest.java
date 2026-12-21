package net.force2dev.fysix2.sim;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.SplittableRandom;
import java.util.function.Consumer;
import net.force2dev.fysix2.format.api.FreeBodyDef;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.format.api.WallDef;
import net.force2dev.fysix2.sim.api.FreeBodyState;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.sim.api.Simulations;
import net.force2dev.fysix2.testkit.Krav;
import net.force2dev.fysix2.testkit.Props;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/**
 * Loose objects turn (FX_R04.25, docs/adr/0104): each has an angle and a spin, and the friction of
 * a contact, against a wall, a body, a ship or another object, acts at the point where they touch,
 * so that it turns the object as well as slowing it. An object is a disc, of inertia {@code
 * spin.inertia} times its mass times its radius squared.
 */
class TurningObjectsTest {

  /** The tuning's share of m·r² that a loose object's inertia is. */
  private static final double INERTIA = 0.5;

  /** The angular momentum about the origin of a world's loose objects. */
  private static double angularMomentum(Simulation sim) {
    double sum = 0;
    for (int i = 0; i < sim.view().freeBodyCount(); i++) {
      FreeBodyState f = sim.view().freeBody(i);
      sum += f.mass() * (f.x() * f.velocityY() - f.y() * f.velocityX());
      sum += INERTIA * f.mass() * f.radius() * f.radius() * f.spin();
    }
    return sum;
  }

  @Test
  @Krav("FX_R04.25")
  void aStoneThatStrikesAWallAtASlantLeavesItTurningAndSlowerAlongIt() {
    // No gravity; a stone flies down and to the right at 45 degrees onto a floor.
    LevelDef level =
        TestWorlds.level(20_000, 4000)
            .box("floor", 0, 0, 20_000, 40)
            .spawn(500, 3500, 0)
            .free("stone", 1000, 300, 200, -200, 5, 2)
            .build();
    Simulation sim = Simulations.create(level, TestWorlds.tuning(), 1);
    assertEquals(0, sim.view().freeBody(0).spin());
    assertEquals(0, sim.view().freeBody(0).angle());
    TestWorlds.coast(sim, 240);
    FreeBodyState after = sim.view().freeBody(0);
    assertTrue(after.velocityY() > 0, "it bounced: " + after);
    // The floor's friction, 0.1 of the push across it (200 in and 100 out), took 30 e/s from the
    // speed along it and gave it to the turn: clockwise, as a wheel rolling to the right.
    assertEquals(200 - 0.1 * 300, after.velocityX(), 1e-6, after.toString());
    // The push of 30 e/s on a disc of inertia 0.5 m r² turns it by 30 / (0.5 · 5) rad/s.
    assertEquals(-30 / (INERTIA * 5), after.spin(), 1e-6);
    assertTrue(after.angle() < 0);
  }

  @Test
  @Krav("FX_R04.25")
  void aSlowStoneThatTouchesNothingKeepsItsSpin() {
    // The requirements audit of the W9 gate, round 2, N3: a stone lying still on something stops
    // turning, and nothing showed that one touching nothing keeps its spin however slowly it goes.
    // No gravity: a stone meets the floor at 1 e/s down and 1 e/s along, which sets it turning
    // slowly, and leaves it at under 1 e/s, the speed under which a stone that touches something
    // counts as lying still.
    LevelDef level =
        TestWorlds.level(20_000, 4000)
            .box("floor", 0, 0, 20_000, 40)
            .spawn(500, 3500, 0)
            .free("stone", 1000, 46, 1, -1, 5, 2)
            .build();
    Simulation sim = Simulations.create(level, TestWorlds.tuning(), 1);
    TestWorlds.coast(sim, 120 * 3);
    FreeBodyState away = sim.view().freeBody(0);
    assertTrue(away.velocityY() > 0 && away.y() > 45 + 1, "it left the floor: " + away);
    assertTrue(Math.hypot(away.velocityX(), away.velocityY()) < 1, "slowly: " + away);
    assertTrue(away.spin() < 0, "turning, clockwise as a wheel rolling right: " + away);
    TestWorlds.coast(sim, 120 * 60);
    FreeBodyState later = sim.view().freeBody(0);
    assertEquals(away.spin(), later.spin(), "a minute on it turns as fast");
    assertEquals(away.angle() + away.spin() * 60, later.angle(), 1e-9, "and has turned all along");
  }

  @Test
  @Krav("FX_R04.25")
  void aStoneLyingOnTheFloorIsTurnedUntilItRollsAndSlowedAsBefore() {
    // Gravity down, a floor, and a stone set down on it sliding to the right at 200 e/s.
    LevelDef level =
        TestWorlds.level(20_000, 2000)
            .uniformGravity(0, -100)
            .box("floor", 0, 0, 20_000, 40)
            .spawn(500, 1500, 0)
            .free("stone", 1000, 45, 200, 0, 5, 2)
            .build();
    Simulation sim = Simulations.create(level, TestWorlds.tuning(), 1);
    TestWorlds.coast(sim, 120);
    FreeBodyState early = sim.view().freeBody(0);
    // Pressed by gravity alone, the floor takes 0.1 of gravity's pull each second from its speed,
    // as before W9, and gives it to the turn: clockwise, but not yet rolling.
    assertEquals(190, early.velocityX(), 1, early.toString());
    assertTrue(early.spin() < -1, early.toString());
    assertTrue(early.velocityX() + early.spin() * 5 > 50, "its point of contact still slides");
    TestWorlds.coast(sim, 120 * 9);
    FreeBodyState late = sim.view().freeBody(0);
    // Rolling once the slip is gone: the point that touches the floor stands still, and what the
    // friction has left slows the rolling as it slowed the sliding.
    assertEquals(100, late.velocityX(), 1.5, late.toString());
    assertEquals(-late.velocityX() / 5, late.spin(), 1e-9, late.toString());
    assertTrue(late.angle() < -100, "turned through " + late.angle() + " radians");
  }

  @Test
  @Krav("FX_R04.25")
  void twoStonesThatMeetOffCentreSetEachOtherTurningAndKeepTheirMomentum() {
    // One stone runs into another a little off its centre, in open space.
    LevelDef level =
        TestWorlds.level(20_000, 20_000)
            .spawn(500, 500, 0)
            .free("runner", 10_000, 10_000, 200, 0, 10, 2)
            .free("struck", 10_060, 10_012, 0, 0, 10, 2)
            .build();
    Simulation sim = Simulations.create(level, TestWorlds.tuning(), 1);
    double before = angularMomentum(sim);
    TestWorlds.coast(sim, 60);
    FreeBodyState runner = sim.view().freeBody(0);
    FreeBodyState struck = sim.view().freeBody(1);
    assertTrue(Math.abs(runner.spin()) > 1, "the runner turns: " + runner.spin());
    assertTrue(Math.abs(struck.spin()) > 1, "the struck one turns: " + struck.spin());
    // Friction at one point pushes the two surfaces apart along it: both turn the same way.
    assertEquals(Math.signum(runner.spin()), Math.signum(struck.spin()));
    // Momentum and angular momentum are kept.
    assertEquals(400, 2 * runner.velocityX() + 2 * struck.velocityX(), 1e-6);
    assertEquals(0, 2 * runner.velocityY() + 2 * struck.velocityY(), 1e-6);
    assertEquals(before, angularMomentum(sim), Math.abs(before) * 1e-6);
    // In open space a turning stone turns on at its spin.
    double angle = struck.angle();
    TestWorlds.coast(sim, 60);
    assertEquals(struck.spin(), sim.view().freeBody(1).spin(), 1e-12);
    assertEquals(angle + struck.spin() * 0.5, sim.view().freeBody(1).angle(), 1e-9);
  }

  @Test
  @Krav("FX_R04.25")
  void aShipThatHitsAStoneOffCentreSetsItTurningAndAnAnchoredOneNeverTurns() {
    LevelDef level =
        TestWorlds.level(20_000, 20_000)
            .spawn(10_000, 10_000, 0)
            .free("stone", 9900, 10_008, 200, 0, 5, 2)
            .free(new FreeBodyDef("post", 10_000, 10_200, 0, 0, 10, 5, 0, List.of(), true, false))
            .free("thrown", 10_008, 10_100, 0, 200, 5, 2)
            .build();
    Simulation sim = Simulations.create(level, TestWorlds.tuning(), 1);
    TestWorlds.coast(sim, 60);
    assertTrue(Math.abs(sim.view().freeBody(0).spin()) > 1, "the stone the ship met turns");
    assertTrue(Math.abs(sim.view().freeBody(2).spin()) > 1, "the one that hit the post turns");
    assertEquals(0, sim.view().freeBody(1).spin(), "the anchored post does not");
    assertEquals(0, sim.view().freeBody(1).angle());
  }

  /** How much a world's loose objects move and turn over a time, after it has settled. */
  private static double[] stillness(Simulation sim, int settle, int watch) {
    TestWorlds.coast(sim, settle);
    int n = sim.view().freeBodyCount();
    double[] x = new double[n];
    double[] y = new double[n];
    double[] a = new double[n];
    for (int i = 0; i < n; i++) {
      x[i] = sim.view().freeBody(i).x();
      y[i] = sim.view().freeBody(i).y();
      a[i] = sim.view().freeBody(i).angle();
    }
    double fastest = 0;
    for (int t = 0; t < watch; t++) {
      TestWorlds.step(sim);
      for (int i = 0; i < n; i++) {
        FreeBodyState f = sim.view().freeBody(i);
        fastest = Math.max(fastest, Math.hypot(f.velocityX(), f.velocityY()));
      }
    }
    double moved = 0;
    double turned = 0;
    for (int i = 0; i < n; i++) {
      FreeBodyState f = sim.view().freeBody(i);
      moved = Math.max(moved, Math.hypot(f.x() - x[i], f.y() - y[i]));
      turned = Math.max(turned, Math.abs(f.angle() - a[i]));
    }
    return new double[] {fastest, moved, turned};
  }

  @Test
  @Krav("FX_R04.25")
  void aHeapOfStonesComesToRestOnAPlanetOnAFloorAndInANotch() {
    // The flight-lab review's D1 (docs/adr/0104, addendum): three stones heaped, two side by side
    // and one on them, held by the friction between them, jittered for ever and the top one
    // turned. A heap comes to rest, as before W9.
    double h = Math.sqrt(20 * 20 - 10 * 10);
    LevelDef planet =
        TestWorlds.level(20_000, 20_000)
            .spawn(500, 500, 0)
            .body("planet", 10_000, 10_000, 500, 80, 4000)
            .free("left", 9990, 10_510, 0, 0, 10, 5)
            .free("right", 10_010, 10_510, 0, 0, 10, 5)
            .free("top", 10_000, 10_510 + h, 0, 0, 10, 5)
            .build();
    // A floor of more friction and less bounce than the standard wall.
    LevelDef floor =
        TestWorlds.level(20_000, 4000)
            .uniformGravity(0, -200)
            .wall("floor", new WallDef.Material(0.6, 2, 1), 0, 0, 20_000, 0, 20_000, 40, 0, 40)
            .spawn(500, 3500, 0)
            .free("left", 9990, 50, 0, 0, 10, 5)
            .free("right", 10_010, 50, 0, 0, 10, 5)
            .free("top", 10_000, 50 + h, 0, 0, 10, 5)
            .build();
    // Two stones in a notch of two walls at 45 degrees.
    LevelDef notch =
        TestWorlds.level(20_000, 4000)
            .uniformGravity(0, -80)
            .wall("left", 9000, 1000, 10_000, 0, 10_000, -40, 9000, 960)
            .wall("right", 10_000, 0, 11_000, 1000, 11_000, 960, 10_000, -40)
            .spawn(500, 3500, 0)
            .free("low", 10_000, 10 * Math.sqrt(2) + 2, 0, 0, 10, 5)
            .free("high", 10_003, 10 * Math.sqrt(2) + 24, 0, 0, 10, 5)
            .build();
    for (LevelDef level : List.of(planet, floor, notch)) {
      Simulation sim = Simulations.create(level, TestWorlds.tuning(), 1);
      double[] still = stillness(sim, 120 * 30, 120 * 30);
      String told =
          level.walls().size()
              + " walls: fastest "
              + still[0]
              + ", moved "
              + still[1]
              + ", turned "
              + still[2];
      if (level.walls().size() != 2) {
        // Wedged in a notch, a stone's speed jitters below 1 e/s as it did before W9, though it
        // goes nowhere and does not turn.
        assertTrue(still[0] < 0.05, told);
      }
      assertTrue(still[1] < 0.01, told);
      assertTrue(still[2] < 0.01, told);
    }
  }

  @Test
  @Krav("FX_R04.25")
  void aStoneDroppedTurningIntoACradleOfStonesStopsTurningWhenItComesToRest() {
    // The W9 gate's flight-lab review, D1 (docs/adr/0104, addendum 2026-12-11): a stone that comes
    // to rest touching only other stones kept the spin it had when it stopped, for ever. Here a
    // small stone is thrown across two large ones lying on a floor, so that it bounces and rolls
    // on them, turning, before it settles in the cradle between them.
    // Each drop: gravity, where across the cradle it starts and how fast sideways. Each comes to
    // rest in the cradle; it came in turning at 1 to 7 rad/s.
    double[][] drops = {
      {35, -40, 15}, {35, -20, 5}, {35, -16, -5}, {35, -12, 15}, {35, -8, 5}, {35, 16, 5},
      {80, -36, 15}, {80, -28, 30}, {80, -24, -5}, {80, -4, -15}, {80, 0, 15}, {80, 24, 5},
      {80, 32, -30}, {80, 40, -5}
    };
    int inCradle = 0;
    double spunIn = 0;
    StringBuilder told = new StringBuilder();
    for (double[] drop : drops) {
      double g = drop[0];
      double x0 = drop[1];
      double vx = drop[2];
      LevelDef level =
          TestWorlds.level(20_000, 4000)
              .uniformGravity(0, -g)
              .box("floor", 0, 0, 20_000, 40)
              .spawn(500, 3500, 0)
              .free("a", 9965, 70.01, 0, 0, 30, 200)
              .free("b", 10_035, 70.01, 0, 0, 30, 200)
              .free("c", 10_000 + x0, 250, vx, 0, 10, 5)
              .build();
      Simulation sim = Simulations.create(level, TestWorlds.tuning(), 1);
      double spun = 0;
      for (int t = 0; t < 120 * 20; t++) {
        TestWorlds.step(sim);
        spun = Math.max(spun, Math.abs(sim.view().freeBody(2).spin()));
      }
      double[] still = stillness(sim, 0, 120 * 30);
      FreeBodyState c = sim.view().freeBody(2);
      String run = String.format("g %.0f x0 %.0f vx %.0f", g, x0, vx);
      told.append(run).append(String.format(": at %.1f, %.1f; ", c.x(), c.y()));
      if (c.y() > 80 && Math.abs(c.x() - 10_000) < 5 && still[1] < 0.01) {
        inCradle++;
        spunIn = Math.max(spunIn, spun);
        assertTrue(still[2] < 0.01, run + " turned " + still[2] + " rad while lying still");
        assertEquals(0, c.spin(), run + " lies still in the cradle but turns");
      }
    }
    assertTrue(inCradle >= 10, inCradle + " of 14 came to rest in the cradle: " + told);
    assertTrue(spunIn > 1, "the stones came in turning, at most " + spunIn + " rad/s");
  }

  @Test
  @Krav("FX_R04.25")
  void aStoneThatStrikesAPlanetAtASlantLeavesItTurning() {
    // The requirements audit's D2 (docs/adr/0104, addendum): a body's surface turns a stone as a
    // wall's does, by the body's friction. A planet of almost no pull; the stone comes down onto
    // its top at 45 degrees.
    LevelDef level =
        TestWorlds.level(20_000, 20_000)
            .spawn(500, 500, 0)
            .body("planet", 10_000, 10_000, 500, 0.001, 600)
            .free("stone", 9700, 10_805, 200, -200, 5, 2)
            .build();
    Simulation sim = Simulations.create(level, TestWorlds.tuning(), 1);
    TestWorlds.coast(sim, 240);
    FreeBodyState after = sim.view().freeBody(0);
    assertTrue(after.velocityY() > 0, "it bounced: " + after);
    // body.friction 0.2 of the push across the surface (200 in and 0.3 of it out) is 52 e/s,
    // taken from the speed along it and given to the turn: 52 / (0.5 · 5) rad/s, clockwise.
    assertEquals(200 - 0.2 * 260, after.velocityX(), 0.05, after.toString());
    assertEquals(-52 / (INERTIA * 5), after.spin(), 0.05);
  }

  @Test
  @Krav("FX_R04.25")
  void noObjectTurnsFasterThanTheTuningsMostSpin() {
    // The flight-lab review's N4 (docs/adr/0104, addendum): a small stone that strikes a floor
    // at a slant would turn at 30 rad/s; it is held to spin.most, 25, and the rest
    // of the turn is lost. Its speed along the floor is what the friction left it.
    LevelDef level =
        TestWorlds.level(20_000, 4000)
            .box("floor", 0, 0, 20_000, 40)
            .spawn(500, 3500, 0)
            .free("stone", 1000, 300, 400, -200, 2, 2)
            .build();
    Simulation sim = Simulations.create(level, TestWorlds.tuning(), 1);
    TestWorlds.coast(sim, 240);
    FreeBodyState after = sim.view().freeBody(0);
    assertTrue(after.velocityY() > 0, "it bounced: " + after);
    assertEquals(400 - 0.1 * 300, after.velocityX(), 1e-6);
    assertEquals(-25, after.spin(), 1e-12, "30 rad/s held to the most");
  }

  /**
   * A bin 200 e wide on a floor, under gravity {@code g}, with forty stones of radius 8 to 12
   * dropped into it in rows of seven: once settled they lie five or six deep.
   */
  private static LevelDef bin(SplittableRandom random, double g) {
    return binOf(random, g).build();
  }

  /**
   * The bin of {@link #bin}, under gravity 80, with a moon of radius 100 going round above it at 60
   * e/s, 1 400 to 3 400 e from it, one turn in 105 s. Its reach is {@code reach}: 4 000 e covers
   * the bin all the way round, while 2 000 e covers it only while the moon passes low, 36 s of each
   * turn. The pull is too weak to stir the heap: with surface gravity 60 it is at most 0.3 e/s². It
   * starts at {@code phase} degrees; at 150 it comes into reach at 2 min 4 s and leaves at 2 min 36
   * s.
   */
  private static LevelDef binUnderAMoon(
      SplittableRandom random, double gravity, double reach, double phase) {
    return binOf(random, 80)
        .orbiting("moon", 100, gravity, reach, 10_000, 2500, 1000, 2 * Math.PI * 1000 / 60, phase)
        .build();
  }

  private static TestWorlds.Builder binOf(SplittableRandom random, double g) {
    TestWorlds.Builder level =
        TestWorlds.level(20_000, 4000)
            .uniformGravity(0, -g)
            .box("floor", 0, 0, 20_000, 40)
            .box("left", 9860, 0, 9900, 1200)
            .box("right", 10_100, 0, 10_140, 1200)
            .spawn(500, 3500, 0);
    for (int i = 0; i < 40; i++) {
      double radius = 8 + 4 * random.nextDouble();
      double x = 9913 + 26 * (i % 7) + random.nextDouble() * 2 - 1;
      level.free(
          "s" + i,
          x,
          60 + 28 * (i / 7),
          random.nextDouble() * 10 - 5,
          0,
          radius,
          radius * radius / 20);
    }
    return level;
  }

  /**
   * Thirty shaped asteroids of radius 8 to 13 dropped into a notch 200 e wide, between two walls on
   * top of a planet of radius 300 and surface gravity 80: once settled they lie three or four deep.
   */
  private static LevelDef planetHeap(SplittableRandom random) {
    TestWorlds.Builder level =
        TestWorlds.level(20_000, 20_000)
            .spawn(500, 500, 0)
            .body("planet", 10_000, 10_000, 300, 80, 4000)
            .wall("left", 9880, 10_250, 9900, 10_250, 9900, 10_600, 9880, 10_600)
            .wall("right", 10_100, 10_250, 10_120, 10_250, 10_120, 10_600, 10_100, 10_600);
    for (int i = 0; i < 30; i++) {
      double radius = 8 + 5 * random.nextDouble();
      List<Point> shape = new ArrayList<>();
      int corners = 5 + random.nextInt(3);
      for (int j = 0; j < corners; j++) {
        double a = 2 * Math.PI * j / corners;
        double d = radius * (0.75 + 0.25 * random.nextDouble());
        shape.add(
            new Point(
                Math.round(d * Math.cos(a) * 100) / 100.0,
                Math.round(d * Math.sin(a) * 100) / 100.0));
      }
      double x = 9915 + 28 * (i % 7) + random.nextDouble() * 2 - 1;
      level.free(
          new FreeBodyDef(
              "a" + i,
              x,
              10_330 + 28 * (i / 7),
              random.nextDouble() * 6 - 3,
              0,
              radius,
              radius * radius / 10,
              40,
              shape));
    }
    return level.build();
  }

  /**
   * The most a stone that lies still may go, in e/s: the distance in which it counts as still
   * ({@link #watch}: 0.1 e in the watched minute) in a single step. A stone faster than that which
   * yet lies still stores speed it does not move by.
   */
  private static final double STORED = 0.1 * 120;

  /** What a heap did while watched; see {@link #watch}. */
  private record Watched(
      int count,
      int still,
      double height,
      double fastest,
      String fastestId,
      double fastestStill,
      String turning) {

    /**
     * Most of the heap lay still, and no stone of it that lay still went faster than {@link
     * #STORED}: a heap whose wedged stones store speed they do not move by (R2-N1 of round 2) is
     * not at rest.
     */
    boolean atRest() {
      return still >= count * 3 / 4 && fastestStill < STORED;
    }

    String told() {
      return String.format(
          Locale.ROOT,
          "%d of %d lie still, the fastest %s at %.1f e/s, of those still %.1f e/s, %.0f e high;%s",
          still,
          count,
          fastestId,
          fastest,
          fastestStill,
          height,
          turning);
    }
  }

  /**
   * Lets a heap settle, then watches it: counts the objects that do not move 0.1 e while watched,
   * names those of them that turn 0.01 rad or more, and keeps the fastest speed of any object. (A
   * stone that creeps a few tenths of an e as the heap settles rolls, and may turn.)
   */
  private static Watched watch(LevelDef level, int settle, int watch) {
    Simulation sim = Simulations.create(level, TestWorlds.tuning(), 1);
    TestWorlds.coast(sim, settle);
    int n = sim.view().freeBodyCount();
    double[] x = new double[n];
    double[] y = new double[n];
    double[] a = new double[n];
    for (int i = 0; i < n; i++) {
      FreeBodyState f = sim.view().freeBody(i);
      x[i] = f.x();
      y[i] = f.y();
      a[i] = f.angle();
    }
    double fastest = 0;
    String fastestId = "";
    double[] top = new double[n];
    for (int t = 0; t < watch; t++) {
      TestWorlds.step(sim);
      for (int i = 0; i < n; i++) {
        FreeBodyState f = sim.view().freeBody(i);
        double speed = Math.hypot(f.velocityX(), f.velocityY());
        top[i] = Math.max(top[i], speed);
        if (speed > fastest) {
          fastest = speed;
          fastestId = f.id();
        }
      }
    }
    double fastestStill = 0;
    int still = 0;
    double low = Double.POSITIVE_INFINITY;
    double high = Double.NEGATIVE_INFINITY;
    StringBuilder turning = new StringBuilder();
    for (int i = 0; i < n; i++) {
      FreeBodyState f = sim.view().freeBody(i);
      low = Math.min(low, f.y());
      high = Math.max(high, f.y());
      double moved = Math.hypot(f.x() - x[i], f.y() - y[i]);
      double turned = Math.abs(f.angle() - a[i]);
      if (moved < 0.1) {
        still++;
        fastestStill = Math.max(fastestStill, top[i]);
        if (turned >= 0.01) {
          turning.append(
              String.format(
                  Locale.ROOT,
                  " %s at %.1f, %.1f moved %.3f e and turned %.3f rad;",
                  f.id(),
                  f.x(),
                  f.y(),
                  moved,
                  turned));
        }
      }
    }
    return new Watched(n, still, high - low, fastest, fastestId, fastestStill, turning.toString());
  }

  /**
   * Lets a heap settle and watches it ({@link #watch}): no object that lies still may turn, and
   * most of the heap must lie still. Fails with the figures.
   */
  private static void restsInTurningAsInPlace(LevelDef level, int settle, int watch) {
    Watched heap = watch(level, settle, watch);
    // The heap is three or more deep: its top lies more than two of its largest stones above its
    // bottom.
    assertTrue(heap.height() > 2 * 26, "a heap: " + heap.told());
    assertTrue(heap.still() >= heap.count() * 3 / 4, heap.told());
    assertTrue(heap.turning().isEmpty(), heap.told());
  }

  @Test
  @Krav("FX_R04.25")
  void aHeapManyStonesDeepComesToRestInTurningAsInPlace() {
    // The W9 gate's flight-lab review, B1 (docs/adr/0104, addendum "a heap at rest stops
    // turning"): in a bin of forty stones, 20 to 34 lay still and turned, up to 15.5 rad a
    // minute, and on a planet asteroids lying three deep turned up to a full turn a minute. The
    // weight of the stones above makes every contact jitter, so the still rules of a contact
    // seldom held. Round 2, R2-B1 (addendum "a heap near a moving moon"): a heap on walls inside
    // the reach of a moon in orbit turned as before, its drift measured against the moon. Here a
    // bin under a moon whose reach covers it, a bin that a moon passes over, coming into reach 4 s
    // into the watched minute and leaving it 32 s later, and asteroids on a planet: each settled
    // two minutes and watched one.
    // The seeds are ones whose heap has settled by then; the slow test below takes every seed of
    // a range.
    Props.forAll(
        1,
        5,
        random -> restsInTurningAsInPlace(binUnderAMoon(random, 1, 4000, 0), 120 * 120, 120 * 60));
    Props.forAll(
        1,
        8,
        random ->
            restsInTurningAsInPlace(binUnderAMoon(random, 1, 2000, 150), 120 * 120, 120 * 60));
    Props.forAll(1, 2, random -> restsInTurningAsInPlace(planetHeap(random), 120 * 120, 120 * 60));
  }

  /**
   * A moon of radius 200 and surface gravity 80 going round a point 1 000 e away at 42 e/s, and on
   * it the stones {@code stones} adds, which start at the moon's speed. The moon starts at phase 0,
   * at (11 000, 10 000), going up.
   */
  private static LevelDef onAMoonInOrbit(Consumer<TestWorlds.Builder> stones) {
    TestWorlds.Builder level =
        TestWorlds.level(20_000, 20_000)
            .spawn(500, 500, 0)
            .orbiting("moon", 200, 80, 4000, 10_000, 10_000, 1000, 2 * Math.PI * 1000 / 42, 0);
    stones.accept(level);
    return level.build();
  }

  /** A stone of radius {@code r} at a distance {@code d} from the moon's start, at an angle. */
  private static void stoneOnTheMoon(
      TestWorlds.Builder level, String id, double d, double angle, double r) {
    level.free(
        id, 11_000 + d * Math.cos(angle), 10_000 + d * Math.sin(angle), 0, 42, r, r * r / 20);
  }

  /**
   * Lets the stones on the moon settle, then watches them a minute in the moon's frame: names each
   * stone that moves 0.1 e or more against the moon, and each that lies still and turns 0.01 rad or
   * more.
   */
  private static String[] watchOnTheMoon(LevelDef level) {
    Simulation sim = Simulations.create(level, TestWorlds.tuning(), 1);
    TestWorlds.coast(sim, 120 * 120);
    int n = sim.view().freeBodyCount();
    double[] x = new double[n];
    double[] y = new double[n];
    double[] a = new double[n];
    for (int i = 0; i < n; i++) {
      FreeBodyState f = sim.view().freeBody(i);
      x[i] = f.x() - sim.view().body(0).x();
      y[i] = f.y() - sim.view().body(0).y();
      a[i] = f.angle();
    }
    TestWorlds.coast(sim, 120 * 60);
    StringBuilder moving = new StringBuilder();
    StringBuilder turning = new StringBuilder();
    for (int i = 0; i < n; i++) {
      FreeBodyState f = sim.view().freeBody(i);
      double moved =
          Math.hypot(f.x() - sim.view().body(0).x() - x[i], f.y() - sim.view().body(0).y() - y[i]);
      double turned = Math.abs(f.angle() - a[i]);
      String line =
          String.format(
              Locale.ROOT, " %s moved %.3f e and turned %.3f rad;", f.id(), moved, turned);
      if (moved >= 0.1) {
        moving.append(line);
      } else if (turned >= 0.01) {
        turning.append(line);
      }
    }
    return new String[] {moving.toString(), turning.toString()};
  }

  @Test
  @Krav("FX_R04.25")
  void stonesLyingOnAMoonInOrbitLieStillOnItAndDoNotTurn() {
    // Requirements audit round 3, N4: no test had an object at rest on a moving body. Ten stones
    // lying on a moon going round at 42 e/s lie still on it and do not turn. They would whatever
    // they were judged against: the contact's own still rules hold for one layer. What they are
    // judged against is read in internal.WhatAnObjectLiesOnTest.
    LevelDef layer =
        onAMoonInOrbit(
            level -> {
              for (int i = 0; i < 10; i++) {
                stoneOnTheMoon(level, "s" + i, 211, 2 * Math.PI * i / 10, 10);
              }
            });
    String[] one = watchOnTheMoon(layer);
    assertTrue(one[0].isEmpty(), "the layer lies still on the moon:" + one[0]);
    assertTrue(one[1].isEmpty(), "and no stone of it turns:" + one[1]);
  }

  @Test
  @Tag("slow")
  @Krav("FX_R04.25")
  void deepHeapsOfEverySeedInARangeThatComeToRestDoNotTurn() {
    // Round 2, R2-N4: the test above picks its seeds. Here eight seeds of each kind of heap, none
    // picked, each settled two minutes and watched one. A heap is at rest when three quarters of
    // it lie still and no stone of it that lies still goes faster than STORED, 12 e/s: the 0.1 e a
    // still stone may move in the watched minute, in a single step. The bound follows from what
    // "still" means, not from these seeds (requirements audit of the W9 gate, round 3, N3). A
    // still stone that goes faster stores speed it does not move by: the wedged stones of R2-N1,
    // which the bin under g 80 of seed 6 has (22 to 25 e/s, and a stone on top of them turns).
    // That heap is not at rest, and the rule "a heap at rest stops turning" does not reach it; it
    // stays an open point of 0104. In every heap at rest, no stone that lies still may turn; and
    // at least two heaps of each kind must be at rest, so that the test cannot pass by finding
    // none.
    List<String> kinds = List.of("bin g35", "bin g80", "moon over", "moon passing", "planet");
    StringBuilder told = new StringBuilder();
    StringBuilder turning = new StringBuilder();
    StringBuilder few = new StringBuilder();
    for (String kind : kinds) {
      int atRest = 0;
      for (long seed = 1; seed <= 8; seed++) {
        SplittableRandom random = new SplittableRandom(seed);
        LevelDef level =
            switch (kind) {
              case "bin g35" -> bin(random, 35);
              case "bin g80" -> bin(random, 80);
              case "moon over" -> binUnderAMoon(random, 1, 4000, 0);
              case "moon passing" -> binUnderAMoon(random, 1, 2000, 150);
              default -> planetHeap(random);
            };
        Watched heap = watch(level, 120 * 120, 120 * 60);
        String line = kind + ", seed " + seed + ": " + heap.told();
        told.append('\n').append(line);
        if (heap.atRest()) {
          atRest++;
          if (!heap.turning().isEmpty()) {
            turning.append('\n').append(line);
          }
        }
      }
      if (atRest < 2) {
        few.append('\n').append(kind).append(": ").append(atRest).append(" of 8 at rest");
      }
    }
    assertTrue(turning.length() == 0, "still stones turn in heaps at rest:" + turning + told);
    assertTrue(few.length() == 0, "too few heaps at rest:" + few + told);
  }
}
