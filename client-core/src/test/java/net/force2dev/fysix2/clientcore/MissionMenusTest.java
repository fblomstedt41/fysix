package net.force2dev.fysix2.clientcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.force2dev.fysix2.clientcore.api.EditorSession;
import net.force2dev.fysix2.clientcore.api.GamePane;
import net.force2dev.fysix2.clientcore.api.HudBlock;
import net.force2dev.fysix2.clientcore.api.MenuRow;
import net.force2dev.fysix2.clientcore.internal.DuelRecording;
import net.force2dev.fysix2.format.api.FormatVersion;
import net.force2dev.fysix2.format.api.Formats;
import net.force2dev.fysix2.format.api.MissionDef;
import net.force2dev.fysix2.format.api.ProfilesDef;
import net.force2dev.fysix2.format.api.ProgressDef;
import net.force2dev.fysix2.format.api.SettingsDef;
import net.force2dev.fysix2.session.api.Replay;
import net.force2dev.fysix2.sim.api.GoalStatus;
import net.force2dev.fysix2.sim.api.MissionStatus;
import net.force2dev.fysix2.testkit.Krav;
import net.force2dev.fysix2.testkit.TestFiles;
import org.junit.jupiter.api.Test;

/**
 * The menus round a mission after the W7 gate's reviews (docs/adr/0078): the rule set a mission is
 * flown under, the pause menu's row that starts it again, and the rows of its results.
 */
class MissionMenusTest {

  /** Into the setup, with the mode Mission chosen. */
  static void toMissions(GameSessionTest.Game game) {
    game.select("Spela");
    game.press("Enter");
    game.select("Läge");
    // The setup keeps the mode chosen before.
    for (int i = 0; i < 5 && !game.value("Läge").equals("Uppdrag"); i++) {
      game.press("Right");
    }
    assertEquals("Uppdrag", game.value("Läge"));
  }

  static MenuRow row(GameSessionTest.Game game, String label) {
    return game.menu().rows().stream()
        .filter(r -> r.label().equals(label))
        .findFirst()
        .orElseThrow(() -> new AssertionError("no row " + label + " in " + game.menu().rows()));
  }

  /** The rule set Klassisk with a time limit of a minute, which Modern does not have. */
  private static Map<String, byte[]> classicWithAMinute() {
    try {
      Path assets = Path.of(System.getProperty("fysix.assets"));
      String classic = Files.readString(assets.resolve("data/rules/klassisk.json"));
      assertTrue(classic.contains("\"timeLimit\" : 0,"));
      return Map.of(
          "data/rules/klassisk.json",
          classic
              .replace("\"timeLimit\" : 0,", "\"timeLimit\" : 60,")
              .getBytes(StandardCharsets.UTF_8));
    } catch (IOException e) {
      throw new java.io.UncheckedIOException(e);
    }
  }

  @Test
  @Krav({"FX_R09.10", "FX_R16.04"})
  void aMissionIsFlownUnderModernAndTheSetupsRuleRowShowsItAndCannotBeChangedThere() {
    // Klassisk is given a time limit of a minute, so that the match's own clock tells the rule
    // sets apart: the test mission has ten minutes, and Modern no limit.
    GameSessionTest.Game game =
        new GameSessionTest.Game(
            classicWithAMinute(), InputMapperTest.shipped(), System.getLogger("test"));
    game.press("Enter");
    game.select("Regler");
    game.press("Right");
    assertEquals("Klassisk", game.value("Regler"), "chosen for the duel");
    game.select("Läge");
    for (int i = 0; i < 4; i++) {
      game.press("Right");
    }
    assertEquals("Uppdrag", game.value("Läge"));
    // The row shows the mission's rule set, and is passed by: no key changes it.
    assertEquals("Modern", game.value("Regler"));
    assertFalse(row(game, "Regler").enabled(), "the rule row cannot be chosen for a mission");
    for (int i = 0; i < game.menu().rows().size(); i++) {
      game.press("Down");
      assertNotEquals("Regler", game.selected());
      game.press("Right");
      game.press("Left");
      assertEquals("Modern", game.value("Regler"));
      assertEquals("Uppdrag", game.value("Läge"));
    }
    game.select("Starta");
    game.press("Enter");
    game.press("Enter");
    assertTrue(game.session.matchVisible());
    double left = game.session.view().match().secondsLeft();
    assertTrue(left > 590, "the mission's ten minutes, not Klassisk's one: " + left);
    // Left through the pause menu: the recording names the rule set flown.
    game.press("Escape");
    game.select("Avbryt matchen");
    game.press("Enter");
    assertEquals(1, game.recordings.size());
    String setup = game.recordings.get(0).header().setup();
    assertTrue(
        setup.startsWith("mission missions/prov.json data/rules/modern.json medium "), setup);
    // The other modes keep the rule set chosen for them, and can change it.
    game.select("Spela");
    game.press("Enter");
    game.select("Läge");
    for (int i = 0; i < 6; i++) {
      // The team modes of W8 come after the mission (docs/adr/0081).
      game.press("Right");
    }
    assertEquals("Duell", game.value("Läge"));
    assertEquals("Klassisk", game.value("Regler"));
    assertTrue(row(game, "Regler").enabled());
    game.select("Starta");
    game.press("Enter");
    double duel = game.session.view().match().secondsLeft();
    assertTrue(duel > 55 && duel <= 60, "the duel is under Klassisk: " + duel);
  }

