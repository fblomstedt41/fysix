package net.force2dev.fysix2.clientcore.internal;

import java.lang.reflect.RecordComponent;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;
import net.force2dev.fysix2.clientcore.api.EditorSession;
import net.force2dev.fysix2.editorcore.api.ObjectKind;
import net.force2dev.fysix2.editorcore.api.Schema;
import net.force2dev.fysix2.editorcore.api.SchemaField;
import net.force2dev.fysix2.format.api.DecorDef;
import net.force2dev.fysix2.format.api.EnemyDef;
import net.force2dev.fysix2.format.api.PathDef;
import net.force2dev.fysix2.format.api.Point;

/**
 * The rows of the editor's property panel for one record of the level format, made from the schema
 * (FX_R11.06): every field the panel edits, with its label, help, unit and value in the language in
 * force. A point is two rows, x and y; a nested record, such as a wall's material, is its fields; a
 * field that may be left out, such as a body's orbit, is a row that sets it going or stops it, and
 * its fields when it is set. A field that names an object of the level is chosen among them
 * (FX_R12.07); a list of records, as the level's waves, is a row of how many there are and the rows
 * of each, by its number (FX_R11.22).
 */
final class PropertyRows {

  /**
   * A row as the panel shows it, with the values its choices stand for.
   *
   * @param shown the row
   * @param values for a choice, the value each choice stands for; otherwise empty
   */
  record Row(EditorSession.PropertyRow shown, List<Object> values) {}

  /**
   * The names the fields that name something can take, besides none.
   *
   * @param objects the level's objects of each kind a field names, by kind; the object whose panel
   *     it is left out, for a body cannot circle itself, nor a ship escort itself
   * @param groups the groups of the level's computer ships, for a wave's groups
   * @param ships the classes the game's computer ships fly, for a computer ship's class
   */
  record Names(
      Map<ObjectKind, List<String>> objects,
      List<String> groups,
      List<String> ships,
      List<String> motherClasses) {

    /** Copies the lists. */
    Names {
      Map<ObjectKind, List<String>> copied = new EnumMap<>(ObjectKind.class);
      objects.forEach((kind, list) -> copied.put(kind, List.copyOf(list)));
      objects = copied;
      groups = List.copyOf(groups);
      ships = List.copyOf(ships);
      motherClasses = List.copyOf(motherClasses);
    }

    /** The names with no ship classes besides the computer ships'. */
    Names(Map<ObjectKind, List<String>> objects, List<String> groups, List<String> ships) {
      this(objects, groups, ships, List.of());
    }
  }

  private final Schema schema;
  private final Texts texts;
  private final Names names;

  PropertyRows(Schema schema, Texts texts, Names names) {
    this.schema = schema;
    this.texts = texts;
    this.names = names;
  }

  /**
   * The rows of a record.
   *
   * @param value the record
   * @return its rows, in the order of its fields
   */
  List<Row> of(Record value) {
    List<Row> rows = new ArrayList<>();
    add(value.getClass(), value, "", rows);
    return rows;
  }

  private void add(Class<? extends Record> type, Record value, String prefix, List<Row> rows) {
    add(type, value, prefix, "", rows);
  }

  /** The rows of a record, their labels after a heading, as an entry's of a list has. */
  private void add(
      Class<? extends Record> type, Record value, String prefix, String heading, List<Row> rows) {
    for (SchemaField field : schema.fields(type)) {
      if (!field.editable() || !shown(value, field)) {
        continue;
      }
      int before = rows.size();
      fieldRows(type, value, prefix, field, rows);
      if (!heading.isEmpty()) {
        for (int i = before; i < rows.size(); i++) {
          rows.set(i, headed(rows.get(i), heading));
        }
      }
      // The field's own rows get its default; a nested record's rows have their fields' own.
      String path = prefix + field.path();
      for (int i = before; i < rows.size(); i++) {
        Row row = rows.get(i);
        String at = row.shown().path();
        if (at.equals(path) || at.equals(path + ".x") || at.equals(path + ".y")) {
          rows.set(i, withPreset(row, preset(field, at.substring(path.length()))));
        }
      }
    }
  }

