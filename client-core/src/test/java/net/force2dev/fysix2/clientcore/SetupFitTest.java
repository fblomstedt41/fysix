package net.force2dev.fysix2.clientcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.force2dev.fysix2.clientcore.api.MenuScreen;
import net.force2dev.fysix2.format.api.FormatVersion;
import net.force2dev.fysix2.format.api.Formats;
import net.force2dev.fysix2.format.api.ProgressDef;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * The setup in the mode Mission fits its window (docs/adr/0070, addendum 2026-12-03): with the
 * campaign the game ships with, and with one far longer than a window holds, nothing of the setup
 * lies outside the window, on the key help or on the text beside it, in the window the game opens
 * with and in the smallest one; the mission chosen is always in view with its stars or its lock,
 * and every mission is seen by moving through the list. Measured as {@link ScreenFit} measures.
 */
class SetupFitTest {

  /** Into the setup, with the mode Mission chosen. */
  private static void toMissions(GameSessionTest.Game game) {
    game.select("Spela");
    game.press("Enter");
    game.select("Läge");
    for (int i = 0; i < 5 && !game.value("Läge").equals("Uppdrag"); i++) {
      game.press("Right");
    }
    assertEquals("Uppdrag", game.value("Läge"));
    game.select("Uppdrag");
  }

  /** The line of the campaign's list that is marked as the mission chosen. */
  private static String chosenLine(MenuScreen menu) {
    List<String> marked = menu.side().stream().filter(line -> line.startsWith("> ")).toList();
    assertEquals(1, marked.size(), "one mission is marked as chosen: " + menu.side());
    return marked.get(0);
  }

  /**
   * Goes through every mission of the setup once, in each window, and returns the lines of the
   * campaign's list seen on the way. Each screen must fit, and the mission chosen be marked.
   */
  private static List<String> walk(GameSessionTest.Game game, int missions) {
    List<String> seen = new ArrayList<>();
    for (int m = 0; m < missions; m++) {
      for (int[] window : ScreenFit.WINDOWS) {
        MenuScreen menu = game.session.menu(window[0], window[1]);
        assertEquals(
            List.of(),
            ScreenFit.faults(menu, window[0], window[1]).stream()
                .filter(fault -> !fault.contains(" was cut: "))
                .toList(),
            "names far longer than the column beside the rows are cut there by design; mission "
                + (m + 1)
                + " chosen, in a window of "
                + window[0]
                + " by "
                + window[1]);
        String chosen = chosenLine(menu);
        assertTrue(chosen.startsWith("> " + (m + 1) + ". "), chosen);
        for (String line : menu.side()) {
          String plain = line.substring(Math.min(2, line.length()));
          if (!seen.contains(plain)) {
            seen.add(plain);
          }
        }
      }
      game.press("Right");
    }
    return seen;
  }

  @Test
  @Krav({"FX_R10.11", "FX_R13.06"})
  void theSetupOfTheShippedCampaignShowsEveryMissionInsideTheWindowAndClearOfTheKeyHelp() {
    MemoryHome home = new MemoryHome();
    ByteArrayOutputStream progress = new ByteArrayOutputStream();
    Formats.writeProgress(
        new ProgressDef(
            FormatVersion.PROGRESS,
            List.of(
                new ProgressDef.Entry("", "missions/ovningen.json", 3),
                new ProgressDef.Entry("", "missions/slungan.json", 1))),
        progress);
    home.files.put("framsteg.json", progress.toByteArray());
    GameSessionTest.Game game =
        new GameSessionTest.Game(
            GameSessionTest.shipped(), InputMapperTest.shipped(), System.getLogger("test"), home);
    toMissions(game);
    List<String> shipped =
        Formats.readCampaign(
                new java.io.ByteArrayInputStream(
                    GameSessionTest.shipped().get(GameSessionTest.SHIPPED_CAMPAIGN)),
                GameSessionTest.SHIPPED_CAMPAIGN)
            .missions()
            .stream()
            .map(entry -> entry.mission())
            .toList();
    assertTrue(shipped.size() >= 11, "the tutorial and ten missions: " + shipped);
    List<String> seen = walk(game, shipped.size());
    // Every mission has its line, the won ones with their stars and the others with their lock.
    assertTrue(seen.contains("1. Övningen  ***"), seen.toString());
    assertTrue(seen.contains("2. Slungan  *··"), seen.toString());
    assertTrue(seen.contains("3. Snålskjuts  ···"), seen.toString());
    assertTrue(seen.contains("4. Budet  låst: vinn först Snålskjuts"), seen.toString());
    for (int m = 1; m <= shipped.size(); m++) {
      String number = m + ". ";
      assertTrue(seen.stream().anyMatch(line -> line.startsWith(number)), number + seen);
    }
    // In the window the game opens with, the whole campaign is in view at once.
    MenuScreen whole = game.session.menu(1280, 720);
    for (int m = 1; m <= shipped.size(); m++) {
      String number = m + ". ";
      assertTrue(
          whole.side().stream().anyMatch(line -> line.startsWith(number, 2)),
          number + whole.side());
    }
  }

