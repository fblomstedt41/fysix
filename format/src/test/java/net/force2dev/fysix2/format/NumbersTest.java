package net.force2dev.fysix2.format;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.DoubleNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiFunction;
import java.util.stream.Stream;
import net.force2dev.fysix2.format.api.FormatException;
import net.force2dev.fysix2.format.api.Formats;
import net.force2dev.fysix2.format.api.LevelChecks;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.format.api.WallDef;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/** A number the game cannot use is refused when its file is read, and the field is named. */
class NumbersTest {

  private static final Path ASSETS = Path.of("..", "assets");

  /**
   * A level with one object of every kind W6, W7 and W8 added, a computer ship on a path and a
   * wave: no shipped level has them all (architecture review W6, D2). Its version 6 form, without
   * W7's, is read through the migration like any other file.
   */
  private static final Path EVERYTHING =
      Path.of("src", "test", "resources", "levels", "v8", "everything.json");

  private static final ObjectMapper JSON = new ObjectMapper();

  /** A number no double holds; the library would read it as an infinity. */
  private static final String TOO_LARGE = "1e999";

  /** Put in place of a number, then replaced in the text, since the library writes no 1e999. */
  private static final double MARK = 987_654.123_456_789;

  /** A number found in a file: where, and the path the reader names. */
  private record Found(JsonNode parent, String key, int index, String path) {}

  @Test
  @Krav("FX_R19.05")
  void everyNumberInEveryShippedFileIsRefusedNamingItsFieldWhenNoDoubleCanHoldIt()
      throws IOException {
    List<String> failures = new ArrayList<>();
    int tried = refusals(files(), TOO_LARGE, false, failures);
    assertTrue(failures.isEmpty(), String.join("\n", failures));
    assertTrue(tried > 100, tried + " fields tried");
  }

  @Test
  @Krav({"FX_R19.05", "FX_R07.10"})
  void everyNumberOfEveryShippedLevelIsRefusedNamingItsFieldBeyondAMillionOrBelowAMillionth()
      throws IOException {
    // 1e155 is a number, but its square is not: a wall corner there left the ships at NaN
    // (architecture review W5, round 2, D3).
    List<Path> levels = new ArrayList<>();
    for (Path file : files()) {
      if (file.equals(EVERYTHING) || nameOf(file).replace('\\', '/').startsWith("levels/")) {
        levels.add(file);
      }
    }
    List<String> failures = new ArrayList<>();
    int tried = refusals(levels, "1e155", true, failures);
    tried += refusals(levels, "-1000001", true, failures);
    // A whole number beyond the bound too, such as a pad's team of a million and one.
    tried += refusals(levels, "1000001", true, failures);
    // And at the small end: a period or a mass of 5e-324 is a number that no division survives
    // (architecture review W5, round 3, D6); in a whole-number field it is no whole number.
    tried += refusals(levels, "5e-324", true, failures);
    tried += refusals(levels, "1e-307", true, failures);
    // And just under the bound, so that a weaker bound is caught too.
    tried += refusals(levels, "9e-7", true, failures);
    assertTrue(failures.isEmpty(), String.join("\n", failures));
    assertTrue(tried > 100, tried + " fields tried");
  }

