package net.force2dev.fysix2.sim;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.format.api.WallDef;
import net.force2dev.fysix2.sim.api.BodyState;
import net.force2dev.fysix2.sim.api.FreeBodyState;
import net.force2dev.fysix2.sim.api.SimEvent;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.sim.api.Simulations;
import net.force2dev.fysix2.sim.api.WorldView;
import net.force2dev.fysix2.testkit.Krav;
import net.force2dev.fysix2.testkit.Props;
import org.junit.jupiter.api.Test;

/**
 * Collisions with walls and bodies. Loose objects are used as probes because they can be given any
 * start velocity; ships move through the same code.
 */
class CollisionTest {

  private static final double PROBE = 5.0;

  /** A room 2000 x 2000 with walls 40 thick, a slanted block and a thin fence inside. */
  private static TestWorlds.Builder room() {
    return TestWorlds.level(2000, 2000)
        .box("floor", 0, 0, 2000, 40)
        .box("roof", 0, 1960, 2000, 2000)
        .box("left", 0, 40, 40, 1960)
        .box("right", 1960, 40, 2000, 1960)
        .wall("block", 1200, 500, 1500, 650, 1350, 900)
        .box("fence", 600, 1300, 1000, 1301)
        .spawn(300, 300, 0);
  }

  private static boolean insideAnyWall(WorldView view, double x, double y) {
    for (WallDef wall : view.walls()) {
      List<Point> p = wall.points();
      boolean inside = false;
      for (int i = 0, j = p.size() - 1; i < p.size(); j = i++) {
        if ((p.get(i).y() > y) != (p.get(j).y() > y)
            && x
                < (p.get(j).x() - p.get(i).x()) * (y - p.get(i).y()) / (p.get(j).y() - p.get(i).y())
                    + p.get(i).x()) {
          inside = !inside;
        }
      }
      if (inside) {
        return true;
      }
    }
    return false;
  }

  private static double distanceToNearestWallEdge(WorldView view, double x, double y) {
    double best = Double.POSITIVE_INFINITY;
    for (WallDef wall : view.walls()) {
      List<Point> p = wall.points();
      for (int i = 0; i < p.size(); i++) {
        Point a = p.get(i);
        Point b = p.get((i + 1) % p.size());
        double ex = b.x() - a.x();
        double ey = b.y() - a.y();
        double u = ((x - a.x()) * ex + (y - a.y()) * ey) / (ex * ex + ey * ey);
        u = Math.max(0, Math.min(1, u));
        best = Math.min(best, Math.hypot(x - (a.x() + ex * u), y - (a.y() + ey * u)));
      }
    }
    return best;
  }

  @Test
  @Krav({"FX_R04.18", "FX_R04.19", "FX_R18.08"})
  void nothingIsEverLeftInsideAWallAtAnySpeedOrAngle() {
    Props.forAll(
        300,
        11L,
        random -> {
          double speed = random.nextDouble(10, 1500);
          double angle = random.nextDouble(0, 2 * Math.PI);
          LevelDef level =
              room()
                  .free(
                      "probe",
                      random.nextDouble(200, 500),
                      random.nextDouble(1000, 1200),
                      Math.cos(angle) * speed,
                      Math.sin(angle) * speed,
                      PROBE)
                  .build();
          Simulation sim = Simulations.create(level, TestWorlds.tuning(), 1);
          for (int tick = 0; tick < 360; tick++) {
            TestWorlds.step(sim);
            FreeBodyState probe = sim.view().freeBody(0);
            assertFalse(
                insideAnyWall(sim.view(), probe.x(), probe.y()),
                "inside a wall at tick " + tick + ": " + probe);
            double clearance = distanceToNearestWallEdge(sim.view(), probe.x(), probe.y());
            assertTrue(
                clearance >= PROBE - 1e-6,
                "overlapping a wall by " + (PROBE - clearance) + " at tick " + tick + ": " + probe);
            assertTrue(
                probe.x() > 40 && probe.x() < 1960 && probe.y() > 40 && probe.y() < 1960,
                "left the room at tick " + tick + ": " + probe);
          }
        });
  }

  @Test
  @Krav({"FX_R04.18", "FX_R18.08"})
  void aWallOneUnitThinStopsAnObjectAtTheHardSpeedCap() {
    // The fence spans x 600..1000 at y 1300..1301. Fired straight up from below at 1500 e/s, the
    // probe moves 12.5 e per step, more than twelve times the fence's thickness.
    for (double x = 610; x <= 990; x += 7.3) {
      for (double startY : new double[] {1100, 1103.7, 1108.1}) {
        LevelDef level = room().free("probe", x, startY, 0, 1500, PROBE).build();
        Simulation sim = Simulations.create(level, TestWorlds.tuning(), 1);
        for (int tick = 0; tick < 30; tick++) {
          TestWorlds.step(sim);
          assertTrue(
              sim.view().freeBody(0).y() < 1300,
              "passed through the fence from x=" + x + ", y=" + startY + " at tick " + tick);
        }
      }
    }
  }

