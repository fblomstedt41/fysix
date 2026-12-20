package net.force2dev.fysix2.clientcore.api;

import java.util.List;

/**
 * A menu as it is to be shown (FX_R16.04): a title, rows with one selected, lines of text under
 * them, lines of text beside them, a line of key help, and the groups its rows stand in.
 *
 * @param title the menu's title
 * @param rows the rows, top to bottom
 * @param selected the index of the selected row, or -1 when none can be chosen
 * @param lines text under the rows: results, a message, the keys held in the key tester. A line
 *     whose cells are parted by a tab is a row of a table, and rows one after another are one
 *     table, drawn in columns; a row whose first cell is empty is the table's heading
 *     (docs/adr/0128)
 * @param help the keys that work here, as they are set (FX_R02.07)
 * @param side text beside the rows, in a column to the right of their values, its first line level
 *     with the first row: the campaign of the mission chosen in the setup (docs/adr/0070)
 * @param groups the groups the rows name by {@link MenuRow#group()}; empty when the rows stand in
 *     one list (docs/adr/0125)
 */
public record MenuScreen(
    String title,
    List<MenuRow> rows,
    int selected,
    List<String> lines,
    String help,
    List<String> side,
    List<MenuGroup> groups) {

  /** Copies the lists. */
  public MenuScreen {
    rows = List.copyOf(rows);
    lines = List.copyOf(lines);
    side = List.copyOf(side);
    groups = List.copyOf(groups);
  }

  /**
   * A menu whose rows stand in one list.
   *
   * @param title the menu's title
   * @param rows the rows, top to bottom
   * @param selected the index of the selected row, or -1 when none can be chosen
   * @param lines text under the rows
   * @param help the keys that work here
   * @param side text beside the rows
   */
  public MenuScreen(
      String title,
      List<MenuRow> rows,
      int selected,
      List<String> lines,
      String help,
      List<String> side) {
    this(title, rows, selected, lines, help, side, List.of());
  }

  /**
   * A menu with no text beside its rows, which stand in one list.
   *
   * @param title the menu's title
   * @param rows the rows, top to bottom
   * @param selected the index of the selected row, or -1 when none can be chosen
   * @param lines text under the rows
   * @param help the keys that work here
   */
  public MenuScreen(
      String title, List<MenuRow> rows, int selected, List<String> lines, String help) {
    this(title, rows, selected, lines, help, List.of(), List.of());
  }
}
