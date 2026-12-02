package net.force2dev.fysix2.editorcore.internal;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.RecordComponent;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Reads and changes the fields of the level format's records by name, so that the editor changes a
 * field the same way whichever record it is in, and a field added to the format later can be edited
 * without new code here (FX_R07.04).
 */
public final class RecordFields {

  /**
   * The fields that may be null: a body without an orbit, an orbit around a fixed point, a body
   * that is not a star.
   */
  public static final List<String> NULLABLE =
      List.of("BodyDef.orbit", "OrbitDef.around", "BodyDef.star");

  private RecordFields() {}

  /**
   * Reads a field.
   *
   * @param record the record
   * @param path the field, with dots between the names of nested records, and a place from 0 for an
   *     entry of a list, as in {@code "waves.1.pause"}
   * @return the value
   * @throws IllegalArgumentException when there is no such field
   */
  public static Object get(Record record, String path) {
    Object at = record;
    for (String name : path.split("\\.", -1)) {
      if (at instanceof List<?> list) {
        at = list.get(index(list, name, path));
      } else if (at instanceof Record inner) {
        at = read(inner, component(inner.getClass(), name, path));
      } else {
        throw new IllegalArgumentException("'" + path + "': '" + name + "' is inside nothing");
      }
    }
    return at;
  }

  /** The place in a list a part of a path names, or an error naming the path. */
  private static int index(List<?> list, String name, String path) {
    if (!name.matches("\\d{1,9}") || Integer.parseInt(name) >= list.size()) {
      throw new IllegalArgumentException(
          "'" + path + "': '" + name + "' is no place in a list of " + list.size());
    }
    return Integer.parseInt(name);
  }

  /**
   * Makes a copy of a record with one field changed.
   *
   * @param <R> the record's type
   * @param record the record
   * @param path the field, with dots between the names of nested records, and a place from 0 for an
   *     entry of a list of records, as in {@code "waves.1.pause"}
   * @param value the new value, of the field's type; a whole number may be given for a decimal one
   * @return the copy
   * @throws IllegalArgumentException when there is no such field, or the value does not fit it
   */
  public static <R extends Record> R with(R record, String path, Object value) {
    int dot = path.indexOf('.');
    String head = dot < 0 ? path : path.substring(0, dot);
    RecordComponent component = component(record.getClass(), head, path);
    Object changed;
    if (dot < 0) {
      changed = fit(record.getClass().getSimpleName() + "." + head, component, value);
    } else if (component.getType() == List.class) {
      changed = withEntry(record, component, path.substring(dot + 1), path, value);
    } else {
      Object inner = read(record, component);
      if (!(inner instanceof Record nested)) {
        throw new IllegalArgumentException("'" + path + "': '" + head + "' is not set");
      }
      changed = with(nested, path.substring(dot + 1), value);
    }
    Map<String, Object> changes = new LinkedHashMap<>();
    changes.put(head, changed);
    return copy(record, changes);
  }

  /**
   * A list of records with one entry, or a field of it, changed: {@code rest} begins with the
   * entry's place.
   */
  private static List<Object> withEntry(
      Record record, RecordComponent component, String rest, String path, Object value) {
    List<Object> list = new ArrayList<>((List<?>) read(record, component));
    int dot = rest.indexOf('.');
    int at = index(list, dot < 0 ? rest : rest.substring(0, dot), path);
    Class<?> element = elementType(component.getGenericType());
    if (dot >= 0 && list.get(at) instanceof Record entry) {
      list.set(at, with(entry, rest.substring(dot + 1), value));
    } else if (dot < 0 && element.isInstance(value) && finite(value)) {
      list.set(at, value);
    } else {
      throw new IllegalArgumentException(
          "'" + path + "': a " + element.getSimpleName() + " is needed, not " + value);
    }
    return list;
  }

  /**
   * Makes a copy of a record with several fields changed at once. The values must already be of the
   * fields' types.
   *
   * @param <R> the record's type
   * @param record the record
   * @param changes field name to new value
   * @return the copy
   */
  @SuppressWarnings("unchecked")
  public static <R extends Record> R copy(R record, Map<String, Object> changes) {
    RecordComponent[] components = record.getClass().getRecordComponents();
    Object[] values = new Object[components.length];
    Class<?>[] types = new Class<?>[components.length];
    int used = 0;
    for (int i = 0; i < components.length; i++) {
      types[i] = components[i].getType();
      if (changes.containsKey(components[i].getName())) {
        values[i] = changes.get(components[i].getName());
        used++;
      } else {
        values[i] = read(record, components[i]);
      }
    }
    if (used != changes.size()) {
      throw new IllegalArgumentException(
          record.getClass().getSimpleName() + " has no field among " + changes.keySet());
    }
    try {
      Constructor<?> canonical = record.getClass().getDeclaredConstructor(types);
      return (R) canonical.newInstance(values);
    } catch (InvocationTargetException e) {
      throw new IllegalArgumentException(
          record.getClass().getSimpleName() + ": " + e.getCause().getMessage(), e.getCause());
    } catch (ReflectiveOperationException e) {
      throw new IllegalStateException("cannot make a " + record.getClass().getSimpleName(), e);
    }
  }

