package net.force2dev.fysix2.clientcore.internal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import net.force2dev.fysix2.format.api.FormatException;
import net.force2dev.fysix2.format.api.Formats;
import net.force2dev.fysix2.format.api.TextsDef;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/** The interface's texts in Swedish and English, one file per language (W5). */
class TextsTest {

  private static final Path ASSETS = Path.of(System.getProperty("fysix.assets"));

  private static String shipped(String path) {
    try {
      return Files.readString(ASSETS.resolve(path));
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }

  private static Map<String, String> texts(String language) {
    return Formats.readTexts(
            new ByteArrayInputStream(
                shipped(Texts.file(language)).getBytes(StandardCharsets.UTF_8)),
            Texts.file(language))
        .texts();
  }

  /** The shipped files, with one file's content replaced; null removes it. */
  private static Function<String, byte[]> with(String path, String content) {
    Map<String, String> replaced = new LinkedHashMap<>();
    replaced.put(path, content);
    return p ->
        replaced.containsKey(p)
            ? (replaced.get(p) == null ? null : replaced.get(p).getBytes(StandardCharsets.UTF_8))
            : shipped(p).getBytes(StandardCharsets.UTF_8);
  }

  private static String refused(Function<String, byte[]> read) {
    return assertThrows(FormatException.class, () -> Texts.read(read)).getMessage();
  }

  @Test
  @Krav("FX_R16.09")
  void bothLanguagesHaveTheSameKeysAndTheSamePlaceholdersForEachKey() {
    Map<String, Texts> all = Texts.read(p -> shipped(p).getBytes(StandardCharsets.UTF_8));
    assertEquals(List.of("sv", "en"), List.copyOf(all.keySet()));
    Map<String, String> sv = texts("sv");
    Map<String, String> en = texts("en");
    assertEquals(sv.keySet(), en.keySet());
    for (String key : sv.keySet()) {
      assertEquals(
          TextsDef.placeholders(sv.get(key)), TextsDef.placeholders(en.get(key)), "texts." + key);
    }
    assertEquals("Spela", all.get("sv").get("main.play"));
    assertEquals("Play", all.get("en").get("main.play"));
  }

  @Test
  @Krav("FX_R16.09")
  void aFileThatLacksAKeyOfTheOtherIsRefusedNamingTheFileAndTheKey() {
    String sv = shipped("text/sv.json");
    String en = shipped("text/en.json");
    String gate = "    \"hud.gate\" : \"Gate {0} of {1}   Time {2} s\",\n";
    assertTrue(en.contains(gate));
    assertEquals(
        "text/en.json: texts.hud.gate: missing; text/sv.json has it",
        refused(with("text/en.json", en.replace(gate, ""))));
    String svGate = "    \"hud.gate\" : \"Port {0} av {1}   Tid {2} s\",\n";
    assertTrue(sv.contains(svGate));
    assertEquals(
        "text/sv.json: texts.hud.gate: missing; text/en.json has it",
        refused(with("text/sv.json", sv.replace(svGate, ""))));
    assertEquals(
        "text/en.json: the file is missing", refused(with("text/en.json", null)), "or the file");
  }

  @Test
  @Krav("FX_R16.09")
  void aTextWithOtherPlaceholdersThanTheOtherLanguagesIsRefusedNamingTheFileAndTheKey() {
    String en = shipped("text/en.json");
    String gate = "\"Gate {0} of {1}   Time {2} s\"";
    assertEquals(
        "text/en.json: texts.hud.gate: placeholders {0} to {1}, but text/sv.json has"
            + " placeholders {0} to {2}",
        refused(with("text/en.json", en.replace(gate, "\"Gate {0} of {1}\""))));
    assertEquals(
        "text/en.json: texts.main.play: placeholder {0}, but text/sv.json has no placeholder",
        refused(with("text/en.json", en.replace("\"Play\"", "\"Play {0}\""))));
    assertEquals(
        "text/en.json: texts.hud.gate: placeholder {1} is missing; they are numbered from {0}"
            + " without a gap",
        refused(with("text/en.json", en.replace(gate, "\"Gate {0} of {2}   Time {2} s\""))),
        "a skipped number is refused in the file itself");
  }

  @Test
  @Krav("FX_R16.09")
  void anUnknownKeyOrAValueTooManyIsAnErrorAndNotASilentFallback() {
    Texts sv = Texts.read(p -> shipped(p).getBytes(StandardCharsets.UTF_8)).get("sv");
    IllegalArgumentException unknown =
        assertThrows(IllegalArgumentException.class, () -> sv.get("main.plya"));
    assertEquals("no text 'main.plya' in text/sv.json", unknown.getMessage());
    IllegalArgumentException tooMany =
        assertThrows(IllegalArgumentException.class, () -> sv.format("main.play", 1));
    assertEquals(
        "the text 'main.play' in text/sv.json takes 0 values, not 1", tooMany.getMessage());
    assertThrows(IllegalArgumentException.class, () -> sv.get("hud.gate"), "and too few");
  }

  @Test
  @Krav("FX_R16.09")
  void placeholdersAreFilledByNumberAndEverythingElseStandsAsWritten() {
    String file =
        "{ \"formatVersion\" : 1, \"texts\" : { \"a.b\" : \"It's {1}'s turn, not {0}'s; {1}!\" } }";
    Function<String, byte[]> read = p -> file.getBytes(StandardCharsets.UTF_8);
    Texts texts = Texts.read(read).get("en");
    assertEquals("It's Anna's turn, not Bo's; Anna!", texts.format("a.b", "Bo", "Anna"));
    assertEquals("1.50", Texts.number(1.5, 2));
    assertEquals("-3", Texts.number(-3.2, 0));
  }

  @Test
  @Krav("FX_R16.09")
  void theGamesOwnWordsForBrokenTextFilesAreTheSwedishFilesWords() {
    Map<String, String> sv = texts("sv");
    for (Map.Entry<String, String> entry : Texts.BUILT_IN.entrySet()) {
      assertEquals(sv.get(entry.getKey()), entry.getValue(), "texts." + entry.getKey());
    }
  }
}
