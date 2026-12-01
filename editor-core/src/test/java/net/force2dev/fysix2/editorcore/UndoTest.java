package net.force2dev.fysix2.editorcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.RecordComponent;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.SplittableRandom;
import net.force2dev.fysix2.editorcore.api.Edit;
import net.force2dev.fysix2.editorcore.api.EditorDefaults;
import net.force2dev.fysix2.editorcore.api.LevelDocument;
import net.force2dev.fysix2.editorcore.api.LevelObject;
import net.force2dev.fysix2.editorcore.api.ObjectId;
import net.force2dev.fysix2.editorcore.api.ObjectKind;
import net.force2dev.fysix2.editorcore.api.Symmetry;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.testkit.Krav;
import net.force2dev.fysix2.testkit.Props;
import org.junit.jupiter.api.Test;

/**
 * Random edits, then undoing them all, give back the level as it was (W5's proof of the editor).
 */
class UndoTest {

  private static final EditorDefaults DEFAULTS = Shipped.defaults();

  /** More than FX_R11.05's hundred, fewer than the document keeps. */
  private static final int STEPS = 150;

  /** The kinds of edit; each must be made in every run. */
  private static final List<Class<? extends Edit>> EDITS =
      List.of(
          Edit.SetLevelField.class,
          Edit.SetField.class,
          Edit.Place.class,
          Edit.AddPolygon.class,
          Edit.Move.class,
          Edit.Rotate.class,
          Edit.Scale.class,
          Edit.Copy.class,
          Edit.Delete.class,
          Edit.AddPoint.class,
          Edit.MovePoint.class,
          Edit.RemovePoint.class);

  /** Everything an edit can change: the level, the objects' ids, and their mirror links. */
  private record Snapshot(LevelDef level, List<LevelObject> objects, List<List<ObjectId>> images) {
    static Snapshot of(LevelDocument document) {
      List<List<ObjectId>> images = new ArrayList<>();
      for (LevelObject object : document.objects()) {
        images.add(document.images(object.id()));
      }
      return new Snapshot(document.level(), document.objects(), images);
    }
  }

  @Test
  @Krav("FX_R11.05")
  void randomEditsUndoneAllGiveTheOriginalAndDoneAgainGiveTheEnd() {
    List<String> levels = Shipped.levels();
    Props.forAll(
        12,
        5_800L,
        random -> {
          String path = levels.get(random.nextInt(levels.size() + 1) % levels.size());
          LevelDocument document =
              random.nextInt(levels.size() + 1) == 0
                  ? LevelDocument.create(DEFAULTS)
                  : LevelDocument.open(Shipped.bytes(path), path, DEFAULTS);
          Snapshot original = Snapshot.of(document);
          Map<Class<?>, Integer> made = new LinkedHashMap<>();
          List<Snapshot> after = new ArrayList<>();
          boolean mirrored = false;
          while (after.size() < STEPS) {
            if (random.nextInt(10) == 0) {
              // The mirror is the tool's setting: objects placed while it is on are linked.
              Symmetry[] symmetries = Symmetry.values();
              document.setSymmetry(symmetries[random.nextInt(symmetries.length)]);
            }
            int kind = after.size() < EDITS.size() ? after.size() : random.nextInt(EDITS.size());
            List<Edit> step = edit(document, EDITS.get(kind), random);
            Snapshot last = after.isEmpty() ? original : after.get(after.size() - 1);
            document.apply(step);
            Snapshot now = Snapshot.of(document);
            if (now.equals(last)) {
              // An edit that changes nothing, such as setting the modes the level has, is no step.
              continue;
            }
            for (Edit edit : step) {
              made.merge(edit.getClass(), 1, Integer::sum);
            }
            after.add(now);
            mirrored |= after.get(after.size() - 1).images().stream().anyMatch(i -> !i.isEmpty());
          }
          assertTrue(mirrored, "no object was linked to a mirror image");
          for (Class<? extends Edit> kind : EDITS) {
            assertTrue(made.containsKey(kind), "no " + kind.getSimpleName() + " was made");
          }
          for (int i = STEPS - 1; i >= 0; i--) {
            assertEquals(after.get(i), Snapshot.of(document), "before undoing step " + (i + 1));
            document.undo();
          }
          assertEquals(original, Snapshot.of(document), "every step undone");
          assertFalse(document.canUndo());
          assertFalse(document.modified());
          for (int i = 0; i < STEPS; i++) {
            document.redo();
            assertEquals(after.get(i), Snapshot.of(document), "step " + (i + 1) + " done again");
          }
          assertFalse(document.canRedo());
        });
  }

  @Test
  @Krav("FX_R11.05")
  void theDocumentKeepsItsLastFiveHundredStepsToUndo() {
    LevelDocument document = LevelDocument.create(DEFAULTS);
    for (int i = 0; i < LevelDocument.UNDO_STEPS + 20; i++) {
      document.apply(new Edit.SetLevelField("width", 1000 + i));
    }
    int undone = 0;
    while (document.canUndo()) {
      document.undo();
      undone++;
    }
    assertEquals(LevelDocument.UNDO_STEPS, undone);
    assertTrue(LevelDocument.UNDO_STEPS >= 100, "FX_R11.05");
    assertEquals(1019.0, document.level().width(), "the first twenty steps are forgotten");
  }

