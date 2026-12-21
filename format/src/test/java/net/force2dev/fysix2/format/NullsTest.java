package net.force2dev.fysix2.format;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.RecordComponent;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.BiFunction;
import java.util.stream.Stream;
import net.force2dev.fysix2.format.api.BotsDef;
import net.force2dev.fysix2.format.api.CampaignDef;
import net.force2dev.fysix2.format.api.FormatException;
import net.force2dev.fysix2.format.api.Formats;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.MissionDef;
import net.force2dev.fysix2.format.api.MusicDef;
import net.force2dev.fysix2.format.api.PersonalitiesDef;
import net.force2dev.fysix2.format.api.ProfilesDef;
import net.force2dev.fysix2.format.api.ProgressDef;
import net.force2dev.fysix2.format.api.RankingDef;
import net.force2dev.fysix2.format.api.RecordsDef;
import net.force2dev.fysix2.format.api.RuleSet;
import net.force2dev.fysix2.format.api.SettingsDef;
import net.force2dev.fysix2.format.api.ShipDef;
import net.force2dev.fysix2.format.api.SoundDef;
import net.force2dev.fysix2.format.api.StandingsDef;
import net.force2dev.fysix2.format.api.TextsDef;
import net.force2dev.fysix2.format.api.TournamentDef;
import net.force2dev.fysix2.format.api.TuningSet;
import net.force2dev.fysix2.format.api.WeaponDef;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * A value given as null in a file is read only where the format says a field may be null; anywhere
 * else the file is refused, naming the field, and never with another error (architecture review W6,
 * round 2, D3).
 */
class NullsTest {

  private static final Path ASSETS = Path.of("..", "assets");

  private static final Path SAMPLES = Path.of("src", "test", "resources");

  private static final ObjectMapper JSON = new ObjectMapper();

  /**
   * The fields that may be null, each by a decision and its Javadoc: a body that stands still, a
   * planet or moon that is no star, an orbit round a fixed point, and a weapon that fires shots;
   * since W8 a weapon that fires one shot, that flies where it is fired, and that is no beam
   * (0080), and since W8 a ship of one piece, which is no mother ship (0084), and a body without
   * air (0086); since W9b a class without side thrusters (0112). A field added here needs a
   * decision note.
   */
  private static final List<String> NULL_BY_DESIGN =
      List.of(
          "BodyDef.orbit",
          "BodyDef.star",
          "BodyDef.atmosphere",
          "OrbitDef.around",
          "WeaponDef.mine",
          "WeaponDef.spread",
          "WeaponDef.homing",
          "WeaponDef.beam",
          "ShipDef.mother",
          "ShipDef.sideThrusters",
          "RuleSet.onlyWeapon");

  /** A file of a format: its reader, and the record it reads into. */
  private record Kind(BiFunction<InputStream, String, Object> reader, Class<?> type) {}

  @Test
  @Krav("FX_R19.05")
  void everyFieldOfEveryShippedAndSampleFileGivenAsNullIsRefusedNamingItUnlessNullByDesign()
      throws IOException {
    List<String> failures = new ArrayList<>();
    List<String> readAsNull = new ArrayList<>();
    int tried = 0;
    List<Path> files = files();
    for (Path file : files) {
      String name = file.toString().replace('\\', '/');
      Kind kind = kind(name);
      if (kind == null) {
        failures.add(name + ": the walk has no reader for this file");
        continue;
      }
      byte[] bytes = Files.readAllBytes(file);
      Object asIs = kind.reader().apply(new ByteArrayInputStream(bytes), name);
      List<List<Object>> paths = new ArrayList<>();
      walk(JSON.readTree(bytes), new ArrayList<>(), paths, new LinkedHashSet<>());
      for (List<Object> steps : paths) {
        tried++;
        String path = path(steps);
        JsonNode copy = JSON.readTree(bytes);
        setNull(copy, steps);
        byte[] text = JSON.writeValueAsString(copy).getBytes(StandardCharsets.UTF_8);
        try {
          Object read = kind.reader().apply(new ByteArrayInputStream(text), name);
          String field = field(kind.type(), steps);
          if (field != null && NULL_BY_DESIGN.contains(field)) {
            readAsNull.add(field);
          } else if (!read.equals(asIs)) {
            // A field a migration drops may hold anything, null too; any other null that is read
            // changes what the file means.
            failures.add(
                name + " " + path + ": null was read" + (field == null ? "" : " (" + field + ")"));
          }
        } catch (FormatException e) {
          if (!e.getMessage().startsWith(name + ": ") || !e.getMessage().contains(path + ":")) {
            failures.add(name + " " + path + ": not named in '" + e.getMessage() + "'");
          }
        } catch (RuntimeException e) {
          failures.add(name + " " + path + ": " + e);
        }
      }
    }
    assertTrue(
        failures.isEmpty(), failures.size() + " of " + tried + "\n" + String.join("\n", failures));
    assertEquals(
        NULL_BY_DESIGN,
        NULL_BY_DESIGN.stream().filter(readAsNull::contains).toList(),
        "each field that may be null is read as null in some file");
    assertTrue(files.size() > 60, files.size() + " files");
    assertTrue(tried > 3000, tried + " cases");
  }

