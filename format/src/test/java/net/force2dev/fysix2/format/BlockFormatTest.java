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
import net.force2dev.fysix2.format.api.BlockDef;
import net.force2dev.fysix2.format.api.FormatException;
import net.force2dev.fysix2.format.api.FormatVersion;
import net.force2dev.fysix2.format.api.Formats;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * A building block, a selection of a level's objects saved to be used in other levels (block format
 * 1) (FX_R11.13, docs/adr/0106).
 */
class BlockFormatTest {

  private static String sample() throws IOException {
    try (InputStream in = BlockFormatTest.class.getResourceAsStream("/blocks/v1/port.json")) {
      assertNotNull(in, "the sample block");
      return new String(in.readAllBytes(), StandardCharsets.UTF_8);
    }
  }

  private static BlockDef read(String json) {
    return Formats.readBlock(
        new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8)), "byggblock/port.json");
  }

  private static void assertRejected(String json, String part) {
    FormatException error = assertThrows(FormatException.class, () -> read(json));
    assertTrue(error.getMessage().startsWith("byggblock/port.json: "), error.getMessage());
    assertTrue(error.getMessage().contains(part), error.getMessage());
  }

  @Test
  @Krav("FX_R11.13")
  void aBlockHoldsObjectsOfALevelInItsOwnFieldAndIsWrittenAndReadBack() throws IOException {
    BlockDef block = read(sample());
    assertEquals(FormatVersion.BLOCK, block.formatVersion());
    assertEquals("Port med torn", block.name());
    assertEquals(2, block.parts().walls().size());
    assertEquals(1, block.parts().turrets().size());
    assertEquals(1, block.parts().gates().size());
    assertEquals(600, block.parts().width());
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    Formats.writeBlock(block, out);
    assertEquals(block, read(out.toString(StandardCharsets.UTF_8)));
  }

  @Test
  @Krav({"FX_R11.13", "FX_R11.14"})
  void aBlocksLevelOfAnOlderVersionFollowsTheLevelFormatsMigrations() throws IOException {
    // The sample's objects as level format 8 had them: no music, no decor and no dust.
    String v8 =
        sample()
            .replace("\"formatVersion\" : 9", "\"formatVersion\" : 8")
            .replace("    \"music\" : \"orbit\",\n", "")
            .replace(",\n    \"decor\" : []", "")
            .replace(",\n    \"dust\" : 30", "");
    BlockDef block = read(v8);
    assertEquals(FormatVersion.LEVEL, block.parts().formatVersion());
    assertEquals(read(sample()).parts().walls(), block.parts().walls());
    assertEquals(java.util.List.of(), block.parts().decor());
    // The level's migration refuses what its version did not have, naming where it is.
    assertRejected(
        v8.replace("\"motherShips\" : []", "\"motherShips\" : [], \"decor\" : []"), "decor");
  }

  @Test
  @Krav("FX_R11.13")
  void aBlockIsCheckedBeforeItIsWritten() throws IOException {
    BlockDef block = read(sample());
    BlockDef unnamed = new BlockDef(block.formatVersion(), " ", block.parts());
    assertThrows(
        FormatException.class, () -> Formats.writeBlock(unnamed, new ByteArrayOutputStream()));
  }

  @Test
  @Krav({"FX_R11.13", "FX_R19.05"})
  void aBlockTheFormatCannotUseIsRefusedAndNamed() throws IOException {
    String sample = sample();
    assertRejected(sample.replace("\"Port med torn\"", "\"\""), "name");
    assertRejected(
        sample.replace("\"Port med torn\"", "\"" + "x".repeat(BlockDef.LONGEST_NAME + 1) + "\""),
        "name");
    // A level inside from a newer game is refused, naming the field.
    assertRejected(
        sample.replace("\"formatVersion\" : 9", "\"formatVersion\" : 99"), "parts.formatVersion");
    // Two of its objects cannot share a name.
    assertRejected(sample.replace("\"id\" : \"vägg-2\"", "\"id\" : \"vägg-1\""), "vägg-1");
    // A block of nothing.
    StringBuilder empty = new StringBuilder();
    for (String line : sample.split("\n", -1)) {
      String trimmed = line.strip();
      boolean list =
          trimmed.startsWith("\"walls\"")
              || trimmed.startsWith("\"gates\"")
              || trimmed.startsWith("\"turrets\"");
      empty.append(list ? line.substring(0, line.indexOf('[')) + "[]," : line).append('\n');
    }
    assertRejected(empty.toString(), "parts: at least one object");
    assertRejected(sample.replace("\"formatVersion\" : 1,", "\"formatVersion\" : 2,"), "version 2");
  }
}
