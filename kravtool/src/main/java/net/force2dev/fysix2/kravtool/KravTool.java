package net.force2dev.fysix2.kravtool;

import java.io.IOException;
import java.io.PrintStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
import net.force2dev.fysix2.kravtool.TestScanner.TestRef;

/**
 * Command line entry point.
 *
 * <p>{@code generate <root>} rewrites the derived documents. {@code check <root>} verifies the
 * requirement file, the test annotations and that the derived documents are up to date, and exits
 * with status 1 when anything is wrong.
 */
public final class KravTool {

  static final String REGISTRY = "docs/krav/krav.yaml";
  static final String MATRIX = "docs/krav/matris.md";
  static final String SPECIFICATION = "docs/krav/kravspecifikation.md";

  private KravTool() {}

  /**
   * Runs the tool.
   *
   * @param args the command ({@code check} or {@code generate}) and the repository root
   */
  public static void main(String[] args) {
    if (args.length != 2 || !(args[0].equals("check") || args[0].equals("generate"))) {
      System.err.println("usage: kravtool (check|generate) <repository root>");
      System.exit(2);
    }
    Path root = Path.of(args[1]);
    List<String> problems = args[0].equals("generate") ? generate(root) : check(root, System.out);
    for (String problem : problems) {
      System.err.println("KRAV: " + problem);
    }
    if (!problems.isEmpty()) {
      System.err.println("KRAV: " + problems.size() + " problem(s)");
      System.exit(1);
    }
  }

  /**
   * Writes the matrix and the tables in the specification.
   *
   * @param root repository root
   * @return problems that prevented generation; empty on success
   */
  static List<String> generate(Path root) {
    Registry registry = Registry.parse(read(root.resolve(REGISTRY)));
    if (!registry.problems().isEmpty()) {
      return registry.problems();
    }
    Map<String, List<TestRef>> tests = TestScanner.scan(root);
    write(root.resolve(MATRIX), Docs.matrix(registry, tests));
    Path specification = root.resolve(SPECIFICATION);
    if (Files.exists(specification)) {
      write(specification, Docs.injectTables(read(specification), registry));
    }
    return List.of();
  }

  /**
   * Verifies requirements, test annotations and derived documents.
   *
   * @param root repository root
   * @param summary receives a one-line summary on success
   * @return every problem found; empty when all is well
   */
  static List<String> check(Path root, PrintStream summary) {
    Registry registry = Registry.parse(read(root.resolve(REGISTRY)));
    List<String> problems = new ArrayList<>(registry.problems());
    Map<String, List<TestRef>> tests = TestScanner.scan(root);

    for (Map.Entry<String, List<TestRef>> entry : tests.entrySet()) {
      Requirement cited = registry.find(entry.getKey());
      String where = entry.getValue().get(0).file();
      if (cited == null) {
        problems.add(where + " cites unknown requirement " + entry.getKey());
      } else if (cited.isDropped()) {
        problems.add(where + " cites dropped requirement " + entry.getKey());
      }
    }

    int done = 0;
    for (Requirement r : registry.requirements()) {
      boolean hasRecord = !r.manual().isEmpty();
      boolean recordExists = hasRecord && Files.exists(root.resolve(r.manual()));
      if (hasRecord && !recordExists) {
        problems.add(r.id() + ": manuell points to a missing file: " + r.manual());
      }
      if (r.isDone()) {
        done++;
        if (!hasRecord && !tests.containsKey(r.id())) {
          problems.add(
              r.id() + ": status is 'klar' but no test cites it and no human check is recorded");
        } else if (recordExists && !isSigned(read(root.resolve(r.manual())), r.id())) {
          problems.add(
              r.id()
                  + ": status is 'klar' but "
                  + r.manual()
                  + " has no line '"
                  + r.id()
                  + ": godkänt av <namn> <ÅÅÅÅ-MM-DD>'");
        }
      }
    }

    Path matrix = root.resolve(MATRIX);
    if (!Files.exists(matrix) || !read(matrix).equals(Docs.matrix(registry, tests))) {
      problems.add(MATRIX + " is out of date; run ./gradlew kravGenerate");
    }
    Path specification = root.resolve(SPECIFICATION);
    if (Files.exists(specification)) {
      String current = read(specification);
      if (!current.equals(Docs.injectTables(current, registry))) {
        problems.add(SPECIFICATION + " has stale tables; run ./gradlew kravGenerate");
      }
      for (int chapter : Docs.chaptersWithoutTable(current, registry)) {
        problems.add(SPECIFICATION + " has no table block for chapter " + chapter);
      }
    }

    if (problems.isEmpty()) {
      summary.println(
          "kravCheck: "
              + registry.requirements().size()
              + " requirements, "
              + done
              + " done, "
              + tests.size()
              + " cited by tests");
    }
    return problems;
  }

  /**
   * Tells whether a document records a human approval of a requirement: a line that names the
   * requirement and says who approved it and when, for example {@code - FX_R18.01: godkänt av Anna
   * Andersson 2026-12-01}. The tool cannot know that a person wrote the line; that it must be a
   * person is a working rule.
   */
  static boolean isSigned(String document, String id) {
    Pattern signature =
        Pattern.compile(
            "(?m)^[^\\n]*"
                + Pattern.quote(id)
                + "(?![.\\d])[^\\n]*\\bgodkänt av\\s+\\S[^\\n]*\\b\\d{4}-\\d{2}-\\d{2}\\b",
            Pattern.UNICODE_CHARACTER_CLASS);
    java.util.regex.Matcher line = signature.matcher(document);
    while (line.find()) {
      String text = line.group().toLowerCase(java.util.Locale.ROOT);
      if (!text.contains("inte godkänt") && !text.contains("ej godkänt")) {
        return true;
      }
    }
    return false;
  }

  private static String read(Path path) {
    try {
      return Files.readString(path);
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }

  private static void write(Path path, String content) {
    try {
      Files.createDirectories(path.getParent());
      Files.writeString(path, content);
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }
}
