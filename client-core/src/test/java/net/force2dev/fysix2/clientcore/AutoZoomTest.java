package net.force2dev.fysix2.clientcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import net.force2dev.fysix2.clientcore.internal.AutoZoom;
import net.force2dev.fysix2.clientcore.internal.ClientTuning;
import net.force2dev.fysix2.format.api.BodyDef;
import net.force2dev.fysix2.format.api.Formats;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.format.api.SpawnDef;
import net.force2dev.fysix2.format.api.WallDef;
import net.force2dev.fysix2.sim.api.ShipState;
import net.force2dev.fysix2.sim.api.Simulations;
import net.force2dev.fysix2.sim.api.WorldView;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/** How much of the world the camera chooses to show (FX_R08.02 and on). */
class AutoZoomTest {

  private static final double ASPECT = 16.0 / 9.0;
  private static final ClientTuning TUNING = ClientFixtures.clientTuning();

  /**
   * A world 40 000 wide: the landable planet of chapter 21 (radius 300) at (20 000, 20 000), and a
   * wall along x = 5000.
   */
  private static WorldView world() {
    LevelDef level =
        new LevelDef(
            2,
            "zoom",
            40_000,
            40_000,
            List.of(
                new WallDef(
                    "wall",
                    List.of(
                        new Point(5000, 1000),
                        new Point(5040, 1000),
                        new Point(5040, 39_000),
                        new Point(5000, 39_000)))),
            List.of(new BodyDef("planet", 20_000, 20_000, 300, 80, 2, 1500, null, 0)),
            List.of(),
            List.of(new SpawnDef(10_000, 10_000, 0)),
            new Point(0, 0),
            false);
    return Simulations.create(level, ClientFixtures.tuning(), 1).view();
  }

  private static ShipState at(double x, double y, double vx, double vy) {
    return new ShipState(x, y, vx, vy, 0, 0, 0, 6);
  }

  private static double wanted(double x, double y, double vx, double vy) {
    return new AutoZoom().wanted(world(), at(x, y, vx, vy), TUNING, ASPECT);
  }

  @Test
  @Krav("FX_R08.05")
  void closeToAWallTheViewIsTheClosestAndInOpenSpaceItOpensUp() {
    // The tuning values say 240 at the closest and 480 in the open; a margin of 15 % is added.
    assertEquals(240 * 1.15, wanted(5040 + 20, 20_000, 0, 0), 1e-9, "20 e from the wall");
    assertEquals(480 * 1.15, wanted(10_000, 10_000, 0, 0), 1e-9, "far from everything");
    double between = wanted(5040 + 200, 20_000, 0, 0);
    assertEquals(200 * 1.5 * 1.15, between, 1e-9, "the view grows with the room to the wall");
    assertTrue(between > 240 * 1.15 && between < 480 * 1.15);
  }

  @Test
  @Krav("FX_R01.07")
  void theOwnViewsMarginAndItsGrowthWithRoomToTheWallFollowTheFile() {
    ClientTuning roomier = ClientFixtures.clientTuning();
    roomier.set("camera.ownMargin", 2.3);
    ClientTuning wider = ClientFixtures.clientTuning();
    wider.set("camera.wallViewPerFree", 2);
    ShipState far = at(10_000, 10_000, 0, 0);
    ShipState byWall = at(5040 + 200, 20_000, 0, 0);
    assertEquals(480 * 2.3, new AutoZoom().wanted(world(), far, roomier, ASPECT), 1e-9);
    assertEquals(
        200 * 2 * 1.15,
        new AutoZoom().wanted(world(), byWall, wider, ASPECT),
        1e-9,
        "200 e from the wall, two e of view for each");
    assertEquals(200 * 1.5 * 1.15, new AutoZoom().wanted(world(), byWall, TUNING, ASPECT), 1e-9);
  }

  @Test
  @Krav({"FX_R08.06", "FX_R08.02"})
  void theFasterTheShipGoesTheMoreIsShown() {
    // The distance travelled in half a second is added to the view, so every bit of speed shows.
    double still = wanted(10_000, 10_000, 0, 0);
    assertEquals(480 * 1.15, still, 1e-9);
    assertEquals((480 + 50) * 1.15, wanted(10_000, 10_000, 100, 0), 1e-9);
    assertEquals((480 + 225) * 1.15, wanted(10_000, 10_000, 450, 0), 1e-9, "at the soft cap");
    assertEquals((480 + 225) * 1.15, wanted(10_000, 10_000, 0, -450), 1e-9, "in any direction");
    assertTrue(wanted(10_000, 10_000, 200, 0) > wanted(10_000, 10_000, 100, 0));
    // Close to a wall too.
    assertEquals((240 + 100) * 1.15, wanted(5040 + 20, 20_000, 0, 200), 1e-9);
  }

