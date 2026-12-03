package net.force2dev.fysix2.clientcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.io.ByteArrayInputStream;
import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.clientcore.api.EditorSession;
import net.force2dev.fysix2.clientcore.api.EditorSession.Tool;
import net.force2dev.fysix2.format.api.FormatException;
import net.force2dev.fysix2.format.api.Formats;
import net.force2dev.fysix2.format.api.MissionChecks;
import net.force2dev.fysix2.format.api.MissionDef;
import net.force2dev.fysix2.format.api.MissionFields;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * Every type of goal, trigger, condition and action of the mission format is made in the editor's
 * forms, without programming (FX_R01.11, FX_R10.14, docs/adr/0071). The walk takes its types from
 * the format's own lists, so that a type added to the format without a form, words or an example in
 * the editor's defaults fails it; and the mission made is saved, read back, found whole against its
 * level, and test played.
 */
class MissionFormsTest {

  private static EditorSession.PropertyRow row(EditorSession editor, String path) {
    return EditorSessionTest.row(editor, path);
  }

  private static boolean hasRow(EditorSession editor, String path) {
    return editor.properties().stream().anyMatch(r -> r.path().equals(path));
  }

  /**
   * A level with an object of every kind a mission's field can name, clear of the point (500, 500),
   * where the places of explosions, the camera, checkpoints and moves are left.
   */
  private static void everyKind(EditorSession editor, EditorHand hand) {
    editor.tool(Tool.ZONE);
    hand.click(1500, 3000);
    hand.click(2000, 3000);
    hand.click(2000, 3500);
    hand.click(1500, 3500);
    hand.key("Enter");
    editor.tool(Tool.WALL);
    hand.click(5200, 3200);
    hand.click(5600, 3200);
    hand.click(5600, 3600);
    hand.key("Enter");
    for (Object[] each :
        new Object[][] {
          {Tool.GATE, 2500, 3200},
          {Tool.PAD, 4500, 600},
          {Tool.GRAVITY_POINT, 4800, 3300},
          {Tool.PICKUP, 2200, 1500},
          {Tool.CARGO, 2600, 1500},
          {Tool.DOOR, 3600, 1500},
          {Tool.TURRET, 4000, 3500},
          {Tool.FREE_BODY, 1800, 1200},
          {Tool.CONTAINER, 3500, 3000},
          {Tool.MINE, 4200, 2600},
        }) {
      editor.tool((Tool) each[0]);
      hand.click((Integer) each[1], (Integer) each[2]);
    }
    // A body going round, for an orbit to stop.
    editor.tool(Tool.BODY);
    hand.click(3000, 2400);
    editor.choose("orbit", 1);
    // A computer ship in a group, for a group to send.
    editor.tool(Tool.ENEMY);
    hand.click(5000, 1200);
    editor.tool(Tool.GROUP);
    hand.click(5000, 1200);
  }

  /** Chooses a part's type in its row, by the format's list. */
  private static void type(
      EditorSession editor, Class<? extends Record> part, String path, String type) {
    EditorSession.PropertyRow row = row(editor, path + ".type");
    assertEquals(MissionFields.types(part).size(), row.choices().size(), path);
    editor.choose(path + ".type", MissionFields.types(part).indexOf(type));
    Object made = EditorMissionTest.read(editor.mission(), path + ".type");
    assertEquals(type, made, path);
    // Every field the type uses has a row, with a label and help in the interface's words.
    List<String> fields = new ArrayList<>(MissionFields.always(part));
    fields.addAll(MissionFields.used(part, type));
    for (String field : fields) {
      assertTrue(hasRow(editor, path + "." + field), path + "." + field + " of " + type);
      EditorSession.PropertyRow shown = row(editor, path + "." + field);
      assertTrue(!shown.label().isBlank() && !shown.help().isBlank(), shown.toString());
    }
  }

  /** Where the format's check names a part, as in {@code goals[goal-2]}. */
  private static String where(MissionDef mission, String path) {
    String[] steps = path.split("\\.", -1);
    StringBuilder where = new StringBuilder(steps[0]);
    Object list = steps[0].equals("goals") ? mission.goals() : mission.events();
    Record entry = (Record) ((List<?>) list).get(Integer.parseInt(steps[1]));
    where.append('[').append(EditorMissionTest.read(entry, "id")).append(']');
    for (int i = 2; i < steps.length; i++) {
      if (steps[i].matches("\\d+")) {
        where.append('[').append(steps[i]).append(']');
      } else {
        where.append('.').append(steps[i]);
      }
    }
    return where.toString();
  }

  /**
   * Fills in, in the part's own rows, what the format's check says the part lacks: a name chosen
   * among those offered, or a number typed, until the check finds nothing of it.
   */
  private static void makeWhole(EditorSession editor, String path) {
    List<String> filled = new ArrayList<>();
    for (int tries = 0; tries < 8; tries++) {
      String problem;
      try {
        MissionChecks.structure(editor.mission(), "m");
        return;
      } catch (FormatException e) {
        problem = e.getMessage().substring("m: ".length());
      }
      String where = where(editor.mission(), path) + ".";
      if (!problem.startsWith(where)) {
        return;
      }
      List<String> fields =
          List.of(problem.substring(where.length(), problem.indexOf(':')).split(", ", -1));
      String field =
          fields.stream()
              .filter(f -> !filled.contains(f))
              .findFirst()
              .orElseThrow(() -> new AssertionError("cannot make whole: " + problem));
      filled.add(field);
      EditorSession.PropertyRow row = row(editor, path + "." + field);
      switch (row.kind()) {
        case CHOICE -> editor.choose(row.path(), 1);
        case CHOICES -> editor.choose(row.path(), 0);
        case NUMBER -> editor.enter(row.path(), "1");
        default -> fail("cannot fill " + row);
      }
    }
    fail("not made whole: " + path);
  }