  /** Every file the game ships and every sample of an older or current version. */
  private static List<Path> files() throws IOException {
    List<Path> files = new ArrayList<>();
    for (Path root : List.of(ASSETS, SAMPLES)) {
      try (Stream<Path> found = Files.walk(root)) {
        found.filter(p -> p.toString().endsWith(".json")).sorted().forEach(files::add);
      }
    }
    return files;
  }

  /** The reader of a file, by where it lies; null for a file the walk does not know. */
  private static Kind kind(String name) {
    String path = name.replaceFirst("^\\.\\./assets/", "").replaceFirst("^src/test/resources/", "");
    if (path.startsWith("levels/")
        || path.equals("data/editor/defaults.json")
        || path.equals("missions/level.json")
        || path.equals("stress/level.json")) {
      return new Kind(Formats::readLevel, LevelDef.class);
    }
    if (path.startsWith("missions/") || path.equals("data/editor/mission.json")) {
      return new Kind(Formats::readMission, MissionDef.class);
    }
    if (path.startsWith("campaigns/")) {
      return new Kind(Formats::readCampaign, CampaignDef.class);
    }
    if (path.startsWith("progress/")) {
      return new Kind(Formats::readProgress, ProgressDef.class);
    }
    if (path.matches("data/(v\\d+/)?ships/.*") || path.equals("stress/sprayer.json")) {
      return new Kind(Formats::readShip, ShipDef.class);
    }
    if (path.matches("data/(v\\d+/)?weapons/.*") || path.equals("stress/spray.json")) {
      return new Kind(Formats::readWeapon, WeaponDef.class);
    }
    if (path.matches("data/(v\\d+/)?rules/.*")) {
      return new Kind(Formats::readRules, RuleSet.class);
    }
    if (path.matches("data/(v\\d+/)?tuning\\.json")) {
      return new Kind(Formats::readTuning, TuningSet.class);
    }
    if (path.matches("data/(v\\d+/)?settings\\.json")) {
      return new Kind(Formats::readSettings, SettingsDef.class);
    }
    if (path.matches("data/(v\\d+/)?bots\\.json")) {
      return new Kind(Formats::readBots, BotsDef.class);
    }
    if (path.startsWith("text/")) {
      return new Kind(Formats::readTexts, TextsDef.class);
    }
    if (path.startsWith("sounds/")) {
      return new Kind(Formats::readSound, SoundDef.class);
    }
    if (path.startsWith("music/")) {
      return new Kind(Formats::readMusic, MusicDef.class);
    }
    if (path.matches("data/(v\\d+/)?audio\\.json")) {
      return new Kind(Formats::readAudio, TuningSet.class);
    }
    if (path.startsWith("records/")) {
      return new Kind(Formats::readRecords, RecordsDef.class);
    }
    if (path.startsWith("profiles/")) {
      return new Kind(Formats::readProfiles, ProfilesDef.class);
    }
    if (path.startsWith("ranking/")) {
      return new Kind(Formats::readRanking, RankingDef.class);
    }
    if (path.startsWith("tournament/")) {
      return new Kind(Formats::readTournament, TournamentDef.class);
    }
    if (path.startsWith("blocks/")) {
      return new Kind(Formats::readBlock, net.force2dev.fysix2.format.api.BlockDef.class);
    }
    if (path.equals("data/looks.json")) {
      return new Kind(Formats::readLooks, net.force2dev.fysix2.format.api.LooksDef.class);
    }
    if (path.equals("data/standings.json")) {
      return new Kind(Formats::readStandings, StandingsDef.class);
    }
    if (path.matches("data/(v\\d+/)?personalities\\.json")) {
      return new Kind(Formats::readPersonalities, PersonalitiesDef.class);
    }
    return null;
  }

