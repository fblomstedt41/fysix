package net.force2dev.fysix2.clientcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import net.force2dev.fysix2.clientcore.api.GamePane;
import net.force2dev.fysix2.clientcore.api.HudBlock;
import net.force2dev.fysix2.clientcore.api.MenuRow;
import net.force2dev.fysix2.clientcore.api.Sound;
import net.force2dev.fysix2.format.api.FormatVersion;
import net.force2dev.fysix2.format.api.Formats;
import net.force2dev.fysix2.format.api.MissionDef;
import net.force2dev.fysix2.format.api.ProfilesDef;
import net.force2dev.fysix2.format.api.ProgressDef;
import net.force2dev.fysix2.format.api.SettingsDef;
import net.force2dev.fysix2.testkit.TestFiles;

/**
 * A campaign of five missions made for the tests of the board (FX_R10.07) and of the lock
 * (FX_R10.11), and the hands that play it through the game's menus.
 *
 * <p>Every mission has a name, a briefing, two texts and two summaries of its own, so that a text
 * of one mission shown for another is seen. The second text is shown twice: a second time while it
 * stands whole, as a shipped mission shows its text again when the same thing happens again. Each
 * mission is flown on the test level, lasts four and a half seconds, and is won at the levels of
 * difficulty easy and medium and lost at hard: the one who plays chooses the end in the setup, and
 * the same file gives both.
 *
 * <p>The campaign's order is neither the names' nor the files': Första, Andra, Tredje, Fria, Sista.
 * Första and Fria are open from the start; Första opens Andra; Första and Andra together open
 * Tredje; Andra opens Sista as well.
 */
final class CampaignKit {

  /** One mission of the campaign: its file, its name and the missions that open it. */
  record Entry(String file, String name, List<String> after) {

    String briefing() {
      return "Genomgång för " + name + ": flyg mot utkiken och håll dig borta från klotet.";
    }

    /** The text shown at the start. */
    String firstText() {
      return name + ": mot utkiken nu.";
    }

    /** The text shown a second and a half in, in the first one's place. */
    String secondText() {
      return name + ": klotet drar, håll emot.";
    }

    String summaryWon() {
      return name + " är vunnet. Utkiken är nådd och klotet fick vänta.";
    }

    String summaryLost() {
      return name + " gick förlorat. Klotet tog skeppet den här gången.";
    }

    /** The one goal's text, as the display and the results list it while it is pending. */
    String goalLine() {
      return "[ ] Nå utkiken i " + name;
    }
  }

  static final Entry FORSTA = new Entry("missions/prov.json", "Första", List.of());
  static final Entry ANDRA =
      new Entry("missions/andra.json", "Andra", List.of("missions/prov.json"));
  static final Entry TREDJE =
      new Entry(
          "missions/tredje.json", "Tredje", List.of("missions/prov.json", "missions/andra.json"));
  static final Entry FRIA = new Entry("missions/fria.json", "Fria", List.of());
  static final Entry SISTA =
      new Entry("missions/sista.json", "Sista", List.of("missions/andra.json"));

  /** The campaign's missions, in its order. */
  static final List<Entry> MISSIONS = List.of(FORSTA, ANDRA, TREDJE, FRIA, SISTA);

  /** When the second text is shown, in seconds of the mission. */
  static final double SECOND_TEXT_AT = 1.5;

  /**
   * When the second text is shown again, in seconds of the mission: after it has stood whole for a
   * while, and in time to be typed out whole again before the end.
   */
  static final double AGAIN_AT = 3.0;

  /** When the mission ends, in seconds of the mission. */
  static final double ENDS_AT = 4.5;

  private CampaignKit() {}

  static Entry entry(String name) {
    return MISSIONS.stream().filter(m -> m.name().equals(name)).findFirst().orElseThrow();
  }

  private static MissionDef.Event at(
      String id, double seconds, String difficulty, MissionDef.Action action) {
    return new MissionDef.Event(
        id,
        new MissionDef.Trigger(MissionDef.Trigger.TIME, "", "", "", seconds, ""),
        difficulty.isEmpty()
            ? List.of()
            : List.of(
                new MissionDef.Condition(MissionDef.Condition.DIFFICULTY, difficulty, "", "", 0)),
        List.of(action),
        false,
        0);
  }

  private static MissionDef.Action action(String type, String name, String option) {
    return new MissionDef.Action(type, name, "", option, 0, 0, 0, 0);
  }

