package net.force2dev.fysix2.clientcore.api;

/**
 * One row of a menu.
 *
 * @param label what the row is
 * @param value its current choice, or an empty text when it has none
 * @param enabled false when the row cannot be chosen now
 * @param kind what the row is for: a row to choose, a setting changed with left and right, or a
 *     line of text in the list (docs/adr/0125)
 * @param group the index of the group the row stands in, in {@link MenuScreen#groups()}, or {@link
 *     #NO_GROUP}
 */
public record MenuRow(String label, String value, boolean enabled, Kind kind, int group) {

  /** The group of a row that stands in none. */
  public static final int NO_GROUP = -1;

  /** What a row is for, which decides how it is drawn (docs/adr/0125). */
  public enum Kind {
    /** A row to choose: an action, or a choice its value names. */
    ITEM,
    /** A setting, whose value left and right change. */
    SETTING,
    /**
     * A line of text in the list, which cannot be chosen: read in the body's face. A label whose
     * cells are parted by a tab is a row of a table, as {@link MenuScreen#lines()} has them, and
     * rows one after another are drawn as one table in columns (docs/adr/0128).
     */
    TEXT
  }

  /**
   * A row to choose, in no group.
   *
   * @param label what the row is
   * @param value its current choice, or an empty text when it has none
   * @param enabled false when the row cannot be chosen now
   */
  public MenuRow(String label, String value, boolean enabled) {
    this(label, value, enabled, Kind.ITEM, NO_GROUP);
  }

  /**
   * The same row as another kind.
   *
   * @param other the kind
   * @return the row
   */
  public MenuRow as(Kind other) {
    return new MenuRow(label, value, enabled, other, group);
  }

  /**
   * The same row in a group.
   *
   * @param index the group's index in {@link MenuScreen#groups()}
   * @return the row
   */
  public MenuRow in(int index) {
    return new MenuRow(label, value, enabled, kind, index);
  }
}
