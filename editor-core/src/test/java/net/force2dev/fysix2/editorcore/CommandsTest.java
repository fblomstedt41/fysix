package net.force2dev.fysix2.editorcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.editorcore.api.Edit;
import net.force2dev.fysix2.editorcore.api.EditorDefaults;
import net.force2dev.fysix2.editorcore.api.LevelDocument;
import net.force2dev.fysix2.editorcore.api.LevelObject;
import net.force2dev.fysix2.editorcore.api.ObjectId;
import net.force2dev.fysix2.editorcore.api.ObjectKind;
import net.force2dev.fysix2.editorcore.api.Snapping;
import net.force2dev.fysix2.format.api.BodyDef;
import net.force2dev.fysix2.format.api.FreeBodyDef;
import net.force2dev.fysix2.format.api.GateDef;
import net.force2dev.fysix2.format.api.GravityPointDef;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.OrbitDef;
import net.force2dev.fysix2.format.api.PadDef;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.format.api.SpawnDef;
import net.force2dev.fysix2.format.api.WallDef;
import net.force2dev.fysix2.format.api.ZoneDef;
import net.force2dev.fysix2.sim.api.Simulations;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

class CommandsTest {

  private static final EditorDefaults DEFAULTS = Shipped.defaults();
  private static final double EPS = 1e-9;

  private static ObjectId last(LevelDocument document, ObjectKind kind) {
    List<LevelObject> objects = document.objects();
    for (int i = objects.size() - 1; i >= 0; i--) {
      if (objects.get(i).kind() == kind) {
        return objects.get(i).id();
      }
    }
    throw new AssertionError("no " + kind);
  }

  private static ObjectId place(LevelDocument document, ObjectKind kind, double x, double y) {
    document.apply(new Edit.Place(kind, x, y));
    return last(document, kind);
  }

  private static void assertNear(Point expected, Point actual) {
    assertEquals(expected.x(), actual.x(), EPS, actual.toString());
    assertEquals(expected.y(), actual.y(), EPS, actual.toString());
  }

  @Test
  @Krav("FX_R11.03")
  void aWallIsDrawnAsAPolygonWhoseCornersCanBeAddedMovedAndRemoved() {
    LevelDocument document = LevelDocument.create(DEFAULTS);
    document.apply(
        new Edit.AddPolygon(
            ObjectKind.WALL,
            List.of(new Point(0, 0), new Point(100, 0), new Point(100, 100), new Point(0, 100))));
    ObjectId wall = last(document, ObjectKind.WALL);
    document.apply(new Edit.AddPoint(wall, 2, new Point(150, 50)));
    document.apply(new Edit.MovePoint(wall, 0, new Point(-10, -10)));
    document.apply(new Edit.RemovePoint(wall, 4));
    WallDef def = (WallDef) document.object(wall).def();
    assertEquals(
        List.of(new Point(-10, -10), new Point(100, 0), new Point(150, 50), new Point(100, 100)),
        def.points());
    assertEquals("wall-1", def.id(), "named after the defaults' wall");
    assertThrows(
        IllegalArgumentException.class,
        () -> document.apply(new Edit.MovePoint(wall, 4, new Point(0, 0))),
        "there is no fifth corner");
    assertThrows(
        IllegalArgumentException.class,
        () ->
            document.apply(
                new Edit.AddPoint(place(document, ObjectKind.BODY, 0, 0), 0, new Point(0, 0))),
        "a body has no corners");
  }

  @Test
  @Krav("FX_R11.03")
  void cornersAreFastenedToTheGridAndLinesToWholeStepsOfAngle() {
    assertEquals(new Point(100, -50), Snapping.toGrid(new Point(112, -61), 50));
    Point turned = Snapping.toAngle(new Point(0, 0), new Point(100, 10), StrictMath.toRadians(15));
    assertNear(new Point(StrictMath.hypot(100, 10), 0), turned);
    Point diagonal =
        Snapping.toAngle(new Point(10, 10), new Point(60, 70), StrictMath.toRadians(45));
    assertEquals(diagonal.x() - 10, diagonal.y() - 10, EPS, "on the 45° line");
    assertThrows(IllegalArgumentException.class, () -> Snapping.toGrid(new Point(0, 0), 0));
  }

  @Test
  @Krav("FX_R11.03")
  void aWallsMaterialCanBeChosen() {
    LevelDocument document = LevelDocument.create(DEFAULTS);
    ObjectId wall = place(document, ObjectKind.WALL, 1000, 1000);
    document.apply(new Edit.SetField(wall, "material", new WallDef.Material(0.2, 3, 0)));
    document.apply(new Edit.SetField(wall, "material.damage", 2.5));
    assertEquals(
        new WallDef.Material(0.2, 3, 2.5), ((WallDef) document.object(wall).def()).material());
  }

