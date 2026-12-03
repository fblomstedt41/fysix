package net.force2dev.fysix2.clientcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.util.List;
import net.force2dev.fysix2.clientcore.api.EditorSession;
import net.force2dev.fysix2.format.api.FormatVersion;
import net.force2dev.fysix2.format.api.Formats;
import net.force2dev.fysix2.format.api.MissionDef;
import net.force2dev.fysix2.sim.api.MissionStatus;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * A test play from the checkpoint an earlier test play saved, with the mission's state as it was
 * saved (FX_R11.28, docs/adr/0071).
 */
class CheckpointPlayTest {

  /**
   * A mission on the test level for missions: a counter counted every second, a hundred more at one
   * second when it is played at medium, at two seconds ten more and a checkpoint saved, and two
   * seconds after that a thousand more and a checkpoint saved at another place.
   */
  private static byte[] checkpointMission(double savedAt) {
    MissionDef mission =
        new MissionDef(
            FormatVersion.MISSION,
            "Kontrollpunkten",
            "levels/uppdragsprov.json",
            "",
            new MissionDef.Start("fighter", "", List.of(), 3),
            0,
            List.of("n"),
            List.of(),
            List.of(),
            List.of(),
            List.of(
                new MissionDef.Goal(
                    "överlev",
                    MissionDef.Goal.SURVIVE,
                    "",
                    true,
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
                    0)),
            List.of(
                new MissionDef.Event(
                    "sekund",
                    new MissionDef.Trigger(MissionDef.Trigger.TIME, "", "", "", 1, ""),
                    List.of(),
                    List.of(
                        new MissionDef.Action(
                            MissionDef.Action.COUNTER, "n", "", "add", 0, 0, 1, 0)),
                    true,
                    0),
                new MissionDef.Event(
                    "mellan",
                    new MissionDef.Trigger(MissionDef.Trigger.TIME, "", "", "", 1, ""),
                    List.of(
                        new MissionDef.Condition(
                            MissionDef.Condition.DIFFICULTY, MissionDef.MEDIUM, "", "", 0)),
                    List.of(
                        new MissionDef.Action(
                            MissionDef.Action.COUNTER, "n", "", "add", 0, 0, 100, 0)),
                    false,
                    0),
                new MissionDef.Event(
                    "spara",
                    new MissionDef.Trigger(MissionDef.Trigger.TIME, "", "", "", savedAt, ""),
                    List.of(),
                    List.of(
                        new MissionDef.Action(
                            MissionDef.Action.COUNTER, "n", "", "add", 0, 0, 10, 0),
                        new MissionDef.Action(
                            MissionDef.Action.CHECKPOINT, "", "", "", 600, 300, 90, 0)),
                    false,
                    0),
                new MissionDef.Event(
                    "senare",
                    new MissionDef.Trigger(MissionDef.Trigger.TIME, "", "", "", savedAt + 2, ""),
                    List.of(),
                    List.of(
                        new MissionDef.Action(
                            MissionDef.Action.COUNTER, "n", "", "add", 0, 0, 1000, 0),
                        new MissionDef.Action(
                            MissionDef.Action.CHECKPOINT, "", "", "", 900, 300, 90, 0)),
                    false,
                    0)),
            List.of(),
            "",
            "");
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    Formats.writeMission(mission, out);
    return out.toByteArray();
  }

  private static void play(GameSessionTest.Game game, double seconds) {
    for (int f = 0; f < Math.round(seconds * 60); f++) {
      game.session.frame(GameSessionTest.FRAME);
    }
  }

