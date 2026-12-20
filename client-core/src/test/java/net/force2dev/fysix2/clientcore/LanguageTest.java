package net.force2dev.fysix2.clientcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import net.force2dev.fysix2.clientcore.api.LabSession;
import net.force2dev.fysix2.clientcore.api.MenuRow;
import net.force2dev.fysix2.format.api.SettingsDef;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/** The interface in Swedish and in English, chosen in the settings (W5). */
class LanguageTest {

  private static final double FRAME = 1.0 / 60;

  /** The shipped settings, but for the language. */
  static SettingsDef speaking(String language) {
    return speaking(language, InputMapperTest.shipped().textScale());
  }

  /** The shipped settings in a language, at a text size. */
  static SettingsDef speaking(String language, double textScale) {
    SettingsDef s = InputMapperTest.shipped();
    return new SettingsDef(
        s.formatVersion(),
        s.players(),
        s.volumeAll(),
        s.volumeEffects(),
        s.volumeMusic(),
        s.volumeInterface(),
        s.fullscreen(),
        s.vsync(),
        s.distortion(),
        s.shake(),
        s.flashes(),
        s.particles(),
        s.predictedPath(),
        s.autoZoom(),
        s.zoom(),
        s.splitScreen(),
        language,
        textScale,
        s.colourVision(),
        s.fewerFlashes());
  }

  private static List<String> labels(GameSessionTest.Game game) {
    return game.menu().rows().stream().map(MenuRow::label).toList();
  }

  private static GameSessionTest.Game english() {
    return new GameSessionTest.Game(Map.of(), speaking("en"), System.getLogger("test"));
  }

  @Test
  @Krav("FX_R16.09")
  void switchingToEnglishInTheSettingsChangesTheMenusAtOnceAndTheChoiceSurvivesARestart() {
    MemoryHome home = new MemoryHome();
    GameSessionTest.Game game =
        new GameSessionTest.Game(Map.of(), null, System.getLogger("test"), home);
    assertEquals(
        List.of(
            "Spela",
            "Turnering",
            "Flyglabb",
            "Editor",
            "Inställningar",
            "Profiler",
            "Eftertexter",
            "Avsluta"),
        labels(game));
    game.select("Inställningar");
    game.press("Enter");
    game.select("Språk");
    assertEquals("svenska", game.value("Språk"));
    game.press("Right");
    // At once: the menu the player stands in speaks English.
    assertEquals("Settings", game.menu().title());
    assertEquals("Language", game.selected(), "the same row is still chosen");
    assertEquals("English", game.value("Language"));
    assertEquals("Master volume", labels(game).get(0));
    assertEquals("80%", game.value("Master volume"));
    assertEquals(
        "Up/Down: choose  ·  Left/Right: change  ·  Enter: select  ·  Esc: back",
        game.menu().help());
    game.press("Escape");
    assertEquals(
        List.of(
            "Play",
            "Tournament",
            "Flight lab",
            "Editor",
            "Settings",
            "Profiles",
            "Credits",
            "Quit"),
        labels(game));
    assertEquals("en", game.saved.get(game.saved.size() - 1).language(), "saved on the way out");

    // The game is started again: it speaks English from the first menu.
    GameSessionTest.Game next =
        new GameSessionTest.Game(Map.of(), null, System.getLogger("test"), home);
    assertEquals("en", next.session.settings().language());
    assertEquals(
        List.of(
            "Play",
            "Tournament",
            "Flight lab",
            "Editor",
            "Settings",
            "Profiles",
            "Credits",
            "Quit"),
        labels(next));
    // And back: Enter on the row changes it too.
    next.select("Settings");
    next.press("Enter");
    next.select("Language");
    next.press("Enter");
    assertEquals("Inställningar", next.menu().title());
    assertEquals("svenska", next.value("Språk"));
  }

