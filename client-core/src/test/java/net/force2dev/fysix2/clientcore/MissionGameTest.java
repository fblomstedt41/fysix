package net.force2dev.fysix2.clientcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.clientcore.api.DrawList;
import net.force2dev.fysix2.clientcore.api.GamePane;
import net.force2dev.fysix2.clientcore.api.HudBlock;
import net.force2dev.fysix2.clientcore.api.Palette;
import net.force2dev.fysix2.clientcore.api.Sound;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * The mode Mission in the game (FX_R09.01.03, docs/adr/0067): chosen in the setup with its level of
 * difficulty and its briefing, played with its goals on the display, marked in the world and on the
 * radar, its texts shown and its camera moved, and ended with its results.
 */
class MissionGameTest {

  /** Into the setup, with the mode Mission chosen. */
  private static GameSessionTest.Game toMission() {
    GameSessionTest.Game game = new GameSessionTest.Game();
    game.press("Enter");
    game.select("Läge");
    for (int i = 0; i < 4; i++) {
      game.press("Right");
    }
    return game;
  }

  private static List<String> hud(GameSessionTest.Game game) {
    List<String> lines = new ArrayList<>();
    for (GamePane pane : game.session.panes(1280, 720)) {
      for (HudBlock block : pane.hud()) {
        lines.addAll(block.lines());
      }
    }
    return lines;
  }

  @Test
  @Krav({"FX_R09.01.03", "FX_R16.04"})
  void aMissionIsChosenInTheSetupWithItsDifficultyAndBriefing() {
    GameSessionTest.Game game = toMission();
    assertEquals("Uppdrag", game.value("Läge"));
    assertEquals("Uppdrag", game.menu().title());
    assertEquals("Provuppdraget", game.value("Uppdrag"));
    assertTrue(
        String.join(" ", game.menu().lines()).contains("Tre kristaller ligger utspridda"),
        game.menu().lines().toString());
    game.select("Svårighetsgrad");
    List<String> levels = new ArrayList<>();
    for (int i = 0; i < 3; i++) {
      levels.add(game.value("Svårighetsgrad"));
      game.press("Right");
    }
    assertEquals(List.of("medel", "svår", "lätt"), levels);
    // One player flies it, with what the mission gives: the second seat has nothing to choose.
    assertEquals("", game.value("Spelare 2"));
  }

