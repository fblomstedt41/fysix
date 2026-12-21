package net.force2dev.fysix2.editorcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import net.force2dev.fysix2.editorcore.api.Edit;
import net.force2dev.fysix2.editorcore.api.EditorDefaults;
import net.force2dev.fysix2.editorcore.api.LevelCheck;
import net.force2dev.fysix2.editorcore.api.LevelDocument;
import net.force2dev.fysix2.editorcore.api.LevelObject;
import net.force2dev.fysix2.editorcore.api.ListedObject;
import net.force2dev.fysix2.editorcore.api.ObjectId;
import net.force2dev.fysix2.editorcore.api.ObjectKind;
import net.force2dev.fysix2.editorcore.api.ObjectList;
import net.force2dev.fysix2.editorcore.api.Problem;
import net.force2dev.fysix2.editorcore.api.Schema;
import net.force2dev.fysix2.editorcore.api.Symmetry;
import net.force2dev.fysix2.format.api.EnemyDef;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.OrbitDef;
import net.force2dev.fysix2.format.api.PathDef;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.format.api.WaveDef;
import net.force2dev.fysix2.format.api.ZoneDef;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * The editor's logic for what computer ships follow, guard, escort and come in with: paths drawn
 * point by point (FX_R11.23), the names a ship's behaviour gives kept as objects are renamed and
 * copied (FX_R12.07), groups renamed whole and the level's waves set (FX_R11.22).
 */
class PathsAndGroupsTest {

  private static final EditorDefaults DEFAULTS = Shipped.defaults();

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

  private static LevelDocument reopened(LevelDocument document) {
    return LevelDocument.open(document.file("saved.json"), "saved.json", DEFAULTS);
  }

  @Test
  @Krav("FX_R11.23")
  void aPathIsDrawnOpenOrAsALoopAndItsPointsAreAddedMovedAndRemoved() {
    LevelDocument document = LevelDocument.create(DEFAULTS);
    document.apply(new Edit.AddPath(List.of(new Point(100, 100), new Point(900, 100)), false));
    ObjectId line = last(document, ObjectKind.PATH);
    document.apply(
        new Edit.AddPath(
            List.of(new Point(1000, 1000), new Point(2000, 1000), new Point(1500, 1800)), true));
    ObjectId loop = last(document, ObjectKind.PATH);
    document.apply(new Edit.AddPoint(line, 1, new Point(500, 400)));
    document.apply(new Edit.MovePoint(line, 0, new Point(50, 120)));
    document.apply(new Edit.RemovePoint(loop, 2));
    PathDef open = (PathDef) document.object(line).def();
    PathDef round = (PathDef) document.object(loop).def();
    assertEquals(
        List.of(new Point(50, 120), new Point(500, 400), new Point(900, 100)), open.points());
    assertFalse(open.loop());
    assertEquals(List.of(new Point(1000, 1000), new Point(2000, 1000)), round.points());
    assertTrue(round.loop());
    assertEquals(List.of("path-1", "path-2"), List.of(open.id(), round.id()));
    assertEquals(
        document.level().paths(), reopened(document).level().paths(), "saved and read back");
    // It is in the object list, and the list goes to the middle of its points.
    List<ListedObject> found = ObjectList.search(document, "path-1");
    assertEquals(1, found.size());
    assertEquals(475, found.get(0).x(), 1e-9);
    assertEquals(250, found.get(0).y(), 1e-9);
    assertThrows(
        IllegalArgumentException.class,
        () -> document.apply(new Edit.MovePoint(line, 3, new Point(0, 0))),
        "there is no fourth point");
    assertThrows(
        IllegalArgumentException.class,
        () -> document.apply(new Edit.SetLevelField("paths", List.of())),
        "paths are drawn, not set as a list");
    assertEquals(2, ObjectKind.PATH.fewestPoints());
    assertTrue(ObjectKind.PATH.drawn() && !ObjectKind.PATH.polygon());
  }

  @Test
  @Krav({"FX_R11.23", "FX_R11.04", "FX_R11.10"})
  void aPathMovesWithItsPointsAndItsMirrorImageIsFlownTheMirroredWay() {
    LevelDocument document = LevelDocument.create(DEFAULTS);
    double width = document.level().width();
    document.setSymmetry(Symmetry.LEFT_RIGHT);
    document.apply(
        new Edit.AddPath(
            List.of(new Point(100, 200), new Point(400, 200), new Point(400, 600)), false));
    List<PathDef> paths = document.level().paths();
    assertEquals(2, paths.size(), "the path and its image");
    assertEquals(
        List.of(
            new Point(width - 100, 200), new Point(width - 400, 200), new Point(width - 400, 600)),
        paths.get(1).points(),
        "the image keeps the order of its points");
    document.apply(new Edit.Move(List.of(last(document, ObjectKind.PATH)), 10, -20));
    assertEquals(new Point(width - 90, 180), document.level().paths().get(1).points().get(0));
    assertEquals(new Point(90, 180), document.level().paths().get(0).points().get(0));
  }

