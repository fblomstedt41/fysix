package net.force2dev.fysix2.editorcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.util.List;
import net.force2dev.fysix2.editorcore.api.Edit;
import net.force2dev.fysix2.editorcore.api.EditorDefaults;
import net.force2dev.fysix2.editorcore.api.LevelCheck;
import net.force2dev.fysix2.editorcore.api.LevelDocument;
import net.force2dev.fysix2.editorcore.api.ObjectKind;
import net.force2dev.fysix2.editorcore.api.Problem;
import net.force2dev.fysix2.editorcore.internal.RecordFields;
import net.force2dev.fysix2.format.api.FormatException;
import net.force2dev.fysix2.format.api.Formats;
import net.force2dev.fysix2.format.api.MissionChecks;
import net.force2dev.fysix2.format.api.MissionDef;
import net.force2dev.fysix2.format.api.MissionFields;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * A level edited with its mission (docs/adr/0071): the mission's fields set, its parts given types,
 * entries added and removed, names renamed where the mission names them, and the mission saved
 * through the format.
 */
class MissionDocumentTest {

  private static MissionDef saved(LevelDocument document) {
    byte[] file = document.missionFile("missions/test.json");
    return Formats.readMission(new ByteArrayInputStream(file), "missions/test.json");
  }

  private static List<String> messages(LevelDocument document) {
    return LevelCheck.check(document.level(), document.mission(), Shipped.play()).stream()
        .map(Problem::message)
        .toList();
  }

  @Test
  @Krav("FX_R11.11")
  void aMissionIsEditedWithItsLevelAndSavedThroughTheFormatReadingBackEqual() {
    LevelDocument document = Shipped.provMission();
    assertEquals("Provuppdraget", document.mission().name());
    assertEquals("missions/prov.json", document.missionFileName());
    assertFalse(document.modified());
    assertEquals(List.of(), messages(document), "the test mission is whole");
    document.apply(new Edit.SetMissionField("name", "Prov två"));
    document.apply(new Edit.SetMissionField("start.lives", 5));
    document.apply(new Edit.SetMissionField("goals.0.count", 2));
    document.apply(new Edit.SetMissionField("events.1.actions.1.name", "start"));
    assertTrue(document.modified());
    MissionDef mission = document.mission();
    assertEquals("Prov två", mission.name());
    assertEquals(5, mission.start().lives());
    assertEquals(2, mission.goals().get(0).count());
    assertEquals("start", mission.events().get(1).actions().get(1).name());
    MissionDef back = saved(document);
    assertEquals(mission, back, "saved through the format's writer, it reads back equal");
    MissionChecks.structure(back, "back");
    document.saved("levels/uppdragsprov.json", "missions/prov-2.json");
    assertFalse(document.modified());
    assertEquals("missions/prov-2.json", document.missionFileName());
    // Undone, the mission's fields come back as they were.
    document.apply(new Edit.SetMissionField("timeLimit", 30));
    document.undo();
    assertEquals(600, document.mission().timeLimit());
    assertFalse(document.modified());
  }

