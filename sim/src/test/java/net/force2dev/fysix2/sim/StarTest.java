package net.force2dev.fysix2.sim;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.sim.api.PredictedPath;
import net.force2dev.fysix2.sim.api.SimEvent;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.sim.api.Simulations;
import net.force2dev.fysix2.sim.api.WorldView;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/** The star: a body that pulls as a planet does, kills on its surface and burns near it. */
class StarTest {

  private static final double X = 5000;
  private static final double Y = 5000;
  private static final double RADIUS = 100;
  private static final double GRAVITY = 80;
  private static final double RANGE = 1500;
  private static final double HEAT = 30;
  private static final double REACH = 400;

  /** A level with a star in the middle and a fighter at a place. */
  private static LevelDef star(double shipX, double shipY, double heading) {
    return TestWorlds.level(10_000, 10_000)
        .star("sol", X, Y, RADIUS, GRAVITY, RANGE, HEAT, REACH)
        .spawn(shipX, shipY, heading)
        .build();
  }

  /** The same level with a planet of the same size and pull in place of the star. */
  private static LevelDef planet(double shipX, double shipY, double heading) {
    return TestWorlds.level(10_000, 10_000)
        .body("sol", X, Y, RADIUS, GRAVITY, RANGE)
        .spawn(shipX, shipY, heading)
        .build();
  }

  private static Simulation match(LevelDef level) {
    return Simulations.create(TestWorlds.match(level, TestWorlds.modern(), TestWorlds.fighter()));
  }

  @Test
  @Krav("FX_R07.03.02")
  void aStarPullsExactlyAsAPlanetOfTheSameSizeAndStrength() {
    WorldView star = match(star(1000, 1000, 0)).view();
    WorldView planet = match(planet(1000, 1000, 0)).view();
    for (double d : new double[] {0, 50, RADIUS, 150, REACH, 800, 1300, 1450, RANGE, 2000}) {
      assertEquals(planet.gravityAt(X + d, Y), star.gravityAt(X + d, Y), "at " + d);
      assertEquals(planet.escapeSpeedAt(X, Y + d), star.escapeSpeedAt(X, Y + d), "at " + d);
    }
    PredictedPath fromStar = star.predictPath(X + 250, Y, 0, 0, 10, 50);
    assertEquals(planet.predictPath(X + 250, Y, 0, 0, 10, 50), fromStar);
    assertEquals("sol", fromStar.endsOn(), "the path falls onto the star, as onto the planet");
    assertTrue(star.body(0).star());
    assertFalse(planet.body(0).star());
    assertEquals(HEAT, star.body(0).heat());
    assertEquals(REACH, star.body(0).heatReach());
  }

  @Test
  @Krav("FX_R07.03.02")
  void aShipThatTouchesAStarIsDestroyedWhereOnAPlanetItWouldLand() {
    // Just above the surface, nose up: it settles softly enough to land on a planet.
    List<SimEvent> onPlanet = TestWorlds.coast(match(planet(X, Y + RADIUS + 12, 90)), 240);
    assertTrue(onPlanet.stream().anyMatch(e -> e instanceof SimEvent.Landed), "lands on a planet");
    assertTrue(onPlanet.stream().noneMatch(e -> e instanceof SimEvent.Destroyed));

    Simulation burning = match(star(X, Y + RADIUS + 12, 90));
    List<SimEvent> onStar = TestWorlds.coast(burning, 240);
    assertTrue(onStar.stream().noneMatch(e -> e instanceof SimEvent.Landed), "nothing lands");
    SimEvent.Destroyed destroyed =
        onStar.stream()
            .filter(e -> e instanceof SimEvent.Destroyed)
            .map(e -> (SimEvent.Destroyed) e)
            .findFirst()
            .orElseThrow();
    assertEquals(SimEvent.DamageCause.STAR, destroyed.cause());
    // It was the surface, not the heat: a heat of 30 a second for the half second of the fall
    // takes less than the fighter's shield, and the surface takes everything at once.
    SimEvent.Damaged last =
        onStar.stream()
            .filter(e -> e instanceof SimEvent.Damaged d && d.tick() == destroyed.tick())
            .map(e -> (SimEvent.Damaged) e)
            .reduce((a, b) -> b)
            .orElseThrow();
    assertTrue(last.hullLoss() > 99, "the whole hull at once: " + last.hullLoss());
  }

  @Test
  @Krav("FX_R07.03.02")
  void theHeatIsFullAtTheSurfaceAndFallsEvenlyToNothingAtItsReach() {
    for (double d : new double[] {RADIUS + 8, 150, 250, 350, REACH - 1, REACH + 1, 600}) {
      Simulation sim = match(star(X + d, Y, 0));
      List<SimEvent> events = TestWorlds.coast(sim, 1);
      // The ship has fallen a little in the step before the heat is measured where it is.
      double at = sim.view().ship(0).x() - X;
      double share = StrictMath.max(0, 1 - (at - RADIUS) / (REACH - RADIUS));
      double lost =
          events.stream()
              .filter(
                  e -> e instanceof SimEvent.Damaged dm && dm.cause() == SimEvent.DamageCause.STAR)
              .mapToDouble(
                  e -> ((SimEvent.Damaged) e).shieldLoss() + ((SimEvent.Damaged) e).hullLoss())
              .sum();
      assertEquals(HEAT * share / 120, lost, 1e-12, "at " + d);
      if (d > REACH) {
        assertEquals(0.0, lost, "nothing beyond the reach");
      }
    }
  }
}
