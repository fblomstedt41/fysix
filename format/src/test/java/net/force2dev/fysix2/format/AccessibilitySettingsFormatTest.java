package net.force2dev.fysix2.format;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.RecordComponent;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.force2dev.fysix2.format.api.FormatException;
import net.force2dev.fysix2.format.api.FormatVersion;
import net.force2dev.fysix2.format.api.Formats;
import net.force2dev.fysix2.format.api.SettingsDef;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * Settings format 3 keeps the colours for the player's colour vision and fewer flashes (FX_R16.10,
 * docs/adr/0100), and whether thrust and the ability are held or toggled (docs/adr/0103). A version
 * 2 file gets style B's own colours, every flash and both held, and keeps its own values; a colour
 * vision the game does not have is refused, naming the file and the field.
 */
class AccessibilitySettingsFormatTest {

  private static final Path SHIPPED = Path.of("..", "assets", "data", "settings.json");

  private static InputStream text(String text) {
    return new ByteArrayInputStream(text.getBytes(StandardCharsets.UTF_8));
  }

  /**
   * The settings without the side thrusters' keys, which W9b added to the shipped file and which an
   * older player's file gets from the client, not from the format (docs/adr/0112).
   */
  private static SettingsDef withoutKeysOfW9b(SettingsDef settings) throws IOException {
    List<SettingsDef.PlayerControlsDef> players = new ArrayList<>();
    for (SettingsDef.PlayerControlsDef p : settings.players()) {
      Map<String, String> keys = new LinkedHashMap<>(p.keys());
      keys.remove("SIDE_LEFT");
      keys.remove("SIDE_RIGHT");
      players.add(new SettingsDef.PlayerControlsDef(p.device(), p.steering(), keys));
    }
    RecordComponent[] parts = SettingsDef.class.getRecordComponents();
    Object[] values = new Object[parts.length];
    Class<?>[] types = new Class<?>[parts.length];
    try {
      for (int i = 0; i < parts.length; i++) {
        types[i] = parts[i].getType();
        values[i] =
            parts[i].getName().equals("players")
                ? players
                : parts[i].getAccessor().invoke(settings);
      }
      return SettingsDef.class.getDeclaredConstructor(types).newInstance(values);
    } catch (ReflectiveOperationException e) {
      throw new IOException(e);
    }
  }

  @Test
  void aVersionTwoSettingsFileGetsStyleBsOwnColoursAndEveryFlash() throws IOException {
    SettingsDef old;
    try (InputStream in = getClass().getResourceAsStream("/data/v2/settings.json")) {
      assertNotNull(in, "the version 2 settings fixture is missing");
      old = Formats.readSettings(in, "data/v2/settings.json");
    }
    // Version 4 adds the ghost of the best lap, shown in an older file (docs/adr/0106).
    assertTrue(old.ghost());
    assertEquals(FormatVersion.SETTINGS, old.formatVersion());
    assertEquals("normal", old.colourVision());
    assertFalse(old.fewerFlashes());
    assertFalse(old.toggleThrust(), "thrust held, as before");
    assertFalse(old.toggleAbility(), "the ability held, as before");
    assertTrue(old.grid(), "the background grid is shown (docs/adr/0105)");
    SettingsDef shipped;
    try (InputStream in = Files.newInputStream(SHIPPED)) {
      shipped = Formats.readSettings(in, "settings.json");
    }
    assertEquals(
        withoutKeysOfW9b(shipped),
        old,
        "the version 2 sample is the shipped settings of W8, without the keys W9b added");
    String two =
        Files.readString(Path.of("src", "test", "resources", "data", "v2", "settings.json"));
    assertThrows(
        FormatException.class,
        () ->
            Formats.readSettings(
                text(
                    two.replace(
                        "\"textScale\" : 1.0", "\"textScale\" : 1.0, \"fewerFlashes\" : true")),
                "v2.json"),
        "version 2 had no such field");
    assertThrows(
        FormatException.class,
        () ->
            Formats.readSettings(
                text(
                    two.replace(
                        "\"textScale\" : 1.0", "\"textScale\" : 1.0, \"toggleThrust\" : true")),
                "v2.json"),
        "nor this one");
    assertThrows(
        FormatException.class,
        () ->
            Formats.readSettings(
                text(two.replace("\"textScale\" : 1.0", "\"textScale\" : 1.0, \"grid\" : false")),
                "v2.json"),
        "version 2 had no grid");
  }

  @Test
  void holdingOrTogglingThrustAndTheAbilityIsKept() throws IOException {
    String text = Files.readString(SHIPPED);
    SettingsDef read =
        Formats.readSettings(
            text(
                text.replace("\"toggleThrust\" : false", "\"toggleThrust\" : true")
                    .replace("\"toggleAbility\" : false", "\"toggleAbility\" : true")),
            "s.json");
    assertTrue(read.toggleThrust());
    assertTrue(read.toggleAbility());
    java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
    Formats.writeSettings(read, out);
    assertEquals(read, Formats.readSettings(new ByteArrayInputStream(out.toByteArray()), "s.json"));
  }

  @Test
  @Krav("FX_R19.05")
  void aColourVisionTheGameDoesNotHaveIsRefusedNamingTheFileAndTheField() throws IOException {
    String text = Files.readString(SHIPPED);
    for (String vision : SettingsDef.COLOUR_VISIONS) {
      SettingsDef read =
          Formats.readSettings(
              text(
                  text.replace(
                      "\"colourVision\" : \"normal\"", "\"colourVision\" : \"" + vision + "\"")),
              "s.json");
      assertEquals(vision, read.colourVision());
    }
    FormatException error =
        assertThrows(
            FormatException.class,
            () ->
                Formats.readSettings(
                    text(
                        text.replace(
                            "\"colourVision\" : \"normal\"", "\"colourVision\" : \"grön\"")),
                    "s.json"));
    assertTrue(
        error.getMessage().contains("s.json") && error.getMessage().contains("colourVision"),
        error.getMessage());
    SettingsDef calm =
        Formats.readSettings(
            text(text.replace("\"fewerFlashes\" : false", "\"fewerFlashes\" : true")), "s.json");
    assertTrue(calm.fewerFlashes());
  }
}
