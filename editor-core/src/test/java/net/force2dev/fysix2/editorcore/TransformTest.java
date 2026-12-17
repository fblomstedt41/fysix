package net.force2dev.fysix2.editorcore;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.lang.reflect.ParameterizedType;
import java.lang.reflect.RecordComponent;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;
import net.force2dev.fysix2.editorcore.api.Edit;
import net.force2dev.fysix2.editorcore.api.EditorDefaults;
import net.force2dev.fysix2.editorcore.api.LevelDocument;
import net.force2dev.fysix2.editorcore.api.LevelObject;
import net.force2dev.fysix2.editorcore.api.ObjectId;
import net.force2dev.fysix2.editorcore.api.ObjectKind;
import net.force2dev.fysix2.format.api.BodyDef;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * How moving, turning and scaling treat every field of every kind of object (FX_R11.04). A field
 * the format gains fails the first test until it is decided here and in {@code Transforms}; a
 * place, direction or size it gains would otherwise be left behind by every move.
 */
class TransformTest {

  private static final EditorDefaults DEFAULTS = Shipped.defaults();
  private static final double EPS = 1e-9;

  /** What a transform does to a field. */
  private enum Role {
    /** A name or a number of order: kept. */
    KEPT,
    /** x of a place: moved, turned, scaled. */
    X,
    /** y of a place. */
    Y,
    /** x of a second place, such as a door's far end: moved, turned, scaled with its y. */
    FAR_X,
    /** y of a second place. */
    FAR_Y,
    /** A length: scaled. */
    SIZE,
    /** An angle in degrees: turned. */
    ANGLE,
    /** A vector with a size of its own, such as a velocity or a pull: turned, not scaled. */
    VECTOR,
    /** The x part of such a vector. */
    VECTOR_X,
    /** The y part of such a vector. */
    VECTOR_Y,
    /** Corners in the world: moved, turned, scaled. */
    CORNERS,
    /** An outline round the object's centre: turned and scaled. */
    OUTLINE,
    /** An orbit, which follows its body (tested in CommandsTest and MirrorTest). */
    ORBIT,
    /** What makes a body a star: its reach is scaled with the body (tested below). */
    STAR,
    /** A body's air: its height is scaled with the body, its drag kept (tested below). */
    AIR
  }

  private static final Map<String, Role> ROLES = new LinkedHashMap<>();

