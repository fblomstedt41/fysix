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
import net.force2dev.fysix2.format.api.FormatVersion;
import net.force2dev.fysix2.format.api.Formats;
import net.force2dev.fysix2.format.api.RecordsDef;
import net.force2dev.fysix2.format.api.SettingsDef;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * The ghost of the best lap kept with the best time (records format 2), and the setting that shows
 * it (settings format 3, W9's one version) (FX_R09.06, docs/adr/0106).
 */
class GhostFormatTest {

  private static String fixture(String resource) throws IOException {
    try (InputStream in = GhostFormatTest.class.getResourceAsStream(resource)) {
      assertNotNull(in, resource);
      return new String(in.readAllBytes(), StandardCharsets.UTF_8);
    }
  }

  private static RecordsDef records(String json) {
    return Formats.readRecords(
        new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8)), "rekord.json");
  }

  private static SettingsDef settings(String json) {
    return Formats.readSettings(
        new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8)), "inställningar.json");
  }

  private static void assertRejected(Runnable read, String expected) {
    FormatException error = assertThrows(FormatException.class, read::run);
    assertTrue(error.getMessage().contains(expected), error.getMessage());
  }

  @Test
  @Krav("FX_R09.06")
  void theBestTimeKeepsTheGhostOfItsLapAndIsWrittenAndReadBackWithIt() throws IOException {
    RecordsDef records = records(fixture("/records/v2/rekord.json"));
    assertEquals(2, FormatVersion.RECORDS);
    RecordsDef.Entry modern = records.records().get(0);
    assertEquals(
        List.of(
            new RecordsDef.Sample(0, 100, 200, 1.5),
            new RecordsDef.Sample(0.1, 101, 204, 1.5),
            new RecordsDef.Sample(0.2, 103, 210, 1.4)),
        modern.ghost());
    assertEquals(List.of(), records.records().get(1).ghost());
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    Formats.writeRecords(records, out);
    assertEquals(records, records(out.toString(StandardCharsets.UTF_8)));
  }

  @Test
  @Krav({"FX_R09.06", "FX_R11.14"})
  void aBestTimeOfVersionOneHasNoGhostAndOneThatNamesAGhostIsRefused() throws IOException {
    String v1 = fixture("/records/v1/rekord.json");
    for (RecordsDef.Entry entry : records(v1).records()) {
      assertEquals(List.of(), entry.ghost());
    }
    assertRejected(
        () -> records(v1.replace("\"seconds\" : 41.25", "\"seconds\" : 41.25, \"ghost\" : [ ]")),
        "ghost");
  }

  @Test
  @Krav({"FX_R09.06", "FX_R19.10"})
  void aGhostThatCannotBeTrustedIsRefusedSoThatTheGameCanSetTheFileAside() throws IOException {
    String v2 = fixture("/records/v2/rekord.json");
    // Back in time.
    assertRejected(
        () -> records(v2.replace("\"t\" : 0.2", "\"t\" : 0.05")), "records[0].ghost[2].t");
    assertRejected(
        () -> records(v2.replace("\"t\" : 0.0", "\"t\" : -1.0")), "records[0].ghost[0].t");
  }

  @Test
  @Krav({"FX_R09.06", "FX_R11.14"})
  void theGhostIsShownByASettingOnForAnOlderFileAndKeptInVersionThree() throws IOException {
    // W9's settings are one version, 3, with every part's fields (docs/adr/0106, addendum).
    assertEquals(3, FormatVersion.SETTINGS);
    String v2 = fixture("/data/v2/settings.json");
    assertTrue(settings(v2).ghost(), "a version 2 file shows the ghost");
    assertRejected(
        () -> settings(v2.replace("\"textScale\" : 1.0", "\"textScale\" : 1.0, \"ghost\" : false")),
        "ghost");
    String shipped =
        new String(
            java.nio.file.Files.readAllBytes(
                java.nio.file.Path.of("..", "assets", "data", "settings.json")),
            StandardCharsets.UTF_8);
    assertTrue(shipped.contains("\"formatVersion\" : 3"), "the shipped settings are of version 3");
    assertEquals(false, settings(shipped.replace("\"ghost\" : true", "\"ghost\" : false")).ghost());
  }
}
