package net.force2dev.fysix2.clientcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.force2dev.fysix2.clientcore.api.DrawList;
import net.force2dev.fysix2.clientcore.api.EditorSession;
import net.force2dev.fysix2.clientcore.api.GamePane;
import net.force2dev.fysix2.clientcore.api.HudBlock;
import net.force2dev.fysix2.clientcore.api.MenuScreen;
import net.force2dev.fysix2.clientcore.api.Palette;
import net.force2dev.fysix2.clientcore.api.ScreenLayout;
import net.force2dev.fysix2.clientcore.api.TextMetrics;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * Text drawn over the world stands on a backdrop that keeps it readable whatever is drawn under it
 * (FX_R16.20, docs/adr/0103): the pause and the results over a match, the players' displays and the
 * panel of a test play. Each line is measured where the painters place it ({@link ScreenLayout},
 * {@link TextMetrics}), and the backdrop must cover it and be drawn before it.
 */
class TextBackdropTest {

  /** How far above its top a line's letters may rise: the rings and dots of Å and Ö. */
  private static final float RISE = 4f;

  /** The contrast between text and what is under it that reads well (WCAG's 4.5 to 1). */
  private static final double READABLE = 4.5;

  /** A line's box: left, bottom, right, top. */
  private static float[] box(float left, float top, String text, float scale, float lineHeight) {
    return new float[] {
      left, top - lineHeight, left + TextMetrics.width(text) * scale, top + RISE * scale
    };
  }

  private static List<float[]> menuBoxes(MenuScreen menu, ScreenLayout.Menu at) {
    List<float[]> boxes = new ArrayList<>();
    float titleHeight = TextMetrics.LINE_HEIGHT * at.titleScale();
    boxes.add(box(at.left(), at.titleTop(), menu.title(), at.titleScale(), titleHeight));
    for (int r = 0; r < menu.rows().size(); r++) {
      boxes.add(
          box(
              at.left(),
              at.rowTop(r),
              "> " + menu.rows().get(r).label(),
              at.scale(),
              at.lineHeight()));
      boxes.add(
          box(
              at.valueLeft(),
              at.rowTop(r),
              menu.rows().get(r).value(),
              at.scale(),
              at.lineHeight()));
    }
    for (int l = 0; l < menu.lines().size(); l++) {
      float top = at.lineTop(menu.rows().size(), l);
      boxes.add(box(at.left(), top, menu.lines().get(l), at.scale(), at.lineHeight()));
    }
    for (int s = 0; s < menu.side().size(); s++) {
      boxes.add(box(at.sideLeft(), at.rowTop(s), menu.side().get(s), at.scale(), at.lineHeight()));
    }
    boxes.add(box(at.left(), at.helpTop(), menu.help(), at.scale(), at.lineHeight()));
    return boxes;
  }

  /** The text sizes measured: the standard, one between and the largest the settings offer. */
  private static final double[] SIZES = {1.0, 1.5, 2.0};

  private static List<float[]> hudBoxes(GamePane pane, double size) {
    ScreenLayout.Hud at = new ScreenLayout.Hud(pane.width(), pane.height(), size);
    List<float[]> boxes = new ArrayList<>();
    for (HudBlock block : pane.hud()) {
      float top = at.top(block.corner(), block.lines().size());
      for (String line : block.lines()) {
        if (!line.isEmpty()) {
          boxes.add(box(at.left(block.corner()), top, line, at.scale(), at.lineHeight()));
        }
        top -= at.lineHeight();
      }
    }
    return boxes;
  }

  private static List<DrawList.Panel> panels(DrawList list) {
    List<DrawList.Panel> panels = new ArrayList<>();
    for (DrawList.Shape shape : list.shapes()) {
      if (shape instanceof DrawList.Panel panel) {
        panels.add(panel);
      }
    }
    return panels;
  }

  private static boolean covers(DrawList.Panel panel, float[] box) {
    return panel.x() <= box[0]
        && panel.y() <= box[1]
        && panel.x() + panel.width() >= box[2]
        && panel.y() + panel.height() >= box[3];
  }

  /** What of the boxes no panel covers. */
  private static List<String> uncovered(List<DrawList.Panel> panels, List<float[]> boxes) {
    List<String> faults = new ArrayList<>();
    for (float[] box : boxes) {
      if (box[2] > box[0] && panels.stream().noneMatch(panel -> covers(panel, box))) {
        faults.add(java.util.Arrays.toString(box));
      }
    }
    return faults;
  }

  /** The relative luminance of a colour, as WCAG defines it. */
  private static double luminance(double red, double green, double blue) {
    return 0.2126 * linear(red) + 0.7152 * linear(green) + 0.0722 * linear(blue);
  }

  private static double linear(double channel) {
    return channel <= 0.03928 ? channel / 12.92 : Math.pow((channel + 0.055) / 1.055, 2.4);
  }

