package net.force2dev.fysix2.editorcore.api;

import java.lang.reflect.RecordComponent;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.force2dev.fysix2.editorcore.internal.FieldTexts;
import net.force2dev.fysix2.editorcore.internal.RecordFields;
import net.force2dev.fysix2.editorcore.internal.References;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.Point;

/**
 * Every field of every record of the level format, with what it does, its unit and its default:
 * what the property panel is made from (FX_R11.06). The records and their fields are found by
 * reflection from {@link LevelDef}, so a field or record the format gains is in the schema at once;
 * its description and unit come from the editor's texts, and its default from the editor's
 * defaults.
 */
public final class Schema {

  private final Map<Class<? extends Record>, List<SchemaField>> fields = new LinkedHashMap<>();

  private Schema(EditorDefaults defaults) {
    Map<Class<?>, Record> examples = new LinkedHashMap<>();
    collect(defaults.newLevel(), examples);
    for (ObjectKind kind : ObjectKind.values()) {
      collect(defaults.prototype(kind), examples);
    }
    collect(defaults.orbit(), examples);
    collect(defaults.star(), examples);
    collect(defaults.atmosphere(), examples);
    for (Class<? extends Record> type : types(LevelDef.class)) {
      // A record the defaults have no example of, such as a wave, starts empty.
      if (!examples.containsKey(type)) {
        collect(RecordFields.blank(type), examples);
      }
    }
    for (Class<? extends Record> type : types(LevelDef.class)) {
      List<SchemaField> list = new ArrayList<>();
      for (RecordComponent component : type.getRecordComponents()) {
        list.add(field(type, component, examples.get(type)));
      }
      fields.put(type, List.copyOf(list));
    }
  }

  /**
   * The schema, with the defaults the editor gives.
   *
   * @param defaults the editor's defaults
   * @return the schema
   */
  public static Schema of(EditorDefaults defaults) {
    return new Schema(defaults);
  }

  /**
   * The records of the level format: the level first, then those it holds, in the order they are
   * met.
   *
   * @return the record types
   */
  public List<Class<? extends Record>> types() {
    return List.copyOf(fields.keySet());
  }

  /**
   * The fields of a record of the level format, in the order the record has them.
   *
   * @param type the record, such as {@code BodyDef.class}
   * @return its fields
   * @throws IllegalArgumentException when the record is not part of the level format
   */
  public List<SchemaField> fields(Class<? extends Record> type) {
    List<SchemaField> list = fields.get(type);
    if (list == null) {
      throw new IllegalArgumentException(type.getSimpleName() + " is not part of the level format");
    }
    return list;
  }

  /**
   * One field, which may be in a nested record. A field of a point, such as {@code
   * "uniformGravity.y"}, has the unit of the field that holds the point.
   *
   * @param type the record the path starts from
   * @param path the field's name, or a path with dots such as {@code "orbit.radius"}; an entry of a
   *     list of records by its place, as {@code "waves.0.pause"}
   * @return the field, with {@link SchemaField#path()} as given
   * @throws IllegalArgumentException when there is no such field
   */
  public SchemaField field(Class<? extends Record> type, String path) {
    Class<? extends Record> at = type;
    SchemaField found = null;
    Unit holder = null;
    Class<? extends Record> entry = null;
    boolean place = false;
    for (String name : path.split("\\.", -1)) {
      if (entry != null && name.matches("\\d{1,9}")) {
        // The place of an entry in a list of records: its fields follow.
        at = entry;
        entry = null;
        place = true;
        continue;
      }
      place = false;
      if (at == null) {
        throw new IllegalArgumentException("'" + path + "' goes inside a field that has none");
      }
      if (at == Point.class && found != null) {
        // A point's parts are in the unit of the field that holds the point.
        holder = found.unit();
      }
      found = named(at, name, path);
      at = found.valueType().isRecord() ? found.valueType().asSubclass(Record.class) : null;
      entry =
          found.elementType() != null && found.elementType().isRecord()
              ? found.elementType().asSubclass(Record.class)
              : null;
    }
    if (place) {
      // An entry is no field: a field of it is, or the whole list.
      throw new IllegalArgumentException("'" + path + "' ends at an entry of a list, not a field");
    }
    return new SchemaField(
        type.getSimpleName(),
        path,
        found.valueType(),
        found.elementType(),
        holder != null ? holder : found.unit(),
        found.description(),
        found.defaultValue(),
        found.choices(),
        found.optional(),
        found.editable(),
        found.names());
  }

  private SchemaField named(Class<? extends Record> type, String name, String path) {
    for (SchemaField field : fields(type)) {
      if (field.path().equals(name)) {
        return field;
      }
    }
    throw new IllegalArgumentException(
        "'" + path + "': " + type.getSimpleName() + " has no field '" + name + "'");
  }

  private static SchemaField field(
      Class<? extends Record> type, RecordComponent component, Record example) {
    String key = type.getSimpleName() + "." + component.getName();
    FieldTexts.Text text = FieldTexts.of(key);
    Class<?> element =
        component.getType() == List.class
            ? RecordFields.elementType(component.getGenericType())
            : null;
    // The level's lists of objects are placed or drawn, not typed; its waves are the panel's
    // (FX_R11.22).
    boolean objectList = false;
    for (ObjectKind kind : ObjectKind.values()) {
      objectList |= type == LevelDef.class && kind.listName().equals(component.getName());
    }
    return new SchemaField(
        type.getSimpleName(),
        component.getName(),
        component.getType(),
        element,
        text == null ? Unit.NONE : text.unit(),
        text == null ? "" : text.description(),
        example == null ? null : RecordFields.get(example, component.getName()),
        FieldTexts.choices(key),
        RecordFields.NULLABLE.contains(key),
        !objectList && !key.equals("LevelDef.formatVersion"),
        References.named(type, component.getName()));
  }

  /** The record types reachable from a record type, itself first. */
  private static List<Class<? extends Record>> types(Class<? extends Record> start) {
    List<Class<? extends Record>> found = new ArrayList<>();
    found.add(start);
    for (int i = 0; i < found.size(); i++) {
      for (RecordComponent component : found.get(i).getRecordComponents()) {
        Class<?> type = component.getType();
        if (type == List.class) {
          type = RecordFields.elementType(component.getGenericType());
        }
        if (type.isRecord() && !found.contains(type)) {
          found.add(type.asSubclass(Record.class));
        }
      }
    }
    return found;
  }

  /** The first record of each type met in a record and those it holds. */
  private static void collect(Record record, Map<Class<?>, Record> examples) {
    if (record == null) {
      return;
    }
    examples.putIfAbsent(record.getClass(), record);
    for (RecordComponent component : record.getClass().getRecordComponents()) {
      Object value = RecordFields.get(record, component.getName());
      if (value instanceof Record nested) {
        collect(nested, examples);
      } else if (value instanceof List<?> list) {
        for (Object item : list) {
          if (item instanceof Record nested) {
            collect(nested, examples);
          }
        }
      }
    }
  }
}
