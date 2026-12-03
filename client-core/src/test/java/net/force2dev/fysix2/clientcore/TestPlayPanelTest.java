package net.force2dev.fysix2.clientcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.util.List;
import net.force2dev.fysix2.clientcore.api.EditorSession;
import net.force2dev.fysix2.clientcore.api.HudBlock;
import net.force2dev.fysix2.format.api.FormatVersion;
import net.force2dev.fysix2.format.api.Formats;
import net.force2dev.fysix2.format.api.MissionDef;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * The panel of a test play from the editor (docs/adr/0071): the events set off in order, the
 * counters, flags, timers and goals, an event set off by hand (FX_R11.21); and the time, fuel, top
 * speed and damage of the play (FX_R11.16).
 */
class TestPlayPanelTest {

  private static MissionDef.Goal goal(
      String id, String type, boolean required, boolean hidden, String place, double seconds) {
    return new MissionDef.Goal(
        id, type, "", required, hidden, 0, 0, place, List.of(), "", 0, 0, 0, false, 0, seconds, "",
        "", 0, 0, 0);
  }

  private static MissionDef.Trigger when(String type, String name, double value) {
    return new MissionDef.Trigger(type, "", "", name, value, "");
  }

  private static MissionDef.Action act(
      String type, String name, String option, double x, double y, double value, double reach) {
    return new MissionDef.Action(type, name, "", option, x, y, value, reach);
  }

  /**
   * A mission on the shipped mission level: a counter counted every second, a timer started and one
   * not, a flag, a goal to survive, a hidden one, one reached after a second and one an event
   * fails; and an event that never comes by itself, which sets off a blast where the player starts,
   * sets the flag, shows the hidden goal and fails the last.
   */
  static byte[] panelMission() {
    MissionDef mission =
        new MissionDef(
            FormatVersion.MISSION,
            "Panelen",
            "levels/uppdragsprov.json",
            "",
            new MissionDef.Start("fighter", "", List.of(), 3),
            0,
            List.of("n"),
            List.of("f"),
            List.of("t", "u"),
            List.of(new MissionDef.Text("hej", "Hej!")),
            List.of(
                goal("överlev", MissionDef.Goal.SURVIVE, true, false, "", 600),
                goal("porten", MissionDef.Goal.REACH, false, true, "porten", 0),
                goal("klar", MissionDef.Goal.SURVIVE, false, false, "", 1),
                goal("miste", MissionDef.Goal.SURVIVE, false, false, "", 300)),
            List.of(
                new MissionDef.Event(
                    "början",
                    when(MissionDef.Trigger.START, "", 0),
                    List.of(),
                    List.of(
                        act(MissionDef.Action.TEXT, "hej", "", 0, 0, 0, 0),
                        act(MissionDef.Action.TIMER, "t", "", 0, 0, 30, 0)),
                    false,
                    0),
                new MissionDef.Event(
                    "sekund",
                    when(MissionDef.Trigger.TIME, "", 1),
                    List.of(),
                    List.of(act(MissionDef.Action.COUNTER, "n", "add", 0, 0, 1, 0)),
                    true,
                    0),
                new MissionDef.Event(
                    "smäll",
                    when(MissionDef.Trigger.COUNTER, "n", 999),
                    List.of(),
                    List.of(
                        act(MissionDef.Action.EXPLODE, "", "explosion", 300, 90, 4000, 200),
                        act(MissionDef.Action.FLAG, "f", "set", 0, 0, 0, 0),
                        act(MissionDef.Action.SHOW_GOAL, "porten", "show", 0, 0, 0, 0),
                        act(MissionDef.Action.SET_GOAL, "miste", "failed", 0, 0, 0, 0),
                        act(MissionDef.Action.CHECKPOINT, "", "", 300, 300, 90, 0)),
                    false,
                    0)),
            List.of(),
            "",
            "");
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    Formats.writeMission(mission, out);
    return out.toByteArray();
  }

  /** The test play's panel, in the pane's upper right corner. */
  static List<String> panel(GameSessionTest.Game game) {
    for (HudBlock block : game.session.panes(1280, 720).get(0).hud()) {
      if (block.corner() == 1 && block.lines().get(0).equals("Provspel")) {
        return block.lines();
      }
    }
    throw new AssertionError("no panel in " + game.session.panes(1280, 720).get(0).hud());
  }