  @Test
  @Krav("FX_R11.28")
  void aTestPlayStartsFromTheCheckpointAnEarlierOneSavedWithTheMissionsStateAsSaved() {
    GameSessionTest.Game game =
        TestPlayPanelTest.testPlayed("missions/kontroll.json", checkpointMission(2));
    // The first test play: thrust a while, so that the world has moved, then on past the
    // checkpoint saved at two seconds.
    game.session.input().keyDown("Up");
    play(game, 0.5);
    game.session.input().keyUp("Up");
    play(game, 2.5);
    MissionStatus first = game.session.view().mission();
    assertNotNull(first.checkpoint(), "a checkpoint was saved");
    assertEquals(
        List.of(112), first.checkpoint().counters(), "two seconds, a hundred at medium, ten more");
    assertEquals(List.of(113), first.counters(), "and the play went on past it");
    game.press("Escape");
    game.session.frame(GameSessionTest.FRAME);
    EditorSession editor = game.session.editor();
    assertNotNull(editor, "back in the editor");

    // The mission's page offers the checkpoint, two seconds in; played hard from now on, the
    // checkpoint is still played at the level it was saved at.
    editor.tool(EditorSession.Tool.MISSION);
    EditorMissionTest.choose(editor, "mission.difficulty", "svår");
    EditorSession.PropertyRow resume = EditorMissionTest.row(editor, "mission.fromCheckpoint");
    assertEquals(EditorSession.Kind.BUTTON, resume.kind());
    assertEquals("2.0 s in i provspelet", resume.value());
    editor.choose("mission.fromCheckpoint", 0);
    game.session.frame(GameSessionTest.FRAME);
    assertTrue(game.session.matchVisible(), String.valueOf(editor.status()));
    MissionStatus resumed = game.session.view().mission();
    assertEquals(2.0, resumed.seconds(), 1e-9, "the play begins where the checkpoint was saved");
    assertEquals(first.checkpoint().counters(), resumed.counters(), "with its counters as saved");
    assertEquals(first.checkpoint().goals(), resumed.goals(), "and its goals");
    assertEquals(first.checkpoint(), resumed.checkpoint(), "and the checkpoint itself saved");
    List<String> panel = TestPlayPanelTest.panel(game);
    int events = panel.indexOf("Utlösta händelser:");
    assertEquals(
        List.of("  1.0 s  sekund", "  1.0 s  mellan", "  2.0 s  sekund", "  2.0 s  spara"),
        panel.subList(events + 1, events + 5),
        "the events set off on the way are in the panel");
    assertTrue(panel.get(1).matches("Tid 2\\.\\d s   Bränsle [1-9]\\d*"), "fuel burnt: " + panel);
    // It goes on from there as a test play.
    play(game, 1.2);
    assertEquals(List.of(113), game.session.view().mission().counters());
    game.press("Escape");
    game.session.frame(GameSessionTest.FRAME);
  }

  @Test
  @Krav("FX_R11.28")
  void aMissionChangedSoThatThePlayNoLongerSavesTheCheckpointThenIsRefusedWithAWord() {
    GameSessionTest.Game game =
        TestPlayPanelTest.testPlayed("missions/kontroll.json", checkpointMission(2));
    play(game, 2.5);
    game.press("Escape");
    game.session.frame(GameSessionTest.FRAME);
    EditorSession editor = game.session.editor();
    editor.tool(EditorSession.Tool.MISSION);
    assertEquals(
        EditorSession.Kind.BUTTON, EditorMissionTest.row(editor, "mission.fromCheckpoint").kind());
    // The checkpoint's event now at five seconds: the steps of the earlier play save none at two.
    EditorMissionTest.choose(editor, "mission.part", "händelse: spara");
    editor.enter("events.2.when.value", "5");
    EditorMissionTest.choose(editor, "mission.part", "uppdraget");
    editor.choose("mission.fromCheckpoint", 0);
    game.session.frame(GameSessionTest.FRAME);
    assertFalse(game.session.matchVisible());
    assertEquals(
        "Provspelet kan inte börja: Provspelet når inte längre kontrollpunkten 2.0 s in, sedan"
            + " banan eller uppdraget ändrats; provspela fram till den igen.",
        editor.status());
  }

  /** Plays the mission past its first checkpoint and goes back to the editor's mission tool. */
  private static GameSessionTest.Game playedPastTheFirstCheckpoint() {
    GameSessionTest.Game game =
        TestPlayPanelTest.testPlayed("missions/kontroll.json", checkpointMission(2));
    play(game, 2.5);
    backToTheMissionTool(game);
    return game;
  }

