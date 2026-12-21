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
import java.util.Map;
import net.force2dev.fysix2.format.api.FormatException;
import net.force2dev.fysix2.format.api.FormatVersion;
import net.force2dev.fysix2.format.api.Formats;
import net.force2dev.fysix2.format.api.SettingsDef;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * Settings format 4 keeps the window's size (FX_R16.06) and each player's own gamepad buttons
 * (FX_R02.05, docs/adr/0133). A version 3 file gets the window the game always opened and the
 * gamepad's default buttons for every player, and keeps the rest of its values; a size the game
 * does not offer is refused, naming the file and the field.
 */
class WindowAndPadSettingsFormatTest {

  private static final Path SHIPPED = Path.of("..", "assets", "data", "settings.json");

  private static InputStream text(String text) {
    return new ByteArrayInputStream(text.getBytes(StandardCharsets.UTF_8));
  }

  @Test
  @Krav({"FX_R16.06", "FX_R02.05"})
  void aVersionThreeSettingsFileGetsTheOldWindowAndTheDefaultButtons() throws IOException {
    SettingsDef old;
    try (InputStream in = getClass().getResourceAsStream("/data/v3/settings.json")) {
      assertNotNull(in, "the version 3 settings fixture is missing");
      old = Formats.readSettings(in, "data/v3/settings.json");
    }
    assertEquals(FormatVersion.SETTINGS, old.formatVersion());
    assertEquals("1280x720", old.windowSize(), "the window the game always opened");
    assertEquals(List.of(Map.of(), Map.of(), Map.of(), Map.of()), old.padButtons());
    try (InputStream in = Files.newInputStream(SHIPPED)) {
      assertEquals(
          Formats.readSettings(in, "settings.json"),
          old,
          "the version 3 sample is the shipped settings of W9, which 1.0 ships unchanged");
    }
    String three =
        Files.readString(Path.of("src", "test", "resources", "data", "v3", "settings.json"));
    for (String added : List.of("\"windowSize\" : \"screen\"", "\"padButtons\" : [ ]")) {
      assertThrows(
          FormatException.class,
          () ->
              Formats.readSettings(
                  text(three.replace("\"grid\" : true", "\"grid\" : true, " + added)), "v3.json"),
          "version 3 had no such field: " + added);
    }
  }

  @Test
  @Krav({"FX_R16.06", "FX_R02.05"})
  void theWindowsSizeAndThePlayersButtonsAreKeptAndASizeTheGameLacksIsRefused() throws IOException {
    String text = Files.readString(SHIPPED);
    for (String size : SettingsDef.WINDOW_SIZES) {
      String chosen =
          text.replace("\"windowSize\" : \"1280x720\"", "\"windowSize\" : \"" + size + "\"")
              .replace(
                  "\"padButtons\" : [ { }, { }, { }, { } ]",
                  "\"padButtons\" : [ { }, { }, { \"FIRE\" : \"Y\" }, { } ]");
      SettingsDef read = Formats.readSettings(text(chosen), "s.json");
      assertEquals(size, read.windowSize());
      assertEquals(Map.of("FIRE", "Y"), read.padButtons().get(2), "player 3's own fire button");
      ByteArrayOutputStream out = new ByteArrayOutputStream();
      Formats.writeSettings(read, out);
      assertEquals(
          read, Formats.readSettings(new ByteArrayInputStream(out.toByteArray()), "s.json"));
    }
    FormatException error =
        assertThrows(
            FormatException.class,
            () ->
                Formats.readSettings(
                    text(
                        text.replace(
                            "\"windowSize\" : \"1280x720\"", "\"windowSize\" : \"800x600\"")),
                    "s.json"));
    assertTrue(
        error.getMessage().contains("s.json") && error.getMessage().contains("windowSize"),
        error.getMessage());
    FormatException three =
        assertThrows(
            FormatException.class,
            () ->
                Formats.readSettings(
                    text(
                        text.replace(
                            "\"padButtons\" : [ { }, { }, { }, { } ]",
                            "\"padButtons\" : [ { }, { }, { } ]")),
                    "s.json"));
    assertTrue(three.getMessage().contains("padButtons"), three.getMessage());
  }
}
