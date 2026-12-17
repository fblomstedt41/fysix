package net.force2dev.fysix2.format.internal;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.exc.MismatchedInputException;
import com.fasterxml.jackson.databind.exc.UnrecognizedPropertyException;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.io.CharConversionException;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.UncheckedIOException;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.RecordComponent;
import java.lang.reflect.Type;
import java.util.List;
import java.util.Map;
import net.force2dev.fysix2.format.api.BodyDef;
import net.force2dev.fysix2.format.api.FormatException;
import net.force2dev.fysix2.format.api.OrbitDef;
import net.force2dev.fysix2.format.api.RuleSet;
import net.force2dev.fysix2.format.api.ShipDef;
import net.force2dev.fysix2.format.api.WeaponDef;

/** Strict JSON reading with migration, and readable JSON writing. */
public final class JsonCodec {

  private static final ObjectMapper MAPPER =
      new ObjectMapper()
          .enable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
          .enable(DeserializationFeature.FAIL_ON_MISSING_CREATOR_PROPERTIES)
          .enable(DeserializationFeature.FAIL_ON_NULL_FOR_PRIMITIVES)
          .enable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS)
          // A field given twice would otherwise be read as its last value, without a word.
          .enable(DeserializationFeature.FAIL_ON_READING_DUP_TREE_KEY)
          // A fraction given for a whole number would otherwise be cut to its whole part, so that
          // a team of 5e-324 became team 0 without a word.
          .disable(DeserializationFeature.ACCEPT_FLOAT_AS_INT)
          .enable(SerializationFeature.INDENT_OUTPUT);

  /** The library's words for a field given twice in one object. */
  private static final java.util.regex.Pattern DUPLICATE =
      java.util.regex.Pattern.compile("Duplicate field '([^']*)'");

  private JsonCodec() {}

  /**
   * Reads a versioned document, migrating it to the current version first.
   *
   * @param in the JSON text
   * @param source name used in error messages
   * @param type the record type of the current version
   * @param migrations the migrations available, one per old version
   * @param current the version of this kind of file that the game reads and writes
   * @param <T> the record type
   * @return the document as a record
   * @throws FormatException naming the source and the field when the document cannot be used
   */
  public static <T> T read(
      InputStream in, String source, Class<T> type, List<Migration> migrations, int current) {
    return read(in, source, type, migrations, current, null, List.of(), 0);
  }

  /**
   * Reads a versioned document that holds a versioned document of another kind in one of its
   * fields, migrating each to its current version first: a building block holds a level, which
   * follows the level format's migrations (docs/adr/0106).
   *
   * @param in the JSON text
   * @param source name used in error messages
   * @param type the record type of the current version
   * @param migrations the migrations available for the document, one per old version
   * @param current the version of the document that the game reads and writes
   * @param field the field holding the inner document; null for none
   * @param fieldMigrations the migrations of the inner document
   * @param fieldCurrent the version of the inner document that the game reads and writes
   * @param <T> the record type
   * @return the document as a record
   * @throws FormatException naming the source and the field when the document cannot be used
   */
  public static <T> T read(
      InputStream in,
      String source,
      Class<T> type,
      List<Migration> migrations,
      int current,
      String field,
      List<Migration> fieldMigrations,
      int fieldCurrent) {
    try {
      JsonNode tree = MAPPER.readTree(in);
      if (tree == null || !tree.isObject()) {
        throw new FormatException(source, "the file must contain a JSON object");
      }
      finite(tree, "", source);
      tree = upgrade(tree, "", migrations, current, source);
      if (field != null && tree.get(field) instanceof ObjectNode inner) {
        ((ObjectNode) tree)
            .set(field, upgrade(inner, field + ".", fieldMigrations, fieldCurrent, source));
      }
      nulls(tree, type, "", source);
      return MAPPER.treeToValue(tree, type);
    } catch (UnrecognizedPropertyException e) {
      throw new FormatException(
          source, fieldPath(e) + "unknown field '" + e.getPropertyName() + "'");
    } catch (MismatchedInputException e) {
      // The library's own wording names its classes and settings; say it in the file's terms.
      String message = shortMessage(e);
      java.util.regex.Matcher twice = DUPLICATE.matcher(message);
      if (twice.lookingAt()) {
        // The library knows no path to a field of a tree it is still building: the line says where.
        String line = e.getLocation() == null ? "" : ", on line " + e.getLocation().getLineNr();
        throw new FormatException(
            source, "the field '" + twice.group(1) + "' is given twice" + line);
      }
      throw new FormatException(
          source,
          fieldPath(e)
              + (message.startsWith("Missing creator property")
                  ? "the field is missing"
                  : "the value is of the wrong kind"));
    } catch (JsonMappingException e) {
      throw new FormatException(source, fieldPath(e) + shortMessage(e));
    } catch (JsonProcessingException e) {
      throw new FormatException(source, "not valid JSON: " + shortMessage(e));
    } catch (CharConversionException e) {
      // Bytes the library takes for UTF-32 that hold no character: the file is broken, not the
      // disk (architecture review W6, round 2).
      throw new FormatException(source, "not valid text: " + e.getMessage());
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }

  /**
   * Refuses a number that no double holds, such as {@code 1e999}, which the library would read as
   * an infinity: the game can do nothing with it, and it is named before anything is built from it.
   */
  private static void finite(JsonNode node, String path, String source) {
    if (node.isNumber()) {
      if (!Double.isFinite(node.doubleValue())) {
        throw new FormatException(source, path + ": the number is too large to be used");
      }
    } else if (node.isObject()) {
      for (var field : node.properties()) {
        finite(
            field.getValue(),
            path.isEmpty() ? field.getKey() : path + "." + field.getKey(),
            source);
      }
    } else if (node.isArray()) {
      for (int i = 0; i < node.size(); i++) {
        finite(node.get(i), path + "[" + i + "]", source);
      }
    }
  }

  /**
   * The fields that may be null, each so decided and documented: a body that stands still has no
   * orbit ({@link BodyDef#orbit}), a planet or moon is no star ({@link BodyDef#star}), a body
   * without air has no atmosphere ({@link BodyDef#atmosphere}), an orbit round the fixed point
   * names no body ({@link OrbitDef#around}), a weapon that fires shots lays no mine ({@link
   * WeaponDef#mine}), a weapon of one shot fires no fan ({@link WeaponDef#spread}), one that is not
   * guided seeks nothing ({@link WeaponDef#homing}) and one that fires shots has no beam ({@link
   * WeaponDef#beam}), a ship of one piece is no mother ship ({@link ShipDef#mother}), and a class
   * without side thrusters has none ({@link ShipDef#sideThrusters}). Any other field given as null
   * is refused.
   */
  private static final List<Field> MAY_BE_NULL =
      List.of(
          new Field(BodyDef.class, "orbit"),
          new Field(BodyDef.class, "star"),
          new Field(BodyDef.class, "atmosphere"),
          new Field(OrbitDef.class, "around"),
          new Field(WeaponDef.class, "mine"),
          new Field(WeaponDef.class, "spread"),
          new Field(WeaponDef.class, "homing"),
          new Field(WeaponDef.class, "beam"),
          new Field(ShipDef.class, "mother"),
          new Field(ShipDef.class, "sideThrusters"),
          new Field(RuleSet.class, "onlyWeapon"));

  /** A field of a record of the formats: the record, and the field's name. */
  private record Field(Class<?> record, String name) {}

  /**
   * Refuses a value given as null where the format allows none, naming it: a field other than those
   * of {@link #MAY_BE_NULL}, and an entry of a list or a map. The records copy their lists and
   * maps, which take no null, and the checks after the reader take a text or a record to be there:
   * the library would name the record rather than the field, and a check would throw (architecture
   * review W6, N5, and round 2, D3). A number or a truth value given as null is left to the
   * library, which names it, as it names a missing field. The document is walked along the record
   * type it is to become, so every format is covered alike.
   */
  private static void nulls(JsonNode node, Type type, String path, String source) {
    Class<?> raw = raw(type);
    if (raw.isRecord() && node.isObject()) {
      for (RecordComponent component : raw.getRecordComponents()) {
        JsonNode value = node.get(component.getName());
        if (value == null) {
          continue;
        }
        String where = path.isEmpty() ? component.getName() : path + "." + component.getName();
        if (value.isNull()) {
          refuseNull(component, where, source);
        } else {
          nulls(value, component.getGenericType(), where, source);
        }
      }
    } else if (List.class.isAssignableFrom(raw)
        && node.isArray()
        && type instanceof ParameterizedType list) {
      Type entry = list.getActualTypeArguments()[0];
      for (int i = 0; i < node.size(); i++) {
        String where = path + "[" + i + "]";
        if (node.get(i).isNull()) {
          throw new FormatException(source, where + ": must not be null");
        }
        nulls(node.get(i), entry, where, source);
      }
    } else if (Map.class.isAssignableFrom(raw)
        && node.isObject()
        && type instanceof ParameterizedType map) {
      Type entry = map.getActualTypeArguments()[1];
      for (var field : node.properties()) {
        String where = path + "." + field.getKey();
        if (field.getValue().isNull()) {
          throw new FormatException(source, where + ": must not be null");
        }
        nulls(field.getValue(), entry, where, source);
      }
    }
  }

  /** Refuses a field given as null, unless it holds a number or a truth value, or may be null. */
  private static void refuseNull(RecordComponent component, String where, String source) {
    Class<?> kind = component.getType();
    if (List.class.isAssignableFrom(kind)) {
      throw new FormatException(source, where + ": must be a list, not null");
    }
    if (Map.class.isAssignableFrom(kind)) {
      throw new FormatException(source, where + ": must be an object, not null");
    }
    if (!kind.isPrimitive()
        && !MAY_BE_NULL.contains(new Field(component.getDeclaringRecord(), component.getName()))) {
      throw new FormatException(source, where + ": must not be null");
    }
  }

  /** The class of a type, or of the type a parameterized type parameterizes. */
  private static Class<?> raw(Type type) {
    if (type instanceof Class<?> plain) {
      return plain;
    }
    if (type instanceof ParameterizedType parameterized
        && parameterized.getRawType() instanceof Class<?> plain) {
      return plain;
    }
    return Object.class;
  }

  /**
   * Brings a document of an old version up to the current one, naming its version field by the path
   * it has in the file.
   */
  private static JsonNode upgrade(
      JsonNode document, String path, List<Migration> migrations, int current, String source) {
    JsonNode tree = document;
    JsonNode versionNode = tree.get("formatVersion");
    if (versionNode == null || !versionNode.isInt()) {
      throw new FormatException(source, path + "formatVersion: missing or not a whole number");
    }
    int version = versionNode.asInt();
    if (version < 1) {
      throw new FormatException(source, path + "formatVersion: " + version + " is not a version");
    }
    if (version > current) {
      throw new FormatException(
          source,
          path
              + "formatVersion: the file is version "
              + version
              + " but this game reads up to version "
              + current
              + "; it was made by a newer game");
    }
    while (version < current) {
      tree = migrate(tree, version, migrations, path, source);
      version++;
      // The document is now of the next version, whatever the migration did to the number.
      if (tree instanceof ObjectNode object) {
        object.put("formatVersion", version);
      }
    }
    return tree;
  }

  private static JsonNode migrate(
      JsonNode tree, int version, List<Migration> migrations, String path, String source) {
    for (Migration migration : migrations) {
      if (migration.from() == version) {
        try {
          return migration.apply(tree);
        } catch (IllegalArgumentException e) {
          throw new FormatException(source, path + e.getMessage());
        }
      }
    }
    throw new FormatException(
        source, path + "formatVersion: no migration from version " + version + " is available");
  }

  private static String fieldPath(JsonMappingException e) {
    StringBuilder path = new StringBuilder();
    for (JsonMappingException.Reference reference : e.getPath()) {
      if (reference.getFieldName() != null) {
        if (path.length() > 0) {
          path.append('.');
        }
        path.append(reference.getFieldName());
      } else {
        path.append('[').append(reference.getIndex()).append(']');
      }
    }
    return path.length() == 0 ? "" : path + ": ";
  }

  private static String shortMessage(JsonProcessingException e) {
    String message = e.getOriginalMessage();
    return message == null ? e.getClass().getSimpleName() : message;
  }

  /**
   * Writes a record as indented JSON.
   *
   * @param value the record
   * @param out receives the JSON text
   */
  public static void write(Object value, OutputStream out) {
    try {
      MAPPER.writeValue(out, value);
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }
}
