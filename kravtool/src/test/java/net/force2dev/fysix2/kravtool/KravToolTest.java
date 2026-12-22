package net.force2dev.fysix2.kravtool;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Runs the tool against small repositories, most of them broken on purpose. */
@Krav("FX_R18.21")
class KravToolTest {

  private static final String HEADER = "version: \"0.2\"\nkrav:\n";

  /** Built at run time so that this file itself contains no line that looks like a citation. */
  private static final String ANNOTATION = "@" + "Krav";

  private static String citing(String ids) {
    return "  @Test\n  " + ANNOTATION + "(" + ids + ")\n  void works() {}\n";
  }

  @TempDir Path root;

  private static String entry(String id, String status) {
    return "  - id: "
        + id
        + "\n    text: \"Spelet ska göra något.\"\n    prio: Ska\n    vag: W1\n"
        + "    ursprung: Förslag\n    status: "
        + status
        + "\n";
  }

  private void registry(String... entries) throws IOException {
    Files.createDirectories(root.resolve("docs/krav"));
    Files.writeString(root.resolve(KravTool.REGISTRY), HEADER + String.join("", entries));
  }

  private void testSource(String name, String body) throws IOException {
    Path dir = root.resolve("sim/src/test/java/x");
    Files.createDirectories(dir);
    Files.writeString(
        dir.resolve(name + ".java"), "package x;\nclass " + name + " {\n" + body + "}\n");
  }

  private void specification(String content) throws IOException {
    Files.writeString(root.resolve(KravTool.SPECIFICATION), content);
  }

  private List<String> check() {
    ByteArrayOutputStream sink = new ByteArrayOutputStream();
    return KravTool.check(root, new PrintStream(sink, true, StandardCharsets.UTF_8));
  }

  private static void assertOneProblemContaining(List<String> problems, String fragment) {
    assertEquals(1, problems.size(), problems.toString());
    assertTrue(problems.get(0).contains(fragment), problems.toString());
  }

  @Test
  void aConsistentRepositoryPasses() throws IOException {
    registry(entry("FX_R01.01", "klar"), entry("FX_R01.02", "planerad"));
    testSource("ATest", citing("\"FX_R01.01\""));
    specification("# Spec\n\n<!-- KRAV-TABELL kapitel=01 -->\n<!-- /KRAV-TABELL -->\n");
    assertEquals(List.of(), KravTool.generate(root));
    assertEquals(List.of(), check());

    String matrix = Files.readString(root.resolve(KravTool.MATRIX));
    assertTrue(matrix.contains("| FX_R01.01 | Ska | klar | `ATest.works` | – |"), matrix);
    assertTrue(matrix.contains("| W1 | 2 | 1 | 1 | 0 |"), matrix);
    String spec = Files.readString(root.resolve(KravTool.SPECIFICATION));
    assertTrue(
        spec.contains("| FX_R01.02 | Spelet ska göra något. | Ska | W1 | Förslag | planerad |"),
        spec);
  }

  @Test
  void aDoneRequirementWithoutTestOrHumanCheckFails() throws IOException {
    registry(entry("FX_R01.01", "klar"));
    KravTool.generate(root);
    assertOneProblemContaining(check(), "FX_R01.01: status is 'klar' but no test cites it");
  }

  private void humanCheck(String content) throws IOException {
    Files.createDirectories(root.resolve("docs/waves/W0"));
    Files.writeString(root.resolve("docs/waves/W0/kontroll.md"), content);
  }

  private static final String MANUAL = "    manuell: docs/waves/W0/kontroll.md\n";

  @Test
  void aDoneRequirementWithASignedHumanCheckPasses() throws IOException {
    registry(entry("FX_R01.01", "klar") + MANUAL);
    humanCheck("- FX_R01.01: godkänt av Anna Andersson 2026-12-01\n");
    KravTool.generate(root);
    assertEquals(List.of(), check());
  }

  @Test
  void aDoneRequirementWhoseHumanCheckIsNotSignedFails() throws IOException {
    registry(entry("FX_R01.01", "klar") + MANUAL);
    for (String unsigned :
        new String[] {
          "",
          "FX_R01.01 är INTE kontrollerat.\n",
          "- FX_R01.01: godkänt av ______ ÅÅÅÅ-MM-DD\n",
          "- FX_R01.01: godkänt av 2026-12-01\n".replace("av 2026", "av\n2026"),
          "- FX_R01.01: inte godkänt av Anna Andersson 2026-12-01\n",
          "- FX_R01.01: Ej godkänt av Anna Andersson 2026-12-01\n",
          "- FX_R01.011: godkänt av Anna Andersson 2026-12-01\n",
          "- FX_R01.01.02: godkänt av Anna Andersson 2026-12-01\n"
        }) {
      humanCheck(unsigned);
      KravTool.generate(root);
      assertOneProblemContaining(check(), "has no line 'FX_R01.01: godkänt av");
    }
  }

