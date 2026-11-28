package net.force2dev.fysix2.format.internal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import net.force2dev.fysix2.format.api.FormatException;
import net.force2dev.fysix2.format.api.Migration;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * Proves the migration mechanism with an invented second version. The first real migration, with a
 * real old level file, comes when the level format first changes.
 */
class JsonCodecMigrationTest {

  /** The invented version 2: the field {@code title} of version 1 is called {@code name}. */
  record DocV2(int formatVersion, String name) {}

  private static final Migration RENAME_TITLE =
      new Migration() {
        @Override
        public int from() {
          return 1;
        }

        @Override
        public JsonNode apply(JsonNode document) {
          ObjectNode changed = ((ObjectNode) document).deepCopy();
          changed.set("name", changed.remove("title"));
          changed.put("formatVersion", 2);
          return changed;
        }
      };

  private static DocV2 read(String json, List<Migration> migrations) {
    return JsonCodec.read(
        new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8)),
        "old.json",
        DocV2.class,
        migrations,
        2);
  }

  @Test
  @Krav("FX_R11.14")
  void anOlderFileIsMigratedOnTheWayIn() {
    DocV2 doc = read("{ \"formatVersion\" : 1, \"title\" : \"Gammal\" }", List.of(RENAME_TITLE));
    assertEquals(new DocV2(2, "Gammal"), doc);
  }

  @Test
  @Krav("FX_R11.14")
  void aCurrentFileIsReadWithoutMigration() {
    assertEquals(
        new DocV2(2, "Ny"),
        read("{ \"formatVersion\" : 2, \"name\" : \"Ny\" }", List.of(RENAME_TITLE)));
  }

  @Test
  @Krav("FX_R11.14")
  void anOlderFileWithoutAMigrationIsRejected() {
    FormatException error =
        assertThrows(
            FormatException.class,
            () -> read("{ \"formatVersion\" : 1, \"title\" : \"Gammal\" }", List.of()));
    assertTrue(error.getMessage().contains("no migration from version 1"), error.getMessage());
  }
}