  @Test
  @Krav("FX_R09.10")
  void theEditorsTestPlayOfAMissionIsUnderTheRuleSetTheSetupFliesItUnder() throws IOException {
    // Modern at half speed: a second of frames is then half a second of the mission, in the
    // setup's mission and in the editor's test play of it alike.
    Path assets = Path.of(System.getProperty("fysix.assets"));
    String modern = Files.readString(assets.resolve("data/rules/modern.json"));
    assertTrue(modern.contains("\"gameSpeed\" : 1,"));
    Map<String, byte[]> slow =
        Map.of(
            "data/rules/modern.json",
            modern
                .replace("\"gameSpeed\" : 1,", "\"gameSpeed\" : 0.5,")
                .getBytes(StandardCharsets.UTF_8));
    GameSessionTest.Game game =
        new GameSessionTest.Game(slow, InputMapperTest.shipped(), System.getLogger("test"));
    toMissions(game);
    game.select("Starta");
    game.press("Enter");
    game.press("Enter");
    long start = game.session.view().tick();
    for (int f = 0; f < 120; f++) {
      game.session.frame(GameSessionTest.FRAME);
    }
    assertEquals(120, game.session.view().tick() - start, "the setup's mission, at half speed");
    game.press("Escape");
    game.select("Avbryt matchen");
    game.press("Enter");
    game.select("Editor");
    game.press("Enter");
    EditorSession editor = game.session.editor();
    assertNotNull(editor);
    editor.open(editor.levels().indexOf("missions/prov.json (uppdrag)"));
    editor.command(EditorSession.Command.TEST_PLAY);
    game.session.frame(GameSessionTest.FRAME);
    assertTrue(game.session.matchVisible(), editor.status());
    long from = game.session.view().tick();
    for (int f = 0; f < 120; f++) {
      game.session.frame(GameSessionTest.FRAME);
    }
    assertEquals(120, game.session.view().tick() - from, "the test play, at half speed too");
  }

  // ---- A mission started again from the pause menu (banor B1, telemetri D1)

