package net.force2dev.fysix2.editorcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Comparator;
import java.util.List;
import net.force2dev.fysix2.editorcore.api.Edit;
import net.force2dev.fysix2.editorcore.api.EditorDefaults;
import net.force2dev.fysix2.editorcore.api.LevelCheck;
import net.force2dev.fysix2.editorcore.api.LevelDocument;
import net.force2dev.fysix2.editorcore.api.LevelObject;
import net.force2dev.fysix2.editorcore.api.ObjectId;
import net.force2dev.fysix2.editorcore.api.ObjectKind;
import net.force2dev.fysix2.editorcore.api.Symmetry;
import net.force2dev.fysix2.format.api.BodyDef;
import net.force2dev.fysix2.format.api.GateDef;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.OrbitDef;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.format.api.SpawnDef;
import net.force2dev.fysix2.format.api.WallDef;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * The mirror keeps a level symmetric, on a field of 6000 by 4000 e with its middle at (3000, 2000).
 */
class MirrorTest {

  private static final EditorDefaults DEFAULTS = Shipped.defaults();
  private static final double EPS = 1e-9;

  /** Places an object and gives its id: the first of the new ones, the rest being its images. */
  private static ObjectId place(LevelDocument document, ObjectKind kind, double x, double y) {
    List<ObjectId> before = document.objects().stream().map(LevelObject::id).toList();
    document.apply(new Edit.Place(kind, x, y));
    return document.objects().stream()
        .map(LevelObject::id)
        .filter(id -> !before.contains(id))
        .min(Comparator.comparingLong(ObjectId::serial))
        .orElseThrow();
  }

  private static Point at(LevelDocument document, ObjectId id) {
    Record def = document.object(id).def();
    return switch (def) {
      case BodyDef body -> new Point(body.x(), body.y());
      case SpawnDef spawn -> new Point(spawn.x(), spawn.y());
      case GateDef gate -> new Point(gate.x(), gate.y());
      default -> throw new AssertionError(def);
    };
  }

  private static void assertAt(Point expected, Point actual) {
    assertEquals(expected.x(), actual.x(), EPS, actual.toString());
    assertEquals(expected.y(), actual.y(), EPS, actual.toString());
  }

  @Test
  @Krav("FX_R11.10")
  void aStartPointPlacedWithTheMirrorOnGetsItsImageFacingTheOtherWay() {
    LevelDocument document = LevelDocument.create(DEFAULTS);
    document.setSymmetry(Symmetry.LEFT_RIGHT);
    ObjectId start = place(document, ObjectKind.SPAWN, 1000, 1500);
    List<ObjectId> images = document.images(start);
    assertEquals(1, images.size());
    SpawnDef image = (SpawnDef) document.object(images.get(0)).def();
    assertEquals(new SpawnDef(5000, 1500, 180), image);
    assertEquals(List.of(start), document.images(images.get(0)));

    document.setSymmetry(Symmetry.HALF_TURN);
    ObjectId turned = place(document, ObjectKind.SPAWN, 1000, 1500);
    SpawnDef half = (SpawnDef) document.object(document.images(turned).get(0)).def();
    assertAt(new Point(5000, 2500), new Point(half.x(), half.y()));
    assertEquals(180, half.headingDegrees(), EPS);

    document.setSymmetry(Symmetry.TOP_BOTTOM);
    ObjectId below = place(document, ObjectKind.SPAWN, 1000, 1500);
    SpawnDef above = (SpawnDef) document.object(document.images(below).get(0)).def();
    assertAt(new Point(1000, 2500), new Point(above.x(), above.y()));
  }