  /** A level with a path, a zone and two computer ships: one on the path, one escorting it. */
  private static LevelDocument shipsWithTasks() {
    LevelDocument document = LevelDocument.create(DEFAULTS);
    document.apply(new Edit.AddPath(List.of(new Point(100, 100), new Point(900, 100)), true));
    document.apply(
        new Edit.AddPolygon(
            ObjectKind.ZONE,
            List.of(new Point(2000, 2000), new Point(2400, 2000), new Point(2200, 2400))));
    ObjectId leader = place(document, ObjectKind.ENEMY, 500, 500);
    document.apply(
        List.of(
            new Edit.SetField(leader, "behaviour", EnemyDef.PATH),
            new Edit.SetField(leader, "path", "path-1")));
    ObjectId escort = place(document, ObjectKind.ENEMY, 600, 500);
    document.apply(
        List.of(
            new Edit.SetField(escort, "behaviour", EnemyDef.ESCORT),
            new Edit.SetField(escort, "escort", "enemy-1")));
    ObjectId guard = place(document, ObjectKind.ENEMY, 2200, 2100);
    document.apply(
        List.of(
            new Edit.SetField(guard, "behaviour", EnemyDef.GUARD),
            new Edit.SetField(guard, "zone", "zone-1")));
    return document;
  }

  @Test
  @Krav("FX_R12.07")
  void aShipGoesOnFollowingGuardingAndEscortingWhatItNamesWhenThatIsRenamed() {
    LevelDocument document = shipsWithTasks();
    document.apply(new Edit.SetField(last(document, ObjectKind.PATH), "id", "ringen"));
    document.apply(new Edit.SetField(last(document, ObjectKind.ZONE), "id", "borgen"));
    document.apply(new Edit.SetField(document.idOf(ObjectKind.ENEMY, 0), "id", "ledaren"));
    List<EnemyDef> ships = document.level().enemies();
    assertEquals("ringen", ships.get(0).path());
    assertEquals("ledaren", ships.get(1).escort());
    assertEquals("borgen", ships.get(2).zone());
    assertEquals(List.of(), LevelCheck.check(document.level(), Shipped.play()), "all named");
  }

  @Test
  @Krav({"FX_R12.07", "FX_R11.04"})
  void aShipCopiedWithWhatItNamesNamesTheCopyAndOneCopiedAloneTheOriginal() {
    LevelDocument document = shipsWithTasks();
    ObjectId path = last(document, ObjectKind.PATH);
    ObjectId leader = document.idOf(ObjectKind.ENEMY, 0);
    ObjectId escort = document.idOf(ObjectKind.ENEMY, 1);
    document.apply(new Edit.Copy(List.of(path, leader, escort), 0, 1000));
    List<EnemyDef> ships = document.level().enemies();
    assertEquals("path-2", ships.get(3).path(), "the copy follows the copied path");
    assertEquals("enemy-4", ships.get(4).escort(), "and is escorted by the copy");
    document.apply(new Edit.Copy(List.of(escort), 0, -100));
    assertEquals("enemy-1", document.level().enemies().get(5).escort(), "alone, the original");
  }

  @Test
  @Krav({"FX_R12.07", "FX_R11.12"})
  void theCheckListsAShipWhoseBehaviourNamesWhatTheLevelLacks() {
    LevelDocument document = shipsWithTasks();
    document.apply(new Edit.Delete(List.of(last(document, ObjectKind.PATH))));
    document.apply(new Edit.Delete(List.of(last(document, ObjectKind.ZONE))));
    document.apply(new Edit.Delete(List.of(document.idOf(ObjectKind.ENEMY, 0))));
    List<Problem> problems = LevelCheck.check(document.level(), Shipped.play());
    List<String> messages = problems.stream().map(Problem::message).toList();
    assertTrue(
        messages.contains("enemies[enemy-2].escort: there is none named 'enemy-1'"),
        messages.toString());
    assertTrue(
        messages.contains("enemies[enemy-3].zone: there is none named 'zone-1'"),
        messages.toString());
    for (Problem problem : problems) {
      if (problem.message().startsWith("enemies[")) {
        assertEquals(Problem.Severity.ERROR, problem.severity());
        assertEquals(ObjectKind.ENEMY, problem.kind(), "the problem is the ship's");
      }
    }
    // A path missing, on its own.
    LevelDocument other = shipsWithTasks();
    other.apply(new Edit.SetField(other.idOf(ObjectKind.ENEMY, 0), "path", "vägen"));
    assertTrue(
        LevelCheck.check(other.level(), Shipped.play()).stream()
            .anyMatch(
                p ->
                    p.message().equals("enemies[enemy-1].path: there is none named 'vägen'")
                        && p.kind() == ObjectKind.ENEMY
                        && p.index() == 0),
        "the ship on a path not drawn");
  }

