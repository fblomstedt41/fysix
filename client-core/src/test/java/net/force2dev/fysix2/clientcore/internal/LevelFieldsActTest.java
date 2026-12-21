package net.force2dev.fysix2.clientcore.internal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.lang.reflect.RecordComponent;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.force2dev.fysix2.clientcore.api.DrawList;
import net.force2dev.fysix2.editorcore.api.Edit;
import net.force2dev.fysix2.editorcore.api.LevelDocument;
import net.force2dev.fysix2.editorcore.api.ObjectId;
import net.force2dev.fysix2.editorcore.api.ObjectKind;
import net.force2dev.fysix2.editorcore.api.Schema;
import net.force2dev.fysix2.editorcore.api.SchemaField;
import net.force2dev.fysix2.format.api.AtmosphereDef;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.OrbitDef;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.format.api.SpawnDef;
import net.force2dev.fysix2.format.api.WaveDef;
import net.force2dev.fysix2.sim.api.MatchSetup;
import net.force2dev.fysix2.sim.api.Pilot;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.sim.api.Simulations;
import net.force2dev.fysix2.sim.api.TickInput;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * Every field a level file stores acts in the game (FX_R07.04): changed from the editor's default
 * on a small level, with the object under the first player's ship, each field changes the
 * simulation's state within a second, or the scene drawn round it, or the level's check, or is
 * named below with the test that shows it act elsewhere. A field without effect here and named
 * nowhere fails the test, as does one named that now acts here. A name ({@code id}) acts as what
 * others refer to and is left out.
 */
class LevelFieldsActTest {

  private static final Path ASSETS = Path.of(System.getProperty("fysix.assets"));

  private static byte[] asset(String path) {
    try {
      return Files.readAllBytes(ASSETS.resolve(path));
    } catch (IOException e) {
      return null;
    }
  }

  private static final GameData DATA = GameData.read(LevelFieldsActTest::asset);
  private static final Schema SCHEMA = Schema.of(DATA.editorDefaults);

  /** The mode each team mode's kind of object is played in. */
  private static final Map<ObjectKind, String> TEAM_MODES =
      Map.of(
          ObjectKind.FLAG, LevelDef.MODE_FLAG,
          ObjectKind.BALL, LevelDef.MODE_BALL,
          ObjectKind.CRYSTAL, LevelDef.MODE_COLLECT,
          ObjectKind.BASE, LevelDef.MODE_FLAG,
          ObjectKind.HOLD_ZONE, LevelDef.MODE_HOLD);

  /** What a level comes to in the game: its check, its state over a second, and its scene. */
  private static String played(LevelDef level, Point at) {
    SpawnDef start = level.spawns().get(0);
    float aim = (float) Math.atan2(at.y() - start.y(), at.x() - start.x());
    String mode = level.modes().isEmpty() ? MatchSetup.DUEL : level.modes().get(0);
    boolean team = LevelDef.TEAM_MODES.contains(mode);
    List<Pilot> pilots = new ArrayList<>();
    for (int i = 0; i < Math.max(2, Math.min(4, level.spawns().size())); i++) {
      pilots.add(new Pilot(DATA.fighter, team ? i % 2 : i, 3));
    }
    MatchSetup setup =
        new MatchSetup(
            level,
            DATA.tuning,
            team ? GameMatch.timed(DATA.rules.get(0), 120) : DATA.rules.get(0),
            DATA.weapons(),
            pilots,
            0L,
            mode,
            DATA.enemyShips);
    List<String> problems = Simulations.check(setup);
    if (!problems.isEmpty()) {
      return "refused: " + problems;
    }
    Simulation sim = Simulations.create(setup);
    StringBuilder sums = new StringBuilder();
    for (int t = 0; t < 360; t++) {
      List<PlayerInput> inputs = new ArrayList<>();
      for (int i = 0; i < sim.view().shipCount(); i++) {
        inputs.add(
            i == 0 ? new PlayerInput(0f, 1f, PlayerInput.BUTTON_FIRE, aim) : PlayerInput.NONE);
      }
      sim.step(new TickInput(sim.tick(), inputs, List.of()), e -> {});
      if (t % 10 == 9) {
        sums.append(sim.stateHash()).append(' ');
      }
    }
    DrawList scene =
        SceneBuilder.build(
            sim.view(),
            0,
            new CameraState(at.x(), at.y(), 0.5),
            new Particles(10, 1),
            DATA.fighter,
            1280,
            720);
    StringBuilder drawn = new StringBuilder();
    for (DrawList.Shape shape : scene.shapes()) {
      if (shape instanceof DrawList.Polyline line) {
        drawn.append("Polyline[").append(line.colour()).append(line.closed());
        for (int i = 0; i < line.size(); i++) {
          drawn.append(' ').append(line.x(i)).append(',').append(line.y(i));
        }
        drawn.append("] ");
      } else {
        drawn.append(shape).append(' ');
      }
    }
    return sums + " " + drawn;
  }