  /**
   * Whether a field's row is shown: a computer ship's path, zone and ship to escort only for the
   * behaviour that uses it, or while it is set, so that one left over can be cleared (FX_R12.07).
   */
  private static boolean shown(Record value, SchemaField field) {
    if (!(value instanceof EnemyDef enemy) || field.names() == null) {
      return true;
    }
    return field.path().equals(EnemyDef.uses(enemy.behaviour()))
        || !((String) read(value, field.path())).isEmpty();
  }

  private static Row headed(Row row, String heading) {
    EditorSession.PropertyRow shown = row.shown();
    return new Row(
        new EditorSession.PropertyRow(
            shown.path(),
            heading + shown.label(),
            shown.help(),
            shown.kind(),
            shown.value(),
            shown.unit(),
            shown.preset(),
            shown.choices(),
            shown.chosen()),
        row.values());
  }

  private void fieldRows(
      Class<? extends Record> type,
      Record value,
      String prefix,
      SchemaField field,
      List<Row> rows) {
    String path = prefix + field.path();
    String key = type.getSimpleName() + "." + field.path();
    Object current = read(value, field.path());
    Class<?> valueType = field.valueType();
    if (field.names() != null || key.equals("EnemyDef.ship") || key.equals("MotherShipDef.ship")) {
      // A computer ship flies a class of one piece; a mother ship is a class with parts.
      List<String> among =
          field.names() != null
              ? names.objects().getOrDefault(field.names(), List.of())
              : key.equals("EnemyDef.ship") ? names.ships() : names.motherClasses();
      rows.add(named(path, key, field, (String) current, among));
    } else if (key.equals("WaveDef.groups")) {
      rows.add(groups(path, key, (List<?>) current));
    } else if (valueType == List.class
        && field.elementType().isRecord()
        && field.elementType() != Point.class) {
      // A list of records, as the level's waves: how many, and each by its number.
      List<?> entries = (List<?>) current;
      rows.add(number(path, label(key), help(key), entries.size(), ""));
      for (int i = 0; i < entries.size(); i++) {
        String heading =
            texts.format("editor.entry", texts.format(EditorTexts.ENTRIES.get(key), i + 1));
        add(
            field.elementType().asSubclass(Record.class),
            (Record) entries.get(i),
            path + "." + i + ".",
            heading,
            rows);
      }
    } else if (valueType == Point.class) {
      Point point = (Point) current;
      String unit = unit(type, field.path());
      rows.add(number(path + ".x", label(key) + " x", help(key), point.x(), unit));
      rows.add(number(path + ".y", label(key) + " y", help(key), point.y(), unit));
    } else if (valueType.isRecord()) {
      if (field.optional()) {
        rows.add(flag(path, label(key), help(key), current != null));
      }
      if (current != null) {
        add(valueType.asSubclass(Record.class), (Record) current, path + ".", rows);
      }
    } else if (valueType == double.class || valueType == int.class) {
      rows.add(number(path, label(key), help(key), current, unit(type, field.path())));
    } else if (valueType == boolean.class) {
      rows.add(flag(path, label(key), help(key), (boolean) current));
    } else if (valueType == String.class && !field.choices().isEmpty()) {
      rows.add(choice(path, key, field, (String) current));
    } else if (valueType == String.class) {
      rows.add(row(path, label(key), help(key), EditorSession.Kind.TEXT, (String) current, ""));
    } else if (valueType == List.class && field.elementType() == String.class) {
      rows.add(choices(path, key, field, (List<?>) current));
    } else {
      // A list of corners or points, edited on the level rather than in the panel.
      int count = current instanceof List<?> list ? list.size() : 0;
      rows.add(
          row(
              path,
              label(key),
              help(key),
              EditorSession.Kind.INFO,
              texts.format(pointsWord(type), count),
              ""));
    }
  }

  /**
   * How the points of a record are counted: a path's and decor's are points, a polygon's corners.
   */
  private static String pointsWord(Class<?> type) {
    return type == PathDef.class || type == DecorDef.class ? "editor.points" : "editor.corners";
  }

