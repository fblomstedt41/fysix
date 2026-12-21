package net.force2dev.fysix2.clientcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;
import java.util.stream.Stream;
import net.force2dev.fysix2.clientcore.api.EditorSession;
import net.force2dev.fysix2.clientcore.api.GamePane;
import net.force2dev.fysix2.clientcore.api.HudBlock;
import net.force2dev.fysix2.clientcore.api.InterfaceDrawing;
import net.force2dev.fysix2.clientcore.api.MenuScreen;
import net.force2dev.fysix2.format.api.CampaignDef;
import net.force2dev.fysix2.format.api.Formats;
import net.force2dev.fysix2.format.api.MissionDef;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * The shipped missions, their campaign and the shipped levels' descriptions in English (FX_R16.09,
 * docs/adr/0103): every word of them has an English text in the file of English names, shown when
 * English is chosen; in Swedish the files' own words are shown, and a mission of the player's own
 * shows its own words in either language.
 */
class MissionsInEnglishTest {

  private static final Path ASSETS = Path.of(System.getProperty("fysix.assets"));

  /** The file of English names, by key. */
  private static Map<String, String> english() {
    try {
      return Formats.readTexts(
              new ByteArrayInputStream(Files.readAllBytes(ASSETS.resolve("text/names/en.json"))),
              "text/names/en.json")
          .texts();
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }

  /** A file's name as a part of a key, its dashes taken out by a capital. */
  private static String camel(String file) {
    String name = file.substring(file.lastIndexOf('/') + 1).replace(".json", "");
    StringBuilder out = new StringBuilder();
    boolean up = false;
    for (int i = 0; i < name.length(); i++) {
      char c = name.charAt(i);
      out.append(c == '-' ? "" : String.valueOf(up ? Character.toUpperCase(c) : c));
      up = c == '-';
    }
    return out.toString();
  }

  /** An id as a part of a key: å, ä as a, ö as o, the words after the first with a capital. */
  private static String part(String id) {
    String[] words =
        id.replace('å', 'a').replace('ä', 'a').replace('ö', 'o').split("[^A-Za-z0-9]+", -1);
    StringBuilder out = new StringBuilder();
    for (String word : words) {
      if (!word.isEmpty()) {
        out.append(
            out.isEmpty()
                ? Character.toLowerCase(word.charAt(0))
                : Character.toUpperCase(word.charAt(0)));
        out.append(word.substring(1));
      }
    }
    return out.toString();
  }

  private static List<Path> files(String folder) {
    try (Stream<Path> files = Files.list(ASSETS.resolve(folder))) {
      return files.filter(p -> p.toString().endsWith(".json")).sorted().toList();
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }

  private static byte[] bytes(Path file) {
    try {
      return Files.readAllBytes(file);
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }

  /** Every word the shipped missions, campaigns and levels have, by its key, in Swedish. */
  private static Map<String, String> shippedWords() {
    Map<String, String> words = new LinkedHashMap<>();
    for (Path file : files("missions")) {
      MissionDef m = Formats.readMission(new ByteArrayInputStream(bytes(file)), file.toString());
      String key = "missions." + camel(file.toString());
      words.put(key + ".name", m.name());
      words.put(key + ".briefing", m.briefing());
      for (MissionDef.Text text : m.texts()) {
        assertEquals(null, words.put(key + ".texts." + part(text.id()), text.text()), text.id());
      }
      for (MissionDef.Goal goal : m.goals()) {
        assertEquals(null, words.put(key + ".goals." + part(goal.id()), goal.text()), goal.id());
      }
      words.put(key + ".summaryWon", m.summaryWon());
      words.put(key + ".summaryLost", m.summaryLost());
    }
    for (Path file : files("campaigns")) {
      CampaignDef c = Formats.readCampaign(new ByteArrayInputStream(bytes(file)), file.toString());
      String key = "campaigns." + camel(file.toString());
      words.put(key + ".name", c.name());
      words.put(key + ".description", c.description());
    }
    for (Path file : files("levels")) {
      words.put(
          "levels." + camel(file.toString()) + ".description",
          Formats.readLevel(new ByteArrayInputStream(bytes(file)), file.toString()).description());
    }
    return words;
  }

  @Test
  @Krav("FX_R16.09")
  void everyWordOfTheShippedMissionsCampaignsAndLevelsHasAnEnglishTextAndNoneIsOfNothing() {
    Map<String, String> english = english();
    Map<String, String> shipped = shippedWords();
    assertTrue(shipped.size() > 190, "words read: " + shipped.size());
    List<String> missing = new ArrayList<>();
    for (Map.Entry<String, String> word : shipped.entrySet()) {
      String there = english.get(word.getKey());
      if (word.getValue().isBlank() != (there == null || there.isBlank())) {
        missing.add(word.getKey());
      }
    }
    assertEquals(List.of(), missing, "words without an English text");
    TreeSet<String> words = new TreeSet<>(english.keySet());
    // The levels' and rule sets' names are DataNamesTest's.
    words.removeIf(key -> key.matches("(levels|rules)\\.[A-Za-z0-9]+"));
    assertEquals(new TreeSet<>(shipped.keySet()), words, "English texts of nothing shipped");
  }

  private static GameSessionTest.Game game(String language, MemoryHome home) {
    Map<String, byte[]> files = new LinkedHashMap<>(GameSessionTest.shipped());
    return new GameSessionTest.Game(
        files, LanguageTest.speaking(language), System.getLogger("test"), home);
  }

  /** Everything a menu shows, as one text. */
  private static String all(MenuScreen menu) {
    List<String> parts = new ArrayList<>();
    parts.add(menu.title());
    menu.rows().forEach(row -> parts.add(row.label() + " " + row.value()));
    parts.addAll(menu.lines());
    parts.addAll(menu.side());
    return String.join(" ", parts).replaceAll("\\s+", " ");
  }

  /** Everything the panes show: the displays' lines and what is drawn. */
  private static String all(List<GamePane> panes) {
    List<String> parts = new ArrayList<>();
    for (GamePane pane : panes) {
      for (HudBlock block : pane.hud()) {
        parts.addAll(block.lines());
      }
      pane.display().texts().stream().map(InterfaceDrawing.Text::text).forEach(parts::add);
    }
    return String.join(" ", parts).replaceAll("\\s+", " ");
  }

  /** The first words of a text, as wrapped lines keep them together. */
  private static String start(String text) {
    String[] words = text.split("\\s+");
    return String.join(" ", List.of(words).subList(0, Math.min(4, words.length)));
  }

  /** The setup in the mode Mission, its first mission chosen. */
  private static void toMissions(GameSessionTest.Game game, String language) {
    var texts = ClientFixtures.texts(language);
    game.press("Enter");
    game.select(texts.get("setup.mode"));
    for (int i = 0;
        i < 10 && !game.value(texts.get("setup.mode")).equals(texts.get("setup.mission"));
        i++) {
      game.press("Right");
    }
    assertEquals(texts.get("setup.mission"), game.value(texts.get("setup.mode")));
  }

  @Test
  @Krav("FX_R16.09")
  void inEnglishTheShippedMissionIsNamedBriefedAndPlayedInEnglishAndInSwedishAsItsFileSays() {
    Map<String, String> english = english();
    Map<String, String> swedish = shippedWords();
    for (String language : List.of("en", "sv")) {
      Map<String, String> words = "en".equals(language) ? english : swedish;
      GameSessionTest.Game game = game(language, new MemoryHome());
      toMissions(game, language);
      String setup = all(game.menu());
      String row = game.value(ClientFixtures.texts(language).get("setup.missionRow"));
      assertTrue(row.startsWith(words.get("missions.ovningen.name")), language + ": " + row);
      assertTrue(
          setup.contains(words.get("campaigns.stjarnvagen.name")),
          language + ", the campaign: " + setup);
      assertTrue(
          setup.contains(start(words.get("missions.ovningen.briefing"))),
          language + ", the briefing under the rows: " + setup);
      String other = "en".equals(language) ? "Övningen" : "Training";
      assertFalse(setup.contains(other), language + ": the other language's name in " + setup);
      // Started: the briefing's title names it, and the board types its briefing.
      game.select(ClientFixtures.texts(language).get("setup.start"));
      game.press("Enter");
      for (int f = 0;
          f < 60 * 60 && !all(game.menu()).contains(start(words.get("missions.ovningen.briefing")));
          f++) {
        game.session.frame(GameSessionTest.FRAME);
      }
      assertTrue(
          game.menu().title().contains(words.get("missions.ovningen.name")), game.menu().title());
      assertTrue(all(game.menu()).contains(start(words.get("missions.ovningen.briefing"))));
      // Played: its first goal and its first text, typed out in the display.
      game.press("Enter");
      String shown = "";
      for (int f = 0; f < 60 * 20; f++) {
        game.session.frame(GameSessionTest.FRAME);
        shown = all(game.session.panes(1280, 720));
        if (shown.contains(words.get("missions.ovningen.goals.vrid"))
            && shown.contains(start(words.get("missions.ovningen.texts.vrid")))) {
          break;
        }
      }
      assertTrue(
          shown.contains(words.get("missions.ovningen.goals.vrid")),
          language + ", the goal: " + shown);
      assertTrue(
          shown.contains(start(words.get("missions.ovningen.texts.vrid"))),
          language + ", the text: " + shown);
    }
  }

  @Test
  @Krav("FX_R16.09")
  void inEnglishTheSetupTellsAShippedLevelByItsEnglishDescription() {
    Map<String, String> english = english();
    GameSessionTest.Game game = game("en", new MemoryHome());
    game.press("Enter");
    // The duel's first level, the twin planets.
    String setup = all(game.menu());
    assertTrue(
        setup.contains(start(english.get("levels.tvillingarna.description"))),
        "the English description in " + setup);
  }

  @Test
  @Krav("FX_R16.09")
  void aMissionOfThePlayersOwnShowsItsOwnWordsInEnglish() {
    // The shipped training's file, kept as the player's own: it has no English words.
    MemoryHome home = new MemoryHome();
    home.files.put("uppdrag/ovningen.json", bytes(ASSETS.resolve("missions/ovningen.json")));
    GameSessionTest.Game game = game("en", home);
    game.select(ClientFixtures.texts("en").get("main.editor"));
    game.press("Enter");
    EditorSession editor = game.session.editor();
    List<String> files = editor.levels();
    for (int i = 0; i < files.size(); i++) {
      if (files.get(i).contains("uppdrag/ovningen.json")) {
        editor.open(i);
        editor.open(i);
      }
    }
    editor.command(EditorSession.Command.TEST_PLAY);
    String shown = "";
    for (int f = 0; f < 60 * 10; f++) {
      game.session.frame(GameSessionTest.FRAME);
      shown = all(game.session.panes(1280, 720));
      if (shown.contains("Vrid och skjut måltavlan")) {
        break;
      }
    }
    assertTrue(shown.contains("Vrid och skjut måltavlan"), "its own goal: " + shown);
    assertFalse(shown.contains(english().get("missions.ovningen.goals.vrid")), shown);
  }
}
