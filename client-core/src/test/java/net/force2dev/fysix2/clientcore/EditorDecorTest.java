package net.force2dev.fysix2.clientcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import net.force2dev.fysix2.clientcore.api.DrawList;
import net.force2dev.fysix2.clientcore.api.EditorSession;
import net.force2dev.fysix2.clientcore.api.EditorSession.Tool;
import net.force2dev.fysix2.clientcore.api.Palette;
import net.force2dev.fysix2.format.api.DecorDef;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * Decor drawn in the editor's window in layers behind and in front of the play field (FX_R11.18,
 * docs/adr/0106): a tool for each side, drawn point by point as a path is, its fields in the
 * property panel, undone with the editor's undo, and shown on the canvas where it stands with the
 * camera at the field's middle, behind or over everything of the field.
 */
class EditorDecorTest {

  private static EditorSession.Button tool(EditorSession editor, Tool tool) {
    return editor.tools().get(List.of(Tool.values()).indexOf(tool));
  }

  /** The index on the canvas of the first line in a colour at a strength, or -1. */
  private static int line(EditorSession editor, Palette colour, float strength) {
    List<DrawList.Shape> shapes = editor.canvas(EditorHand.WIDTH, EditorHand.HEIGHT).shapes();
    for (int i = 0; i < shapes.size(); i++) {
      if (shapes.get(i) instanceof DrawList.Polyline line
          && line.colour() == colour
          && line.strength() == strength) {
        return i;
      }
    }
    return -1;
  }

  /** The index on the canvas of the last line in a colour at full strength. */
  private static int lastFull(EditorSession editor, Palette colour) {
    List<DrawList.Shape> shapes = editor.canvas(EditorHand.WIDTH, EditorHand.HEIGHT).shapes();
    int found = -1;
    for (int i = 0; i < shapes.size(); i++) {
      if (shapes.get(i) instanceof DrawList.Polyline line
          && line.colour() == colour
          && line.strength() == 1f) {
        found = i;
      }
    }
    return found;
  }

  @Test
  @Krav("FX_R11.18")
  void decorIsDrawnBehindAndInFrontOfTheFieldEditedInThePanelAndUndone() {
    EditorSession editor = EditorSessionTest.inEditor().session.editor();
    EditorHand hand = new EditorHand(editor);
    // A wall, to see the decor behind and in front of it.
    hand.key("W");
    hand.click(1500, 1500);
    hand.click(2500, 1500);
    hand.click(2500, 2500);
    hand.click(1500, 1500);
    assertEquals(1, editor.level().walls().size());
    hand.key("8");
    assertTrue(tool(editor, Tool.DECOR_BACK).active(), "8 takes the decor behind the field");
    assertEquals("Dekor bakom", tool(editor, Tool.DECOR_BACK).label());
    hand.click(1000, 1000);
    hand.key("Enter");
    assertEquals("Dekor behöver minst två punkter.", editor.status());
    hand.click(2000, 1000);
    hand.click(2000, 2000);
    hand.click(1000, 1000);
    DecorDef back = editor.level().decor().get(0);
    assertEquals(DecorDef.BACK, back.layer());
    assertTrue(back.closed(), "closed at its first point");
    assertEquals(
        List.of(new Point(1000, 1000), new Point(2000, 1000), new Point(2000, 2000)),
        back.points());
    assertEquals("Egenskaper: dekor-1 (dekor)", editor.propertiesTitle());
    // The front, with its own key; Enter ends it open.
    hand.key("9");
    assertTrue(tool(editor, Tool.DECOR_FRONT).active());
    assertEquals("Dekor framför", tool(editor, Tool.DECOR_FRONT).label());
    hand.click(500, 3000);
    hand.click(3500, 3200);
    hand.key("Enter");
    DecorDef front = editor.level().decor().get(1);
    assertEquals(DecorDef.FRONT, front.layer());
    assertFalse(front.closed());
    assertEquals(
        "2 punkter", EditorSessionTest.row(editor, "points").value(), "points, as a path's");
    // Its fields in the panel: the layer and colour among the format's words.
    EditorSession.PropertyRow layer = EditorSessionTest.row(editor, "layer");
    assertEquals(EditorSession.Kind.CHOICE, layer.kind());
    assertEquals(List.of("bakom", "framför"), layer.choices());
    assertEquals(List.of("vit", "fast blå"), EditorSessionTest.row(editor, "colour").choices());
    editor.choose("colour", 1);
    assertEquals(DecorDef.SOLID, editor.level().decor().get(1).colour());
    // On the canvas: behind, under the walls; in front, over them; neither as strong as a wall.
    float backStrength = (float) back.strength();
    int under = line(editor, Palette.WHITE, backStrength);
    int over = line(editor, Palette.SOLID, (float) front.strength());
    int wall = lastFull(editor, Palette.SOLID);
    assertTrue(under >= 0 && over >= 0 && wall >= 0, under + " " + over + " " + wall);
    assertTrue(under < wall, "behind the field, under the walls");
    assertTrue(over > wall, "in front of the field, over the walls");
    // Undone: the colour, then the front decor, then the back.
    editor.command(EditorSession.Command.UNDO);
    assertEquals(DecorDef.WHITE, editor.level().decor().get(1).colour());
    editor.command(EditorSession.Command.UNDO);
    editor.command(EditorSession.Command.UNDO);
    assertEquals(List.of(), editor.level().decor());
    assertEquals(1, editor.level().walls().size(), "the wall stays");
  }
}