  @Test
  @Krav("FX_R04.19")
  void aBounceReflectsTheVelocityAndLosesSpeed() {
    // Straight down onto the floor (top at y=40) at 300 e/s, no gravity in this level.
    LevelDef level = room().free("probe", 1000, 200, 0, -300, PROBE).build();
    Simulation sim = Simulations.create(level, TestWorlds.tuning(), 1);
    List<SimEvent> events = TestWorlds.coast(sim, 120);
    FreeBodyState probe = sim.view().freeBody(0);
    assertEquals(150.0, probe.velocityY(), 1e-9, "restitution 0.5 should halve the speed");
    assertEquals(0.0, probe.velocityX(), 1e-9);
    assertTrue(probe.y() > 45, "the probe should be on its way up: " + probe);
    assertEquals(1, events.size(), events.toString());
  }

  @Test
  @Krav("FX_R04.19")
  void slidingAlongAWallLosesSpeedToFriction() {
    // A shallow approach to the floor: most of the motion is along the wall.
    LevelDef level = room().free("probe", 500, 60, 400, -40, PROBE).build();
    Simulation sim = Simulations.create(level, TestWorlds.tuning(), 1);
    TestWorlds.coast(sim, 60);
    FreeBodyState probe = sim.view().freeBody(0);
    // The speed across the wall changes by 40 + 20 = 60; friction 0.1 takes a tenth of that from
    // the slide, however fast the slide is.
    assertEquals(394.0, probe.velocityX(), 1e-9);
    assertEquals(20.0, probe.velocityY(), 1e-9);
  }

  @Test
  @Krav({"FX_R04.11", "FX_R07.03.01"})
  void anObjectFallingOnABodyBouncesAndStaysOutside() {
    LevelDef level =
        TestWorlds.level(4000, 4000)
            .body("p", 2000, 2000, 300, 80, 1500)
            .free("stone", 2000, 2700, 0, 0, PROBE)
            .spawn(100, 100, 0)
            .build();
    Simulation sim = Simulations.create(level, TestWorlds.tuning(), 1);
    boolean bounced = false;
    for (int tick = 0; tick < 120 * 20; tick++) {
      TestWorlds.step(sim);
      FreeBodyState stone = sim.view().freeBody(0);
      double fromCentre = Math.hypot(stone.x() - 2000, stone.y() - 2000);
      assertTrue(fromCentre >= 300 + PROBE - 1e-6, "inside the body at tick " + tick);
      bounced |= stone.velocityY() > 1.0;
    }
    assertTrue(bounced, "the stone should have bounced off the surface");
  }

  @Test
  @Krav("FX_R04.11")
  void aMovingBodyPushesWhatIsInItsWayAndNeverSwallowsIt() {
    // A moon circling a far-away centre: here it moves almost straight up at about 126 e/s.
    LevelDef level =
        TestWorlds.level(40000, 40000)
            .orbiting("moon", 150, 0, 600, 0, 20000, 20000, 1000, 0)
            .free("stone", 20000, 20400, 0, 0, PROBE)
            .spawn(30000, 100, 0)
            .build();
    Simulation sim = Simulations.create(level, TestWorlds.tuning(), 1);
    boolean hit = false;
    for (int tick = 0; tick < 120 * 6; tick++) {
      TestWorlds.step(sim);
      BodyState moon = sim.view().body(0);
      FreeBodyState stone = sim.view().freeBody(0);
      double apart = Math.hypot(stone.x() - moon.x(), stone.y() - moon.y());
      assertTrue(apart >= 150 + PROBE - 1e-6, "inside the moon at tick " + tick + ": " + apart);
      hit |= stone.velocityY() > 100;
    }
    assertTrue(hit, "the moon should have knocked the stone along");
  }

  @Test
  @Krav("FX_R18.19")
  void aCollisionIsReportedWithWhatHitWhatAndHowHard() {
    LevelDef level = room().free("probe", 1000, 200, 0, -300, PROBE).build();
    Simulation sim = Simulations.create(level, TestWorlds.tuning(), 1);
    List<SimEvent> events = TestWorlds.coast(sim, 120);
    SimEvent.Collided hit = (SimEvent.Collided) events.get(0);
    assertEquals(SimEvent.Mover.FREE_BODY, hit.mover());
    assertEquals(0, hit.moverIndex());
    assertEquals(SimEvent.Surface.WALL, hit.surface());
    assertEquals("floor", hit.surfaceId());
    assertEquals(300.0, hit.impactSpeed(), 1e-9);
    assertEquals(40 + PROBE, hit.y(), 1e-9, "contact is reported at the surface");
    assertTrue(hit.tick() > 0 && hit.tick() < 120);
  }

  @Test
  @Krav("FX_R18.19")
  void freeFlightReportsNothing() {
    LevelDef level = room().free("probe", 1000, 1000, 5, 5, PROBE).build();
    Simulation sim = Simulations.create(level, TestWorlds.tuning(), 1);
    assertEquals(List.of(), TestWorlds.coast(sim, 240));
  }
}
