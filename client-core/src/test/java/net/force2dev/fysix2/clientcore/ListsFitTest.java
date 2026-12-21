package net.force2dev.fysix2.clientcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.force2dev.fysix2.clientcore.api.EditorSession;
import net.force2dev.fysix2.clientcore.api.HudBlock;
import net.force2dev.fysix2.clientcore.api.MenuScreen;
import net.force2dev.fysix2.format.api.FormatVersion;
import net.force2dev.fysix2.format.api.Formats;
import net.force2dev.fysix2.format.api.MissionDef;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * The other lists that grow with the game's data or the player's fit their place too (docs/adr/0070
 * and 0071, addenda 2026-12-03): the panel of a test play, with a mission's goals, counters, flags,
 * timers and events, and the results of a mission, with its summary, its stars, its goals and the
 * aerobatics. Measured as {@link ScreenFit} measures, in the window the game opens with and in the
 * smallest. The results of each shipped mission are measured where it is played through ({@link
 * MissionRun#fromMenu}), and so is the display during it.
 */
class ListsFitTest {

  /** How many of the latest events the panel lists. */
  private static final int EVENTS_LISTED = 8;

  private static void play(GameSessionTest.Game game, double seconds) {
    for (int f = 0; f < Math.round(seconds * 60); f++) {
      game.session.frame(GameSessionTest.FRAME);
    }
  }

  /** The faults of the panes of a game in both windows, each named with its window. */
  private static List<String> paneFaults(GameSessionTest.Game game) {
    List<String> faults = new ArrayList<>();
    for (int[] window : ScreenFit.WINDOWS) {
      for (String fault : ScreenFit.faults(game.session.panes(window[0], window[1]))) {
        faults.add(window[0] + " by " + window[1] + ": " + fault);
      }
    }
    return faults;
  }

  private static List<String> panel(GameSessionTest.Game game, int width, int height) {
    for (HudBlock block : game.session.panes(width, height).get(0).hud()) {
      if (block.corner() == 1) {
        return block.lines();
      }
    }
    throw new AssertionError("no panel");
  }

  @Test
  @Krav("FX_R11.21")
  void theTestPlaysPanelOfEveryShippedMissionStandsInsideItsPane() {
    GameSessionTest.Game game =
        new GameSessionTest.Game(
            GameSessionTest.shipped(),
            InputMapperTest.shipped(),
            System.getLogger("test"),
            new MemoryHome());
    game.select("Editor");
    game.press("Enter");
    int played = 0;
    for (String file : MissionRun.missionFiles()) {
      EditorSession editor = game.session.editor();
      editor.open(editor.levels().indexOf(file + " (uppdrag)"));
      editor.command(EditorSession.Command.TEST_PLAY);
      game.session.frame(GameSessionTest.FRAME);
      assertTrue(game.session.matchVisible(), file + ": " + editor.status());
      // As the play starts, and with the mission's events set off by hand one after another, so
      // that the panel's list of them fills; an event may end the play, which ends the measuring.
      List<String> faults = new ArrayList<>(paneFaults(game));
      int events = MissionRun.mission(file).events().size();
      for (int e = 0; e < Math.min(EVENTS_LISTED, events) && game.session.matchVisible(); e++) {
        game.press("F8");
        game.press("F7");
        if (game.session.matchVisible()) {
          faults.addAll(paneFaults(game));
        }
      }
      assertEquals(List.of(), faults.stream().distinct().toList(), file);
      played++;
      if (game.session.matchVisible()) {
        game.press("Escape");
      }
      assertTrue(game.session.editor() != null, "back in the editor after " + file);
    }
    assertTrue(played >= 11, "the tutorial and ten missions were test played: " + played);
  }

  /** A mission with far more of everything than a pane holds, and long names for all of it. */
  private static byte[] crowded() {
    String path = GameSessionTest.MISSIONS.get(0);
    MissionDef first =
        Formats.readMission(new ByteArrayInputStream(GameSessionTest.file(Map.of(), path)), path);
    List<String> counters = new ArrayList<>();
    List<String> flags = new ArrayList<>();
    List<String> timers = new ArrayList<>();
    List<MissionDef.Goal> goals = new ArrayList<>();
    for (int n = 1; n <= 40; n++) {
      counters.add("en-räknare-med-ett-mycket-långt-namn-" + n);
      flags.add("en-flagga-med-ett-mycket-långt-namn-" + n);
      timers.add("en-tidräknare-med-ett-mycket-långt-namn-" + n);
      goals.add(
          new MissionDef.Goal(
              "ett-mål-med-ett-mycket-långt-namn-" + n,
              MissionDef.Goal.SURVIVE,
              "Håll ut, mål " + n,
              n == 1,
              false,
              0,
              0,
              "",
              List.of(),
              "",
              0,
              0,
              0,
              false,
              0,
              600 + n,
              "",
              "",
              0,
              0,
              0));
    }
    List<MissionDef.Event> events = new ArrayList<>();
    for (int n = 1; n <= 12; n++) {
      events.add(
          new MissionDef.Event(
              "en-händelse-med-ett-mycket-långt-namn-" + n,
              new MissionDef.Trigger(MissionDef.Trigger.TIME, "", "", "", 5000 + n, ""),
              List.of(),
              List.of(
                  new MissionDef.Action(
                      MissionDef.Action.FLAG, flags.get(n), "", "set", 0, 0, 0, 0)),
              false,
              0));
    }
    MissionDef mission =
        new MissionDef(
            FormatVersion.MISSION,
            "Trängseln",
            first.level(),
            "",
            first.start(),
            0,
            counters,
            flags,
            timers,
            List.of(),
            goals,
            events,
            List.of(),
            "",
            "");
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    Formats.writeMission(mission, out);
    return out.toByteArray();
  }

  @Test
  @Krav("FX_R11.21")
  void aMissionWithMoreGoalsCountersFlagsAndTimersThanThePaneHoldsKeepsItsPanelInsideIt() {
    GameSessionTest.Game game = EditorSessionTest.inEditor();
    game.home.files.put("uppdrag/trangseln.json", crowded());
    EditorSession editor = game.session.editor();
    editor.open(editor.levels().indexOf("uppdrag/trangseln.json (eget uppdrag)"));
    assertEquals("Öppnade uppdrag/trangseln.json.", editor.status());
    editor.command(EditorSession.Command.TEST_PLAY);
    game.session.frame(GameSessionTest.FRAME);
    assertTrue(game.session.matchVisible(), editor.status());
    for (int e = 0; e < 12; e++) {
      game.press("F8");
      game.press("F7");
    }
    play(game, 0.5);
    assertEquals(List.of(), paneFaults(game));
    for (int[] window : ScreenFit.WINDOWS) {
      List<String> lines = panel(game, window[0], window[1]);
      // Each list shows its beginning and says how many more it has; every heading is in view,
      // and so are the latest events and the event the builder may set off by hand.
      for (String heading : List.of("Mål:", "Räknare:", "Flaggor:", "Tidräknare:")) {
        int at = lines.indexOf(heading);
        assertTrue(at >= 0, heading + " in " + lines);
        assertTrue(lines.get(at + 1).startsWith("  en") || lines.get(at + 1).startsWith("  ett"));
      }
      long counted = lines.stream().filter(line -> line.matches(" {2}\\(\\d+ till\\)")).count();
      assertEquals(4, counted, "each of the four lists says how many more it has: " + lines);
      int shown = 0;
      int more = 0;
      int goals = lines.indexOf("Mål:");
      for (int l = goals + 1; !lines.get(l).equals("Räknare:"); l++) {
        if (lines.get(l).matches(" {2}\\(\\d+ till\\)")) {
          more = Integer.parseInt(lines.get(l).replaceAll("\\D", ""));
        } else {
          shown++;
        }
      }
      assertTrue(shown >= 1, lines.toString());
      assertEquals(40, shown + more, "every goal is shown or counted: " + lines);
      assertTrue(lines.contains("Utlösta händelser:"), lines.toString());
      assertTrue(lines.get(lines.size() - 2).startsWith("F6 F7 väljer, F8 utlöser"), "" + lines);
      assertTrue(lines.get(lines.size() - 1).startsWith("  en-händelse-med"), lines.toString());
      // The player's own display lists the goals the pane has room for and counts the rest.
      List<String> display = game.session.panes(window[0], window[1]).get(0).hud().get(0).lines();
      long listed = display.stream().filter(line -> line.contains("Håll ut, mål ")).count();
      String last = display.get(display.size() - 1);
      assertTrue(last.matches("\\(\\d+ mål till\\)"), display.toString());
      assertEquals(40, listed + Integer.parseInt(last.replaceAll("\\D", "")), "" + display);
      assertTrue(display.contains("[ ] Håll ut, mål 1 (1/601)"), display.toString());
    }
  }

  @Test
  @Krav("FX_R13.06")
  void theResultsOfAMissionWithALongSummaryAndManyGoalsStandClearOfTheKeyHelp() {
    String path = "missions/prov.json";
    MissionDef won =
        Formats.readMission(
            new ByteArrayInputStream(MissionGameTest.wonAfterASecond()), "walk-won.json");
    List<MissionDef.Goal> goals = new ArrayList<>(won.goals());
    for (int n = 1; n <= 40; n++) {
      MissionDef.Goal one = won.goals().get(0);
      goals.add(
          new MissionDef.Goal(
              "extra-" + n,
              MissionDef.Goal.SURVIVE,
              "Ett mål till, nummer " + n + ", med en text som är lång nog att märkas",
              false,
              false,
              0,
              0,
              "",
              List.of(),
              "",
              0,
              0,
              0,
              false,
              0,
              600,
              "",
              "",
              0,
              0,
              one.maxDamage()));
    }
    MissionDef crowded =
        new MissionDef(
            won.formatVersion(),
            won.name(),
            won.level(),
            won.briefing(),
            won.start(),
            won.timeLimit(),
            won.counters(),
            won.flags(),
            won.timers(),
            won.texts(),
            goals,
            won.events(),
            won.stars(),
            "En sammanfattning som går över flera rader när den skrivs fram. ".repeat(8),
            won.summaryLost());
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    Formats.writeMission(crowded, out);
    GameSessionTest.Game game =
        new GameSessionTest.Game(
            Map.of(path, out.toByteArray()), InputMapperTest.shipped(), System.getLogger("test"));
    game.press("Enter");
    game.select("Läge");
    for (int i = 0; i < 5 && !game.value("Läge").equals("Uppdrag"); i++) {
      game.press("Right");
    }
    game.select("Starta");
    game.press("Enter");
    game.press("Enter");
    game.playUntilResults(10);
    // Until the summary is typed out.
    play(game, 20);
    assertEquals("Provuppdraget: uppdraget klart", game.menu().title());
    for (int[] window : ScreenFit.WINDOWS) {
      MenuScreen results = game.session.menu(window[0], window[1]);
      assertEquals(List.of(), ScreenFit.faults(results, window[0], window[1]));
      List<String> lines = results.lines();
      assertTrue(lines.get(1).startsWith("En sammanfattning som går över flera"), "" + lines);
      assertTrue(lines.stream().anyMatch(line -> line.startsWith("Stjärnor ")), "" + lines);
      // What does not fit is read on to with Down: the last goal too (docs/adr/0103, addendum
      // 2026-12-11).
      assertTrue(ScreenFit.below(results) > 0, "" + lines);
      for (int press = 0; press < 80 && ScreenFit.below(results) > 0; press++) {
        game.press("Down");
        results = game.session.menu(window[0], window[1]);
        assertEquals(List.of(), ScreenFit.faults(results, window[0], window[1]));
      }
      assertEquals(0, ScreenFit.below(results), "read to the end: " + results.lines());
      assertTrue(
          results.lines().stream().anyMatch(line -> line.contains("nummer 40,")),
          "the last goal: " + results.lines());
      // And back: Down past the end goes to the first row again, and the summary is in view.
      game.press("Down");
      assertTrue(
          game.session.menu(window[0], window[1]).lines().get(1).startsWith("En sammanfattning"));
    }
  }
}
