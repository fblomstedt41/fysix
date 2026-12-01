package net.force2dev.fysix2.format;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import net.force2dev.fysix2.format.api.FormatException;
import net.force2dev.fysix2.format.api.Formats;
import net.force2dev.fysix2.format.api.TextsDef;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/** The file of the interface's texts in one language. */
class TextsFormatTest {

  private static TextsDef read(String json) {
    return Formats.readTexts(
        new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8)), "text/en.json");
  }

  private static String file(String texts) {
    return "{ \"formatVersion\" : 1, \"texts\" : { " + texts + " } }";
  }

  private static void assertRejected(String texts, String expected) {
    FormatException error = assertThrows(FormatException.class, () -> read(file(texts)));
    assertTrue(error.getMessage().startsWith("text/en.json: "), error.getMessage());
    assertTrue(error.getMessage().contains(expected), error.getMessage());
  }

  @Test
  @Krav("FX_R16.09")
  void textsAreReadByKeyInTheirOrderWithPlaceholdersAndApostrophesAsWritten() {
    TextsDef texts =
        read(
            file(
                "\"menu.quit\" : \"Quit\", \"hud.gate\" : \"Gate {0} of {1}\","
                    + " \"notice.records\" : \"Your best times couldn't be read: {0}\""));
    assertEquals(
        List.of("menu.quit", "hud.gate", "notice.records"), List.copyOf(texts.texts().keySet()));
    assertEquals("Your best times couldn't be read: {0}", texts.texts().get("notice.records"));
    assertEquals(0, TextsDef.placeholders(texts.texts().get("menu.quit")));
    assertEquals(2, TextsDef.placeholders(texts.texts().get("hud.gate")));
    assertEquals(2, TextsDef.placeholders("{1} before {0}"), "in any order");
    assertEquals(1, TextsDef.placeholders("{0} and {0} again"), "and more than once");
  }

  @Test
  @Krav("FX_R16.09")
  void aTextWithABraceThatIsNoPlaceholderOrASkippedNumberIsRefusedNamingItsKey() {
    assertRejected(
        "\"hud.gate\" : \"Gate {0} of {2}\"", "texts.hud.gate: placeholder {1} is missing");
    assertRejected("\"hud.gate\" : \"Gate {1}\"", "texts.hud.gate: placeholder {0} is missing");
    assertRejected(
        "\"hud.gate\" : \"Gate {0\"", "texts.hud.gate: a '{' that starts no placeholder");
    assertRejected(
        "\"hud.gate\" : \"Gate {x}\"", "texts.hud.gate: a '{' that starts no placeholder");
    assertRejected(
        "\"hud.gate\" : \"Gate 0}\"", "texts.hud.gate: a '}' that closes no placeholder");
    assertRejected("\"hud.gate\" : \"Gate {99999999999}\"", "texts.hud.gate: placeholder");
  }

  @Test
  @Krav("FX_R16.09")
  void aFileThatCannotBeTrustedIsRefusedNamingTheFileAndTheKey() {
    assertRejected("\"hud.gate\" : null", "texts.hud.gate: the text is missing");
    assertRejected("\"Hud gate\" : \"Gate\"", "texts.Hud gate: a key is a dotted name");
    assertRejected("\"hud.gate\" : [ \"Gate\" ]", "texts.hud.gate: the value is of the wrong kind");
    assertRejected(
        "\"menu.quit\" : \"Quit\", \"menu.quit\" : \"Leave\"",
        "the field 'menu.quit' is given twice, on line 1");
    // In any file the game reads, with the line where it stands a second time.
    FormatException twice =
        assertThrows(
            FormatException.class,
            () ->
                Formats.readSettings(
                    new ByteArrayInputStream(
                        "{\n \"formatVersion\" : 2,\n \"formatVersion\" : 2\n}"
                            .getBytes(StandardCharsets.UTF_8)),
                    "settings.json"));
    assertEquals(
        "settings.json: the field 'formatVersion' is given twice, on line 3", twice.getMessage());
    FormatException newer =
        assertThrows(
            FormatException.class, () -> read("{ \"formatVersion\" : 2, \"texts\" : { } }"));
    assertTrue(newer.getMessage().contains("version 2"), newer.getMessage());
    FormatException none =
        assertThrows(FormatException.class, () -> read("{ \"formatVersion\" : 1 }"));
    assertTrue(none.getMessage().contains("texts"), none.getMessage());
  }
}