  /**
   * A field's default in words, for the row of a point's part when {@code part} is ".x" or ".y".
   */
  private String preset(SchemaField field, String part) {
    Object value = field.defaultValue();
    String text;
    if (value instanceof Point point) {
      text = format(part.equals(".y") ? point.y() : point.x());
    } else if (value instanceof Double || value instanceof Integer) {
      text = format(value);
    } else if (value instanceof Boolean flag) {
      text = texts.get(flag ? "editor.yes" : "editor.no");
    } else if (value instanceof Record) {
      text = texts.get("editor.yes");
    } else if (value == null || (field.names() != null && value.equals(""))) {
      text = texts.get(field.valueType().isRecord() ? "editor.no" : "editor.none");
    } else if (value instanceof List<?> list && field.elementType() == String.class) {
      List<String> words = new ArrayList<>();
      for (Object choice : list) {
        String word = EditorTexts.CHOICES.get(field.type() + "." + field.path() + "=" + choice);
        words.add(word == null ? (String) choice : texts.get(word));
      }
      text = String.join(", ", words);
    } else if (value instanceof List<?> list && field.elementType() == Point.class) {
      text =
          texts.format(
              field.type().equals("PathDef") || field.type().equals("DecorDef")
                  ? "editor.points"
                  : "editor.corners",
              list.size());
    } else if (value instanceof List<?> list) {
      text = format(list.size());
    } else if (!field.choices().isEmpty()) {
      text = texts.get(EditorTexts.CHOICES.get(field.type() + "." + field.path() + "=" + value));
    } else {
      text = value.toString();
    }
    return texts.format("editor.preset", text);
  }

  private static Row withPreset(Row row, String preset) {
    EditorSession.PropertyRow shown = row.shown();
    return new Row(
        new EditorSession.PropertyRow(
            shown.path(),
            shown.label(),
            shown.help(),
            shown.kind(),
            shown.value(),
            shown.unit(),
            preset,
            shown.choices(),
            shown.chosen()),
        row.values());
  }

  /**
   * A field that names something, chosen among what there is to name: none first, then each by its
   * name. None is null for a field that may be left out, as a moon's body, and empty for one that
   * may not; a computer ship's class has no none. A name the field holds that is not among them is
   * offered too, so that it shows.
   */
  private Row named(
      String path, String key, SchemaField field, String current, List<String> among) {
    List<String> words = new ArrayList<>();
    List<Object> values = new ArrayList<>();
    List<Boolean> chosen = new ArrayList<>();
    if (field.names() != null) {
      words.add(texts.get("editor.none"));
      String none = field.optional() ? null : "";
      values.add(none);
      chosen.add(current == null || current.equals(none));
    }
    List<String> offered = new ArrayList<>(among);
    if (current != null && !current.isEmpty() && !offered.contains(current)) {
      offered.add(current);
    }
    for (String name : offered) {
      words.add(name);
      values.add(name);
      chosen.add(name.equals(current));
    }
    String shown = texts.get("editor.none");
    for (int i = 0; i < values.size(); i++) {
      if (chosen.get(i)) {
        shown = words.get(i);
      }
    }
    return new Row(
        new EditorSession.PropertyRow(
            path, label(key), help(key), EditorSession.Kind.CHOICE, shown, "", "", words, chosen),
        values);
  }

  /**
   * A wave's groups: each group of the level's computer ships, on when the wave sends it, and one
   * the wave sends that no ship has, so that it can be turned off.
   */
  private Row groups(String path, String key, List<?> current) {
    List<String> offered = new ArrayList<>(names.groups());
    for (Object group : current) {
      if (!offered.contains((String) group)) {
        offered.add((String) group);
      }
    }
    List<Object> values = new ArrayList<>(offered);
    List<Boolean> chosen = new ArrayList<>();
    for (String group : offered) {
      chosen.add(current.contains(group));
    }
    List<String> sent = new ArrayList<>();
    current.forEach(group -> sent.add((String) group));
    return new Row(
        new EditorSession.PropertyRow(
            path,
            label(key),
            help(key),
            EditorSession.Kind.CHOICES,
            String.join(", ", sent),
            "",
            "",
            offered,
            chosen),
        values);
  }

