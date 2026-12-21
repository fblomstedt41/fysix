package net.force2dev.fysix2.clientcore.api;

/**
 * The interface's font and how much room its text takes (docs/adr/0070, addendum 2026-12-03;
 * docs/adr/0103): the font file, the size it is drawn at, the height of a line and the advance of
 * each letter. The logic fits its lists to the window with these numbers, and the painters place
 * each letter by them, so that what the logic takes to fit is what is drawn. A test beside the
 * painters holds the numbers here to the font file itself.
 *
 * <p>There are two fonts, each a {@link Face} (FX_R16.17, docs/adr/0124). The body's is Titillium
 * Web SemiBold, for long texts, the key help and the editor; the headings' is Audiowide, for
 * titles, menu rows and the display (docs/adr/0123). Both are under the SIL Open Font License 1.1.
 * Each is drawn at {@link #SIZE} pixels at the standard size and made anew, sharp, at each larger
 * size the interface is drawn at. The tables here are written by the task {@code fontTable}; in the
 * headings' table every digit has the widest digit's advance, so that numbers keep their width in
 * the display. A letter's advance is the font's own at {@link #SIZE} pixels, rounded to whole
 * pixels; at a larger size the painters place each letter at its advances times the size. A text's
 * width is the sum of its letters' advances; the last letter's shape may pass its advance by a
 * pixel or two.
 */
public final class TextMetrics {

  /** Which of the interface's two fonts a text is set in (docs/adr/0124). */
  public enum Face {
    /** Long texts, the key help and the editor: {@link #FONT}. */
    BODY,
    /** Titles, menu rows and the display: {@link #HEADING_FONT}. */
    HEADING
  }

  /** The body's font file, under the game's files. */
  public static final String FONT = "fonts/TitilliumWeb-SemiBold.ttf";

  /** The headings' font file, under the game's files (docs/adr/0123). */
  public static final String HEADING_FONT = "fonts/Audiowide-Regular.ttf";

  /** The size the font is drawn at at the standard size: its em, in pixels. */
  public static final int SIZE = 15;

  /** The height of a line of text, in pixels at the standard size. */
  public static final float LINE_HEIGHT = 18f;

  /**
   * How far a letter may rise above the top of a line, the top of its capitals, at the standard
   * size: the rings and dots of Å and Ö, and Audiowide's accents (docs/adr/0124).
   *
   * @param face the face
   * @return the rise in pixels
   */
  public static int rise(Face face) {
    return face == Face.HEADING ? 5 : 4;
  }

  /** What a text that is cut ends with. */
  public static final String CUT = "...";

  /** The advance of the mark the body's font draws for a letter it lacks. */
  private static final int MISSING = 4;

  /** The advance of the mark the headings' font draws for a letter it lacks. */
  private static final int HEADING_MISSING = 5;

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
  public static final String EXTRA =
      "\u2013\u2014\u2018\u2019\u201c\u201d\u201e\u2022\u2026\u2212\u20ac\u2264\u2265\u2248";

  /** The advance of each letter of {@link #EXTRA}, in pixels. */
  private static final int[] EXTRA_ADVANCE = {9, 17, 4, 4, 6, 6, 6, 7, 11, 8, 8, 8, 8, 8};

  /**
   * The advance of each letter from {@link #FIRST} on in the headings' font, in pixels; 0 for one
   * it lacks. Every digit has the widest digit's advance.
   */
  private static final int[] HEADING_ADVANCE = {
    5, 4, 6, 11, 8, 13, 10, 3, 6, 6, 8, 8, 3, 9, 3, 10, // 32
    14, 14, 14, 14, 14, 14, 14, 14, 14, 14, 4, 4, 8, 9, 8, 10, // 48
    10, 13, 12, 11, 12, 11, 11, 12, 13, 4, 11, 12, 11, 14, 13, 13, // 64
    12, 13, 12, 12, 11, 13, 12, 15, 12, 12, 11, 5, 10, 5, 6, 10, // 80
    8, 10, 10, 9, 11, 10, 8, 10, 11, 4, 4, 10, 5, 13, 10, 10, // 96
    10, 10, 8, 9, 8, 10, 10, 14, 10, 11, 9, 6, 4, 6, 9, 0, // 112
    0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, // 128
    0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, // 144
    5, 4, 8, 13, 7, 12, 4, 12, 8, 11, 9, 10, 9, 9, 11, 8, // 160
    5, 9, 6, 6, 8, 11, 14, 3, 8, 4, 9, 10, 12, 11, 14, 10, // 176
    13, 13, 13, 13, 13, 13, 20, 11, 11, 11, 11, 11, 4, 4, 4, 4, // 192
    14, 13, 13, 13, 13, 13, 13, 9, 13, 13, 13, 13, 13, 12, 12, 12, // 208
    10, 10, 10, 10, 10, 10, 16, 9, 10, 10, 10, 10, 4, 4, 4, 4, // 224
    10, 10, 10, 10, 10, 10, 10, 8, 10, 10, 10, 10, 10, 11, 10, 11, // 240
  };