  @Test
  @Krav("FX_R11.04")
  void everyKindOfObjectCanBePlacedAndGetsANameOfItsOwn() {
    LevelDocument document = LevelDocument.create(DEFAULTS);
    for (ObjectKind kind : ObjectKind.values()) {
      ObjectId first = place(document, kind, 1200, 800);
      ObjectId second = place(document, kind, 1300, 900);
      assertEquals(kind, first.kind());
      assertNotEquals(first, second);
      Record def = document.object(second).def();
      assertTrue(kind.type().isInstance(def), kind.toString());
    }
    LevelDef level = document.level();
    assertEquals(
        List.of("planet-1", "planet-2"), level.bodies().stream().map(BodyDef::id).toList());
    assertEquals(6, level.spawns().size(), "four of the new level's and two placed");
    assertEquals(new SpawnDef(1300, 900, 0), level.spawns().get(5));
    assertEquals(1300, level.gates().get(1).x());
    assertEquals(List.of(1, 2), level.gates().stream().map(GateDef::number).toList());
    assertEquals(900, level.pads().get(1).y());
    // A polygon is placed with the middle of its box at the point.
    ZoneDef zone = level.zones().get(0);
    double middleX = (zone.points().get(0).x() + zone.points().get(2).x()) / 2;
    assertEquals(1200, middleX, EPS);
  }

  @Test
  @Krav("FX_R11.04")
  void severalObjectsOfEveryKindAreMovedTurnedAndScaledTogether() {
    LevelDocument document = LevelDocument.create(DEFAULTS);
    List<ObjectId> all = new ArrayList<>();
    for (ObjectKind kind : ObjectKind.values()) {
      all.add(place(document, kind, 1000, 1000));
    }
    document.apply(new Edit.Move(all, 500, -200));
    LevelDef moved = document.level();
    assertEquals(
        new Point(1500, 800), new Point(moved.bodies().get(0).x(), moved.bodies().get(0).y()));
    assertEquals(1500, moved.spawns().get(4).x());
    assertEquals(800, moved.gravityPoints().get(0).y());

    document.apply(new Edit.Rotate(all, 1500, 800, StrictMath.PI / 2));
    LevelDef turned = document.level();
    assertEquals(90, turned.spawns().get(4).headingDegrees(), EPS, "the heading turns along");
    assertEquals(90, turned.gates().get(0).directionDegrees(), EPS);
    assertNear(new Point(1500, 800), new Point(turned.pads().get(0).x(), turned.pads().get(0).y()));
    // A wall's corner 100 e to the right of the turning point ends up 100 e above it.
    WallDef wall = turned.walls().get(0);
    WallDef before = moved.walls().get(0);
    Point corner = before.points().get(1);
    Point expected = new Point(1500 - (corner.y() - 800), 800 + (corner.x() - 1500));
    assertNear(expected, wall.points().get(1));

    double radius = turned.bodies().get(0).radius();
    double range = turned.bodies().get(0).range();
    document.apply(new Edit.Scale(all, 1500, 800, 2));
    LevelDef scaled = document.level();
    assertEquals(2 * radius, scaled.bodies().get(0).radius(), EPS);
    assertEquals(2 * range, scaled.bodies().get(0).range(), EPS);
    assertEquals(
        turned.bodies().get(0).surfaceGravity(),
        scaled.bodies().get(0).surfaceGravity(),
        "a strength is kept");
    assertEquals(turned.freeBodies().get(0).mass(), scaled.freeBodies().get(0).mass());
    assertEquals(2 * turned.gates().get(0).width(), scaled.gates().get(0).width(), EPS);
    assertEquals(2 * turned.pads().get(0).width(), scaled.pads().get(0).width(), EPS);
    assertEquals(
        2 * turned.gravityPoints().get(0).range(), scaled.gravityPoints().get(0).range(), EPS);
    assertThrows(
        IllegalArgumentException.class, () -> document.apply(new Edit.Scale(all, 0, 0, 0)));
  }

  @Test
  @Krav("FX_R11.04")
  void aTurnedLooseObjectAndZoneTurnTheirVelocityAndFlowAlong() {
    LevelDocument document = LevelDocument.create(DEFAULTS);
    ObjectId stone = place(document, ObjectKind.FREE_BODY, 1000, 1000);
    ObjectId zone = place(document, ObjectKind.ZONE, 2000, 1000);
    document.apply(new Edit.SetField(stone, "velocityX", 30));
    document.apply(new Edit.SetField(zone, "current", new Point(0, 40)));
    document.apply(new Edit.SetField(zone, "gravity", new Point(10, 0)));
    document.apply(new Edit.Rotate(List.of(stone, zone), 0, 0, StrictMath.PI / 2));
    FreeBodyDef free = (FreeBodyDef) document.object(stone).def();
    assertEquals(0, free.velocityX(), EPS);
    assertEquals(30, free.velocityY(), EPS);
    ZoneDef turned = (ZoneDef) document.object(zone).def();
    assertNear(new Point(-40, 0), turned.current());
    assertNear(new Point(0, 10), turned.gravity());
  }

