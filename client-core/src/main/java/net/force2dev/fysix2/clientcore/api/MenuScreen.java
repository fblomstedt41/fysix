package net.force2dev.fysix2.clientcore.api;

import java.util.List;

/**
 * A menu as it is to be shown (FX_R16.04): a title, rows with one selected, lines of text under
 * them, and a line of key help.
 *
 * @param title the menu's title
 * @param rows the rows, top to bottom
 * @param selected the index of the selected row, or -1 when none can be chosen
 * @param lines text under the rows: results, a message, the keys held in the key tester
 * @param help the keys that work here, as they are set (FX_R02.07)
 */
public record MenuScreen(
    String title, List<MenuRow> rows, int selected, List<String> lines, String help) {

  /** Copies the lists. */
  public MenuScreen {
    rows = List.copyOf(rows);
    lines = List.copyOf(lines);
  }
}