  @Test
  @Krav({"FX_R09.01.03", "FX_R10.08", "FX_R10.04.20", "FX_R10.04.21", "FX_R10.04.31", "FX_R08.13"})
  void theGoalsAreShownListedMarkedAndTheMissionsTextAndCameraAreCarriedOut() {
    GameSessionTest.Game game = toMission();
    game.select("Starta");
    game.press("Enter");
    // Through the briefing (FX_R10.07).
    game.press("Enter");
    assertTrue(game.session.matchVisible());
    // The first text is typed out on the display in a second and a half (FX_R10.07).
    for (int f = 0; f < 100; f++) {
      game.session.frame(GameSessionTest.FRAME);
    }
    List<String> shown = hud(game);
    assertTrue(
        shown.contains("> Hämta de tre kristallerna och landa med dem på hemmaplattan."),
        "the mission's first text: " + shown);
    assertTrue(
        shown.contains("[ ] Landa med tre kristaller på hemmaplattan (0/3)"),
        "a required goal and how far it has come: " + shown);
    assertTrue(
        shown.contains("( ) Skjut inte på bränslelagret (valfritt)"), "an optional goal: " + shown);
    assertFalse(
        shown.stream().anyMatch(line -> line.contains("stenblocket")),
        "the hidden goal is not listed: " + shown);
    assertTrue(
        shown.stream().anyMatch(line -> line.startsWith("Liv 3   Tid kvar ")), shown.toString());
    GamePane pane = game.session.panes(1280, 720).get(0);
    // What the player reads (docs/adr/0130): the lives as ships after the name, the time left as
    // a headline of the goal box, and the goals each after its mark.
    String name = pane.hud().get(0).lines().get(0).strip().toUpperCase(java.util.Locale.ROOT);
    assertEquals(3, game.session.view().status(0).lives());
    assertEquals(3, DrawnDisplay.lives(pane, name), "the lives drawn");
    List<String> box = DrawnDisplay.box(pane);
    assertEquals(
        1, box.stream().filter(r -> r.matches("Tid kvar \\d+ s")).count(), "the time: " + box);
    // The time left the box shows is the match's, to the whole second.
    assertTimeLeft(game, box, "Tid kvar (\\d+) s");
    List<String> goals = DrawnDisplay.goals(pane);
    assertEquals(
        List.of(
            "[ ] Landa med tre kristaller på hemmaplattan (0/3)",
            "( ) Skjut inte på bränslelagret"),
        goals.subList(0, 2),
        "the first goals in the box: " + goals);
    assertFalse(
        goals.stream().anyMatch(goal -> goal.contains("stenblocket")),
        "the hidden goal is not in the box: " + goals);
    // The camera is at the middle of the field for three seconds: the planet in the middle of the
    // picture, and the goals ringed in the world and dotted on the radar.
    List<DrawList.Disc> rings = new ArrayList<>();
    for (DrawList.Shape shape : pane.scene().shapes()) {
      if (shape instanceof DrawList.Disc disc
          && disc.colour() == Palette.YELLOW
          && !disc.filled()) {
        rings.add(disc);
      }
    }
    assertTrue(rings.size() >= 4, "the three crystals and the pad: " + rings.size());
    long dots =
        pane.overlay().shapes().stream()
            .filter(s -> s instanceof DrawList.Dot dot && dot.colour() == Palette.YELLOW)
            .count();
    assertTrue(dots >= 4, "on the radar: " + dots);
    // With the camera on the planet, the pad lies off the picture to the left.
    assertTrue(rings.stream().anyMatch(r -> r.x() < 0), "the pad, off to the left");
    for (int f = 0; f < 60 * 4; f++) {
      game.session.frame(GameSessionTest.FRAME);
    }
    // Back with the player at the pad: its ring is in the picture now.
    GamePane after = game.session.panes(1280, 720).get(0);
    assertTrue(
        after.scene().shapes().stream()
            .anyMatch(
                s ->
                    s instanceof DrawList.Disc disc
                        && disc.colour() == Palette.YELLOW
                        && disc.x() > 0
                        && disc.x() < 640
                        && disc.y() >= 0
                        && disc.y() < 360),
        "the pad's ring in the picture, low on the left, once the camera has come back");
  }

  @Test
  @Krav({"FX_R08.02", "FX_R08.14"})
  void anArrowAtTheEdgePointsTowardTheMissionsNearestGoalOutsideThePicture() {
    GameSessionTest.Game game = toMission();
    game.select("Starta");
    game.press("Enter");
    game.press("Enter");
    for (int f = 0; f < 100; f++) {
      game.session.frame(GameSessionTest.FRAME);
    }
    // The mission's camera is on the planet; the pad the ship stands on, the goal nearest it, lies
    // off the picture to the left: a yellow arrow at the left edge points to it.
    GamePane pane = game.session.panes(1280, 720).get(0);
    List<DrawList.Polyline> arrows = new ArrayList<>();
    for (DrawList.Shape shape : pane.overlay().shapes()) {
      if (shape instanceof DrawList.Polyline line
          && line.closed()
          && line.size() == 3
          && line.colour() == Palette.YELLOW) {
        arrows.add(line);
      }
    }
    assertEquals(1, arrows.size(), "one arrow to the goal");
    DrawList.Polyline arrow = arrows.get(0);
    assertTrue(arrow.x(0) < pane.width() * 0.25, "at the left: " + arrow.x(0));
    assertTrue(arrow.x(0) < (arrow.x(1) + arrow.x(2)) / 2, "pointing left");
  }

