package net.force2dev.fysix2.editorcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import net.force2dev.fysix2.editorcore.api.Edit;
import net.force2dev.fysix2.editorcore.api.EditorDefaults;
import net.force2dev.fysix2.editorcore.api.LevelCheck;
import net.force2dev.fysix2.editorcore.api.LevelDocument;
import net.force2dev.fysix2.editorcore.api.LevelObject;
import net.force2dev.fysix2.editorcore.api.ObjectId;
import net.force2dev.fysix2.editorcore.api.ObjectKind;
import net.force2dev.fysix2.editorcore.api.Problem;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.MotherShipDef;
import net.force2dev.fysix2.format.api.PathDef;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * The editor places a mother ship, changes each of its fields, and a level it saves reads back the
 * same (FX_R07.03.17, docs/adr/0084). Its check judges the mother ship as the game plays it.
 */
class MotherShipEditorTest {

  private static final EditorDefaults DEFAULTS = Shipped.defaults();

  private static ObjectId place(LevelDocument document, ObjectKind kind, double x, double y) {
    document.apply(new Edit.Place(kind, x, y));
    List<LevelObject> objects = document.objects();
    for (int i = objects.size() - 1; ; i--) {
      if (objects.get(i).kind() == kind) {
        return objects.get(i).id();
      }
    }
  }

  private static LevelDef reopened(LevelDocument document) {
    return LevelDocument.open(document.file("moder.json"), "moder.json", DEFAULTS).level();
  }

  private static List<String> errors(LevelDocument document) {
    return LevelCheck.check(document.level(), document.mission(), Shipped.play()).stream()
        .filter(problem -> problem.severity() == Problem.Severity.ERROR)
        .map(Problem::message)
        .toList();
  }

  @Test
  @Krav({"FX_R07.03.17", "FX_R11.04"})
  void aMotherShipIsPlacedChangedAndSavedAsItIs() {
    LevelDocument document = LevelDocument.create(DEFAULTS);
    ObjectId mother = place(document, ObjectKind.MOTHER_SHIP, 3000, 600);
    MotherShipDef placed = document.level().motherShips().get(0);
    assertEquals("enemy-carrier", placed.ship(), "the defaults' mother ship");
    assertEquals(document.level(), reopened(document), "placed, as saved");
    assertEquals(List.of(), errors(document), "a level the game plays with its mother ship");
    // Each field changed, and a path for it to follow.
    ObjectId path = place(document, ObjectKind.PATH, 1000, 3000);
    String pathName = ((PathDef) find(document, path)).id();
    document.apply(new Edit.SetField(mother, "x", 3200.0));
    document.apply(new Edit.SetField(mother, "y", 700.0));
    document.apply(new Edit.SetField(mother, "headingDegrees", 30.0));
    document.apply(new Edit.SetField(mother, "team", 2));
    document.apply(new Edit.SetField(mother, "behaviour", MotherShipDef.PATH));
    document.apply(new Edit.SetField(mother, "path", pathName));
    document.apply(new Edit.SetField(mother, "id", "Härskaren"));
    MotherShipDef changed = document.level().motherShips().get(0);
    assertEquals(
        new MotherShipDef("Härskaren", "enemy-carrier", 3200, 700, 30, 2, "path", pathName),
        changed);
    assertEquals(document.level(), reopened(document), "changed, as saved");
    // Another behaviour lets go of the path in the same step.
    document.apply(new Edit.SetField(mother, "behaviour", MotherShipDef.HUNT));
    assertEquals("", document.level().motherShips().get(0).path());
    // A class the game has no mother ship of, and a part in a wall, the check names.
    document.apply(new Edit.SetField(mother, "ship", "enemy-drone"));
    assertTrue(
        errors(document).stream().anyMatch(e -> e.startsWith("motherShips[Härskaren].ship")),
        errors(document).toString());
    document.apply(new Edit.SetField(mother, "ship", "enemy-carrier"));
    document.apply(new Edit.SetField(mother, "y", 40.0));
    assertTrue(
        errors(document).stream().anyMatch(e -> e.contains("motherShips[Härskaren].")),
        errors(document).toString());
    // Moved and turned with the rest, as a computer ship is.
    document.apply(new Edit.SetField(mother, "y", 700.0));
    document.apply(new Edit.Move(List.of(mother), 100, 50));
    assertEquals(new Point(3300, 750), at(document.level().motherShips().get(0)));
  }

  private static Point at(MotherShipDef mother) {
    return new Point(mother.x(), mother.y());
  }

  private static Record find(LevelDocument document, ObjectId id) {
    for (LevelObject object : document.objects()) {
      if (object.id().equals(id)) {
        return object.def();
      }
    }
    throw new AssertionError("no object " + id);
  }
}