  @Test
  @Krav("FX_R16.09")
  void theMainMenuTheSetupTheMatchAndTheResultsSpeakEnglish() {
    GameSessionTest.Game game = english();
    assertEquals("Fysix 2", game.menu().title());
    assertEquals("Editor", game.menu().rows().get(3).label());
    assertEquals("Up/Down: choose  ·  Enter: select", game.menu().help());
    game.press("Enter");
    assertEquals("Duel", game.menu().title());
    assertEquals(
        List.of("Mode", "Level", "Rules", "Series", "Player 1", "lives", "ship and loadout"),
        labels(game).subList(0, 7));
    assertEquals("Duel", game.value("Mode"));
    assertEquals("one match", game.value("Series"));
    assertEquals("human", game.value("Player 1"));
    assertEquals("fighter, afterburner", game.menu().rows().get(6).value());
    assertEquals("none", game.value("Player 3"));
    assertEquals("Start", labels(game).get(labels(game).size() - 1));
    // Player 2 a bot, player 1 with one life, as in the Swedish duel of GameSessionTest.
    game.selectNth("Player 2", 1);
    game.press("Right");
    assertEquals("bot Bruno, easy", game.value("Player 2"));
    game.selectNth("lives", 1);
    game.press("Left");
    game.press("Left");
    game.select("Series");
    game.press("Right");
    assertEquals("first to 2", game.value("Series"));
    game.select("Start");
    game.press("Enter");

    // The heads-up display.
    game.session.frame(FRAME);
    List<String> hud = new java.util.ArrayList<>();
    for (var pane : game.session.panes(1280, 720)) {
      for (var block : pane.hud()) {
        hud.addAll(block.lines());
      }
    }
    assertTrue(hud.contains("Player 1"), hud.toString());
    assertTrue(hud.contains("Bruno (bot)"), hud.toString());
    assertTrue(hud.stream().anyMatch(l -> l.matches("Hull \\d+   Shield \\d+")), hud.toString());
    assertTrue(hud.stream().anyMatch(l -> l.matches("Energy \\d+   Fuel \\d+")), hud.toString());
    assertTrue(
        hud.stream().anyMatch(l -> l.matches("Speed \\d+   Cannon \\(energy\\)")), hud.toString());
    assertTrue(hud.contains("Lives 1   Last ship wins"), hud.toString());

    game.press("Escape");
    assertEquals("Paused", game.menu().title());
    assertEquals(List.of("Resume", "Quit match"), labels(game));
    game.press("Escape");

    // The results.
    game.playUntilResults(300);
    assertEquals("Bruno (bot) wins", game.menu().title());
    assertEquals(List.of("Next match", "Main menu"), labels(game));
    List<String> lines = game.menu().lines();
    // The heading: a blank cell over the names, then the columns' names (docs/adr/0128).
    assertEquals(
        List.of("", "shots", "hits"),
        java.util.Arrays.stream(lines.get(0).split("\t")).map(String::strip).toList().subList(0, 3),
        lines.toString());
    assertTrue(lines.get(1).startsWith("Player 1\t"), lines.toString());
    assertTrue(lines.get(2).startsWith("Bruno (bot)\t"), lines.toString());
    assertTrue(
        lines.get(4).startsWith("Series, first to 2:  player 1: 0  player 2: 1"), lines.get(4));
    // The rows stand in columns under the headings as the game draws them (docs/adr/0128).
    ResultsTableTest.assertColumns(game.menu(), "Player 1");
    ResultsTableTest.assertColumns(game.menu(), "Bruno (bot)");
    game.press("Enter");
    game.playUntilResults(300);
    assertEquals("Bruno (bot) wins the series", game.menu().title());
  }

  @Test
  @Krav("FX_R16.09")
  void theRaceSpeaksEnglishGateByGateAndInItsResults() {
    MemoryHome home = new MemoryHome();
    String saved =
        "{ \"formatVersion\": 1, \"records\": [ { \"level\": \"levels/runt-planeten.json\","
            + " \"mode\": \"race\", \"rules\": \"modern\", \"changedRules\": true,"
            + " \"seconds\": 999.5 } ] }";
    home.files.put("rekord.json", saved.getBytes(StandardCharsets.UTF_8));
    GameSessionTest.Game game =
        new GameSessionTest.Game(Map.of(), speaking("en"), System.getLogger("test"), home);
    game.press("Enter");
    game.select("Mode");
    game.press("Right");
    assertEquals("Race", game.value("Mode"));
    game.selectNth("Player 2", 1);
    game.press("Right");
    game.press("Right");
    game.selectNth("Player 1", 1);
    game.press("Right");
    game.press("Right");
    assertEquals("needs one player", game.value("Start"), "nobody to race");
    game.press("Right");
    game.press("Right");
    assertEquals("bot Ada", game.value("Player 1"));
    game.select("Start");
    game.press("Enter");
    game.session.frame(FRAME);
    List<String> hud = game.session.panes(1280, 720).get(0).hud().get(0).lines();
    assertTrue(hud.stream().anyMatch(l -> l.startsWith("Gate 1 of 5   Time ")), hud.toString());
    game.playUntilResults(240);
    assertTrue(game.menu().title().startsWith("Ada (bot) wins the race in "), game.menu().title());
    assertEquals(
        "Best time on this level (Modern): 999.5 s  (modified rules)", game.menu().lines().get(0));
  }

  @Test
  @Krav("FX_R16.09")
  void anUnknownLanguageInTheSettingsGivesSwedishAndIsLogged() {
    ClientFixtures.Kept log = new ClientFixtures.Kept();
    GameSessionTest.Game game = new GameSessionTest.Game(Map.of(), speaking("fi"), log);
    assertEquals(
        List.of(
            "Spela",
            "Turnering",
            "Flyglabb",
            "Editor",
            "Inställningar",
            "Profiler",
            "Eftertexter",
            "Avsluta"),
        labels(game));
    assertEquals("sv", game.session.settings().language());
    assertEquals(
        1,
        log.count("WARNING inställningarna nämner språket 'fi', som spelet inte har"),
        log.lines.toString());
  }