  @Test
  @Krav("FX_R02.13")
  void aPauseStopsTheMissionsTextBeingTypedOut() {
    GameSessionTest.Game game = toMission();
    game.select("Starta");
    game.press("Enter");
    game.press("Enter");
    for (int f = 0; f < 30; f++) {
      game.session.frame(GameSessionTest.FRAME);
    }
    String before = missionLine(game);
    assertTrue(before.length() > 4, "partly typed: " + before);
    game.press("Escape");
    for (int f = 0; f < 120; f++) {
      game.session.frame(GameSessionTest.FRAME);
    }
    game.press("Escape");
    assertTrue(game.session.matchVisible());
    // The press that ends the pause plays that frame: a letter at most, not two seconds' worth.
    String after = missionLine(game);
    assertTrue(
        after.startsWith(before) && after.length() <= before.length() + 1,
        "nothing typed in two seconds of pause: " + before + " | " + after);
    for (int f = 0; f < 30; f++) {
      game.session.frame(GameSessionTest.FRAME);
    }
    assertTrue(missionLine(game).length() > before.length(), "and it goes on after the pause");
  }

  /**
   * The seconds left a row of the goal box shows are the match's, rounded to the whole second (the
   * requirements auditor's round 5, F10 and F11).
   *
   * @param row the row, with the seconds as its first group
   */
  static void assertTimeLeft(GameSessionTest.Game game, List<String> box, String row) {
    double left = game.session.view().match().secondsLeft();
    java.util.regex.Pattern time = java.util.regex.Pattern.compile(row);
    List<Integer> shown = new java.util.ArrayList<>();
    for (String r : box) {
      java.util.regex.Matcher m = time.matcher(r);
      if (m.matches()) {
        shown.add(Integer.parseInt(m.group(1)));
      }
    }
    assertEquals(1, shown.size(), "one time in " + box);
    assertTrue(
        Math.abs(shown.get(0) - left) <= 0.5 + 1e-9,
        "the box shows " + shown.get(0) + " s, the match has " + left + " s left: " + box);
  }

  /** The lines of the display that start with the mission's text mark, "> ". */
  private static String missionLine(GameSessionTest.Game game) {
    return hud(game).stream().filter(line -> line.startsWith("> ")).findFirst().orElse("");
  }

  @Test
  @Krav("FX_R10.07")
  void theBriefingIsTypedOutOnTheBoardWithASoundAndTheMissionStartsFromIt() {
    AudioTest.Recorder port = new AudioTest.Recorder();
    GameSessionTest.Game game =
        new GameSessionTest.Game(
            java.util.Map.of(),
            InputMapperTest.shipped(),
            System.getLogger("test"),
            new MemoryHome(),
            port);
    game.press("Enter");
    game.select("Läge");
    for (int i = 0; i < 4; i++) {
      game.press("Right");
    }
    game.select("Starta");
    game.press("Enter");
    assertEquals("Genomgång: Provuppdraget", game.menu().title(), "the briefing's board");
    assertEquals("Starta uppdraget", game.selected());
    String briefing =
        "Tre kristaller ligger utspridda runt klotet. Hämta dem och landa med dem på hemmaplattan.";
    // At 40 characters a second, a few frames type the first few characters.
    for (int f = 0; f < 3; f++) {
      game.session.frame(GameSessionTest.FRAME);
    }
    String first = String.join(" ", game.menu().lines()).trim();
    assertTrue(
        !first.isEmpty() && first.length() < 5 && briefing.startsWith(first), "typed: " + first);
    assertTrue(port.played().contains(Sound.TYPE), "each character is heard: " + port.played());
    int clicks = (int) port.played().stream().filter(s -> s == Sound.TYPE).count();
    for (int f = 0; f < 60; f++) {
      game.session.frame(GameSessionTest.FRAME);
    }
    String later = String.join(" ", game.menu().lines()).trim();
    assertTrue(
        later.length() > 30 && later.length() < 60 && briefing.startsWith(later),
        "typed: " + later);
    assertTrue(
        port.played().stream().filter(s -> s == Sound.TYPE).count() > clicks + 25,
        "a sound as each character comes");
    for (int f = 0; f < 60 * 5; f++) {
      game.session.frame(GameSessionTest.FRAME);
    }
    assertTrue(
        String.join(" ", game.menu().lines())
            .contains("Vid utkiken väntar ett stenblock, och en vakt håller ögonen öppna."),
        "the whole briefing: " + game.menu().lines());
    // Back goes to the setup; the start goes on to the mission.
    game.press("Escape");
    assertEquals("Uppdrag", game.menu().title());
    game.select("Starta");
    game.press("Enter");
    game.press("Enter");
    assertTrue(game.session.matchVisible());
  }

