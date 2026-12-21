package net.force2dev.fysix2.clientcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import net.force2dev.fysix2.clientcore.internal.ClientTuning;
import net.force2dev.fysix2.clientcore.internal.Particles;
import net.force2dev.fysix2.sim.api.BodyState;
import net.force2dev.fysix2.sim.api.FreeBodyState;
import net.force2dev.fysix2.sim.api.ShipState;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.sim.api.WorldView;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * Particles bounce off walls, die at fixed bodies, and swirl aside for bodies that pass through
 * them (FX_R05.07, docs/adr/0105).
 */
class ParticlesAtWallsTest {

  private static final ClientTuning TUNING = ClientFixtures.clientTuning();

  /** The index of the particle nearest a point. */
  private static int nearest(Particles particles, double x, double y) {
    int best = -1;
    double bestDistance = Double.MAX_VALUE;
    for (int i = 0; i < particles.count(); i++) {
      double d = Math.hypot(particles.x(i) - x, particles.y(i) - y);
      if (d < bestDistance) {
        bestDistance = d;
        best = i;
      }
    }
    return best;
  }

  @Test
  @Krav({"FX_R05.07", "FX_R05.02"})
  void aSparkBouncesOffAWallKeepingPartOfItsSpeedAcrossIt() {
    // The fixtures' wall "block" has its lower edge along y = 50 100 from x = 99 200 to 99 300.
    Simulation sim = ClientFixtures.simulation();
    Particles particles = new Particles(10, 1);
    particles.emitBurst(99_250, 50_050, 30, 200, 1, 0, 10);
    for (int i = 0; i < 5; i++) {
      particles.update(sim.view(), 0.1, TUNING);
    }
    assertEquals(1, particles.count(), "a bounce is no death");
    assertTrue(particles.y(0) < 50_100, "still below the edge: " + particles.y(0));
    assertTrue(particles.velocityY(0) < 0, "on its way down again: " + particles.velocityY(0));
    // It keeps 0.4 of its 200 e/s across the edge, less a little of the planet's pull.
    assertEquals(-80, particles.velocityY(0), 6, "the share kept across the wall");
    assertEquals(30, particles.velocityX(0), 1, "its speed along the wall is kept");
  }

  @Test
  @Krav({"FX_R05.07", "FX_R05.02"})
  void aParticleThatReachesAFixedBodyDies() {
    // The fixtures' planet has its top at y = 49 300 below x = 99 000.
    Simulation sim = ClientFixtures.simulation();
    Particles particles = new Particles(10, 1);
    particles.emitBurst(99_000, 49_400, 0, -300, 1, 0, 10);
    particles.emitBurst(98_000, 52_000, 0, 0, 1, 0, 10);
    for (int i = 0; i < 5; i++) {
      particles.update(sim.view(), 0.1, TUNING);
    }
    assertEquals(1, particles.count(), "the one that reached the planet is gone");
    assertTrue(particles.y(0) > 51_000, "the one far from it is left");
  }

  /** A world with one ship, moving right at 400 e/s at (30 000, 30 000), far from everything. */
  private static WorldView passing(Simulation sim) {
    ShipState ship = new ShipState(30_000, 30_000, 400, 0, 0, 0, 0, 6, false);
    return new AlteredWorld(sim.view()).answer("ship", args -> ship).view();
  }

  @Test
  @Krav({"FX_R05.07", "FX_R05.02"})
  void particlesSwirlAsideForAShipPassingThroughThem() {
    Simulation sim = ClientFixtures.simulation();
    WorldView view = passing(sim);
    Particles particles = new Particles(10, 1);
    // Still smoke: ahead of the ship a little above and a little below its way, behind it, and
    // ahead but out of its reach (four of its radii, 24 e).
    particles.emitSmoke(30_015, 30_008, 1, 0, 10);
    particles.emitSmoke(30_015, 29_992, 1, 0, 10);
    particles.emitSmoke(29_985, 30_008, 1, 0, 10);
    particles.emitSmoke(30_040, 30_000, 1, 0, 10);
    particles.update(view, 0.05, TUNING);
    int above = nearest(particles, 30_015, 30_008);
    int below = nearest(particles, 30_015, 29_992);
    int behind = nearest(particles, 29_985, 30_008);
    int far = nearest(particles, 30_040, 30_000);
    assertTrue(particles.velocityY(above) > 20, "pushed up: " + particles.velocityY(above));
    assertTrue(particles.velocityY(below) < -20, "pushed down: " + particles.velocityY(below));
    assertTrue(particles.velocityX(above) > 0, "and a little along the ship's way");
    assertEquals(0, particles.velocityY(behind), 1e-9, "the ship moves away from it");
    assertEquals(0, particles.velocityX(behind), 1e-9);
    assertEquals(0, particles.velocityY(far), 1e-9, "out of the ship's reach");
    assertEquals(0, particles.velocityX(far), 1e-9);
  }