  /** How many missions the long campaign has: more than any window holds beside the rows. */
  private static final int LONG = 60;

  /** A campaign of {@link #LONG} missions with long names, each opened by the one before it. */
  private static Map<String, byte[]> longCampaign() {
    Map<String, byte[]> files = new LinkedHashMap<>();
    String mission = new String(MissionGameTest.wonAfterASecond(), StandardCharsets.UTF_8);
    String named = "\"name\": \"Provuppdraget\"";
    assertTrue(mission.contains(named), "the test mission has the name the test replaces");
    StringBuilder campaign =
        new StringBuilder(
            "{ \"formatVersion\": 1, \"name\": \"Den långa vägen genom hela stjärnhimlen och"
                + " tillbaka igen\", \"description\": \""
                + "En beskrivning som är längre än kolumnen bredvid raderna rymmer på tre rader, "
                    .repeat(6)
                + "och som därför kortas.\", \"missions\": [");
    for (int m = 0; m < LONG; m++) {
      String path = path(m);
      files.put(
          path,
          mission.replace(named, "\"name\": \"" + name(m) + "\"").getBytes(StandardCharsets.UTF_8));
      campaign
          .append(m == 0 ? "" : ",")
          .append("{ \"mission\": \"")
          .append(path)
          .append("\", \"after\": [")
          .append(m == 0 ? "" : "\"" + path(m - 1) + "\"")
          .append("] }");
    }
    campaign.append("] }");
    files.put(
        GameSessionTest.SHIPPED_CAMPAIGN, campaign.toString().getBytes(StandardCharsets.UTF_8));
    return files;
  }

  private static String path(int mission) {
    return "missions/lang-" + mission + ".json";
  }

  private static String name(int mission) {
    return "Uppdrag "
        + (mission + 1)
        + " med ett namn som är mycket längre än något som följer med";
  }

  @Test
  @Krav({"FX_R10.11", "FX_R13.06"})
  void everyMissionOfACampaignFarLongerThanTheWindowIsSeenByMovingThroughTheList() {
    MemoryHome home = new MemoryHome();
    ByteArrayOutputStream progress = new ByteArrayOutputStream();
    Formats.writeProgress(
        new ProgressDef(FormatVersion.PROGRESS, List.of(new ProgressDef.Entry("", path(0), 2))),
        progress);
    home.files.put("framsteg.json", progress.toByteArray());
    GameSessionTest.Game game =
        new GameSessionTest.Game(
            longCampaign(), InputMapperTest.shipped(), System.getLogger("test"), home);
    toMissions(game);
    List<String> seen = walk(game, LONG);
    for (int m = 1; m <= LONG; m++) {
      String number = m + ". ";
      assertTrue(seen.stream().anyMatch(line -> line.startsWith(number)), number + seen);
    }
    // The list says how many missions lie outside it, above and below, as the chosen one moves.
    game.select("Uppdrag");
    for (int m = 0; m < LONG / 2; m++) {
      game.press("Right");
    }
    for (int[] window : ScreenFit.WINDOWS) {
      List<String> side = game.session.menu(window[0], window[1]).side();
      int shown = (int) side.stream().filter(line -> line.matches("[> ] \\d+\\. .*")).count();
      int above = count(side, " till ovanför)");
      int below = count(side, " till nedanför)");
      assertTrue(shown >= 5, "the chosen mission and some round it: " + side);
      assertTrue(above > 0 && below > 0, side.toString());
      assertEquals(LONG, above + shown + below, side.toString());
    }
    // The mission's own row says it is locked, or the stars it has, whatever its name's length.
    assertTrue(game.value("Uppdrag").endsWith("(låst)"), game.value("Uppdrag"));
    while (!game.session.menu().side().stream().anyMatch(line -> line.startsWith("> 1. "))) {
      game.press("Left");
    }
    assertTrue(game.value("Uppdrag").endsWith("**·"), game.value("Uppdrag"));
  }

