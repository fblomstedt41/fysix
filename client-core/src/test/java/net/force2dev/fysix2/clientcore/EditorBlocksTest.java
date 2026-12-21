package net.force2dev.fysix2.clientcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.util.List;
import java.util.Map;
import net.force2dev.fysix2.clientcore.api.EditorSession;
import net.force2dev.fysix2.clientcore.api.EditorSession.Tool;
import net.force2dev.fysix2.format.api.BlockDef;
import net.force2dev.fysix2.format.api.Formats;
import net.force2dev.fysix2.format.api.WallDef;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * Building blocks in the editor's window (FX_R11.13, docs/adr/0106): the chosen objects saved as a
 * block among the player's own files, listed by the block tool in the next level and in the next
 * run, and put in with a click.
 */
class EditorBlocksTest {

  private static EditorSession.Button tool(EditorSession editor, Tool tool) {
    return editor.tools().get(List.of(Tool.values()).indexOf(tool));
  }

  private static void wall(EditorHand hand, double x, double y) {
    hand.key("W");
    hand.click(x, y);
    hand.click(x + 400, y);
    hand.click(x + 400, y + 300);
    hand.click(x, y);
  }

  @Test
  @Krav("FX_R11.13")
  void theChosenObjectsAreSavedAsABlockAndPutInAnotherLevelWithAClick() {
    MemoryHome home = new MemoryHome();
    GameSessionTest.Game game =
        new GameSessionTest.Game(Map.of(), null, System.getLogger("test"), home);
    game.select("Editor");
    game.press("Enter");
    EditorSession editor = game.session.editor();
    EditorHand hand = new EditorHand(editor);
    wall(hand, 1000, 1000);
    wall(hand, 1600, 1000);
    assertEquals(2, editor.level().walls().size());
    // Nothing chosen: the block tool says what to do.
    hand.key("Escape");
    hand.key("Escape");
    hand.key("0");
    assertTrue(tool(editor, Tool.BLOCK).active(), "0 takes the block tool");
    assertEquals("Byggblock", tool(editor, Tool.BLOCK).label());
    assertEquals("inga sparade än", EditorSessionTest.row(editor, "block").value());
    editor.choose("blockSave", 0);
    assertTrue(editor.status().startsWith("Välj först"), editor.status());
    // Both walls chosen with a box, then saved under a name.
    hand.key("V");
    hand.drag(900, 900, 2100, 1400);
    assertEquals("2 föremål valda", editor.propertiesTitle());
    hand.key("0");
    editor.enter("blockName", "Två väggar");
    editor.choose("blockSave", 0);
    assertEquals("Byggblocket Två väggar är sparat i byggblock/två-väggar.json.", editor.status());
    BlockDef saved =
        Formats.readBlock(
            new ByteArrayInputStream(home.files.get("byggblock/två-väggar.json")), "saved");
    assertEquals(2, saved.parts().walls().size());
    // A new level, and the next run, list it; a click puts it in.
    editor.command(EditorSession.Command.NEW);
    GameSessionTest.Game next =
        new GameSessionTest.Game(Map.of(), null, System.getLogger("test"), home);
    next.select("Editor");
    next.press("Enter");
    EditorSession fresh = next.session.editor();
    EditorHand freshHand = new EditorHand(fresh);
    freshHand.key("0");
    EditorSession.PropertyRow listed = EditorSessionTest.row(fresh, "block");
    assertEquals(List.of("Två väggar"), listed.choices());
    freshHand.click(3000, 3000);
    assertEquals("Välj ett byggblock i panelen först.", fresh.status());
    fresh.choose("block", 0);
    freshHand.click(3000, 3000);
    assertEquals("Byggblocket Två väggar är lagt.", fresh.status());
    List<WallDef> walls = fresh.level().walls();
    assertEquals(2, walls.size());
    // The block's middle where it was clicked; the two walls 600 e apart as they were.
    double left =
        walls.stream()
            .flatMap(w -> w.points().stream())
            .mapToDouble(p -> p.x())
            .min()
            .orElseThrow();
    double right =
        walls.stream()
            .flatMap(w -> w.points().stream())
            .mapToDouble(p -> p.x())
            .max()
            .orElseThrow();
    assertEquals(3000, (left + right) / 2, 1e-6);
    assertEquals(1000, right - left, 1e-6);
    // Undone in one step.
    fresh.command(EditorSession.Command.UNDO);
    assertEquals(List.of(), fresh.level().walls());
    assertNotNull(home.files.get("byggblock/två-väggar.json"));
  }

  @Test
  @Krav("FX_R11.13")
  void theBlocksAreReadWhenTheToolIsTakenAndAfterASaveNotEachTimeThePanelIsShown() {
    MemoryHome home = new MemoryHome();
    GameSessionTest.Game game =
        new GameSessionTest.Game(Map.of(), null, System.getLogger("test"), home);
    game.select("Editor");
    game.press("Enter");
    EditorSession editor = game.session.editor();
    EditorHand hand = new EditorHand(editor);
    wall(hand, 1000, 1000);
    hand.key("Escape");
    hand.key("V");
    hand.drag(900, 900, 1500, 1400);
    hand.key("0");
    editor.enter("blockName", "Vägg");
    editor.choose("blockSave", 0);
    editor.enter("blockName", "Vägg två");
    editor.choose("blockSave", 0);
    // Shown in many frames, the panel reads no file again.
    home.read.clear();
    for (int frame = 0; frame < 60; frame++) {
      editor.properties();
      editor.propertiesTitle();
    }
    assertEquals(List.of(), home.read, "no block file read while the panel is shown");
    assertEquals(
        List.of("Vägg två", "Vägg"),
        EditorSessionTest.row(editor, "block").choices(),
        "in the order of their files, vägg-två.json before vägg.json");
    // Taking the tool again reads each block once.
    hand.key("V");
    hand.key("0");
    long blocks = home.read.stream().filter(name -> name.startsWith("byggblock/")).count();
    assertEquals(2, blocks, home.read.toString());
  }
}