  @Test
  @Krav("FX_R07.04")
  void everyFieldALevelFileStoresActsInTheGame() {
    List<String> idle = new ArrayList<>();
    int walked = 0;
    for (ObjectKind kind : ObjectKind.values()) {
      LevelDocument base = LevelDocument.create(DATA.editorDefaults);
      SpawnDef first = base.level().spawns().get(0);
      // A flag stands in its team's base.
      Point at =
          kind == ObjectKind.FLAG
              ? new Point(first.x(), first.y() - 600)
              : new Point(first.x() + 300, first.y());
      String mode = TEAM_MODES.get(kind);
      if (mode != null) {
        // A team mode's object, in a level of its mode only, with a base for each team (none in
        // the mode Hold) and, in the mode Flag, a flag in each.
        base.apply(new Edit.SetLevelField("modes", List.of(mode)));
        if (!mode.equals(LevelDef.MODE_HOLD)) {
          base.apply(new Edit.Place(ObjectKind.BASE, first.x() + 4000, first.y() - 600));
          base.apply(new Edit.SetField(base.idOf(ObjectKind.BASE, 0), "team", 1));
        }
        if (kind != ObjectKind.BASE && !mode.equals(LevelDef.MODE_HOLD)) {
          base.apply(new Edit.Place(ObjectKind.BASE, first.x(), first.y() - 600));
        }
        if (mode.equals(LevelDef.MODE_FLAG)) {
          base.apply(new Edit.Place(ObjectKind.FLAG, first.x() + 4000, first.y() - 600));
          base.apply(new Edit.SetField(base.idOf(ObjectKind.FLAG, 0), "team", 1));
        }
      }
      base.apply(new Edit.Place(kind, at.x(), at.y()));
      if (kind == ObjectKind.BASE) {
        base.apply(new Edit.Place(ObjectKind.FLAG, at.x(), at.y()));
      }
      int index = (int) base.objects().stream().filter(o -> o.kind() == kind).count() - 1;
      if (kind == ObjectKind.WORMHOLE) {
        // A mouth needs its pair: a second one, far off, the two named each other's.
        base.apply(new Edit.Place(kind, at.x(), at.y() + 1200));
        ObjectId one = base.idOf(kind, 0);
        ObjectId two = base.idOf(kind, 1);
        String oneName =
            ((net.force2dev.fysix2.format.api.WormholeDef) base.object(one).def()).id();
        String twoName =
            ((net.force2dev.fysix2.format.api.WormholeDef) base.object(two).def()).id();
        base.apply(new Edit.SetField(one, "pair", twoName));
        base.apply(new Edit.SetField(two, "pair", oneName));
      }
      // Compared as saved and opened again, as every changed level is.
      String before = played(copy(base).level(), at);
      assertTrue(!before.startsWith("refused"), kind + " " + before);
      for (SchemaField field : SCHEMA.fields(kind.type())) {
        walked += walk(base, kind, index, field.path(), before, at, idle);
      }
    }
    walked += walkLevel(idle);
    assertTrue(walked > 150, walked + " fields walked");
    // A name changes nothing renamed alone: it is what other objects and a mission's events refer
    // to, and the check refuses two the same.
    idle.removeIf(field -> field.endsWith(".id"));
    List<String> unaccounted = new ArrayList<>(idle);
    unaccounted.removeAll(ACTS_ELSEWHERE.keySet());
    unaccounted.removeAll(NOT_IN_THE_GAME.keySet());
    assertEquals(List.of(), unaccounted, "fields without effect here, and named nowhere below");
    List<String> named = new ArrayList<>(ACTS_ELSEWHERE.keySet());
    named.addAll(NOT_IN_THE_GAME.keySet());
    named.removeAll(idle);
    assertEquals(List.of(), named, "named below but act here: take them off the lists");
  }

