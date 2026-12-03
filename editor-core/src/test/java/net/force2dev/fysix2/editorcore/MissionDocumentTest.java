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
    assertEquals(List.of(), messages(document), "the shipped mission is whole");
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
    // Removed, an entry leaves what named it naming one that is missing.
    document.apply(new Edit.SetMissionField("events.0.conditions.0.name", "counter-1"));
    document.apply(new Edit.RemoveMissionEntry("counters.0"));
    assertEquals(List.of(), document.mission().counters());
    assertEquals("counter-1", document.mission().events().get(0).conditions().get(0).name());
    FormatException refused =
        assertThrows(FormatException.class, () -> document.missionFile("missions/ny.json"));
    assertTrue(refused.getMessage().startsWith("missions/ny.json: "), refused.getMessage());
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

  @Test
  @Krav({"FX_R10.12", "FX_R11.12"})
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
