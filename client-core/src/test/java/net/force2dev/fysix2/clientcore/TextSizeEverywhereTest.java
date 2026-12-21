package net.force2dev.fysix2.clientcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.force2dev.fysix2.clientcore.api.Control;
import net.force2dev.fysix2.clientcore.api.EditorSession;
import net.force2dev.fysix2.clientcore.api.InterfaceDrawing;
import net.force2dev.fysix2.clientcore.api.LabSession;
import net.force2dev.fysix2.clientcore.api.ScreenLayout;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * The text size of the settings holds beyond the menus and the displays (FX_R16.15): in the
 * editor's panel, which grows with its text, and in the flight lab, whose text is drawn at the size
 * as large as the window holds it. How the editor's widgets lay the larger font out is libGDX's and
 * shows only in the window.
 */
class TextSizeEverywhereTest {

  private static final double FRAME = 1.0 / 60;

  /** The editor opened from the main menu, with the settings at a text size. */
  private static EditorSession editor(double textScale) {
    GameSessionTest.Game game =
        new GameSessionTest.Game(
            Map.of(), LanguageTest.speaking("sv", textScale), System.getLogger("test"));
    game.select(ClientFixtures.texts("sv").get("main.editor"));
    game.press("Enter");
    EditorSession editor = game.session.editor();
    assertTrue(editor != null, "the editor is open");
    return editor;
  }

  @Test
  @Krav("FX_R16.15")
  void theEditorsPanelDrawsItsTextAtTheSettingsSizeAndGrowsWithIt() {
    assertEquals(1.0, editor(1.0).textScale(), 1e-9);
    assertEquals(1.25, editor(1.25).textScale(), 1e-9);
    assertEquals(0.75, editor(0.75).textScale(), 1e-9);
    // The panel grows with its text, so its rows fit as at the standard size (EditorPanelFitTest).
    for (double size : new double[] {0.75, 1.0, 1.25, 1.5}) {
      assertEquals(
          ScreenLayout.EDITOR_PANEL_WIDTH * size,
          ScreenLayout.editorPanelWidth(size),
          0.5,
          "" + size);
    }
    // Up to a size that leaves the canvas more than half of the smallest window.
    double largest = editor(2.0).textScale();
    assertTrue(largest > 1.25 && largest < 2.0, "the largest size kept: " + largest);
    assertTrue(
        ScreenLayout.SMALLEST_WIDTH - ScreenLayout.editorPanelWidth(2.0)
            > ScreenLayout.SMALLEST_WIDTH / 2.5,
        "the canvas's room in the smallest window");
  }

  /** The flight lab on the shipped files, at a text size. */
  private static LabSession lab(double textScale) {
    LabSession lab =
        LabSession.open(
            path -> {
              try {
                return Files.readAllBytes(
                    Path.of(System.getProperty("fysix.assets")).resolve(path));
              } catch (IOException e) {
                throw new UncheckedIOException(e);
              }
            },
            new LabSession.Environment(
                "test-build",
                System::nanoTime,
                System.getLogger("test"),
                f -> {},
                "sv",
                textScale));
    for (int i = 0; i < 30; i++) {
      lab.frame(FRAME);
    }
    return lab;
  }

  private static void press(LabSession lab, Control control) {
    lab.controls().set(control, true);
    lab.frame(FRAME);
    lab.controls().set(control, false);
    lab.frame(FRAME);
  }

  /** What of a drawing passes the window's edges or lies over another text. */
  private static List<String> faults(InterfaceDrawing drawing, int width, int height) {
    List<String> faults = new ArrayList<>();
    List<InterfaceDrawing.Text> texts = drawing.texts();
    for (InterfaceDrawing.Text text : texts) {
      if (text.left() < 0 || text.right() > width || text.bottom() < 0 || text.top() > height) {
        faults.add("\"" + text.text() + "\" passes an edge");
      }
    }
    for (int i = 0; i < texts.size(); i++) {
      for (int j = i + 1; j < texts.size(); j++) {
        InterfaceDrawing.Text a = texts.get(i);
        InterfaceDrawing.Text b = texts.get(j);
        if (a.left() < b.right()
            && b.left() < a.right()
            && a.bottom() < b.top()
            && b.bottom() < a.top()) {
          faults.add("\"" + a.text() + "\" and \"" + b.text() + "\" overlap");
        }
      }
    }
    return faults;
  }

  @Test
  @Krav("FX_R16.15")
  void theFlightLabDrawsItsTextAtTheSettingsSizeAsLargeAsTheWindowHoldsIt() {
    InterfaceDrawing standard = lab(1.0).drawing(1280, 720);
    InterfaceDrawing larger = lab(1.5).drawing(1280, 720);
    assertFalse(standard.texts().isEmpty());
    assertEquals(1f, standard.texts().get(0).scale(), 1e-6, "the standard size, as before");
    assertEquals(1.25f, lab(1.25).drawing(1920, 1080).texts().get(0).scale() / 1.5f, 1e-6);
    // At 150 % the help's line fills the window's width a little before the size is reached.
    float grown = larger.texts().get(0).scale();
    assertTrue(grown > 1.3f && grown <= 1.5f, "grown with the setting: " + grown);
    assertEquals(standard.texts().size(), larger.texts().size(), "the same lines at either size");
    // With the tuning panel open, at every size, in the window the game opens with and the
    // smallest: every line inside the window and none over another.
    for (double size : new double[] {0.75, 1.0, 1.5, 2.0}) {
      LabSession lab = lab(size);
      for (boolean open : new boolean[] {false, true}) {
        if (open) {
          press(lab, Control.PANEL_TOGGLE);
        }
        for (int[] window : new int[][] {{1280, 720}, {1024, 640}}) {
          InterfaceDrawing drawing = lab.drawing(window[0], window[1]);
          assertTrue(drawing.texts().size() > 3, "the lab's lines");
          assertEquals(
              List.of(),
              faults(drawing, window[0], window[1]),
              size + " " + window[0] + "x" + window[1] + (open ? " with the panel" : ""));
          float drawn = drawing.texts().get(0).scale();
          assertTrue(
              drawn <= ScreenLayout.scale(window[1], size) + 1e-6, "never larger than the setting");
          assertTrue(drawn > 0.5f, "still readable: " + drawn);
        }
      }
    }
  }
}
