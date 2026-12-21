package net.force2dev.fysix2.editorcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.ParameterizedType;
import java.lang.reflect.RecordComponent;
import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.editorcore.api.Edit;
import net.force2dev.fysix2.editorcore.api.EditorDefaults;
import net.force2dev.fysix2.editorcore.api.LevelDocument;
import net.force2dev.fysix2.editorcore.api.LevelObject;
import net.force2dev.fysix2.editorcore.api.ObjectId;
import net.force2dev.fysix2.editorcore.api.ObjectKind;
import net.force2dev.fysix2.editorcore.api.Schema;
import net.force2dev.fysix2.editorcore.api.SchemaField;
import net.force2dev.fysix2.editorcore.api.Unit;
import net.force2dev.fysix2.format.api.AtmosphereDef;
import net.force2dev.fysix2.format.api.BodyDef;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.OrbitDef;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.format.api.WallDef;
import net.force2dev.fysix2.format.api.WaveDef;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

class SchemaTest {

  private static final EditorDefaults DEFAULTS = Shipped.defaults();
  private static final Schema SCHEMA = Schema.of(DEFAULTS);

  /** Every record reachable from the level, found here by reflection, apart from the schema. */
  private static List<Class<?>> formatRecords() {
    List<Class<?>> found = new ArrayList<>(List.of(LevelDef.class));
    for (int i = 0; i < found.size(); i++) {
      for (RecordComponent component : found.get(i).getRecordComponents()) {
        Class<?> type = component.getType();
        if (type == List.class) {
          type =
              (Class<?>)
                  ((ParameterizedType) component.getGenericType()).getActualTypeArguments()[0];
        }
        if (type.isRecord() && !found.contains(type)) {
          found.add(type);
        }
      }
    }
    return found;
  }

  private static Class<?> boxed(Class<?> type) {
    if (type == double.class) {
      return Double.class;
    }
    if (type == int.class) {
      return Integer.class;
    }
    if (type == boolean.class) {
      return Boolean.class;
    }
    return type;
  }

  @Test
  @Krav("FX_R11.06")
  void everyFieldOfEveryRecordInTheLevelFormatHasADescriptionAUnitAndADefault() {
    List<Class<?>> records = formatRecords();
    assertEquals(records, List.copyOf(SCHEMA.types()), "the schema covers every record");
    assertTrue(records.contains(OrbitDef.class) && records.contains(WallDef.Material.class));
    int count = 0;
    for (Class<?> type : records) {
      RecordComponent[] components = type.getRecordComponents();
      List<SchemaField> fields = SCHEMA.fields(type.asSubclass(Record.class));
      assertEquals(components.length, fields.size(), type.getSimpleName());
      for (int i = 0; i < components.length; i++) {
        SchemaField field = fields.get(i);
        String name = type.getSimpleName() + "." + components[i].getName();
        assertEquals(components[i].getName(), field.path(), name);
        assertEquals(components[i].getType(), field.valueType(), name);
        assertFalse(field.description().isBlank(), name + " has no description in the schema");
        assertNotNull(field.unit(), name);
        if (field.optional()) {
          assertTrue(
              field.defaultValue() == null || field.valueType().isInstance(field.defaultValue()),
              name);
        } else {
          assertNotNull(field.defaultValue(), name + " has no default");
          assertTrue(boxed(field.valueType()).isInstance(field.defaultValue()), name);
        }
        if (field.valueType() == List.class) {
          assertNotNull(field.elementType(), name);
          for (Object element : (List<?>) field.defaultValue()) {
            assertTrue(field.elementType().isInstance(element), name);
          }
        }
        count++;
      }
    }
    assertTrue(count > 70, "the format has " + count + " fields");
  }

  @Test
  @Krav("FX_R11.06")
  void theUnitsAndChoicesAreThoseOfTheFormat() {
    assertEquals(Unit.E, SCHEMA.field(BodyDef.class, "radius").unit());
    assertEquals(Unit.E_PER_SECOND_SQUARED, SCHEMA.field(BodyDef.class, "surfaceGravity").unit());
    assertEquals(Unit.SECONDS, SCHEMA.field(BodyDef.class, "orbit.periodSeconds").unit());
    assertEquals(Unit.DEGREES, SCHEMA.field(BodyDef.class, "orbit.phaseDegrees").unit());
    assertEquals(Unit.FACTOR, SCHEMA.field(WallDef.class, "material.bounce").unit());
    // A point's parts have the unit of the field holding the point.
    assertEquals(
        Unit.E_PER_SECOND_SQUARED, SCHEMA.field(LevelDef.class, "uniformGravity.y").unit());
    assertEquals(LevelDef.EDGES, SCHEMA.field(LevelDef.class, "edge").choices());
    assertEquals(LevelDef.MODES, SCHEMA.field(LevelDef.class, "modes").choices());
    assertEquals(String.class, SCHEMA.field(LevelDef.class, "modes").elementType());
    assertTrue(SCHEMA.field(BodyDef.class, "orbit").optional());
    assertTrue(SCHEMA.field(BodyDef.class, "orbit.around").optional());
    assertFalse(SCHEMA.field(LevelDef.class, "formatVersion").editable());
    assertFalse(SCHEMA.field(LevelDef.class, "walls").editable(), "placed, not typed");
    assertTrue(SCHEMA.field(LevelDef.class, "uniformGravity").editable());
  }

