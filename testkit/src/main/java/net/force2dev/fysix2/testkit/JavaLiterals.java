package net.force2dev.fysix2.testkit;

import java.util.ArrayList;
import java.util.List;

/**
 * Reads the string literals of Java source, for the tests that read the source itself: which
 * interface texts the code names, and which words it writes without them (FX_R16.09). Comments are
 * not code, and a quote inside a comment or a character literal starts no string.
 */
public final class JavaLiterals {

  /**
   * A string literal.
   *
   * @param value the literal's content as written between the quotes, escapes not undone
   * @param line the line it starts on, counting from 1
   * @param start the index of its opening quote in the source
   * @param end the index after its closing quote
   */
  public record Literal(String value, int line, int start, int end) {}

  private JavaLiterals() {}

  /**
   * The string literals of a source file, in order. A text block counts as one literal.
   *
   * @param source the source
   * @return the literals
   */
  public static List<Literal> of(String source) {
    List<Literal> found = new ArrayList<>();
    String code = withoutComments(source);
    int line = 1;
    int i = 0;
    while (i < code.length()) {
      char c = code.charAt(i);
      if (c == '\n') {
        line++;
        i++;
      } else if (c == '\'') {
        i = afterQuoted(code, i, '\'');
      } else if (c == '"') {
        int start = i;
        boolean block = code.startsWith("\"\"\"", i);
        int end = block ? code.indexOf("\"\"\"", i + 3) + 3 : afterQuoted(code, i, '"');
        String value =
            block ? code.substring(start + 3, end - 3) : code.substring(start + 1, end - 1);
        found.add(new Literal(value, line, start, end));
        line += (int) value.chars().filter(ch -> ch == '\n').count();
        i = end;
      } else {
        i++;
      }
    }
    return found;
  }

  /** The index after a quoted string or character that starts at {@code start}. */
  private static int afterQuoted(String code, int start, char quote) {
    int i = start + 1;
    while (code.charAt(i) != quote) {
      i += code.charAt(i) == '\\' ? 2 : 1;
    }
    return i + 1;
  }

  /**
   * The source with every comment replaced by spaces, so that every other character keeps its index
   * and every line its number.
   *
   * @param source the source
   * @return the source without comments
   */
  public static String withoutComments(String source) {
    StringBuilder out = new StringBuilder(source);
    int i = 0;
    while (i < source.length()) {
      char c = source.charAt(i);
      if (source.startsWith("//", i)) {
        int end = source.indexOf('\n', i);
        end = end < 0 ? source.length() : end;
        blank(out, i, end);
        i = end;
      } else if (source.startsWith("/*", i)) {
        int end = source.indexOf("*/", i + 2) + 2;
        blank(out, i, end);
        i = end;
      } else if (source.startsWith("\"\"\"", i)) {
        i = source.indexOf("\"\"\"", i + 3) + 3;
      } else if (c == '"' || c == '\'') {
        i = afterQuoted(source, i, c);
      } else {
        i++;
      }
    }
    return out.toString();
  }

  private static void blank(StringBuilder out, int from, int to) {
    for (int i = from; i < to; i++) {
      if (out.charAt(i) != '\n') {
        out.setCharAt(i, ' ');
      }
    }
  }
}