  /**
   * Lists the places to set to null: every field, one of each, and the first entry of every list. A
   * field of the second wall stands for the same field of the first; a field found only in a later
   * entry, such as the orbit of a list's second body, is taken there.
   */
  private static void walk(
      JsonNode node, List<Object> steps, List<List<Object>> out, Set<String> shapes) {
    if (node.isObject()) {
      for (var field : node.properties()) {
        List<Object> here = new ArrayList<>(steps);
        here.add(field.getKey());
        if (shapes.add(shape(here))
            && !(steps.isEmpty() && field.getKey().equals("formatVersion"))) {
          out.add(here);
        }
        walk(field.getValue(), here, out, shapes);
      }
    } else if (node.isArray()) {
      for (int i = 0; i < node.size(); i++) {
        List<Object> here = new ArrayList<>(steps);
        here.add(i);
        if (shapes.add(shape(here))) {
          out.add(here);
        }
        walk(node.get(i), here, out, shapes);
      }
    }
  }

  private static String shape(List<Object> steps) {
    return path(steps).replaceAll("\\[\\d+\\]", "[]");
  }

  /** A path as the readers name it: {@code bodies[0].orbit.around}. */
  private static String path(List<Object> steps) {
    StringBuilder out = new StringBuilder();
    for (Object step : steps) {
      if (step instanceof Integer index) {
        out.append('[').append(index).append(']');
      } else {
        if (out.length() > 0) {
          out.append('.');
        }
        out.append(step);
      }
    }
    return out.toString();
  }

  private static void setNull(JsonNode root, List<Object> steps) {
    JsonNode at = root;
    for (Object step : steps.subList(0, steps.size() - 1)) {
      at = step instanceof Integer index ? at.get(index) : at.get((String) step);
    }
    Object last = steps.get(steps.size() - 1);
    if (last instanceof Integer index) {
      ((ArrayNode) at).set(index, JSON.nullNode());
    } else {
      ((ObjectNode) at).putNull((String) last);
    }
  }

  /**
   * The field of the current version a path ends in, as {@code BodyDef.orbit}; null when it ends in
   * an entry of a list or a map, or in a field the current version does not have.
   */
  private static String field(Class<?> root, List<Object> steps) {
    Type at = root;
    String field = null;
    for (Object step : steps) {
      Class<?> raw = raw(at);
      field = null;
      if (step instanceof Integer && List.class.isAssignableFrom(raw)) {
        at = argument(at, 0);
      } else if (step instanceof String && Map.class.isAssignableFrom(raw)) {
        at = argument(at, 1);
      } else if (step instanceof String name && raw.isRecord()) {
        RecordComponent found = null;
        for (RecordComponent component : raw.getRecordComponents()) {
          if (component.getName().equals(name)) {
            found = component;
          }
        }
        if (found == null) {
          return null;
        }
        field = raw.getSimpleName() + "." + name;
        at = found.getGenericType();
      } else {
        return null;
      }
    }
    return field;
  }

  private static Class<?> raw(Type type) {
    if (type instanceof Class<?> plain) {
      return plain;
    }
    return type instanceof ParameterizedType p && p.getRawType() instanceof Class<?> plain
        ? plain
        : Object.class;
  }

  private static Type argument(Type type, int i) {
    return type instanceof ParameterizedType p ? p.getActualTypeArguments()[i] : Object.class;
  }
}
