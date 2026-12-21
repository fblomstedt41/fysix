package net.force2dev.fysix2.format;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import net.force2dev.fysix2.format.api.BlockDef;
import net.force2dev.fysix2.format.api.FormatException;
import net.force2dev.fysix2.format.api.Formats;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.WallDef;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * Walls that wear, in level format 10 (FX_R07.07, docs/adr/0116): a wall's material says how much
 * hull each small piece of it has, and 0 is a wall that does not wear, as every wall of version 9.
 */
class WornWallFormatTest {

  private static String fixture(String resource) throws IOException {
    try (InputStream in = WornWallFormatTest.class.getResourceAsStream(resource)) {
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

  @Test
  @Krav("FX_R07.07")
  void aWallsToughnessIsWrittenAndReadBack() throws IOException {
    LevelDef sample = level(fixture("/levels/v10/minimal.json"));
    WallDef.Material material = sample.walls().get(0).material();
    assertEquals(new WallDef.Material(1.5, 0, 3, 25), material);
    assertTrue(material.wears());
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    Formats.writeLevel(sample, out);
    String written = out.toString(StandardCharsets.UTF_8);
    assertTrue(written.contains("\"toughness\""), written);
    assertEquals(sample, level(written));
  }

  @Test
  @Krav({"FX_R07.07", "FX_R11.14"})
  void aWallOfVersionNineDoesNotWearAndOneThatSaysHowToughIsRefused() throws IOException {
    String v9 = fixture("/levels/v9/minimal.json");
    WallDef.Material material = level(v9).walls().get(0).material();
    assertEquals(new WallDef.Material(1.5, 0, 3, 0), material);
    assertFalse(material.wears());
    // A block's parts are a level of their own version, and gain it the same way.
    try (InputStream in = WornWallFormatTest.class.getResourceAsStream("/blocks/v1/port.json")) {
      BlockDef block = Formats.readBlock(in, "port.json");
      for (WallDef wall : block.parts().walls()) {
        assertEquals(0, wall.material().toughness(), wall.id());
      }
    }
    assertRejected(
        v9.replace("\"damage\" : 3 }", "\"damage\" : 3, \"toughness\" : 10 }"),
        "toughness",
        "version 9");
  }

  @Test
  @Krav({"FX_R07.07", "FX_R19.05"})
  void aNegativeToughnessIsRefusedAndNamed() throws IOException {
    assertRejected(
        fixture("/levels/v10/minimal.json").replace("\"toughness\" : 25", "\"toughness\" : -1"),
        "walls[golv].material.toughness");
  }
}
