package net.force2dev.fysix2.clientcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.force2dev.fysix2.clientcore.api.Control;
import net.force2dev.fysix2.clientcore.api.EditorSession;
import net.force2dev.fysix2.clientcore.api.GamePane;
import net.force2dev.fysix2.clientcore.api.HudBlock;
import net.force2dev.fysix2.clientcore.api.LabSession;
import net.force2dev.fysix2.clientcore.api.MenuRow;
import net.force2dev.fysix2.clientcore.api.MenuScreen;
import net.force2dev.fysix2.format.api.Formats;
import net.force2dev.fysix2.format.api.TextsDef;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * Every screen of the game and the flight lab, walked in both languages with text files whose every
 * text is a mark naming its language and key (FX_R16.09). A key the code asks for and the files
 * lack stops the walk; every title, row and help line must carry a mark of the language in force,
 * so none of them is written in the code; and the marks seen tell which keys the walk reached.
 */
class TextWalkTest {

  private static final double FRAME = 1.0 / 60;

  private static final Pattern MARK = Pattern.compile("⟦(\\w+):([A-Za-z0-9.]+)⟧");

  /** A language's text file, each text replaced by its mark followed by its placeholders. */
  private static byte[] marked(String language) {
    String path = "text/" + language + ".json";
    Map<String, String> texts =
        Formats.readTexts(new ByteArrayInputStream(ClientFixtures.asset(path)), path).texts();
    StringBuilder json = new StringBuilder("{ \"formatVersion\" : 1, \"texts\" : {");
    String separator = " ";
    for (Map.Entry<String, String> entry : texts.entrySet()) {
      StringBuilder text = new StringBuilder("⟦" + language + ":" + entry.getKey() + "⟧");
      for (int i = 0; i < TextsDef.placeholders(entry.getValue()); i++) {
        text.append(" {").append(i).append('}');
      }
      json.append(separator).append('"').append(entry.getKey()).append("\" : \"").append(text);
      json.append('"');
      separator = ", ";
    }
    return json.append(" } }").toString().getBytes(StandardCharsets.UTF_8);
  }

  private static final Map<String, byte[]> MARKED =
      Map.of("text/sv.json", marked("sv"), "text/en.json", marked("en"));

  /** The shipped files, but for the marked texts and those given. */
  private static Map<String, byte[]> files(Map<String, byte[]> others) {
    Map<String, byte[]> all = new LinkedHashMap<>(MARKED);
    all.putAll(others);
    return all;
  }

  /** What one walk saw. */
  private static final class Seen {
    final String language;
    final Set<String> keys = new TreeSet<>();

    Seen(String language) {
      this.language = language;
    }

    /** The mark of a text without placeholders, as a row shows it. */
    String mark(String key) {
      return "⟦" + language + ":" + key + "⟧";
    }

    /** Notes the marks in a text; a mark of the other language fails. */
    void text(String text) {
      Matcher matcher = MARK.matcher(text);
      while (matcher.find()) {
        assertEquals(language, matcher.group(1), "the other language in: " + text);
        keys.add(matcher.group(2));
      }
    }

    /** A text the interface writes itself, which must come from the files. */
    void words(String text, String what) {
      assertTrue(MARK.matcher(text).find(), what + " not from the text files: '" + text + "'");
      text(text);
    }

    void menu(MenuScreen menu) {
      words(menu.title(), "a title");
      for (MenuRow row : menu.rows()) {
        words(row.label(), "a row");
        text(row.value());
      }
      menu.lines().forEach(this::text);
      if (!menu.help().isEmpty()) {
        words(menu.help(), "a help line");
      }
    }

    void display(List<GamePane> panes) {
      for (GamePane pane : panes) {
        for (HudBlock block : pane.hud()) {
          for (String line : block.lines()) {
            words(line, "a line of the display");
          }
        }
      }
    }

    void editor(EditorSession editor) {
      words(editor.title(), "the editor's title");
      words(editor.propertiesTitle(), "the panel's heading");
      for (EditorSession.PropertyRow row : editor.properties()) {
        words(row.label(), "a field's label");
        words(row.help(), "a field's help");
        text(row.value());
        row.choices().forEach(this::text);
      }
      for (EditorSession.Button button : editor.buttons()) {
        words(button.label(), "a button");
      }
      text(editor.status());
    }