  static {
    role(Role.KEPT, "WallDef.id", "WallDef.material", "Material.bounce", "Material.friction");
    role(Role.KEPT, "Material.damage", "BodyDef.id", "BodyDef.surfaceGravity", "BodyDef.falloff");
    role(Role.KEPT, "Material.toughness");
    role(Role.KEPT, "BodyDef.slingBonus", "FreeBodyDef.id", "FreeBodyDef.mass", "FreeBodyDef.hull");
    role(Role.KEPT, "GravityPointDef.id", "GravityPointDef.strength", "PadDef.id", "PadDef.team");
    role(Role.KEPT, "PadDef.services", "ZoneDef.id", "ZoneDef.drag", "ZoneDef.damage");
    role(Role.KEPT, "ZoneDef.noFire", "GateDef.id", "GateDef.number", "OrbitDef.around");
    role(Role.KEPT, "OrbitDef.periodSeconds");
    role(Role.X, "BodyDef.x", "FreeBodyDef.x", "SpawnDef.x", "GravityPointDef.x", "PadDef.x");
    role(Role.X, "GateDef.x", "OrbitDef.centerX");
    role(Role.Y, "BodyDef.y", "FreeBodyDef.y", "SpawnDef.y", "GravityPointDef.y", "PadDef.y");
    role(Role.Y, "GateDef.y", "OrbitDef.centerY");
    role(Role.SIZE, "BodyDef.radius", "BodyDef.range", "FreeBodyDef.radius", "PadDef.width");
    role(Role.SIZE, "GravityPointDef.coreRadius", "GravityPointDef.range", "GateDef.width");
    role(Role.SIZE, "OrbitDef.radius");
    role(
        Role.ANGLE, "SpawnDef.headingDegrees", "GateDef.directionDegrees", "OrbitDef.phaseDegrees");
    role(Role.VECTOR, "ZoneDef.gravity", "ZoneDef.current");
    role(Role.VECTOR_X, "FreeBodyDef.velocityX");
    role(Role.VECTOR_Y, "FreeBodyDef.velocityY");
    role(Role.CORNERS, "WallDef.points", "ZoneDef.points");
    role(Role.OUTLINE, "FreeBodyDef.shape");
    role(Role.ORBIT, "BodyDef.orbit");
    role(Role.STAR, "BodyDef.star");
    role(Role.AIR, "BodyDef.atmosphere");
    role(Role.KEPT, "AtmosphereDef.drag");
    role(Role.SIZE, "AtmosphereDef.height");
    role(Role.KEPT, "StarDef.heat", "TurretDef.id", "TurretDef.team", "TurretDef.weapon");
    role(Role.KEPT, "TurretDef.fieldOfViewDegrees", "TurretDef.turnRate", "TurretDef.hull");
    role(Role.KEPT, "PickupDef.id", "PickupDef.fuel", "PickupDef.energy", "PickupDef.weapon");
    role(Role.KEPT, "PickupDef.rounds", "PickupDef.mass", "PickupDef.size", "ContainerDef.id");
    role(Role.KEPT, "ContainerDef.mass", "ContainerDef.hull", "ContainerDef.strength");
    role(Role.KEPT, "MineDef.id", "MineDef.anchored", "MineDef.team", "MineDef.strength");
    role(Role.X, "TurretDef.x", "PickupDef.x", "ContainerDef.x", "MineDef.x");
    role(Role.Y, "TurretDef.y", "PickupDef.y", "ContainerDef.y", "MineDef.y");
    role(Role.KEPT, "EnemyDef.id", "EnemyDef.ship", "EnemyDef.team", "EnemyDef.behaviour");
    role(Role.KEPT, "EnemyDef.path", "EnemyDef.zone", "EnemyDef.escort", "EnemyDef.group");
    role(Role.X, "EnemyDef.x");
    role(Role.Y, "EnemyDef.y");
    role(Role.ANGLE, "EnemyDef.headingDegrees");
    role(Role.KEPT, "MotherShipDef.id", "MotherShipDef.ship", "MotherShipDef.team");
    role(Role.KEPT, "MotherShipDef.behaviour", "MotherShipDef.path");
    role(Role.X, "MotherShipDef.x");
    role(Role.Y, "MotherShipDef.y");
    role(Role.ANGLE, "MotherShipDef.headingDegrees");
    role(Role.SIZE, "StarDef.reach", "ContainerDef.radius", "MineDef.trigger");
    role(Role.ANGLE, "TurretDef.directionDegrees");
    role(Role.KEPT, "PathDef.id", "PathDef.loop");
    role(Role.KEPT, "FreeBodyDef.anchored", "FreeBodyDef.resets");
    role(Role.KEPT, "ContainerDef.anchored", "ContainerDef.resets");
    role(Role.KEPT, "DoorDef.id", "DoorDef.width", "DoorDef.open", "DoorDef.speed");
    role(Role.X, "DoorDef.x");
    role(Role.Y, "DoorDef.y");
    role(Role.FAR_X, "DoorDef.toX");
    role(Role.FAR_Y, "DoorDef.toY");
    role(Role.KEPT, "CargoDef.id", "CargoDef.mass", "CargoDef.fragility");
    role(Role.X, "CargoDef.x");
    role(Role.Y, "CargoDef.y");
    role(Role.SIZE, "CargoDef.radius");
    role(Role.CORNERS, "PathDef.points");
    role(Role.KEPT, "DecorDef.id", "DecorDef.layer", "DecorDef.parallax", "DecorDef.closed");
    role(Role.KEPT, "DecorDef.colour", "DecorDef.strength");
    role(Role.CORNERS, "DecorDef.points");
    // W9b's wormholes (docs/adr/0115): a mouth's pair is kept, its radius scaled.
    role(Role.KEPT, "WormholeDef.id", "WormholeDef.pair");
    role(Role.X, "WormholeDef.x");
    role(Role.Y, "WormholeDef.y");
    role(Role.SIZE, "WormholeDef.radius");
    // W8's team modes (docs/adr/0081): a team, a mass and a body's name are kept.
    role(Role.KEPT, "SpawnDef.team");
    role(Role.KEPT, "FlagDef.id", "FlagDef.mass", "FlagDef.team");
    role(Role.KEPT, "BallDef.id", "BallDef.mass", "CrystalDef.id", "CrystalDef.mass");
    role(Role.KEPT, "BaseDef.id", "BaseDef.team", "HoldZoneDef.id", "HoldZoneDef.body");
    role(Role.X, "FlagDef.x", "BallDef.x", "CrystalDef.x", "BaseDef.x", "HoldZoneDef.x");
    role(Role.Y, "FlagDef.y", "BallDef.y", "CrystalDef.y", "BaseDef.y", "HoldZoneDef.y");
    role(
        Role.SIZE,
        "FlagDef.radius",
        "BallDef.radius",
        "CrystalDef.radius",
        "BaseDef.radius",
        "HoldZoneDef.inner",
        "HoldZoneDef.outer");
  }