  /**
   * The faults of a menu's lists, the rows and their values left aside. A campaign of the player's
   * own whose names are far longer than the column beside the rows has them cut there by design;
   * the shipped campaign's are whole (ScreenWalkFitTest).
   */
  private static List<String> listFaults(MenuScreen menu, int width, int height) {
    return ScreenFit.faults(menu, width, height).stream()
        .filter(fault -> fault.startsWith("line ") || fault.startsWith("side line "))
        .filter(fault -> !fault.contains(" was cut: "))
        .toList();
  }

  @Test
  @Krav("FX_R10.11")
  void inAWindowTooLowForItsListsTheSetupSaysHowManyLinesStandBelowAndReadsOnToThem() {
    GameSessionTest.Game game =
        new GameSessionTest.Game(
            GameSessionTest.shipped(), InputMapperTest.shipped(), System.getLogger("test"));
    toMissions(game);
    // From the window the game opens with down to one where the rows themselves reach the help,
    // no line of the briefing or the campaign is on the key help or outside the window.
    for (int height = 720; height >= 300; height -= 10) {
      MenuScreen menu = game.session.menu(900, height);
      assertEquals(List.of(), listFaults(menu, 900, height), "a window 900 by " + height);
      assertTrue(
          menu.side().isEmpty() || menu.side().stream().anyMatch(line -> line.startsWith("> ")),
          "what is shown of the campaign has the mission chosen: " + menu.side());
    }
    // The tutorial's briefing is some lines long. With room for two, its first is shown and the
    // rest are counted.
    List<String> all = new ArrayList<>(game.session.menu(1280, 720).lines());
    all.removeIf(String::isEmpty);
    assertTrue(all.size() >= 4, "the whole briefing in the window the game opens with: " + all);
    assertTrue(all.get(all.size() - 1).endsWith("."), "its last line is the text's end: " + all);
    // The lowest window with room for three lines under the rows (since the mission's row of
    // players, docs/adr/0086, a little higher than 570): the briefing's first line, and a line that
    // says how many stand below. Down on the last row reads on to each of them, and Up back
    // (docs/adr/0103, addendum 2026-12-11).
    int lowest = 540;
    while (lowest < 720 && game.session.menu(1280, lowest).lines().size() != 3) {
      lowest += 2;
    }
    MenuScreen low = game.session.menu(1280, lowest);
    assertEquals(List.of("", all.get(0), "(" + (all.size() - 1) + " rader nedanför)"), low.lines());
    List<String> read = new ArrayList<>(List.of(low.lines().get(1)));
    int presses = 0;
    for (; presses < 80 && ScreenFit.below(low) > 0; presses++) {
      game.press("Down");
      low = game.session.menu(1280, lowest);
      if (!low.lines().get(1).equals(read.get(read.size() - 1))) {
        read.add(low.lines().get(1));
      }
    }
    assertEquals(all, read, "every line of the briefing, read on to");
    for (int p = 0; p < presses; p++) {
      game.session.menu(1280, lowest);
      game.press("Up");
    }
    assertEquals(all.get(0), game.session.menu(1280, lowest).lines().get(1), "and back");
    game.session.menu(1280, 720);
    // The briefing's board, typed to its end, shows its latest lines and counts those above; Up
    // reads back to its first.
    game.select("Starta");
    game.press("Enter");
    for (int f = 0; f < 60 * 20; f++) {
      game.session.frame(1.0 / 60);
    }
    List<String> whole = game.session.menu().lines();
    assertTrue(whole.size() >= 4, whole.toString());
    // The lowest window with room for a board of three lines (since the cockpit look's taller
    // title and rows, docs/adr/0125, a little higher than 230).
    int boardHeight = 200;
    while (boardHeight < 400 && game.session.menu(1280, boardHeight).lines().size() != 3) {
      boardHeight += 2;
    }
    List<String> board = game.session.menu(1280, boardHeight).lines();
    assertEquals(
        List.of("(" + (whole.size() - 1) + " rader ovanför)", whole.get(whole.size() - 1), ""),
        board,
        "a board of three lines");
    for (int p = 0; p < whole.size() - 1; p++) {
      game.session.menu(1280, boardHeight);
      game.press("Up");
    }
    assertEquals(
        List.of("", whole.get(0), "(" + (whole.size() - 1) + " rader nedanför)"),
        game.session.menu(1280, boardHeight).lines(),
        "read back to the first line");
    // In the smallest window the board holds the whole briefing: the setup may count lines it
    // leaves out, but before the mission starts the player has been shown every word.
    assertEquals(whole, game.session.menu(1024, 640).lines(), "the whole briefing on the board");
    assertEquals(List.of(), listFaults(game.session.menu(1280, boardHeight), 1280, boardHeight));
  }