  @Test
  @Krav("FX_R11.04")
  void aBodyInOrbitMovesItsOrbitAndAMoonFollowsItsBody() {
    LevelDocument document = LevelDocument.create(DEFAULTS);
    ObjectId sun = place(document, ObjectKind.BODY, 3000, 2000);
    ObjectId planet = place(document, ObjectKind.BODY, 0, 0);
    ObjectId moon = place(document, ObjectKind.BODY, 0, 0);
    document.apply(new Edit.SetField(planet, "orbit", new OrbitDef(null, 3000, 2000, 1000, 60, 0)));
    document.apply(new Edit.SetField(moon, "orbit", new OrbitDef("planet-2", 0, 0, 300, 20, 90)));

    // Moving the planet alone moves its orbit's centre; the moon still circles the planet.
    document.apply(new Edit.Move(List.of(planet), 100, 50));
    OrbitDef planetOrbit = ((BodyDef) document.object(planet).def()).orbit();
    assertEquals(new OrbitDef(null, 3100, 2050, 1000, 60, 0), planetOrbit);
    assertEquals(
        new OrbitDef("planet-2", 0, 0, 300, 20, 90),
        ((BodyDef) document.object(moon).def()).orbit());

    // Moving the moon alone keeps it circling the planet, from where it was put: it was 300 above
    // the planet's place at time zero (4100, 2050), and is now 400 to the right of it.
    document.apply(new Edit.Move(List.of(moon), 400, -300));
    OrbitDef moonOrbit = ((BodyDef) document.object(moon).def()).orbit();
    assertEquals("planet-2", moonOrbit.around());
    assertEquals(400, moonOrbit.radius(), EPS);
    assertEquals(0, moonOrbit.phaseDegrees(), EPS);

    // Renaming the planet renames it in the moon's orbit.
    document.apply(new Edit.SetField(planet, "id", "jorden"));
    assertEquals("jorden", ((BodyDef) document.object(moon).def()).orbit().around());
    assertThrows(
        IllegalArgumentException.class,
        () -> document.apply(new Edit.SetField(sun, "id", "jorden")),
        "a name is used once");

    // Copied together, the moon's copy circles the planet's copy.
    document.apply(new Edit.Copy(List.of(planet, moon), 0, -1000));
    LevelDef level = document.level();
    BodyDef planetCopy = level.bodies().get(3);
    BodyDef moonCopy = level.bodies().get(4);
    assertEquals("jorden-1", planetCopy.id());
    assertEquals("jorden-1", moonCopy.orbit().around());
    assertEquals(1050, planetCopy.orbit().centerY(), EPS);
    assertEquals(400, moonCopy.orbit().radius(), EPS);
  }

  @Test
  @Krav("FX_R11.04")
  void severalObjectsAreCopiedAndDeletedAtOnce() {
    LevelDocument document = LevelDocument.create(DEFAULTS);
    ObjectId a = place(document, ObjectKind.GRAVITY_POINT, 1000, 1000);
    ObjectId b = place(document, ObjectKind.PAD, 1500, 1000);
    ObjectId s = document.idOf(ObjectKind.SPAWN, 0);
    document.apply(new Edit.Copy(List.of(a, b, s), 0, 500));
    LevelDef level = document.level();
    assertEquals(2, level.gravityPoints().size());
    assertEquals(new Point(1000, 1500), point(level.gravityPoints().get(1)));
    assertEquals("point-2", level.gravityPoints().get(1).id());
    assertEquals(2, level.pads().size());
    assertEquals(5, level.spawns().size());
    assertEquals(
        level.spawns().get(0).y() + 500, level.spawns().get(4).y(), EPS, "the copy is moved");

    document.apply(new Edit.Delete(List.of(a, b, s)));
    LevelDef after = document.level();
    assertEquals(List.of("point-2"), after.gravityPoints().stream().map(g -> g.id()).toList());
    assertEquals(1, after.pads().size());
    assertEquals(4, after.spawns().size());
    assertThrows(IllegalArgumentException.class, () -> document.object(a));
  }

  private static Point point(GravityPointDef p) {
    return new Point(p.x(), p.y());
  }