  private static void role(Role role, String... fields) {
    for (String field : fields) {
      ROLES.put(field, role);
    }
  }

  @Test
  @Krav("FX_R11.04")
  void everyFieldOfEveryObjectHasADecidedRoleInMovesTurnsAndScales() {
    TreeSet<String> fields = new TreeSet<>();
    List<Class<?>> types = new ArrayList<>();
    for (ObjectKind kind : ObjectKind.values()) {
      types.add(kind.type());
    }
    for (int i = 0; i < types.size(); i++) {
      for (RecordComponent component : types.get(i).getRecordComponents()) {
        fields.add(types.get(i).getSimpleName() + "." + component.getName());
        Class<?> type = component.getType();
        if (type == List.class) {
          type =
              (Class<?>)
                  ((ParameterizedType) component.getGenericType()).getActualTypeArguments()[0];
        }
        if (type.isRecord() && type != Point.class && !types.contains(type)) {
          types.add(type);
        }
      }
    }
    assertEquals(fields, new TreeSet<>(ROLES.keySet()), "decide how each field is transformed");
  }

  @Test
  @Krav("FX_R11.04")
  void eachKindOfObjectIsScaledAndTurnedAsItsFieldsSay() {
    for (ObjectKind kind : ObjectKind.values()) {
      LevelDocument document = LevelDocument.create(DEFAULTS);
      document.apply(new Edit.Place(kind, 100, 200));
      ObjectId id = last(document, kind);
      give(document, id);
      Record before = document.object(id).def();

      document.apply(new Edit.Scale(List.of(id), 0, 0, 2));
      Record scaled = document.object(id).def();
      for (RecordComponent component : before.getClass().getRecordComponents()) {
        String field = before.getClass().getSimpleName() + "." + component.getName();
        Object was = read(before, component);
        Object now = read(scaled, component);
        switch (ROLES.get(field)) {
          case X, Y, FAR_X, FAR_Y, SIZE -> assertEquals(2 * (double) was, (double) now, EPS, field);
          case CORNERS, OUTLINE -> assertEquals(times(was, 2), now, field);
          default -> assertEquals(was, now, field);
        }
      }

      document.apply(new Edit.Rotate(List.of(id), 0, 0, StrictMath.PI / 2));
      Record turned = document.object(id).def();
      for (RecordComponent component : scaled.getClass().getRecordComponents()) {
        String field = scaled.getClass().getSimpleName() + "." + component.getName();
        Object was = read(scaled, component);
        Object now = read(turned, component);
        switch (ROLES.get(field)) {
          case X -> assertEquals(-(double) other(scaled, component, "y"), (double) now, EPS, field);
          case Y -> assertEquals((double) other(scaled, component, "x"), (double) now, EPS, field);
          case FAR_X ->
              assertEquals(-(double) other(scaled, component, "toY"), (double) now, EPS, field);
          case FAR_Y ->
              assertEquals((double) other(scaled, component, "toX"), (double) now, EPS, field);
          case ANGLE -> assertEquals((double) was + 90, (double) now, EPS, field);
          case VECTOR -> assertNear(quarter((Point) was), (Point) now, field);
          case VECTOR_X ->
              assertEquals(-(double) other(scaled, component, "velocityY"), (double) now, EPS);
          case VECTOR_Y ->
              assertEquals((double) other(scaled, component, "velocityX"), (double) now, EPS);
          case CORNERS, OUTLINE -> {
            List<?> corners = (List<?>) was;
            for (int i = 0; i < corners.size(); i++) {
              assertNear(quarter((Point) corners.get(i)), (Point) ((List<?>) now).get(i), field);
            }
          }
          default -> assertEquals(was, now, field);
        }
      }
    }
  }

