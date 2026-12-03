package net.force2dev.fysix2.format;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.RecordComponent;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.format.api.FormatException;
import net.force2dev.fysix2.format.api.Formats;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.MissionChecks;
import net.force2dev.fysix2.format.api.MissionDef;
import net.force2dev.fysix2.format.api.MissionFields;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * The table of a mission's fields (docs/adr/0071), which the format's check and the editor's forms
 * both read; and the mission written as the editor saves it.
 */
class MissionFieldsTest {

  private static MissionDef everyKind() throws IOException {
    try (InputStream in =
        MissionFieldsTest.class.getResourceAsStream("/missions/every-kind.json")) {
      return Formats.readMission(in, "missions/every-kind.json");
    }
  }

  private static LevelDef level() throws IOException {
    try (InputStream in = MissionFieldsTest.class.getResourceAsStream("/missions/level.json")) {
      return Formats.readLevel(in, "missions/level.json");
    }
  }

  private static Object read(Record record, String field) {
    for (RecordComponent component : record.getClass().getRecordComponents()) {
      if (component.getName().equals(field)) {
        try {
          return component.getAccessor().invoke(record);
        } catch (ReflectiveOperationException e) {
          throw new IllegalStateException(e);
        }
      }
    }
    throw new AssertionError(record + " has no " + field);
  }

  /** Every part of the mission, each with its type. */
  private static List<Record> parts(MissionDef mission) {
    List<Record> parts = new ArrayList<>(mission.goals());
    for (MissionDef.Event event : mission.events()) {
      parts.add(event.when());
      parts.addAll(event.conditions());
      parts.addAll(event.actions());
    }
    return parts;
  }

  @Test
  void everyFieldOfAPartIsInTheTableSoThatAFieldAddedHasAPlaceInTheForms() {
    for (Class<? extends Record> part : MissionFields.parts()) {
      List<String> named = new ArrayList<>(MissionFields.always(part));
      for (String type : MissionFields.types(part)) {
        List<String> used = MissionFields.used(part, type);
        assertFalse(used.isEmpty() && part == MissionDef.Goal.class, type);
        for (String field : used) {
          assertFalse(named.subList(0, MissionFields.always(part).size()).contains(field), field);
          if (!named.contains(field)) {
            named.add(field);
          }
        }
      }
      List<String> fields = new ArrayList<>();
      for (RecordComponent component : part.getRecordComponents()) {
        fields.add(component.getName());
      }
      assertEquals(
          fields.stream().sorted().toList(),
          named.stream().sorted().toList(),
          part.getSimpleName() + ": every field is always used or used by some type");
    }
    assertThrows(IllegalArgumentException.class, () -> MissionFields.types(MissionDef.class));
  }

  @Test
  void theChoicesOfAFieldAreTheWordsTheFormatTakesAndOthersAreRefused() throws IOException {
    MissionDef mission = everyKind();
    for (Record part : parts(mission)) {
      Class<? extends Record> kind = part.getClass();
      String type = (String) read(part, "type");
      assertEquals(MissionFields.types(kind), MissionFields.choices(kind, type, "type"));
      for (String field : MissionFields.used(kind, type)) {
        List<String> choices = MissionFields.choices(kind, type, field);
        if (!choices.isEmpty()) {
          assertTrue(choices.contains((String) read(part, field)), part + " " + field);
        }
      }
    }
    assertEquals(
        List.of("set", "clear", "toggle"),
        MissionFields.choices(MissionDef.Action.class, MissionDef.Action.FLAG, "option"));
    assertEquals(
        MissionDef.DIFFICULTIES,
        MissionFields.choices(MissionDef.Condition.class, MissionDef.Condition.DIFFICULTY, "name"));
    assertEquals(
        List.of(),
        MissionFields.choices(MissionDef.Action.class, MissionDef.Action.TEXT, "option"),
        "a field the type does not use has no choices");
  }

  @Test
  @Krav("FX_R10.12")
  void whatAFieldNamesIsWhatTheCheckLooksTheNameUpAmong() throws IOException {
    MissionDef mission = everyKind();
    LevelDef level = level();
    assertEquals(List.of(), MissionChecks.references(mission, level));
    int looked = 0;
    for (Record part : parts(mission)) {
      Class<? extends Record> kind = part.getClass();
      String type = (String) read(part, "type");
      for (String field : MissionFields.used(kind, type)) {
        MissionFields.Naming naming = MissionFields.naming(kind, type, field);
        if (naming == null || naming.among().contains(MissionFields.Among.SOUNDS)) {
          continue;
        }
        Object value = read(part, field);
        List<?> names = value instanceof List<?> list ? list : List.of(value);
        for (Object name : names) {
          if (!((String) name).isEmpty()) {
            assertTrue(
                naming.names(mission, level).contains(name),
                part + " " + field + " names " + name + " among " + naming.among());
            looked++;
          }
        }
      }
    }
    assertTrue(looked > 30, "the sample names many things: " + looked);
    assertNull(MissionFields.naming(MissionDef.Goal.class, MissionDef.Goal.REACH, "minSpeed"));
    assertNull(
        MissionFields.naming(MissionDef.Goal.class, MissionDef.Goal.SURVIVE, "place"),
        "a field the type does not use names nothing");
    assertEquals(
        List.of(MissionFields.Among.ZONES, MissionFields.Among.GATES, MissionFields.Among.PADS),
        MissionFields.naming(MissionDef.Goal.class, MissionDef.Goal.REACH, "place").among());
    assertTrue(
        MissionFields.naming(MissionDef.Goal.class, MissionDef.Goal.REACH, "place").objects());
    assertFalse(
        MissionFields.naming(MissionDef.Action.class, MissionDef.Action.SEND, "name").objects(),
        "a group is no object of the level");
  }

  @Test
  void aMissionWrittenReadsBackEqualAndOneOfAnotherVersionIsNotWritten() throws IOException {
    MissionDef mission = everyKind();
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    Formats.writeMission(mission, out);
    MissionDef back =
        Formats.readMission(new ByteArrayInputStream(out.toByteArray()), "written.json");
    assertEquals(mission, back);
    String text = out.toString(StandardCharsets.UTF_8);
    assertTrue(text.contains("\"formatVersion\""), text);
    MissionDef old =
        new MissionDef(
            0,
            mission.name(),
            mission.level(),
            mission.briefing(),
            mission.start(),
            mission.timeLimit(),
            mission.counters(),
            mission.flags(),
            mission.timers(),
            mission.texts(),
            mission.goals(),
            mission.events(),
            mission.stars(),
            mission.summaryWon(),
            mission.summaryLost());
    assertThrows(
        IllegalArgumentException.class,
        () -> Formats.writeMission(old, new ByteArrayOutputStream()));
    assertThrows(
        FormatException.class,
        () ->
            Formats.readMission(
                new ByteArrayInputStream(
                    text.replace("\"formatVersion\" : 1", "\"formatVersion\" : 2")
                        .getBytes(StandardCharsets.UTF_8)),
                "written.json"));
  }
}