  /**
   * Puts a value in place of each number of each file in turn, one of each field, and lists those
   * read anyway or refused without naming their field.
   *
   * @param byId whether the field is named with each entry's id, as the level's own checks name it,
   *     or with its place in the list, as the reader does
   * @return how many fields were tried
   */
  private static int refusals(List<Path> files, String value, boolean byId, List<String> failures)
      throws IOException {
    int tried = 0;
    for (Path file : files) {
      BiFunction<InputStream, String, Object> reader = reader(file);
      JsonNode tree = JSON.readTree(file.toFile());
      List<Found> numbers = new ArrayList<>();
      numbers(tree, "", numbers);
      List<String> shapes = new ArrayList<>();
      for (int k = 0; k < numbers.size(); k++) {
        Found number = numbers.get(k);
        // One of each field: the first corner of the walls stands for every corner.
        String shape = number.path().replaceAll("\\[\\d+\\]", "[]");
        if (number.path().equals("formatVersion") || shapes.contains(shape)) {
          continue;
        }
        shapes.add(shape);
        tried++;
        JsonNode copy = JSON.readTree(file.toFile());
        List<Found> again = new ArrayList<>();
        numbers(copy, "", again);
        put(again.get(k), MARK);
        String text = JSON.writeValueAsString(copy).replace(String.valueOf(MARK), value);
        String name = nameOf(file);
        String field = byId ? named(tree, number.path()) : number.path();
        try {
          Object read =
              reader.apply(new ByteArrayInputStream(text.getBytes(StandardCharsets.UTF_8)), name);
          failures.add(name + " " + field + ": " + value + " was read, into a " + read.getClass());
        } catch (FormatException e) {
          if (!names(e.getMessage(), field) && !names(e.getMessage(), number.path())) {
            failures.add(name + " " + field + ": not named in '" + e.getMessage() + "'");
          }
        }
      }
    }
    return tried;
  }

  /**
   * Whether a message names a field: the field itself, or the entry of a list it belongs to
   * (gravityPoints[skölden-sv]), or for a field of the level the field's own name, which a check of
   * two fields together names with the other (width, height).
   */
  private static boolean names(String message, String field) {
    if (message.contains(field + ":")) {
      return true;
    }
    int entry = field.indexOf(']');
    if (entry >= 0) {
      return message.contains(field.substring(0, entry + 1));
    }
    String top = field.contains(".") ? field.substring(0, field.indexOf('.')) : field;
    return message.contains(top);
  }

  /** A path with each list entry that has an id named by it: walls[ram-nere].points[0].x. */
  private static String named(JsonNode root, String path) {
    StringBuilder out = new StringBuilder();
    JsonNode at = root;
    java.util.regex.Matcher step =
        java.util.regex.Pattern.compile("([^.\\[]+)|\\[(\\d+)\\]").matcher(path);
    while (step.find()) {
      if (step.group(1) != null) {
        if (out.length() > 0) {
          out.append('.');
        }
        out.append(step.group(1));
        at = at.get(step.group(1));
      } else {
        at = at.get(Integer.parseInt(step.group(2)));
        JsonNode id = at.get("id");
        out.append('[')
            .append(id != null && id.isTextual() ? id.asText() : step.group(2))
            .append(']');
      }
    }
    return out.toString();
  }

  @Test
  @Krav({"FX_R19.05", "FX_R07.10", "FX_R07.01"})
  void aFieldLargerThanAnyWorldCanHoldIsRefusedThoughItIsANumber() throws IOException {
    String text = Files.readString(ASSETS.resolve("levels/tvillingarna.json"));
    LevelDef level =
        Formats.readLevel(
            new ByteArrayInputStream(text.getBytes(StandardCharsets.UTF_8)), "tvillingarna");
    for (String field : List.of("width", "height")) {
      double now = field.equals("width") ? level.width() : level.height();
      // Twice the largest shipped level is the limit; a little more is refused.
      for (double value : List.of(200_001.0, 1e9, 1e20)) {
        String changed =
            text.replaceFirst(
                "\"" + field + "\"\\s*:\\s*" + (long) now + "(\\.0)?",
                "\"" + field + "\": " + value);
        FormatException e =
            assertThrows(
                FormatException.class,
                () ->
                    Formats.readLevel(
                        new ByteArrayInputStream(changed.getBytes(StandardCharsets.UTF_8)),
                        "bred.json"),
                field + " " + value);
        assertEquals("bred.json: width, height: at most 200000 e each", e.getMessage());
      }
    }
    String largest =
        text.replaceFirst("\"width\"\\s*:\\s*[0-9.]+", "\"width\": 200000")
            .replaceFirst("\"height\"\\s*:\\s*[0-9.]+", "\"height\": 200000");
    assertEquals(
        200_000,
        Formats.readLevel(
                new ByteArrayInputStream(largest.getBytes(StandardCharsets.UTF_8)), "stor.json")
            .width(),
        "the largest is read");
  }