  private static byte[] mission(Entry entry) {
    MissionDef.Goal reach =
        new MissionDef.Goal(
            "utkiken",
            MissionDef.Goal.REACH,
            "Nå utkiken i " + entry.name(),
            true,
            false,
            0,
            0,
            "utkiken",
            List.of(),
            "",
            0,
            0,
            0,
            false,
            0,
            0,
            "",
            "",
            0,
            0,
            0);
    List<MissionDef.Event> events =
        List.of(
            new MissionDef.Event(
                "början",
                new MissionDef.Trigger(MissionDef.Trigger.START, "", "", "", 0, ""),
                List.of(),
                List.of(action(MissionDef.Action.TEXT, "ett", "")),
                false,
                0),
            at("sedan", SECOND_TEXT_AT, "", action(MissionDef.Action.TEXT, "två", "")),
            at("igen", AGAIN_AT, "", action(MissionDef.Action.TEXT, "två", "")),
            at("lätt", ENDS_AT, MissionDef.EASY, action(MissionDef.Action.END, "", "won")),
            at("medel", ENDS_AT, MissionDef.MEDIUM, action(MissionDef.Action.END, "", "won")),
            at("svår", ENDS_AT, MissionDef.HARD, action(MissionDef.Action.END, "", "lost")));
    MissionDef def =
        new MissionDef(
            FormatVersion.MISSION,
            entry.name(),
            "levels/uppdragsprov.json",
            entry.briefing(),
            new MissionDef.Start("fighter", "afterburner", List.of(), 3),
            0,
            List.of(),
            List.of(),
            List.of(),
            List.of(
                new MissionDef.Text("ett", entry.firstText()),
                new MissionDef.Text("två", entry.secondText())),
            List.of(reach),
            events,
            List.of(
                new MissionDef.Star(0, 0, 0),
                new MissionDef.Star(60, 0, 0),
                new MissionDef.Star(0.5, 0, 0)),
            entry.summaryWon(),
            entry.summaryLost());
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    Formats.writeMission(def, out);
    return out.toByteArray();
  }

  /** The files of the campaign: its own, and each mission's. */
  static Map<String, byte[]> files() {
    Map<String, byte[]> files = new LinkedHashMap<>();
    StringBuilder campaign =
        new StringBuilder(
            "{ \"formatVersion\": 1, \"name\": \"Fem uppdrag\", \"description\": \"\","
                + " \"missions\": [");
    for (Entry entry : MISSIONS) {
      files.put(entry.file(), mission(entry));
      List<String> after = new ArrayList<>();
      for (String file : entry.after()) {
        after.add("\"" + file + "\"");
      }
      campaign
          .append(entry.equals(MISSIONS.get(0)) ? "" : ",")
          .append(" { \"mission\": \"")
          .append(entry.file())
          .append("\", \"after\": [")
          .append(String.join(", ", after))
          .append("] }");
    }
    campaign.append(" ] }");
    files.put(TestFiles.CAMPAIGN, campaign.toString().getBytes(StandardCharsets.UTF_8));
    return files;
  }

  /** A game of the campaign, with its sounds on a port the test reads. */
  static GameSessionTest.Game game(MemoryHome home, AudioTest.Recorder port) {
    return new GameSessionTest.Game(
        files(), InputMapperTest.shipped(), System.getLogger("test"), home, port);
  }

  /** Puts profiles of these names among the player's files, with the keys of the first seat. */
  static void profiles(MemoryHome home, String... names) {
    SettingsDef shipped = InputMapperTest.shipped();
    List<ProfilesDef.Profile> profiles = new ArrayList<>();
    for (String name : names) {
      profiles.add(
          new ProfilesDef.Profile(name, "red", shipped.players().get(0), ProfilesDef.Stats.NONE));
    }
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    Formats.writeProfiles(new ProfilesDef(FormatVersion.PROFILES, profiles), out);
    home.files.put("profiler.json", out.toByteArray());
  }

  /** The wins the player's files hold, in the file's order; none when there is no file. */
  static List<ProgressDef.Entry> saved(MemoryHome home) {
    byte[] file = home.files.get("framsteg.json");
    return file == null
        ? List.of()
        : Formats.readProgress(new ByteArrayInputStream(file), "framsteg.json").won();
  }

  // ---- The hands

  /** From the main menu into the setup, with the mode Mission chosen. */
  static void toMissions(GameSessionTest.Game game) {
    assertEquals("Fysix 2", game.menu().title());
    game.select("Spela");
    game.press("Enter");
    game.select("Läge");
    // The setup keeps the mode chosen before.
    for (int i = 0; i < 5 && !game.value("Läge").equals("Uppdrag"); i++) {
      game.press("Right");
    }
    assertEquals("Uppdrag", game.value("Läge"));
  }

