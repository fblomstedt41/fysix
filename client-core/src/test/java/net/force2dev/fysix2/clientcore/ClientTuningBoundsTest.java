package net.force2dev.fysix2.clientcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Map;
import net.force2dev.fysix2.clientcore.internal.ClientTuning;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * A client value the game has no meaning for is refused, naming it (FX_R19.05): a share above 1, a
 * count too large, a store of grains too large to hold (docs/adr/0105, addendum).
 */
class ClientTuningBoundsTest {

  @Test
  @Krav("FX_R19.05")
  void aClientValueOutsideItsBoundsIsRefused() {
    Map<String, Double> wrong =
        Map.ofEntries(
            Map.entry("particle.bounce", 1.2),
            Map.entry("dust.most", 50_000.0),
            Map.entry("grid.strength", 1.1),
            Map.entry("dust.strength", 1.5),
            Map.entry("speedLines.strength", 2.0),
            Map.entry("slowdown.pace", 0.05),
            Map.entry("flash.calm", 1.5),
            Map.entry("light.haze", 1.2));
    for (Map.Entry<String, Double> e : wrong.entrySet()) {
      assertFalse(
          ClientTuning.problem(e.getKey(), e.getValue()).isEmpty(),
          e.getKey() + " = " + e.getValue() + " is refused");
    }
    assertTrue(ClientTuning.problem("speedLines.count", 64).length() > 0, "at most 32 lines");
    assertEquals(1, ClientTuning.ceiling("particle.bounce"));
    assertEquals(0.1, ClientTuning.floor("slowdown.pace"), 1e-12);
    assertEquals(Double.POSITIVE_INFINITY, ClientTuning.ceiling("dust.jetReach"), "no ceiling");
    assertTrue(ClientTuning.problem("slowdown.pace", 1.5).length() > 0, "a slowdown, not a rush");
    for (String name : ClientTuning.names()) {
      assertEquals("", ClientTuning.problem(name, shipped(name)), name + " as shipped");
    }
  }

  private static double shipped(String name) {
    return ClientFixtures.tuning().value(name);
  }
}
