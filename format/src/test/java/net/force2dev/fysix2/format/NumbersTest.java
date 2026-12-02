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
    int tried = 0;
    for (Path file : files()) {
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
        String text = JSON.writeValueAsString(copy).replace(String.valueOf(MARK), TOO_LARGE);
        String name = ASSETS.relativize(file).toString();
        try {
          Object read =
              reader.apply(new ByteArrayInputStream(text.getBytes(StandardCharsets.UTF_8)), name);
          failures.add(name + " " + number.path() + ": " + TOO_LARGE + " was read as " + read);
        } catch (FormatException e) {
          if (!e.getMessage().contains(number.path() + ":")) {
            failures.add(name + " " + number.path() + ": not named in '" + e.getMessage() + "'");
          }
        }
      }
    }
    assertTrue(failures.isEmpty(), String.join("\n", failures));
    assertTrue(tried > 100, tried + " fields tried");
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
    assertEquals("minne: walls[0].points[1].y: must be a number, not NaN", e.getMessage());
  }

  private static List<Path> files() throws IOException {
    List<Path> files = new ArrayList<>();
    for (String folder : List.of("levels", "data/ships", "data/weapons", "data/rules")) {
      try (Stream<Path> listed = Files.list(ASSETS.resolve(folder))) {
        listed.filter(p -> p.toString().endsWith(".json")).sorted().forEach(files::add);
      }
    }
    files.add(ASSETS.resolve("data/tuning.json"));
    return files;
  }

  private static BiFunction<InputStream, String, Object> reader(Path file) {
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