  /** Seats a profile at the first seat, by its name; an empty name seats the player without one. */
  static void seat(GameSessionTest.Game game, String profile) {
    // The seat's choices: a person without a profile, then each profile, then others.
    game.selectNth("Spelare 1", 1);
    for (int i = 0; i < 4 && !game.value("Spelare 1").equals("människa"); i++) {
      game.press("Left");
    }
    assertEquals("människa", game.value("Spelare 1"));
    for (int i = 0; i < 4 && !profile.isEmpty() && !game.value("Spelare 1").equals(profile); i++) {
      game.press("Right");
    }
    assertEquals(profile.isEmpty() ? "människa" : profile, game.value("Spelare 1"));
  }

  /** Chooses a mission in the setup's row; the row goes through the campaign in its order. */
  static void choose(GameSessionTest.Game game, Entry mission) {
    game.select("Uppdrag");
    for (int i = 0; i < MISSIONS.size() && !game.value("Uppdrag").startsWith(mission.name()); i++) {
      game.press("Right");
    }
    assertTrue(game.value("Uppdrag").startsWith(mission.name()), game.value("Uppdrag"));
  }

  /** Chooses the level of difficulty: the mission is won at medium and lost at hard. */
  static void difficulty(GameSessionTest.Game game, boolean won) {
    String wanted = won ? "medel" : "svår";
    game.select("Svårighetsgrad");
    for (int i = 0; i < 3 && !game.value("Svårighetsgrad").equals(wanted); i++) {
      game.press("Right");
    }
    assertEquals(wanted, game.value("Svårighetsgrad"));
  }

  static MenuRow row(GameSessionTest.Game game, String label) {
    return game.menu().rows().stream()
        .filter(r -> r.label().equals(label))
        .findFirst()
        .orElseThrow(() -> new AssertionError("no row " + label + " in " + game.menu().rows()));
  }

  /**
   * The rows of the menu shown, each as its label, with its value after a colon when it has one.
   */
  static List<String> rows(GameSessionTest.Game game) {
    return game.menu().rows().stream()
        .map(r -> r.value().isEmpty() ? r.label() : r.label() + ": " + r.value())
        .toList();
  }

  /** The lines of the player's display. */
  static List<String> hud(GameSessionTest.Game game) {
    List<String> lines = new ArrayList<>();
    for (GamePane pane : game.session.panes(1280, 720)) {
      for (HudBlock block : pane.hud()) {
        lines.addAll(block.lines());
      }
    }
    return lines;
  }

  /** The mission's text as far as the display has typed it: its line without the mark. */
  static String displayText(GameSessionTest.Game game) {
    return hud(game).stream()
        .filter(line -> line.startsWith("> "))
        .map(line -> line.substring(2))
        .findFirst()
        .orElse("");
  }

  /** What stands on the briefing's board: the screen's lines put together. */
  static String briefingBoard(GameSessionTest.Game game) {
    return String.join(" ", game.menu().lines()).trim();
  }

  /**
   * What stands on the results' board: their lines above the table of the players, whose header
   * names the shots first. The board has no line of its own until its first character is typed.
   */
  static String resultsBoard(GameSessionTest.Game game) {
    List<String> lines = game.menu().lines();
    int table = 0;
    while (!lines.get(table).stripLeading().startsWith("skott")) {
      table++;
    }
    return String.join(" ", lines.subList(0, table)).trim();
  }

  // ---- A text typed out (FX_R10.07)

  static int typeSounds(AudioTest.Recorder port) {
    return (int) port.played().stream().filter(s -> s == Sound.TYPE).count();
  }

  private static int characters(String text) {
    return (int) text.chars().filter(c -> !Character.isWhitespace(c)).count();
  }

  /**
   * Follows a text from the moment a board was given it until it stands whole, frame by frame, and
   * asserts the requirement's three words of it: it is this text and no other; it comes character
   * by character, from its first, never more than one in a frame; and each character that comes is
   * heard as one typing sound, with no such sound in a frame where none came. Once whole it stands
   * as it is for a third of a second, in silence.
   *
   * @param port the game's sounds; cleared by the caller when the board had nothing to type, before
   *     the board was given the text
   * @param shown reads the board
   * @param text the text the board should type
   * @param what what the board is, for a failure's message
   */
  static void assertTypedOut(
      GameSessionTest.Game game,
      AudioTest.Recorder port,
      Supplier<String> shown,
      String text,
      String what) {
    String now = shown.get();
    assertTrue(
        text.startsWith(now) && now.length() <= 2,
        what + " is typed from its first character, not shown at once: \"" + now + "\"");
    assertEquals(characters(now), typeSounds(port), what + ": a sound for each character so far");
    int frames = 0;
    // At the board's pace of 40 characters a second, with a second to spare.
    int most = (int) (text.length() / 40.0 * 60) + 60;
    while (!now.equals(text)) {
      assertTrue(
          frames++ < most, what + " is not whole after " + most + " frames: \"" + now + "\"");
      game.session.frame(GameSessionTest.FRAME);
      String next = shown.get();
      assertTrue(
          text.startsWith(next) && next.length() >= now.length(),
          what + " goes on as \"" + text + "\": \"" + next + "\" after \"" + now + "\"");
      assertTrue(
          characters(next) - characters(now) <= 1,
          what + " comes a character at a time: \"" + next + "\" after \"" + now + "\"");
      assertEquals(
          characters(next),
          typeSounds(port),
          what + ": one typing sound for each character that has come, at \"" + next + "\"");
      now = next;
    }
    for (int f = 0; f < 20; f++) {
      game.session.frame(GameSessionTest.FRAME);
      assertEquals(text, shown.get(), what + " stands whole");
      assertEquals(
          characters(text), typeSounds(port), what + ": no typing sound once it stands whole");
    }
  }