  /** One random edit of a kind that the document can carry out, or two when a step needs one. */
  private static List<Edit> edit(
      LevelDocument document, Class<? extends Edit> kind, SplittableRandom random) {
    List<LevelObject> objects = document.objects();
    if (objects.isEmpty() && kind != Edit.Place.class && kind != Edit.AddPolygon.class) {
      return List.of(place(random));
    }
    if (kind == Edit.SetLevelField.class) {
      return List.of(levelField(random));
    }
    if (kind == Edit.SetField.class) {
      return List.of(field(pick(objects, random), random));
    }
    if (kind == Edit.Place.class) {
      return List.of(place(random));
    }
    if (kind == Edit.AddPolygon.class) {
      return List.of(polygon(random));
    }
    if (kind == Edit.Move.class) {
      return List.of(new Edit.Move(some(objects, random), coordinate(random), coordinate(random)));
    }
    if (kind == Edit.Rotate.class) {
      return List.of(
          new Edit.Rotate(
              some(objects, random),
              coordinate(random),
              coordinate(random),
              random.nextDouble(-7, 7)));
    }
    if (kind == Edit.Scale.class) {
      return List.of(
          new Edit.Scale(
              some(objects, random),
              coordinate(random),
              coordinate(random),
              random.nextDouble(0.5, 2)));
    }
    if (kind == Edit.Copy.class) {
      return List.of(new Edit.Copy(some(objects, random), coordinate(random), coordinate(random)));
    }
    if (kind == Edit.Delete.class) {
      return List.of(new Edit.Delete(some(objects, random)));
    }
    // A corner of a wall or zone; draw one first when there is none.
    List<LevelObject> polygons = new ArrayList<>();
    for (LevelObject object : objects) {
      if (object.kind().polygon()) {
        polygons.add(object);
      }
    }
    if (polygons.isEmpty()) {
      return List.of(polygon(random));
    }
    LevelObject polygon = pick(polygons, random);
    int corners = ((List<?>) component(polygon.def(), "points")).size();
    Point point = new Point(coordinate(random), coordinate(random));
    if (kind == Edit.AddPoint.class) {
      return List.of(new Edit.AddPoint(polygon.id(), random.nextInt(corners + 1), point));
    }
    if (corners == 0) {
      return List.of(new Edit.AddPoint(polygon.id(), 0, point));
    }
    if (kind == Edit.MovePoint.class) {
      return List.of(new Edit.MovePoint(polygon.id(), random.nextInt(corners), point));
    }
    return List.of(new Edit.RemovePoint(polygon.id(), random.nextInt(corners)));
  }

  private static Edit place(SplittableRandom random) {
    ObjectKind[] kinds = ObjectKind.values();
    return new Edit.Place(
        kinds[random.nextInt(kinds.length)], coordinate(random), coordinate(random));
  }

  private static Edit polygon(SplittableRandom random) {
    List<Point> points = new ArrayList<>();
    for (int i = 0; i < 3 + random.nextInt(4); i++) {
      points.add(new Point(coordinate(random), coordinate(random)));
    }
    return new Edit.AddPolygon(random.nextBoolean() ? ObjectKind.WALL : ObjectKind.ZONE, points);
  }

  private static Edit levelField(SplittableRandom random) {
    return switch (random.nextInt(6)) {
      case 0 -> new Edit.SetLevelField("name", "name " + random.nextInt(1000));
      case 1 -> new Edit.SetLevelField("width", random.nextDouble(500, 20_000));
      case 2 -> new Edit.SetLevelField("drag", random.nextDouble(0, 1));
      case 3 -> new Edit.SetLevelField("uniformGravity.y", random.nextDouble(-50, 50));
      case 4 -> new Edit.SetLevelField("deadlyWalls", random.nextBoolean());
      default ->
          new Edit.SetLevelField(
              "modes", random.nextBoolean() ? List.of("duel") : List.of("duel", "race"));
    };
  }

  /** Sets a number, or renames the object to a name no other has. */
  private static Edit field(LevelObject object, SplittableRandom random) {
    if (object.kind().named() && random.nextInt(4) == 0) {
      return new Edit.SetField(object.id(), "id", "renamed-" + random.nextLong(1L << 40));
    }
    List<String> numbers = new ArrayList<>();
    for (RecordComponent component : object.def().getClass().getRecordComponents()) {
      if (component.getType() == double.class) {
        numbers.add(component.getName());
      }
    }
    if (numbers.isEmpty()) {
      return new Edit.SetField(object.id(), "id", "renamed-" + random.nextLong(1L << 40));
    }
    String name = numbers.get(random.nextInt(numbers.size()));
    return new Edit.SetField(object.id(), name, random.nextDouble(-1000, 1000));
  }

  private static <T> T pick(List<T> list, SplittableRandom random) {
    return list.get(random.nextInt(list.size()));
  }

  private static List<ObjectId> some(List<LevelObject> objects, SplittableRandom random) {
    List<ObjectId> chosen = new ArrayList<>();
    for (int i = 0; i < 1 + random.nextInt(3); i++) {
      chosen.add(pick(objects, random).id());
    }
    return chosen;
  }

  private static double coordinate(SplittableRandom random) {
    return random.nextDouble(-2000, 12_000);
  }

  private static Object component(Record record, String name) {
    for (RecordComponent component : record.getClass().getRecordComponents()) {
      if (component.getName().equals(name)) {
        try {
          return component.getAccessor().invoke(record);
        } catch (ReflectiveOperationException e) {
          throw new LinkageError(e.getMessage(), e);
        }
      }
    }
    throw new AssertionError(record + " has no " + name);
  }
}
