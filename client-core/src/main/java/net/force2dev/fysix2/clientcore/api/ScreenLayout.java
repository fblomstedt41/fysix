package net.force2dev.fysix2.clientcore.api;

/**
 * Where the interface's text stands on the screen (docs/adr/0070, addendum 2026-12-03): the places
 * of a menu's title, rows, lines and key help, and the size of the displays in a pane, in pixels.
 * The logic composes the interface by these numbers (docs/adr/0125, docs/adr/0126) and fits its
 * lists to the window by the same ones, so that what the logic takes to fit is what is drawn.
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

  /**
   * The largest size the editor's panel draws its text at (FX_R16.15): at a larger text size of the
   * settings the panel would leave the canvas too little of the smallest window.
   */
  public static final double EDITOR_MOST_SCALE = 1.5;

  /**
   * How large the editor's panel draws its text at a text size of the settings: the size, up to
   * {@link #EDITOR_MOST_SCALE}.
   *
   * @param textScale the player's text size, 1 for the standard size
   * @return the panel's text size
   */
  public static double editorScale(double textScale) {
    return Math.min(textScale, EDITOR_MOST_SCALE);
  }

  /**
   * The width of the editor's panel at a text size of the settings: {@link #EDITOR_PANEL_WIDTH}
   * grown with the panel's text, so that its rows fit as they do at the standard size.
   *
   * @param textScale the player's text size, 1 for the standard size
   * @return the width in pixels
   */
  public static int editorPanelWidth(double textScale) {
    return (int) Math.round(EDITOR_PANEL_WIDTH * editorScale(textScale));
  }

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
   * The places of a menu's parts in a window, as the cockpit look lays them out (docs/adr/0125):
   * the title at the top with a rule under it, the rows in a panel under it, each in a band of its
   * own with its value at the band's right, text beside the panel in a column further right, lines
   * of text under the panel, and the key help at the bottom. Heights are counted from the window's
   * bottom edge and name the top of a line of text or the top of a band. Where a menu's rows stand
   * in groups and the window has room, they are drawn in panels side by side instead, which the
   * logic asks of the composer; this is the list every menu falls back to.
   */
  public static final class Menu {

    /** The room round the screen's content, in pixels at the standard size. */
    private static final float MARGIN = 48f;

    /** How much larger the title is than the rows. */
    private static final float TITLE_SCALE = 1.6f;

    /** How far under the title's top the rule under it stands. */
    private static final float RULE_DROP = 36f;

    /** How far under the rule the panel of rows begins. */
    private static final float PANEL_DROP = 18f;

    /** The room inside the panel above the first row and below the last. */
    private static final float PANEL_PAD = 10f;

    /** How far the panel reaches out to the left of the content's edge. */
    private static final float PANEL_OUT = 14f;

    /** The height of a row's band. */
    private static final float ROW = 28f;

    /** How far in from the content's edge a row's label begins: room for the selected row's dot. */
    private static final float LABEL_IN = 26f;

    /** Where the text beside the panel begins, from the content's edge. */
    private static final float SIDE_COLUMN = 480f;

    /** The room between the panel's right edge and the text beside it. */
    private static final float COLUMN_GAP = 20f;

    /** The widest value a row may have, in the headings' face. */
    private static final float VALUE_ROOM = 220f;

    /** The room between the panel and the lines under it. */
    private static final float GAP = 16f;

    /** The room kept between the content and the top of the key help's frames. */
    private static final float HELP_CLEARANCE = 16f;

    private final int width;
    private final int height;
    private final float scale;

    /**
     * The places in a window, at a text size.
     *
     * @param width the window's width in pixels
     * @param height the window's height in pixels
     * @param textScale the player's text size, 1 for the standard size (FX_R16.15)
     */
    public Menu(int width, int height, double textScale) {
      this.width = width;
      this.height = height;
      this.scale = ScreenLayout.scale(height, textScale);
    }

    /**
     * The size the rows, lines and help are drawn at.
     *
     * @return the size, 1 for the standard size
     */
    public float scale() {
      return scale;
    }

    /**
     * The size the title is drawn at, unless it is too wide for the window.
     *
     * @return the size
     */
    public float titleScale() {
      return scale * TITLE_SCALE;
    }

    /**
     * The height of a line of text under or beside the rows.
     *
     * @return the height in pixels
     */
    public float lineHeight() {
      return TextMetrics.LINE_HEIGHT * scale;
    }

    /**
     * The height of a row's band.
     *
     * @return the height in pixels
     */
    public float rowHeight() {
      return ROW * scale;
    }

    /**
     * The content's left edge: of the title, the lines under the rows and the key help.
     *
     * @return x in pixels
     */
    public float left() {
      return MARGIN * scale;
    }

    /**
     * The content's right edge.
     *
     * @return x in pixels
     */
    public float right() {
      return width - left();
    }

    /**
     * The left edge of the panel of rows, which reaches out past the content's edge.
     *
     * @return x in pixels
     */
    public float panelLeft() {
      return left() - PANEL_OUT * scale;
    }

    /**
     * Where a row's label begins in the list, after the selected row's dot.
     *
     * @return x in pixels
     */
    public float labelLeft() {
      return left() + LABEL_IN * scale;
    }

    /**
     * The right edge of the panel of rows where they have values or text beside them.
     *
     * @return x in pixels
     */
    public float panelRight() {
      return sideLeft() - COLUMN_GAP * scale;
    }

    /**
     * Where the text beside the rows begins.
     *
     * @return x in pixels
     */
    public float sideLeft() {
      return left() + SIDE_COLUMN * scale;
    }

    /**
     * The top of the title's capitals.
     *
     * @return y in pixels
     */
    public float titleTop() {
      return height - left();
    }

    /**
     * The height of the rule under the title.
     *
     * @return y in pixels
     */
    public float ruleY() {
      return titleTop() - RULE_DROP * scale;
    }

    /**
     * The top of the panel of rows, and of the text beside it.
     *
     * @return y in pixels
     */
    public float panelTop() {
      return ruleY() - PANEL_DROP * scale;
    }

    /**
     * The top of a row's band.
     *
     * @param row the row's index, 0 for the first
     * @return y in pixels
     */
    public float rowTop(int row) {
      return panelTop() - PANEL_PAD * scale - row * rowHeight();
    }

    /**
     * The bottom of the panel of a number of rows.
     *
     * @param rows how many rows the menu has
     * @return y in pixels
     */
    public float panelBottom(int rows) {
      return rowTop(rows) - PANEL_PAD * scale;
    }

    /**
     * The top of a line of text under the rows.
     *
     * @param rows how many rows the menu has
     * @param line the line's index, 0 for the first
     * @return y in pixels
     */
    public float lineTop(int rows, int line) {
      return panelBottom(rows) - GAP * scale - line * lineHeight();
    }

    /**
     * The top of the key help's text.
     *
     * @return y in pixels
     */
    public float helpTop() {
      return left();
    }

    /**
     * The lowest the content above the key help may reach: the top of the help's frames and a room
     * above them.
     *
     * @return y in pixels
     */
    public float floor() {
      return helpTop() + HELP_CLEARANCE * scale;
    }

    /**
     * How many lines of text fit under the rows, above the key help.
     *
     * @param rows how many rows the menu has
     * @return the count, 0 when none fits
     */
    public int linesUnder(int rows) {
      float room = lineTop(rows, 0) - floor();
      return Math.max(0, (int) Math.floor(room / lineHeight()));
    }

    /**
     * How many rows fit in the panel above the key help.
     *
     * @return the count, at least 1
     */
    public int rowsRoom() {
      float room = rowTop(0) - PANEL_PAD * scale - floor();
      return Math.max(1, (int) Math.floor(room / rowHeight()));
    }

    /**
     * How many lines of text fit beside the rows, from the panel's top down to the key help. The
     * lines under the rows then keep to the panel's width ({@link #lineRoomBeside()}), so that the
     * two columns stand apart.
     *
     * @return the count, 0 when none fits
     */
    public int linesBeside() {
      return Math.max(0, (int) Math.floor((panelTop() - floor()) / lineHeight()));
    }

    /**
     * The widest a row's value may be, in the headings' face, at the standard size.
     *
     * @return the width in pixels at the standard size
     */
    public static double valueRoom() {
      return VALUE_ROOM;
    }

    /**
     * The width the text beside the rows may take, at the standard size.
     *
     * @return the width in pixels at the standard size; 0 when there is no room
     */
    public double sideRoom() {
      return Math.max(0, width / (double) scale - 2 * MARGIN - SIDE_COLUMN);
    }

    /**
     * The width a line under the rows may take, at the standard size.
     *
     * @return the width in pixels at the standard size; 0 when there is no room
     */
    public double lineRoom() {
      return Math.max(0, width / (double) scale - 2 * MARGIN);
    }

    /**
     * The width a line under the rows may take where there is text beside them: the panel's, so
     * that it keeps clear of the column beside it.
     *
     * @return the width in pixels at the standard size
     */
    public double lineRoomBeside() {
      return Math.min(lineRoom(), SIDE_COLUMN - COLUMN_GAP);
    }

    /**
     * The width a line of text in the list of rows may take, as a menu too long for the window
     * shows its text among its rows, at the standard size.
     *
     * @return the width in pixels at the standard size; 0 when there is no room
     */
    public double rowTextRoom() {
      return Math.max(0, lineRoom() - LABEL_IN - PANEL_PAD);
    }
  }

  /**
   * The size of the players' displays in a pane (FX_R16.01), how many lines one has room for and
   * how wide a line may be. The displays' panels are laid out by the logic's composer
   * (docs/adr/0126).
   */
  public static final class Hud {

    /**
     * How wide a display without dials is, and a line of a display on the right may be, in pixels
     * at the standard size.
     */
    public static final float BLOCK_WIDTH = 230f;

    /** The room between a pane's edge and a display, in pixels at the standard size. */
    public static final float MARGIN = 14f;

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

  /**
   * The window's width and height for the size the player chose (FX_R16.06, docs/adr/0133): the
   * size as it is written, width by height, or the screen's whole size for {@code "screen"}; never
   * larger than the screen and never smaller than the smallest window the interface is laid out
   * for, {@link #SMALLEST_WIDTH} by {@link #SMALLEST_HEIGHT}.
   *
   * @param choice one of {@code SettingsDef.WINDOW_SIZES}
   * @param screenWidth the screen's width, in the same units as the window's
   * @param screenHeight the screen's height
   * @return the width and the height, in that order
   */
  public static int[] windowSize(String choice, int screenWidth, int screenHeight) {
    int width = screenWidth;
    int height = screenHeight;
    int by = choice.indexOf('x');
    if (by > 0) {
      width = Math.min(width, Integer.parseInt(choice.substring(0, by)));
      height = Math.min(height, Integer.parseInt(choice.substring(by + 1)));
    }
    return new int[] {Math.max(SMALLEST_WIDTH, width), Math.max(SMALLEST_HEIGHT, height)};
  }
}