    void lab(LabSession lab) {
      if (lab.stopped()) {
        List<String> lines = lab.failureLines();
        words(lines.get(0), "the lab's heading");
        words(lines.get(3), "the lab's way out");
        return;
      }
      List<String> status = lab.statusLines();
      for (String line : status.subList(0, status.size() - 1)) {
        words(line, "a line of the lab");
      }
      text(status.get(status.size() - 1));
      words(lab.help(), "the lab's help");
      words(lab.panelHelp(), "the panel's help");
      lab.panelNames().forEach(this::text);
    }
  }

  private static GameSessionTest.Game game(
      Map<String, byte[]> others, String language, MemoryHome home) {
    return new GameSessionTest.Game(
        files(others),
        language == null ? null : LanguageTest.speaking(language),
        System.getLogger("test"),
        home);
  }

  /** Plays until the menu comes back, looking at the display four times a second. */
  private static void playWatching(GameSessionTest.Game game, Seen seen, double seconds) {
    for (int f = 0; f < seconds * 60 && game.menu() == null; f++) {
      game.session.frame(FRAME);
      if (f % 15 == 0) {
        seen.display(game.session.panes(1280, 720));
      }
    }
    assertTrue(game.menu() != null, "the match ended within " + seconds + " s");
    for (int f = 0; f < 100; f++) {
      game.session.frame(FRAME);
    }
  }

  private static Seen walk(String language) {
    Seen seen = new Seen(language);

    // The menus outside a match. Both of the player's files are broken, so the main menu has a
    // notice of each; the shipped settings speak Swedish, so the English walk first changes it.
    MemoryHome home = new MemoryHome();
    home.files.put("settings.json", "{".getBytes(StandardCharsets.UTF_8));
    home.files.put("rekord.json", "{".getBytes(StandardCharsets.UTF_8));
    GameSessionTest.Game menus = game(Map.of(), null, home);
    if (language.equals("en")) {
      menus.select("⟦sv:main.settings⟧");
      menus.press("Enter");
      menus.select("⟦sv:settings.language⟧");
      menus.press("Right");
      menus.press("Escape");
    }
    seen.menu(menus.menu());
    assertEquals(2, menus.menu().lines().size(), "a notice of each broken file");
    menus.select(seen.mark("main.settings"));
    menus.press("Enter");
    seen.menu(menus.menu());
    menus.select(seen.mark("settings.fullscreen"));
    menus.press("Right");
    seen.menu(menus.menu());
    menus.press("Left");
    menus.select(seen.mark("controls.title").replace("⟧", "⟧ 1"));
    menus.press("Enter");
    seen.menu(menus.menu());
    menus.select(seen.mark("action.fire"));
    menus.press("Enter");
    seen.menu(menus.menu());
    menus.press("W");
    seen.menu(menus.menu());
    menus.select(seen.mark("action.fire"));
    menus.press("Enter");
    menus.press("F9");
    seen.menu(menus.menu());
    menus.press("Escape");
    menus.select(seen.mark("controls.title").replace("⟧", "⟧ 3"));
    menus.press("Enter");
    seen.menu(menus.menu());
    menus.select(seen.mark("controls.steering"));
    menus.press("Right");
    seen.menu(menus.menu());
    menus.press("Escape");
    menus.select(seen.mark("keyTest.title"));
    menus.press("Enter");
    menus.session.input().keyDown("F9");
    menus.session.frame(FRAME);
    seen.menu(menus.menu());
    menus.session.input().keyUp("F9");
    menus.press("Escape");
    menus.press("Escape");
    menus.select(seen.mark("main.play"));
    menus.press("Enter");
    seen.menu(menus.menu());
    menus.select(seen.mark("setup.series"));
    menus.press("Right");
    seen.menu(menus.menu());
    menus.selectNth("   " + seen.mark("setup.ship"), 1);
    menus.press("Right");
    seen.menu(menus.menu());
    // Round to no equipment at all.
    menus.press("Right");
    seen.menu(menus.menu());
    menus.selectNth(seen.mark("player.name").replace("⟧", "⟧ 2"), 1);
    menus.press("Right");
    seen.menu(menus.menu());
    menus.press("Right");
    seen.menu(menus.menu());
    menus.select(seen.mark("setup.mode"));
    menus.press("Right");
    seen.menu(menus.menu());
    // The race first to the finish, then back to the race on time.
    menus.press("Right");
    seen.menu(menus.menu());
    menus.press("Left");
    menus.selectNth(seen.mark("player.name").replace("⟧", "⟧ 1"), 1);
    menus.press("Right");
    menus.press("Right");
    seen.menu(menus.menu());

    // A series of duels against the bot, with the pause, the display and the results.
    GameSessionTest.Game duel = game(Map.of(), language, new MemoryHome());
    duel.press("Enter");
    duel.selectNth(seen.mark("player.name").replace("⟧", "⟧ 2"), 1);
    duel.press("Right");
    duel.selectNth("   " + seen.mark("setup.lives"), 1);
    duel.press("Left");
    duel.select(seen.mark("setup.series"));
    duel.press("Right");
    duel.select(seen.mark("setup.start"));
    duel.press("Enter");
    duel.session.frame(FRAME);
    duel.press("Escape");
    seen.menu(duel.menu());
    duel.press("Escape");
    playWatching(duel, seen, 300);
    seen.menu(duel.menu());
    duel.press("Enter");
    playWatching(duel, seen, 300);
    seen.menu(duel.menu());

    // A race flown by the racing bot, on a level with a time saved under changed rules.
    MemoryHome records = new MemoryHome();
    records.files.put(
        "rekord.json",
        ("{ \"formatVersion\": 1, \"records\": [ { \"level\": \"levels/runt-planeten.json\","
                + " \"mode\": \"race\", \"rules\": \"modern\", \"changedRules\": true,"
                + " \"seconds\": 999.5 } ] }")
            .getBytes(StandardCharsets.UTF_8));
    GameSessionTest.Game race = game(Map.of(), language, records);
    race.press("Enter");
    race.select(seen.mark("setup.mode"));
    race.press("Right");
    race.selectNth(seen.mark("player.name").replace("⟧", "⟧ 1"), 1);
    race.press("Right");
    race.selectNth(seen.mark("player.name").replace("⟧", "⟧ 2"), 1);
    race.press("Right");
    race.press("Right");
    race.select(seen.mark("setup.start"));
    race.press("Enter");
    playWatching(race, seen, 240);
    seen.menu(race.menu());

    walkTheEditor(seen, language);

    // A game that cannot start.
    GameSessionTest.Game failed =
        game(Map.of("levels/grottan.json", new byte[0]), language, new MemoryHome());
    seen.menu(failed.menu());

    walkTheLab(seen);
    return seen;
  }