  /**
   * The setup's start row is chosen: the briefing of the mission comes on a screen of its own,
   * typed out, and its one row starts the mission.
   */
  static void throughTheBriefing(
      GameSessionTest.Game game, AudioTest.Recorder port, Entry mission) {
    assertEquals("Genomgång: " + mission.name(), game.menu().title());
    assertEquals(List.of("Starta uppdraget"), rows(game));
    assertTypedOut(game, port, () -> briefingBoard(game), mission.briefing(), "the briefing");
    port.calls.clear();
    game.press("Enter");
    assertTheMissionIsOn(game);
  }

  static void assertTheMissionIsOn(GameSessionTest.Game game) {
    assertNull(game.menu(), "no menu over the mission");
    assertTrue(game.session.matchVisible());
    assertTrue(
        game.session.view().mission().seconds() < 0.1,
        "the mission is at its start: " + game.session.view().mission().seconds());
  }

  /**
   * Flies a mission that has just started to its results with the hands off, and asserts its two
   * texts on the display, the second of them shown again, and its summary on the results' board,
   * each typed out.
   *
   * @param port the game's sounds, cleared since the mission started
   */
  static void flyToTheResults(
      GameSessionTest.Game game, AudioTest.Recorder port, Entry mission, boolean won) {
    assertTypedOut(game, port, () -> displayText(game), mission.firstText(), "the first text");
    assertTrue(hud(game).contains(mission.goalLine()), "the mission flown: " + hud(game));
    // Until the second text comes the first one stands, in silence.
    port.calls.clear();
    while (game.session.view().mission().seconds() < SECOND_TEXT_AT - 0.02) {
      game.session.frame(GameSessionTest.FRAME);
      assertEquals(mission.firstText(), displayText(game));
      assertEquals(0, typeSounds(port), "no typing sound while nothing is typed");
    }
    game.session.frame(GameSessionTest.FRAME);
    game.session.frame(GameSessionTest.FRAME);
    assertNotEquals(mission.firstText(), displayText(game), "the second text takes its place");
    assertTypedOut(game, port, () -> displayText(game), mission.secondText(), "the second text");
    // Until it is shown again it stands, in silence.
    port.calls.clear();
    while (game.session.view().mission().seconds() < AGAIN_AT - 0.02) {
      game.session.frame(GameSessionTest.FRAME);
      assertEquals(mission.secondText(), displayText(game));
      assertEquals(0, typeSounds(port), "no typing sound while nothing is typed");
    }
    // The same text shown again while the display holds it whole is a new showing: it is typed
    // again from its first character, each character heard (docs/adr/0070, the fourth audit).
    game.session.frame(GameSessionTest.FRAME);
    game.session.frame(GameSessionTest.FRAME);
    assertTypedOut(
        game, port, () -> displayText(game), mission.secondText(), "the second text shown again");
    // To the end, and on to the results: nothing is typed, and nothing sounds as if it were.
    port.calls.clear();
    for (int f = 0; f < 60 * 6 && game.menu() == null; f++) {
      game.session.frame(GameSessionTest.FRAME);
      if (game.menu() == null) {
        assertEquals(mission.secondText(), displayText(game));
        assertEquals(0, typeSounds(port), "no typing sound while nothing is typed");
      }
    }
    assertNotNull(game.menu(), "the mission ended");
    assertEquals(
        mission.name() + (won ? ": uppdraget klart" : ": uppdraget misslyckades"),
        game.menu().title());
    assertTypedOut(
        game,
        port,
        () -> resultsBoard(game),
        won ? mission.summaryWon() : mission.summaryLost(),
        "the summary");
    port.calls.clear();
    // The results take no keys for their first moment.
    for (int f = 0; f < 100; f++) {
      game.session.frame(GameSessionTest.FRAME);
    }
  }
}