  @Test
  @Krav({"FX_R08.02", "FX_R08.03"})
  void nearALargeBodyTheWholeBodyAndTheShipAreInView() {
    // 500 e above the planet's surface: within three radii, so the planet counts. With the ship
    // in the middle of the screen the far side of the planet is 800 + 300 e below it.
    double above = wanted(20_000, 20_800, 0, 0);
    assertEquals(1100 * 1.15, above, 1e-9);
    // To the side the screen is wider than it is high: the same distance needs less.
    double beside = wanted(20_800, 20_000, 0, 0);
    assertEquals(1100 / ASPECT * 1.15, beside, 1e-9);
    // Standing on the planet: the whole of it, 606 e down from the ship.
    assertEquals(606 * 1.15, wanted(20_000, 20_306, 0, 0), 1e-9);
    // Far away the planet does not count.
    assertEquals(480 * 1.15, wanted(20_000, 20_000 + 300 + 1200, 0, 0), 1e-9);
  }

  @Test
  @Krav("FX_R08.03")
  void aStrongPullMakesABodyCountEvenFromFartherAway() {
    // A giant: radius 500, pulling 250 at the surface and still 27.8 at 1500 from its centre,
    // which is within three radii anyway; so take a body with a small radius and a strong pull.
    LevelDef level =
        new LevelDef(
            2,
            "dense",
            40_000,
            40_000,
            List.of(),
            List.of(new BodyDef("dense", 20_000, 20_000, 100, 600, 2, 3000, null, 0)),
            List.of(),
            List.of(new SpawnDef(1000, 1000, 0)),
            new Point(0, 0),
            false);
    WorldView world =
        Simulations.create(level, ClientFixtures.tuning().with("ship.thrustAccel", 2000.0), 1)
            .view();
    // 450 from the centre: 350 from the surface is more than three radii (300), but the pull is
    // 600 * (100/450)² = 29.6, above the threshold of 25.
    double near = new AutoZoom().wanted(world, at(20_000, 20_450, 0, 0), TUNING, ASPECT);
    assertEquals(550 * 1.15, near, 1e-9);
    // 600 from the centre: the pull is 16.7 and the distance too large: the body does not count.
    double far = new AutoZoom().wanted(world, at(20_000, 20_600, 0, 0), TUNING, ASPECT);
    assertEquals(480 * 1.15, far, 1e-9);
  }

  @Test
  @Krav({"FX_R08.02", "FX_R08.03"})
  void theViewNeverGrowsBeyondTheLargestTheTuningAllows() {
    // A body so large that it cannot fit: the camera shows as much as it may.
    LevelDef level =
        new LevelDef(
            2,
            "huge",
            80_000,
            80_000,
            List.of(),
            List.of(new BodyDef("huge", 40_000, 40_000, 5000, 80, 2, 12_000, null, 0)),
            List.of(),
            List.of(new SpawnDef(1000, 1000, 0)),
            new Point(0, 0),
            false);
    WorldView world = Simulations.create(level, ClientFixtures.tuning(), 1).view();
    assertEquals(
        2400.0, new AutoZoom().wanted(world, at(40_000, 46_000, 0, 0), TUNING, ASPECT), 1e-9);
  }