  @Test
  void aRequirementInProgressMayPointToAnUnsignedHumanCheck() throws IOException {
    registry(entry("FX_R01.01", "pågår") + MANUAL);
    humanCheck("- FX_R01.01: ☐ väntar på kontroll\n");
    KravTool.generate(root);
    assertEquals(List.of(), check());
  }

  @Test
  void citationsAreFoundInEveryFormButNotInCommentsOrStrings() throws IOException {
    registry(
        entry("FX_R01.01", "klar"),
        entry("FX_R01.02", "klar"),
        entry("FX_R01.03", "klar"),
        entry("FX_R01.04", "planerad"));
    testSource(
        "ATest",
        "  @Test "
            + ANNOTATION
            + "(\"FX_R01.01\") void sameLine() {}\n"
            + "  @Test\n  "
            + ANNOTATION
            + "(value = {\"FX_R01.02\", \"FX_R01.03\"})\n  void named() {}\n"
            + "  // "
            + ANNOTATION
            + "(\"FX_R09.98\") in a comment\n"
            + "  String s = \""
            + ANNOTATION
            + "(\\\"FX_R09.99\\\")\";\n");
    KravTool.generate(root);
    assertEquals(List.of(), check());
    String matrix = Files.readString(root.resolve(KravTool.MATRIX));
    assertTrue(matrix.contains("| FX_R01.01 | Ska | klar | `ATest.sameLine` |"), matrix);
    assertTrue(matrix.contains("| FX_R01.03 | Ska | klar | `ATest.named` |"), matrix);
    assertTrue(matrix.contains("| FX_R01.04 | Ska | planerad | – |"), matrix);
  }

  // Windows compares paths without regard to case, macOS and Linux with it; the matrix must come
  // out the same on each, so the files are read in the order of their path's text. "LookW" comes
  // before "Looks" by text ('W' before 's'), and after it when case is ignored.
  @Test
  void theMatrixListsTestsInTheTextOrderOfTheirPathsOnEverySystem() throws IOException {
    registry(entry("FX_R01.01", "klar"));
    testSource("LooksTest", citing("\"FX_R01.01\""));
    testSource("LookWordsTest", citing("\"FX_R01.01\""));
    KravTool.generate(root);
    String matrix = Files.readString(root.resolve(KravTool.MATRIX));
    assertTrue(
        matrix.contains("| FX_R01.01 | Ska | klar | `LookWordsTest.works`, `LooksTest.works` |"),
        matrix);
  }

  @Test
  void aHumanCheckThatPointsToAMissingFileFails() throws IOException {
    registry(entry("FX_R01.01", "klar") + "    manuell: docs/waves/W0/saknas.md\n");
    KravTool.generate(root);
    assertOneProblemContaining(check(), "manuell points to a missing file");
  }

  @Test
  void aTestCitingAnUnknownRequirementFails() throws IOException {
    registry(entry("FX_R01.01", "planerad"));
    testSource("ATest", citing("{\"FX_R01.01\", \"FX_R09.99\"}"));
    KravTool.generate(root);
    assertOneProblemContaining(check(), "cites unknown requirement FX_R09.99");
  }

  @Test
  void testsInHiddenFoldersSuchAsAnAgentsWorktreeAreNotCounted() throws IOException {
    registry(entry("FX_R01.01", "planerad"));
    testSource("ATest", citing("\"FX_R01.01\""));
    // A copy of the repository in a hidden folder, as an agent's git worktree is, cites more.
    Path copy = root.resolve(".claude/worktrees/agent/sim/src/test/java/x");
    Files.createDirectories(copy);
    Files.writeString(
        copy.resolve("BTest.java"),
        "package x;\nclass BTest {\n" + citing("{\"FX_R01.01\", \"FX_R09.99\"}") + "}\n");
    KravTool.generate(root);
    assertEquals(List.of(), check(), "the hidden copy is no part of the repository");
  }

  @Test
  void aTestCitingADroppedRequirementFails() throws IOException {
    registry(entry("FX_R01.01", "struken"));
    testSource("ATest", citing("\"FX_R01.01\""));
    KravTool.generate(root);
    assertOneProblemContaining(check(), "cites dropped requirement FX_R01.01");
  }

