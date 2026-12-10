package net.force2dev.fysix2.clientcore.api;

/**
 * Where the interface's text stands on the screen (docs/adr/0070, addendum 2026-12-03): the places
 * of a menu's title, rows, lines and key help, and of the displays in a pane's corners, in pixels.
 * The painters place the text by these numbers and the logic fits its lists to the window by the
 * same ones, so that what the logic takes to fit is what is drawn.
 *
 * <p>The interface is laid out for a window 720 pixels high. In a higher window all of it grows
 * with the height; in a lower one the text keeps its size and there is room for fewer lines. The
 * player's text size (FX_R16.15) scales it once more.
 */
public final class ScreenLayout {

  /** The width of the window the game opens with, in pixels. */
  public static final int REFERENCE_WIDTH = 1280;

  /** The height of the window the interface is laid out for, in pixels. */
  public static final int REFERENCE_HEIGHT = 720;

  /**
   * The width of the smallest window the interface is laid out to fit, in pixels. The desktop
   * window is not let go below it. In a smaller one a list would still show only what fits, but a
   * menu's own rows could reach its key help.
   */
  public static final int SMALLEST_WIDTH = 1024;

  /** The height of the smallest window the interface is laid out to fit, in pixels. */
  public static final int SMALLEST_HEIGHT = 640;

  /**
   * The width of the panels at the right of the editor's window, in pixels (docs/adr/0074). The
   * panels do not scroll sideways, so a row of theirs must fit this width less the scroll bar's.
   */
  public static final int EDITOR_PANEL_WIDTH = 400;

  private ScreenLayout() {}

  /**
   * How large the interface's text is drawn.
   *
   * @param height the height of the window or pane in pixels
   * @param textScale the player's text size, 1 for the standard size
   * @return the size, 1 for the standard size
   */
  public static float scale(int height, double textScale) {
    return (float) (Math.max(1f, height / (float) REFERENCE_HEIGHT) * textScale);
  }

  /**
   * The places of a menu's parts in a window: the title at the top, the rows under it with their
   * values in a column, text beside the rows in a column further right, lines of text under the
   * rows, and the key help at the bottom. Heights are counted from the window's bottom edge and
   * name the top of a line of text.
   */
  public static final class Menu {

    /** What marks the selected row, before its label; the other rows' labels stand level. */
    public static final String MARKER = "> ";

    private static final float MARGIN = 48f;
    private static final float TITLE_SCALE = 1.6f;
    private static final float GAP = 12f;
    private static final float VALUE_COLUMN = 260f;
    private static final float SIDE_COLUMN = 480f;

    /** The room kept between a row's value and the text beside the rows. */
    private static final float COLUMN_GAP = 20f;

    /** How far the lowest line's letters stay above the top of the key help. */
    private static final float HELP_CLEARANCE = 6f;

    private final int width;
    private final int height;
    private final float scale;

    /**
     * The layout of a menu in a window.
     *
     * @param width the window's width in pixels
     * @param height the window's height in pixels
     * @param textScale the player's text size, 1 for the standard size
     */
    public Menu(int width, int height, double textScale) {
      this.width = width;
      this.height = height;
      this.scale = ScreenLayout.scale(height, textScale);
    }

    /**
     * The size the menu's text is drawn at.
     *
     * @return the size, 1 for the standard size
     */
    public float scale() {
      return scale;
    }

    /**
     * The size the title is drawn at.
     *
     * @return the size, 1 for the standard size
     */
    public float titleScale() {
      return scale * TITLE_SCALE;
    }

    /**
     * The height of one line of the menu's text.
     *
     * @return the height in pixels
     */
    public float lineHeight() {
      return TextMetrics.LINE_HEIGHT * scale;
    }

    /**
     * The left edge of the title, the rows' labels, the lines and the key help.
     *
     * @return x in pixels
     */
    public float left() {
      return MARGIN * scale;
    }

    /**
     * The left edge of the rows' labels, after the room of the {@link #MARKER}, which stands at
     * {@link #left()}.
     *
     * @return x in pixels
     */
    public float labelLeft() {
      return left() + TextMetrics.width(MARKER) * scale;
    }

    /**
     * The left edge of the rows' values.
     *
     * @return x in pixels
     */
    public float valueLeft() {
      return left() + VALUE_COLUMN * scale;
    }

    /**
     * The left edge of the text beside the rows.
     *
     * @return x in pixels
     */
    public float sideLeft() {
      return left() + SIDE_COLUMN * scale;
    }

    /**
     * The top of the title.
     *
     * @return y in pixels from the window's bottom
     */
    public float titleTop() {
      return height - left();
    }

    /**
     * The top of a row; the text beside the rows has its lines at the same heights.
     *
     * @param row the row, 0 for the first
     * @return y in pixels from the window's bottom
     */
    public float rowTop(int row) {
      float first = titleTop() - TextMetrics.LINE_HEIGHT * titleScale() - GAP * scale;
      return first - row * lineHeight();
    }