  @Test
  @Krav({"FX_R10.07", "FX_R10.04.20"})
  void theMissionsTextsAreTypedOutOnTheDisplayWithASound() {
    AudioTest.Recorder port = new AudioTest.Recorder();
    GameSessionTest.Game game =
        new GameSessionTest.Game(
            java.util.Map.of(),
            InputMapperTest.shipped(),
            System.getLogger("test"),
            new MemoryHome(),
            port);
    game.press("Enter");
    game.select("Läge");
    for (int i = 0; i < 4; i++) {
      game.press("Right");
    }
    game.select("Starta");
    game.press("Enter");
    game.press("Enter");
    assertTrue(game.session.matchVisible());
    port.calls.clear();
    for (int f = 0; f < 30; f++) {
      game.session.frame(GameSessionTest.FRAME);
    }
    String half = missionLine(game);
    assertTrue(
        half.length() > "> ".length() && half.length() < "> Hämta de tre kristallerna".length(),
        "typed out, not shown at once: " + half);
    assertTrue("> Hämta de tre kristallerna och landa med dem på hemmaplattan.".startsWith(half));
    assertTrue(port.played().contains(Sound.TYPE), "heard as it is typed: " + port.played());
    // The goal box the player reads types the same text out (docs/adr/0130; the requirements
    // auditor's round 5, B2).
    GamePane pane = game.session.panes(1280, 720).get(0);
    assertEquals(
        half.substring("> ".length()),
        DrawnDisplay.story(pane),
        "typed out in the goal box: " + DrawnDisplay.box(pane));
    for (int f = 0; f < 90; f++) {
      game.session.frame(GameSessionTest.FRAME);
    }
    assertEquals(
        "> Hämta de tre kristallerna och landa med dem på hemmaplattan.", missionLine(game));
    pane = game.session.panes(1280, 720).get(0);
    assertEquals(
        "Hämta de tre kristallerna och landa med dem på hemmaplattan.",
        DrawnDisplay.story(pane),
        "the whole text in the goal box: " + DrawnDisplay.box(pane));
  }

  private static final String WON_SUMMARY = "Kristallerna är hemma och utkiken är fri. Bra flugit!";
  private static final String LOST_SUMMARY =
      "Tiden tog slut innan kristallerna var hemma. Försök igen.";

