package net.force2dev.fysix2.clientcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.force2dev.fysix2.clientcore.api.InterfaceDrawing;
import net.force2dev.fysix2.clientcore.api.MenuScreen;
import net.force2dev.fysix2.clientcore.internal.MenuLooks;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * The table of the results (FX_R13.02): each number stands under the heading of its column, as the
 * game draws them, in both languages. The table is drawn in columns (docs/adr/0128); before, it was
 * lined up with spaces, and a row spaced by a count of characters drifted from its headings.
 */
class ResultsTableTest {

  private static void wonMission(GameSessionTest.Game game, String mode, String start) {
    game.press("Enter");
    for (int i = 0; i < 5 && !game.menu().rows().get(0).value().equals(mode); i++) {
      game.press("Right");
    }
    assertEquals(mode, game.menu().rows().get(0).value());
    game.select(start);
    game.press("Enter");
    game.press("Enter");
    game.playUntilResults(10);
  }

  /**
   * Asserts that a player's row of the results, as the game draws the menu (docs/adr/0128), has
   * nine numbers, each with its right edge where its column's heading has its own, to within half a
   * pixel: the table is drawn in columns, not lined up with spaces.
   *
   * @param menu the results
   * @param player the name the row begins with
   */
  static void assertColumns(MenuScreen menu, String player) {
    List<InterfaceDrawing.Text> texts = MenuLooks.draw(menu, 1280, 720, 1.0).texts();
    InterfaceDrawing.Text name =
        texts.stream()
            .filter(t -> t.text().equals(player))
            .findFirst()
            .orElseThrow(() -> new AssertionError("no cell " + player + " in " + texts));
    List<InterfaceDrawing.Text> cells = row(texts, name.top(), name.right());
    assertEquals(9, cells.size(), "nine numbers beside " + player + ": " + cells);
    // The heading: the nearest row above with as many texts, right of the names.
    float top = Float.MAX_VALUE;
    for (InterfaceDrawing.Text t : texts) {
      if (t.top() > name.top() && t.top() < top && row(texts, t.top(), name.right()).size() == 9) {
        top = t.top();
      }
    }
    List<InterfaceDrawing.Text> headings = row(texts, top, name.right());
    assertEquals(9, headings.size(), "nine headings over " + player + ": " + texts);
    for (int c = 0; c < 9; c++) {
      assertTrue(
          Math.abs(cells.get(c).right() - headings.get(c).right()) <= 0.5f,
          "column "
              + (c + 1)
              + ": "
              + cells.get(c).text()
              + " ends at "
              + cells.get(c).right()
              + ", its heading "
              + headings.get(c).text()
              + " at "
              + headings.get(c).right());
    }
  }

  /** The texts on a line at a top, right of an x, left to right. */
  private static List<InterfaceDrawing.Text> row(
      List<InterfaceDrawing.Text> texts, float top, float right) {
    List<InterfaceDrawing.Text> row = new ArrayList<>();
    for (InterfaceDrawing.Text t : texts) {
      if (Math.abs(t.top() - top) < 0.5f && t.left() >= right) {
        row.add(t);
      }
    }
    row.sort((a, b) -> Float.compare(a.left(), b.left()));
    return row;
  }

  @Test
  @Krav("FX_R13.02")
  void eachNumberOfTheResultsStandsUnderItsColumnsHeadingInBothLanguages() {
    Map<String, byte[]> files = Map.of("missions/prov.json", MissionGameTest.wonAfterASecond());
    GameSessionTest.Game swedish =
        new GameSessionTest.Game(files, InputMapperTest.shipped(), System.getLogger("test"));
    wonMission(swedish, "Uppdrag", "Starta");
    assertColumns(swedish.menu(), "Spelare 1");
    GameSessionTest.Game english =
        new GameSessionTest.Game(files, LanguageTest.speaking("en"), System.getLogger("test"));
    wonMission(english, "Mission", "Start");
    assertColumns(english.menu(), "Player 1");
  }
}
