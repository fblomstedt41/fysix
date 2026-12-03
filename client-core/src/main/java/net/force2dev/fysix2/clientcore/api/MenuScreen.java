package net.force2dev.fysix2.clientcore.api;

import java.util.List;

/**
 * A menu as it is to be shown (FX_R16.04): a title, rows with one selected, lines of text under
 * them, lines of text beside them, and a line of key help.
 *
 * @param title the menu's title
 * @param rows the rows, top to bottom
 * @param selected the index of the selected row, or -1 when none can be chosen
 * @param lines text under the rows: results, a message, the keys held in the key tester
 * @param help the keys that work here, as they are set (FX_R02.07)
 * @param side text beside the rows, in a column to the right of their values, its first line level
 *     with the first row: the campaign of the mission chosen in the setup (docs/adr/0070)
 */
public record MenuScreen(
    String title,
    List<MenuRow> rows,
    int selected,
    List<String> lines,
    String help,
    List<String> side) {

  /** Copies the lists. */
  public MenuScreen {
    rows = List.copyOf(rows);
    lines = List.copyOf(lines);
    side = List.copyOf(side);
  }

  /**
   * A menu with no text beside its rows.
   *
   * @param title the menu's title
   * @param rows the rows, top to bottom
   * @param selected the index of the selected row, or -1 when none can be chosen
   * @param lines text under the rows
   * @param help the keys that work here
   */
  public MenuScreen(
      String title, List<MenuRow> rows, int selected, List<String> lines, String help) {
    this(title, rows, selected, lines, help, List.of());
  }
}
