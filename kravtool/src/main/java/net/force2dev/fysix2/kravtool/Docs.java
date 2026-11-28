package net.force2dev.fysix2.kravtool;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.force2dev.fysix2.kravtool.TestScanner.TestRef;

/** Generates the documents that are derived from the requirement file. */
final class Docs {

  private static final Pattern TABLE_BLOCK =
      Pattern.compile(
          "(<!-- KRAV-TABELL kapitel=(\\d\\d) -->\\n)(.*?)(<!-- /KRAV-TABELL -->)", Pattern.DOTALL);

  private Docs() {}

  /**
   * Builds the requirement-to-test matrix as Markdown.
   *
   * @param registry the requirements
   * @param tests requirement ID to the tests citing it
   * @return the content of docs/krav/matris.md
   */
  static String matrix(Registry registry, Map<String, List<TestRef>> tests) {
    StringBuilder out = new StringBuilder();
    out.append("# Kravmatris\n\n");
    out.append(
        "Genererad av `./gradlew kravGenerate` ur `krav.yaml` och testernas `@Krav`-märkning."
            + " Ändra inte för hand.\n\n");
    out.append("## Läget per våg\n\n");
    out.append("| Våg | Krav | Klara | Med test | Strukna |\n|---|---|---|---|---|\n");
    for (String wave : Registry.WAVES) {
      int total = 0;
      int done = 0;
      int tested = 0;
      int dropped = 0;
      for (Requirement r : registry.requirements()) {
        if (!r.wave().equals(wave)) {
          continue;
        }
        total++;
        done += r.isDone() ? 1 : 0;
        dropped += r.isDropped() ? 1 : 0;
        tested += tests.containsKey(r.id()) ? 1 : 0;
      }
      if (total > 0) {
        out.append(
            String.format("| %s | %d | %d | %d | %d |%n", wave, total, done, tested, dropped));
      }
    }
    for (String wave : Registry.WAVES) {
      List<Requirement> inWave =
          registry.requirements().stream().filter(r -> r.wave().equals(wave)).toList();
      if (inWave.isEmpty()) {
        continue;
      }
      out.append("\n## ").append(wave).append("\n\n");
      out.append("| ID | Prio | Status | Tester | Mänsklig kontroll |\n|---|---|---|---|---|\n");
      for (Requirement r : inWave) {
        out.append("| ")
            .append(r.id())
            .append(" | ")
            .append(r.priority())
            .append(" | ")
            .append(r.status())
            .append(" | ")
            .append(testList(tests.get(r.id())))
            .append(" | ")
            .append(r.manual().isEmpty() ? "–" : "`" + r.manual() + "`")
            .append(" |\n");
      }
    }
    return out.toString();
  }

  private static String testList(List<TestRef> refs) {
    if (refs == null || refs.isEmpty()) {
      return "–";
    }
    List<String> labels = new ArrayList<>();
    for (TestRef ref : refs) {
      labels.add("`" + ref.label() + "`");
    }
    return String.join(", ", labels);
  }

  /**
   * Replaces the generated requirement tables in the specification.
   *
   * @param specification current content of docs/krav/kravspecifikation.md
   * @param registry the requirements
   * @return the specification with every table block regenerated
   */
  static String injectTables(String specification, Registry registry) {
    Matcher block = TABLE_BLOCK.matcher(specification);
    StringBuilder out = new StringBuilder();
    while (block.find()) {
      int chapter = Integer.parseInt(block.group(2));
      String replacement = block.group(1) + chapterTable(registry, chapter) + block.group(4);
      block.appendReplacement(out, Matcher.quoteReplacement(replacement));
    }
    block.appendTail(out);
    return out.toString();
  }

  /** Lists the chapters that have requirements but no table block in the specification. */
  static List<Integer> chaptersWithoutTable(String specification, Registry registry) {
    List<Integer> present = new ArrayList<>();
    Matcher block = TABLE_BLOCK.matcher(specification);
    while (block.find()) {
      present.add(Integer.parseInt(block.group(2)));
    }
    List<Integer> missing = new ArrayList<>();
    for (Requirement r : registry.requirements()) {
      if (!present.contains(r.chapter()) && !missing.contains(r.chapter())) {
        missing.add(r.chapter());
      }
    }
    return missing;
  }

  private static String chapterTable(Registry registry, int chapter) {
    StringBuilder out = new StringBuilder();
    out.append("| ID | Krav | Prio | Våg | Ursprung | Status |\n|---|---|---|---|---|---|\n");
    for (Requirement r : registry.requirements()) {
      if (r.chapter() != chapter) {
        continue;
      }
      out.append("| ")
          .append(r.id())
          .append(" | ")
          .append(r.text().replace("|", "\\|"))
          .append(" | ")
          .append(r.priority())
          .append(" | ")
          .append(r.wave())
          .append(" | ")
          .append(r.origin())
          .append(" | ")
          .append(r.status())
          .append(" |\n");
    }
    return out.toString();
  }
}