  @Test
  @Krav("FX_R11.10")
  void inFourPartsAMovedObjectMovesItsThreeImagesAndUndoTakesThemAllBack() {
    LevelDocument document = LevelDocument.create(DEFAULTS);
    document.setSymmetry(Symmetry.QUARTERS);
    ObjectId body = place(document, ObjectKind.BODY, 1000, 1000);
    List<ObjectId> images = document.images(body);
    assertEquals(3, images.size());
    assertAt(new Point(5000, 1000), at(document, images.get(0)));
    assertAt(new Point(1000, 3000), at(document, images.get(1)));
    assertAt(new Point(5000, 3000), at(document, images.get(2)));
    LevelDef placed = document.level();

    document.apply(new Edit.Move(List.of(body), 200, 100));
    assertAt(new Point(1200, 1100), at(document, body));
    assertAt(new Point(4800, 1100), at(document, images.get(0)));
    assertAt(new Point(1200, 2900), at(document, images.get(1)));
    assertAt(new Point(4800, 2900), at(document, images.get(2)));

    // Moving an image moves the rest from it, and a changed field is mirrored too.
    document.apply(new Edit.Move(List.of(images.get(2)), 100, 0));
    assertAt(new Point(1100, 1100), at(document, body));
    document.apply(new Edit.SetField(images.get(1), "radius", 120));
    for (ObjectId id : List.of(body, images.get(0), images.get(2))) {
      assertEquals(120, ((BodyDef) document.object(id).def()).radius());
    }
    assertEquals(
        List.of("planet-1", "planet-2", "planet-3", "planet-4"),
        document.level().bodies().stream().map(BodyDef::id).toList(),
        "each keeps its own name");

    document.undo();
    document.undo();
    document.undo();
    assertEquals(placed, document.level());

    // Removing one removes them all.
    document.apply(new Edit.Delete(List.of(images.get(1))));
    assertTrue(document.level().bodies().isEmpty());
    assertThrows(IllegalArgumentException.class, () -> document.object(body));
    document.undo();
    assertEquals(placed, document.level());
    assertEquals(images, document.images(body));
  }

  @Test
  @Krav("FX_R11.10")
  void whenTheFieldIsResizedTheImagesMoveWithItsMiddle() {
    LevelDocument document = LevelDocument.create(DEFAULTS);
    document.setSymmetry(Symmetry.LEFT_RIGHT);
    ObjectId start = place(document, ObjectKind.SPAWN, 1000, 1500);
    document.apply(new Edit.SetLevelField("width", 10_000));
    assertAt(new Point(9000, 1500), at(document, document.images(start).get(0)));
    assertAt(new Point(1000, 1500), at(document, start));
  }

  @Test
  @Krav("FX_R11.10")
  void anObjectOnTheMirrorLineHasNoImageOnItself() {
    LevelDocument document = LevelDocument.create(DEFAULTS);
    document.setSymmetry(Symmetry.QUARTERS);
    ObjectId middle = place(document, ObjectKind.BODY, 3000, 2000);
    assertEquals(List.of(), document.images(middle));
    ObjectId onLine = place(document, ObjectKind.BODY, 3000, 800);
    assertEquals(1, document.images(onLine).size(), "only its image below the middle");
    assertAt(new Point(3000, 3200), at(document, document.images(onLine).get(0)));
  }

  @Test
  @Krav("FX_R11.10")
  void aMoonsImagesCircleTheImagesOfItsBodyTheOtherWayRound() {
    LevelDocument document = LevelDocument.create(DEFAULTS);
    document.setSymmetry(Symmetry.QUARTERS);
    place(document, ObjectKind.BODY, 1500, 1000);
    ObjectId moon = place(document, ObjectKind.BODY, 1500, 1300);
    document.apply(new Edit.SetField(moon, "radius", 30));
    document.apply(new Edit.SetField(moon, "orbit", new OrbitDef("planet-1", 0, 0, 300, 20, 30)));
    List<BodyDef> bodies = document.level().bodies();
    assertEquals(new OrbitDef("planet-1", 0, 0, 300, 20, 30), bodies.get(4).orbit());
    OrbitDef leftRight = bodies.get(5).orbit();
    assertEquals("planet-2", leftRight.around());
    assertEquals(150, leftRight.phaseDegrees(), EPS);
    assertEquals(-20, leftRight.periodSeconds(), "a mirror image goes round the other way");
    OrbitDef topBottom = bodies.get(6).orbit();
    assertEquals("planet-3", topBottom.around());
    assertEquals(-30, topBottom.phaseDegrees(), EPS);
    assertEquals(-20, topBottom.periodSeconds());
    OrbitDef both = bodies.get(7).orbit();
    assertEquals("planet-4", both.around());
    assertEquals(210, both.phaseDegrees(), EPS);
    assertEquals(20, both.periodSeconds(), "mirrored twice it goes round the same way");
  }

