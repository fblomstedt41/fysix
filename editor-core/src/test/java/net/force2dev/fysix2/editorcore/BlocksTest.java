package net.force2dev.fysix2.editorcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import net.force2dev.fysix2.editorcore.api.Edit;
import net.force2dev.fysix2.editorcore.api.EditorDefaults;
import net.force2dev.fysix2.editorcore.api.LevelDocument;
import net.force2dev.fysix2.editorcore.api.ObjectId;
import net.force2dev.fysix2.editorcore.api.ObjectKind;
import net.force2dev.fysix2.format.api.BlockDef;
import net.force2dev.fysix2.format.api.BodyDef;
import net.force2dev.fysix2.format.api.FormatVersion;
import net.force2dev.fysix2.format.api.Formats;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.format.api.WallDef;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * A selection saved as a building block and put in another level (FX_R11.13, docs/adr/0106): its
 * objects as they were, moved together to where the block is put, with names of their own there,
 * and what they name among themselves following, in one step of undo.
 */
class BlocksTest {

  private static final EditorDefaults DEFAULTS = Shipped.defaults();

  private static ObjectId last(LevelDocument document, ObjectKind kind) {
    var objects = document.objects();
    for (int i = objects.size() - 1; i >= 0; i--) {
      if (objects.get(i).kind() == kind) {
        return objects.get(i).id();
      }
    }
    throw new AssertionError("no " + kind);
  }

  /** A level with a planet and its moon, and a wall. */
  private static LevelDocument made() {
    LevelDocument document = LevelDocument.create(DEFAULTS);
    document.apply(new Edit.Place(ObjectKind.BODY, 1000, 1000));
    ObjectId planet = last(document, ObjectKind.BODY);
    document.apply(new Edit.Place(ObjectKind.BODY, 1400, 1000));
    ObjectId moon = last(document, ObjectKind.BODY);
    String planetName = ((BodyDef) document.object(planet).def()).id();
    document.apply(
        new Edit.SetField(
            moon,
            "orbit",
            new net.force2dev.fysix2.format.api.OrbitDef(planetName, 0, 0, 400, 30, 0)));
    document.apply(
        new Edit.AddPolygon(
            ObjectKind.WALL,
            List.of(new Point(2000, 2000), new Point(2400, 2000), new Point(2400, 2200))));
    return document;
  }

  @Test
  @Krav("FX_R11.13")
  void aSelectionIsSavedAsABlockInItsOwnBoxAndReadBack() {
    LevelDocument document = made();
    ObjectId wall = last(document, ObjectKind.WALL);
    document.apply(new Edit.SetLevelField("description", "Banan blocket skärs ur"));
    document.apply(new Edit.SetLevelField("music", LevelDef.MUSIC_NONE));
    BlockDef block = document.block(List.of(wall), "Hörn");
    // Only what a block needs: its objects and its box; the rest is a new level's, not the
    // level's it was cut from.
    assertEquals(DEFAULTS.newLevel().description(), block.parts().description());
    assertEquals(DEFAULTS.newLevel().music(), block.parts().music());
    assertEquals(DEFAULTS.newLevel().waves(), block.parts().waves());
    assertEquals("Hörn", block.name());
    assertEquals(FormatVersion.BLOCK, block.formatVersion());
    assertEquals(1, block.parts().walls().size());
    assertEquals(List.of(), block.parts().bodies(), "only the selection");
    // The box round it, from (0, 0).
    assertEquals(400, block.parts().width(), 1e-9);
    assertEquals(200, block.parts().height(), 1e-9);
    assertEquals(
        List.of(new Point(0, 0), new Point(400, 0), new Point(400, 200)),
        block.parts().walls().get(0).points());
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    Formats.writeBlock(block, out);
    BlockDef read =
        Formats.readBlock(new ByteArrayInputStream(out.toByteArray()), "byggblock/horn.json");
    assertEquals(block, read);
    assertThrows(IllegalArgumentException.class, () -> document.block(List.of(), "tomt"));
  }

  @Test
  @Krav("FX_R11.13")
  void aBlockIsPutInAnotherLevelWithNamesOfItsOwnAndItsMoonCirclingItsOwnPlanet() {
    LevelDocument from = made();
    List<ObjectId> all =
        from.objects().stream().filter(o -> o.kind() != ObjectKind.SPAWN).map(o -> o.id()).toList();
    BlockDef block = from.block(all, "System");
    // Another level, which has a planet of the same name already.
    LevelDocument to = LevelDocument.create(DEFAULTS);
    to.apply(new Edit.Place(ObjectKind.BODY, 3000, 3000));
    LevelDef before = to.level();
    to.apply(new Edit.PlaceBlock(block, 1500, 1500));
    LevelDef after = to.level();
    assertEquals(3, after.bodies().size());
    assertEquals(1, after.walls().size());
    List<String> names = after.bodies().stream().map(BodyDef::id).toList();
    assertEquals(names.size(), names.stream().distinct().count(), "every name its own: " + names);
    // The moon circles the block's planet, not the one the level had.
    BodyDef moon = after.bodies().stream().filter(b -> b.orbit() != null).findFirst().orElseThrow();
    assertEquals(after.bodies().get(1).id(), moon.orbit().around());
    // Moved together: the middle of the block's box is where it was put.
    WallDef wall = after.walls().get(0);
    double dx = wall.points().get(0).x() - from.level().walls().get(0).points().get(0).x();
    double dy = wall.points().get(0).y() - from.level().walls().get(0).points().get(0).y();
    assertEquals(
        1500 - block.parts().width() / 2,
        after.bodies().get(1).x() - block.parts().bodies().get(0).x(),
        1e-9);
    assertEquals(dx, after.bodies().get(1).x() - from.level().bodies().get(0).x(), 1e-9);
    assertEquals(dy, after.bodies().get(1).y() - from.level().bodies().get(0).y(), 1e-9);
    // One step of undo takes the whole block away.
    to.undo();
    assertEquals(before, to.level());
    assertTrue(to.canRedo());
  }

  @Test
  @Krav("FX_R11.13")
  void aBlockPutTwiceGivesEachCopyNamesOfItsOwn() {
    LevelDocument from = made();
    BlockDef block = from.block(List.of(last(from, ObjectKind.WALL)), "Hörn");
    LevelDocument to = LevelDocument.create(DEFAULTS);
    to.apply(new Edit.PlaceBlock(block, 1000, 1000));
    to.apply(new Edit.PlaceBlock(block, 3000, 1000));
    List<String> names = to.level().walls().stream().map(WallDef::id).toList();
    assertEquals(2, names.size());
    assertTrue(!names.get(0).equals(names.get(1)), names.toString());
    // Saved, the level reads back with both.
    LevelDocument reopened = LevelDocument.open(to.file("två.json"), "två.json", DEFAULTS);
    assertEquals(to.level().walls(), reopened.level().walls());
    assertTrue(new String(to.file("två.json"), StandardCharsets.UTF_8).contains(names.get(1)));
  }
}
