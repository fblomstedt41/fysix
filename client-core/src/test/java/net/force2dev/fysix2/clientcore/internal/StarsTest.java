package net.force2dev.fysix2.clientcore.internal;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import net.force2dev.fysix2.format.api.MissionDef;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * How a mission's star limits and the measures judged by them are written (FX_R13.06,
 * docs/adr/0078): to the precision the limits have, and a measure never shown within a limit it
 * broke.
 */
class StarsTest {

  /** The limits in the game's first language. */
  private static final Texts SWEDISH =
      Texts.read(
              path -> {
                try {
                  return java.nio.file.Files.readAllBytes(
                      java.nio.file.Path.of(System.getProperty("fysix.assets")).resolve(path));
                } catch (java.io.IOException e) {
                  throw new java.io.UncheckedIOException(e);
                }
              })
          .get("sv");

  @Test
  @Krav("FX_R13.06")
  void aMeasureIsShownWithAsManyDecimalsAsTheMissionsLimitsOfItHave() {
    List<MissionDef.Star> stars =
        List.of(
            new MissionDef.Star(0, 0, 0),
            new MissionDef.Star(75, 0, 60),
            new MissionDef.Star(37, 3.5, 12.25));
    assertArrayEquals(new int[] {0, 1, 2}, Stars.decimals(stars), "time, fuel, damage");
    assertArrayEquals(new int[] {0, 0, 0}, Stars.decimals(List.of()));
    // A limit with more decimals than three is shown with three.
    assertArrayEquals(
        new int[] {3, 0, 0}, Stars.decimals(List.of(new MissionDef.Star(1.23456, 0, 0))));
  }

  @Test
  @Krav("FX_R13.06")
  void aStarsLimitsAreWrittenWithoutTheMeasuresItDoesNotLimit() {
    int[] decimals = {0, 1, 0};
    assertEquals(
        "tid 37 s, bränsle 3.5, skada 10",
        Stars.limits(SWEDISH, new MissionDef.Star(37, 3.5, 10), decimals));
    assertEquals(
        "tid 75 s, skada 60", Stars.limits(SWEDISH, new MissionDef.Star(75, 0, 60), decimals));
    assertEquals("bränsle 14.0", Stars.limits(SWEDISH, new MissionDef.Star(0, 14, 0), decimals));
    assertEquals("", Stars.limits(SWEDISH, new MissionDef.Star(0, 0, 0), decimals), "no limit");
  }

  @Test
  @Krav("FX_R13.06")
  void aMeasureIsRoundedUpSoThatOneShownWithinALimitIsWithinIt() {
    // 37.02 s is past a limit of 37 s: it is not shown as 37.
    assertEquals("38", Stars.measure(37.02, 0));
    assertEquals("37", Stars.measure(37.0, 0));
    assertEquals("37", Stars.measure(36.2, 0));
    assertEquals("3.6", Stars.measure(3.52, 1));
    assertEquals("3.5", Stars.measure(3.5, 1));
    assertEquals("0", Stars.measure(0, 0));
    // What the clock's steps add up to is not past the limit by a rounding error.
    assertEquals("100", Stars.measure(100.00000000000001, 0));
    assertEquals("0.3", Stars.measure(0.1 + 0.2, 1));
  }
}
