package net.force2dev.fysix2.clientcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.force2dev.fysix2.clientcore.api.DrawList;
import net.force2dev.fysix2.clientcore.api.InterfaceDrawing;
import net.force2dev.fysix2.clientcore.api.MenuScreen;
import net.force2dev.fysix2.clientcore.api.Palette;
import net.force2dev.fysix2.clientcore.api.TextMetrics;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * The menus in the cockpit look the customer chose on 2026-12-20 (docs/adr/0123, docs/adr/0125):
 * the title and the rows in the headings' face, the text and the help's words in the body's; the
 * selected row in a lit band, a setting's value between arrows; the setup's players each on a card
 * of their own and the start as a button; the settings in groups with their names.
 */
class MenuLookTest {

  private static final int WIDTH = 1280;
  private static final int HEIGHT = 720;

  private static InterfaceDrawing drawing(GameSessionTest.Game game) {
    return game.session.menuDrawing(WIDTH, HEIGHT);
  }

  private static InterfaceDrawing.Text text(InterfaceDrawing drawing, String text) {
    List<InterfaceDrawing.Text> found = new ArrayList<>();
    for (InterfaceDrawing.Text t : drawing.texts()) {
      if (t.text().equals(text)) {
        found.add(t);
      }
    }
    assertEquals(1, found.size(), "one text " + text + " in " + texts(drawing));
    return found.get(0);
  }

  private static List<String> texts(InterfaceDrawing drawing) {
    return drawing.texts().stream().map(InterfaceDrawing.Text::text).toList();
  }

  private static String caps(String text) {
    return text.toUpperCase(Locale.ROOT);
  }

  private static List<DrawList.Shape> shapes(InterfaceDrawing drawing) {
    List<DrawList.Shape> shapes = new ArrayList<>();
    drawing.shapes().forEach(list -> shapes.addAll(list.shapes()));
    return shapes;
  }

  /** The yellow fills under a text's middle: the lit band of the selected row. */
  private static long litUnder(InterfaceDrawing drawing, InterfaceDrawing.Text text) {
    float x = text.left() + 1;
    float y = text.top() - 5 * text.scale();
    return shapes(drawing).stream()
        .filter(shape -> shape instanceof DrawList.Panel)
        .map(shape -> (DrawList.Panel) shape)
        .filter(p -> p.colour() == Palette.YELLOW)
        .filter(p -> p.x() <= x && x <= p.x() + p.width() && p.y() <= y && y <= p.y() + p.height())
        .count();
  }

  /** The yellow arrows level with a text, to its left and right. */
  private static int arrowsBeside(InterfaceDrawing drawing, InterfaceDrawing.Text text) {
    int arrows = 0;
    for (DrawList.Shape shape : shapes(drawing)) {
      if (shape instanceof DrawList.Polyline line
          && line.colour() == Palette.YELLOW
          && line.closed()
          && line.size() == 3) {
        float y = line.y(0);
        float x = line.x(0);
        boolean level = Math.abs(y - (text.top() - 5.5f * text.scale())) < 4 * text.scale();
        boolean beside = x < text.left() || x > text.right();
        boolean near = x > text.left() - 30 * text.scale() && x < text.right() + 30 * text.scale();
        arrows += level && beside && near ? 1 : 0;
      }
    }
    return arrows;
  }

  @Test
  @Krav({"FX_R16.16", "FX_R16.17"})
  void theTitleAndTheRowsAreInTheHeadingsFaceAndTheTextAndTheHelpInTheBodys() {
    GameSessionTest.Game game = new GameSessionTest.Game();
    InterfaceDrawing main = drawing(game);
    MenuScreen menu = game.menu();
    InterfaceDrawing.Text title = text(main, caps(menu.title()));
    assertEquals(TextMetrics.Face.HEADING, title.face());
    assertTrue(title.scale() > text(main, caps(menu.rows().get(0).label())).scale());
    for (var row : menu.rows()) {
      assertEquals(TextMetrics.Face.HEADING, text(main, caps(row.label())).face(), row.label());
    }
    // The key help: each key in the headings' face, what it does in the body's.
    assertEquals(TextMetrics.Face.HEADING, text(main, "ENTER").face());
    assertEquals(TextMetrics.Face.BODY, text(main, "välj").face());
    // The level's description under the setup's match is in the body's face.
    game.press("Enter");
    InterfaceDrawing setup = drawing(game);
    assertTrue(
        setup.texts().stream()
            .anyMatch(t -> t.face() == TextMetrics.Face.BODY && t.text().contains("planet")),
        texts(setup).toString());
  }