  @Test
  void duplicateAndMalformedEntriesFail() throws IOException {
    registry(
        entry("FX_R01.01", "planerad"),
        entry("FX_R01.01", "planerad"),
        entry("FX-1", "planerad"),
        entry("FX_R01.02", "nästan"),
        entry("FX_R01.03.01", "planerad"),
        entry("FX_R01.04", "planerad").replace("vag: W1", "vag: M3"));
    List<String> problems =
        Registry.parse(Files.readString(root.resolve(KravTool.REGISTRY))).problems();
    assertEquals(5, problems.size(), problems.toString());
    assertTrue(problems.get(0).contains("FX_R01.01: duplicate id"), problems.toString());
    assertTrue(problems.get(1).contains("invalid requirement id 'FX-1'"), problems.toString());
    assertTrue(problems.get(2).contains("FX_R01.02: unknown status"), problems.toString());
    assertTrue(problems.get(3).contains("FX_R01.04: vag must be one of"), problems.toString());
    assertTrue(
        problems.get(4).contains("FX_R01.03.01: parent requirement FX_R01.03 does not exist"),
        problems.toString());
  }

  @Test
  void aProposalAwaitingTheCustomersWordIsAnOriginOfItsOwn() throws IOException {
    registry(
        entry("FX_R01.01", "planerad").replace("ursprung: Förslag", "ursprung: Obekräftat"),
        entry("FX_R01.02", "planerad").replace("ursprung: Förslag", "ursprung: Gissning"));
    List<String> problems =
        Registry.parse(Files.readString(root.resolve(KravTool.REGISTRY))).problems();
    assertOneProblemContaining(problems, "FX_R01.02: unknown ursprung 'Gissning'");
  }

  @Test
  void theWaveW9bLiesBetweenW9AndW10InTheMatrix() throws IOException {
    registry(
        entry("FX_R01.01", "planerad").replace("vag: W1", "vag: W10"),
        entry("FX_R01.02", "planerad").replace("vag: W1", "vag: W9b"),
        entry("FX_R01.03", "planerad").replace("vag: W1", "vag: W9"));
    assertEquals(
        List.of(),
        Registry.parse(Files.readString(root.resolve(KravTool.REGISTRY))).problems(),
        "W9b is a wave of its own (docs/adr/0107)");
    KravTool.generate(root);
    String matrix = Files.readString(root.resolve(KravTool.MATRIX));
    int w9 = matrix.indexOf("\n## W9\n");
    int w9b = matrix.indexOf("\n## W9b\n");
    int w10 = matrix.indexOf("\n## W10\n");
    assertTrue(w9 >= 0 && w9 < w9b && w9b < w10, matrix);
    int row9 = matrix.indexOf("| W9 |");
    int row9b = matrix.indexOf("| W9b |");
    int row10 = matrix.indexOf("| W10 |");
    assertTrue(row9 >= 0 && row9 < row9b && row9b < row10, matrix);
  }

  @Test
  void staleGeneratedDocumentsFail() throws IOException {
    registry(entry("FX_R01.01", "planerad"));
    specification("<!-- KRAV-TABELL kapitel=01 -->\n<!-- /KRAV-TABELL -->\n");
    KravTool.generate(root);
    registry(entry("FX_R01.01", "pågår"));
    List<String> problems = check();
    assertEquals(2, problems.size(), problems.toString());
    assertTrue(problems.get(0).contains("matris.md is out of date"), problems.toString());
    assertTrue(problems.get(1).contains("has stale tables"), problems.toString());
  }

  @Test
  void aChapterWithRequirementsButNoTableInTheSpecificationFails() throws IOException {
    registry(entry("FX_R01.01", "planerad"), entry("FX_R02.01", "planerad"));
    specification("<!-- KRAV-TABELL kapitel=01 -->\n<!-- /KRAV-TABELL -->\n");
    KravTool.generate(root);
    assertOneProblemContaining(check(), "has no table block for chapter 2");
  }

  @Test
  void annotationsOnClassesAndMethodsAreBothFound() throws IOException {
    registry(entry("FX_R01.01", "klar"), entry("FX_R01.02", "klar"));
    Path dir = root.resolve("format/src/test/java/y");
    Files.createDirectories(dir);
    Files.writeString(
        dir.resolve("BTest.java"),
        """
        package y;
        %1$s("FX_R01.02")
        class BTest {
          @Test
          %1$s("FX_R01.01")
          void first() {}
        }
        """
            .formatted(ANNOTATION));
    KravTool.generate(root);
    assertEquals(List.of(), check());
    String matrix = Files.readString(root.resolve(KravTool.MATRIX));
    assertTrue(matrix.contains("| FX_R01.01 | Ska | klar | `BTest.first` |"), matrix);
    assertTrue(matrix.contains("| FX_R01.02 | Ska | klar | `BTest` |"), matrix);
  }
}