  @Test
  @Krav("FX_R11.11")
  void aPartGivenAnotherTypeKeepsWhatBothUseAlikeAndEmptiesWhatTheNewTypeDoesNotUse() {
    LevelDocument document = Shipped.provMission();
    EditorDefaults defaults = Shipped.defaults();
    // The goal to collect, made a goal to reach: its place names pads and zones for both, but a
    // place to reach is also a gate, so it is chosen again; the count it no longer uses goes.
    document.apply(new Edit.SetMissionField("goals.0.type", MissionDef.Goal.REACH));
    MissionDef.Goal reach = document.mission().goals().get(0);
    assertEquals(MissionDef.Goal.REACH, reach.type());
    assertEquals("kristallerna", reach.id(), "its name and text stay");
    assertEquals("", reach.place(), "named anew: what a place to reach names is not the same");
    assertEquals(0, reach.count());
    assertTrue(reach.required(), "the settings every goal has stay");
    MissionDef.Goal example = defaults.missionPart(MissionDef.Goal.class, MissionDef.Goal.REACH);
    assertEquals(example.maxSpeed(), reach.maxSpeed());
    // To hold, which also uses a place, but only a zone; and its seconds from the defaults.
    document.apply(new Edit.SetMissionField("goals.0.place", "porten"));
    document.apply(new Edit.SetMissionField("goals.0.type", MissionDef.Goal.HOLD));
    assertEquals("", document.mission().goals().get(0).place(), "a gate is no place to hold");
    document.apply(new Edit.SetMissionField("goals.0.place", "utkiken"));
    MissionDef.Goal hold = document.mission().goals().get(0);
    assertEquals(
        defaults.missionPart(MissionDef.Goal.class, MissionDef.Goal.HOLD).seconds(),
        hold.seconds());
    assertEquals(0, hold.maxSpeed(), "a field the type does not use is emptied");
    // A trigger and an action: the fields of the new type, with no name of the defaults' chosen.
    document.apply(new Edit.SetMissionField("events.0.when.type", MissionDef.Trigger.ZONE));
    MissionDef.Trigger when = document.mission().events().get(0).when();
    assertEquals("", when.zone());
    assertEquals("enter", when.option());
    document.apply(new Edit.SetMissionField("events.0.actions.0.type", MissionDef.Action.EXPLODE));
    MissionDef.Action blast = document.mission().events().get(0).actions().get(0);
    assertEquals("", blast.name(), "the text it named is let go");
    assertEquals(
        defaults.missionPart(MissionDef.Action.class, MissionDef.Action.EXPLODE).value(),
        blast.value());
    // Every part the type does not use is empty, so the format takes it.
    document.apply(new Edit.SetMissionField("events.0.when.zone", "utkiken"));
    assertEquals(document.mission(), saved(document));
    assertThrows(
        IllegalArgumentException.class,
        () -> document.apply(new Edit.SetMissionField("goals.0.type", "fly")));
  }

  @Test
  @Krav("FX_R11.11")
  void aSettingEveryTypeHasAndAFieldFilledInAreKeptAndAnEmptyOneTakesTheDefaults() {
    LevelDocument document = Shipped.provMission();
    EditorDefaults defaults = Shipped.defaults();
    // A goal to reach a gate fast: its least speed filled in, and made optional.
    document.apply(new Edit.SetMissionField("goals.3.minSpeed", 150));
    assertEquals(false, document.mission().goals().get(3).required());
    document.apply(new Edit.SetMissionField("goals.3.type", MissionDef.Goal.AEROBATICS));
    MissionDef.Goal kept = document.mission().goals().get(3);
    assertEquals(150, kept.minSpeed(), "a speed both use, filled in, is kept");
    assertEquals(false, kept.required(), "optional, as every goal may be");
    // Back to reaching, with no least speed: aerobatics with none takes the defaults' speed, so
    // that the goal asks for something.
    document.apply(new Edit.SetMissionField("goals.3.type", MissionDef.Goal.REACH));
    document.apply(new Edit.SetMissionField("goals.3.minSpeed", 0));
    document.apply(new Edit.SetMissionField("goals.3.type", MissionDef.Goal.AEROBATICS));
    assertEquals(
        defaults.missionPart(MissionDef.Goal.class, MissionDef.Goal.AEROBATICS).minSpeed(),
        document.mission().goals().get(3).minSpeed());
    MissionChecks.structure(document.mission(), "goals");
  }

  @Test
  @Krav({"FX_R11.11", "FX_R10.10"})
  void aNewMissionGivesNoStarAndAStarAddedAsksAsMuchAsTheOneBeforeItUpToThree() {
    LevelDocument document = LevelDocument.create(Shipped.defaults());
    document.apply(new Edit.SetMission(Shipped.defaults().newMission("banor/ny.json")));
    assertEquals(List.of(), document.mission().stars(), "a new mission gives none");
    document.apply(new Edit.AddMissionEntry("stars"));
    MissionDef.Star first = Shipped.defaults().missionTemplate().stars().get(0);
    assertEquals(List.of(first), document.mission().stars(), "the first as the defaults'");
    document.apply(new Edit.SetMissionField("stars.0.damage", 80.0));
    document.apply(new Edit.AddMissionEntry("stars"));
    assertEquals(
        document.mission().stars().get(0),
        document.mission().stars().get(1),
        "the next as the one before it");
    document.apply(new Edit.AddMissionEntry("stars"));
    assertEquals(MissionDef.MOST_STARS, document.mission().stars().size());
    assertThrows(
        IllegalArgumentException.class,
        () -> document.apply(new Edit.AddMissionEntry("stars")),
        "a fourth star");
    document.apply(new Edit.RemoveMissionEntry("stars.2"));
    assertEquals(2, document.mission().stars().size());
  }

