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
import net.force2dev.fysix2.format.api.FormatException;
import net.force2dev.fysix2.format.api.Formats;
import net.force2dev.fysix2.format.api.RecordsDef;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/** The file of the player's best times. */
class RecordsFormatTest {

  private static String sample() throws IOException {
    try (InputStream in = RecordsFormatTest.class.getResourceAsStream("/records/v1/rekord.json")) {
      assertNotNull(in);
      return new String(in.readAllBytes(), StandardCharsets.UTF_8);
    }
  }

  private static RecordsDef read(String json) {
    return Formats.readRecords(
        new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8)), "rekord.json");
  }

  private static void assertRejected(String json, String expected) {
    FormatException error = assertThrows(FormatException.class, () -> read(json));
    assertTrue(error.getMessage().startsWith("rekord.json: "), error.getMessage());
    assertTrue(error.getMessage().contains(expected), error.getMessage());
  }

  @Test
  @Krav({"FX_R13.04", "FX_R09.05"})
  void aBestTimeIsKeptPerLevelModeAndRuleSetWithTheMarkOfChangedRules() throws IOException {
    RecordsDef records = read(sample());
    assertEquals(
        List.of(
            new RecordsDef.Entry("levels/runt-planeten.json", "race", "modern", false, 41.25),
            new RecordsDef.Entry("levels/runt-planeten.json", "race", "klassisk", true, 58.5)),
        records.records());
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    Formats.writeRecords(records, out);
    assertEquals(records, read(out.toString(StandardCharsets.UTF_8)), "written and read back");
  }

  @Test
  @Krav("FX_R19.10")
  void aRecordsFileThatCannotBeTrustedIsRejectedSoThatTheGameCanSetItAside() throws IOException {
    assertRejected(sample().replace("41.25", "-3"), "records[0].seconds");
    assertRejected(sample().replace("58.5", "0"), "records[1].seconds");
    assertRejected(
        sample().replace("\"level\" : \"levels/runt-planeten.json\"", "\"level\" : null"),
        "records[0]");
    assertRejected(sample().replace("\"mode\" : \"race\",", ""), "mode");
    assertRejected(sample().replace("\"formatVersion\" : 1", "\"formatVersion\" : 3"), "version 3");
    assertRejected("{ \"formatVersion\" : 1 }", "records");
    assertRejected("{ \"formatVersion\" : 1, \"records\" : null }", "records: must be a list");
    assertRejected("{ \"formatVersion\" : 1, \"records\" : [ {", "not valid JSON");
  }
}