  /** The advance of each letter of {@link #EXTRA} in the headings' font; 0 for one it lacks. */
  private static final int[] HEADING_EXTRA_ADVANCE = {8, 14, 3, 3, 6, 6, 6, 5, 8, 9, 14, 0, 0, 10};

  /**
   * Every letter the painters make the body's font with: the mark for a letter it lacks (the
   * character 0), the letters of the table the font has, and those of {@link #EXTRA} it has.
   */
  public static final String LETTERS = letters(ADVANCE, EXTRA_ADVANCE);

  /** Every letter the painters make the headings' font with, as {@link #LETTERS} for the body. */
  public static final String HEADING_LETTERS = letters(HEADING_ADVANCE, HEADING_EXTRA_ADVANCE);

  private TextMetrics() {}

  private static String letters(int[] advance, int[] extraAdvance) {
    StringBuilder letters = new StringBuilder("\0");
    for (int i = 0; i < advance.length; i++) {
      if (advance[i] > 0) {
        letters.append((char) (FIRST + i));
      }
    }
    for (int i = 0; i < EXTRA.length(); i++) {
      if (extraAdvance[i] > 0) {
        letters.append(EXTRA.charAt(i));
      }
    }
    return letters.toString();
  }

  /**
   * Every letter the painters make a face's font with.
   *
   * @param face the face
   * @return {@link #LETTERS} or {@link #HEADING_LETTERS}
   */
  public static String letters(Face face) {
    return face == Face.HEADING ? HEADING_LETTERS : LETTERS;
  }

  /**
   * A face's font file, under the game's files.
   *
   * @param face the face
   * @return {@link #FONT} or {@link #HEADING_FONT}
   */
  public static String font(Face face) {
    return face == Face.HEADING ? HEADING_FONT : FONT;
  }

  /**
   * The advance of one letter at the standard size: how far the next letter stands to its right.
   *
   * @param letter the letter
   * @return the advance in pixels; a letter the font lacks counts as the mark drawn in its place
   */
  public static int advance(char letter) {
    return advance(Face.BODY, letter);
  }

  /**
   * The advance of one letter in a face at the standard size.
   *
   * @param face the face
   * @param letter the letter
   * @return the advance in pixels; a letter the font lacks counts as the mark drawn in its place
   */
  public static int advance(Face face, char letter) {
    boolean heading = face == Face.HEADING;
    int[] table = heading ? HEADING_ADVANCE : ADVANCE;
    int missing = heading ? HEADING_MISSING : MISSING;
    int at = letter - FIRST;
    if (at >= 0 && at < table.length) {
      return table[at] > 0 ? table[at] : missing;
    }
    int extra = EXTRA.indexOf(letter);
    int[] extraTable = heading ? HEADING_EXTRA_ADVANCE : EXTRA_ADVANCE;
    return extra >= 0 && extraTable[extra] > 0 ? extraTable[extra] : missing;
  }

  /**
   * The width of a text on one line, at the standard size.
   *
   * @param text the text
   * @return its width in pixels
   */
  public static int width(String text) {
    return width(Face.BODY, text);
  }

  /**
   * The width of a text on one line in a face, at the standard size.
   *
   * @param face the face
   * @param text the text
   * @return its width in pixels
   */
  public static int width(Face face, String text) {
    int width = 0;
    for (int i = 0; i < text.length(); i++) {
      width += advance(face, text.charAt(i));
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
    return fit(Face.BODY, text, pixels);
  }

  /**
   * A text made to fit a width in a face, as {@link #fit(String, double)} does in the body's.
   *
   * @param face the face
   * @param text the text
   * @param pixels the width to fit, in pixels at the standard size
   * @return the text, or as much of its beginning as fits with {@link #CUT} after it
   */
  public static String fit(Face face, String text, double pixels) {
    if (width(face, text) <= pixels) {
      return text;
    }
    double room = pixels - width(face, CUT);
    int width = 0;
    int kept = 0;
    while (kept < text.length() && width + advance(face, text.charAt(kept)) <= room) {
      width += advance(face, text.charAt(kept));
      kept++;
    }
    return text.substring(0, kept).stripTrailing() + CUT;
  }
}