  @Test
  @Krav({"FX_R16.09", "FX_R07.10"})
  void aBrokenTextFileOpensTheGameOnItsFailureScreenNamingTheFileAndTheKey() {
    String en = new String(ClientFixtures.asset("text/en.json"), StandardCharsets.UTF_8);
    String broken = en.replace("    \"hud.out\" : \"Out\",\n", "");
    assertFalse(broken.equals(en));
    GameSessionTest.Game game =
        new GameSessionTest.Game(
            Map.of("text/en.json", broken.getBytes(StandardCharsets.UTF_8)),
            speaking("en"),
            System.getLogger("test"));
    assertEquals("Spelet kan inte startas", game.menu().title(), "the game's own words");
    assertEquals(
        List.of("text/en.json: texts.hud.out: missing; text/sv.json has it"), game.menu().lines());
    assertEquals(List.of("Avsluta"), labels(game));
    game.press("Enter");
    assertTrue(game.session.quitRequested());
    // A broken game file with good texts is named in the player's language.
    GameSessionTest.Game noLevel =
        new GameSessionTest.Game(
            Map.of("levels/grottan.json", new byte[0]), speaking("en"), System.getLogger("test"));
    assertEquals("The game cannot start", noLevel.menu().title());
    assertEquals(List.of("levels/grottan.json: the file is missing"), noLevel.menu().lines());
    assertEquals(List.of("Quit"), labels(noLevel));
    assertEquals("Enter: quit", noLevel.menu().help());
  }

  /** The lab, opened on the shipped files in a language. */
  private static LabSession lab(String language, LabSession.Assets assets, System.Logger log) {
    return LabSession.open(
        assets, new LabSession.Environment("test-build", () -> 0L, log, flight -> {}, language));
  }

  @Test
  @Krav("FX_R16.09")
  void theFlightLabSpeaksTheLanguageItIsOpenedIn() {
    LabSession lab = lab("en", ClientFixtures::asset, System.getLogger("test"));
    lab.frame(FRAME);
    List<String> status = lab.statusLines();
    assertTrue(status.get(0).startsWith("speed "), status.toString());
    assertTrue(status.get(0).contains(" e/s   gravity "), status.toString());
    assertTrue(status.get(1).startsWith("position "), status.toString());
    assertTrue(status.get(2).contains(" fps   step "), status.toString());
    assertTrue(status.get(3).startsWith("ships 1   loose objects "), status.toString());
    assertTrue(lab.help().startsWith("arrows: turn, thrust"), lab.help());
    assertEquals("W/S: choose   A/D: change", lab.panelHelp());
    lab.controls().set(net.force2dev.fysix2.clientcore.api.Control.PANEL_TOGGLE, true);
    lab.frame(FRAME);
    List<String> panel = lab.panelNames();
    assertTrue(panel.get(panel.size() - 1).matches("   \\(\\d+ more below\\)"), panel.toString());

    LabSession swedish = lab("sv", ClientFixtures::asset, System.getLogger("test"));
    assertEquals("W/S väljer, A/D ändrar", swedish.panelHelp());

    LabSession missing =
        lab(
            "en",
            path -> path.equals(LabSession.LEVEL_FILE) ? null : ClientFixtures.asset(path),
            System.getLogger("test"));
    assertEquals(
        List.of(
            "The flight lab cannot start:",
            "levels/flyglabb.json: the file is missing",
            "",
            "Press Esc to quit."),
        missing.failureLines());

    ClientFixtures.Kept log = new ClientFixtures.Kept();
    LabSession unknown = lab("fi", ClientFixtures::asset, log);
    assertEquals("W/S väljer, A/D ändrar", unknown.panelHelp(), "Swedish");
    assertEquals(1, log.count("WARNING flyglabbet fick språket 'fi'"), log.lines.toString());

    LabSession noTexts =
        lab(
            "en",
            path -> path.equals("text/sv.json") ? null : ClientFixtures.asset(path),
            System.getLogger("test"));
    assertEquals(
        List.of(
            "Flyglabbet kan inte startas:",
            "text/sv.json: the file is missing",
            "",
            "Esc avslutar."),
        noTexts.failureLines(),
        "the game's own words name the missing text file");
    // Stopped, the lab has no key help to show, whether its words could be read or not.
    assertEquals(List.of("", ""), List.of(noTexts.help(), noTexts.panelHelp()));
    assertEquals(List.of("", ""), List.of(missing.help(), missing.panelHelp()));
  }
}