  @Test
  @Krav("FX_R11.11")
  void newEntriesHaveNamesOfTheirOwnAndNoNameOfTheDefaultsLevel() {
    LevelDocument document = LevelDocument.create(Shipped.defaults());
    assertNull(document.mission());
    assertThrows(
        IllegalArgumentException.class,
        () -> document.apply(new Edit.AddMissionEntry("goals")),
        "a level without a mission has none to add to");
    document.apply(new Edit.SetMission(Shipped.defaults().newMission("banor/ny.json")));
    assertEquals("banor/ny.json", document.mission().level());
    for (String list :
        List.of("goals", "goals", "events", "texts", "counters", "flags", "timers")) {
      document.apply(new Edit.AddMissionEntry(list));
    }
    document.apply(new Edit.AddMissionEntry("events.0.conditions"));
    document.apply(new Edit.AddMissionEntry("events.0.actions"));
    MissionDef mission = document.mission();
    assertEquals(List.of("goal-1", "goal-2"), mission.goals().stream().map(g -> g.id()).toList());
    assertEquals("event-1", mission.events().get(0).id());
    assertEquals("text-1", mission.texts().get(0).id());
    assertEquals(List.of("counter-1"), mission.counters());
    assertEquals(List.of("flag-1"), mission.flags());
    assertEquals(List.of("timer-1"), mission.timers());
    assertEquals(MissionDef.Goal.TYPES.get(0), mission.goals().get(0).type());
    assertEquals("", mission.goals().get(0).place(), "no name of the defaults' level");
    assertEquals(
        MissionDef.Condition.TYPES.get(0), mission.events().get(0).conditions().get(0).type());
    assertEquals("", mission.events().get(0).conditions().get(0).name());
    // Made whole, the mission is saved: goals that need no place, the action's text chosen, and
    // the condition's counter.
    document.apply(new Edit.SetMissionField("goals.0.type", MissionDef.Goal.SURVIVE));
    document.apply(new Edit.SetMissionField("goals.1.type", MissionDef.Goal.SURVIVE));
    document.apply(new Edit.SetMissionField("events.0.actions.0.name", "text-1"));
    document.apply(new Edit.SetMissionField("events.0.conditions.0.name", "counter-1"));
    assertEquals(document.mission(), saved(document), "whole: the format takes it");
    // Removed, an entry leaves what named it naming one that is missing: the one thing wrong.
    document.apply(new Edit.RemoveMissionEntry("counters.0"));
    assertEquals(List.of(), document.mission().counters());
    assertEquals("counter-1", document.mission().events().get(0).conditions().get(0).name());
    FormatException refused =
        assertThrows(FormatException.class, () -> document.missionFile("missions/ny.json"));
    assertEquals(
        "missions/ny.json: events[event-1].conditions[0].name: the mission has no counter named"
            + " 'counter-1'",
        refused.getMessage());
    document.undo();
    document.apply(new Edit.RemoveMissionEntry("events.0.actions.0"));
    assertEquals(List.of(), document.mission().events().get(0).actions());
    document.apply(new Edit.SetMission(null));
    assertNull(document.mission());
    document.undo();
    assertEquals("banor/ny.json", document.mission().level(), "taken away and given back");
  }

  @Test
  @Krav("FX_R10.12")
  void anObjectRenamedInTheLevelIsRenamedInTheMissionsGoalsAndEventsAsOneStep() {
    LevelDocument document = Shipped.provMission();
    document.apply(new Edit.SetField(document.idOf(ObjectKind.PAD, 0), "id", "hemmabasen"));
    document.apply(new Edit.SetField(document.idOf(ObjectKind.ZONE, 0), "id", "toppen"));
    document.apply(new Edit.SetField(document.idOf(ObjectKind.FREE_BODY, 0), "id", "blocket"));
    document.apply(new Edit.SetField(document.idOf(ObjectKind.CONTAINER, 0), "id", "tanken"));
    document.apply(new Edit.SetField(document.idOf(ObjectKind.ENEMY, 0), "id", "väktaren"));
    MissionDef mission = document.mission();
    assertEquals("hemmabasen", mission.goals().get(0).place());
    assertEquals(List.of("blocket"), mission.goals().get(1).objects());
    assertEquals(List.of("tanken"), mission.goals().get(2).objects());
    assertEquals(List.of("väktaren"), mission.goals().get(4).objects());
    assertEquals("toppen", mission.events().get(1).when().zone());
    assertEquals("tanken", mission.events().get(4).when().object());
    assertEquals("blocket", mission.events().get(5).when().object());
    assertEquals(List.of(), messages(document), "every name the mission holds is found");
    // The level's own name of a goal is the mission's: renaming the pad leaves the goal's name.
    assertEquals("kristallerna", mission.goals().get(0).id());
    document.undo();
    assertEquals(List.of("vakten"), document.mission().goals().get(4).objects(), "undone too");
    assertEquals("vakten", document.level().enemies().get(0).id());
  }