  /**
   * A record of a type with every field empty: no text, no number, no list, false, and an empty
   * record or none for a nested one. It is what a record starts as that the editor's defaults have
   * no example of, such as a wave, which a level of the defaults may not have.
   *
   * @param <R> the record's type
   * @param type the record type
   * @return the empty record
   */
  public static <R extends Record> R blank(Class<R> type) {
    RecordComponent[] components = type.getRecordComponents();
    Object[] values = new Object[components.length];
    Class<?>[] types = new Class<?>[components.length];
    for (int i = 0; i < components.length; i++) {
      Class<?> field = components[i].getType();
      types[i] = field;
      String key = type.getSimpleName() + "." + components[i].getName();
      if (field == double.class) {
        values[i] = 0.0;
      } else if (field == int.class) {
        values[i] = 0;
      } else if (field == boolean.class) {
        values[i] = false;
      } else if (field == String.class) {
        values[i] = NULLABLE.contains(key) ? null : "";
      } else if (field == List.class) {
        values[i] = List.of();
      } else if (field.isRecord() && !NULLABLE.contains(key)) {
        values[i] = blank(field.asSubclass(Record.class));
      }
    }
    try {
      return type.getDeclaredConstructor(types).newInstance(values);
    } catch (ReflectiveOperationException e) {
      throw new IllegalStateException("cannot make an empty " + type.getSimpleName(), e);
    }
  }

  /**
   * The names of a record's fields, in order.
   *
   * @param type the record type
   * @return the names
   */
  public static List<String> names(Class<? extends Record> type) {
    List<String> names = new ArrayList<>();
    for (RecordComponent component : type.getRecordComponents()) {
      names.add(component.getName());
    }
    return names;
  }

  private static RecordComponent component(Class<?> type, String name, String path) {
    for (RecordComponent component : type.getRecordComponents()) {
      if (component.getName().equals(name)) {
        return component;
      }
    }
    throw new IllegalArgumentException(
        "'" + path + "': " + type.getSimpleName() + " has no field '" + name + "'");
  }

  private static Object read(Record record, RecordComponent component) {
    try {
      return component.getAccessor().invoke(record);
    } catch (ReflectiveOperationException e) {
      throw new IllegalStateException("cannot read " + component.getName(), e);
    }
  }

  /** The value as the field's type holds it, or an error naming the field. */
  private static Object fit(String field, RecordComponent component, Object value) {
    Class<?> type = component.getType();
    if (value == null) {
      if (type.isPrimitive() || !NULLABLE.contains(field)) {
        throw new IllegalArgumentException(field + ": a value is needed");
      }
      return null;
    }
    if (!finite(value)) {
      throw new IllegalArgumentException(field + ": a number is needed, not " + value);
    }
    if (type == double.class) {
      if (value instanceof Number number) {
        return number.doubleValue();
      }
    } else if (type == int.class) {
      if (value instanceof Integer number) {
        return number;
      }
      if (value instanceof Number number && number.doubleValue() == (int) number.doubleValue()) {
        return (int) number.doubleValue();
      }
    } else if (type == boolean.class) {
      if (value instanceof Boolean flag) {
        return flag;
      }
    } else if (type == List.class) {
      if (value instanceof List<?> list) {
        Class<?> element = elementType(component.getGenericType());
        for (Object item : list) {
          if (!element.isInstance(item)) {
            throw new IllegalArgumentException(
                field + ": a list of " + element.getSimpleName() + ", not of " + item);
          }
        }
        return List.copyOf(list);
      }
    } else if (type.isInstance(value)) {
      return value;
    }
    throw new IllegalArgumentException(
        field + ": a " + type.getSimpleName() + " is needed, not " + value);
  }

  /** Whether every number in a value, or in the records and lists it holds, is finite. */
  private static boolean finite(Object value) {
    if (value instanceof Double || value instanceof Float) {
      return Double.isFinite(((Number) value).doubleValue());
    }
    if (value instanceof Record record) {
      for (RecordComponent component : record.getClass().getRecordComponents()) {
        if (!finite(read(record, component))) {
          return false;
        }
      }
    }
    if (value instanceof List<?> list) {
      for (Object item : list) {
        if (!finite(item)) {
          return false;
        }
      }
    }
    return true;
  }

  /**
   * The type of the elements of a list field.
   *
   * @param listType the field's generic type
   * @return the element type
   */
  public static Class<?> elementType(Type listType) {
    if (listType instanceof ParameterizedType parameterized
        && parameterized.getActualTypeArguments()[0] instanceof Class<?> element) {
      return element;
    }
    throw new IllegalStateException("a list field without an element type: " + listType);
  }
}
