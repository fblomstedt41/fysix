package net.force2dev.fysix2.clientcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.clientcore.api.DrawList;
import net.force2dev.fysix2.clientcore.api.HudBlock;
import net.force2dev.fysix2.clientcore.api.MenuScreen;
import net.force2dev.fysix2.clientcore.api.Palette;
import net.force2dev.fysix2.clientcore.internal.CameraState;
import net.force2dev.fysix2.clientcore.internal.Particles;
import net.force2dev.fysix2.clientcore.internal.SceneBuilder;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * Style B, "made for the glow" (docs/adr/0099, docs/adr/0100): its eight colours, the planets' soft
 * rim and the dashed edge of their pull, the display's colours and the art behind the main menu.
 */
class StyleTest {

  private static final int W = 1280;
  private static final int H = 720;

  @Test
  @Krav("FX_R14.19")
  void thePaletteIsStyleBsEightColours() {
    // The colours the customer chose with style B (docs/adr/0099).
    assertEquals(8, Palette.values().length, "no more than eight base colours");
    assertEquals(0x05040F, Palette.BACKGROUND.rgb(), "the ground");
    assertEquals(0x3399E0, Palette.SOLID.rgb(), "everything solid");
    assertEquals(0x59F2A6, Palette.MINT.rgb(), "player 1");
    assertEquals(0xFFDB40, Palette.YELLOW.rgb(), "player 2");
    assertEquals(0xF26B99, Palette.ROSE.rgb(), "player 3");
    assertEquals(0x7366FF, Palette.INDIGO.rgb(), "player 4");
    assertEquals(0xFF4C26, Palette.RED.rgb(), "enemies and warnings");
    assertEquals(0xEBF0FF, Palette.WHITE.rgb(), "shared things and text");
    assertEquals(0x33 / 255f, Palette.SOLID.red(), 1e-6f);
    assertEquals(0x99 / 255f, Palette.SOLID.green(), 1e-6f);
    assertEquals(0xE0 / 255f, Palette.SOLID.blue(), 1e-6f);
  }

  /** The ship above a planet of radius 300 and pull 2000, seen whole at a zoom of a fifth. */
  private static DrawList planetScene() {
    Simulation sim = ClientFixtures.simulation();
    return SceneBuilder.build(
        sim.view(), 0, new CameraState(99_000, 49_000, 0.2), new Particles(10, 1), ship(), W, H);
  }

  private static net.force2dev.fysix2.format.api.ShipDef ship() {
    return ClientFixtures.ship();
  }

  @Test
  void aPlanetHasASoftRimOfThreeFadingRingsAndADashedEdgeOfItsPull() {
    List<DrawList.Disc> outlines = new ArrayList<>();
    List<DrawList.Polyline> dashes = new ArrayList<>();
    for (DrawList.Shape shape : planetScene().shapes()) {
      if (shape instanceof DrawList.Disc disc && !disc.filled() && disc.colour() == Palette.SOLID) {
        outlines.add(disc);
      } else if (shape instanceof DrawList.Polyline line
          && !line.closed()
          && line.colour() == Palette.SOLID) {
        dashes.add(line);
      }
    }
    // The outline at full strength, then three rings outside it, each fainter than the last.
    assertEquals(4, outlines.size(), "the outline and three rings: " + outlines);
    assertEquals(300 * 0.2f, outlines.get(0).radius(), 1e-3f);
    assertEquals(1f, outlines.get(0).strength(), 0f);
    for (int k = 1; k < 4; k++) {
      assertTrue(outlines.get(k).radius() > outlines.get(k - 1).radius(), "outward");
      assertTrue(outlines.get(k).strength() < outlines.get(k - 1).strength(), "fainter");
      assertTrue(outlines.get(k).radius() < 300 * 0.2f + 12, "close to the outline");
    }
    // Where the pull ends: dashes on the circle of its reach, with gaps between them.
    assertTrue(dashes.size() >= 12, dashes.size() + " dashes");
    double arc = 0;
    for (DrawList.Polyline dash : dashes) {
      for (int i = 0; i < dash.size(); i++) {
        double r = Math.hypot(dash.x(i) - W / 2.0, dash.y(i) - H / 2.0);
        assertEquals(2000 * 0.2, r, 0.01, "on the edge of the pull");
      }
      for (int i = 1; i < dash.size(); i++) {
        arc += Math.hypot(dash.x(i) - dash.x(i - 1), dash.y(i) - dash.y(i - 1));
      }
    }
    double round = 2 * Math.PI * 2000 * 0.2;
    assertEquals(0.5, arc / round, 0.02, "the dashes cover half of the circle, the gaps the rest");
  }