  @Test
  @Krav("FX_R12.07")
  void theSchemaSaysWhatKindOfObjectEachFieldOfABehaviourNames() {
    Schema schema = Schema.of(DEFAULTS);
    assertEquals(ObjectKind.PATH, schema.field(EnemyDef.class, "path").names());
    assertEquals(ObjectKind.ZONE, schema.field(EnemyDef.class, "zone").names());
    assertEquals(ObjectKind.ENEMY, schema.field(EnemyDef.class, "escort").names());
    assertEquals(ObjectKind.BODY, schema.field(OrbitDef.class, "around").names());
    assertEquals(null, schema.field(EnemyDef.class, "group").names(), "a group is no object");
    assertEquals(null, schema.field(ZoneDef.class, "id").names());
  }

  /** A level for the waves with ships of two groups, and two waves. */
  private static LevelDocument twoGroups() {
    LevelDocument document = LevelDocument.create(DEFAULTS);
    document.apply(new Edit.SetLevelField("modes", List.of(LevelDef.MODE_WAVES)));
    for (int i = 0; i < 3; i++) {
      ObjectId ship = place(document, ObjectKind.ENEMY, 500 + 100 * i, 3000);
      document.apply(new Edit.SetField(ship, "group", i < 2 ? "drönare" : "jakt"));
    }
    document.apply(
        new Edit.SetLevelField(
            "waves",
            List.of(
                new WaveDef(List.of("drönare"), 5), new WaveDef(List.of("drönare", "jakt"), 10))));
    return document;
  }

  @Test
  @Krav("FX_R11.22")
  void aGroupRenamedIsRenamedInEachOfItsShipsAndEachWaveThatSendsIt() {
    LevelDocument document = twoGroups();
    document.apply(new Edit.RenameGroup("drönare", "svärmen"));
    List<String> groups = document.level().enemies().stream().map(EnemyDef::group).toList();
    assertEquals(List.of("svärmen", "svärmen", "jakt"), groups);
    assertEquals(List.of("svärmen"), document.level().waves().get(0).groups());
    assertEquals(List.of("svärmen", "jakt"), document.level().waves().get(1).groups());
    document.undo();
    assertEquals(List.of("drönare"), document.level().waves().get(0).groups(), "one step back");
    for (Edit refused :
        List.<Edit>of(
            new Edit.RenameGroup("drönare", "jakt"),
            new Edit.RenameGroup("drönare", " "),
            new Edit.RenameGroup("bombare", "nya"))) {
      LevelDef before = document.level();
      assertThrows(IllegalArgumentException.class, () -> document.apply(refused), refused + "");
      assertEquals(before, document.level(), "a refused rename changes nothing");
    }
  }

  @Test
  @Krav("FX_R11.22")
  void aWavesGroupsAndPauseAreSetByItsPlaceAndUndoneAsOneStep() {
    LevelDocument document = twoGroups();
    document.apply(new Edit.SetLevelField("waves.1.pause", 12.5));
    document.apply(new Edit.SetLevelField("waves.0.groups", List.of("jakt", "drönare")));
    assertEquals(new WaveDef(List.of("jakt", "drönare"), 5), document.level().waves().get(0));
    assertEquals(12.5, document.level().waves().get(1).pause());
    assertEquals(document.level().waves(), reopened(document).level().waves(), "saved");
    document.undo();
    assertEquals(List.of("drönare"), document.level().waves().get(0).groups());
    assertEquals(12.5, document.level().waves().get(1).pause(), "only the last step undone");
    for (String path : List.of("waves.2.pause", "waves.x.pause", "waves.0.speed")) {
      assertThrows(
          IllegalArgumentException.class,
          () -> document.apply(new Edit.SetLevelField(path, 3)),
          path);
    }
    assertThrows(
        IllegalArgumentException.class,
        () -> document.apply(new Edit.SetLevelField("waves.0.pause", Double.NaN)));
    assertEquals(List.of(), LevelCheck.check(document.level(), Shipped.play()), "every group sent");
  }

