package net.force2dev.fysix2.sim;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.sim.api.BodyState;
import net.force2dev.fysix2.sim.api.FreeBodyState;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.sim.api.Simulations;
import net.force2dev.fysix2.sim.api.TickInput;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * Taking speed from a moving body. A probe is sent past a moon and its speed is compared before and
 * after, both measured outside the moon's range, where the moon pulls exactly nothing.
 *
 * <p>The moon is the "slungmåne" of chapter 21: radius 150, surface gravity 200, moving at about
 * 120 e/s. Here it has a range of 900.
 */
class SlingshotTest {

  private static final double MOON_SPEED = 120.0;
  private static final double CENTRE = 30_000;
  private static final double ORBIT = 20_000;

  /** The moon starts at (50 000, 30 000) and moves straight up, on a very wide circle. */
  private static TestWorlds.Builder movingMoon() {
    double period = 2 * Math.PI * ORBIT / MOON_SPEED;
    return TestWorlds.level(100_000, 100_000)
        .orbiting("moon", 150, 200, 900, CENTRE, CENTRE, ORBIT, period, 0)
        .spawn(1000, 1000, 0);
  }

  private static TestWorlds.Builder stillMoon() {
    return TestWorlds.level(100_000, 100_000)
        .body("moon", CENTRE + ORBIT, CENTRE, 150, 200, 900)
        .spawn(1000, 1000, 0);
  }

  /**
   * Sends a probe leftward at 250 e/s so that, if the moon stood still, it would pass {@code
   * offset} below the moon's centre. Returns the probe's speed once it has left the moon's range
   * again, or NaN if it hit the moon (a bounce loses speed and is not a pass).
   */
  private static double speedAfterPass(TestWorlds.Builder world, double offset, boolean moving) {
    double startX = CENTRE + ORBIT + 1500;
    // A moving moon is higher up by the time the probe arrives; aim where it will be.
    double flightTime = 1500 / 250.0;
    double startY = CENTRE - offset + (moving ? MOON_SPEED * flightTime : 0);
    LevelDef level = world.free("probe", startX, startY, -250, 0, 3).build();
    Simulation sim = Simulations.create(level, TestWorlds.tuning(), 1);
    boolean entered = false;
    boolean[] collided = {false};
    for (int tick = 0; tick < 120 * 40; tick++) {
      sim.step(
          new TickInput(sim.tick(), List.of(PlayerInput.NONE), List.of()),
          event -> collided[0] = true);
      if (collided[0]) {
        return Double.NaN;
      }
      BodyState moon = sim.view().body(0);
      FreeBodyState probe = sim.view().freeBody(0);
      double apart = Math.hypot(probe.x() - moon.x(), probe.y() - moon.y());
      if (apart < 900) {
        entered = true;
      } else if (entered) {
        return Math.hypot(probe.velocityX(), probe.velocityY());
      }
    }
    throw new AssertionError("the probe never passed the moon (offset " + offset + ")");
  }

  @Test
  @Krav({"FX_R04.13", "FX_R18.08"})
  void passingBehindAMovingMoonGainsSpeed() {
    double best = 0;
    for (double offset = 200; offset <= 700; offset += 50) {
      double after = speedAfterPass(movingMoon(), offset, true);
      if (!Double.isNaN(after)) {
        assertTrue(after > 250.0, "no gain passing " + offset + " behind the moon: " + after);
        best = Math.max(best, after);
      }
    }
    // A close pass should give a real boost: here at least a quarter of the moon's speed.
    assertTrue(best > 250 + MOON_SPEED / 4, "best speed after a pass was only " + best);
    // And never more than the theoretical limit of twice the moon's speed.
    assertTrue(best < 250 + 2 * MOON_SPEED, "impossible gain: " + best);
  }

  @Test
  @Krav("FX_R04.13")
  void passingInFrontOfAMovingMoonLosesSpeed() {
    double after = speedAfterPass(movingMoon(), -400, true);
    assertTrue(after < 250.0, "passing in front should cost speed: " + after);
  }

  @Test
  @Krav({"FX_R04.13", "FX_R18.08"})
  void passingABodyThatStandsStillKeepsTheSpeed() {
    for (double offset = 200; offset <= 700; offset += 100) {
      double after = speedAfterPass(stillMoon(), offset, false);
      if (!Double.isNaN(after)) {
        assertEquals(250.0, after, 0.25, "speed changed passing " + offset + " from a still body");
      }
    }
  }
}