  /** The editor: its panel and buttons, and what it says when a change cannot be made. */
  private static void walkTheEditor(Seen seen, String language) {
    GameSessionTest.Game game = game(Map.of(), language, new MemoryHome());
    game.select(seen.mark("main.editor"));
    game.press("Enter");
    EditorSession editor = game.session.editor();
    seen.editor(editor);
    editor.command(EditorSession.Command.UNDO);
    seen.editor(editor);
    editor.command(EditorSession.Command.REDO);
    seen.editor(editor);
    editor.enter("width", "wide");
    seen.editor(editor);
    editor.choose("modes", 1);
    seen.editor(editor);
    editor.command(EditorSession.Command.LEAVE);
    seen.editor(editor);
  }

  private static void walkTheLab(Seen seen) {
    LabSession.Assets assets =
        path -> MARKED.containsKey(path) ? MARKED.get(path) : ClientFixtures.asset(path);
    LabSession lab = lab(assets, seen.language, () -> 0L);
    for (int f = 0; f < 30; f++) {
      lab.frame(FRAME);
    }
    seen.lab(lab);
    assertTrue(seen.keys.contains("lab.landed"), "the ship has landed");
    lab.controls().set(Control.PANEL_TOGGLE, true);
    lab.frame(FRAME);
    lab.controls().set(Control.PANEL_TOGGLE, false);
    seen.lab(lab);
    for (int i = 0; i < 100; i++) {
      lab.controls().set(Control.PANEL_DOWN, true);
      lab.frame(FRAME);
      lab.controls().set(Control.PANEL_DOWN, false);
      lab.frame(FRAME);
    }
    seen.lab(lab);
    // The slingshot of LabSessionTest, around a giant that gives a bonus.
    LabSession sling =
        lab(
            path ->
                path.equals(LabSession.LEVEL_FILE)
                    ? slingLevel().getBytes(StandardCharsets.UTF_8)
                    : assets.read(path),
            seen.language,
            () -> 0L);
    sling.controls().set(Control.THRUST, true);
    for (int f = 0; f < 75; f++) {
      sling.frame(FRAME);
    }
    sling.controls().set(Control.THRUST, false);
    for (int f = 0; f < 60 * 60 && !seen.keys.contains("lab.sling"); f++) {
      sling.frame(FRAME);
      seen.lab(sling);
    }
    // Stopped: before it could start, and while flying.
    seen.lab(
        lab(
            path -> path.equals(LabSession.LEVEL_FILE) ? null : assets.read(path),
            seen.language,
            () -> 0L));
    long[] readings = {0};
    LabSession breaking =
        lab(
            assets,
            seen.language,
            () -> {
              if (++readings[0] > 50) {
                throw new IllegalStateException("the clock broke");
              }
              return readings[0];
            });
    for (int f = 0; f < 60; f++) {
      breaking.frame(FRAME);
    }
    assertTrue(breaking.stopped());
    seen.lab(breaking);
  }