  @Test
  @Krav({"FX_R01.11", "FX_R10.14", "FX_R11.11"})
  void everyGoalTriggerConditionAndActionOfTheFormatIsMadeInTheFormsAndTheMissionIsPlayed() {
    GameSessionTest.Game game = EditorSessionTest.inEditor();
    EditorSession editor = game.session.editor();
    EditorHand hand = new EditorHand(editor);
    everyKind(editor, hand);
    editor.tool(Tool.MISSION);
    editor.choose("mission.new", 0);
    // The mission's own fields, each a row of its page: every field of the format but its version
    // and its lists of parts and names, which have pages and buttons of their own.
    for (java.lang.reflect.RecordComponent field : MissionDef.class.getRecordComponents()) {
      String name = field.getName();
      if (field.getType() == MissionDef.Start.class) {
        for (java.lang.reflect.RecordComponent inner :
            MissionDef.Start.class.getRecordComponents()) {
          assertTrue(hasRow(editor, "start." + inner.getName()), inner.getName());
        }
      } else if (!name.equals("formatVersion") && field.getType() != List.class) {
        assertTrue(hasRow(editor, name), name);
      }
    }
    editor.enter("briefing", "Allt på en gång.");
    editor.enter("timeLimit", "900");
    editor.enter("start.lives", "5");
    EditorMissionTest.choose(editor, "start.ability", "Efterbrännare");
    List<String> parts = row(editor, "mission.part").choices();
    editor.choose("mission.part", parts.size() - 1);
    for (String list : List.of("texts", "counters", "flags", "timers")) {
      editor.choose("mission.add." + list, 0);
    }
    // A goal of every type, in the format's order.
    List<String> goals = MissionDef.Goal.TYPES;
    for (int g = 0; g < goals.size(); g++) {
      editor.choose("mission.addGoal", 0);
      String path = "goals." + g;
      type(editor, MissionDef.Goal.class, path, goals.get(g));
      makeWhole(editor, path);
    }
    // An event for every trigger.
    List<String> triggers = MissionDef.Trigger.TYPES;
    for (int t = 0; t < triggers.size(); t++) {
      editor.choose("mission.addEvent", 0);
      String path = "events." + t + ".when";
      type(editor, MissionDef.Trigger.class, path, triggers.get(t));
      makeWhole(editor, path);
    }
    // Every condition on the first event, every action on the second.
    EditorMissionTest.choose(editor, "mission.part", "händelse: event-1");
    List<String> conditions = MissionDef.Condition.TYPES;
    for (int c = 0; c < conditions.size(); c++) {
      editor.choose("mission.addCondition", 0);
      String path = "events.0.conditions." + c;
      type(editor, MissionDef.Condition.class, path, conditions.get(c));
      makeWhole(editor, path);
    }
    EditorMissionTest.choose(editor, "mission.part", "händelse: event-2");
    List<String> actions = MissionDef.Action.TYPES;
    for (int a = 0; a < actions.size(); a++) {
      editor.choose("mission.addAction", 0);
      String path = "events.1.actions." + a;
      type(editor, MissionDef.Action.class, path, actions.get(a));
      makeWhole(editor, path);
    }

    // Saved through the format and read back: every type is in the file, as made.
    editor.saveAsOwn("alla");
    assertEquals("Sparad som banor/alla.json med uppdraget missions/alla.json.", editor.status());
    MissionDef saved =
        Formats.readMission(
            new ByteArrayInputStream(game.home.files.get("missions/alla.json")), "alla");
    assertEquals(editor.mission(), saved);
    assertEquals(goals, saved.goals().stream().map(MissionDef.Goal::type).toList());
    assertEquals(triggers, saved.events().stream().map(e -> e.when().type()).toList());
    assertEquals(
        conditions,
        saved.events().get(0).conditions().stream().map(MissionDef.Condition::type).toList());
    assertEquals(
        actions, saved.events().get(1).actions().stream().map(MissionDef.Action::type).toList());
    // Whole against its level, and played: the simulation takes it.
    assertEquals(List.of(), MissionChecks.references(saved, editor.level()));
    List<String> problems = new ArrayList<>();
    editor.problems().forEach(r -> problems.add(r.text()));
    assertTrue(
        problems.stream().noneMatch(p -> p.contains("mission")),
        "no problem of the mission: " + problems);
    editor.command(EditorSession.Command.TEST_PLAY);
    game.session.frame(GameSessionTest.FRAME);
    assertTrue(game.session.matchVisible(), "test played: " + editor.status());
    assertEquals(MissionDef.Goal.TYPES.size(), game.session.view().mission().goals().size());
  }
}