  /**
   * The test mission with two events that change what a fresh mission has: a second in, an optional
   * goal reached, a counter counted and an explosion on the ship that costs it a life; and two and
   * a half seconds in, another text on the display.
   */
  private static byte[] changedAfterASecond() {
    String path = "missions/prov.json";
    MissionDef prov = Formats.readMission(new ByteArrayInputStream(TestFiles.bytes(path)), path);
    List<MissionDef.Event> events = new ArrayList<>(prov.events());
    events.add(
        new MissionDef.Event(
            "sedan",
            new MissionDef.Trigger(MissionDef.Trigger.TIME, "", "", "", 1, ""),
            List.of(),
            List.of(
                new MissionDef.Action(MissionDef.Action.SET_GOAL, "porten", "", "done", 0, 0, 0, 0),
                new MissionDef.Action(
                    MissionDef.Action.COUNTER, "kristaller", "", "add", 0, 0, 1, 0),
                new MissionDef.Action(
                    MissionDef.Action.EXPLODE, "", "", "explosion", 300, 52, 20000, 300)),
            false,
            0));
    events.add(
        new MissionDef.Event(
            "senare",
            new MissionDef.Trigger(MissionDef.Trigger.TIME, "", "", "", 2.5, ""),
            List.of(),
            List.of(new MissionDef.Action(MissionDef.Action.TEXT, "lagret", "", "", 0, 0, 0, 0)),
            false,
            0));
    MissionDef changed =
        new MissionDef(
            prov.formatVersion(),
            prov.name(),
            prov.level(),
            prov.briefing(),
            prov.start(),
            prov.timeLimit(),
            prov.counters(),
            prov.flags(),
            prov.timers(),
            prov.texts(),
            prov.goals(),
            events,
            prov.stars(),
            prov.summaryWon(),
            prov.summaryLost());
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    Formats.writeMission(changed, out);
    return out.toByteArray();
  }

