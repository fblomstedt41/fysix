package net.force2dev.fysix2.clientcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.force2dev.fysix2.clientcore.api.Control;
import net.force2dev.fysix2.clientcore.api.EditorSession;
import net.force2dev.fysix2.clientcore.api.GamePane;
import net.force2dev.fysix2.clientcore.api.HudBlock;
import net.force2dev.fysix2.clientcore.api.InterfaceDrawing;
import net.force2dev.fysix2.clientcore.api.LabSession;
import net.force2dev.fysix2.clientcore.api.MenuGroup;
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

  /** The lines of a display that its dials say (docs/adr/0126). */
  private static final List<String> DIAL_KEYS =
      List.of(
          "hud.hullShield",
          "hud.hullSectors",
          "hud.energyFuel",
          "hud.speedWeapon",
          "hud.load",
          "hud.kit",
          "hud.kitOnly");

  /**
   * The lines of a display that the goal box shows as they are (docs/adr/0130): the waves, the
   * score of the teams and the time.
   */
  private static final List<String> HEADLINE_KEYS =
      List.of(
          "hud.wave",
          "hud.waveComing",
          "hud.waveBegan",
          "hud.teamScore",
          "hud.timeToPoints",
          "hud.timeLeft");

  /**
   * The lines of a display that the lives' ships and the goal box tell otherwise (docs/adr/0130):
   * the lives with the goal or the time, and a mission's text and goals, each goal with a drawn
   * mark.
   */
  private static final List<String> TOLD_KEYS =
      List.of(
          "hud.lives",
          "hud.livesTogether",
          "hud.missionLives",
          "hud.missionTime",
          "hud.missionText",
          "hud.goal",
          "hud.goalOptional",
          "hud.goalDone",
          "hud.goalFailed",
          "hud.goalsMore");

  /** A mark in any case, as a display draws it in capitals. */
  private static final Pattern SHOUTED =
      Pattern.compile("⟦([a-z]+):([^⟧ ]+)⟧", Pattern.CASE_INSENSITIVE);

  /** Every key of the texts, by its small letters. */
  private static final Map<String, String> KEYS = keys();

  private static Map<String, String> keys() {
    Map<String, String> keys = new LinkedHashMap<>();
    // The interface's keys, and the English names' (FX_R16.09, docs/adr/0103).
    for (String path : List.of("text/sv.json", "text/names/en.json")) {
      for (String key :
          Formats.readTexts(new ByteArrayInputStream(ClientFixtures.asset(path)), path)
              .texts()
              .keySet()) {
        keys.put(key.toLowerCase(Locale.ROOT), key);
      }
    }
    return keys;
  }

  /** The shipped files, but for the marked texts and those given. */
  private static Map<String, byte[]> files(Map<String, byte[]> others) {
    Map<String, byte[]> all = new LinkedHashMap<>(MARKED);
    all.putAll(others);
    return all;
  }

  /** The file of English names, each text replaced by its mark (FX_R16.09, docs/adr/0103). */
  private static byte[] markedNames() {
    String path = "text/names/en.json";
    Map<String, String> texts =
        Formats.readTexts(new ByteArrayInputStream(ClientFixtures.asset(path)), path).texts();
    StringBuilder json = new StringBuilder("{ \"formatVersion\" : 1, \"texts\" : {");
    String separator = " ";
    for (String key : texts.keySet()) {
      json.append(separator).append('"').append(key).append("\" : \"⟦en:").append(key);
      json.append("⟧\"");
      separator = ", ";
    }
    return json.append(" } }").toString().getBytes(StandardCharsets.UTF_8);
  }

  @Test
  @Krav("FX_R16.09")
  void inEnglishTheShippedMissionsCampaignAndLevelsTakeTheirWordsFromTheFileOfNames() {
    Seen seen = new Seen("en");
    Map<String, byte[]> files = new LinkedHashMap<>(GameSessionTest.shipped());
    files.put("text/names/en.json", markedNames());
    GameSessionTest.Game game = game(files, "en", new MemoryHome());
    // The duel's setup, under it the first level's description.
    game.press("Enter");
    seen.menu(game.menu());
    // The mode Mission: the first mission's row and briefing, its campaign beside the rows.
    game.select(seen.mark("setup.mode"));
    for (int i = 0; i < 4; i++) {
      game.press("Right");
    }
    seen.menu(game.menu());
    game.select(seen.mark("setup.start"));
    game.press("Enter");
    game.session.frame(60);
    seen.menu(game.menu());
    // Played: its goal and its first text in the display.
    game.press("Enter");
    for (int f = 0; f < 10 * 60; f++) {
      game.session.frame(FRAME);
      if (f % 15 == 0) {
        seen.display(game.session.panes(1280, 720));
      }
    }
    for (String key :
        List.of(
            "levels.tvillingarna.description",
            "missions.ovningen.name",
            "missions.ovningen.briefing",
            "campaigns.stjarnvagen.name",
            "campaigns.stjarnvagen.description",
            "missions.ovningen.goals.vrid",
            "missions.ovningen.texts.vrid")) {
      assertTrue(seen.keys.contains(key), key + " not reached: " + seen.keys);
    }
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
        if (row.kind() == MenuRow.Kind.TEXT) {
          // A line of the menu's text among its rows, as a list too long for the window shows it.
          text(row.label());
        } else {
          words(row.label(), "a row");
        }
        text(row.value());
      }
      for (MenuGroup group : menu.groups()) {
        if (!group.caption().isEmpty()) {
          words(group.caption(), "a group's caption");
        }
      }
      menu.lines().forEach(this::text);
      menu.side().forEach(this::text);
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
        // Each line of a display is drawn as it is, the name in capitals, unless the dials say it,
        // and then it is not written out as well (docs/adr/0126); the goal box's headlines as
        // they are, and what the lives' ships and the goal box tell not as it is, but under the
        // box's heading (docs/adr/0130).
        List<String> drawnTexts =
            pane.display().texts().stream().map(InterfaceDrawing.Text::text).toList();
        for (HudBlock block : pane.hud()) {
          for (int i = 0; i < block.lines().size(); i++) {
            String line = block.lines().get(i);
            if (DIAL_KEYS.stream().anyMatch(key -> line.contains(mark(key)))) {
              assertFalse(drawnTexts.contains(line), "said by a dial, and written: " + line);
            } else if (HEADLINE_KEYS.stream().anyMatch(key -> line.contains(mark(key)))) {
              assertTrue(
                  drawnTexts.contains(line.strip()),
                  "a headline of the goal box not drawn: " + line);
            } else if (TOLD_KEYS.stream().anyMatch(key -> line.contains(mark(key)))) {
              assertFalse(drawnTexts.contains(line), "told by the goal box, and written: " + line);
              assertTrue(
                  drawnTexts.contains(mark("hud.box.goal").toUpperCase(Locale.ROOT)),
                  "no goal box for: " + line + " in " + drawnTexts);
            } else if (!line.isEmpty()) {
              String shown = i == 0 ? line.strip().toUpperCase(Locale.ROOT) : line;
              assertTrue(drawnTexts.contains(shown), "a line of the display not drawn: " + line);
            }
          }
        }
        // The display as drawn, its names in capitals (docs/adr/0126): each mark read back to its
        // key whatever its case.
        for (InterfaceDrawing.Text drawn : pane.display().texts()) {
          Matcher matcher = SHOUTED.matcher(drawn.text());
          while (matcher.find()) {
            assertEquals(language, matcher.group(1).toLowerCase(Locale.ROOT), "the other language");
            String key = KEYS.get(matcher.group(2).toLowerCase(Locale.ROOT));
            assertNotNull(key, "a mark of no text in: " + drawn.text());
            keys.add(key);
          }
        }
      }
    }

    void editor(EditorSession editor) {
      words(editor.title(), "the editor's title");
      words(editor.propertiesTitle(), "the panel's heading");
      words(editor.help(), "the editor's help");
      for (EditorSession.Heading heading : EditorSession.Heading.values()) {
        words(editor.heading(heading), "a heading");
      }
      for (EditorSession.PropertyRow row : editor.properties()) {
        words(row.label(), "a field's label");
        words(row.help(), "a field's help");
        words(row.preset(), "a field's default");
        text(row.value());
        text(row.unit());
        row.choices().forEach(this::text);
      }
      for (EditorSession.Button button : editor.buttons()) {
        words(button.label(), "a button");
      }
      for (EditorSession.Button button : editor.tools()) {
        words(button.label(), "a tool");
      }
      editor.levels().forEach(this::text);
      editor.objects().forEach(row -> text(row.text()));
      editor.problems().forEach(row -> text(row.text()));
      editor.reading().forEach(this::text);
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

  /** Presses and lets go a button of gamepad 1, a frame each. */
  private static void padPress(
      GameSessionTest.Game game, net.force2dev.fysix2.clientcore.api.PadControl button) {
    game.session
        .input()
        .gamepad(
            1,
            new net.force2dev.fysix2.clientcore.api.GamepadState(
                0f, 0f, 0f, 0f, java.util.EnumSet.of(button)));
    game.session.frame(FRAME);
    game.session.input().gamepad(1, net.force2dev.fysix2.clientcore.api.GamepadState.IDLE);
    game.session.frame(FRAME);
  }

  /** Plays until the menu comes back, looking at the display four times a second. */
  private static void playWatching(GameSessionTest.Game game, Seen seen, double seconds) {
    for (int f = 0; f < seconds * 60 && game.menu() == null; f++) {
      game.session.frame(FRAME);
      if (f % 15 == 0) {
        seen.display(game.session.panes(1280, 720));
      }
      if (f == 30 && game.menu() == null) {
        // The map held a frame, with its legend (docs/adr/0127).
        game.session.input().keyDown("N");
        game.session.frame(FRAME);
        seen.display(game.session.panes(1280, 720));
        game.session.input().keyUp("N");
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
    // Every row, as a list too long for the window shows them in turn.
    for (int row = 0; row < menus.menu().rows().size() + 30; row++) {
      seen.menu(menus.menu());
      menus.press("Down");
    }
    menus.select(seen.mark("settings.fullscreen"));
    menus.press("Right");
    seen.menu(menus.menu());
    menus.press("Left");
    // A window as large as the screen (docs/adr/0133).
    menus.select(seen.mark("settings.windowSize"));
    menus.press("Left");
    seen.menu(menus.menu());
    menus.press("Right");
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
    // Player 3's gamepad takes a new button for fire, and refuses it for the second weapon
    // (docs/adr/0133).
    menus.select(seen.mark("action.fire"));
    menus.press("Enter");
    seen.menu(menus.menu());
    padPress(menus, net.force2dev.fysix2.clientcore.api.PadControl.Y);
    seen.menu(menus.menu());
    menus.select(seen.mark("action.secondary"));
    menus.press("Enter");
    padPress(menus, net.force2dev.fysix2.clientcore.api.PadControl.Y);
    seen.menu(menus.menu());
    menus.press("Escape");
    menus.select(seen.mark("keyTest.title"));
    menus.press("Enter");
    menus.session.input().keyDown("F9");
    menus
        .session
        .input()
        .gamepad(
            1,
            new net.force2dev.fysix2.clientcore.api.GamepadState(
                0f,
                0f,
                0f,
                0f,
                java.util.EnumSet.of(net.force2dev.fysix2.clientcore.api.PadControl.Y)));
    menus.session.frame(FRAME);
    seen.menu(menus.menu());
    menus.session.input().keyUp("F9");
    menus.session.input().gamepad(1, net.force2dev.fysix2.clientcore.api.GamepadState.IDLE);
    menus.press("Escape");
    menus.press("Escape");
    menus.select(seen.mark("main.play"));
    menus.press("Enter");
    seen.menu(menus.menu());
    menus.select(seen.mark("setup.series"));
    menus.press("Right");
    seen.menu(menus.menu());
    menus.selectNth(seen.mark("setup.ship"), 1);
    menus.press("Right");
    seen.menu(menus.menu());
    // On through the jump and the shield pulse to no equipment, through the scout, the bomber and
    // the defender with each of theirs, and round to the fighter with its afterburner (0080).
    for (int choice = 0; choice < 19; choice++) {
      menus.press("Right");
      seen.menu(menus.menu());
    }
    menus.selectNth(seen.mark("player.name").replace("⟧", "⟧ 2"), 1);
    // A bot of each level, then no one.
    for (int choice = 0; choice < 4; choice++) {
      menus.press("Right");
      seen.menu(menus.menu());
    }
    menus.select(seen.mark("setup.mode"));
    menus.press("Right");
    seen.menu(menus.menu());
    // The race first to the finish, then back to the race on time.
    menus.press("Right");
    seen.menu(menus.menu());
    menus.press("Left");
    menus.selectNth(seen.mark("player.name").replace("⟧", "⟧ 1"), 1);
    // In a race a bot's seat is the one racing bot.
    menus.press("Right");
    seen.menu(menus.menu());
    menus.press("Right");
    seen.menu(menus.menu());

    // A series of duels against the bot, with the pause, the display and the results.
    GameSessionTest.Game duel = game(Map.of(), language, new MemoryHome());
    duel.press("Enter");
    duel.selectNth(seen.mark("player.name").replace("⟧", "⟧ 2"), 1);
    duel.press("Right");
    duel.selectNth(seen.mark("setup.lives"), 1);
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

    // The waves: how hard the computer's ships fly, then a match the lone player loses.
    GameSessionTest.Game waves = game(Map.of(), language, new MemoryHome());
    waves.press("Enter");
    waves.select(seen.mark("setup.mode"));
    for (int i = 0; i < 3; i++) {
      waves.press("Right");
    }
    seen.menu(waves.menu());
    waves.select(seen.mark("setup.enemies"));
    for (int i = 0; i < 3; i++) {
      waves.press("Right");
      seen.menu(waves.menu());
    }
    waves.selectNth(seen.mark("player.name").replace("⟧", "⟧ 2"), 1);
    waves.press("Left");
    waves.selectNth(seen.mark("setup.lives"), 1);
    waves.press("Left");
    waves.press("Left");
    waves.select(seen.mark("setup.start"));
    waves.press("Enter");
    playWatching(waves, seen, 240);
    seen.menu(waves.menu());

    // A mission: its difficulty, then lost when its time is up with a goal reached and one failed,
    // and another without a time limit that an event ends won (docs/adr/0067).
    for (String walked : List.of("walk-lost.json", "walk-won.json")) {
      byte[] mission;
      try (var in = TextWalkTest.class.getResourceAsStream("/missions/" + walked)) {
        mission = in.readAllBytes();
      } catch (java.io.IOException e) {
        throw new java.io.UncheckedIOException(e);
      }
      GameSessionTest.Game played =
          game(Map.of("missions/prov.json", mission), language, new MemoryHome());
      played.press("Enter");
      played.select(seen.mark("setup.mode"));
      for (int i = 0; i < 4; i++) {
        played.press("Right");
      }
      seen.menu(played.menu());
      played.select(seen.mark("setup.difficulty"));
      for (int i = 0; i < 3; i++) {
        played.press("Right");
        seen.menu(played.menu());
      }
      // The second mission, locked: its row and start say so, and its star limits name the
      // time, the fuel and the damage (docs/adr/0078).
      played.select(seen.mark("setup.missionRow"));
      played.press("Right");
      seen.menu(played.menu());
      played.press("Left");
      played.select(seen.mark("setup.start"));
      played.press("Enter");
      // The briefing, typed out on the board (FX_R10.07).
      seen.menu(played.menu());
      played.press("Enter");
      // A mission's pause menu, with its row that starts the mission again (docs/adr/0078).
      played.session.frame(FRAME);
      played.press("Escape");
      seen.menu(played.menu());
      played.press("Escape");
      playWatching(played, seen, 30);
      seen.menu(played.menu());
    }

    walkTheEditor(seen, language);

    // A game that cannot start.
    GameSessionTest.Game failed =
        game(Map.of("levels/grottan.json", new byte[0]), language, new MemoryHome());
    seen.menu(failed.menu());

    walkTheLab(seen);
    return seen;
  }

  /**
   * The editor: every kind of object placed and chosen, a wall and a zone drawn, the readings at
   * the cursor, and every message it gives.
   */
  private static void walkTheEditor(Seen seen, String language) {
    MemoryHome home = new MemoryHome();
    home.files.put("banor/trasig.json", "{".getBytes(StandardCharsets.UTF_8));
    GameSessionTest.Game game = game(Map.of(), language, home);
    game.select(seen.mark("main.editor"));
    game.press("Enter");
    EditorSession editor = game.session.editor();
    EditorHand hand = new EditorHand(editor);
    seen.editor(editor);
    for (EditorSession.Command command :
        List.of(
            EditorSession.Command.UNDO,
            EditorSession.Command.REDO,
            EditorSession.Command.SAVE,
            EditorSession.Command.DELETE,
            EditorSession.Command.SNAP,
            EditorSession.Command.SNAP,
            EditorSession.Command.MIRROR,
            EditorSession.Command.MIRROR,
            EditorSession.Command.MIRROR,
            EditorSession.Command.MIRROR,
            EditorSession.Command.MIRROR)) {
      editor.command(command);
      seen.editor(editor);
    }
    editor.saveAsOwn("!!!");
    seen.editor(editor);
    editor.enter("width", "wide");
    seen.editor(editor);

    // One object of every kind, each chosen as it is placed; the planet set going in an orbit.
    place(seen, editor, hand, EditorSession.Tool.BODY, 3000, 2000);
    editor.choose("orbit", 1);
    seen.editor(editor);
    place(seen, editor, hand, EditorSession.Tool.FREE_BODY, 2000, 3000);
    place(seen, editor, hand, EditorSession.Tool.SPAWN, 4000, 3000);
    place(seen, editor, hand, EditorSession.Tool.GRAVITY_POINT, 1500, 3200);
    editor.enter("id", "planet-1");
    seen.editor(editor);
    place(seen, editor, hand, EditorSession.Tool.PAD, 4500, 600);
    place(seen, editor, hand, EditorSession.Tool.GATE, 4500, 3200);
    place(seen, editor, hand, EditorSession.Tool.BODY, 3000, 600);
    place(seen, editor, hand, EditorSession.Tool.BODY, 5000, 1000);
    // W6's objects, and the last planet made a star.
    editor.choose("star", 1);
    // And given air (FX_R04.30), whose two fields the panel then shows.
    editor.choose("atmosphere", 1);
    seen.editor(editor);
    place(seen, editor, hand, EditorSession.Tool.TURRET, 1000, 3500);
    place(seen, editor, hand, EditorSession.Tool.PICKUP, 2500, 3500);
    place(seen, editor, hand, EditorSession.Tool.CONTAINER, 3500, 3600);
    place(seen, editor, hand, EditorSession.Tool.MINE, 4800, 2000);
    place(seen, editor, hand, EditorSession.Tool.ENEMY, 1500, 1200);
    place(seen, editor, hand, EditorSession.Tool.DOOR, 2200, 1500);
    place(seen, editor, hand, EditorSession.Tool.CARGO, 2600, 1500);
    // W8's objects of the team modes.
    place(seen, editor, hand, EditorSession.Tool.BASE, 600, 600);
    place(seen, editor, hand, EditorSession.Tool.FLAG, 600, 600);
    place(seen, editor, hand, EditorSession.Tool.BALL, 3000, 1300);
    place(seen, editor, hand, EditorSession.Tool.CRYSTAL, 1800, 600);
    place(seen, editor, hand, EditorSession.Tool.HOLD_ZONE, 5400, 3400);
    // And a mother ship (docs/adr/0084).
    place(seen, editor, hand, EditorSession.Tool.MOTHER_SHIP, 4000, 2400);
    // Taken away again: this level is for duels, which have no such objects.
    for (int k = 0; k < 6; k++) {
      editor.command(EditorSession.Command.UNDO);
    }
    seen.editor(editor);
    // A wormhole's two mouths, the second paired with the first, and taken away (docs/adr/0115).
    place(seen, editor, hand, EditorSession.Tool.WORMHOLE, 5600, 400);
    place(seen, editor, hand, EditorSession.Tool.WORMHOLE, 400, 2400);
    editor.command(EditorSession.Command.UNDO);
    editor.command(EditorSession.Command.UNDO);

    // A wall round a start point, too short at first, and a zone.
    editor.tool(EditorSession.Tool.WALL);
    hand.click(900, 1900);
    hand.click(1100, 1900);
    hand.key("Enter");
    seen.editor(editor);
    hand.click(1000, 2100);
    seen.editor(editor);
    hand.key("Enter");
    seen.editor(editor);
    editor.tool(EditorSession.Tool.ZONE);
    hand.click(5200, 3500);
    hand.click(5600, 3500);
    hand.click(5400, 3800);
    hand.key("Enter");
    seen.editor(editor);
    // Decor behind the field, too short at first, chosen with its fields (docs/adr/0106).
    editor.tool(EditorSession.Tool.DECOR_BACK);
    hand.click(300, 3800);
    hand.key("Enter");
    seen.editor(editor);
    hand.click(900, 3900);
    seen.editor(editor);
    hand.key("Enter");
    seen.editor(editor);
    // The decor saved as a building block and put in again, and taken away (docs/adr/0106).
    editor.tool(EditorSession.Tool.BLOCK);
    seen.editor(editor);
    hand.click(3000, 3800);
    seen.editor(editor);
    editor.choose("blockSave", 0);
    seen.editor(editor);
    editor.choose("block", 0);
    seen.editor(editor);
    hand.click(3000, 3800);
    seen.editor(editor);
    editor.command(EditorSession.Command.UNDO);
    walkTheComputersShips(seen, editor, hand);
    walkTheMission(seen, editor, hand, home);
    walkTheCampaign(seen, editor, home);
    walkTheShip(seen, editor, home);

    // Everything chosen at once; then the readings beside the planet, at its surface and far out.
    editor.tool(EditorSession.Tool.SELECT);
    hand.drag(100, 100, 5900, 3900);
    seen.editor(editor);
    hand.key("Escape");
    editor.pointerMoved(hand.x(3000), hand.y(2600));
    seen.editor(editor);
    // Beside a planet alone, 600 e out, the escape speed is 86 e/s: a pass at 70 stays in orbit.
    editor.pointerMoved(hand.x(5000), hand.y(1600));
    editor.passSpeed("70");
    seen.editor(editor);
    editor.pointerMoved(hand.x(3000), hand.y(2600));
    editor.passSpeed("5000");
    seen.editor(editor);
    editor.passSpeed("300");
    editor.pointerMoved(hand.x(3000), hand.y(805));
    seen.editor(editor);
    editor.pointerMoved(hand.x(5950), hand.y(3950));
    seen.editor(editor);
    // A body whose reach ends inside it: its gravity cannot be shown.
    editor.search("planet-2");
    editor.goTo(0);
    editor.enter("range", "10");
    editor.search("");
    editor.pointerMoved(hand.x(3000), hand.y(2600));
    seen.editor(editor);
    editor.command(EditorSession.Command.UNDO);

    // A test play from inside a planet cannot start.
    hand.key("Home");
    editor.tool(EditorSession.Tool.TEST);
    hand.click(3000, 600);
    game.session.frame(FRAME);
    seen.editor(editor);

    // Saving: with errors, unreadable, and clean; opening: with changes, a level, a broken file.
    editor.tool(EditorSession.Tool.SELECT);
    hand.key("Escape");
    editor.saveAsOwn("walk");
    seen.editor(editor);
    editor.choose("modes", 0);
    editor.saveAsOwn("no modes");
    seen.editor(editor);
    editor.open(0);
    seen.editor(editor);
    editor.open(0);
    seen.editor(editor);
    editor.saveAsOwn("clean");
    seen.editor(editor);
    home.refused.add("banor/locked.json");
    editor.saveAsOwn("locked");
    seen.editor(editor);
    List<String> levels = editor.levels();
    for (int i = 0; i < levels.size(); i++) {
      if (levels.get(i).contains("trasig")) {
        editor.open(i);
      }
    }
    seen.editor(editor);
    walkTheTestPanel(seen, game, home);
  }

  /**
   * A mission test played from the editor: its panel before any step, while events are set off,
   * goals reached and failed, and with an event set off by hand; then a test play from the
   * checkpoint it saved, and one refused.
   */
  private static void walkTheTestPanel(Seen seen, GameSessionTest.Game game, MemoryHome home) {
    EditorSession editor = game.session.editor();
    home.files.put("uppdrag/panelen.json", TestPlayPanelTest.panelMission());
    List<String> files = editor.levels();
    for (int i = 0; i < files.size(); i++) {
      if (files.get(i).contains("uppdrag/panelen.json")) {
        editor.open(i);
        editor.open(i);
      }
    }
    seen.editor(editor);
    editor.command(EditorSession.Command.TEST_PLAY);
    game.session.frame(FRAME);
    seen.display(game.session.panes(1280, 720));
    for (int f = 0; f < 150; f++) {
      game.session.frame(FRAME);
    }
    seen.display(game.session.panes(1280, 720));
    game.press("F7");
    game.press("F7");
    game.press("F8");
    for (int f = 0; f < 10; f++) {
      game.session.frame(FRAME);
    }
    seen.display(game.session.panes(1280, 720));
    game.press("Escape");
    game.session.frame(FRAME);
    // Its checkpoint offered, started from, and refused once the event that saves it saves none.
    editor.tool(EditorSession.Tool.MISSION);
    seen.editor(editor);
    editor.choose("mission.fromCheckpoint", 0);
    game.session.frame(FRAME);
    seen.display(game.session.panes(1280, 720));
    game.press("Escape");
    game.session.frame(FRAME);
    List<String> parts = row(editor, "mission.part").choices();
    editor.choose("mission.part", parts.size() - 2);
    editor.choose("mission.remove.events.2.actions.4", 0);
    editor.choose("mission.part", 0);
    editor.choose("mission.fromCheckpoint", 0);
    game.session.frame(FRAME);
    seen.editor(editor);
  }

  /**
   * A path, too short at first; the computer ship given each behaviour with what it names; the
   * waves, before there is a group and after; and the group tool with each thing it says.
   */
  private static void walkTheComputersShips(Seen seen, EditorSession editor, EditorHand hand) {
    editor.tool(EditorSession.Tool.PATH);
    hand.click(300, 300);
    hand.key("Enter");
    seen.editor(editor);
    hand.click(700, 300);
    seen.editor(editor);
    hand.key("Enter");
    seen.editor(editor);
    editor.tool(EditorSession.Tool.SELECT);
    hand.click(1500, 1200);
    for (int behaviour = 0; behaviour < 5; behaviour++) {
      editor.choose("behaviour", behaviour);
      seen.editor(editor);
      for (String named : List.of("path", "zone", "escort")) {
        if (editor.properties().stream().anyMatch(row -> row.path().equals(named))) {
          editor.choose(
              named,
              editor.properties().stream()
                      .filter(row -> row.path().equals(named))
                      .findFirst()
                      .orElseThrow()
                      .choices()
                      .size()
                  - 1);
          seen.editor(editor);
        }
      }
    }
    hand.key("Escape");
    editor.choose("modes", 2);
    editor.enter("waves", "1");
    seen.editor(editor);
    editor.tool(EditorSession.Tool.GROUP);
    seen.editor(editor);
    hand.click(1500, 1200);
    seen.editor(editor);
    hand.click(1500, 1200);
    seen.editor(editor);
    hand.click(3000, 3000);
    seen.editor(editor);
    editor.enter("groupName", " ");
    seen.editor(editor);
    hand.click(1500, 1200);
    seen.editor(editor);
    editor.tool(EditorSession.Tool.SELECT);
    hand.key("Escape");
    editor.enter("waves", "2");
    seen.editor(editor);
    editor.tool(EditorSession.Tool.GROUP);
    seen.editor(editor);
    List<String> groups = editor.properties().get(0).choices();
    editor.choose("group", groups.size() - 1);
    seen.editor(editor);
    // The level as it was for the rest of the walk: no waves, its mode off.
    editor.tool(EditorSession.Tool.SELECT);
    editor.enter("waves", "0");
    editor.choose("modes", 2);
    seen.editor(editor);
  }

  /** A row of the panel by its path. */
  private static EditorSession.PropertyRow row(EditorSession editor, String path) {
    return editor.properties().stream()
        .filter(row -> row.path().equals(path))
        .findFirst()
        .orElseThrow(() -> new AssertionError("no row " + path));
  }

  /**
   * The mission tool: a goal of every type, an event with every trigger, condition and action, the
   * clicks and what each says, the texts and names, the saving, a broken mission opened, an object
   * the mission names removed, and the mission taken away again for the rest of the walk.
   */
  private static void walkTheMission(
      Seen seen, EditorSession editor, EditorHand hand, MemoryHome home) {
    home.files.put("uppdrag/trasig.json", "{".getBytes(StandardCharsets.UTF_8));
    editor.tool(EditorSession.Tool.MISSION);
    seen.editor(editor);
    hand.click(5400, 3600);
    seen.editor(editor);
    editor.choose("mission.new", 0);
    seen.editor(editor);
    editor.choose("mission.addGoal", 0);
    int goalTypes = row(editor, "goals.0.type").choices().size();
    for (int t = 0; t < goalTypes; t++) {
      editor.choose("goals.0.type", t);
      seen.editor(editor);
    }
    editor.choose("goals.0.type", 0);
    hand.click(300, 3900);
    seen.editor(editor);
    hand.click(2600, 1500);
    seen.editor(editor);
    hand.click(5400, 3600);
    seen.editor(editor);
    editor.choose("mission.addGoal", 0);
    editor.choose("goals.1.type", 1);
    hand.click(3500, 3600);
    seen.editor(editor);
    hand.click(3500, 3600);
    seen.editor(editor);
    editor.choose("goals.1.type", 5);
    hand.click(3500, 3600);
    seen.editor(editor);
    editor.choose("goals.1.type", 1);
    hand.click(3500, 3600);
    // An event with every trigger, condition and action.
    editor.choose("mission.addEvent", 0);
    seen.editor(editor);
    int triggers = row(editor, "events.0.when.type").choices().size();
    for (int t = 0; t < triggers; t++) {
      editor.choose("events.0.when.type", t);
      seen.editor(editor);
    }
    editor.choose("mission.addCondition", 0);
    int conditions = row(editor, "events.0.conditions.0.type").choices().size();
    for (int c = 0; c < conditions; c++) {
      editor.choose("events.0.conditions.0.type", c);
      seen.editor(editor);
    }
    editor.choose("mission.addAction", 0);
    int actions = row(editor, "events.0.actions.0.type").choices().size();
    for (int a = 0; a < actions; a++) {
      editor.choose("events.0.actions.0.type", a);
      seen.editor(editor);
      if (row(editor, "events.0.actions.0.type")
          .value()
          .equals(seen.mark("missionAction.explode"))) {
        List<String> targets = row(editor, "mission.pick").choices();
        editor.choose("mission.pick", targets.size() - 1);
        hand.click(3000, 3000);
        seen.editor(editor);
      }
    }
    editor.choose("mission.remove.events.0.conditions.0", 0);
    seen.editor(editor);
    // The texts and names, and the mission's own fields.
    List<String> parts = row(editor, "mission.part").choices();
    editor.choose("mission.part", parts.size() - 1);
    for (String list : List.of("texts", "counters", "flags", "timers")) {
      editor.choose("mission.add." + list, 0);
    }
    seen.editor(editor);
    editor.choose("mission.part", 0);
    seen.editor(editor);
    // A star's limits, on the mission's own page (docs/adr/0070).
    editor.choose("mission.add.stars", 0);
    seen.editor(editor);
    // Saved with its door still to choose, then with it chosen; a broken mission opened.
    editor.saveAsOwn("uppdraget");
    seen.editor(editor);
    editor.choose("mission.part", parts.size() - 2);
    List<String> targets = row(editor, "mission.pick").choices();
    editor.choose("mission.pick", targets.size() - 1);
    hand.click(2200, 1500);
    editor.saveAsOwn("uppdraget");
    seen.editor(editor);
    List<String> files = editor.levels();
    for (int i = 0; i < files.size(); i++) {
      if (files.get(i).contains("uppdrag/trasig.json")) {
        editor.open(i);
        seen.editor(editor);
      }
    }
    home.files.remove("uppdrag/trasig.json");
    // An object the mission names, removed: the pad, the place the first goal reaches.
    editor.choose("mission.part", 1);
    hand.click(4500, 600);
    editor.tool(EditorSession.Tool.SELECT);
    hand.click(4500, 600);
    editor.command(EditorSession.Command.DELETE);
    seen.editor(editor);
    editor.command(EditorSession.Command.UNDO);
    // Taken away, and its mode off: the level as it was for the rest of the walk.
    editor.tool(EditorSession.Tool.MISSION);
    editor.choose("mission.part", 0);
    editor.choose("mission.removeMission", 0);
    seen.editor(editor);
    editor.tool(EditorSession.Tool.SELECT);
    hand.key("Escape");
    editor.choose("modes", 3);
    seen.editor(editor);
  }

  /**
   * The campaign tool (docs/adr/0074): no campaign, a new one, missions added from those there are,
   * one of them a file that cannot be read, what opens a mission, a mission moved and removed, the
   * savings that are refused and the one that is made, a campaign with a mission file missing, a
   * broken campaign opened, and a change not saved.
   */
  private static void walkTheCampaign(Seen seen, EditorSession editor, MemoryHome home) {
    String shipped = GameSessionTest.MISSIONS.get(0);
    home.files.put("uppdrag/trasig.json", "{".getBytes(StandardCharsets.UTF_8));
    home.files.put("kampanjer/trasig.json", "{".getBytes(StandardCharsets.UTF_8));
    home.files.put(
        "kampanjer/saknar.json",
        ("{ \"formatVersion\": 1, \"name\": \"Saknar\", \"description\": \"\", \"missions\": ["
                + " { \"mission\": \""
                + shipped
                + "\", \"after\": [] },"
                + " { \"mission\": \"uppdrag/borta.json\", \"after\": [] } ] }")
            .getBytes(StandardCharsets.UTF_8));
    editor.tool(EditorSession.Tool.CAMPAIGN);
    seen.editor(editor);
    editor.choose("campaignPage.new", 0);
    seen.editor(editor);
    // Every mission there is, added: the game's, the walk's own, and the one that cannot be read.
    while (row(editor, "campaignPage.add").choices().size() > 1) {
      editor.choose("campaignPage.add", 1);
    }
    seen.editor(editor);
    editor.choose("missions.1.after", 0);
    editor.choose("missions.1.up", 0);
    seen.editor(editor);
    editor.choose("missions.0.down", 0);
    // The first removed: the second still names it, and the format refuses the campaign.
    editor.choose("missions.0.remove", 0);
    seen.editor(editor);
    editor.choose("campaignPage.save", 0);
    seen.editor(editor);
    List<String> opening = row(editor, "missions.0.after").choices();
    editor.choose("missions.0.after", opening.size() - 1);
    editor.command(EditorSession.Command.UNDO);
    editor.command(EditorSession.Command.REDO);
    editor.choose("campaignPage.save", 0);
    seen.editor(editor);
    // A new campaign over one with a change; then one whose name is taken, one whose name makes
    // no file, and one whose file cannot be written.
    editor.enter("description", "x");
    editor.choose("campaignPage.new", 0);
    seen.editor(editor);
    editor.choose("campaignPage.new", 0);
    editor.choose("campaignPage.add", 1);
    editor.choose("campaignPage.save", 0);
    seen.editor(editor);
    editor.enter("name", "!?");
    editor.choose("campaignPage.save", 0);
    seen.editor(editor);
    editor.enter("name", "walk");
    home.refused.add("kampanjer/walk.json");
    editor.choose("campaignPage.save", 0);
    seen.editor(editor);
    home.refused.remove("kampanjer/walk.json");
    editor.choose("campaignPage.save", 0);
    // A campaign that names a mission file that is not there, saved all the same; a broken one.
    List<String> files = editor.levels();
    for (String file : List.of("kampanjer/saknar.json", "kampanjer/trasig.json")) {
      for (int i = 0; i < files.size(); i++) {
        if (files.get(i).contains(file)) {
          editor.open(i);
          seen.editor(editor);
        }
      }
    }
    editor.enter("description", "x");
    editor.choose("campaignPage.save", 0);
    seen.editor(editor);
    home.files.remove("uppdrag/trasig.json");
    home.files.remove("kampanjer/trasig.json");
    editor.tool(EditorSession.Tool.SELECT);
  }

  /**
   * The ship tool (docs/adr/0118): the class in hand and changed, a broken own file to start from,
   * an outline the format refuses, saved and flown, the savings that are refused and the one that
   * is made, a corner added and removed, and a new class whose file is taken.
   */
  private static void walkTheShip(Seen seen, EditorSession editor, MemoryHome home) {
    home.files.put("skepp/trasig.json", "{".getBytes(StandardCharsets.UTF_8));
    editor.tool(EditorSession.Tool.SHIP);
    seen.editor(editor);
    editor.enter("hull", "200");
    seen.editor(editor);
    // The broken own file: the change is warned of first, then the file cannot be opened.
    List<String> from = row(editor, "shipPage.from").choices();
    editor.choose("shipPage.from", from.size() - 1);
    seen.editor(editor);
    editor.choose("shipPage.from", from.size() - 1);
    seen.editor(editor);
    // A corner beyond the reach: listed, and neither saved nor flown.
    editor.enter("shape.0.x", "1000");
    seen.editor(editor);
    editor.choose("shipPage.save", 0);
    seen.editor(editor);
    editor.command(EditorSession.Command.TEST_PLAY);
    seen.editor(editor);
    editor.command(EditorSession.Command.UNDO);
    // A name the format refuses, one that makes no file, one of the game's, a file that cannot be
    // written; then saved.
    editor.enter("id", "!?");
    editor.choose("shipPage.save", 0);
    seen.editor(editor);
    editor.enter("id", "--");
    editor.choose("shipPage.save", 0);
    seen.editor(editor);
    editor.enter("id", "fighter");
    editor.choose("shipPage.save", 0);
    seen.editor(editor);
    editor.enter("id", "walk");
    home.refused.add("skepp/walk.json");
    editor.choose("shipPage.save", 0);
    seen.editor(editor);
    home.refused.remove("skepp/walk.json");
    editor.choose("shipPage.save", 0);
    seen.editor(editor);
    editor.choose("shape.0.add", 0);
    editor.choose("shape.1.remove", 0);
    // A new class under a name whose file another has.
    editor.choose("shipPage.new", 0);
    editor.enter("id", "walk");
    editor.choose("shipPage.save", 0);
    seen.editor(editor);
    home.files.remove("skepp/trasig.json");
    home.files.remove("skepp/walk.json");
    editor.tool(EditorSession.Tool.SELECT);
  }

  private static void place(
      Seen seen,
      EditorSession editor,
      EditorHand hand,
      EditorSession.Tool tool,
      double x,
      double y) {
    editor.tool(tool);
    hand.click(x, y);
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
    // Down past the first screenful of values, so that the line of those above shows, and short
    // of going round to the first again: the panel wraps, and holds well over eighty values.
    for (int i = 0; i < 40; i++) {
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
              // Start leaves the key tester, so the tester never shows it held; no action has it.
              "pad.start",
              // No shipped level has a door, so no map's legend names one:
              // RadarAndMapLookTest.aLevelWithADoorHasTheDoorInTheLegendAsALine.
              "map.door",
              // The help lines for a gamepad (docs/adr/0103): HelpLinesTest, in both languages;
              // the walk steers the menus with keys.
              "help.briefing.pad",
              "help.change.pad",
              "help.choose.pad",
              "help.failed.pad",
              "help.pause.pad",
              // The walk's key tester holds a gamepad's button, so its help is the gamepad's.
              "help.keyTest",
              // Thrust or the ability toggled (docs/adr/0103): HoldOrToggleTest, in Swedish.
              "value.toggle",
              // The credits' screen (docs/adr/0103): CreditsTest, in both languages; the walk sees
              // its row in the main menu.
              "credits.title",
              "credits.game",
              "credits.version",
              "credits.build",
              "credits.copyright",
              "credits.font",
              "credits.libraries",
              "credits.sound",
              "credits.freetype",
              // The team modes' setup, display and results (docs/adr/0081): TeamGameTest, in
              // Swedish; the walk plays no team mode.
              "setup.battle",
              "setup.flag",
              "setup.collect",
              "setup.ball",
              "setup.hold",
              "setup.goal",
              "setup.mostPoints",
              "setup.firstToPoints",
              "setup.time",
              "setup.minutes",
              "setup.ships",
              "setup.teams",
              "setup.twoTeams",
              "setup.alone",
              "hud.teamScore",
              "hud.ownScore",
              "hud.timeLeft",
              "hud.timeToPoints",
              "hud.carriesFlag",
              "hud.carriesCrystals",
              "hud.flagHome",
              "hud.flagCarried",
              "hud.flagDropped",
              "hud.flagAway",
              "hud.towsBall",
              "results.teamDraw",
              "results.teamWon",
              "results.botWon",
              "team.red",
              "team.blue",
              // The shipped cannon uses energy, and the fighter has a weapon.
              "weapon.ammo",
              "weapon.none",
              // A ship beyond the soft edge: GameViewTest.
              "hud.outside",
              // A ship of a team match brought back dry: BroughtBackDryShownTest.
              "hud.backDry",
              // The displays of the jump, the shield pulse and the other classes' weapons: the
              // walk flies the fighter with its afterburner. ClassesGameTest shows the bomber's
              // rocket and mines; the rest no test shows yet (docs/adr/0080).
              "hud.jump",
              "hud.shieldPulse",
              "hud.jumpCharging",
              // The jump's seconds left in the strip's chip, as its line (docs/adr/0130).
              "hud.kitSeconds",
              "hud.kitOnly",
              "hud.rounds.mine",
              "hud.rounds.missile",
              "weapon.spreader",
              "weapon.rocket",
              "weapon.missile",
              "weapon.laser",
              // A mother ship near, on the display: the walk meets none; BelagringenTest reads
              // the lines (docs/adr/0084).
              "hud.motherShip",
              "hud.motherCore",
              "hud.motherParts",
              "hud.shieldDown",
              // A player aboard a mother ship: the walk plays no team mode;
              // CrewedMotherShipGameTest reads the lines (docs/adr/0117).
              "hud.helm",
              "hud.gunner",
              // A ship that cannot be played on a player's own level: no walk builds one;
              // TeamClassesGameTest.aClassThatCannotLiftOffAPlayersOwnLevel... reaches it.
              "setup.cannotStart",
              // The player's own levels: GameSessionTest.aPlayersOwnLevelIsOffered... and
              // anOwnLevelThatCannotBeReadIsNamed...
              "setup.ownLevel",
              "notice.ownLevel",
              // The player's own ship classes in the setup and the main menu (docs/adr/0118):
              // EditorShipTest.anOwnShipIsOffered... and ownShipFilesTheGameCannotTake...
              "class.own",
              "notice.ownShip",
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
              // The profile's looks and what unlocks them, in Swedish: LooksTest
              // (docs/adr/0106). The walk makes no profile.
              "profile.shape",
              "profile.flame",
              "profile.explosion",
              "profile.stunts",
              "profile.nextLook",
              "profile.allLooks",
              "look.shape.standard",
              "look.shape.fins",
              "look.shape.spine",
              "look.flame.standard",
              "look.flame.white",
              "look.flame.player",
              "look.explosion.standard",
              "look.explosion.ring",
              "look.explosion.embers",
              // The building block tool's refusals: a save with nothing chosen
              // (EditorBlocksTest), a name with no letter or one too long, and a block that cannot
              // be read; no test shows the last two yet (docs/adr/0106).
              "editor.blockNeedsChoice",
              "editor.blockBadName",
              "editor.blockUnreadable",
              // The colours for red-green and for blue-yellow colour vision:
              // ColourVisionSettingTest.
              "vision.redGreen",
              "vision.blueYellow",
              "colour.mint",
              "colour.yellow",
              "colour.rose",
              "colour.indigo",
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
              // Every wave beaten: WavesGameTest.
              "results.wavesWon",
              // A won mission's stars in its row, a profile's progress and a broken progress
              // file: CampaignGameTest, in both languages.
              "setup.missionStars",
              "profile.progress",
              "notice.progress",
              // A campaign longer than the room beside the setup's rows, and more lines under a
              // menu's rows than the window has room for: SetupFitTest, in Swedish.
              "campaign.above",
              "campaign.below",
              "menu.below",
              "menu.above",
              // More goals than the display has room for, more of a list than the test play's
              // panel has, and an event's name too long for the line of its keys: ListsFitTest,
              // in Swedish.
              "hud.goalsMore",
              "testPlay.more",
              "testPlay.byHandEvent",
              // The walk's matches fly slings; the other stunts' names: AerobaticsGameTest, in
              // Swedish.
              "stunt.nearPass",
              "stunt.lap",
              "stunt.curvedShot",
              "stunt.movingLanding",
              // A defender's shield in directions: the walk's matches fly the fighter;
              // GameViewTest, in Swedish (docs/adr/0114).
              "hud.hullSectors",
              // Since docs/adr/0082 every bot of the game has a name, which the walk's matches
              // show; a bot without one is a setup's or a display's made by a test.
              "setup.bot",
              "hud.playerBot",
              "results.bot",
              // A person without a profile who wins a duel: TournamentGameTest, in Swedish; one who
              // wins a series no test shows, since the walk's series is won by a named bot.
              "results.won",
              "results.wonSeries",
              // A person without a profile who wins a race: the walk's races are won by the racing
              // bot, named; no test shows it since docs/adr/0082.
              "results.raceWon",
              // The ranking's page, the tournament's menus, and their broken files:
              // TournamentGameTest and, for the files, RankingTest and TournamentTest, in Swedish.
              "profiles.ranking",
              "profile.ranking",
              "profile.unranked",
              "notice.ranking",
              "notice.tournament",
              "ranking.title",
              "ranking.header",
              "ranking.empty",
              "ranking.rule",
              "results.tournament",
              "tournament.setupTitle",
              "tournament.botLevel",
              "tournament.entrant",
              "tournament.guest",
              "tournament.guestName",
              "tournament.start",
              "tournament.needTwo",
              "tournament.title",
              "tournament.rules",
              "tournament.keys",
              "tournament.header",
              "tournament.next",
              "tournament.play",
              "tournament.leave",
              "tournament.abandon",
              "tournament.won",
              "tournament.shared",
              "tournament.end"));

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