  @Test
  @Krav("FX_R11.06")
  void theDefaultsAreWhatANewLevelAndAPlacedObjectGet() {
    LevelDocument document = LevelDocument.create(DEFAULTS);
    LevelDef level = document.level();
    assertEquals(level.name(), SCHEMA.field(LevelDef.class, "name").defaultValue());
    assertEquals(level.width(), SCHEMA.field(LevelDef.class, "width").defaultValue());
    assertEquals(level.spawns(), SCHEMA.field(LevelDef.class, "spawns").defaultValue());
    document.apply(new Edit.Place(ObjectKind.BODY, 100, 100));
    BodyDef body = document.level().bodies().get(0);
    assertEquals(body.radius(), SCHEMA.field(BodyDef.class, "radius").defaultValue());
    assertEquals(body.range(), SCHEMA.field(BodyDef.class, "range").defaultValue());
    assertNull(SCHEMA.field(BodyDef.class, "orbit").defaultValue(), "a placed body stands still");
    assertEquals(
        DEFAULTS.orbit().periodSeconds(),
        SCHEMA.field(BodyDef.class, "orbit.periodSeconds").defaultValue());
    assertEquals(WallDef.Material.STANDARD, SCHEMA.field(WallDef.class, "material").defaultValue());
  }

  /**
   * FX_R07.04: every field a level file stores can be changed in the editor. Each field of the
   * level and of every kind of object is set to a new value with an edit, and the level saved and
   * read back has it.
   */
  @Test
  @Krav({"FX_R07.04", "FX_R07.03"})
  void everyFieldALevelFileStoresCanBeChangedInTheEditorAndIsSaved() {
    LevelDocument document = LevelDocument.create(DEFAULTS);
    document.apply(new Edit.Place(ObjectKind.GATE, 4000, 3000));
    document.apply(new Edit.Place(ObjectKind.BODY, 5000, 3500));
    List<String> changed = new ArrayList<>();
    for (SchemaField field : SCHEMA.fields(LevelDef.class)) {
      if (field.editable()) {
        if (field.path().equals("waves")) {
          // Waves belong to the mode Waves alone.
          document.apply(new Edit.SetLevelField("modes", List.of(LevelDef.MODE_WAVES)));
        }
        changeAll(document, null, LevelDef.class, field.path(), changed);
      } else {
        assertTrue(
            field.path().equals("formatVersion")
                || (field.valueType() == List.class
                    && List.of(ObjectKind.values()).stream()
                        .anyMatch(k -> k.listName().equals(field.path()))),
            field.path() + " is not editable");
      }
    }
    for (ObjectKind kind : ObjectKind.values()) {
      if (TeamObjectsEditorTest.TEAM_KINDS.contains(kind)) {
        // The team modes' objects are for their modes, which need them together: changed one by
        // one in TeamObjectsEditorTest.
        continue;
      }
      document.apply(new Edit.Place(kind, 1500, 1500));
      ObjectId id =
          document.objects().stream()
              .filter(o -> o.kind() == kind)
              .reduce((a, b) -> b)
              .orElseThrow()
              .id();
      for (SchemaField field : SCHEMA.fields(kind.type())) {
        assertTrue(field.editable(), field.path());
        if (kind == ObjectKind.SPAWN && field.path().equals("team")) {
          // A start point's team is for a team mode's level: TeamObjectsEditorTest.
          continue;
        }
        changeAll(document, id, kind.type(), field.path(), changed);
      }
    }
    assertTrue(changed.contains("BodyDef.orbit.around"), changed.toString());
    assertTrue(changed.contains("WallDef.material.damage"), changed.toString());
    assertTrue(changed.contains("ZoneDef.current.y"), changed.toString());
    assertTrue(changed.contains("BodyDef.star.reach"), changed.toString());
    assertTrue(changed.contains("BodyDef.atmosphere.drag"), changed.toString());
    assertTrue(changed.contains("MineDef.anchored"), changed.toString());
    assertTrue(changed.contains("PickupDef.rounds"), changed.toString());
    assertTrue(changed.contains("PathDef.points"), changed.toString());
    assertTrue(changed.contains("PathDef.loop"), changed.toString());
    assertTrue(changed.contains("LevelDef.waves"), changed.toString());
    assertTrue(changed.contains("LevelDef.waves.0.groups"), changed.toString());
    assertTrue(changed.contains("LevelDef.waves.0.pause"), changed.toString());
    assertTrue(changed.size() > 70, changed.size() + " fields changed");
  }

