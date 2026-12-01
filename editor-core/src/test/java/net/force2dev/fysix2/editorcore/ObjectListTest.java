package net.force2dev.fysix2.editorcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import net.force2dev.fysix2.editorcore.api.Edit;
import net.force2dev.fysix2.editorcore.api.EditorDefaults;
import net.force2dev.fysix2.editorcore.api.LevelDocument;
import net.force2dev.fysix2.editorcore.api.ListedObject;
import net.force2dev.fysix2.editorcore.api.ObjectKind;
import net.force2dev.fysix2.editorcore.api.ObjectList;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

class ObjectListTest {

  private static final EditorDefaults DEFAULTS = Shipped.defaults();

  private static LevelDocument open(String path) {
    return LevelDocument.open(Shipped.bytes(path), path, DEFAULTS);
  }

  private static List<String> names(List<ListedObject> listed) {
    return listed.stream().map(ListedObject::name).toList();
  }

  @Test
  @Krav("FX_R11.24")
  void theListHoldsEveryObjectOfTheLevelInTheOrderOfTheFile() {
    for (String path : Shipped.levels()) {
      LevelDocument document = open(path);
      LevelDef level = document.level();
      List<ListedObject> all = ObjectList.search(document, "");
      assertEquals(document.objects().size(), all.size(), path);
      for (int i = 0; i < all.size(); i++) {
        assertEquals(document.objects().get(i).id(), all.get(i).id(), path);
      }
      int spawns = level.walls().size() + level.bodies().size() + level.freeBodies().size();
      assertEquals("spawns[0]", all.get(spawns).name(), path + ": named as the check names it");
    }
  }

  @Test
  @Krav("FX_R11.24")
  void searchFindsObjectsByAnyPartOfTheirNameWhateverTheCase() {
    LevelDocument document = open("levels/manringen.json");
    assertEquals(List.of("norrmånen", "södermånen"), names(ObjectList.search(document, "MÅNEN")));
    assertEquals(List.of("mitten"), names(ObjectList.search(document, " mitt ")));
    assertEquals(4, ObjectList.search(document, "spawns").size());
    assertEquals(List.of(), ObjectList.search(document, "nothing like it"));
  }

  @Test
  @Krav("FX_R11.24")
  void goingToAnObjectGivesItsMiddleAndTheSizeToShow() {
    LevelDocument document = LevelDocument.create(DEFAULTS);
    document.apply(
        new Edit.AddPolygon(
            ObjectKind.WALL,
            List.of(new Point(100, 200), new Point(500, 200), new Point(300, 800))));
    document.apply(new Edit.Place(ObjectKind.GATE, 2000, 1000));
    ListedObject wall = ObjectList.locate(document, document.idOf(ObjectKind.WALL, 0));
    assertEquals(new ListedObject(wall.id(), "wall-1", 300, 500, 400, 600), wall);
    ListedObject gate = ObjectList.locate(document, document.idOf(ObjectKind.GATE, 0));
    assertEquals(2000, gate.x());
    assertEquals(300, gate.height(), 1e-9, "a gate pointing right lies upright");

    // A moon is shown where it is at the start of a match.
    LevelDocument manringen = open("levels/manringen.json");
    ListedObject north = ObjectList.search(manringen, "norrmånen").get(0);
    LevelDef level = manringen.level();
    assertEquals(level.bodies().get(0).x(), north.x(), 1e-6);
    assertEquals(level.bodies().get(0).y() + 2000, north.y(), 1e-6);
    assertEquals(2 * level.bodies().get(1).radius(), north.width());

    document.apply(new Edit.Delete(List.of(wall.id())));
    assertThrows(IllegalArgumentException.class, () -> ObjectList.locate(document, wall.id()));
  }
}
