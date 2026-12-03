package net.force2dev.fysix2.clientcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.force2dev.fysix2.clientcore.api.TextMetrics;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * The table of the results (FX_R13.02): each number stands under the heading of its column, as the
 * interface's font draws them, in both languages. The font's letters are not all one width, so a
 * row spaced by a count of characters drifts from its headings; the probe image of a mission's
 * results showed the flight time under "krascher" and the fuel under "flygtid".
 */
class ResultsTableTest {

  /** A space's width: a number is set to within one of its heading's right edge. */
  private static final int SPACE = TextMetrics.width(" ");

  /** Where each word of a line ends, in pixels from the line's start; words two spaces apart. */
  private static List<Integer> ends(String line) {
    List<Integer> ends = new ArrayList<>();
    int at = 0;
    while (at < line.length()) {
      while (at < line.length() && line.charAt(at) == ' ') {
        at++;
      }
      int end = line.indexOf("  ", at);
      end = end < 0 ? line.length() : end;
      if (end > at) {
        ends.add(TextMetrics.width(line.substring(0, end)));
      }
      at = end;
    }
    return ends;
  }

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
   * Asserts that a player's row of the results has each of its nine numbers end within a space of
   * where its column's heading ends.
   *
   * @param lines the results' lines
   * @param first what the first player's row begins with: the header is the line before it
   * @param player what the row to look at begins with
   */
  static void assertColumns(List<String> lines, String first, String player) {
    int header = -1;
    int at = -1;
    for (int l = 0; l + 1 < lines.size(); l++) {
      if (header < 0 && lines.get(l + 1).startsWith(first)) {
        header = l;
      }
      if (lines.get(l + 1).startsWith(player)) {
        at = l + 1;
      }
    }
    assertTrue(header >= 0 && at > header, "a row of " + player + " under the heading: " + lines);
    List<Integer> headings = ends(lines.get(header));
    assertEquals(9, headings.size(), "nine columns: " + lines.get(header));
    // The row: the player, and then the nine numbers, the flight time with its unit.
    String row = lines.get(at);
    String numbers = row.substring(player.length());
    List<Integer> cells = new ArrayList<>();
    java.util.regex.Matcher cell = java.util.regex.Pattern.compile("\\d+( s)?").matcher(numbers);
    while (cell.find()) {
      cells.add(TextMetrics.width(row.substring(0, player.length() + cell.end())));
    }
    assertEquals(9, cells.size(), "nine numbers: " + row);
    for (int c = 0; c < 9; c++) {
      assertTrue(
          Math.abs(cells.get(c) - headings.get(c)) <= SPACE,
          "column "
              + (c + 1)
              + " ends at "
              + cells.get(c)
              + ", its heading at "
              + headings.get(c)
              + ":\n"
              + lines.get(header)
              + "\n"
              + row);
    }
  }

  @Test
  @Krav("FX_R13.02")
  void eachNumberOfTheResultsStandsUnderItsColumnsHeadingInBothLanguages() {
    Map<String, byte[]> files = Map.of("missions/prov.json", MissionGameTest.wonAfterASecond());
    GameSessionTest.Game swedish =
        new GameSessionTest.Game(files, InputMapperTest.shipped(), System.getLogger("test"));
    wonMission(swedish, "Uppdrag", "Starta");
    assertColumns(swedish.menu().lines(), "Spelare 1", "Spelare 1");
    GameSessionTest.Game english =
        new GameSessionTest.Game(files, LanguageTest.speaking("en"), System.getLogger("test"));
    wonMission(english, "Mission", "Start");
    assertColumns(english.menu().lines(), "Player 1", "Player 1");
  }
}