  /** A test mission with a summary for a win and another for a loss, each over a second to type. */
  private static byte[] withSummaries(String resource) {
    try (var in = MissionGameTest.class.getResourceAsStream("/missions/" + resource)) {
      String json = new String(in.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
      String changed =
          json.replaceFirst("\"summaryWon\": \"[^\"]*\"", "\"summaryWon\": \"" + WON_SUMMARY + "\"")
              .replaceFirst(
                  "\"summaryLost\": \"[^\"]*\"", "\"summaryLost\": \"" + LOST_SUMMARY + "\"");
      assertTrue(changed.contains(WON_SUMMARY) && changed.contains(LOST_SUMMARY), resource);
      return changed.getBytes(java.nio.charset.StandardCharsets.UTF_8);
    } catch (java.io.IOException e) {
      throw new java.io.UncheckedIOException(e);
    }
  }

  /** The summary as far as the results show it: their lines before the first empty one. */
  private static String summary(GameSessionTest.Game game) {
    List<String> lines = game.menu().lines();
    int gap = lines.indexOf("");
    return gap < 0 ? "" : String.join(" ", lines.subList(0, gap)).trim();
  }

  private static long typeSounds(AudioTest.Recorder port) {
    return port.played().stream().filter(s -> s == Sound.TYPE).count();
  }

  /**
   * Plays a test mission through the game to its results, and sees its summary come there a
   * character at a time, each heard, until it stands whole and the board is silent.
   */
  private static void assertTheSummaryIsTypedOut(String resource, String title, String summary) {
    AudioTest.Recorder port = new AudioTest.Recorder();
    GameSessionTest.Game game =
        new GameSessionTest.Game(
            java.util.Map.of("missions/prov.json", withSummaries(resource)),
            InputMapperTest.shipped(),
            System.getLogger("test"),
            new MemoryHome(),
            port);
    game.press("Enter");
    game.select("Läge");
    for (int i = 0; i < 4; i++) {
      game.press("Right");
    }
    game.select("Starta");
    game.press("Enter");
    game.press("Enter");
    assertTrue(game.session.matchVisible());
    for (int f = 0; f < 60 * 10 && game.menu() == null; f++) {
      game.session.frame(GameSessionTest.FRAME);
    }
    assertEquals(title, game.menu().title());
    // What the display typed during the mission is not the summary's sound.
    port.calls.clear();
    // At 40 characters a second, a few frames type the first few characters.
    for (int f = 0; f < 3; f++) {
      game.session.frame(GameSessionTest.FRAME);
    }
    String first = summary(game);
    assertTrue(
        !first.isEmpty() && first.length() < 5 && summary.startsWith(first),
        "typed, not shown whole at once: " + game.menu().lines());
    assertTrue(port.played().contains(Sound.TYPE), "each character is heard: " + port.played());
    long clicks = typeSounds(port);
    for (int f = 0; f < 30; f++) {
      game.session.frame(GameSessionTest.FRAME);
    }
    String later = summary(game);
    assertTrue(
        later.length() > 15 && later.length() < 30 && summary.startsWith(later),
        "half a second later: " + game.menu().lines());
    assertTrue(typeSounds(port) > clicks + 10, "a sound as each character comes");
    for (int f = 0; f < 120; f++) {
      game.session.frame(GameSessionTest.FRAME);
    }
    assertEquals(summary, summary(game), "the whole summary, first in the results");
    // Typed out, the board is silent.
    port.calls.clear();
    for (int f = 0; f < 30; f++) {
      game.session.frame(GameSessionTest.FRAME);
    }
    assertFalse(port.played().contains(Sound.TYPE), "silent once typed out: " + port.played());
  }

  @Test
  @Krav("FX_R10.07")
  void aWonMissionsSummaryIsTypedOutInItsResultsCharacterByCharacterWithASound() {
    assertTheSummaryIsTypedOut("walk-won.json", "Provuppdraget: uppdraget klart", WON_SUMMARY);
  }

  @Test
  @Krav("FX_R10.07")
  void aLostMissionsSummaryIsItsOwnAndIsTypedOutTheSameWay() {
    assertTheSummaryIsTypedOut(
        "walk-lost.json", "Provuppdraget: uppdraget misslyckades", LOST_SUMMARY);
  }

  /** A mission an event wins after a second: two stars of three, the third asking half of one. */
  static byte[] wonAfterASecond() {
    try (var in = MissionGameTest.class.getResourceAsStream("/missions/walk-won.json")) {
      return in.readAllBytes();
    } catch (java.io.IOException e) {
      throw new java.io.UncheckedIOException(e);
    }
  }

  @Test
  @Krav("FX_R13.06")
  void aMissionWonShowsTheStarsItEarnedAndWhatTheyWereEarnedWith() {
    GameSessionTest.Game game =
        new GameSessionTest.Game(
            java.util.Map.of("missions/prov.json", wonAfterASecond()),
            InputMapperTest.shipped(),
            System.getLogger("test"));
    game.press("Enter");
    game.select("Läge");
    for (int i = 0; i < 4; i++) {
      game.press("Right");
    }
    game.select("Starta");
    game.press("Enter");
    // Through the briefing (FX_R10.07).
    game.press("Enter");
    game.playUntilResults(10);
    assertEquals("Provuppdraget: uppdraget klart", game.menu().title());
    assertTrue(
        game.menu().lines().stream()
            .anyMatch(line -> line.startsWith("Stjärnor **·   tid 1.1 s, bränsle 0, skada 0")),
        game.menu().lines().toString());
  }

  @Test
  @Krav("FX_R13.01")
  void theResultsTableOfAMissionCountsItsTimeAndFuelToTheMissionsEndAsTheStarsDo() {
    // The engine is held from the start and through the two seconds between the win and the
    // results. The table and the stars' line are of one flight, and must not give two times and
    // two fuels for it (image review W7, round 2, D2).
    GameSessionTest.Game game =
        new GameSessionTest.Game(
            java.util.Map.of("missions/prov.json", wonAfterASecond()),
            InputMapperTest.shipped(),
            System.getLogger("test"));
    game.press("Enter");
    game.select("Läge");
    for (int i = 0; i < 4; i++) {
      game.press("Right");
    }
    game.select("Starta");
    game.press("Enter");
    game.press("Enter");
    game.session.input().keyDown("Up");
    game.playUntilResults(10);
    game.session.input().keyUp("Up");
    List<String> lines = game.menu().lines();
    String stars =
        lines.stream().filter(line -> line.startsWith("Stjärnor")).findFirst().orElseThrow();
    java.util.regex.Matcher judged =
        java.util.regex.Pattern.compile("tid ([0-9.]+) s, bränsle ([0-9.]+),").matcher(stars);
    assertTrue(judged.find(), stars);
    double seconds = Double.parseDouble(judged.group(1));
    double fuel = Double.parseDouble(judged.group(2));
    assertTrue(fuel > 0, "the engine burnt fuel: " + stars);
    String row =
        lines.stream().filter(line -> line.startsWith("Spelare 1")).findFirst().orElseThrow();
    // Spelare 1, then shots, hits, kills, losses, crashes, the flight time with its s, the fuel.
    java.util.regex.Matcher counted =
        java.util.regex.Pattern.compile("Spelare 1(?:\\s+\\d+){5}\\s+(\\d+) s\\s+(\\d+)\\s")
            .matcher(row);
    assertTrue(counted.find(), row);
    double tableSeconds = Double.parseDouble(counted.group(1));
    double tableFuel = Double.parseDouble(counted.group(2));
    assertEquals(seconds, tableSeconds, 0.6, "the table's flight time is the mission's: " + row);
    assertEquals(fuel, tableFuel, 0.6, "the table's fuel is the mission's: " + row);
  }

  @Test
  @Krav("FX_R13.01")
  void theResultsTableOfAMissionStopsItsTopSpeedAtTheMissionsEndThoughTheShipFliesOnFaster() {
    // The engine is held from the start and through the two seconds between the win and the
    // results, so the ship goes faster after the end than at it. The table's top speed is that of
    // the mission flown, up to the step that ended it (docs/adr/0078, the fourth audit's note 6).
    GameSessionTest.Game game =
        new GameSessionTest.Game(
            java.util.Map.of("missions/prov.json", wonAfterASecond()),
            InputMapperTest.shipped(),
            System.getLogger("test"));
    game.press("Enter");
    game.select("Läge");
    for (int i = 0; i < 4; i++) {
      game.press("Right");
    }
    game.select("Starta");
    game.press("Enter");
    game.press("Enter");
    game.session.input().keyDown("Up");
    // The ship's speed after the last frame before the end, and after the frame the end came in.
    double before = 0;
    for (int f = 0; f < 60 * 10 && !game.session.view().mission().over(); f++) {
      before = game.session.view().ship(0).speed();
      game.session.frame(GameSessionTest.FRAME);
    }
    assertTrue(game.session.view().mission().won(), "the mission was won");
    double atTheEnd = game.session.view().ship(0).speed();
    double fastest = atTheEnd;
    for (int f = 0; f < 60 * 10 && game.menu() == null; f++) {
      game.session.frame(GameSessionTest.FRAME);
      fastest = Math.max(fastest, game.session.view().ship(0).speed());
    }
    game.playUntilResults(10);
    game.session.input().keyUp("Up");
    assertTrue(fastest > atTheEnd + 100, "it flew on faster: " + atTheEnd + ", then " + fastest);
    String row =
        game.menu().lines().stream()
            .filter(line -> line.startsWith("Spelare 1"))
            .findFirst()
            .orElseThrow();
    // Spelare 1, then shots, hits, kills, losses, crashes, the flight time, fuel and top speed.
    java.util.regex.Matcher counted =
        java.util.regex.Pattern.compile("Spelare 1(?:\\s+\\d+){5}\\s+\\d+ s\\s+\\d+\\s+(\\d+)\\s")
            .matcher(row);
    assertTrue(counted.find(), row);
    double top = Double.parseDouble(counted.group(1));
    assertTrue(
        top >= Math.floor(before) && top <= Math.ceil(atTheEnd),
        "the table's top speed is the ship's at the mission's end, between "
            + before
            + " and "
            + atTheEnd
            + ": "
            + row);
  }

  @Test
  @Krav({"FX_R18.09", "FX_R18.23", "FX_R09.01.03"})
  void aMissionIsRecordedWithItsMissionAndDifficultyAndPlaysBackToTheSameEnd() {
    java.util.Map<String, byte[]> files = java.util.Map.of("missions/prov.json", wonAfterASecond());
    GameSessionTest.Game game =
        new GameSessionTest.Game(files, InputMapperTest.shipped(), System.getLogger("test"));
    game.press("Enter");
    game.select("Läge");
    for (int i = 0; i < 4; i++) {
      game.press("Right");
    }
    game.select("Svårighetsgrad");
    game.press("Right");
    assertEquals("svår", game.value("Svårighetsgrad"));
    game.select("Starta");
    game.press("Enter");
    game.press("Enter");
    game.playUntilResults(10);
    assertEquals(1, game.recordings.size(), "the mission was recorded");
    net.force2dev.fysix2.session.api.Replay recorded = game.recordings.get(0);
    assertTrue(
        recorded
            .header()
            .setup()
            .startsWith("mission missions/prov.json data/rules/modern.json hard "),
        recorded.header().setup());
    assertEquals(
        recorded.endHash(),
        net.force2dev.fysix2.clientcore.internal.DuelRecording.play(
            GameSessionTest.data(files), "test-build", recorded),
        "it plays back to the same end");
    // Another mission file, or another level of difficulty, is not the mission recorded.
    byte[] changed =
        new String(wonAfterASecond(), java.nio.charset.StandardCharsets.UTF_8)
            .replace("\"summaryWon\": \"Klart.\"", "\"summaryWon\": \"Klart!\"")
            .getBytes(java.nio.charset.StandardCharsets.UTF_8);
    net.force2dev.fysix2.session.api.ReplayException other =
        org.junit.jupiter.api.Assertions.assertThrows(
            net.force2dev.fysix2.session.api.ReplayException.class,
            () ->
                net.force2dev.fysix2.clientcore.internal.DuelRecording.play(
                    GameSessionTest.data(java.util.Map.of("missions/prov.json", changed)),
                    "test-build",
                    recorded));
    assertTrue(other.getMessage().contains("data"), other.getMessage());
    net.force2dev.fysix2.session.api.Replay easier =
        net.force2dev.fysix2.session.api.Replay.read(recorded.write().replace(" hard ", " easy "));
    org.junit.jupiter.api.Assertions.assertThrows(
        net.force2dev.fysix2.session.api.ReplayException.class,
        () ->
            net.force2dev.fysix2.clientcore.internal.DuelRecording.play(
                GameSessionTest.data(files), "test-build", easier));
  }

  @Test
  @Krav({"FX_R09.01.03", "FX_R10.03"})
  void aMissionLostEndsWithItsResults() {
    GameSessionTest.Game game = toMission();
    game.select("Starta");
    game.press("Enter");
    // Through the briefing (FX_R10.07).
    game.press("Enter");
    // Lost once its time is up: ten minutes of game time, crystals untouched.
    for (int f = 0; f < 60 * 610 && game.menu() == null; f++) {
      game.session.frame(GameSessionTest.FRAME);
    }
    assertEquals("Provuppdraget: uppdraget misslyckades", game.menu().title());
    assertTrue(
        game.menu().lines().contains("[ ] Landa med tre kristaller på hemmaplattan"),
        game.menu().lines().toString());
    assertEquals(1, game.recordings.size(), "a mission is recorded");
  }
}
