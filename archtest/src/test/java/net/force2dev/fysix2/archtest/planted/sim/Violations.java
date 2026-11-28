package net.force2dev.fysix2.archtest.planted.sim;

import java.awt.Color;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

/**
 * Fixture: breaks every determinism and presentation rule on purpose. Never used by the game; it
 * exists so that {@code ArchitectureTest} can prove the rules detect violations.
 */
public final class Violations {

  private Violations() {}

  static long readsTheClock() {
    return System.nanoTime();
  }

  static double usesPlatformMath(double x) {
    return Math.sin(x);
  }

  static int usesUnseededRandomAndHashOrder() {
    Map<String, Integer> map = new HashMap<>();
    map.put("a", new Random().nextInt());
    return map.size();
  }

  static int usesPresentationCode() {
    return Color.RED.getRGB();
  }
}
