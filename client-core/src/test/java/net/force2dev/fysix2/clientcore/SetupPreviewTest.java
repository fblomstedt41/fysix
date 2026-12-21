package net.force2dev.fysix2.clientcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.force2dev.fysix2.clientcore.api.DrawList;
import net.force2dev.fysix2.clientcore.api.InterfaceDrawing;
import net.force2dev.fysix2.clientcore.api.Palette;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * Beside the setup's panels, a picture of what is chosen (docs/adr/0129): the level, as the map
 * draws it, and the class of a player's ship while that player's ship row is chosen.
 */
class SetupPreviewTest {

  private static final int WIDTH = 1280;
  private static final int HEIGHT = 720;

  private static GameSessionTest.Game setup() {
    GameSessionTest.Game game =
        new GameSessionTest.Game(Map.of(), InputMapperTest.shipped(), System.getLogger("test"));
    game.press("Enter");
    return game;
  }

  /** The picture's caption: a text in the headings' face that names it. */
  private static InterfaceDrawing.Text caption(InterfaceDrawing drawing, String name) {
    String caps = name.toUpperCase(Locale.ROOT);
    return drawing.texts().stream()
        .filter(t -> t.text().equals(caps))
        .reduce((a, b) -> b)
        .orElseThrow(() -> new AssertionError("no picture named " + caps + ": " + drawing.texts()));
  }

  /** The shapes under a caption, in its column: the picture's. */
  private static List<DrawList.Shape> under(
      InterfaceDrawing drawing, InterfaceDrawing.Text caption) {
    return drawing.shapes().stream()
        .flatMap(list -> list.shapes().stream())
        .filter(
            shape ->
                switch (shape) {
                  case DrawList.Disc disc ->
                      disc.y() < caption.bottom() && disc.x() > caption.left() - 20;
                  case DrawList.Polyline line ->
                      line.y(0) < caption.bottom() && line.x(0) > caption.left() - 20;
                  default -> false;
                })
        .toList();
  }

  @Test
  @Krav("FX_R16.16")
  void theSetupShowsThePictureOfTheLevelChosenWithItsBodies() {
    GameSessionTest.Game game = setup();
    String level = game.value("Bana");
    InterfaceDrawing drawing = game.session.menuDrawing(WIDTH, HEIGHT);
    InterfaceDrawing.Text caption = caption(drawing, level);
    long bodies =
        under(drawing, caption).stream()
            .filter(s -> s instanceof DrawList.Disc d && d.filled() && d.colour() == Palette.SOLID)
            .count();
    // Tvillingarna: two planets and a small moon.
    assertEquals("Tvillingarna", level);
    assertEquals(3, bodies, "the level's three bodies in the picture");
    // Another level, another picture.
    game.select("Bana");
    game.press("Right");
    String next = game.value("Bana");
    assertTrue(!next.equals(level), "another level: " + next);
    caption(game.session.menuDrawing(WIDTH, HEIGHT), next);
  }

  @Test
  @Krav("FX_R16.09")
  void inEnglishThePictureOfTheLevelIsNamedInEnglishAsItsRowIs() {
    GameSessionTest.Game game = setup();
    game.press("Escape");
    game.select("Inställningar");
    game.press("Enter");
    game.select("Språk");
    game.press("Right");
    game.press("Escape");
    game.press("Enter");
    assertEquals("The Twins", game.value("Level"));
    caption(game.session.menuDrawing(WIDTH, HEIGHT), "The Twins");
  }

  @Test
  @Krav("FX_R16.16")
  void whileAPlayersShipRowIsChosenThePictureIsThatShipsClassInThePlayersColour() {
    GameSessionTest.Game game = setup();
    game.select("skepp");
    String loadout = game.value("skepp");
    String shipClass = loadout.substring(0, loadout.indexOf(','));
    InterfaceDrawing drawing = game.session.menuDrawing(WIDTH, HEIGHT);
    InterfaceDrawing.Text caption = caption(drawing, shipClass);
    List<DrawList.Shape> outline =
        under(drawing, caption).stream()
            .filter(s -> s instanceof DrawList.Polyline line && line.closed() && line.size() > 4)
            .toList();
    assertTrue(!outline.isEmpty(), "the class's outline under " + caption.text());
    DrawList.Polyline ship = (DrawList.Polyline) outline.get(outline.size() - 1);
    assertEquals(caption(drawing, shipClass).colour(), Palette.SOLID);
    assertTrue(ship.colour() != Palette.SOLID, "in the player's colour: " + ship.colour());
    // Away from the ship row, the level again.
    game.select("Bana");
    caption(game.session.menuDrawing(WIDTH, HEIGHT), game.value("Bana"));
  }

  @Test
  @Krav("FX_R16.18")
  void wherePanelsDoNotFitSideBySideThereIsNoPictureAndTheMenuStillFits() {
    GameSessionTest.Game game = setup();
    InterfaceDrawing drawing = game.session.menuDrawing(1024, 640);
    assertEquals(List.of(), ScreenFit.faults(drawing, 1024, 640, 1.0));
  }
}
