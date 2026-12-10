package net.force2dev.fysix2.format;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import net.force2dev.fysix2.format.api.DecorDef;
import net.force2dev.fysix2.format.api.FormatException;
import net.force2dev.fysix2.format.api.Formats;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * Decor in level format 9 (FX_R07.03.18, FX_R07.11, docs/adr/0106): lines without physics, in a
 * layer behind or in front of the play field, each moving at a speed of its own against the camera.
 */
class DecorFormatTest {

  private static String fixture(String resource) throws IOException {
    try (InputStream in = DecorFormatTest.class.getResourceAsStream(resource)) {
      assertNotNull(in, "the fixture " + resource + " is missing");
      return new String(in.readAllBytes(), StandardCharsets.UTF_8);
    }
  }

  private static LevelDef level(String json) {
    return Formats.readLevel(
        new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8)), "test.json");
  }

  private static void assertRejected(String json, String... expected) {
    FormatException error = assertThrows(FormatException.class, () -> level(json));
    for (String part : expected) {
      assertTrue(
          error.getMessage().contains(part), "expected '" + part + "' in: " + error.getMessage());
    }
  }

  /** The version 9 sample with its decor replaced by the given entry. */
  private static String withDecor(String entry) throws IOException {
    String sample = fixture("/levels/v9/minimal.json");
    int start = sample.indexOf("\"decor\" : [");
    assertTrue(start > 0, "the sample has decor");
    int open = sample.indexOf('[', start);
    int end = open;
    for (int depth = 0; ; end++) {
      char c = sample.charAt(end);
      depth += c == '[' ? 1 : c == ']' ? -1 : 0;
      if (depth == 0) {
        break;
      }
    }
    return sample.substring(0, start) + "\"decor\" : [ " + entry + " " + sample.substring(end);
  }

  private static String entry(
      String layer, double parallax, String colour, double strength, String points) {
    return "{ \"id\" : \"nebulosa\", \"layer\" : \""
        + layer
        + "\", \"parallax\" : "
        + parallax
        + ", \"points\" : "
        + points
        + ", \"closed\" : true, \"colour\" : \""
        + colour
        + "\", \"strength\" : "
        + strength
        + " }";
  }

  /** A nebula far behind the field and a girder close in front of it. */
  private static final String BACK_AND_FRONT =
      "{ \"id\" : \"nebulosa\", \"layer\" : \"back\", \"parallax\" : 0.6, \"points\" : [ { \"x\" :"
          + " 100, \"y\" : 600 }, { \"x\" : 300, \"y\" : 700 }, { \"x\" : 500, \"y\" : 620 } ],"
          + " \"closed\" : false, \"colour\" : \"white\", \"strength\" : 0.25 }, { \"id\" : \"balk\","
          + " \"layer\" : \"front\", \"parallax\" : 0.3, \"points\" : [ { \"x\" : 0, \"y\" : 100 }, {"
          + " \"x\" : 1000, \"y\" : 140 } ], \"closed\" : false, \"colour\" : \"solid\", \"strength\" :"
          + " 0.2 }";

  private static final String THREE =
      "[ { \"x\" : 0, \"y\" : 0 }, { \"x\" : 100, \"y\" : 0 }, { \"x\" : 50, \"y\" : 80 } ]";

  @Test
  @Krav({"FX_R07.03.18", "FX_R07.11"})
  void aLevelHoldsDecorInLayersBehindAndInFrontAndIsWrittenAndReadBackWithIt() throws IOException {
    assertEquals(List.of(), level(fixture("/levels/v9/minimal.json")).decor(), "none by default");
    LevelDef sample = level(withDecor(BACK_AND_FRONT));
    assertEquals(2, sample.decor().size());
    DecorDef back = sample.decor().get(0);
    assertEquals(DecorDef.BACK, back.layer());
    assertEquals(0.6, back.parallax());
    assertEquals(
        List.of(new Point(100, 600), new Point(300, 700), new Point(500, 620)), back.points());
    assertEquals(DecorDef.WHITE, back.colour());
    DecorDef front = sample.decor().get(1);
    assertEquals(DecorDef.FRONT, front.layer());
    assertEquals(DecorDef.SOLID, front.colour());
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    Formats.writeLevel(sample, out);
    String written = out.toString(StandardCharsets.UTF_8);
    assertTrue(written.contains("\"decor\""), written);
    assertEquals(sample, level(written));
    // The speed against the camera: behind slower than the play field, in front faster.
    assertEquals(0.4, back.speed(), 1e-12);
    assertEquals(1.3, front.speed(), 1e-12);
  }

  @Test
  @Krav({"FX_R07.03.18", "FX_R11.14"})
  void aLevelOfVersionEightHasNoDecorAndOneThatHoldsDecorIsRefused() throws IOException {
    for (String sample : List.of("minimal.json", "everything.json")) {
      LevelDef old = level(fixture("/levels/v8/" + sample));
      assertEquals(List.of(), old.decor(), sample);
    }
    String v8 = fixture("/levels/v8/minimal.json");
    assertRejected(v8.replace("\"name\" :", "\"decor\" : [ ], \"name\" :"), "decor", "version 8");
  }

  @Test
  @Krav({"FX_R07.03.18", "FX_R19.05"})
  void decorOutsideWhatTheFormatTakesIsRefusedAndNamed() throws IOException {
    assertRejected(withDecor(entry("middle", 0.5, "white", 0.2, THREE)), "decor[nebulosa].layer");
    assertRejected(withDecor(entry("back", 1.0, "white", 0.2, THREE)), "decor[nebulosa].parallax");
    assertRejected(withDecor(entry("back", -0.1, "white", 0.2, THREE)), "decor[nebulosa].parallax");
    assertRejected(withDecor(entry("back", 0.5, "red", 0.2, THREE)), "decor[nebulosa].colour");
    assertRejected(withDecor(entry("back", 0.5, "mint", 0.2, THREE)), "decor[nebulosa].colour");
    assertRejected(withDecor(entry("back", 0.5, "solid", 0.0, THREE)), "decor[nebulosa].strength");
    assertRejected(
        withDecor(entry("back", 0.5, "solid", DecorDef.MOST_STRENGTH + 0.01, THREE)),
        "decor[nebulosa].strength");
    assertRejected(
        withDecor(entry("front", 0.5, "white", 0.2, "[ { \"x\" : 0, \"y\" : 0 } ]")),
        "decor[nebulosa].points");
    // Two decor entries, or decor and a wall, cannot share a name.
    String twice =
        withDecor(
            entry("back", 0.5, "white", 0.2, THREE)
                + ", "
                + entry("front", 0.2, "white", 0.2, THREE));
    assertRejected(twice, "decor[nebulosa].id");
    assertRejected(
        withDecor(entry("back", 0.5, "white", 0.2, THREE).replace("nebulosa", "golv")), "golv");
    // At the limits it is taken: a layer that moves with the field, and the strongest decor.
    level(withDecor(entry("front", 0.0, "solid", DecorDef.MOST_STRENGTH, THREE)));
  }

  @Test
  @Krav({"FX_R07.03.18", "FX_R14.19"})
  void decorIsNeverAsStrongAsWhatIsSolidAndHasNoColourOfAPlayerOrOfDanger() {
    assertTrue(DecorDef.MOST_STRENGTH < 0.5, "decor at most half as strong as a wall's line");
    assertEquals(List.of(DecorDef.WHITE, DecorDef.SOLID), DecorDef.COLOURS);
    assertEquals(List.of(DecorDef.BACK, DecorDef.FRONT), DecorDef.LAYERS);
  }
}