  /** Opens an own mission in the editor and test plays it from its start point. */
  static GameSessionTest.Game testPlayed(String file, byte[] mission) {
    GameSessionTest.Game game = EditorSessionTest.inEditor();
    game.home.files.put(file, mission);
    EditorSession editor = game.session.editor();
    int at = editor.levels().indexOf(file + " (eget uppdrag)");
    assertTrue(at >= 0, editor.levels().toString());
    editor.open(at);
    editor.command(EditorSession.Command.TEST_PLAY);
    game.session.frame(GameSessionTest.FRAME);
    assertTrue(game.session.matchVisible(), editor.status());
    return game;
  }

  private static void play(GameSessionTest.Game game, double seconds) {
    for (int f = 0; f < Math.round(seconds * 60); f++) {
      game.session.frame(GameSessionTest.FRAME);
    }
  }

  @Test
  @Krav("FX_R11.21")
  void thePanelShowsTheEventsSetOffInOrderTheCountersAndTheGoalsAndSetsOneOffByHand() {
    GameSessionTest.Game game = testPlayed("missions/panelen.json", panelMission());
    play(game, 2.2);
    List<String> lines = panel(game);
    int goals = lines.indexOf("Mål:");
    assertEquals("  överlev: pågår (2 av 600)", lines.get(goals + 1));
    assertEquals("  porten: pågår, dolt", lines.get(goals + 2));
    assertEquals("  klar: nått (1 av 1)", lines.get(goals + 3));
    assertEquals("  miste: pågår (2 av 300)", lines.get(goals + 4));
    assertEquals(List.of("Räknare:", "  n = 2"), lines.subList(goals + 5, goals + 7));
    assertEquals(List.of("Flaggor:", "  f: nollställd"), lines.subList(goals + 7, goals + 9));
    assertEquals("Tidräknare:", lines.get(goals + 9));
    assertTrue(lines.get(goals + 10).matches("  t: 27\\.\\d s kvar"), lines.get(goals + 10));
    assertEquals("  u: stoppad", lines.get(goals + 11));
    int events = lines.indexOf("Utlösta händelser:");
    assertEquals(
        List.of("  0.0 s  början", "  1.0 s  sekund", "  2.0 s  sekund"),
        lines.subList(events + 1, events + 4),
        "set off in order, each with its time");
    assertEquals("F6 F7 väljer, F8 utlöser: början", lines.get(lines.size() - 1));
    // The third event, chosen and set off by hand: told as such, and its actions done.
    game.press("F7");
    game.press("F7");
    play(game, 0.1);
    assertEquals("F6 F7 väljer, F8 utlöser: smäll", panel(game).get(panel(game).size() - 1));
    game.press("F8");
    play(game, 0.2);
    lines = panel(game);
    events = lines.indexOf("Utlösta händelser:");
    assertTrue(
        lines.get(events + 4).matches("  2\\.[2-4] s  smäll \\(för hand\\)"), lines.toString());
    assertTrue(lines.contains("  f: satt"), lines.toString());
    assertTrue(lines.contains("  porten: pågår"), "shown by the event: " + lines);
    assertTrue(
        lines.stream().anyMatch(line -> line.startsWith("  miste: misslyckat")),
        "failed by it: " + lines);
    // Back a step chooses the one before.
    game.press("F6");
    play(game, 0.1);
    assertEquals("F6 F7 väljer, F8 utlöser: sekund", panel(game).get(panel(game).size() - 1));
  }

  @Test
  @Krav("FX_R11.16")
  void theTestPlayShowsItsTimeFuelTopSpeedAndDamage() {
    GameSessionTest.Game game = testPlayed("missions/panelen.json", panelMission());
    play(game, 0.5);
    List<String> start = panel(game);
    assertEquals(List.of("Provspel", "Tid 0.5 s   Bränsle 0"), start.subList(0, 2), "none burnt");
    assertTrue(start.get(2).startsWith("Toppfart "), start.get(2));
    assertTrue(start.get(2).endsWith("Skada 0"), "whole: " + start.get(2));
    // The blast set off by hand where the ship stands hurts it.
    double hullBefore = game.session.view().status(0).hull();
    double shieldBefore = game.session.view().status(0).shield();
    game.press("F7");
    game.press("F7");
    game.press("F8");
    play(game, 0.1);
    double hullLost = hullBefore - game.session.view().status(0).hull();
    double shieldLost = shieldBefore - game.session.view().status(0).shield();
    List<String> lines = panel(game);
    double damage = Double.parseDouble(lines.get(2).substring(lines.get(2).indexOf("Skada") + 6));
    assertTrue(hullLost > 0 && shieldLost > 0, "the blast went through the shield to the hull");
    // What both lost, within the little the shield gains back in a tenth of a second.
    assertEquals(hullLost + shieldLost, damage, 2.0, "its shield's loss and its hull's: " + lines);
    play(game, 0.4);
    // Thrust: fuel burnt, and a top speed.
    game.session.input().keyDown("Up");
    play(game, 1.0);
    game.session.input().keyUp("Up");
    lines = panel(game);
    assertTrue(lines.get(1).matches("Tid 2\\.[01] s   Bränsle \\d+"), lines.get(1));
    double fuel = Double.parseDouble(lines.get(1).substring(lines.get(1).lastIndexOf(' ') + 1));
    assertTrue(fuel > 0, "the engine burnt fuel: " + lines.get(1));
    String[] second = lines.get(2).split(" ", -1);
    double top = Double.parseDouble(second[1]);
    assertTrue(top > 50, "the top speed: " + lines.get(2));
  }