  /**
   * Fields that act where this small level does not reach in a second, each with the test that
   * shows it.
   */
  private static final Map<String, String> ACTS_ELSEWHERE =
      Map.ofEntries(
          Map.entry(
              "WallDef.material.friction",
              "a slide along the wall: ContactTest.frictionSlowsASlideAlongAWall..."),
          Map.entry("SpawnDef.x", "a start point beyond the players' count: StartPointTest"),
          Map.entry("SpawnDef.y", "a start point beyond the players' count: StartPointTest"),
          Map.entry(
              "SpawnDef.headingDegrees",
              "StartPointTest.aShipStartsAndComesBackFacingItsStartPointsDirection"),
          Map.entry("PadDef.team", "a ship landed on the pad: EquipmentTest, LevelWorldTest"),
          Map.entry("PadDef.services", "a ship landed on the pad: EquipmentTest, LevelWorldTest"),
          Map.entry("GateDef.number", "the mode Race: RaceTest"),
          Map.entry("GateDef.x", "the mode Race: RaceTest"),
          Map.entry("GateDef.y", "the mode Race: RaceTest"),
          Map.entry("GateDef.directionDegrees", "the mode Race: RaceTest"),
          Map.entry("GateDef.width", "the mode Race: RaceTest"),
          Map.entry(
              "TurretDef.fieldOfViewDegrees",
              "TurretTest.itFiresOnlyAtAShipWithinItsFieldOfViewAndTheBarrelNeverLeavesIt"),
          Map.entry("TurretDef.turnRate", "TurretTest.itsBarrelTurnsNoFasterThanItsRate"),
          Map.entry("PickupDef.fuel", "PickupTest.fuelEnergyAndRoundsAreGivenUp..."),
          Map.entry("PickupDef.weapon", "PickupTest.roundsOfAWeaponTheShipDoesNotCarry..."),
          Map.entry("PickupDef.rounds", "PickupTest.fuelEnergyAndRoundsAreGivenUp..."),
          Map.entry("EnemyDef.team", "ComputerShipTest"),
          Map.entry("EnemyDef.behaviour", "ComputerShipTest"),
          Map.entry("PathDef.points", "the path an enemy patrols: ComputerShipTest"),
          Map.entry("PathDef.loop", "the path an enemy patrols: ComputerShipTest"),
          Map.entry("DoorDef.y", "the door's slab: DoorTest.aClosedDoorIsAWall..."),
          Map.entry("DoorDef.speed", "DoorTest.anEventOpensAndClosesADoorAtItsSpeed"),
          Map.entry("BaseDef.radius", "a flag brought home: FlagRuleTest, TeamModesTest"),
          Map.entry("MotherShipDef.behaviour", "MotherShipTest, CrewedMotherShipTest"),
          Map.entry("DecorDef.layer", "drawn by GameScene: DecorTest"),
          Map.entry("DecorDef.parallax", "drawn by GameScene: DecorTest"),
          Map.entry("DecorDef.points", "drawn by GameScene: DecorTest"),
          Map.entry("DecorDef.closed", "drawn by GameScene: DecorTest"),
          Map.entry("DecorDef.colour", "drawn by GameScene: DecorTest"),
          Map.entry("DecorDef.strength", "drawn by GameScene: DecorTest"),
          Map.entry("LevelDef.name", "the level lists of the menus: GameData.levelNames"),
          Map.entry("LevelDef.description", "the setup of a match: GameFlow.levelDescription"),
          Map.entry("LevelDef.minView", "the camera: GameViewTest, WavesGameTest"),
          Map.entry("LevelDef.maxView", "the camera: GameViewTest, AutoZoomTest"),
          Map.entry("LevelDef.music", "MusicTest.theLevelChoosesTheMusicTheGamePlays"),
          Map.entry("LevelDef.dust", "DustTest.aMatchTakesHowThickTheDustLiesFromItsLevel"));

  /**
   * Fields stored, checked and edited, but read by nothing in the game: open against FX_R07.04's
   * "no field read but unused", left to the customer (stream I's report, release 1.0).
   */
  private static final Map<String, String> NOT_IN_THE_GAME =
      Map.of(
          "LevelDef.builder", "who made the level: shown in the editor only",
          "LevelDef.gravityRole",
              "gravity's role (FX_R01.08): checked and shown in the editor only");

  private static int walk(
      LevelDocument base,
      ObjectKind kind,
      int index,
      String path,
      String before,
      Point at,
      List<String> idle) {
    Class<? extends Record> type = kind.type();
    SchemaField field = SCHEMA.field(type, path);
    if (field.valueType().isRecord()) {
      LevelDocument start = base;
      String from = before;
      if (field.optional()) {
        Object set =
            field.valueType() == OrbitDef.class
                ? DATA.editorDefaults.orbit()
                : field.valueType() == AtmosphereDef.class
                    ? DATA.editorDefaults.atmosphere()
                    : DATA.editorDefaults.star();
        start = copy(base);
        start.apply(new Edit.SetField(start.idOf(kind, index), path, set));
        from = played(copy(start).level(), at);
      }
      int n = 0;
      for (SchemaField inner : SCHEMA.fields(field.valueType().asSubclass(Record.class))) {
        n += walk(start, kind, index, path + "." + inner.path(), from, at, idle);
      }
      return n;
    }
    LevelDocument changed = copy(base);
    ObjectId id = changed.idOf(kind, index);
    Object now = read(changed.object(id).def(), path);
    try {
      changed.apply(new Edit.SetField(id, path, other(changed, field, now)));
    } catch (IllegalArgumentException e) {
      idle.add(type.getSimpleName() + "." + path + " (not set: " + e.getMessage() + ")");
      return 1;
    }
    if (played(changed.level(), at).equals(before)) {
      idle.add(type.getSimpleName() + "." + path);
    }
    return 1;
  }

