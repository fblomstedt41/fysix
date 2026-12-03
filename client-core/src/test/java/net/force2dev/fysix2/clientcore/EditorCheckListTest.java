package net.force2dev.fysix2.clientcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.clientcore.api.EditorSession;
import net.force2dev.fysix2.clientcore.api.EditorSession.Command;
import net.force2dev.fysix2.clientcore.api.EditorSession.Tool;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * The check's list in the editor's window (FX_R11.12), for the two parts of the check that came
 * with the missions: a goal that names a zone or an object the level lacks, and a mode without what
 * it needs.
 */
class EditorCheckListTest {

  private static List<String> problems(EditorSession editor) {
    List<String> lines = new ArrayList<>();
    editor.problems().forEach(line -> lines.add(line.text()));
    return lines;
  }

  private static int line(EditorSession editor, String saying) {
    List<String> lines = problems(editor);
    for (int i = 0; i < lines.size(); i++) {
      if (lines.get(i).contains(saying)) {
        return i;
      }
    }
    throw new AssertionError("no problem says '" + saying + "' among " + lines);
  }

  @Test
  @Krav("FX_R11.12")
  void theWindowListsAGoalThatNamesWhatTheLevelLacksAndAModeWithoutWhatItNeeds() {
    GameSessionTest.Game game = EditorSessionTest.inEditor();
    EditorHand hand = new EditorHand(game.session.editor());
    EditorSession editor = EditorMissionTest.withObjects(game, hand);
    // A goal to hold the zone and a goal to destroy the container, each chosen by a click.
    editor.tool(Tool.MISSION);
    EditorMissionTest.press(editor, "mission.new");
    EditorMissionTest.press(editor, "mission.addGoal");
    EditorMissionTest.choose(editor, "goals.0.type", "hålla en zon");
    hand.click(1500, 1200);
    assertEquals("zone-1", editor.mission().goals().get(0).place());
    EditorMissionTest.press(editor, "mission.addGoal");
    EditorMissionTest.choose(editor, "goals.1.type", "förstöra");
    hand.click(4000, 3000);
    assertEquals(List.of("container-1"), editor.mission().goals().get(1).objects());
    assertTrue(
        problems(editor).stream().noneMatch(text -> text.contains("goals[")),
        problems(editor).toString());

    // The zone and the container removed: each goal is listed as an error, by its name.
    editor.tool(Tool.SELECT);
    hand.click(1500, 1200);
    hand.shiftClick(4000, 3000);
    editor.command(Command.DELETE);
    String zoneGone = "mission: goals[goal-1].place: the level has no zone named 'zone-1'";
    assertEquals("Fel: " + zoneGone, problems(editor).get(line(editor, zoneGone)));
    int objectGone = line(editor, "mission: goals[goal-2].objects");
    assertTrue(
        problems(editor).get(objectGone).startsWith("Fel: ")
            && problems(editor).get(objectGone).contains("'container-1'"),
        problems(editor).toString());
    // Its line takes the mission tool, with the goal in hand.
    editor.showProblem(objectGone);
    assertTrue(editor.tools().get(List.of(Tool.values()).indexOf(Tool.MISSION)).active());
    assertEquals("mål: goal-2", EditorSessionTest.row(editor, "mission.part").value());
    // Put back, neither is listed.
    editor.command(Command.UNDO);
    assertTrue(
        problems(editor).stream().noneMatch(text -> text.contains("goals[")),
        problems(editor).toString());
    // A change of the mission alone: the container turned off in the goal's own row, which
    // leaves the goal nothing to destroy, and on again. The list follows each time.
    List<String> objects = EditorSessionTest.row(editor, "goals.1.objects").choices();
    editor.choose("goals.1.objects", objects.indexOf("container-1"));
    assertEquals(List.of(), editor.mission().goals().get(1).objects());
    assertTrue(
        problems(editor).get(line(editor, "mission: goals[goal-2]")).startsWith("Fel: "),
        problems(editor).toString());
    editor.choose("goals.1.objects", objects.indexOf("container-1"));
    assertTrue(
        problems(editor).stream().noneMatch(text -> text.contains("goals[")),
        problems(editor).toString());

    // A mode without what it needs: the level made for races too, which need a gate.
    editor.tool(Tool.SELECT);
    List<String> modes = EditorSessionTest.row(editor, "modes").choices();
    editor.choose("modes", modes.indexOf("lopp"));
    assertEquals(
        "Fel: gates: a level for races needs at least one",
        problems(editor).get(line(editor, "gates: ")));
    editor.tool(Tool.GATE);
    hand.click(3000, 3000);
    assertTrue(
        problems(editor).stream().noneMatch(text -> text.contains("gates: ")),
        problems(editor).toString());
  }
}
