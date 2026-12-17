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
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;
import net.force2dev.fysix2.format.api.FormatException;
import net.force2dev.fysix2.format.api.FormatVersion;
import net.force2dev.fysix2.format.api.Formats;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/** How thick a level's star dust lies, a field of level format 9 (FX_R14.08, docs/adr/0105). */
class DustFormatTest {

  private static String fixture(String resource) throws IOException {
    try (InputStream in = DustFormatTest.class.getResourceAsStream(resource)) {
      assertNotNull(in, "the fixture " + resource + " is missing");
      return new String(in.readAllBytes(), StandardCharsets.UTF_8);
    }
  }

  private static LevelDef level(String json) {
    return Formats.readLevel(
        new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8)), "test.json");
  }

  /** The version 9 sample with another density of dust. */
  private static String withDust(String v9, String dust) {
    return v9.replace("\"dust\" : 30", "\"dust\" : " + dust);
  }

  @Test
  @Krav("FX_R14.08")
  void aLevelGivesItsDustAndIsWrittenAndReadBackWithIt() throws IOException {
    String v9 = fixture("/levels/v9/minimal.json");
    assertEquals(LevelDef.DUST_DEFAULT, level(v9).dust(), "the sample has the standard dust");
    assertEquals(12.0, level(withDust(v9, "12")).dust());
    LevelDef none = level(withDust(v9, "0"));
    assertEquals(0.0, none.dust(), "a level may have no dust");
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    Formats.writeLevel(level(withDust(v9, "75.5")), out);
    String written = out.toString(StandardCharsets.UTF_8);
    assertTrue(written.contains("\"dust\""), written);
    assertEquals(75.5, level(written).dust());
  }

  @Test
  @Krav({"FX_R14.08", "FX_R11.14"})
  void aLevelOfVersionEightGetsTheStandardDustAndOneThatNamesDustIsRefused() throws IOException {
    for (String sample : List.of("minimal.json", "everything.json")) {
      LevelDef old = level(fixture("/levels/v8/" + sample));
      assertEquals(LevelDef.DUST_DEFAULT, old.dust(), sample);
      assertEquals(FormatVersion.LEVEL, old.formatVersion(), sample);
    }
    String v8 = fixture("/levels/v8/minimal.json");
    String named = v8.replace("\"name\" :", "\"dust\" : 10, \"name\" :");
    FormatException error = assertThrows(FormatException.class, () -> level(named));
    assertTrue(error.getMessage().contains("dust"), error.getMessage());
    assertTrue(error.getMessage().contains("version 8"), error.getMessage());
  }

  @Test
  @Krav({"FX_R14.08", "FX_R19.05"})
  void dustBelowNoneOrThickerThanTheMostIsRefusedAndNamed() throws IOException {
    String v9 = fixture("/levels/v9/minimal.json");
    for (String wrong : List.of("-1", "501")) {
      FormatException error = assertThrows(FormatException.class, () -> level(withDust(v9, wrong)));
      assertTrue(error.getMessage().contains("dust"), error.getMessage());
    }
    assertEquals(LevelDef.MOST_DUST, level(withDust(v9, "500")).dust());
  }

  @Test
  @Krav("FX_R14.08")
  void everyShippedLevelOfVersionNineOrLaterGivesItsDust() throws IOException {
    int named = 0;
    try (Stream<Path> files = Files.list(Path.of("..", "assets", "levels"))) {
      for (Path file : files.filter(f -> f.toString().endsWith(".json")).toList()) {
        String json = Files.readString(file);
        // Version 9, or 10, which W9b moved the levels the editor saves to (docs/adr/0115).
        if (json.matches("(?s).*\"formatVersion\"\\s*:\\s*(9|10)\\b.*")) {
          assertTrue(json.contains("\"dust\""), file + " names its dust");
          named++;
        }
      }
    }
    assertTrue(named >= 17, "the seventeen levels of version 9 or 10: " + named);
  }
}