  @Test
  @Krav("FX_R10.12")
  void anObjectRenamedInAListOfSeveralNamesLeavesTheOtherNamesOfTheListAsTheyWere() {
    // The goal to protect names two objects: the fuel store and the boulder.
    LevelDocument document = Shipped.provMission();
    document.apply(
        new Edit.SetMissionField("goals.2.objects", List.of("bränslelagret", "stenblocket")));
    assertEquals(
        List.of("bränslelagret", "stenblocket"), document.mission().goals().get(2).objects());
    // The second of the list renamed: the first stays, and the order.
    document.apply(new Edit.SetField(document.idOf(ObjectKind.FREE_BODY, 0), "id", "blocket"));
    assertEquals(List.of("bränslelagret", "blocket"), document.mission().goals().get(2).objects());
    assertEquals(List.of("blocket"), document.mission().goals().get(1).objects());
    // The first renamed: the second stays.
    document.apply(new Edit.SetField(document.idOf(ObjectKind.CONTAINER, 0), "id", "tanken"));
    assertEquals(List.of("tanken", "blocket"), document.mission().goals().get(2).objects());
    assertEquals(
        List.of("tanken", "blocket"), saved(document).goals().get(2).objects(), "and is saved so");
    document.undo();
    assertEquals(List.of("bränslelagret", "blocket"), document.mission().goals().get(2).objects());
  }

  @Test
  @Krav("FX_R10.12")
  void aGroupRenamedIsRenamedInTheMissionAndTheMissionsOwnNamesWhereItNamesThem() {
    LevelDocument document = Shipped.provMission();
    document.apply(new Edit.SetField(document.idOf(ObjectKind.ENEMY, 0), "group", "vakter"));
    document.apply(new Edit.SetMissionField("goals.1.group", "vakter"));
    document.apply(new Edit.SetMissionField("goals.1.objects", List.of()));
    document.apply(new Edit.AddMissionEntry("events"));
    document.apply(new Edit.AddMissionEntry("events.6.actions"));
    document.apply(new Edit.SetMissionField("events.6.actions.0.type", MissionDef.Action.SEND));
    document.apply(new Edit.SetMissionField("events.6.actions.0.name", "vakter"));
    document.apply(new Edit.RenameGroup("vakter", "patrull"));
    assertEquals("patrull", document.mission().goals().get(1).group());
    assertEquals("patrull", document.mission().events().get(6).actions().get(0).name());
    // The mission's own: a goal, a text and a counter renamed where the mission names them.
    document.apply(new Edit.SetMissionField("goals.1.id", "blocket"));
    document.apply(new Edit.SetMissionField("texts.1.id", "utsikten"));
    document.apply(new Edit.SetMissionField("counters.0", "fynd"));
    MissionDef mission = document.mission();
    assertEquals("blocket", mission.events().get(1).actions().get(0).name());
    assertEquals("utsikten", mission.events().get(1).actions().get(1).name());
    assertEquals("fynd", mission.events().get(2).actions().get(0).name());
    assertEquals("fynd", mission.events().get(3).when().name());
    assertEquals(mission, saved(document));
    assertThrows(
        IllegalArgumentException.class,
        () -> document.apply(new Edit.SetMissionField("goals.1.id", "porten")),
        "a name another goal has");
    assertThrows(
        IllegalArgumentException.class,
        () -> document.apply(new Edit.SetMissionField("counters.0", " ")),
        "an empty name");
  }

  private static void set(LevelDocument document, String path, Object value) {
    document.apply(new Edit.SetMissionField(path, value));
  }

