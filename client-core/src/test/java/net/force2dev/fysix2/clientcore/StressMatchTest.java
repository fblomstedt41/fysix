package net.force2dev.fysix2.clientcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import net.force2dev.fysix2.clientcore.api.GamePane;
import net.force2dev.fysix2.clientcore.api.StressMatch;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * The stress level that FX_R19.01's frame time is measured in: it holds the load the requirement
 * names, on one pane of the whole screen. The time itself is measured in the real window by {@code
 * ./gradlew :desktop:frameTime}, not here.
 */
class StressMatchTest {

  private static final double FRAME = 1.0 / 60;

  /** Runs the stress level for a time in frames of a given length, then checks it each frame. */
  private static void holdsTheLoad(double frame) {
    StressMatch stress = StressMatch.open(ClientFixtures::asset);
    // Two seconds for the ships to fill the air with shots; then the load is held for one.
    for (double t = 0; t < 2; t += frame) {
      stress.frame(frame);
    }
    int frames = 0;
    int waves = 0;
    for (double t = 0; t < 1; t += frame) {
      stress.frame(frame);
      StressMatch.Load load = stress.load();
      assertEquals(StressMatch.BODIES, load.bodies(), "level A at " + t + " s");
      assertTrue(load.shots() >= StressMatch.SHOTS, "level B at " + t + " s: " + load);
      assertEquals(StressMatch.PARTICLES, load.particles(), "level C at " + t + " s");
      // A wave that ends within a frame is replaced in the frame after: seven for that moment.
      assertTrue(
          load.waves() == StressMatch.WAVES || load.waves() == StressMatch.WAVES - 1,
          "waves at " + t + " s: " + load);
      frames++;
      waves += load.waves();
    }
    assertTrue(
        (double) waves / frames >= StressMatch.WAVES - 0.1,
        "live waves on average: " + (double) waves / frames);
  }

  @Test
  @Krav("FX_R19.01")
  void theLoadIsHeldWhenFramesAreShorterThanASimulationStep() {
    // The frame time is measured without vertical sync, at some hundreds of frames a second.
    holdsTheLoad(1.0 / 250);
  }

  @Test
  @Krav("FX_R19.01")
  void theStressLevelHoldsTwoHundredBodiesTwoThousandShotsTwentyThousandParticlesAndEightWaves() {
    holdsTheLoad(FRAME);
    StressMatch stress = StressMatch.open(ClientFixtures::asset);
    stress.frame(FRAME);
    List<GamePane> panes = stress.panes(1920, 1080);
    assertEquals(1, panes.size(), "one pane");
    assertEquals(1920, panes.get(0).width());
    assertEquals(1080, panes.get(0).height());
  }
}