  @Test
  @Krav("FX_R14.19")
  void planetsAndWallsShareTheColourOfWhatIsSolidAndDifferByShape() {
    boolean planet = false;
    boolean wall = false;
    for (DrawList.Shape shape : planetScene().shapes()) {
      if (shape instanceof DrawList.Disc disc && disc.strength() == 1f && !disc.filled()) {
        planet |= disc.colour() == Palette.SOLID;
      } else if (shape instanceof DrawList.Polyline line && line.closed() && line.size() == 3) {
        wall |= line.colour() == Palette.SOLID;
      }
    }
    assertTrue(planet && wall, "a planet's circle and a wall's outline, both solid blue");
  }

  @Test
  void theWorldsLinesAreAlittleHeavierThanAPixel() {
    assertEquals(1.6f, planetScene().lineWidth(), 1e-6f);
  }

  @Test
  void theDisplayNamesThePlayerInItsColourAndGivesTheNumbersInWhite() {
    HudBlock block = new HudBlock(Palette.ROSE, List.of("Spelare 3", "Skrov 100", "Liv 3"), 0);
    assertEquals(Palette.ROSE, block.lineColour(0));
    assertEquals(Palette.WHITE, block.lineColour(1));
    assertEquals(Palette.WHITE, block.lineColour(2));
  }

  @Test
  void theMainMenuHasLineArtBehindItToTheRightOfItsRowsAndNoOtherMenuHas() {
    GameSessionTest.Game game = new GameSessionTest.Game();
    MenuScreen main = game.session.menu(W, H);
    DrawList art = game.session.menuArt(W, H);
    assertFalse(art.shapes().isEmpty(), "art behind " + main.title());
    assertEquals(1.6f, art.lineWidth(), 1e-6f, "in the world's lines");
    float left = Float.MAX_VALUE;
    boolean planet = false;
    boolean ship = false;
    for (DrawList.Shape shape : art.shapes()) {
      switch (shape) {
        case DrawList.Disc disc -> {
          left = Math.min(left, disc.x() - disc.radius());
          planet |= disc.colour() == Palette.SOLID && !disc.filled();
        }
        case DrawList.Polyline line -> {
          ship |= line.colour() == Palette.MINT && line.closed();
          for (int i = 0; i < line.size(); i++) {
            left = Math.min(left, line.x(i));
          }
        }
        case DrawList.Dot dot -> left = Math.min(left, dot.x());
        // The main menu has nothing under it, so no backdrop (docs/adr/0103).
        case DrawList.Panel panel -> throw new AssertionError("a backdrop behind the main menu");
      }
    }
    assertTrue(planet && ship, "a planet and player 1's ship");
    // The rows' labels stand at the left; the art keeps to the right of the window's middle, but
    // for the faint edge of the planet's pull, which may pass behind them.
    float body = Float.MAX_VALUE;
    for (DrawList.Shape shape : art.shapes()) {
      if (!(shape instanceof DrawList.Polyline line && !line.closed())) {
        body = Math.min(body, leftOf(shape));
      }
    }
    assertTrue(body > W * 0.3f, "the art stands to the right: " + body);
    assertTrue(left < body, "only the dashed edge reaches farther left");
    game.press("Enter");
    assertTrue(game.session.menuArt(W, H).shapes().isEmpty(), "none behind the next menu");
  }

  private static float leftOf(DrawList.Shape shape) {
    return switch (shape) {
      case DrawList.Disc disc -> disc.x() - disc.radius();
      case DrawList.Dot dot -> dot.x();
      case DrawList.Panel panel -> panel.x();
      case DrawList.Polyline line -> {
        float x = Float.MAX_VALUE;
        for (int i = 0; i < line.size(); i++) {
          x = Math.min(x, line.x(i));
        }
        yield x;
      }
    };
  }
}