  private static LabSession lab(
      LabSession.Assets assets, String language, java.util.function.LongSupplier clock) {
    return LabSession.open(
        assets,
        new LabSession.Environment(
            "test-build", clock, System.getLogger("test"), flight -> {}, language));
  }

  private static String slingLevel() {
    return "{ \"formatVersion\" : 2, \"name\" : \"Slunga\", \"width\" : 40000, \"height\" : 40000,"
        + " \"walls\" : [],"
        + " \"bodies\" : [ { \"id\" : \"jätten\", \"x\" : 20000, \"y\" : 20000, \"radius\" : 500,"
        + " \"surfaceGravity\" : 250, \"falloff\" : 2, \"range\" : 4000, \"orbit\" : null,"
        + " \"slingBonus\" : 0.15 } ],"
        + " \"freeBodies\" : [],"
        + " \"spawns\" : [ { \"x\" : 14000, \"y\" : 21100, \"headingDegrees\" : 0 } ] }";
  }

  /**
   * What no walk reaches with the shipped data and a scripted player; each is checked where it can
   * be: TextKeysTest finds it named in the code, and the tests named here show it.
   */
  private static final Set<String> NOT_REACHED =
      new TreeSet<>(
          List.of(
              // The shipped cannon uses energy, and the fighter has a weapon.
              "weapon.ammo",
              "weapon.none",
              // A ship beyond the soft edge: GameViewTest.
              "hud.outside",
              // Equipment other than the afterburner on the display:
              // GameSessionTest.theEquipmentAndBombsChosenBeforeTheDuelAreFlownAndRecorded.
              "hud.brake",
              "hud.noEquipment",
              // The player's own levels: GameSessionTest.aPlayersOwnLevelIsOffered... and
              // anOwnLevelThatCannotBeReadIsNamed...
              "setup.ownLevel",
              "notice.ownLevel",
              // The profiles' screens, in both languages: ProfilesTest.
              "profiles.title",
              "profiles.new",
              "profile.name",
              "profile.colour",
              "profile.keysFrom",
              "profile.keysTaken",
              "profile.delete",
              "profile.stats1",
              "profile.stats2",
              "profile.stats3",
              "profile.stats4",
              "colour.green",
              "colour.yellow",
              "colour.white",
              "colour.red",
              "name.title",
              "name.help",
              "name.taken",
              "setup.keyClash",
              "notice.profiles",
              // Two ships destroyed at once, and a race nobody finishes.
              "results.draw",
              "results.noFinish",
              // A person's time that beats the saved one: BestTimesTest.
              "records.new",
              // The editor's objects, which the panel shows once they can be chosen on the level:
              // a wall's corners, an orbit around no body, and a name already taken.
              "editor.corners",
              "editor.none",
              "editor.refused"));

  @Test
  @Krav("FX_R16.09")
  void everyScreenInBothLanguagesTakesItsWordsFromItsOwnLanguagesFile() {
    Set<String> all =
        new TreeSet<>(
            Formats.readTexts(new ByteArrayInputStream(MARKED.get("text/sv.json")), "text/sv.json")
                .texts()
                .keySet());
    for (String language : List.of("sv", "en")) {
      Seen seen = walk(language);
      Set<String> missed = new TreeSet<>(all);
      missed.removeAll(seen.keys);
      assertEquals(NOT_REACHED, missed, language + ": the keys the walk did not reach");
      assertFalse(seen.keys.isEmpty());
    }
  }
}