  /** Changes a field, or every field inside it when it holds a record. */
  private static void changeAll(
      LevelDocument document,
      ObjectId id,
      Class<? extends Record> type,
      String path,
      List<String> changed) {
    SchemaField field = SCHEMA.field(type, path);
    if (field.valueType().isRecord()) {
      if (field.optional()) {
        // A body's orbit, star or air: set it going, make it a star, or give it air, first; then
        // change its parts.
        Object set =
            field.valueType() == OrbitDef.class
                ? DEFAULTS.orbit()
                : field.valueType() == AtmosphereDef.class
                    ? DEFAULTS.atmosphere()
                    : DEFAULTS.star();
        document.apply(new Edit.SetField(id, path, set));
        assertEquals(set, saved(document, id, path), type.getSimpleName() + "." + path);
      }
      for (SchemaField inner : SCHEMA.fields(field.valueType().asSubclass(Record.class))) {
        changeAll(document, id, type, path + "." + inner.path(), changed);
      }
      return;
    }
    Object before = id == null ? read(document.level(), path) : read(object(document, id), path);
    Object after = other(document, field, before);
    assertNotEquals(before, after, path);
    document.apply(
        id == null ? new Edit.SetLevelField(path, after) : new Edit.SetField(id, path, after));
    assertEquals(after, saved(document, id, path), type.getSimpleName() + "." + path);
    changed.add(type.getSimpleName() + "." + path);
    if (field.valueType() == List.class && field.elementType().isRecord()) {
      // A list of records, as the waves: each field of its first entry, by its place.
      Class<? extends Record> element = field.elementType().asSubclass(Record.class);
      for (SchemaField inner : SCHEMA.fields(element)) {
        changeAll(document, id, type, path + ".0." + inner.path(), changed);
      }
    }
  }

  /** The value of a field after saving the level and opening it again. */
  private static Object saved(LevelDocument document, ObjectId id, String path) {
    LevelDocument reopened =
        LevelDocument.open(document.file("changed.json"), "changed.json", DEFAULTS);
    if (id == null) {
      return read(reopened.level(), path);
    }
    int index = 0;
    for (LevelObject object : document.objects()) {
      if (object.id().equals(id)) {
        break;
      }
      index += object.kind() == id.kind() ? 1 : 0;
    }
    return read(reopened.object(reopened.idOf(id.kind(), index)).def(), path);
  }

  private static Record object(LevelDocument document, ObjectId id) {
    return document.object(id).def();
  }

  /** Another value the field can take, which the level file accepts. */
  private static Object other(LevelDocument document, SchemaField field, Object now) {
    Class<?> type = field.valueType();
    String name = field.path().substring(field.path().lastIndexOf('.') + 1);
    if (type == double.class) {
      double value = (double) now;
      return value == 0 ? 0.25 : value * 0.75;
    }
    if (type == int.class) {
      return (int) now + 1;
    }
    if (type == boolean.class) {
      return !(boolean) now;
    }
    if (type == String.class) {
      if (name.equals("around")) {
        // Another body, which stands still.
        return document.level().bodies().stream()
            .filter(b -> b.orbit() == null)
            .findFirst()
            .orElseThrow()
            .id();
      }
      if (!field.choices().isEmpty()) {
        return field.choices().stream().filter(c -> !c.equals(now)).findFirst().orElseThrow();
      }
      return now + "-changed";
    }
    if (type == List.class && field.elementType() == String.class && field.choices().isEmpty()) {
      // A wave's groups: any names.
      return List.of("second", "third");
    }
    if (type == List.class && field.elementType() == String.class) {
      List<String> first = List.of(field.choices().get(0));
      return first.equals(now) ? List.of(field.choices().get(1)) : first;
    }
    if (type == List.class && field.elementType() == WaveDef.class) {
      return List.of(new WaveDef(List.of("first"), 5));
    }
    if (type == List.class && field.elementType() == Point.class) {
      List<Point> moved = new ArrayList<>();
      for (Object p : (List<?>) now) {
        moved.add(new Point(((Point) p).x() + 10, ((Point) p).y() + 5));
      }
      return moved.isEmpty()
          ? List.of(new Point(-5, -5), new Point(5, -5), new Point(0, 8))
          : List.copyOf(moved);
    }
    throw new AssertionError("no other value for " + field);
  }

  private static Object read(Record record, String path) {
    Object at = record;
    for (String name : path.split("\\.", -1)) {
      if (at instanceof List<?> list) {
        at = list.get(Integer.parseInt(name));
        continue;
      }
      Object next = null;
      for (RecordComponent component : at.getClass().getRecordComponents()) {
        if (component.getName().equals(name)) {
          try {
            next = component.getAccessor().invoke(at);
          } catch (ReflectiveOperationException e) {
            throw new LinkageError(e.getMessage(), e);
          }
        }
      }
      at = next;
    }
    return at;
  }
}