  /**
   * The test mission with a flag and a timer, an event whose trigger, conditions and actions name
   * things of the level and of the mission's own, and an event that waits for a goal: with what the
   * mission holds from the start, every kind of part names every kind of thing it can.
   */
  private static LevelDocument namingInEveryKindOfPart() {
    LevelDocument document = Shipped.provMission();
    document.apply(new Edit.AddMissionEntry("flags"));
    document.apply(new Edit.AddMissionEntry("timers"));
    assertEquals(List.of("flag-1"), document.mission().flags());
    assertEquals(List.of("timer-1"), document.mission().timers());
    // Event 6, when the timer runs out: if a counter, a flag, an object still there and a pickup
    // held; then a flag, a timer, an object moved, a pickup given and a goal set.
    document.apply(new Edit.AddMissionEntry("events"));
    set(document, "events.6.when.type", MissionDef.Trigger.TIME);
    set(document, "events.6.when.name", "timer-1");
    set(document, "events.6.when.value", 0.0);
    String[][] conditions = {
      {MissionDef.Condition.COUNTER, "name", "kristaller"},
      {MissionDef.Condition.FLAG, "name", "flag-1"},
      {MissionDef.Condition.EXISTS, "object", "bränslelagret"},
      {MissionDef.Condition.HAS, "object", "kristall-1"},
    };
    for (int c = 0; c < conditions.length; c++) {
      document.apply(new Edit.AddMissionEntry("events.6.conditions"));
      set(document, "events.6.conditions." + c + ".type", conditions[c][0]);
      set(document, "events.6.conditions." + c + "." + conditions[c][1], conditions[c][2]);
    }
    String[][] actions = {
      {MissionDef.Action.FLAG, "name", "flag-1"},
      {MissionDef.Action.TIMER, "name", "timer-1"},
      {MissionDef.Action.MOVE, "object", "stenblocket"},
      {MissionDef.Action.PICKUP, "name", "kristall-2"},
      {MissionDef.Action.SET_GOAL, "name", "porten"},
      {MissionDef.Action.COUNTER, "name", "kristaller"},
    };
    for (int a = 0; a < actions.length; a++) {
      document.apply(new Edit.AddMissionEntry("events.6.actions"));
      set(document, "events.6.actions." + a + ".type", actions[a][0]);
      set(document, "events.6.actions." + a + "." + actions[a][1], actions[a][2]);
    }
    // Event 7, when a goal is reached.
    document.apply(new Edit.AddMissionEntry("events"));
    set(document, "events.7.when.type", MissionDef.Trigger.GOAL);
    set(document, "events.7.when.name", "porten");
    assertEquals(document.mission(), saved(document), "whole: the format takes it");
    assertEquals(List.of(), MissionChecks.references(document.mission(), document.level()));
    return document;
  }

  @Test
  @Krav("FX_R10.12")
  void anObjectRenamedInTheLevelIsRenamedInConditionsAndActionsToo() {
    LevelDocument document = namingInEveryKindOfPart();
    document.apply(new Edit.SetField(document.idOf(ObjectKind.CONTAINER, 0), "id", "tanken"));
    document.apply(new Edit.SetField(document.idOf(ObjectKind.PICKUP, 0), "id", "skärvan"));
    document.apply(new Edit.SetField(document.idOf(ObjectKind.PICKUP, 1), "id", "biten"));
    document.apply(new Edit.SetField(document.idOf(ObjectKind.FREE_BODY, 0), "id", "blocket"));
    MissionDef.Event event = document.mission().events().get(6);
    assertEquals("tanken", event.conditions().get(2).object(), "the condition 'still there'");
    assertEquals("skärvan", event.conditions().get(3).object(), "the condition 'has'");
    assertEquals("blocket", event.actions().get(2).object(), "the action that moves an object");
    assertEquals("biten", event.actions().get(3).name(), "the action that gives a pickup");
    // And where a goal and a trigger named them, as before.
    assertEquals(List.of("tanken"), document.mission().goals().get(2).objects());
    assertEquals("tanken", document.mission().events().get(4).when().object());
    assertEquals(
        List.of(),
        MissionChecks.references(document.mission(), document.level()),
        "every name the mission holds is found in the level");
    document.undo();
    assertEquals("stenblocket", document.mission().events().get(6).actions().get(2).object());
  }

