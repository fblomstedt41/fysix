package net.force2dev.fysix2.editorcore.api;

import java.util.List;

/**
 * One field of the level format, as the property panel shows it (FX_R11.06).
 *
 * @param type the record of the format the field belongs to, such as {@code "BodyDef"}
 * @param path the field's name, or its path from {@code type} with dots for a field of a nested
 *     record, such as {@code "orbit.radius"}
 * @param valueType the Java type of its value, such as {@code double.class}, {@code String.class},
 *     {@code List.class}, or a record of the format such as {@code OrbitDef.class}
 * @param elementType for a list, the type of its elements; otherwise null
 * @param unit the unit the value is given in
 * @param description what the field does, for the panel and its tooltip
 * @param defaultValue the value a new level or a newly placed object gets, from the editor's
 *     defaults; null only for an optional field
 * @param choices the values a text, or the elements of a list of texts, can take; empty when any
 *     text will do
 * @param optional whether the field may be left out (null), such as a body's orbit
 * @param editable whether it is changed in the panel; the format version is the editor's, and the
 *     level's lists of objects are changed by placing and removing objects
 * @param names the kind of object of the level whose name the field holds, such as a path for a
 *     computer ship's path, so that it is chosen among them; null when it names none
 */
public record SchemaField(
    String type,
    String path,
    Class<?> valueType,
    Class<?> elementType,
    Unit unit,
    String description,
    Object defaultValue,
    List<String> choices,
    boolean optional,
    boolean editable,
    ObjectKind names) {

  /** Copies the list. */
  public SchemaField {
    choices = List.copyOf(choices);
  }
}