    /**
     * The top of a line under the rows.
     *
     * @param rows how many rows the menu has
     * @param line the line, 0 for the first
     * @return y in pixels from the window's bottom
     */
    public float lineTop(int rows, int line) {
      return rowTop(rows) - GAP * scale - line * lineHeight();
    }

    /**
     * The top of the key help.
     *
     * @return y in pixels from the window's bottom
     */
    public float helpTop() {
      return left();
    }

    /**
     * How many lines there is room for under the rows, clear of the key help.
     *
     * @param rows how many rows the menu has
     * @return the number of lines; 0 when there is room for none
     */
    public int linesUnder(int rows) {
      float room = lineTop(rows, 0) - helpTop() - HELP_CLEARANCE * scale;
      return Math.max(0, (int) Math.floor(room / lineHeight()));
    }

    /**
     * How many rows there is room for, clear of the key help: as many as stand above it with the
     * room the letters need.
     *
     * @return the number of rows; at least 1
     */
    public int rowsRoom() {
      float room = rowTop(0) - helpTop() - HELP_CLEARANCE * scale;
      return Math.max(1, (int) Math.floor(room / lineHeight()));
    }

    /**
     * How many lines there is room for beside the rows: one beside each row, as far as the rows
     * stand clear of the key help. The text beside the rows does not go on below them, where the
     * lines under the rows may reach it.
     *
     * @param rows how many rows the menu has
     * @return the number of lines; 0 when there is room for none
     */
    public int linesBeside(int rows) {
      float room = rowTop(0) - helpTop() - HELP_CLEARANCE * scale;
      return Math.max(0, Math.min(rows, (int) Math.floor(room / lineHeight())));
    }

    /**
     * How wide a row's value may be without reaching the text beside the rows.
     *
     * @return the width in pixels at the standard size, as {@link TextMetrics#width} counts
     */
    public static double valueRoom() {
      return SIDE_COLUMN - VALUE_COLUMN - COLUMN_GAP;
    }

    /**
     * How wide a line beside the rows may be without passing the window's right edge, less the
     * margin.
     *
     * @return the width in pixels at the standard size; 0 when there is no room
     */
    public double sideRoom() {
      return Math.max(0, width / (double) scale - 2 * MARGIN - SIDE_COLUMN);
    }

    /**
     * How wide a line under the rows, the title at its own size left aside, or the key help may be
     * without passing the window's right edge, less the margin.
     *
     * @return the width in pixels at the standard size; 0 when there is no room
     */
    public double lineRoom() {
      return Math.max(0, width / (double) scale - 2 * MARGIN);
    }
  }

  /**
   * The places of the players' displays in a pane (FX_R16.01): a block of lines in each corner.
   * Heights are counted from the pane's bottom edge and name the top of a line of text.
   */
  public static final class Hud {

    /** How wide a display may be, in pixels at the standard size: those on the right start. */
    public static final float BLOCK_WIDTH = 230f;

    private static final float MARGIN = 14f;

    private final int width;
    private final int height;
    private final float scale;

    /**
     * The layout of the displays in a pane.
     *
     * @param width the pane's width in pixels
     * @param height the pane's height in pixels
     * @param textScale the player's text size, 1 for the standard size
     */
    public Hud(int width, int height, double textScale) {
      this.width = width;
      this.height = height;
      this.scale = ScreenLayout.scale(height, textScale);
    }

    /**
     * The size the displays' text is drawn at.
     *
     * @return the size, 1 for the standard size
     */
    public float scale() {
      return scale;
    }

    /**
     * The height of one line of a display.
     *
     * @return the height in pixels
     */
    public float lineHeight() {
      return TextMetrics.LINE_HEIGHT * scale;
    }

    /**
     * The left edge of a display.
     *
     * @param corner 0 upper left, 1 upper right, 2 lower left, 3 lower right
     * @return x in pixels
     */
    public float left(int corner) {
      float margin = MARGIN * scale;
      return corner % 2 == 1 ? width - margin - BLOCK_WIDTH * scale : margin;
    }

    /**
     * The top of a display's first line.
     *
     * @param corner 0 upper left, 1 upper right, 2 lower left, 3 lower right
     * @param lines how many lines the display has
     * @return y in pixels from the pane's bottom
     */
    public float top(int corner, int lines) {
      float margin = MARGIN * scale;
      return corner >= 2 ? margin + lines * lineHeight() : height - margin;
    }

    /**
     * How wide a line of a display may be: on the right, a display's width; on the left, the pane's
     * width less the margins.
     *
     * @param corner 0 upper left, 1 upper right, 2 lower left, 3 lower right
     * @return the width in pixels at the standard size, as {@link TextMetrics#width} counts
     */
    public double room(int corner) {
      return corner % 2 == 1 ? BLOCK_WIDTH : Math.max(0, width / (double) scale - 2 * MARGIN);
    }

    /**
     * How many lines a display in an upper corner has room for above the pane's bottom margin.
     *
     * @return the number of lines; 0 when there is room for none
     */
    public int lines() {
      return Math.max(0, (int) Math.floor((height - 2 * MARGIN * scale) / lineHeight()));
    }
  }
}
