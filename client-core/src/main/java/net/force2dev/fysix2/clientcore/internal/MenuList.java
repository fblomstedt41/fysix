package net.force2dev.fysix2.clientcore.internal;

import java.util.List;
import net.force2dev.fysix2.clientcore.api.MenuRow;

/** Which row of a menu is selected; moving up and down skips rows that cannot be chosen. */
public final class MenuList {

  private int selected;

  /** Starts at the top. */
  public MenuList() {}

  /**
   * The selected row, kept within the rows there are and on one that can be chosen.
   *
   * @param rows the menu's rows now
   * @return the index
   */
  public int selected(List<MenuRow> rows) {
    if (rows.isEmpty()) {
      return -1;
    }
    selected = Math.max(0, Math.min(rows.size() - 1, selected));
    if (!rows.get(selected).enabled()) {
      move(rows, 1);
    }
    return selected;
  }

  /**
   * Moves to the next row that can be chosen, round the end.
   *
   * @param rows the menu's rows
   * @param direction +1 down, -1 up
   */
  public void move(List<MenuRow> rows, int direction) {
    for (int step = 0; step < rows.size(); step++) {
      selected = Math.floorMod(selected + direction, rows.size());
      if (rows.get(selected).enabled()) {
        return;
      }
    }
  }

  /** Goes back to the top. */
  public void reset() {
    selected = 0;
  }
}
