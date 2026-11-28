package net.force2dev.fysix2.testkit;

import java.util.SplittableRandom;
import java.util.function.Consumer;

/**
 * Minimal seeded property testing: run a check against many generated cases and, on failure, say
 * exactly which seed reproduces it.
 */
public final class Props {

  private Props() {}

  /**
   * Runs {@code property} once per case, each with its own deterministic random source.
   *
   * @param cases number of cases to run
   * @param baseSeed seed of the first case; case {@code i} uses {@code baseSeed + i}
   * @param property the check; throw (for example an assertion error) to fail
   * @throws AssertionError naming the failing seed, with the original failure as cause
   */
  public static void forAll(int cases, long baseSeed, Consumer<SplittableRandom> property) {
    if (cases <= 0) {
      throw new IllegalArgumentException("cases must be positive: " + cases);
    }
    for (int i = 0; i < cases; i++) {
      long seed = baseSeed + i;
      try {
        property.accept(new SplittableRandom(seed));
      } catch (RuntimeException | AssertionError e) {
        throw new AssertionError(
            "Property failed for seed " + seed + " (case " + (i + 1) + " of " + cases + ")", e);
      }
    }
  }
}