  @Test
  @Krav({"FX_R05.07", "FX_R05.02"})
  void aLooseRockPassingThroughSmokePushesItAsideAndTheShipsOwnExhaustIsNotPushed() {
    Simulation sim = ClientFixtures.simulation();
    // A rock of radius 20 flying up at 200 e/s; the ship thrusting right, its exhaust behind it.
    FreeBodyState rock =
        new FreeBodyState(
            "rock",
            40_000,
            40_000,
            0,
            200,
            20,
            100,
            0,
            List.of(),
            FreeBodyState.Kind.LOOSE,
            false,
            -1,
            0);
    ShipState ship = new ShipState(30_000, 30_000, 300, 0, 0, 0, 1, 6, false);
    // The world as it is a frame of 0.05 s later: the ship has moved on.
    ShipState moved = new ShipState(30_015, 30_000, 300, 0, 0, 0, 1, 6, false);
    WorldView view =
        new AlteredWorld(sim.view())
            .answer("ship", args -> moved)
            .answer("freeBodyCount", args -> 1)
            .answer("freeBody", args -> rock)
            .view();
    Particles particles = new Particles(1000, 1);
    particles.emitSmoke(40_030, 40_040, 1, 0, 10);
    particles.emitExhaust(ship, 0.1, TUNING);
    particles.update(view, 0.05, TUNING);
    int puff = nearest(particles, 40_030, 40_040);
    assertTrue(particles.velocityX(puff) > 20, "aside, to the right: " + particles.velocityX(puff));
    assertTrue(particles.velocityY(puff) > 0, "and along with the rock");
    for (int i = 0; i < particles.count(); i++) {
      if (i != puff) {
        assertTrue(
            particles.velocityX(i) < 300 - 140, "the exhaust still leaves the ship backward");
      }
    }
  }

  @Test
  void particlesOutsideThePaneAreLeftOutOfTheDrawList() {
    // Drawing a particle no one sees costs a shape in every frame (docs/adr/0102, 0105).
    Simulation sim = ClientFixtures.simulation();
    net.force2dev.fysix2.clientcore.internal.CameraState camera =
        new net.force2dev.fysix2.clientcore.internal.CameraState(50_000, 50_000, 1);
    Particles none = new Particles(10, 1);
    Particles some = new Particles(10, 1);
    some.emitSmoke(50_000, 50_000, 1, 0, 10);
    some.emitSmoke(50_000 + 2_000, 50_000, 1, 0, 10);
    some.emitSmoke(50_000, 50_000 - 2_000, 1, 0, 10);
    int without = dots(sim, camera, none);
    int with = dots(sim, camera, some);
    assertEquals(without + 1, with, "only the one in the pane is drawn");
  }

  private static int dots(
      Simulation sim, net.force2dev.fysix2.clientcore.internal.CameraState camera, Particles p) {
    int n = 0;
    for (net.force2dev.fysix2.clientcore.api.DrawList.Shape shape :
        net.force2dev.fysix2.clientcore.internal.SceneBuilder.build(
                sim.view(), 0, camera, p, ClientFixtures.ship(), 1280, 720)
            .shapes()) {
      n += shape instanceof net.force2dev.fysix2.clientcore.api.DrawList.Dot ? 1 : 0;
    }
    return n;
  }

  @Test
  @Krav({"FX_R05.07", "FX_R05.02"})
  void aMovingMoonPassingThroughSmokePushesItAside() {
    // A moon of radius 50 flying up at 200 e/s at (40 000, 40 000), in place of the fixtures'
    // planet; still smoke ahead of it and to its right.
    Simulation sim = ClientFixtures.simulation();
    BodyState moon = new BodyState("moon", 40_000, 40_000, 0, 200, 50, 40, 400, 0, 0);
    WorldView view = new AlteredWorld(sim.view()).answer("body", args -> moon).view();
    Particles particles = new Particles(10, 1);
    particles.emitSmoke(40_060, 40_090, 1, 0, 10);
    particles.update(view, 0.05, TUNING);
    assertEquals(1, particles.count(), "outside the moon, alive");
    assertTrue(particles.velocityX(0) > 20, "aside, to the right: " + particles.velocityX(0));
    assertTrue(particles.velocityY(0) > 0, "and along with the moon");
  }
}
