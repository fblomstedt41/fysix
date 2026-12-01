package net.force2dev.fysix2.format.api;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * The interface's texts in one language, one file per language (FX_R16.09). Each text has a key. A
 * text may hold numbered placeholders, {@code {0}}, {@code {1}} and onward, where the game puts a
 * value. The placeholders of a text are numbered from 0 without a gap, and braces mean nothing
 * else, so every other character, an apostrophe among them, stands as it is written.
 *
 * @param formatVersion version of the file format, see {@link FormatVersion}
 * @param texts the texts by key, in the file's order
 */
public record TextsDef(int formatVersion, Map<String, String> texts) {

  /** Copies the map, keeping its order; a file without one is wrong. */
  public TextsDef {
    if (texts == null) {
      throw new IllegalArgumentException("texts: must be an object of texts by key");
    }
    texts = Collections.unmodifiableMap(new LinkedHashMap<>(texts));
  }

  /**
   * Counts the placeholders of a text.
   *
   * @param text the text
   * @return n when the text holds the placeholders {@code {0}} to {@code {n-1}}; 0 when it holds
   *     none
   * @throws IllegalArgumentException when a brace is not part of a placeholder, or a number between
   *     0 and the highest is missing
   */
  public static int placeholders(String text) {
    boolean[] seen = new boolean[text.length()];
    int count = 0;
    for (int i = 0; i < text.length(); i++) {
      char c = text.charAt(i);
      if (c == '}') {
        throw new IllegalArgumentException("a '}' that closes no placeholder");
      }
      if (c != '{') {
        continue;
      }
      int close = text.indexOf('}', i);
      String number = close < 0 ? "" : text.substring(i + 1, close);
      if (number.isEmpty() || !number.chars().allMatch(d -> d >= '0' && d <= '9')) {
        throw new IllegalArgumentException(
            "a '{' that starts no placeholder; a placeholder is a number in braces, such as {0}");
      }
      // A text cannot hold more placeholders than it has characters.
      int n = number.length() > 6 ? seen.length : Integer.parseInt(number);
      if (n >= seen.length) {
        throw new IllegalArgumentException("placeholder {" + n + "} skips a number");
      }
      seen[n] = true;
      count = StrictMath.max(count, n + 1);
      i = close;
    }
    for (int n = 0; n < count; n++) {
      if (!seen[n]) {
        throw new IllegalArgumentException(
            "placeholder {" + n + "} is missing; they are numbered from {0} without a gap");
      }
    }
    return count;
  }
}