  /**
   * The contrast of the dimmest text the interface writes over the world, the key help at half
   * strength, with the backdrop laid over the brightest thing the world can draw, full white.
   */
  private static void readableOverWhite(DrawList.Panel panel) {
    assertEquals(Palette.BACKGROUND, panel.colour(), "the backdrop is the ground");
    double shipped =
        net.force2dev.fysix2.format.api.Formats.readTuning(
                new java.io.ByteArrayInputStream(ClientFixtures.asset("data/tuning.json")),
                "data/tuning.json")
            .value("backdrop.strength");
    assertEquals((float) shipped, panel.strength(), "as strong as the tuning's backdrop.strength");
    float a = panel.strength();
    double under =
        luminance(
            a * Palette.BACKGROUND.red() + (1 - a),
            a * Palette.BACKGROUND.green() + (1 - a),
            a * Palette.BACKGROUND.blue() + (1 - a));
    double r = 0.5 * Palette.WHITE.red() + 0.5 * (a * Palette.BACKGROUND.red() + (1 - a));
    double g = 0.5 * Palette.WHITE.green() + 0.5 * (a * Palette.BACKGROUND.green() + (1 - a));
    double b = 0.5 * Palette.WHITE.blue() + 0.5 * (a * Palette.BACKGROUND.blue() + (1 - a));
    double text = luminance(r, g, b);
    double contrast = (Math.max(text, under) + 0.05) / (Math.min(text, under) + 0.05);
    assertTrue(contrast >= READABLE, "the help over white on the backdrop: " + contrast);
  }

  private static GameSessionTest.Game missionWonAfterASecond(double size) {
    GameSessionTest.Game game =
        new GameSessionTest.Game(
            Map.of("missions/prov.json", MissionGameTest.wonAfterASecond()),
            LanguageTest.speaking("sv", size),
            System.getLogger("test"));
    game.press("Enter");
    game.select("Läge");
    for (int i = 0; i < 5 && !game.value("Läge").equals("Uppdrag"); i++) {
      game.press("Right");
    }
    game.select("Starta");
    game.press("Enter");
    game.press("Enter");
    return game;
  }

  @Test
  @Krav("FX_R16.20")
  void thePauseAndTheResultsOverTheWorldStandOnABackdropThatKeepsThemReadable() {
    for (double size : SIZES) {
      pauseAndResults(size);
    }
  }

  private static void pauseAndResults(double size) {
    GameSessionTest.Game game = missionWonAfterASecond(size);
    game.session.frame(GameSessionTest.FRAME);
    game.press("Escape");
    List<String> seen = new ArrayList<>();
    for (String screen : List.of("the pause", "the results")) {
      if (screen.equals("the results")) {
        game.press("Escape");
        game.playUntilResults(10);
      }
      assertTrue(game.session.matchVisible(), screen + " is shown over the match");
      for (int[] window : ScreenFit.WINDOWS) {
        MenuScreen menu = game.session.menu(window[0], window[1]);
        ScreenLayout.Menu at = new ScreenLayout.Menu(window[0], window[1], size);
        DrawList art = game.session.menuArt(window[0], window[1]);
        List<DrawList.Panel> panels = panels(art);
        assertFalse(panels.isEmpty(), screen + " has a backdrop");
        assertEquals(
            List.of(),
            uncovered(panels, menuBoxes(menu, at)),
            screen + " at " + size + ": text off the backdrop");
        panels.forEach(TextBackdropTest::readableOverWhite);
      }
      seen.add(screen);
    }
    assertEquals(2, seen.size());
  }

  @Test
  @Krav("FX_R16.20")
  void aMenuWithNothingUnderItHasNoBackdrop() {
    GameSessionTest.Game game = new GameSessionTest.Game();
    assertTrue(panels(game.session.menuArt(1280, 720)).isEmpty(), "the main menu");
    game.press("Enter");
    assertTrue(panels(game.session.menuArt(1280, 720)).isEmpty(), "the setup");
  }

  @Test
  @Krav("FX_R16.20")
  void everyDisplayOverTheWorldStandsOnABackdropDrawnBeforeTheRadar() {
    for (double size : SIZES) {
      displays(size);
    }
  }

  private static void displays(double size) {
    GameSessionTest.Game game = missionWonAfterASecond(size);
    game.session.frame(GameSessionTest.FRAME);
    for (int[] window : ScreenFit.WINDOWS) {
      for (GamePane pane : game.session.panes(window[0], window[1])) {
        List<DrawList.Panel> panels = panels(pane.overlay());
        assertFalse(panels.isEmpty(), "the display has a backdrop");
        assertEquals(
            List.of(),
            uncovered(panels, hudBoxes(pane, size)),
            "a line off its backdrop at " + size);
        // The backdrops come first, so that the radar and the arrows are drawn over them.
        for (int i = 0; i < panels.size(); i++) {
          assertTrue(pane.overlay().shapes().get(i) instanceof DrawList.Panel, "drawn first");
        }
        panels.forEach(TextBackdropTest::readableOverWhite);
      }
    }
  }

  @Test
  @Krav("FX_R16.20")
  void thePanelOfATestPlayStandsOnABackdrop() {
    GameSessionTest.Game game =
        new GameSessionTest.Game(
            GameSessionTest.shipped(),
            InputMapperTest.shipped(),
            System.getLogger("test"),
            new MemoryHome());
    game.select("Editor");
    game.press("Enter");
    EditorSession editor = game.session.editor();
    editor.open(editor.levels().indexOf("missions/budet.json (uppdrag)"));
    editor.command(EditorSession.Command.TEST_PLAY);
    game.session.frame(GameSessionTest.FRAME);
    assertTrue(game.session.matchVisible(), editor.status());
    GamePane pane = game.session.panes(1280, 720).get(0);
    assertTrue(pane.hud().stream().anyMatch(block -> block.corner() == 1), "the panel is shown");
    assertEquals(List.of(), uncovered(panels(pane.overlay()), hudBoxes(pane, 1.0)));
  }
}