  private static void backToTheMissionTool(GameSessionTest.Game game) {
    game.press("Escape");
    game.session.frame(GameSessionTest.FRAME);
    assertNotNull(game.session.editor(), "back in the editor");
    game.session.editor().tool(EditorSession.Tool.MISSION);
  }

  @Test
  @Krav("FX_R11.28")
  void aCheckpointNowSavedInTheSameStepButAtAnotherPlaceIsRefused() {
    GameSessionTest.Game game = playedPastTheFirstCheckpoint();
    EditorSession editor = game.session.editor();
    // The checkpoint's place moved 100 e: the steps of the earlier play still save one at two
    // seconds, but not the one that was saved.
    EditorMissionTest.choose(editor, "mission.part", "händelse: spara");
    editor.enter("events.2.actions.1.x", "700");
    assertEquals(700, editor.mission().events().get(2).actions().get(1).x());
    EditorMissionTest.choose(editor, "mission.part", "uppdraget");
    editor.choose("mission.fromCheckpoint", 0);
    game.session.frame(GameSessionTest.FRAME);
    assertFalse(game.session.matchVisible());
    assertEquals(
        "Provspelet kan inte börja: Provspelet når inte längre kontrollpunkten 2.0 s in, sedan"
            + " banan eller uppdraget ändrats; provspela fram till den igen.",
        editor.status());
  }

  @Test
  @Krav("FX_R11.28")
  void aTestPlayThatSavesNoCheckpointLeavesTheOneSavedBefore() {
    GameSessionTest.Game game = playedPastTheFirstCheckpoint();
    EditorSession editor = game.session.editor();
    // Played again from the start for half a second: no checkpoint is saved.
    editor.command(EditorSession.Command.TEST_PLAY);
    game.session.frame(GameSessionTest.FRAME);
    assertTrue(game.session.matchVisible(), String.valueOf(editor.status()));
    play(game, 0.5);
    assertEquals(null, game.session.view().mission().checkpoint());
    backToTheMissionTool(game);
    EditorSession.PropertyRow resume = EditorMissionTest.row(editor, "mission.fromCheckpoint");
    assertEquals(EditorSession.Kind.BUTTON, resume.kind());
    assertEquals("2.0 s in i provspelet", resume.value(), "the earlier play's is still offered");
    editor.choose("mission.fromCheckpoint", 0);
    game.session.frame(GameSessionTest.FRAME);
    assertTrue(game.session.matchVisible(), String.valueOf(editor.status()));
    assertEquals(2.0, game.session.view().mission().seconds(), 1e-9);
  }

  @Test
  @Krav("FX_R11.28")
  void aCheckpointSavedInAPlayFromACheckpointIsTheOneOfferedNext() {
    GameSessionTest.Game game = playedPastTheFirstCheckpoint();
    EditorSession editor = game.session.editor();
    editor.choose("mission.fromCheckpoint", 0);
    game.session.frame(GameSessionTest.FRAME);
    assertTrue(game.session.matchVisible(), String.valueOf(editor.status()));
    // From two seconds on past four, where the mission saves its second checkpoint.
    play(game, 2.5);
    MissionStatus second = game.session.view().mission().checkpoint();
    assertEquals(List.of(1114), second.counters(), "a thousand more at four seconds");
    backToTheMissionTool(game);
    assertEquals(
        "4.0 s in i provspelet",
        EditorMissionTest.row(editor, "mission.fromCheckpoint").value(),
        "the latest saved");
    // It is reached through the steps of both plays: the first's two seconds and the second's.
    editor.choose("mission.fromCheckpoint", 0);
    game.session.frame(GameSessionTest.FRAME);
    assertTrue(game.session.matchVisible(), String.valueOf(editor.status()));
    MissionStatus resumed = game.session.view().mission();
    assertEquals(4.0, resumed.seconds(), 1e-9);
    assertEquals(List.of(1114), resumed.counters());
    assertEquals(second, resumed.checkpoint());
  }
}
