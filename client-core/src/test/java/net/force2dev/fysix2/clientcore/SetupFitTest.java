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
            ScreenFit.faults(menu, window[0], window[1]),
            "mission " + (m + 1) + " chosen, in a window of " + window[0] + " by " + window[1]);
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

  /** The faults of a menu's lists, the rows and their values left aside. */
  private static List<String> listFaults(MenuScreen menu, int width, int height) {
    return ScreenFit.faults(menu, width, height).stream()
        .filter(fault -> fault.startsWith("line ") || fault.startsWith("side line "))
        .toList();
  }

  @Test
  @Krav("FX_R10.11")
  void inAWindowTooLowForItsListsTheSetupLeavesLinesOutAndSaysHowManyAndDrawsNoneOverTheHelp() {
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
    // The tutorial's briefing is four lines. With room for two, one is shown and counted.
    List<String> low = game.session.menu(1280, 570).lines();
    assertEquals(2, low.size(), low.toString());
    assertTrue(low.get(0).startsWith("Här lär du dig flyga"), low.toString());
    assertEquals("(3 rader till får inte plats)", low.get(1));
    // The briefing's board, typed to its end, shows its latest lines and counts those above.
    game.select("Starta");
    game.press("Enter");
    for (int f = 0; f < 60 * 20; f++) {
      game.session.frame(1.0 / 60);
    }
    List<String> whole = game.session.menu().lines();
    assertEquals(4, whole.size(), whole.toString());
    List<String> board = game.session.menu(1280, 230).lines();
    assertEquals(
        List.of("(2 rader ovanför)", whole.get(2), whole.get(3)), board, "a board of three lines");
    assertEquals(List.of(), listFaults(game.session.menu(1280, 230), 1280, 230));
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