  private static void play(GameSessionTest.Game game, double seconds) {
    for (int f = 0; f < Math.round(seconds * 60); f++) {
      game.session.frame(GameSessionTest.FRAME);
    }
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

  private static List<String> labels(GameSessionTest.Game game) {
    return game.menu().rows().stream().map(MenuRow::label).toList();
  }

  private static GoalStatus goal(GameSessionTest.Game game, String id) {
    return game.session.view().mission().goals().stream()
        .filter(g -> g.id().equals(id))
        .findFirst()
        .orElseThrow();
  }

  private static final String FIRST_TEXT =
      "> Hämta de tre kristallerna och landa med dem på hemmaplattan.";

  @Test
  @Krav({"FX_R16.04", "FX_R18.09"})
  void aMissionStartedAgainFromThePauseMenuIsAFreshMissionAndItsRecordingIsTheNewTrys() {
    Map<String, byte[]> files = Map.of("missions/prov.json", changedAfterASecond());
    MemoryHome home = new MemoryHome();
    SettingsDef shipped = InputMapperTest.shipped();
    ByteArrayOutputStream profiles = new ByteArrayOutputStream();
    Formats.writeProfiles(
        new ProfilesDef(
            FormatVersion.PROFILES,
            List.of(
                new ProfilesDef.Profile(
                    "Anna", "red", shipped.players().get(0), ProfilesDef.Stats.NONE))),
        profiles);
    home.files.put("profiler.json", profiles.toByteArray());
    GameSessionTest.Game game =
        new GameSessionTest.Game(files, shipped, System.getLogger("test"), home);
    toMissions(game);
    game.selectNth("Spelare 1", 1);
    game.press("Right");
    assertEquals("Anna", game.value("Spelare 1"));
    game.select("Svårighetsgrad");
    game.press("Right");
    assertEquals("svår", game.value("Svårighetsgrad"));
    game.select("Starta");
    game.press("Enter");
    game.press("Enter");
    assertTrue(game.session.matchVisible());

    // The first try: three and a half seconds with the engine on, through both events.
    game.session.input().keyDown("Up");
    play(game, 3.5);
    game.session.input().keyUp("Up");
    MissionStatus left = game.session.view().mission();
    // A quarter of a second less on the mission's clock: the explosion of 20 000 slows a game of
    // one player for a moment (FX_R14.18, docs/adr/0105).
    assertEquals(3.25, left.seconds(), 0.1);
    assertEquals(2, game.session.view().status(0).lives(), "the explosion cost a life");
    assertEquals(GoalStatus.State.DONE, goal(game, "porten").state());
    assertEquals(List.of(1), left.counters());
    assertTrue(left.fuel() > 0 && left.damage() > 0, "fuel burnt and damage taken: " + left);
    assertTrue(hud(game).contains("> Bränslelagret är förlorat."), hud(game).toString());
    long leftTicks = game.session.view().tick();

    // The pause menu of a mission has a row that starts it again.
    game.press("Escape");
    assertEquals(List.of("Fortsätt", "Börja om uppdraget", "Avbryt matchen"), labels(game));
    game.select("Börja om uppdraget");
    game.press("Enter");
    assertTrue(game.session.matchVisible(), "the mission is on again, without its briefing");

    // A fresh mission, with the same setup: its clock, lives, goals, counters and fuel as at the
    // start, and its first text typed out on the display again.
    MissionStatus fresh = game.session.view().mission();
    assertTrue(fresh.seconds() < 0.1, "the clock starts again: " + fresh.seconds());
    assertEquals(3, game.session.view().status(0).lives());
    assertEquals(GoalStatus.State.PENDING, goal(game, "porten").state());
    assertEquals(List.of(0), fresh.counters());
    assertEquals(0.0, fresh.fuel(), 1e-9);
    assertEquals(0.0, fresh.damage(), 1e-9);
    assertFalse(fresh.over());
    play(game, 0.3);
    String typed = hud(game).stream().filter(l -> l.startsWith("> ")).findFirst().orElse("");
    assertTrue(
        typed.length() > 2 && typed.length() < FIRST_TEXT.length() && FIRST_TEXT.startsWith(typed),
        "the first text is typed out anew: " + hud(game));
    assertFalse(hud(game).contains("> Bränslelagret är förlorat."));
    play(game, 1.5);
    assertTrue(hud(game).contains(FIRST_TEXT), hud(game).toString());
    // It goes on as the first did: the same events at the same times.
    assertEquals(2, game.session.view().status(0).lives());
    // A little longer than the first try's 3.5 s, which lost a quarter of a second to the moment
    // slower at the explosion (FX_R14.18): the text is typed out by then.
    play(game, 1.8);
    assertTrue(hud(game).contains("> Bränslelagret är förlorat."), hud(game).toString());

    // The try that was left is kept as a recording of its own, as an abandoned match's is.
    assertEquals(1, game.recordings.size(), "the try that was left is recorded");
    Replay first = game.recordings.get(0);
    assertEquals(leftTicks, first.steps().size());
    String setup = "mission missions/prov.json data/rules/modern.json hard ";
    assertTrue(first.header().setup().startsWith(setup), first.header().setup());
    long newTicks = game.session.view().tick();
    game.press("Escape");
    game.select("Avbryt matchen");
    game.press("Enter");
    assertEquals(2, game.recordings.size());
    Replay second = game.recordings.get(1);
    assertEquals(newTicks, second.steps().size(), "the new try's steps and no others");
    assertEquals(first.header(), second.header(), "the same setup");
    for (Replay replay : game.recordings) {
      assertEquals(
          replay.endHash(),
          DuelRecording.play(GameSessionTest.data(files), "test-build", replay),
          "each try plays back to its own end");
    }
    // Neither try is a win, a loss or a match played: nothing is kept of them but the recordings.
    assertFalse(home.files.containsKey("framsteg.json"), "no progress is written");
    ProfilesDef after =
        Formats.readProfiles(
            new ByteArrayInputStream(home.files.get("profiler.json")), "profiler.json");
    assertEquals(ProfilesDef.Stats.NONE, after.profiles().get(0).stats());
  }

  @Test
  @Krav("FX_R16.04")
  void thePauseMenuOfADuelHasNoRowThatStartsAgain() {
    GameSessionTest.Game game = new GameSessionTest.Game();
    game.press("Enter");
    game.select("Starta");
    game.press("Enter");
    assertTrue(game.session.matchVisible());
    game.press("Escape");
    assertEquals(List.of("Fortsätt", "Avbryt matchen"), labels(game));
  }

  // ---- The results' rows for a mission (spelprov P8)

  private static byte[] resource(String name) {
    try (var in = MissionMenusTest.class.getResourceAsStream("/missions/" + name)) {
      return in.readAllBytes();
    } catch (IOException e) {
      throw new java.io.UncheckedIOException(e);
    }
  }

  /** Starts the mission chosen in the setup, through its briefing. */
  private static void start(GameSessionTest.Game game) {
    game.select("Starta");
    game.press("Enter");
    game.press("Enter");
    assertTrue(game.session.matchVisible());
  }

  @Test
  @Krav({"FX_R13.02", "FX_R16.04"})
  void afterALostMissionTheResultsOfferToTryAgainAndTheMissionStartsAnew() {
    GameSessionTest.Game game =
        new GameSessionTest.Game(
            Map.of("missions/prov.json", resource("walk-lost.json")),
            InputMapperTest.shipped(),
            System.getLogger("test"));
    toMissions(game);
    start(game);
    game.playUntilResults(10);
    assertEquals("Provuppdraget: uppdraget misslyckades", game.menu().title());
    assertEquals(List.of("Försök igen", "Till menyn"), labels(game));
    assertEquals("Försök igen", game.selected());
    game.press("Enter");
    assertTrue(game.session.matchVisible(), "the same mission, started anew without its briefing");
    assertTrue(game.session.view().mission().seconds() < 0.1);
    game.playUntilResults(10);
    assertEquals("Provuppdraget: uppdraget misslyckades", game.menu().title());
    assertEquals(2, game.recordings.size(), "each try is recorded");
    game.select("Till menyn");
    game.press("Enter");
    assertEquals("Fysix 2", game.menu().title());
  }

  @Test
  @Krav({"FX_R13.02", "FX_R16.04", "FX_R10.11"})
  void afterAWonMissionTheResultsOfferTheMissionItOpenedAndToFlyItAgain() {
    MemoryHome home = new MemoryHome();
    GameSessionTest.Game game =
        new GameSessionTest.Game(
            Map.of("missions/prov.json", resource("walk-won.json")),
            InputMapperTest.shipped(),
            System.getLogger("test"),
            home);
    toMissions(game);
    start(game);
    game.playUntilResults(10);
    assertEquals("Provuppdraget: uppdraget klart", game.menu().title());
    assertEquals(List.of("Nästa uppdrag", "Flyg igen", "Till menyn"), labels(game));
    assertEquals("Provflygningen", game.value("Nästa uppdrag"));
    // Flown again, for more stars: the same mission anew, and won again.
    game.select("Flyg igen");
    game.press("Enter");
    assertTrue(game.session.matchVisible());
    assertTrue(game.session.view().mission().seconds() < 0.1);
    game.playUntilResults(10);
    assertEquals("Provuppdraget: uppdraget klart", game.menu().title());
    // On to the mission the win opened: its briefing first, and then the mission itself.
    game.select("Nästa uppdrag");
    game.press("Enter");
    assertEquals("Genomgång: Provflygningen", game.menu().title());
    assertTypedOut(game, FLIGHT_BRIEFING);
    game.press("Escape");
    assertEquals("Uppdrag", game.menu().title(), "back from the briefing is the setup");
    assertEquals("Provflygningen", game.value("Uppdrag"));
    start(game);
    play(game, 2);
    assertTrue(
        hud(game).contains("[ ] Flyg österut genom porten"), "the next mission: " + hud(game));
    game.press("Escape");
    game.select("Avbryt matchen");
    game.press("Enter");
    assertTrue(
        game.recordings
            .get(game.recordings.size() - 1)
            .header()
            .setup()
            .startsWith("mission missions/provflygning.json "));
  }

  /** The test campaign with a third mission, which the first opens beside the second. */
  private static Map<String, byte[]> twoBranches() {
    String third = "missions/tredje.json";
    String campaign =
        "{ \"formatVersion\": 1, \"name\": \"Två grenar\", \"description\": \"\", \"missions\": ["
            + " { \"mission\": \"missions/prov.json\", \"after\": [] },"
            + " { \"mission\": \"missions/provflygning.json\", \"after\": [\"missions/prov.json\"] },"
            + " { \"mission\": \""
            + third
            + "\", \"after\": [\"missions/prov.json\"] } ] }";
    String flight =
        new String(TestFiles.bytes("missions/provflygning.json"), StandardCharsets.UTF_8);
    assertTrue(flight.contains("\"name\": \"Provflygningen\""));
    return Map.of(
        "missions/prov.json",
        resource("walk-won.json"),
        third,
        flight
            .replace("\"name\": \"Provflygningen\"", "\"name\": \"Tredje\"")
            .getBytes(StandardCharsets.UTF_8),
        TestFiles.CAMPAIGN,
        campaign.getBytes(StandardCharsets.UTF_8));
  }

  @Test
  @Krav({"FX_R13.02", "FX_R10.11"})
  void aWinThatOpensTwoMissionsOffersBothAndTheLastMissionOfACampaignOffersNone() {
    GameSessionTest.Game game =
        new GameSessionTest.Game(
            twoBranches(), InputMapperTest.shipped(), System.getLogger("test"));
    toMissions(game);
    start(game);
    game.playUntilResults(10);
    assertEquals(
        List.of("Nästa uppdrag", "Nästa uppdrag", "Flyg igen", "Till menyn"), labels(game));
    assertEquals(
        List.of("Provflygningen", "Tredje", "", ""),
        game.menu().rows().stream().map(MenuRow::value).toList());
    game.selectNth("Nästa uppdrag", 2);
    game.press("Enter");
    assertEquals("Genomgång: Tredje", game.menu().title());

    // A campaign of one mission: the win opens nothing, and the mission can be flown again.
    String alone =
        "{ \"formatVersion\": 1, \"name\": \"Ensam\", \"description\": \"\", \"missions\": ["
            + " { \"mission\": \"missions/prov.json\", \"after\": [] } ] }";
    GameSessionTest.Game last =
        new GameSessionTest.Game(
            Map.of(
                "missions/prov.json",
                resource("walk-won.json"),
                TestFiles.CAMPAIGN,
                alone.getBytes(StandardCharsets.UTF_8)),
            InputMapperTest.shipped(),
            System.getLogger("test"));
    toMissions(last);
    start(last);
    last.playUntilResults(10);
    assertEquals(List.of("Flyg igen", "Till menyn"), labels(last));
  }

  // ---- From the second requirements audit (krav-runda-2 D1, D3)

  private static final String FLIGHT_BRIEFING =
      "Flyg österut genom porten under klotet och landa sedan på hemmaplattan igen. Klotet drar;"
          + " ta inte för mycket fart.";

  /** What stands on the briefing's or the results' board now, its lines put together. */
  private static String board(GameSessionTest.Game game) {
    return String.join(" ", game.menu().lines()).trim();
  }

  /**
   * The board has just been given a text: its first characters come first, and after a time the
   * whole of it stands there, and nothing else.
   */
  private static void assertTypedOut(GameSessionTest.Game game, String text) {
    // At 40 characters a second, a few frames type the first few characters.
    for (int f = 0; f < 3; f++) {
      game.session.frame(GameSessionTest.FRAME);
    }
    String first = board(game);
    assertTrue(
        !first.isEmpty() && first.length() < 10 && text.startsWith(first),
        "the first characters of \"" + text + "\": \"" + first + "\"");
    play(game, 2 + text.length() / 40.0);
    assertEquals(text, board(game));
  }

  /** The mission that is won at once, under another name and with another briefing. */
  private static byte[] wonAs(String name, String briefing) {
    String won = new String(resource("walk-won.json"), StandardCharsets.UTF_8);
    String firstBriefing =
        "\"briefing\": \"Tre kristaller ligger utspridda runt klotet. Hämta dem och landa med dem"
            + " på hemmaplattan. Vid utkiken väntar ett stenblock, och en vakt håller ögonen"
            + " öppna.\"";
    assertTrue(won.contains("\"name\": \"Provuppdraget\""));
    assertTrue(won.contains(firstBriefing));
    return won.replace("\"name\": \"Provuppdraget\"", "\"name\": \"" + name + "\"")
        .replace(firstBriefing, "\"briefing\": \"" + briefing + "\"")
        .getBytes(StandardCharsets.UTF_8);
  }

  private static final String SECOND_BRIEFING =
      "Det andra uppdraget: kristallerna en gång till, från andra hållet.";
  private static final String THIRD_BRIEFING =
      "Det tredje uppdraget öppnas först när båda de andra är vunna.";

  /** A campaign of three missions; the first and the second are open, and both open the third. */
  private static Map<String, byte[]> openedByTwo() {
    String campaign =
        "{ \"formatVersion\": 1, \"name\": \"Två öppnar\", \"description\": \"\", \"missions\": ["
            + " { \"mission\": \"missions/prov.json\", \"after\": [] },"
            + " { \"mission\": \"missions/andra.json\", \"after\": [] },"
            + " { \"mission\": \"missions/tredje.json\","
            + " \"after\": [\"missions/prov.json\", \"missions/andra.json\"] } ] }";
    return Map.of(
        "missions/prov.json",
        resource("walk-won.json"),
        "missions/andra.json",
        wonAs("Andra", SECOND_BRIEFING),
        "missions/tredje.json",
        wonAs("Tredje", THIRD_BRIEFING),
        TestFiles.CAMPAIGN,
        campaign.getBytes(StandardCharsets.UTF_8));
  }

  @Test
  @Krav({"FX_R10.11", "FX_R10.07"})
  void aMissionThatTwoOthersOpenIsNeitherOfferedNorToBeStartedUntilBothAreWon() {
    GameSessionTest.Game game =
        new GameSessionTest.Game(
            openedByTwo(), InputMapperTest.shipped(), System.getLogger("test"));
    toMissions(game);
    assertTrue(
        game.menu().side().contains("  3. Tredje  låst: vinn först Provuppdraget, Andra"),
        game.menu().side().toString());
    start(game);
    game.playUntilResults(10);
    assertEquals("Provuppdraget: uppdraget klart", game.menu().title());
    // One of the two is won: the results do not offer the third, which still waits for the other.
    assertEquals(List.of("Flyg igen", "Till menyn"), labels(game));
    game.select("Till menyn");
    game.press("Enter");
    // Nor can it be started from the setup, the other way to a mission's briefing.
    toMissions(game);
    game.select("Uppdrag");
    game.press("Right");
    game.press("Right");
    assertEquals("Tredje (låst)", game.value("Uppdrag"));
    assertTrue(
        game.menu().side().contains("> 3. Tredje  låst: vinn först Andra"),
        game.menu().side().toString());
    assertFalse(row(game, "Starta").enabled());
    for (int i = 0; i < game.menu().rows().size(); i++) {
      game.press("Down");
      assertNotEquals("Starta", game.selected(), "the start row is passed by");
    }
    assertEquals("Uppdrag", game.menu().title(), "still the setup, and no briefing");
    assertEquals("Tredje (låst)", game.value("Uppdrag"));
    // The second is open from the start. Its briefing is its own, not the first mission's.
    game.select("Uppdrag");
    game.press("Left");
    assertEquals("Andra", game.value("Uppdrag"));
    game.select("Starta");
    game.press("Enter");
    assertEquals("Genomgång: Andra", game.menu().title());
    assertTypedOut(game, SECOND_BRIEFING);
    game.press("Enter");
    assertTrue(game.session.matchVisible());
    game.playUntilResults(10);
    assertEquals("Andra: uppdraget klart", game.menu().title());
    // Both are won: the third is offered, and its briefing leads to it.
    assertEquals(List.of("Nästa uppdrag", "Flyg igen", "Till menyn"), labels(game));
    assertEquals("Tredje", game.value("Nästa uppdrag"));
    game.select("Nästa uppdrag");
    game.press("Enter");
    assertEquals("Genomgång: Tredje", game.menu().title());
    assertTypedOut(game, THIRD_BRIEFING);
    game.press("Enter");
    assertTrue(game.session.matchVisible());
    game.press("Escape");
    game.select("Avbryt matchen");
    game.press("Enter");
    assertTrue(
        game.recordings
            .get(game.recordings.size() - 1)
            .header()
            .setup()
            .startsWith("mission missions/tredje.json "),
        "the third mission is the one flown");
  }

  @Test
  @Krav("FX_R10.07")
  void theBriefingOnTheBoardIsTheChosenMissionsFromTheResultsAndFromTheSetup() {
    GameSessionTest.Game game =
        new GameSessionTest.Game(
            Map.of("missions/prov.json", resource("walk-won.json")),
            InputMapperTest.shipped(),
            System.getLogger("test"));
    toMissions(game);
    start(game);
    game.playUntilResults(10);
    // The summary of the mission won stands on the board, typed out to its end.
    play(game, 2);
    assertEquals("Klart.", game.menu().lines().get(0));
    // From the results: the board is given the next mission's briefing, typed from its start.
    game.select("Nästa uppdrag");
    game.press("Enter");
    assertEquals("Genomgång: Provflygningen", game.menu().title());
    assertTypedOut(game, FLIGHT_BRIEFING);
    // From the setup, with the second mission chosen: its briefing again, typed from its start,
    // and not the first mission's.
    game.press("Escape");
    assertEquals("Provflygningen", game.value("Uppdrag"));
    game.select("Starta");
    game.press("Enter");
    assertEquals("Genomgång: Provflygningen", game.menu().title());
    assertTypedOut(game, FLIGHT_BRIEFING);
  }

  // ---- From the architecture review (arkitektur-oberoende N2, N3)

  @Test
  @Krav({"FX_R13.09", "FX_R10.11"})
  void aProfilesPageCountsTheWinsOfMissionsTheGameHasAndKeepsTheOthersInTheFile() {
    // Anna has won the first mission, and one the game no longer has.
    MemoryHome home = new MemoryHome();
    SettingsDef shipped = InputMapperTest.shipped();
    ByteArrayOutputStream profiles = new ByteArrayOutputStream();
    Formats.writeProfiles(
        new ProfilesDef(
            FormatVersion.PROFILES,
            List.of(
                new ProfilesDef.Profile(
                    "Anna", "red", shipped.players().get(0), ProfilesDef.Stats.NONE))),
        profiles);
    home.files.put("profiler.json", profiles.toByteArray());
    List<ProgressDef.Entry> won =
        List.of(
            new ProgressDef.Entry("Anna", "missions/prov.json", 2),
            new ProgressDef.Entry("Anna", "missions/borta.json", 3));
    ByteArrayOutputStream progress = new ByteArrayOutputStream();
    Formats.writeProgress(new ProgressDef(FormatVersion.PROGRESS, won), progress);
    home.files.put("framsteg.json", progress.toByteArray());
    GameSessionTest.Game game =
        new GameSessionTest.Game(Map.of(), shipped, System.getLogger("test"), home);
    game.select("Profiler");
    game.press("Enter");
    game.select("Anna");
    game.press("Enter");
    assertTrue(
        game.menu().lines().contains("Uppdrag vunna 1   Stjärnor 2"),
        "the mission the game has, and its stars: " + game.menu().lines());
    // The other win is not thrown away: it stays in the file, through a change of the name too.
    game.select("Namn");
    game.press("Enter");
    game.press("B");
    game.press("Enter");
    assertEquals("Annab", game.menu().title());
    assertEquals(
        List.of(
            new ProgressDef.Entry("Annab", "missions/prov.json", 2),
            new ProgressDef.Entry("Annab", "missions/borta.json", 3)),
        Formats.readProgress(
                new ByteArrayInputStream(home.files.get("framsteg.json")), "framsteg.json")
            .won());
  }

  @Test
  @Krav({"FX_R18.09", "FX_R18.23"})
  void aMissionWhoseFileHasASpaceInItsPathIsRecordedAndPlaysBackToTheSameEnd() {
    // A campaign written by hand may name such a file; the editor's own names have no spaces.
    String spaced = "missions/med mellanslag.json";
    String campaign =
        "{ \"formatVersion\": 1, \"name\": \"Mellanslag\", \"description\": \"\","
            + " \"missions\": [ { \"mission\": \""
            + spaced
            + "\", \"after\": [] } ] }";
    Map<String, byte[]> files =
        Map.of(
            spaced,
            resource("walk-won.json"),
            TestFiles.CAMPAIGN,
            campaign.getBytes(StandardCharsets.UTF_8));
    GameSessionTest.Game game =
        new GameSessionTest.Game(files, InputMapperTest.shipped(), System.getLogger("test"));
    toMissions(game);
    start(game);
    game.playUntilResults(10);
    assertEquals("Provuppdraget: uppdraget klart", game.menu().title());
    Replay recorded = game.recordings.get(0);
    assertTrue(
        recorded
            .header()
            .setup()
            .startsWith("mission " + spaced + " data/rules/modern.json medium "),
        recorded.header().setup());
    // Through its text, as a file of it is read.
    Replay read = Replay.read(recorded.write());
    assertEquals(
        recorded.endHash(),
        DuelRecording.play(GameSessionTest.data(files), "test-build", read),
        "it plays back to the same end");
  }
}
