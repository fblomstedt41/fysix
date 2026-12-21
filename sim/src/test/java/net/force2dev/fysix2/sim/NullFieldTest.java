package net.force2dev.fysix2.sim;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.RecordComponent;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;
import net.force2dev.fysix2.format.api.Formats;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.RuleSet;
import net.force2dev.fysix2.format.api.ShipDef;
import net.force2dev.fysix2.format.api.TuningSet;
import net.force2dev.fysix2.format.api.WeaponDef;
import net.force2dev.fysix2.sim.api.MatchSetup;
import net.force2dev.fysix2.sim.api.Pilot;
import net.force2dev.fysix2.sim.api.Simulations;
import org.junit.jupiter.api.Test;

/**
 * A level or a match made in memory, as the editor and the tests make them, with a field given as
 * null: both checks name it and neither throws (architecture review W6, round 2, D3).
 */
class NullFieldTest {

  private static final Path ASSETS = Path.of("..", "assets");

  /** The fields that may be null by design, as the format reads them (`0065`, `0086`). */
  private static final List<String> NULL_BY_DESIGN =
      List.of("BodyDef.orbit", "BodyDef.star", "BodyDef.atmosphere", "OrbitDef.around");

  /** What the shipped data gives a match. */
  private record Data(
      TuningSet tuning, RuleSet rules, List<WeaponDef> weapons, List<ShipDef> ships) {

    ShipDef ship(String id) {
      return ships.stream().filter(s -> s.id().equals(id)).findFirst().orElseThrow();
    }
  }

  @Test
  void aLevelMadeInMemoryWithAFieldGivenAsNullIsNamedByBothChecksAndNeitherThrows()
      throws IOException {
    Data data = data();
    List<Path> levels = new ArrayList<>(list("levels"));
    levels.add(ASSETS.resolve("data/editor/defaults.json"));
    List<String> failures = new ArrayList<>();
    int checked = 0;
    for (Path file : levels) {
      LevelDef level = read(file, Formats::readLevel);
      List<List<Object>> paths = new ArrayList<>();
      walk(level, new ArrayList<>(), paths, new LinkedHashSet<>());
      for (List<Object> path : paths) {
        LevelDef changed;
        try {
          changed = (LevelDef) withNull(level, path, 0);
        } catch (IllegalArgumentException | NullPointerException e) {
          // The record itself takes no null there: a list, a wall's material, the pull.
          continue;
        }
        checked++;
        String where = file.getFileName() + " " + path;
        String field = last(level, path);
        // A field that may be null need not be named; every other must be, by each check.
        String name = NULL_BY_DESIGN.contains(field) ? "" : field.substring(field.indexOf('.') + 1);
        try {
          List<String> problems = Simulations.check(changed, data.tuning(), 2);
          if (!name.isEmpty() && problems.stream().noneMatch(p -> p.contains(name))) {
            failures.add(where + " check(level): not named in " + problems);
          }
        } catch (RuntimeException e) {
          failures.add(where + " check(level): " + e);
        }
        for (String mode : level.modes()) {
          try {
            List<String> problems = Simulations.check(match(changed, mode, data));
            if (!name.isEmpty() && problems.stream().noneMatch(p -> p.contains(name))) {
              failures.add(where + " check(" + mode + "): not named in " + problems);
            }
          } catch (RuntimeException e) {
            failures.add(where + " check(" + mode + "): " + e);
          }
        }
      }
    }
    assertTrue(failures.isEmpty(), failures.size() + "\n" + String.join("\n", failures));
    assertTrue(checked > 150, checked + " levels checked");
  }

  @Test
  void aMatchWhoseComputerShipClassHasNoNameNamesItAloneAndTheCheckDoesNotThrow()
      throws IOException {
    Data data = data();
    LevelDef level = read(ASSETS.resolve("levels/vagbrytaren.json"), Formats::readLevel);
    assertEquals(List.of(), Simulations.check(match(level, MatchSetup.WAVES, data)));
    for (String id : new String[] {null, "", "  "}) {
      List<ShipDef> ships = new ArrayList<>(data.ships());
      int nameless = ships.indexOf(data.ship("enemy-drone"));
      ships.set(nameless, named(ships.get(nameless), id));
      List<String> problems =
          Simulations.check(
              new MatchSetup(
                  level,
                  data.tuning(),
                  data.rules(),
                  data.weapons(),
                  pilots(data, MatchSetup.WAVES),
                  0L,
                  MatchSetup.WAVES,
                  ships));
      assertEquals(List.of("ships[" + nameless + "].id: must not be empty"), problems, "" + id);
    }
  }

  private static MatchSetup match(LevelDef level, String mode, Data data) {
    return new MatchSetup(
        level,
        data.tuning(),
        data.rules(),
        data.weapons(),
        pilots(data, mode),
        0L,
        mode,
        data.ships());
  }

  /** Two fighters: on one team in the Waves, on two otherwise. */
  private static List<Pilot> pilots(Data data, String mode) {
    boolean together = mode.equals(MatchSetup.WAVES);
    return List.of(
        new Pilot(data.ship("fighter"), 0, 3),
        new Pilot(data.ship("fighter"), together ? 0 : 1, 3));
  }

  private static Data data() throws IOException {
    List<WeaponDef> weapons = new ArrayList<>();
    for (Path file : list("data/weapons")) {
      weapons.add(read(file, Formats::readWeapon));
    }
    List<ShipDef> ships = new ArrayList<>();
    for (Path file : list("data/ships")) {
      ships.add(read(file, Formats::readShip));
    }
    return new Data(
        read(ASSETS.resolve("data/tuning.json"), Formats::readTuning),
        read(ASSETS.resolve("data/rules/modern.json"), Formats::readRules),
        weapons,
        ships);
  }

