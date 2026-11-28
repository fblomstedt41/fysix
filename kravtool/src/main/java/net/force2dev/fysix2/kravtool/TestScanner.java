package net.force2dev.fysix2.kravtool;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/**
 * Finds the {@code @Krav} annotations in the test sources of every module.
 *
 * <p>Only annotations that start a line count, which is how the formatter writes them. That keeps
 * the word inside string literals and comments from being mistaken for a citation.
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

  private static final Pattern ANNOTATION =
      Pattern.compile("(?m)^[ \\t]*@Krav\\(\\s*(\\{[^}]*\\}|\"[^\"]*\")\\s*\\)");
  private static final Pattern QUOTED = Pattern.compile("\"([^\"]*)\"");
  private static final Pattern DECLARATION =
      Pattern.compile("(?:\\bvoid\\s+(\\w+)\\s*\\()|(?:\\bclass\\s+(\\w+))");

  private TestScanner() {}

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
              .sorted()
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
    Matcher annotation = ANNOTATION.matcher(content);
    while (annotation.find()) {
      Matcher declaration = DECLARATION.matcher(content);
      String name = "?";
      if (declaration.find(annotation.end())) {
        name = declaration.group(1) != null ? declaration.group(1) : declaration.group(2);
      }
      Matcher id = QUOTED.matcher(annotation.group(1));
      while (id.find()) {
        byId.computeIfAbsent(id.group(1), key -> new ArrayList<>()).add(new TestRef(file, name));
      }
    }
  }

  private static String slashed(Path path) {
    return path.toString().replace('\\', '/');
  }
}