  /** The file a tester copies into the game's folder to have every mission open. */
  private static final String ALL_OPEN = "tools/playtest/framsteg-alla-oppna.json";

  @Test
  @Krav({"FX_R10.07", "FX_R10.11"})
  void withTheTestersProgressFileEveryShippedMissionStartsAndItsBriefingIsOnTheBoardWhole()
      throws java.io.IOException {
    byte[] progress =
        java.nio.file.Files.readAllBytes(
            java.nio.file.Path.of(System.getProperty("fysix.assets")).resolveSibling(ALL_OPEN));
    net.force2dev.fysix2.format.api.CampaignDef campaign =
        Formats.readCampaign(
            new java.io.ByteArrayInputStream(
                GameSessionTest.shipped().get(GameSessionTest.SHIPPED_CAMPAIGN)),
            GameSessionTest.SHIPPED_CAMPAIGN);
    // The file names every mission of the shipped campaign, so that none is left locked.
    List<String> named = new ArrayList<>();
    for (ProgressDef.Entry entry :
        Formats.readProgress(new java.io.ByteArrayInputStream(progress), ALL_OPEN).won()) {
      assertEquals("", entry.player(), "for the player without a profile");
      named.add(entry.mission());
    }
    List<String> shipped = new ArrayList<>();
    campaign.missions().forEach(entry -> shipped.add(entry.mission()));
    assertEquals(shipped, named);
    MemoryHome home = new MemoryHome();
    home.files.put("framsteg.json", progress);
    GameSessionTest.Game game =
        new GameSessionTest.Game(
            GameSessionTest.shipped(), InputMapperTest.shipped(), System.getLogger("test"), home);
    toMissions(game);
    for (int m = 0; m < shipped.size(); m++) {
      String path = shipped.get(m);
      net.force2dev.fysix2.format.api.MissionDef mission =
          Formats.readMission(new java.io.ByteArrayInputStream(ClientFixtures.asset(path)), path);
      // The row has the mission's name and the stars of the tester's file.
      assertTrue(game.value("Uppdrag").startsWith(mission.name()), game.value("Uppdrag"));
      assertTrue(MissionMenusTest.row(game, "Starta").enabled(), mission.name() + " is open");
      game.select("Starta");
      game.press("Enter");
      // The briefing is typed out on the board; a minute is more than the longest takes.
      for (int f = 0; f < 60 * 60; f++) {
        game.session.frame(1.0 / 60);
      }
      List<String> whole = game.session.menu().lines();
      assertEquals(
          mission.briefing().replaceAll("\\s+", " ").trim(),
          String.join(" ", whole).replaceAll("\\s+", " ").trim(),
          path + ": every word of the briefing is on the board");
      for (int[] window : ScreenFit.WINDOWS) {
        MenuScreen menu = game.session.menu(window[0], window[1]);
        String where = path + " in a window of " + window[0] + " by " + window[1];
        assertEquals(List.of(), ScreenFit.faults(menu, window[0], window[1]), where);
        assertEquals(whole, menu.lines(), where + ": no line of the briefing is left out");
      }
      game.press("Escape");
      game.select("Uppdrag");
      game.press("Right");
    }
  }

  /** The number a line such as "(12 till nedanför)" gives; 0 when the list has no such line. */
  private static int count(List<String> side, String ending) {
    for (String line : side) {
      if (line.endsWith(ending)) {
        return Integer.parseInt(line.replaceAll("\\D", ""));
      }
    }
    return 0;
  }
}