  private Row choice(String path, String key, SchemaField field, String current) {
    List<String> words = new ArrayList<>();
    List<Object> values = new ArrayList<>();
    List<Boolean> chosen = new ArrayList<>();
    for (String choice : field.choices()) {
      words.add(texts.get(EditorTexts.CHOICES.get(key + "=" + choice)));
      values.add(choice);
      chosen.add(choice.equals(current));
    }
    String value = current == null ? texts.get("editor.none") : current;
    for (int i = 0; i < values.size(); i++) {
      if (chosen.get(i)) {
        value = words.get(i);
      }
    }
    return new Row(
        new EditorSession.PropertyRow(
            path, label(key), help(key), EditorSession.Kind.CHOICE, value, "", "", words, chosen),
        values);
  }

  private Row choices(String path, String key, SchemaField field, List<?> current) {
    List<String> words = new ArrayList<>();
    List<Object> values = new ArrayList<>();
    List<Boolean> chosen = new ArrayList<>();
    List<String> shown = new ArrayList<>();
    for (String choice : field.choices()) {
      String word = texts.get(EditorTexts.CHOICES.get(key + "=" + choice));
      words.add(word);
      values.add(choice);
      chosen.add(current.contains(choice));
      if (current.contains(choice)) {
        shown.add(word);
      }
    }
    return new Row(
        new EditorSession.PropertyRow(
            path,
            label(key),
            help(key),
            EditorSession.Kind.CHOICES,
            String.join(", ", shown),
            "",
            "",
            words,
            chosen),
        values);
  }

  private Row number(String path, String label, String help, Object value, String unit) {
    return row(path, label, help, EditorSession.Kind.NUMBER, format(value), unit);
  }

  private Row flag(String path, String label, String help, boolean on) {
    return new Row(
        new EditorSession.PropertyRow(
            path,
            label,
            help,
            EditorSession.Kind.FLAG,
            texts.get(on ? "editor.yes" : "editor.no"),
            "",
            "",
            List.of(texts.get("editor.no"), texts.get("editor.yes")),
            List.of(!on, on)),
        List.of(false, true));
  }

  private static Row row(
      String path, String label, String help, EditorSession.Kind kind, String value, String unit) {
    return new Row(
        new EditorSession.PropertyRow(
            path, label, help, kind, value, unit, "", List.of(), List.of()),
        List.of());
  }

  private String unit(Class<? extends Record> type, String path) {
    return EditorTexts.unit(schema.field(type, path).unit(), texts);
  }

  private String label(String key) {
    return texts.get(EditorTexts.LABELS.get(key));
  }

  private String help(String key) {
    return texts.get(EditorTexts.HELP.get(key));
  }

  /**
   * A number as the panel shows it: whole numbers without decimals, others with up to four.
   *
   * @param value an integer or a double
   * @return the text
   */
  static String format(Object value) {
    if (value instanceof Integer whole) {
      return Integer.toString(whole);
    }
    double number = (double) value;
    if (number == Math.rint(number) && Math.abs(number) < 1e15) {
      return Long.toString((long) number);
    }
    String text = String.format(Locale.ROOT, "%.4f", number);
    return text.replaceAll("0+$", "").replaceAll("\\.$", "");
  }

  /** A number as a person types it: a sign, digits with a point or comma, and an exponent. */
  private static final Pattern NUMBER =
      Pattern.compile("[-+]?(\\d+([.,]\\d*)?|[.,]\\d+)([eE][-+]?\\d+)?");

  /**
   * Reads a number typed in the panel; a decimal comma is taken as a point.
   *
   * @param text what was typed
   * @return the number, or null when it is none
   */
  static Double parse(String text) {
    String typed = text.strip();
    if (!NUMBER.matcher(typed).matches()) {
      return null;
    }
    double value = Double.parseDouble(typed.replace(',', '.'));
    return Double.isFinite(value) ? value : null;
  }

  static Object read(Record record, String name) {
    for (RecordComponent component : record.getClass().getRecordComponents()) {
      if (component.getName().equals(name)) {
        try {
          return component.getAccessor().invoke(record);
        } catch (ReflectiveOperationException e) {
          throw new IllegalStateException("cannot read " + name, e);
        }
      }
    }
    throw new IllegalArgumentException(record.getClass().getSimpleName() + " has no " + name);
  }
}