  @Test
  @Krav({"FX_R08.09", "FX_R18.08"})
  void lyingOnALimitTheZoomDoesNotSwingBackAndForth() {
    // Three radii from the surface is where the planet begins to count. A ship drifting a few
    // units back and forth across that limit must not make the view pump: once the planet counts
    // it goes on counting until the ship is a quarter farther out.
    WorldView world = world();
    AutoZoom zoom = new AutoZoom();
    double limit = 300 + 3 * 300;
    double previous = zoom.update(world, at(20_000, 20_000 + limit + 5, 0, 0), TUNING, ASPECT, 0);
    int turns = 0;
    int direction = 0;
    for (int frame = 0; frame < 60 * 30; frame++) {
      double wobble = 5 * Math.sin(frame * 0.21);
      double now =
          zoom.update(world, at(20_000, 20_000 + limit + wobble, 0, 0), TUNING, ASPECT, 1.0 / 60);
      int moving = now > previous + 1e-9 ? 1 : now < previous - 1e-9 ? -1 : 0;
      if (moving != 0 && direction != 0 && moving != direction) {
        turns++;
      }
      if (moving != 0) {
        direction = moving;
      }
      previous = now;
    }
    // The planet's far side is 1200 + 300 below the ship, give or take the wobble; the view
    // follows that wobble by a few units but never drops back to the open view.
    assertTrue(previous > 1490 * 1.15, "the planet still counts: " + previous);
    // Lying exactly still on the limit: at most one change of direction, ever.
    AutoZoom still = new AutoZoom();
    double last = still.update(world, at(20_000, 20_000 + limit, 0, 0), TUNING, ASPECT, 0);
    int stillTurns = 0;
    int stillDirection = 0;
    for (int frame = 0; frame < 60 * 30; frame++) {
      double now = still.update(world, at(20_000, 20_000 + limit, 0, 0), TUNING, ASPECT, 1.0 / 60);
      int moving = now > last + 1e-9 ? 1 : now < last - 1e-9 ? -1 : 0;
      if (moving != 0 && stillDirection != 0 && moving != stillDirection) {
        stillTurns++;
      }
      if (moving != 0) {
        stillDirection = moving;
      }
      last = now;
    }
    assertTrue(stillTurns <= 1, "changes of direction lying still: " + stillTurns);
    assertTrue(turns < 600, "the view only follows the ship's own wobble: " + turns);
  }

  @Test
  @Krav("FX_R08.09")
  void whatMakesABodyCountAndWhatMakesItStopAreAtLeastAFifthApart() {
    WorldView world = world();
    AutoZoom zoom = new AutoZoom();
    double open = 480 * 1.15;
    // Coming in: the planet starts to count at three radii (900) from the surface.
    assertEquals(
        open, zoom.wanted(world, at(20_000, 20_000 + 300 + 901, 0, 0), TUNING, ASPECT), 1e-9);
    assertTrue(zoom.wanted(world, at(20_000, 20_000 + 300 + 899, 0, 0), TUNING, ASPECT) > open);
    // Going out again it still counts at 1100 from the surface, and stops beyond 1125.
    assertTrue(zoom.wanted(world, at(20_000, 20_000 + 300 + 1100, 0, 0), TUNING, ASPECT) > open);
    assertEquals(
        open, zoom.wanted(world, at(20_000, 20_000 + 300 + 1130, 0, 0), TUNING, ASPECT), 1e-9);
    assertTrue(1125.0 / 900.0 >= 1.2);
  }

  @Test
  @Krav("FX_R08.09")
  void theLimitsForABodysPullAreAlsoAFifthApart() {
    // The small dense body of the other test: radius 100, pull 600 at the surface. Three radii
    // from the surface is 400 from the centre; beyond that only the pull can make it count. It
    // begins to count where the pull passes 25 e/s² (490 from the centre) and stops where it has
    // sunk to 20 e/s² (548 from the centre), provided the ship is also more than 375 from the
    // surface.
    LevelDef level =
        new LevelDef(
            2,
            "dense",
            40_000,
            40_000,
            List.of(),
            List.of(new BodyDef("dense", 20_000, 20_000, 100, 600, 2, 3000, null, 0)),
            List.of(),
            List.of(new SpawnDef(1000, 1000, 0)),
            new Point(0, 0),
            false);
    WorldView world =
        Simulations.create(level, ClientFixtures.tuning().with("ship.thrustAccel", 2000.0), 1)
            .view();
    double open = 480 * 1.15;
    AutoZoom zoom = new AutoZoom();
    assertEquals(open, zoom.wanted(world, at(20_000, 20_495, 0, 0), TUNING, ASPECT), 1e-9, "24.5");
    assertTrue(zoom.wanted(world, at(20_000, 20_485, 0, 0), TUNING, ASPECT) > open, "25.5 e/s²");
    assertTrue(zoom.wanted(world, at(20_000, 20_540, 0, 0), TUNING, ASPECT) > open, "20.6: still");
    assertEquals(open, zoom.wanted(world, at(20_000, 20_555, 0, 0), TUNING, ASPECT), 1e-9, "19.5");
    assertTrue(zoom.wanted(world, at(20_000, 20_495, 0, 0), TUNING, ASPECT) <= open + 1e-9);
  }

