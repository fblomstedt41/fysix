package net.force2dev.fysix2.clientcore.api;

/**
 * How much room the interface's text takes on the screen (docs/adr/0070, addendum 2026-12-03): the
 * height of a line and the width of each letter in the interface's font, libGDX's built-in {@code
 * lsans-15}, at the font's own size. The logic fits its lists to the window with these numbers, and
 * its tests measure what it hands to the painters; the painters draw with the font itself. A test
 * beside the painters holds the numbers here to the font's own file.
 *
 * <p>A text's width is the sum of its letters' advances. The font draws a few pairs of letters one
 * or two pixels closer than that, and the last letter's shape may pass its advance by a few pixels
 * (four at most, for an I with an accent), so a width is right to within four pixels and otherwise
 * on the wide side.
 */
public final class TextMetrics {

  /** The height of a line of text, in pixels at the font's own size. */
  public static final float LINE_HEIGHT = 18f;

  /** What a text that is cut ends with. */
  public static final String CUT = "...";

  /** The advance of the mark the font draws for a letter it lacks. */
  private static final int MISSING = 11;

  /** The first letter of the table. */
  private static final int FIRST = 32;

  /** The advance of each letter from {@link #FIRST} on, in pixels; 0 for one the font lacks. */
  private static final int[] ADVANCE = {
    4, 5, 5, 8, 8, 13, 10, 3, 5, 5, 6, 9, 4, 5, 4, 4, // 32
    8, 8, 8, 8, 8, 8, 8, 8, 8, 8, 4, 4, 9, 9, 9, 8, // 48
    15, 9, 10, 11, 11, 10, 9, 11, 10, 3, 7, 10, 8, 11, 10, 12, // 64
    10, 12, 11, 10, 9, 10, 9, 15, 9, 9, 8, 4, 4, 4, 5, 8, // 80
    5, 8, 8, 8, 8, 8, 4, 8, 8, 3, 3, 7, 3, 13, 8, 8, // 96
    8, 8, 5, 8, 4, 8, 7, 11, 7, 7, 8, 5, 3, 5, 9, 0, // 112
    0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, // 128
    0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, // 144
    4, 5, 8, 8, 8, 8, 3, 0, 0, 0, 0, 0, 0, 0, 0, 0, // 160
    0, 0, 0, 0, 0, 8, 0, 5, 0, 0, 0, 0, 0, 0, 0, 9, // 176
    9, 9, 9, 9, 9, 9, 15, 11, 10, 10, 10, 10, 3, 3, 3, 3, // 192
    11, 10, 12, 12, 12, 12, 12, 0, 12, 10, 10, 10, 10, 9, 10, 9, // 208
    8, 8, 8, 8, 8, 8, 13, 8, 8, 8, 8, 8, 3, 3, 3, 3, // 224
    8, 8, 8, 8, 8, 8, 8, 0, 8, 8, 8, 8, 8, 7, 8, 7, // 240
  };

  private TextMetrics() {}

  /**
   * The width of a text on one line, at the font's own size.
   *
   * @param text the text
   * @return its width in pixels; a letter the font lacks counts as the mark drawn in its place, and
   *     the raised two as the plain digit the painters write for it
   */
  public static int width(String text) {
    int width = 0;
    for (int i = 0; i < text.length(); i++) {
      width += advance(text.charAt(i));
    }
    return width;
  }

  private static int advance(char letter) {
    int at = (letter == '²' ? '2' : letter) - FIRST;
    int advance = at >= 0 && at < ADVANCE.length ? ADVANCE[at] : 0;
    return advance > 0 ? advance : MISSING;
  }

  /**
   * A text made to fit a width: the text itself when it fits, else its beginning and {@link #CUT}.
   *
   * @param text the text
   * @param pixels the width to fit, in pixels at the font's own size
   * @return the text, or as much of its beginning as fits with {@link #CUT} after it
   */
  public static String fit(String text, double pixels) {
    if (width(text) <= pixels) {
      return text;
    }
    double room = pixels - width(CUT);
    int width = 0;
    int kept = 0;
    while (kept < text.length() && width + advance(text.charAt(kept)) <= room) {
      width += advance(text.charAt(kept));
      kept++;
    }
    return text.substring(0, kept).stripTrailing() + CUT;
  }
}