  @Test
  @Krav("FX_R10.12")
  void aCounterFlagTimerOrGoalRenamedIsRenamedInEveryTriggerConditionAndActionThatNamesIt() {
    LevelDocument document = namingInEveryKindOfPart();
    set(document, "counters.0", "fynd");
    set(document, "flags.0", "larm");
    set(document, "timers.0", "klocka");
    set(document, "goals.3.id", "bågen");
    MissionDef mission = document.mission();
    MissionDef.Event event = mission.events().get(6);
    // The counter: a trigger, a condition and two actions.
    assertEquals("fynd", mission.events().get(3).when().name());
    assertEquals("fynd", event.conditions().get(0).name());
    assertEquals("fynd", mission.events().get(2).actions().get(0).name());
    assertEquals("fynd", event.actions().get(5).name());
    // The flag: a condition and an action.
    assertEquals("larm", event.conditions().get(1).name());
    assertEquals("larm", event.actions().get(0).name());
    // The timer: a trigger and an action.
    assertEquals("klocka", event.when().name());
    assertEquals("klocka", event.actions().get(1).name());
    // The goal: a trigger and an action.
    assertEquals("bågen", mission.events().get(7).when().name());
    assertEquals("bågen", event.actions().get(4).name());
    // A name of one kind is no name of another: the gate the goal was named after keeps its name.
    assertEquals("porten", mission.goals().get(3).place());
    assertEquals(mission, saved(document), "every name it holds is one it has");
  }

  /** No requirement names this error; it is what docs/adr/0071 says the check lists. */
  @Test
  void theCheckListsACheckpointInAWallWhichOnlyTheSimulationJudges() {
    // The mission's own check and its names are whole; the place is the simulation's to judge:
    // the floor is 40 e high, and the checkpoint is put inside it.
    LevelDocument document = Shipped.provMission();
    assertEquals(List.of(), messages(document));
    assertEquals(
        MissionDef.Action.CHECKPOINT, document.mission().events().get(3).actions().get(1).type());
    set(document, "events.3.actions.1.y", 20.0);
    MissionChecks.structure(document.mission(), "the format finds nothing");
    assertEquals(List.of(), MissionChecks.references(document.mission(), document.level()));
    List<Problem> problems = LevelCheck.check(document.level(), document.mission(), Shipped.play());
    assertEquals(
        List.of("mission: events[alla].actions[1]: inside or touching a wall"),
        problems.stream().map(Problem::message).toList());
    assertEquals(Problem.Severity.ERROR, problems.get(0).severity());
  }

  @Test
  @Krav("FX_R10.12")
  void anObjectTheMissionNamesRemovedFromTheLevelIsListedByTheCheck() {
    LevelDocument document = Shipped.provMission();
    document.apply(new Edit.Delete(List.of(document.idOf(ObjectKind.ZONE, 0))));
    List<Problem> problems = LevelCheck.check(document.level(), document.mission(), Shipped.play());
    assertEquals(Problem.Severity.ERROR, problems.get(0).severity());
    assertEquals(
        "mission: events[utkiken].when.zone: the level has no zone named 'utkiken'",
        problems.get(0).message());
    // Without its mission, the level alone has nothing to say of the mission's event. What it does
    // list is its own: the guard whose zone it was (the level's start point and its computer
    // ships are judged for a level made for missions too, docs/adr/0074).
    assertEquals(
        List.of("enemies[vakten].zone: there is none named 'utkiken'"),
        LevelCheck.check(document.level(), null, Shipped.play()).stream()
            .filter(p -> p.severity() == Problem.Severity.ERROR)
            .map(Problem::message)
            .toList());
    // A malformed mission is told by the format's first problem.
    document.undo();
    document.apply(new Edit.SetMissionField("goals.0.count", 0));
    assertTrue(messages(document).get(0).startsWith("mission: goals[kristallerna].count"));
  }

  @Test
  void theDefaultsNeedAnExampleOfEveryTypeOfEveryPart() {
    MissionDef template = Shipped.defaults().missionTemplate();
    for (Class<? extends Record> part : MissionFields.parts()) {
      for (String type : MissionFields.types(part)) {
        assertEquals(type, RecordFields.get(Shipped.defaults().missionPart(part, type), "type"));
      }
    }
    MissionDef lacking =
        new MissionDef(
            template.formatVersion(),
            template.name(),
            template.level(),
            template.briefing(),
            template.start(),
            template.timeLimit(),
            template.counters(),
            template.flags(),
            template.timers(),
            template.texts(),
            template.goals().subList(0, 1),
            template.events(),
            template.stars(),
            template.summaryWon(),
            template.summaryLost());
    IllegalArgumentException refused =
        assertThrows(IllegalArgumentException.class, () -> Shipped.defaults().withMission(lacking));
    assertTrue(refused.getMessage().contains("Goal destroy"), refused.getMessage());
  }
}
