package net.force2dev.fysix2.format;

import java.util.LinkedHashMap;
import java.util.Map;
import net.force2dev.fysix2.format.api.TuningSet;

/** What an old tuning file of the game reads as, next to the values the game ships now. */
final class OldTuning {

  private OldTuning() {}

  /**
   * The shipped values as a file the game shipped before release 1.0 has them after it is read:
   * every value the game ships, except a value the game has changed since, which the old file keeps
   * as it wrote it. A reader fills in what a file lacks and changes nothing it has. Since release
   * 1.0 the game ships a wall damage threshold of 60 e/s, the landing's limit, so that a touchdown
   * too hard to land hurts (FX_R02.11); the files before it say 80.
   *
   * @param shipped the tuning the game ships
   * @return the values an old file of the game reads as, in the shipped file's order
   */
  static Map<String, Double> asAnOldFileHasThem(TuningSet shipped) {
    Map<String, Double> values = new LinkedHashMap<>(shipped.values());
    values.put("damage.wallThreshold", 80.0);
    return values;
  }
}