  private static List<Path> list(String folder) throws IOException {
    try (Stream<Path> files = Files.list(ASSETS.resolve(folder))) {
      return files.filter(p -> p.toString().endsWith(".json")).sorted().toList();
    }
  }

  private interface Reader<T> {
    T read(InputStream in, String source);
  }

  private static <T> T read(Path file, Reader<T> reader) throws IOException {
    try (InputStream in = Files.newInputStream(file)) {
      return reader.read(in, file.toString());
    }
  }

  /**
   * Lists every field that holds no number or truth value, one of each, reached through the entries
   * of the level's lists: {@code [zones, 0, gravity]}.
   */
  private static void walk(Object at, List<Object> path, List<List<Object>> out, Set<String> seen) {
    if (at instanceof Record record) {
      for (RecordComponent component : record.getClass().getRecordComponents()) {
        List<Object> here = new ArrayList<>(path);
        here.add(component.getName());
        if (!component.getType().isPrimitive() && seen.add(shape(here))) {
          out.add(here);
        }
        walk(value(record, component), here, out, seen);
      }
    } else if (at instanceof List<?> list) {
      for (int i = 0; i < list.size(); i++) {
        List<Object> here = new ArrayList<>(path);
        here.add(i);
        walk(list.get(i), here, out, seen);
      }
    }
  }

  private static String shape(List<Object> path) {
    return path.stream().map(s -> s instanceof Integer ? "[]" : "." + s).reduce("", String::concat);
  }

  /** The record and field a path ends in, as {@code ZoneDef.gravity}. */
  private static String last(Object root, List<Object> path) {
    Object at = root;
    for (int i = 0; i < path.size() - 1; i++) {
      at = step(at, path.get(i));
    }
    return at.getClass().getSimpleName() + "." + path.get(path.size() - 1);
  }

  private static Object step(Object at, Object step) {
    if (step instanceof Integer index) {
      return ((List<?>) at).get(index);
    }
    for (RecordComponent component : at.getClass().getRecordComponents()) {
      if (component.getName().equals(step)) {
        return value((Record) at, component);
      }
    }
    throw new IllegalStateException("no field " + step);
  }

  /** A copy with the value at the path made null. */
  private static Object withNull(Object at, List<Object> path, int i) {
    Object step = path.get(i);
    if (step instanceof Integer index) {
      List<Object> list = new ArrayList<>((List<?>) at);
      list.set(index, withNull(list.get(index), path, i + 1));
      return list;
    }
    RecordComponent[] parts = at.getClass().getRecordComponents();
    Class<?>[] types = new Class<?>[parts.length];
    Object[] values = new Object[parts.length];
    for (int k = 0; k < parts.length; k++) {
      types[k] = parts[k].getType();
      values[k] = value((Record) at, parts[k]);
      if (parts[k].getName().equals(step)) {
        values[k] = i == path.size() - 1 ? null : withNull(values[k], path, i + 1);
      }
    }
    try {
      Constructor<?> canonical = at.getClass().getDeclaredConstructor(types);
      return canonical.newInstance(values);
    } catch (InvocationTargetException e) {
      if (e.getCause() instanceof RuntimeException refused) {
        throw refused;
      }
      throw new IllegalStateException(e);
    } catch (ReflectiveOperationException e) {
      throw new IllegalStateException(e);
    }
  }

  private static ShipDef named(ShipDef ship, String id) {
    return (ShipDef) withValue(ship, "id", id);
  }

  private static Object withValue(Record record, String field, Object value) {
    RecordComponent[] parts = record.getClass().getRecordComponents();
    Class<?>[] types = new Class<?>[parts.length];
    Object[] values = new Object[parts.length];
    for (int k = 0; k < parts.length; k++) {
      types[k] = parts[k].getType();
      values[k] = parts[k].getName().equals(field) ? value : value(record, parts[k]);
    }
    try {
      return record.getClass().getDeclaredConstructor(types).newInstance(values);
    } catch (ReflectiveOperationException e) {
      throw new IllegalStateException(e);
    }
  }

  private static Object value(Record record, RecordComponent component) {
    try {
      return component.getAccessor().invoke(record);
    } catch (ReflectiveOperationException e) {
      throw new IllegalStateException(e);
    }
  }

  @Test
  void aTuningSetThatLacksAValueOrHoldsNullForItIsNamedByBothChecksAndNeitherThrows() {
    // A tuning set made in memory: the game's own is checked for every name when it is read
    // (architecture review W6, round 3, N7).
    LevelDef level = TestWorlds.level(4000, 4000).spawn(500, 500, 0).spawn(3500, 500, 0).build();
    for (boolean asNull : new boolean[] {false, true}) {
      java.util.Map<String, Double> values =
          new java.util.LinkedHashMap<>(TestWorlds.tuning().values());
      if (asNull) {
        values.put("ship.radius", null);
      } else {
        values.remove("ship.radius");
      }
      TuningSet gap = new TuningSet(TestWorlds.tuning().formatVersion(), values);
      List<String> expected = List.of("tuning: missing value 'ship.radius'");
      String how = asNull ? "held as null" : "left out";
      assertEquals(expected, Simulations.check(level, gap, 2), "the level's check, " + how);
      MatchSetup match =
          new MatchSetup(
              level,
              gap,
              TestWorlds.modern(),
              List.of(TestWorlds.cannon()),
              List.of(
                  new net.force2dev.fysix2.sim.api.Pilot(TestWorlds.fighter(), 0, 1),
                  new net.force2dev.fysix2.sim.api.Pilot(TestWorlds.fighter(), 1, 1)),
              0L,
              MatchSetup.DUEL,
              List.of());
      assertEquals(expected, Simulations.check(match), "the match's check, " + how);
    }
  }
}
