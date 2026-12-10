package net.force2dev.fysix2.clientcore.api;

/**
 * The interface's font and how much room its text takes (docs/adr/0070, addendum 2026-12-03;
 * docs/adr/0103): the font file, the size it is drawn at, the height of a line and the advance of
 * each letter. The logic fits its lists to the window with these numbers, and the painters place
 * each letter by them, so that what the logic takes to fit is what is drawn. A test beside the
 * painters holds the numbers here to the font file itself.
 *
 * <p>The font is Titillium Web SemiBold, under the SIL Open Font License 1.1 (FX_R16.17). It is
 * drawn at {@link #SIZE} pixels at the standard size and made anew, sharp, at each larger size the
 * interface is drawn at. A letter's advance is the font's own at {@link #SIZE} pixels, rounded to
 * whole pixels; at a larger size the painters place each letter at its advances times the size. A
 * text's width is the sum of its letters' advances; the last letter's shape may pass its advance by
 * a pixel or two.
 */
public final class TextMetrics {

  /** The font file, under the game's files. */
  public static final String FONT = "fonts/TitilliumWeb-SemiBold.ttf";

  /** The size the font is drawn at at the standard size: its em, in pixels. */
  public static final int SIZE = 15;

  /** The height of a line of text, in pixels at the standard size. */
  public static final float LINE_HEIGHT = 18f;

  /** What a text that is cut ends with. */
  public static final String CUT = "...";

  /** The advance of the mark the font draws for a letter it lacks. */
  private static final int MISSING = 4;

  /** The first letter of the table. */
  private static final int FIRST = 32;

  /** The advance of each letter from {@link #FIRST} on, in pixels; 0 for one the font lacks. */
  private static final int[] ADVANCE = {
    3, 4, 6, 8, 8, 8, 10, 3, 4, 4, 6, 8, 4, 6, 4, 7, // 32
    8, 8, 8, 8, 8, 8, 8, 8, 8, 8, 4, 4, 8, 8, 8, 7, // 48
    15, 9, 9, 8, 10, 8, 8, 9, 10, 4, 4, 9, 7, 13, 10, 10, // 64
    9, 10, 9, 8, 8, 10, 9, 14, 8, 8, 8, 5, 7, 5, 8, 9, // 80
    4, 8, 8, 7, 8, 8, 5, 8, 8, 4, 4, 7, 4, 13, 8, 8, // 96
    8, 8, 5, 7, 5, 8, 7, 12, 7, 7, 7, 5, 4, 5, 8, 0, // 112
    0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, // 128
    0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, // 144
    3, 4, 8, 8, 8, 8, 4, 8, 4, 10, 6, 9, 8, 0, 10, 4, // 160
    8, 8, 4, 4, 4, 8, 9, 4, 4, 4, 6, 9, 8, 8, 8, 7, // 176
    9, 9, 9, 9, 9, 9, 13, 8, 8, 8, 8, 8, 4, 4, 4, 4, // 192
    10, 10, 10, 10, 10, 10, 10, 8, 10, 10, 10, 10, 10, 8, 9, 9, // 208
    8, 8, 8, 8, 8, 8, 12, 7, 8, 8, 8, 8, 4, 4, 4, 4, // 224
    8, 8, 8, 8, 8, 8, 8, 8, 8, 8, 8, 8, 8, 7, 8, 7, // 240
  };

  /** The letters past the table that the interface's texts use: dashes, quotes, the ellipsis. */
  private static final String EXTRA =
      "\u2013\u2014\u2018\u2019\u201c\u201d\u201e\u2022\u2026\u2212\u20ac\u2264\u2265\u2248";

  /** The advance of each letter of {@link #EXTRA}, in pixels. */
  private static final int[] EXTRA_ADVANCE = {9, 17, 4, 4, 6, 6, 6, 7, 11, 8, 8, 8, 8, 8};

  /**
   * Every letter the painters make the font with: the mark for a letter it lacks (the character 0),
   * the letters of the table the font has, and {@link #EXTRA}.
   */
  public static final String LETTERS = letters();

  private TextMetrics() {}

  private static String letters() {
    StringBuilder letters = new StringBuilder("\0");
    for (int i = 0; i < ADVANCE.length; i++) {
      if (ADVANCE[i] > 0) {
        letters.append((char) (FIRST + i));
      }
    }
    return letters.append(EXTRA).toString();
  }

  /**
   * The advance of one letter at the standard size: how far the next letter stands to its right.
   *
   * @param letter the letter
   * @return the advance in pixels; a letter the font lacks counts as the mark drawn in its place
   */
  public static int advance(char letter) {
    int at = letter - FIRST;
    if (at >= 0 && at < ADVANCE.length) {
      return ADVANCE[at] > 0 ? ADVANCE[at] : MISSING;
    }
    int extra = EXTRA.indexOf(letter);
    return extra >= 0 ? EXTRA_ADVANCE[extra] : MISSING;
  }

  /**
   * The width of a text on one line, at the standard size.
   *
   * @param text the text
   * @return its width in pixels
   */
  public static int width(String text) {
    int width = 0;
    for (int i = 0; i < text.length(); i++) {
      width += advance(text.charAt(i));
    }
    return width;
  }

  /**
   * A text made to fit a width: the text itself when it fits, else its beginning and {@link #CUT}.
   *
   * @param text the text
   * @param pixels the width to fit, in pixels at the standard size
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
