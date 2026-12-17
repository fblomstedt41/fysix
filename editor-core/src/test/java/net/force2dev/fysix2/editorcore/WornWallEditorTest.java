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
import net.force2dev.fysix2.editorcore.api.Schema;
import net.force2dev.fysix2.editorcore.api.Unit;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.format.api.WallDef;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * The editor gives a wall a toughness in its material's panel, and a level it saves reads back with
 * it (FX_R07.07, docs/adr/0116); its check names a toughness below zero.
 */
class WornWallEditorTest {

  private static final EditorDefaults DEFAULTS = Shipped.defaults();

  private static ObjectId wall(LevelDocument document) {
    document.apply(
        new Edit.AddPolygon(
            ObjectKind.WALL,
            List.of(new Point(2000, 2000), new Point(2400, 2000), new Point(2400, 2200))));
    List<LevelObject> objects = document.objects();
    for (int i = objects.size() - 1; ; i--) {
      if (objects.get(i).kind() == ObjectKind.WALL) {
        return objects.get(i).id();
      }
    }
  }

  private static WallDef def(LevelDocument document, ObjectId id) {
    return (WallDef) document.object(id).def();
  }

  private static LevelDef reopened(LevelDocument document) {
    return LevelDocument.open(document.file("slitage.json"), "slitage.json", DEFAULTS).level();
  }

  private static List<String> errors(LevelDocument document) {
    return LevelCheck.check(document.level(), document.mission(), Shipped.play()).stream()
        .filter(problem -> problem.severity() == Problem.Severity.ERROR)
        .map(Problem::message)
        .toList();
  }

  @Test
  @Krav({"FX_R07.07", "FX_R11.04"})
  void aWallGivenAToughnessInThePanelIsSavedAndReadBackWithIt() {
    LevelDocument document = LevelDocument.create(DEFAULTS);
    ObjectId wall = wall(document);
    assertEquals(0, def(document, wall).material().toughness(), "a new wall does not wear");
    document.apply(new Edit.SetField(wall, "material.toughness", 30.0));
    assertEquals(new WallDef.Material(1, 1, 1, 30), def(document, wall).material());
    assertEquals(List.of(), errors(document));
    assertEquals(document.level(), reopened(document));
    assertTrue(
        reopened(document).walls().stream().anyMatch(w -> w.material().toughness() == 30),
        "saved with its toughness");
    // The panel's field: in points, as a turret's hull, and what it does.
    var field = Schema.of(DEFAULTS).field(WallDef.class, "material.toughness");
    assertEquals(Unit.POINTS, field.unit());
    assertTrue(field.description().contains("breaks off"), field.description());
  }

  @Test
  @Krav({"FX_R07.07", "FX_R19.05"})
  void aToughnessBelowZeroIsNamedByTheCheck() {
    LevelDocument document = LevelDocument.create(DEFAULTS);
    ObjectId wall = wall(document);
    document.apply(new Edit.SetField(wall, "material.toughness", -5.0));
    String id = def(document, wall).id();
    assertTrue(
        errors(document).stream().anyMatch(e -> e.contains("walls[" + id + "].material.toughness")),
        errors(document).toString());
  }
}