  @Test
  @Krav("FX_R08.08")
  void aZoomOutIsDoneInHalfASecondAndAZoomInInTwoWithoutOvershoot() {
    WorldView world = world();
    AutoZoom zoom = new AutoZoom();
    ShipState open = at(10_000, 10_000, 0, 0);
    ShipState byWall = at(5040 + 20, 20_000, 0, 0);
    double near = 240 * 1.15;
    double far = 480 * 1.15;
    assertEquals(near, zoom.update(world, byWall, TUNING, ASPECT, 0), 1e-9, "starts where wanted");
    // Out into the open: the view grows, never past its goal, and is there within half a second.
    double previous = near;
    for (int frame = 1; frame <= 30; frame++) {
      double now = zoom.update(world, open, TUNING, ASPECT, 1.0 / 60);
      assertTrue(now >= previous && now <= far + 1e-9, "frame " + frame + ": " + now);
      previous = now;
    }
    assertEquals(far, previous, far * 0.01, "done to within a percent after 0.5 s");
    for (int frame = 0; frame < 120; frame++) {
      previous = zoom.update(world, open, TUNING, ASPECT, 1.0 / 60);
    }
    // Back to the wall: the view shrinks, never past its goal; not done in half a second, but in
    // two.
    for (int frame = 1; frame <= 30; frame++) {
      double now = zoom.update(world, byWall, TUNING, ASPECT, 1.0 / 60);
      assertTrue(now <= previous && now >= near - 1e-9, "frame " + frame + ": " + now);
      previous = now;
    }
    assertTrue(previous > near * 1.2, "a zoom in is slower: after 0.5 s still at " + previous);
    for (int frame = 31; frame <= 120; frame++) {
      double now = zoom.update(world, byWall, TUNING, ASPECT, 1.0 / 60);
      assertTrue(now <= previous && now >= near - 1e-9, "frame " + frame + ": " + now);
      previous = now;
    }
    assertEquals(near, previous, near * 0.01, "done to within a percent after 2 s");
  }

  /** The client's values as they ship. */
  private static ClientTuning shipped() {
    Path file = Path.of(System.getProperty("fysix.assets"), "data/tuning.json");
    try (InputStream in = Files.newInputStream(file)) {
      return new ClientTuning(Formats.readTuning(in, "data/tuning.json"));
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }

  @Test
  @Krav("FX_R08.05")
  void withTheShippedValuesTheViewClosesInNearAWallAndOpensUpInSpace() {
    ClientTuning shipped = shipped();
    AutoZoom zoom = new AutoZoom();
    double near = zoom.wanted(world(), at(5040 + 20, 20_000, 0, 0), shipped, ASPECT);
    double open = zoom.wanted(world(), at(10_000, 10_000, 0, 0), shipped, ASPECT);
    assertTrue(near < open * 0.75, near + " by the wall, " + open + " in the open");
  }

  @Test
  @Krav("FX_R08.08")
  void withTheShippedValuesAZoomOutIsDoneInHalfASecondAndAZoomInInTwo() {
    ClientTuning shipped = shipped();
    WorldView world = world();
    AutoZoom zoom = new AutoZoom();
    ShipState open = at(10_000, 10_000, 0, 0);
    ShipState byWall = at(5040 + 20, 20_000, 0, 0);
    double near = zoom.wanted(world, byWall, shipped, ASPECT);
    double far = zoom.wanted(world, open, shipped, ASPECT);
    zoom.update(world, byWall, shipped, ASPECT, 0);
    double now = near;
    for (int frame = 1; frame <= 30; frame++) {
      now = zoom.update(world, open, shipped, ASPECT, 1.0 / 60);
    }
    assertEquals(far, now, far * 0.01, "out within half a second");
    for (int frame = 0; frame < 120; frame++) {
      zoom.update(world, open, shipped, ASPECT, 1.0 / 60);
    }
    for (int frame = 1; frame <= 120; frame++) {
      now = zoom.update(world, byWall, shipped, ASPECT, 1.0 / 60);
    }
    assertEquals(near, now, near * 0.01, "in within two seconds");
  }

  @Test
  @Krav("FX_R08.16")
  void atHalfPaceAZoomInChangesHalfAsMuchToo() {
    WorldView world = world();
    ShipState open = at(10_000, 10_000, 0, 0);
    ShipState byWall = at(5040 + 20, 20_000, 0, 0);
    AutoZoom usual = new AutoZoom();
    AutoZoom paced = new AutoZoom();
    usual.update(world, open, TUNING, ASPECT, 0);
    paced.update(world, open, TUNING, ASPECT, 0);
    double before = usual.update(world, open, TUNING, ASPECT, 1.0 / 60);
    paced.update(world, open, TUNING, ASPECT, 1.0 / 60);
    double full = usual.update(world, byWall, TUNING, ASPECT, 1.0 / 60, 1.0) - before;
    double half = paced.update(world, byWall, TUNING, ASPECT, 1.0 / 60, 0.5) - before;
    assertTrue(full < -0.01, "zooming in: " + full);
    assertEquals(full / 2, half, 1e-9);
  }
}
