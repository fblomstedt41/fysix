package net.force2dev.fysix2.format;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import net.force2dev.fysix2.format.api.AtmosphereDef;
import net.force2dev.fysix2.format.api.BodyDef;
import net.force2dev.fysix2.format.api.FormatException;
import net.force2dev.fysix2.format.api.Formats;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/** A body's atmosphere in level format 8 (FX_R04.30, docs/adr/0086). */
class AtmosphereFormatTest {

  private static String fixture(String resource) throws IOException {
    try (InputStream in = AtmosphereFormatTest.class.getResourceAsStream(resource)) {
      assertNotNull(in, "the fixture " + resource + " is missing");
      return new String(in.readAllBytes(), StandardCharsets.UTF_8);
    }
  }

  private static LevelDef read(String json) {
    return Formats.readLevel(
        new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8)), "test.json");
  }

  private static void assertRejected(String json, String... expectedInMessage) {
    FormatException error = assertThrows(FormatException.class, () -> read(json));
    for (String expected : expectedInMessage) {
      assertTrue(
          error.getMessage().contains(expected),
          "expected '" + expected + "' in: " + error.getMessage());
    }
  }

  private static final String AIR =
      "\"atmosphere\": {\n        \"height\": 30,\n        \"drag\": 0.5\n      }";

  @Test
  @Krav("FX_R04.30")
  void aBodysAtmosphereIsReadWrittenAndReadBackTheSame() throws IOException {
    String json = fixture("/levels/v8/everything.json");
    assertTrue(json.contains(AIR), "the sample's atmosphere is written as the test expects");
    LevelDef level = read(json);
    BodyDef sun = level.bodies().get(0);
    assertEquals(new AtmosphereDef(30, 0.5), sun.atmosphere());
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    Formats.writeLevel(level, out);
    assertEquals(level, read(out.toString(StandardCharsets.UTF_8)));
    // A body without air says so with null; the field is still written.
    LevelDef bare = read(json.replace(AIR, "\"atmosphere\": null"));
    assertNull(bare.bodies().get(0).atmosphere());
    // Every body of the version 8 samples names the field: a file without it is refused.
    assertRejected(json.replace(",\n      " + AIR, ""), "atmosphere");
  }

  @Test
  @Krav("FX_R04.30")
  void aBodyOfVersionSevenHasNoAtmosphereAndAVersionSevenFileWithOneIsRefused() throws IOException {
    for (String sample : List.of("minimal.json", "everything.json")) {
      LevelDef old = read(fixture("/levels/v7/" + sample));
      for (BodyDef body : old.bodies()) {
        assertNull(body.atmosphere(), sample + ": " + body.id());
      }
    }
    String v7 = fixture("/levels/v7/minimal.json");
    assertRejected(
        v7.replace("\"slingBonus\" : 0.15,", "\"slingBonus\" : 0.15, \"atmosphere\" : null,"),
        "bodies[0].atmosphere",
        "version 7");
  }

  @Test
  @Krav({"FX_R04.30", "FX_R19.05"})
  void anAtmospheresHeightAndDragAreCheckedAndAWrongOneIsNamed() throws IOException {
    String json = fixture("/levels/v8/everything.json");
    assertRejected(json.replace(AIR, AIR.replace("\"height\": 30", "\"height\": 0")), "height");
    assertRejected(
        json.replace(AIR, AIR.replace("\"height\": 30", "\"height\": 200000")),
        "bodies[sol].atmosphere.height");
    assertRejected(
        json.replace(AIR, AIR.replace("\"drag\": 0.5", "\"drag\": 0")),
        "bodies[sol].atmosphere.drag");
    assertRejected(
        json.replace(AIR, AIR.replace("\"drag\": 0.5", "\"drag\": 11")),
        "bodies[sol].atmosphere.drag");
    assertRejected(
        json.replace(AIR, AIR.replace("\"drag\": 0.5", "\"drag\": 0.5, \"thin\": 1")), "thin");
  }
}
