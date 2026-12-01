package net.force2dev.fysix2.editorcore.internal;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.force2dev.fysix2.editorcore.api.LevelObject;
import net.force2dev.fysix2.editorcore.api.ObjectKind;
import net.force2dev.fysix2.format.api.LevelDef;

/** Takes a level apart into its settings and its objects, and puts it together again. */
public final class Levels {

  private Levels() {}

  /**
   * The level's own fields, with no objects.
   *
   * @param level the level
   * @return the same level with every list of objects empty
   */
  public static LevelDef settings(LevelDef level) {
    Map<String, Object> empty = new LinkedHashMap<>();
    for (ObjectKind kind : ObjectKind.values()) {
      empty.put(kind.listName(), List.of());
    }
    return RecordFields.copy(level, empty);
  }

  /**
   * The objects of a level, in the order of the file: kind by kind, and in each kind as listed.
   *
   * @param level the level
   * @return the records, each with its kind
   */
  public static List<Map.Entry<ObjectKind, Record>> objects(LevelDef level) {
    List<Map.Entry<ObjectKind, Record>> objects = new ArrayList<>();
    for (ObjectKind kind : ObjectKind.values()) {
      for (Object def : (List<?>) RecordFields.get(level, kind.listName())) {
        objects.add(Map.entry(kind, (Record) def));
      }
    }
    return objects;
  }

  /**
   * Puts a level together.
   *
   * @param settings the level's own fields
   * @param objects the objects; each kind keeps the order it has here
   * @return the level
   */
  public static LevelDef assemble(LevelDef settings, List<LevelObject> objects) {
    Map<String, Object> lists = new LinkedHashMap<>();
    for (ObjectKind kind : ObjectKind.values()) {
      List<Record> defs = new ArrayList<>();
      for (LevelObject object : objects) {
        if (object.kind() == kind) {
          defs.add(object.def());
        }
      }
      lists.put(kind.listName(), List.copyOf(defs));
    }
    return RecordFields.copy(settings, lists);
  }

  /**
   * The name an object has in the file, or null for a start point, which has none.
   *
   * @param def the object
   * @return its {@code id} field
   */
  public static String name(Record def) {
    for (var component : def.getClass().getRecordComponents()) {
      if (component.getName().equals("id")) {
        return (String) RecordFields.get(def, "id");
      }
    }
    return null;
  }
}