  @Test
  @Krav("FX_R11.10")
  void aWallDrawnWithTheMirrorOnIsMirroredCornerByCorner() {
    LevelDocument document = LevelDocument.create(DEFAULTS);
    document.setSymmetry(Symmetry.LEFT_RIGHT);
    document.apply(
        new Edit.AddPolygon(
            ObjectKind.WALL,
            List.of(new Point(500, 500), new Point(900, 500), new Point(700, 900))));
    ObjectId wall = document.idOf(ObjectKind.WALL, 0);
    WallDef image = (WallDef) document.object(document.images(wall).get(0)).def();
    assertEquals(
        List.of(new Point(5300, 900), new Point(5100, 500), new Point(5500, 500)), image.points());
    document.apply(new Edit.MovePoint(wall, 2, new Point(700, 1000)));
    image = (WallDef) document.object(document.images(wall).get(0)).def();
    assertEquals(new Point(5300, 1000), image.points().get(0));
  }

  @Test
  @Krav("FX_R11.10")
  void aSymmetricDuelLevelIsPlayableAndSavesWithEveryImage() {
    LevelDocument document = LevelDocument.create(DEFAULTS);
    while (!document.level().spawns().isEmpty()) {
      document.apply(new Edit.Delete(List.of(document.idOf(ObjectKind.SPAWN, 0))));
    }
    document.setSymmetry(Symmetry.QUARTERS);
    place(document, ObjectKind.SPAWN, 800, 800);
    place(document, ObjectKind.BODY, 2000, 1300);
    place(document, ObjectKind.GATE, 1500, 2000);
    document.apply(new Edit.SetLevelField("modes", List.of("duel", "race")));
    LevelDef level = document.level();
    assertEquals(4, level.spawns().size());
    assertEquals(4, level.bodies().size());
    assertEquals(
        List.of(1, 2), level.gates().stream().map(GateDef::number).toList(), "on the line");
    assertEquals(List.of(), LevelCheck.check(level, Shipped.play()));
    LevelDef saved = LevelDocument.open(document.file("fair.json"), "fair.json", DEFAULTS).level();
    assertEquals(level, saved);
  }

  @Test
  @Krav("FX_R11.10")
  void aCopyAndALevelOpenedAgainGetNoImages() {
    LevelDocument document = LevelDocument.create(DEFAULTS);
    document.setSymmetry(Symmetry.LEFT_RIGHT);
    ObjectId planet = place(document, ObjectKind.BODY, 1000, 1500);
    assertEquals(2, document.level().bodies().size(), "the planet and its image");
    // A copy, with the mirror still on: one more body, without an image of its own.
    document.apply(new Edit.Copy(List.of(planet), 0, 500));
    List<BodyDef> bodies = document.level().bodies();
    assertEquals(3, bodies.size(), "the copy has no image: " + bodies);
    ObjectId copy = document.idOf(ObjectKind.BODY, 2);
    assertEquals(List.of(), document.images(copy));
    assertAt(new Point(1000, 2000), at(document, copy));
    // Saved and opened again, with the mirror on: moving one body moves nothing else.
    LevelDocument reopened =
        LevelDocument.open(document.file("mirrored.json"), "mirrored.json", DEFAULTS);
    reopened.setSymmetry(Symmetry.LEFT_RIGHT);
    LevelDef before = reopened.level();
    ObjectId first = reopened.idOf(ObjectKind.BODY, 0);
    assertEquals(List.of(), reopened.images(first));
    reopened.apply(new Edit.Move(List.of(first), 100, 0));
    LevelDef after = reopened.level();
    assertEquals(before.bodies().get(0).x() + 100, after.bodies().get(0).x(), EPS);
    assertEquals(before.bodies().subList(1, 3), after.bodies().subList(1, 3), "the rest stand");
  }
}
