package net.force2dev.fysix2.editorcore.internal;

import java.lang.reflect.RecordComponent;
import java.util.List;
import java.util.Map;
import net.force2dev.fysix2.editorcore.api.ObjectKind;
import net.force2dev.fysix2.format.api.BodyDef;
import net.force2dev.fysix2.format.api.EnemyDef;
import net.force2dev.fysix2.format.api.MotherShipDef;
import net.force2dev.fysix2.format.api.WormholeDef;

/**
 * The fields of a level's objects that name another object of the level: a moon's body, a computer
 * ship's path, zone and escorted ship (FX_R12.07), and a wormhole's pair (docs/adr/0115). An object
 * renamed is renamed in them, a copy names the copies of what its original names, and the panel
 * offers the level's objects of the kind as their choices.
 */
public final class References {

  /**
   * One such field.
   *
   * @param owner the record of the object that holds it
   * @param path the field's path from the object, such as {@code "orbit.around"}
   * @param kind the kind of object it names
   */
  public record Reference(Class<? extends Record> owner, String path, ObjectKind kind) {}

  /** Every field that names an object. */
  public static final List<Reference> ALL =
      List.of(
          new Reference(BodyDef.class, "orbit.around", ObjectKind.BODY),
          new Reference(EnemyDef.class, "path", ObjectKind.PATH),
          new Reference(EnemyDef.class, "zone", ObjectKind.ZONE),
          new Reference(EnemyDef.class, "escort", ObjectKind.ENEMY),
          new Reference(MotherShipDef.class, "path", ObjectKind.PATH),
          new Reference(WormholeDef.class, "pair", ObjectKind.WORMHOLE));

  private References() {}

  /**
   * The kind of object a field of a record of the format names.
   *
   * @param type the record that has the field, such as {@code OrbitDef.class}
   * @param field the field's name, such as {@code "around"}
   * @return the kind, or null when the field names no object
   */
  public static ObjectKind named(Class<?> type, String field) {
    for (Reference reference : ALL) {
      Class<?> at = reference.owner();
      String[] names = reference.path().split("\\.", -1);
      for (int i = 0; i < names.length - 1 && at != null; i++) {
        at = componentType(at, names[i]);
      }
      if (at == type && names[names.length - 1].equals(field)) {
        return reference.kind();
      }
    }
    return null;
  }

  private static Class<?> componentType(Class<?> type, String name) {
    for (RecordComponent component : type.getRecordComponents()) {
      if (component.getName().equals(name)) {
        return component.getType();
      }
    }
    return null;
  }

  /**
   * An object with the names it holds of objects of a kind changed: those named in a map are given
   * the name the map gives them.
   *
   * @param def the object
   * @param kind the kind of the objects renamed
   * @param names each old name with its new
   * @return the object as it is after, the same when it names none of them
   */
  public static Record renamed(Record def, ObjectKind kind, Map<String, String> names) {
    Record result = def;
    for (Reference reference : ALL) {
      if (reference.kind() != kind || !reference.owner().isInstance(def)) {
        continue;
      }
      Object named = value(result, reference.path());
      if (named instanceof String name && names.containsKey(name)) {
        result = RecordFields.with(result, reference.path(), names.get(name));
      }
    }
    return result;
  }

  /** The value at a path, or null when a record on the way is not set, as a body's orbit. */
  private static Object value(Record def, String path) {
    int dot = path.indexOf('.');
    if (dot < 0) {
      return RecordFields.get(def, path);
    }
    Object inner = RecordFields.get(def, path.substring(0, dot));
    return inner instanceof Record nested ? value(nested, path.substring(dot + 1)) : null;
  }
}