  /** The level's own fields, on a level with a planet beside the first start point. */
  private static int walkLevel(List<String> idle) {
    LevelDocument base = LevelDocument.create(DATA.editorDefaults);
    SpawnDef first = base.level().spawns().get(0);
    Point at = new Point(first.x() + 300, first.y());
    base.apply(new Edit.Place(ObjectKind.BODY, at.x(), at.y()));
    // Compared as saved and opened again, as every changed level is.
    String before = played(copy(base).level(), at);
    int n = 0;
    for (SchemaField field : SCHEMA.fields(LevelDef.class)) {
      if (!field.editable()) {
        continue;
      }
      n += walkLevel(base, field.path(), before, at, idle);
    }
    return n;
  }

  private static int walkLevel(
      LevelDocument base, String path, String before, Point at, List<String> idle) {
    SchemaField field = SCHEMA.field(LevelDef.class, path);
    if (field.valueType().isRecord()) {
      int n = 0;
      for (SchemaField inner : SCHEMA.fields(field.valueType().asSubclass(Record.class))) {
        n += walkLevel(base, path + "." + inner.path(), before, at, idle);
      }
      return n;
    }
    LevelDocument changed = copy(base);
    Object now = read(changed.level(), path);
    try {
      changed.apply(new Edit.SetLevelField(path, other(changed, field, now)));
    } catch (IllegalArgumentException e) {
      idle.add("LevelDef." + path + " (not set: " + e.getMessage() + ")");
      return 1;
    }
    if (played(changed.level(), at).equals(before)) {
      idle.add("LevelDef." + path);
    }
    return 1;
  }

  private static LevelDocument copy(LevelDocument document) {
    return LevelDocument.open(document.file("copy.json"), "copy.json", DATA.editorDefaults);
  }

  /** Another value the field can take. */
  private static Object other(LevelDocument document, SchemaField field, Object now) {
    Class<?> type = field.valueType();
    String name = field.path().substring(field.path().lastIndexOf('.') + 1);
    if (type == double.class) {
      double value = (double) now;
      return value == 0 ? 0.25 : value * 0.75;
    }
    if (type == int.class) {
      return (int) now + 1;
    }
    if (type == boolean.class) {
      return !(boolean) now;
    }
    if (type == String.class) {
      if (name.equals("around")) {
        return document.level().bodies().stream()
            .filter(b -> b.orbit() == null)
            .findFirst()
            .map(b -> (Object) b.id())
            .orElse(now + "-changed");
      }
      if (!field.choices().isEmpty()) {
        return field.choices().stream().filter(c -> !c.equals(now)).findFirst().orElseThrow();
      }
      return now + "-changed";
    }
    if (type == List.class && field.elementType() == String.class && field.choices().isEmpty()) {
      return List.of("second", "third");
    }
    if (type == List.class && field.elementType() == String.class) {
      List<String> first = List.of(field.choices().get(0));
      return first.equals(now) ? List.of(field.choices().get(1)) : first;
    }
    if (type == List.class && field.elementType() == WaveDef.class) {
      return List.of(new WaveDef(List.of("first"), 5));
    }
    if (type == List.class && field.elementType() == Point.class) {
      List<Point> moved = new ArrayList<>();
      for (Object p : (List<?>) now) {
        moved.add(new Point(((Point) p).x() + 10, ((Point) p).y() + 5));
      }
      return moved.isEmpty()
          ? List.of(new Point(-5, -5), new Point(5, -5), new Point(0, 8))
          : List.copyOf(moved);
    }
    throw new AssertionError("no other value for " + field);
  }

  private static Object read(Record record, String path) {
    Object at = record;
    for (String name : path.split("\\.", -1)) {
      if (at instanceof List<?> list) {
        at = list.get(Integer.parseInt(name));
        continue;
      }
      Object next = null;
      for (RecordComponent component : at.getClass().getRecordComponents()) {
        if (component.getName().equals(name)) {
          try {
            next = component.getAccessor().invoke(at);
          } catch (ReflectiveOperationException e) {
            throw new LinkageError(e.getMessage(), e);
          }
        }
      }
      at = next;
    }
    return at;
  }
}