  @Test
  @Krav({"FX_R11.04", "FX_R07.03.02"})
  void aStarsHeatReachesAsFarAgainWhenItsBodyIsScaledTwiceAndItsHeatStays() {
    LevelDocument document = LevelDocument.create(DEFAULTS);
    document.apply(new Edit.Place(ObjectKind.BODY, 100, 200));
    ObjectId id = last(document, ObjectKind.BODY);
    document.apply(new Edit.SetField(id, "star", DEFAULTS.star()));
    document.apply(new Edit.Scale(List.of(id), 0, 0, 2));
    BodyDef star = (BodyDef) document.object(id).def();
    assertEquals(DEFAULTS.star().heat(), star.star().heat());
    assertEquals(2 * DEFAULTS.star().reach(), star.star().reach(), EPS);
  }

  @Test
  @Krav({"FX_R11.04", "FX_R04.30"})
  void aBodysAirReachesAsHighAgainWhenItsBodyIsScaledTwiceAndItsDragStays() {
    LevelDocument document = LevelDocument.create(DEFAULTS);
    document.apply(new Edit.Place(ObjectKind.BODY, 100, 200));
    ObjectId id = last(document, ObjectKind.BODY);
    document.apply(new Edit.SetField(id, "atmosphere", DEFAULTS.atmosphere()));
    document.apply(new Edit.Scale(List.of(id), 0, 0, 2));
    BodyDef body = (BodyDef) document.object(id).def();
    assertEquals(DEFAULTS.atmosphere().drag(), body.atmosphere().drag());
    assertEquals(2 * DEFAULTS.atmosphere().height(), body.atmosphere().height(), EPS);
  }

  /** Gives the object's directions and vectors values that a turn would show. */
  private static void give(LevelDocument document, ObjectId id) {
    switch (id.kind()) {
      case SPAWN -> document.apply(new Edit.SetField(id, "headingDegrees", 30));
      case GATE, TURRET -> document.apply(new Edit.SetField(id, "directionDegrees", 30));
      case ZONE ->
          document.apply(
              List.of(
                  new Edit.SetField(id, "gravity", new Point(3, 4)),
                  new Edit.SetField(id, "current", new Point(1, 2))));
      case FREE_BODY ->
          document.apply(
              List.of(
                  new Edit.SetField(id, "velocityX", 5),
                  new Edit.SetField(id, "velocityY", 6),
                  new Edit.SetField(
                      id, "shape", List.of(new Point(-5, -5), new Point(5, -5), new Point(0, 8)))));
      default -> {}
    }
  }

  private static ObjectId last(LevelDocument document, ObjectKind kind) {
    List<LevelObject> objects = document.objects();
    for (int i = objects.size() - 1; ; i--) {
      if (objects.get(i).kind() == kind) {
        return objects.get(i).id();
      }
    }
  }

  private static Object times(Object corners, double factor) {
    List<Point> scaled = new ArrayList<>();
    for (Object p : (List<?>) corners) {
      scaled.add(new Point(((Point) p).x() * factor, ((Point) p).y() * factor));
    }
    return scaled;
  }

  private static Point quarter(Point p) {
    return new Point(-p.y(), p.x());
  }

  private static void assertNear(Point expected, Point actual, String field) {
    assertEquals(expected.x(), actual.x(), EPS, field);
    assertEquals(expected.y(), actual.y(), EPS, field);
  }

  /** Another field of the same record, by name. */
  private static Object other(Record record, RecordComponent beside, String name) {
    for (RecordComponent component : beside.getDeclaringRecord().getRecordComponents()) {
      if (component.getName().equals(name)) {
        return read(record, component);
      }
    }
    throw new AssertionError(name);
  }

  private static Object read(Record record, RecordComponent component) {
    try {
      return component.getAccessor().invoke(record);
    } catch (ReflectiveOperationException e) {
      throw new LinkageError(e.getMessage(), e);
    }
  }
}