  @Test
  @Krav("FX_R11.05")
  void anEditThatCannotBeCarriedOutChangesNothing() {
    LevelDocument document = LevelDocument.create(DEFAULTS);
    ObjectId gate = place(document, ObjectKind.GATE, 1000, 1000);
    LevelDef before = document.level();
    assertThrows(
        IllegalArgumentException.class,
        () ->
            document.apply(
                List.of(
                    new Edit.Move(List.of(gate), 10, 10), new Edit.SetField(gate, "number", 1.5))));
    assertThrows(
        IllegalArgumentException.class,
        () -> document.apply(new Edit.SetField(gate, "colour", "red")));
    assertThrows(
        IllegalArgumentException.class,
        () -> document.apply(new Edit.Move(List.of(new ObjectId(ObjectKind.GATE, 999)), 1, 1)));
    assertThrows(
        IllegalArgumentException.class, () -> document.apply(new Edit.SetField(gate, "id", "")));
    assertEquals(before, document.level());
    document.undo();
    assertFalse(document.canUndo(), "only the placing was a step");
  }

  @Test
  @Krav("FX_R11.05")
  void aNewEditAfterAnUndoForgetsWhatWasUndone() {
    LevelDocument document = LevelDocument.create(DEFAULTS);
    ObjectId pad = place(document, ObjectKind.PAD, 1000, 1000);
    document.apply(new Edit.Move(List.of(pad), 100, 0));
    document.undo();
    assertTrue(document.canRedo());
    document.apply(new Edit.Move(List.of(pad), 0, 100));
    assertFalse(document.canRedo(), "the undone move is gone");
    assertThrows(IllegalStateException.class, document::redo);
    assertEquals(1100, ((PadDef) document.object(pad).def()).y());
  }

  @Test
  @Krav("FX_R11.05")
  void editsThatChangeNothingAreNoStepToUndo() {
    LevelDocument document = LevelDocument.create(DEFAULTS);
    ObjectId pad = place(document, ObjectKind.PAD, 1000, 1000);
    document.undo();
    document.redo();
    document.apply(List.of());
    document.apply(new Edit.Move(List.of(pad), 0, 0));
    document.apply(new Edit.SetField(pad, "width", ((PadDef) document.object(pad).def()).width()));
    document.undo();
    assertFalse(document.canUndo(), "only the placing was a step");
  }

  @Test
  void aValueThatIsNotAFiniteNumberIsRefused() {
    LevelDocument document = LevelDocument.create(DEFAULTS);
    ObjectId start = document.idOf(ObjectKind.SPAWN, 0);
    LevelDef before = document.level();
    for (Edit edit :
        List.<Edit>of(
            new Edit.SetLevelField("width", Double.POSITIVE_INFINITY),
            new Edit.SetLevelField("uniformGravity", new Point(Double.NaN, 0)),
            new Edit.SetField(start, "headingDegrees", Double.NaN),
            new Edit.Move(List.of(start), Double.NEGATIVE_INFINITY, 0))) {
      assertThrows(IllegalArgumentException.class, () -> document.apply(edit), edit.toString());
    }
    assertEquals(before, document.level());
  }

  @Test
  @Krav("FX_R11.05")
  void severalEditsGroupedAreOneStepToUndo() {
    LevelDocument document = LevelDocument.create(DEFAULTS);
    ObjectId pad = place(document, ObjectKind.PAD, 1000, 1000);
    LevelDef placed = document.level();
    document.apply(
        List.of(
            new Edit.Move(List.of(pad), 100, 0),
            new Edit.SetField(pad, "team", 1),
            new Edit.SetField(pad, "services", List.of(PadDef.FUEL))));
    PadDef def = (PadDef) document.object(pad).def();
    assertEquals(1100, def.x());
    assertEquals(1, def.team());
    document.undo();
    assertEquals(placed, document.level());
    document.redo();
    assertEquals(def, document.object(pad).def());
  }

  @Test
  @Krav("FX_R01.05")
  void aPlayableLevelIsBuiltWithEditsAloneWithoutWritingTheFile() {
    LevelDocument document = LevelDocument.create(DEFAULTS);
    document.apply(new Edit.SetLevelField("name", "Built"));
    ObjectId planet = place(document, ObjectKind.BODY, 3000, 2000);
    document.apply(new Edit.SetField(planet, "slingBonus", 0.2));
    document.apply(
        new Edit.AddPolygon(
            ObjectKind.WALL,
            List.of(new Point(2900, 3500), new Point(3100, 3500), new Point(3000, 3800))));
    place(document, ObjectKind.FREE_BODY, 3000, 600);
    LevelDef level =
        LevelDocument.open(document.saveAs("built.json"), "built.json", DEFAULTS).level();
    assertEquals(List.of(), Simulations.check(level, Shipped.tuning(), 2));
    Simulations.create(level, Shipped.tuning(), 2).view();
  }
}