  @Test
  @Krav("FX_R16.16")
  void theSelectedRowStandsInALitBandAndASettingsValueBetweenArrows() {
    GameSessionTest.Game game = new GameSessionTest.Game();
    InterfaceDrawing main = drawing(game);
    assertTrue(litUnder(main, text(main, "SPELA")) > 0, "the selected row is lit");
    assertEquals(0, litUnder(main, text(main, "TURNERING")), "the others are not");
    assertEquals(
        0, arrowsBeside(main, text(main, "SPELA")), "a row to choose has no arrows: no value");
    game.press("Enter");
    InterfaceDrawing setup = drawing(game);
    assertEquals(2, arrowsBeside(setup, text(setup, "Duell")), "the mode is changed with arrows");
    assertEquals(0, arrowsBeside(setup, text(setup, "Tvillingarna")), "only the selected row's");
    game.press("Down");
    setup = drawing(game);
    assertEquals(2, arrowsBeside(setup, text(setup, "Tvillingarna")));
    assertTrue(litUnder(setup, text(setup, "BANA")) > 0);
    assertEquals(0, litUnder(setup, text(setup, "LÄGE")));
  }

  @Test
  @Krav("FX_R16.16")
  void everyRowThatLeftAndRightChangeHasItsArrowsInTheTournamentsSetupAsInTheDuels() {
    GameSessionTest.Game game = new GameSessionTest.Game();
    game.select("Turnering");
    game.press("Enter");
    MenuScreen menu = game.menu();
    for (int r = 0; r < menu.rows().size() - 1; r++) {
      InterfaceDrawing setup = drawing(game);
      String value = game.menu().rows().get(game.menu().selected()).value();
      // Of the texts like it, the one in the lit band: the chosen row's.
      InterfaceDrawing.Text chosen =
          setup.texts().stream()
              .filter(t -> t.text().equals(value))
              .filter(t -> litUnder(drawing(game), t) > 0)
              .findFirst()
              .orElseThrow();
      assertEquals(2, arrowsBeside(setup, chosen), "row " + r + ": " + value);
      game.press("Down");
    }
  }

  @Test
  @Krav({"FX_R16.16", "FX_R16.04"})
  void theSetupShowsTheMatchAndEachPlayerOnACardOfTheirOwnAndTheStartAsAButton() {
    GameSessionTest.Game game = new GameSessionTest.Game();
    game.press("Enter");
    InterfaceDrawing setup = drawing(game);
    // The match's card has its caption; each player's card is headed by the player's row.
    InterfaceDrawing.Text match = text(setup, "MATCH");
    InterfaceDrawing.Text mode = text(setup, "LÄGE");
    assertTrue(mode.top() < match.top() && Math.abs(mode.left() - match.left()) < 40);
    List<InterfaceDrawing.Text> players = new ArrayList<>();
    for (int p = 1; p <= 4; p++) {
      players.add(text(setup, "SPELARE " + p));
    }
    // The cards stand beside the match's, in two columns.
    for (InterfaceDrawing.Text player : players) {
      assertTrue(player.left() > match.left() + 300, player.text() + " beside the match");
    }
    assertTrue(players.get(1).left() > players.get(0).left() + 200, "player 2 beside player 1");
    assertTrue(players.get(2).top() < players.get(0).top(), "player 3 under player 1");
    // A player's card shows the player's lives, ship and bombs; an empty place shows none.
    long lives = setup.texts().stream().filter(t -> t.text().equals("LIV")).count();
    long seated =
        game.menu().rows().stream()
            .filter(row -> row.label().startsWith("Spelare") && !row.value().equals("ingen"))
            .count();
    assertEquals(seated, lives, "a row of lives on each card of a player who plays");
    // The start is a button at the foot of the first column, larger than the rows.
    InterfaceDrawing.Text start = text(setup, "STARTA");
    assertTrue(start.scale() > mode.scale());
    assertTrue(start.top() < 200, "at the foot: " + start.top());
    assertTrue(Math.abs(start.left() - match.left()) < 200, "in the first column");
  }

  @Test
  @Krav({"FX_R16.16", "FX_R16.06"})
  void theSettingsStandInGroupsEachWithItsName() {
    GameSessionTest.Game game = new GameSessionTest.Game();
    game.select("Inställningar");
    game.press("Enter");
    MenuScreen menu = game.menu();
    assertEquals(28, menu.rows().size(), "every row shown at once");
    InterfaceDrawing settings = drawing(game);
    for (String group : List.of("LJUD", "BILD", "KAMERA", "SPEL", "STYRNING")) {
      InterfaceDrawing.Text caption = text(settings, group);
      assertEquals(TextMetrics.Face.HEADING, caption.face());
      assertEquals(Palette.SOLID, caption.colour());
    }
    // Each row stands under its group's name, in its column.
    InterfaceDrawing.Text sound = text(settings, "LJUD");
    InterfaceDrawing.Text all = text(settings, "LJUD: ALLT");
    assertTrue(all.top() < sound.top() && Math.abs(all.left() - sound.left()) < 40);
    InterfaceDrawing.Text picture = text(settings, "BILD");
    assertFalse(
        Math.abs(picture.left() - sound.left()) < 1 && Math.abs(picture.top() - sound.top()) < 1);
    assertTrue(text(settings, "TILLBAKA").top() < 200, "the way back at the foot");
  }
}
