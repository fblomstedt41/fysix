package net.force2dev.fysix2.kravtool;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/**
 * Finds the {@code @Krav} annotations in the test sources of every module.
 *
 * <p>The source is read as Java: the word inside a comment, a string literal or a text block is not
 * a citation, while an annotation counts wherever it stands and in either form, {@code @Krav("X")}
 * or {@code @Krav(value = {"X", "Y"})}.
 */
final class TestScanner {

  /**
   * A test that cites a requirement.
   *
   * @param file path of the source file, relative to the repository root, with forward slashes
   * @param name the test method, or the class name when the annotation sits on the class
   */
  record TestRef(String file, String name) {

    String label() {
      String fileName = file.substring(file.lastIndexOf('/') + 1).replace(".java", "");
      return name.equals(fileName) ? fileName : fileName + "." + name;
    }
  }

  private static final String MARKER = "@Krav";
  private static final Pattern QUOTED = Pattern.compile("\"([^\"]*)\"");
  private static final Pattern DECLARATION =
      Pattern.compile("(?:\\bvoid\\s+(\\w+)\\s*\\()|(?:\\b(?:class|record|interface)\\s+(\\w+))");

  private TestScanner() {}

  /** Tells whether a path goes through a folder whose name starts with a dot. */
  private static boolean hidden(Path relative) {
    for (Path part : relative) {
      if (part.toString().startsWith(".")) {
        return true;
      }
    }
    return false;
  }

  /**
   * Scans every {@code src/test/java} tree below the root.
   *
   * @param root repository root
   * @return requirement ID to the tests citing it, both in sorted order
   */
  static Map<String, List<TestRef>> scan(Path root) {
    Map<String, List<TestRef>> byId = new TreeMap<>();
    try (Stream<Path> paths = Files.walk(root)) {
      List<Path> sources =
          paths
              .filter(path -> path.toString().endsWith(".java"))
              .filter(path -> slashed(root.relativize(path)).contains("/src/test/java/"))
              .filter(path -> !slashed(root.relativize(path)).startsWith("build/"))
              .filter(path -> !slashed(root.relativize(path)).contains("/build/"))
              // Hidden folders, such as .git, .gradle and the agents' worktrees in .claude, hold
              // copies and tools, never the repository's own tests.
              .filter(path -> !hidden(root.relativize(path)))
              // By the path's text, not by Path's own order: Windows compares paths without regard
              // to case, so the matrix would come out in another order there.
              .sorted(Comparator.comparing((Path path) -> slashed(root.relativize(path))))
              .toList();
      for (Path source : sources) {
        scanFile(slashed(root.relativize(source)), Files.readString(source), byId);
      }
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
    return byId;
  }

  static void scanFile(String file, String content, Map<String, List<TestRef>> byId) {
    String code = blankOutCommentsAndLiterals(content);
    int at = code.indexOf(MARKER);
    while (at >= 0) {
      int open = skipSpaces(code, at + MARKER.length());
      boolean wholeWord =
          at + MARKER.length() == code.length()
              || !Character.isJavaIdentifierPart(code.charAt(at + MARKER.length()));
      if (wholeWord && open < code.length() && code.charAt(open) == '(') {
        int close = code.indexOf(')', open);
        if (close > open) {
          String name = declarationAfter(code, close);
          // The arguments are read from the original text: the IDs are string literals.
          Matcher id = QUOTED.matcher(content.substring(open, close));
          while (id.find()) {
            byId.computeIfAbsent(id.group(1), key -> new ArrayList<>())
                .add(new TestRef(file, name));
          }
        }
      }
      at = code.indexOf(MARKER, at + MARKER.length());
    }
  }

  private static String declarationAfter(String code, int from) {
    Matcher declaration = DECLARATION.matcher(code);
    if (declaration.find(from)) {
      return declaration.group(1) != null ? declaration.group(1) : declaration.group(2);
    }
    return "?";
  }

  private static int skipSpaces(String text, int from) {
    int i = from;
    while (i < text.length() && Character.isWhitespace(text.charAt(i))) {
      i++;
    }
    return i;
  }

  /**
   * Replaces the content of comments, string literals, text blocks and character literals with
   * spaces, keeping every position, so that what remains is code only.
   *
   * <p>The arguments of an annotation are string literals too; they are blanked here and read back
   * from the original text by position.
   */
  static String blankOutCommentsAndLiterals(String source) {
    StringBuilder out = new StringBuilder(source);
    int i = 0;
    int n = source.length();
    while (i < n) {
      if (source.startsWith("//", i)) {
        int end = source.indexOf('\n', i);
        end = end < 0 ? n : end;
        blank(out, i, end);
        i = end;
      } else if (source.startsWith("/*", i)) {
        int end = source.indexOf("*/", i + 2);
        end = end < 0 ? n : end + 2;
        blank(out, i, end);
        i = end;
      } else if (source.startsWith("\"\"\"", i)) {
        int end = source.indexOf("\"\"\"", i + 3);
        end = end < 0 ? n : end + 3;
        blank(out, i + 3, end - 3);
        i = end;
      } else if (source.charAt(i) == '"' || source.charAt(i) == '\'') {
        char quote = source.charAt(i);
        int end = i + 1;
        while (end < n && source.charAt(end) != quote && source.charAt(end) != '\n') {
          end += source.charAt(end) == '\\' ? 2 : 1;
        }
        blank(out, i + 1, Math.min(end, n));
        i = Math.min(end + 1, n);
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

  private static String slashed(Path path) {
    return path.toString().replace('\\', '/');
  }
}
