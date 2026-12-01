package net.force2dev.fysix2.editorcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.editorcore.api.BodyPlace;
import net.force2dev.fysix2.editorcore.api.Edit;
import net.force2dev.fysix2.editorcore.api.EditorDefaults;
import net.force2dev.fysix2.editorcore.api.LevelDocument;
import net.force2dev.fysix2.editorcore.api.ListedObject;
import net.force2dev.fysix2.editorcore.api.ObjectKind;
import net.force2dev.fysix2.editorcore.api.ObjectList;
import net.force2dev.fysix2.editorcore.api.PhysicsAids;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.OrbitDef;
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
  void aBodyIsFoundWhereTheSimulationPutsItAtTheStart() {
    // The editor works out a moon's place at time zero itself, to move it and to go to it; it must
    // be where the game has it, for every shipped level and for a moon of a moon.
    LevelDocument nested = LevelDocument.create(DEFAULTS);
    nested.apply(new Edit.Place(ObjectKind.BODY, 3000, 2000));
    nested.apply(new Edit.Place(ObjectKind.BODY, 0, 0));
    nested.apply(new Edit.Place(ObjectKind.BODY, 0, 0));
    nested.apply(
        List.of(
            new Edit.SetField(nested.idOf(ObjectKind.BODY, 1), "radius", 50),
            new Edit.SetField(
                nested.idOf(ObjectKind.BODY, 1),
                "orbit",
                new OrbitDef("planet-1", 0, 0, 700, 60, 40)),
            new Edit.SetField(nested.idOf(ObjectKind.BODY, 2), "radius", 10),
            new Edit.SetField(
                nested.idOf(ObjectKind.BODY, 2),
                "orbit",
                new OrbitDef("planet-2", 0, 0, 100, -10, 200))));
    List<LevelDocument> documents = new ArrayList<>(List.of(nested));
    for (String path : Shipped.levels()) {
      documents.add(open(path));
    }
    for (LevelDocument document : documents) {
      List<BodyPlace> game =
          PhysicsAids.of(document.level(), Shipped.tuning(), Shipped.fighter()).bodies(0);
      for (int i = 0; i < game.size(); i++) {
        ListedObject listed = ObjectList.locate(document, document.idOf(ObjectKind.BODY, i));
        assertEquals(game.get(i).x(), listed.x(), 1e-6, game.get(i).id());
        assertEquals(game.get(i).y(), listed.y(), 1e-6, game.get(i).id());
      }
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