  /**
   * A mission won once the player has lasted a second, with one star for winning, and an event that
   * never comes by itself: a blast where the player starts.
   */
  private static byte[] wonAtOneSecond() {
    MissionDef mission =
        new MissionDef(
            FormatVersion.MISSION,
            "Sekunden",
            "levels/uppdragsprov.json",
            "",
            new MissionDef.Start("fighter", "", List.of(), 3),
            0,
            List.of("n"),
            List.of(),
            List.of(),
            List.of(),
            List.of(goal("sekunden", MissionDef.Goal.SURVIVE, true, false, "", 1)),
            List.of(
                new MissionDef.Event(
                    "smäll",
                    when(MissionDef.Trigger.COUNTER, "n", 999),
                    List.of(),
                    List.of(act(MissionDef.Action.EXPLODE, "", "explosion", 300, 90, 4000, 200)),
                    false,
                    0)),
            List.of(new MissionDef.Star(0, 0, 0)),
            "",
            "");
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    Formats.writeMission(mission, out);
    return out.toByteArray();
  }

  @Test
  @Krav({"FX_R11.16", "FX_R10.10"})
  void aMissionsPanelShowsTheTimeFuelAndDamageItsStarsAreJudgedBy() {
    // The panel's numbers are a basis for star limits (FX_R11.16): of a mission they are the
    // mission's own time, fuel and damage, which its stars judge (FX_R10.10, docs/adr/0070, 0071).
    // The mission is won at one second; the player goes on burning fuel in the end's two seconds,
    // which the stars do not judge and the panel does not count.
    GameSessionTest.Game game = testPlayed("missions/sekunden.json", wonAtOneSecond());
    game.press("F8");
    game.session.input().keyDown("Up");
    play(game, 1.8);
    game.session.input().keyUp("Up");
    net.force2dev.fysix2.sim.api.MissionStatus status = game.session.view().mission();
    assertTrue(status.over() && status.won() && status.stars() == 1, status.toString());
    List<String> lines = panel(game);
    double seconds = Double.parseDouble(lines.get(1).split(" ", -1)[1]);
    double fuel = Double.parseDouble(lines.get(1).substring(lines.get(1).lastIndexOf(' ') + 1));
    double damage = Double.parseDouble(lines.get(2).substring(lines.get(2).indexOf("Skada") + 6));
    assertTrue(
        status.fuel() > 0.5 && status.damage() > 1, "fuel burnt and damage taken: " + status);
    assertEquals(status.seconds(), seconds, 0.05, "the mission's time, not the match's: " + lines);
    assertEquals(1.0, seconds, 0.05, "won at a second: " + lines);
    assertEquals(status.fuel(), fuel, 0.5, "the fuel the stars judge: " + lines);
    assertEquals(status.damage(), damage, 0.5, "the damage the stars judge: " + lines);
  }

  @Test
  @Krav("FX_R11.16")
  void aLevelTestPlayedWithoutAMissionShowsTheSameNumbersAndNothingOfAMission() {
    GameSessionTest.Game game = EditorSessionTest.inEditor();
    game.session.editor().command(EditorSession.Command.TEST_PLAY);
    game.session.frame(GameSessionTest.FRAME);
    assertTrue(game.session.matchVisible(), game.session.editor() == null ? "" : "not started");
    play(game, 1.0);
    List<String> lines = panel(game);
    assertEquals(3, lines.size(), lines.toString());
    assertTrue(lines.get(1).matches("Tid 1\\.\\d s   Bränsle 0"), lines.get(1));
    assertTrue(lines.get(2).matches("Toppfart \\d+ e/s   Skada 0"), lines.get(2));
    game.press("F8");
    play(game, 0.1);
    assertEquals(3, panel(game).size(), "no mission, no event to set off");
  }
}