  @Test
  @Krav({"FX_R12.07", "FX_R11.12"})
  void aShipNamesAnObjectOnlyInItsBehavioursFieldAndTheEditorAndTheCheckAgree() {
    List<String> referring = new java.util.ArrayList<>();
    for (net.force2dev.fysix2.editorcore.internal.References.Reference reference :
        net.force2dev.fysix2.editorcore.internal.References.ALL) {
      if (reference.owner() == EnemyDef.class) {
        referring.add(reference.path());
      }
    }
    assertEquals(EnemyDef.NAMING_FIELDS, referring, "one table of what a ship names");
    java.util.Map<String, String> existing = new java.util.LinkedHashMap<>();
    existing.put("path", "path-1");
    existing.put("zone", "zone-1");
    existing.put("escort", "enemy-1");
    for (String behaviour : EnemyDef.BEHAVIOURS) {
      for (String field : EnemyDef.NAMING_FIELDS) {
        LevelDocument document = shipsWithTasks();
        ObjectId ship = document.idOf(ObjectKind.ENEMY, 2);
        document.apply(new Edit.SetField(ship, "behaviour", behaviour));
        document.apply(new Edit.SetField(ship, field, existing.get(field)));
        boolean refused =
            LevelCheck.check(document.level(), Shipped.play()).stream()
                .anyMatch(
                    p ->
                        p.message()
                            .equals(
                                "enemies[enemy-3]."
                                    + field
                                    + ": only for the behaviour that uses it; empty"));
        assertEquals(
            !field.equals(EnemyDef.uses(behaviour)), refused, behaviour + " naming its " + field);
        // Given each behaviour in turn, it names only what that behaviour uses.
        for (String next : EnemyDef.BEHAVIOURS) {
          document.apply(new Edit.SetField(ship, "behaviour", next));
          assertTrue(
              LevelCheck.check(document.level(), Shipped.play()).stream()
                  .noneMatch(p -> p.message().contains("only for the behaviour")),
              behaviour + " then " + next);
        }
      }
    }
  }

  @Test
  @Krav("FX_R11.22")
  void aFieldOfAListEntryIsReachedByItsPlaceButTheEntryItselfIsNot() {
    LevelDocument document = twoGroups();
    LevelDef before = document.level();
    assertThrows(
        IllegalArgumentException.class,
        () -> document.apply(new Edit.SetLevelField("waves.0", new WaveDef(List.of("jakt"), 1))));
    document.apply(
        new Edit.AddPolygon(
            ObjectKind.WALL, List.of(new Point(0, 0), new Point(100, 0), new Point(100, 100))));
    LevelDef withWall = document.level();
    assertThrows(
        IllegalArgumentException.class,
        () ->
            document.apply(
                new Edit.SetField(document.idOf(ObjectKind.WALL, 0), "points.0", new Point(5, 5))));
    assertEquals(withWall, document.level());
    assertEquals(before.waves(), document.level().waves());
    Schema schema = Schema.of(DEFAULTS);
    assertThrows(IllegalArgumentException.class, () -> schema.field(LevelDef.class, "waves.0"));
    assertEquals(double.class, schema.field(LevelDef.class, "waves.0.pause").valueType());
  }

  @Test
  @Krav({"FX_R11.23", "FX_R11.03"})
  void theFewestPointsTheEditorDrawsAreTheFewestTheFormatTakes() {
    for (ObjectKind kind : ObjectKind.values()) {
      if (!kind.drawn()) {
        assertEquals(0, kind.fewestPoints(), kind.toString());
        continue;
      }
      for (int count = kind.fewestPoints() - 1; count <= kind.fewestPoints(); count++) {
        List<Point> points = new java.util.ArrayList<>();
        for (int i = 0; i < count; i++) {
          points.add(new Point(1000 + 100 * i, 1000 + (i % 2) * 150));
        }
        LevelDocument document = LevelDocument.create(DEFAULTS);
        document.apply(
            kind == ObjectKind.PATH
                ? new Edit.AddPath(points, false)
                : kind == ObjectKind.DECOR
                    ? new Edit.AddDecor("back", points, false)
                    : new Edit.AddPolygon(kind, points));
        boolean saved;
        try {
          document.file("points.json");
          saved = true;
        } catch (net.force2dev.fysix2.format.api.FormatException e) {
          saved = false;
        }
        assertEquals(count >= kind.fewestPoints(), saved, kind + " with " + count + " points");
      }
    }
  }
}
