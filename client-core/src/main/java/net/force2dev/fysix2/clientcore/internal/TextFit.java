package net.force2dev.fysix2.clientcore.internal;

import java.util.function.UnaryOperator;
import net.force2dev.fysix2.clientcore.api.TextMetrics;

/**
 * Fits a line that names something of the game's or the player's data into a width (docs/adr/0070,
 * addendum 2026-12-03): the name is cut, not what the line says about it, so that "nått" or "(2 av
 * 3)" after a long name stays in view.
 */
final class TextFit {

  private TextFit() {}

  /**
   * A line made round a name, with the name cut as far as the line's room asks.
   *
   * @param name the name, of any length
   * @param room how wide the line may be, in pixels as {@link TextMetrics#width} counts
   * @param line makes the line of a name
   * @return the line of the whole name when it fits; else of the longest beginning of the name,
   *     ended with {@link TextMetrics#CUT}, whose line fits; and when not even the line of an empty
   *     name fits, that line, since the words round the name are not cut
   */
  static String named(String name, double room, UnaryOperator<String> line) {
    String whole = line.apply(name);
    if (TextMetrics.width(whole) <= room) {
      return whole;
    }
    double others = TextMetrics.width(line.apply("")) + TextMetrics.width(TextMetrics.CUT);
    int kept = name.length();
    double width = TextMetrics.width(name);
    while (kept > 0 && others + width > room) {
      kept--;
      width -= TextMetrics.width(name.substring(kept, kept + 1));
    }
    return line.apply(name.substring(0, kept).stripTrailing() + TextMetrics.CUT);
  }

  /**
   * A text wrapped at whole words into lines no wider than a room; a word wider than the room on
   * its own is cut.
   *
   * @param text the text
   * @param room how wide a line may be, in pixels as {@link TextMetrics#width} counts
   * @return the lines
   */
  static java.util.List<String> wrap(String text, double room) {
    java.util.List<String> lines = new java.util.ArrayList<>();
    String line = "";
    for (String word : java.util.List.of(text.split(" ", -1))) {
      String longer = line.isEmpty() ? word : line + " " + word;
      if (TextMetrics.width(longer) <= room) {
        line = longer;
      } else {
        if (!line.isEmpty()) {
          lines.add(line);
        }
        line = TextMetrics.fit(word, room);
      }
    }
    if (!line.isEmpty()) {
      lines.add(line);
    }
    return lines;
  }
}
