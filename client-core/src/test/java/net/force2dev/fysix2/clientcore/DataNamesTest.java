package net.force2dev.fysix2.clientcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import net.force2dev.fysix2.format.api.Formats;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * The shipped levels and rule sets have English names, shown when English is chosen (FX_R16.09,
 * docs/adr/0103); in Swedish they are named as their files name them, and a level of the player's
 * own keeps its name in either language.
 */
class DataNamesTest {

  private static final Path ASSETS = Path.of(System.getProperty("fysix.assets"));

  /** A file's name as a part of a key, its dashes taken out by a capital. */
  private static String camel(String name) {
    StringBuilder out = new StringBuilder();
    boolean up = false;
    for (int i = 0; i < name.length(); i++) {
      char c = name.charAt(i);
      out.append(c == '-' ? "" : String.valueOf(up ? Character.toUpperCase(c) : c));
      up = c == '-';
    }
    return out.toString();
  }

  /** The keys of the shipped levels' and rule sets' names, with the names their files give. */
  private static Map<String, String> shippedNames() {
    Map<String, String> names = new java.util.TreeMap<>();
    try (Stream<Path> levels = Files.list(ASSETS.resolve("levels"));
        Stream<Path> rules = Files.list(ASSETS.resolve("data/rules"))) {
      for (Path level : levels.filter(p -> p.toString().endsWith(".json")).toList()) {
        String file = level.getFileName().toString();
        names.put(
            "levels." + camel(file.substring(0, file.length() - 5)),
            Formats.readLevel(new ByteArrayInputStream(Files.readAllBytes(level)), file).name());
      }
      for (Path set : rules.filter(p -> p.toString().endsWith(".json")).toList()) {
        var read = Formats.readRules(new ByteArrayInputStream(Files.readAllBytes(set)), "r");
        names.put("rules." + camel(read.id()), read.name());
      }
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
    return names;
  }

  @Test
  @Krav("FX_R16.09")
  void everyShippedLevelAndRuleSetHasAnEnglishNameAndEveryEnglishNameIsOfOne() throws IOException {
    Map<String, String> english =
        Formats.readTexts(
                new ByteArrayInputStream(Files.readAllBytes(ASSETS.resolve("text/names/en.json"))),
                "text/names/en.json")
            .texts();
    Map<String, String> shipped = shippedNames();
    assertTrue(shipped.size() > 30, "levels and rule sets read: " + shipped.size());
    for (Map.Entry<String, String> name : shipped.entrySet()) {
      assertTrue(english.containsKey(name.getKey()), "no English name for " + name.getValue());
      assertTrue(!english.get(name.getKey()).isBlank(), name.getValue());
    }
    // The missions', campaigns' and levels' other words are MissionsInEnglishTest's.
    java.util.Set<String> names = new java.util.TreeSet<>(english.keySet());
    names.removeIf(key -> !key.matches("(levels|rules)\\.[A-Za-z0-9]+"));
    assertEquals(shipped.keySet(), names, "names of nothing shipped");
    // In Swedish the files' own names are shown: there is no file of Swedish names.
    assertTrue(Files.notExists(ASSETS.resolve("text/names/sv.json")));
  }

  @Test
  @Krav("FX_R16.09")
  void theSetupNamesTheLevelAndTheRulesInTheLanguageChosenAndChangesAtOnce() {
    GameSessionTest.Game game = new GameSessionTest.Game();
    game.press("Enter");
    assertEquals("Tvillingarna", game.value("Bana"));
    assertEquals("Modern", game.value("Regler"));
    game.select("Regler");
    game.press("Right");
    assertEquals("Klassisk", game.value("Regler"));
    game.press("Escape");
    game.select("Inställningar");
    game.press("Enter");
    game.select("Språk");
    game.press("Right");
    game.press("Escape");
    game.press("Enter");
    assertEquals("Duel", game.menu().title());
    assertEquals("The Twins", game.value("Level"));
    assertEquals("Classic", game.value("Rules"));
    game.select("Level");
    game.press("Right");
    String next = game.value("Level");
    assertTrue(
        List.of("The Bastions", "The Cave", "The Mine", "The Moon Ring", "The Flight Lab")
            .contains(next),
        next);
  }

  @Test
  @Krav("FX_R16.09")
  void aLevelOfThePlayersOwnNamedLikeAShippedOneKeepsItsOwnNameInEnglish() throws IOException {
    MemoryHome home = new MemoryHome();
    home.files.put("banor/egen.json", GameSessionTest.ownLevel("Grottan"));
    GameSessionTest.Game game =
        new GameSessionTest.Game(
            Map.of(), LanguageTest.speaking("en"), System.getLogger("test"), home);
    game.press("Enter");
    game.select("Level");
    List<String> seen = new java.util.ArrayList<>();
    for (int i = 0; i < 12; i++) {
      seen.add(game.value("Level"));
      game.press("Right");
    }
    assertTrue(seen.contains("The Cave"), "the shipped one in English: " + seen);
    assertTrue(seen.contains("Grottan (yours)"), "the player's own keeps its name: " + seen);
  }

  @Test
  @Krav("FX_R16.09")
  void everyShippedLevelHasANameOfItsOwnSoThatItsFileIsFoundByIt() {
    List<String> names = new java.util.ArrayList<>(shippedNames().values());
    assertEquals(names.size(), new java.util.HashSet<>(names).size(), names.toString());
  }
}