  @Test
  @Krav("FX_R19.05")
  void aLevelMadeInMemoryWithANumberThatIsNoNumberIsRefusedNamingIt() throws IOException {
    LevelDef level =
        Formats.readLevel(Files.newInputStream(ASSETS.resolve("levels/grottan.json")), "grottan");
    WallDef first = level.walls().get(0);
    List<Point> corners = new ArrayList<>(first.points());
    corners.set(1, new Point(corners.get(1).x(), Double.NaN));
    List<WallDef> walls = new ArrayList<>(level.walls());
    walls.set(0, new WallDef(first.id(), corners, first.material()));
    LevelDef broken =
        new LevelDef(
            level.formatVersion(),
            level.name(),
            level.width(),
            level.height(),
            walls,
            level.bodies(),
            level.freeBodies(),
            level.spawns(),
            level.uniformGravity(),
            level.deadlyWalls(),
            level.description(),
            level.builder(),
            level.edge(),
            level.drag(),
            level.fuel(),
            level.modes(),
            level.gravityRole(),
            level.minView(),
            level.maxView(),
            level.gravityPoints(),
            level.pads(),
            level.zones(),
            level.gates());
    FormatException e =
        assertThrows(FormatException.class, () -> LevelChecks.structure(broken, "minne"));
    assertEquals("minne: walls[ram-nere].points[1].y: must be a number, not NaN", e.getMessage());
  }

  private static List<Path> files() throws IOException {
    List<Path> files = new ArrayList<>();
    for (String folder : List.of("levels", "data/ships", "data/weapons", "data/rules")) {
      try (Stream<Path> listed = Files.list(ASSETS.resolve(folder))) {
        listed.filter(p -> p.toString().endsWith(".json")).sorted().forEach(files::add);
      }
    }
    files.add(ASSETS.resolve("data/tuning.json"));
    files.add(EVERYTHING);
    return files;
  }

  /** A file's name as its errors give it: its path under the assets, or its own for a test's. */
  private static String nameOf(Path file) {
    return file.equals(EVERYTHING) ? file.toString() : ASSETS.relativize(file).toString();
  }

  private static BiFunction<InputStream, String, Object> reader(Path file) {
    if (file.equals(EVERYTHING)) {
      return Formats::readLevel;
    }
    String path = ASSETS.relativize(file).toString().replace('\\', '/');
    if (path.startsWith("levels/")) {
      return Formats::readLevel;
    }
    if (path.startsWith("data/ships/")) {
      return Formats::readShip;
    }
    if (path.startsWith("data/weapons/")) {
      return Formats::readWeapon;
    }
    if (path.startsWith("data/rules/")) {
      return Formats::readRules;
    }
    return Formats::readTuning;
  }

  private static void numbers(JsonNode node, String path, List<Found> out) {
    if (node.isObject()) {
      for (var field : node.properties()) {
        String inner = path.isEmpty() ? field.getKey() : path + "." + field.getKey();
        if (field.getValue().isNumber()) {
          out.add(new Found(node, field.getKey(), -1, inner));
        } else {
          numbers(field.getValue(), inner, out);
        }
      }
    } else if (node.isArray()) {
      for (int i = 0; i < node.size(); i++) {
        String inner = path + "[" + i + "]";
        if (node.get(i).isNumber()) {
          out.add(new Found(node, null, i, inner));
        } else {
          numbers(node.get(i), inner, out);
        }
      }
    }
  }

  /** Puts a number where one was found. */
  private static void put(Found found, double value) {
    if (found.key() != null) {
      ((ObjectNode) found.parent()).set(found.key(), DoubleNode.valueOf(value));
    } else {
      ((ArrayNode) found.parent()).set(found.index(), DoubleNode.valueOf(value));
    }
  }
}
