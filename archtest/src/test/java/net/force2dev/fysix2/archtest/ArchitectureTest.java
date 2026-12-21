package net.force2dev.fysix2.archtest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.core.importer.Location;
import com.tngtech.archunit.core.importer.Locations;
import com.tngtech.archunit.lang.ArchRule;
import java.io.File;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.Execution;
import org.junit.jupiter.api.parallel.ExecutionMode;

/**
 * The architecture rules, run against the program's classes and against planted faults. Its tests
 * share the classes imported once, and ArchUnit's are not known to be safe from two threads, so
 * they run one after another (docs/adr/0087).
 */
@Execution(ExecutionMode.SAME_THREAD)
class ArchitectureTest {

  private static final String ROOT = "net.force2dev.fysix2";
  private static final String SIM = ROOT + ".sim";
  private static final String FORMAT = ROOT + ".format";
  private static final String SESSION = ROOT + ".session";
  private static final String AI = ROOT + ".ai";
  private static final String CLIENT_CORE = ROOT + ".clientcore";
  private static final String EDITOR_CORE = ROOT + ".editorcore";
  private static final String TESTKIT = ROOT + ".testkit";
  private static final String CLIENT_GDX = ROOT + ".client.gdx";
  private static final String DESKTOP = ROOT + ".desktop";
  private static final String PLANTED = ROOT + ".archtest.planted";

  /** What a replay must reproduce exactly: every determinism rule applies. */
  private static final String[] DETERMINISTIC_MODULES = {SIM, FORMAT, AI, SESSION};

  /** The game modules: the rules about package layout apply to these. */
  private static final String[] GAME_MODULES = {SIM, FORMAT, AI, SESSION, CLIENT_CORE, EDITOR_CORE};

  /** Modules without graphics, audio or windowing on the class path. */
  private static final String[] PURE_MODULES = {
    SIM, FORMAT, AI, SESSION, CLIENT_CORE, EDITOR_CORE, TESTKIT
  };

  /** Everything that ends up in the game. */
  private static final String[] GAME_CODE = {
    SIM, FORMAT, AI, SESSION, CLIENT_CORE, EDITOR_CORE, CLIENT_GDX, DESKTOP
  };

  private static JavaClasses production;
  private static JavaClasses planted;

  @BeforeAll
  static void importClasses() {
    // The pure modules are on the class path. The libGDX modules are read as class files from
    // their build directories, so that this module stays free of libGDX.
    String gdxModuleClasses = System.getProperty("fysix.gdxModuleClasses");
    assertTrue(gdxModuleClasses != null, "system property fysix.gdxModuleClasses is not set");
    List<Location> locations = new ArrayList<>();
    for (String root : new String[] {SIM, FORMAT, AI, SESSION, CLIENT_CORE, EDITOR_CORE, TESTKIT}) {
      locations.addAll(Locations.ofPackage(root));
    }
    for (String directory : gdxModuleClasses.split(File.pathSeparator, -1)) {
      locations.add(Location.of(Path.of(directory)));
    }
    production =
        new ClassFileImporter()
            .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
            .importLocations(locations);
    planted = new ClassFileImporter().importPackages(PLANTED);
  }

  // Each rule fails on its own if it matches no classes, so a rule cannot pass by looking at
  // nothing.

  @Test
  void theRulesSeeEveryModuleOfTheGame() {
    for (String root : GAME_CODE) {
      assertTrue(
          production.stream().anyMatch(c -> c.getPackageName().startsWith(root)),
          "no classes were read from " + root);
    }
    assertTrue(
        production.stream().noneMatch(c -> c.getPackageName().startsWith(PLANTED)),
        "the planted violations must not be among the real classes");
  }

  @Test
  @Krav({"FX_R04.03", "FX_R18.05"})
  void simulationFormatBotsAndSessionAreDeterministic() {
    for (String root : DETERMINISTIC_MODULES) {
      ArchitectureRules.noWallClock(root).check(production);
      ArchitectureRules.strictMathOnly(root).check(production);
      ArchitectureRules.seededRandomOnly(root).check(production);
      ArchitectureRules.stableIterationOrder(root).check(production);
      ArchitectureRules.singleThreaded(root).check(production);
      ArchitectureRules.noMutableStaticState(root).check(production);
    }
  }

  /**
   * Client logic may use {@code Math} and its own order of things: what it computes is only shown.
   * It still takes time and randomness from its caller, so that a scene can be rebuilt exactly in a
   * test.
   */
  @Test
  void clientLogicTakesTimeAndRandomnessFromItsCaller() {
    ArchitectureRules.noWallClock(CLIENT_CORE).check(production);
    ArchitectureRules.seededRandomOnly(CLIENT_CORE).check(production);
    ArchitectureRules.singleThreaded(CLIENT_CORE).check(production);
    ArchitectureRules.noMutableStaticState(CLIENT_CORE).check(production);
  }

  /**
   * The editor's logic is not replayed, but what it computes is saved and must come out the same on
   * every platform: it reads no clock, uses no randomness without a seed, no {@code Math}, no
   * collections of unstable order, no threads and no state that outlives a document
   * (docs/adr/0058).
   */
  @Test
  void editorLogicComputesTheSameEverywhereAndKeepsNoStaticState() {
    ArchitectureRules.strictMathOnly(EDITOR_CORE).check(production);
    ArchitectureRules.stableIterationOrder(EDITOR_CORE).check(production);
    ArchitectureRules.noWallClock(EDITOR_CORE).check(production);
    ArchitectureRules.seededRandomOnly(EDITOR_CORE).check(production);
    ArchitectureRules.singleThreaded(EDITOR_CORE).check(production);
    ArchitectureRules.noMutableStaticState(EDITOR_CORE).check(production);
  }

  @Test
  @Krav("FX_R18.03")
  void pureModulesHaveNoPresentationCode() {
    for (String root : PURE_MODULES) {
      ArchitectureRules.noPresentationLibraries(root).check(production);
    }
  }

  @Test
  @Krav({"FX_R18.03", "FX_R05.15"})
  void gameModulesShowOnlyTheirApi() {
    for (String root : GAME_MODULES) {
      ArchitectureRules.onlyApiAndInternalPackages(root).check(production);
      ArchitectureRules.internalsStayInside(root, ROOT).check(production);
    }
  }

  @Test
  @Krav("FX_R18.10")
  void nothingInTheGameWritesStraightToTheConsole() {
    for (String root : GAME_CODE) {
      ArchitectureRules.noConsoleOutput(root).check(production);
    }
  }

  @Test
  @Krav("FX_R18.04")
  void theSimulationIsBuiltOnNothingButJavaAndTheGamesOwnCode() {
    ArchitectureRules.ownCodeOnly(SIM, ROOT).check(production);
  }

  @Test
  @Krav("FX_R18.03")
  void theBotTheMatchAndTheClientLogicUseNoLibraryFromOutsideTheGame() {
    // No graphics or sound library can come in by another name (the auditor's MP3 decoder). The
    // file formats alone use a library, for JSON.
    for (String module : new String[] {AI, SESSION, CLIENT_CORE, EDITOR_CORE}) {
      ArchitectureRules.ownCodeOnly(module, ROOT).check(production);
    }
    // The file formats use the JSON library, and nothing else from outside.
    ArchitectureRules.ownCodeOnly(FORMAT, ROOT, List.of("com.fasterxml.jackson")).check(production);
  }

  @Test
  @Krav("FX_R18.03")
  void theRuleForAModuleBuiltOnALibraryStillCatchesAnyOther() {
    assertReportsEach(
        ArchitectureRules.ownCodeOnly(PLANTED + ".sim", PLANTED, List.of("com.fasterxml.jackson")),
        "usesALibraryFromOutside");
  }

  @Test
  @Krav("FX_R19.07")
  void nothingInTheGameUsesTheNetwork() {
    for (String root : GAME_CODE) {
      ArchitectureRules.noNetwork(root).check(production);
    }
  }

  @Test
  @Krav("FX_R18.02")
  void theLibGdxModulesReachThePlatformOnlyThroughLibGdx() {
    for (String root : new String[] {CLIENT_GDX, DESKTOP}) {
      ArchitectureRules.platformOnlyThroughLibGdx(root).check(production);
    }
  }

  @Test
  @Krav("FX_R18.02")
  void thePlatformRuleCatchesEveryPlantedWayPastLibGdx() {
    assertReportsEach(
        ArchitectureRules.platformOnlyThroughLibGdx(PLANTED + ".gdx"),
        "usesAwt",
        "usesSwing",
        "usesJavaFx",
        "usesLwjgl",
        "usesJavaSound",
        "usesImageIo");
  }

  @Test
  @Krav("FX_R18.15")
  void theEditorsInterfaceIsBuiltWithScene2dAndVisUi() {
    assertEquals(
        List.of(), ArchitectureRules.uiLibrariesMissing(production, CLIENT_GDX + ".editor"));
    ArchitectureRules.editorWidgetsFromVisUi(CLIENT_GDX + ".editor").check(production);
  }

  @Test
  @Krav("FX_R18.15")
  void theEditorRulesCatchAPlantedInterfaceBuiltWithoutVisUi() {
    assertEquals(
        List.of("com.kotcrab.vis.ui"),
        ArchitectureRules.uiLibrariesMissing(planted, PLANTED + ".editor"));
    assertReportsEach(
        ArchitectureRules.editorWidgetsFromVisUi(PLANTED + ".editor"), "makesAPlainLabel");
  }

  @Test
  @Krav("FX_R18.15")
  void theEditorRulesCatchAPlantedInterfaceBuiltWithoutScene2d() {
    assertEquals(
        List.of("com.badlogic.gdx.scenes.scene2d"),
        ArchitectureRules.uiLibrariesMissing(planted, PLANTED + ".visonlyeditor"),
        "the planted VisOnlyEditor uses VisUI and no scene2d");
  }

  // The tests below run the same rules against classes that break them on purpose, and require
  // every planted violation to be reported by name. If a rule stops detecting one, or the
  // fixture disappears, they fail.

  private static void assertReportsEach(ArchRule rule, String... plantedMembers) {
    AssertionError error = assertThrows(AssertionError.class, () -> rule.check(planted));
    for (String member : plantedMembers) {
      // The whole name, so that a planted usesRandom is not found inside usesRandomUuid.
      assertTrue(
          java.util.regex.Pattern.compile("\\b" + java.util.regex.Pattern.quote(member) + "\\b")
              .matcher(error.getMessage())
              .find(),
          "the rule did not report the planted violation '" + member + "':\n" + error.getMessage());
    }
  }

  @Test
  @Krav("FX_R04.03")
  void wallClockRuleCatchesEveryPlantedViolation() {
    assertReportsEach(
        ArchitectureRules.noWallClock(PLANTED + ".sim"),
        "callsNanoTime",
        "callsCurrentTimeMillis",
        "referencesNanoTime",
        "usesDate",
        "usesInstant",
        "usesGregorianCalendar",
        "readsFileTime",
        "usesTimer");
  }

  @Test
  @Krav("FX_R18.05")
  void strictMathRuleCatchesEveryPlantedViolation() {
    assertReportsEach(
        ArchitectureRules.strictMathOnly(PLANTED + ".sim"), "callsMath", "referencesMath");
  }

  @Test
  @Krav("FX_R18.05")
  void seededRandomRuleCatchesEveryPlantedViolation() {
    assertReportsEach(
        ArchitectureRules.seededRandomOnly(PLANTED + ".sim"),
        "usesRandom",
        "usesUnseededSplittableRandom",
        "usesShuffleWithoutRandom",
        "usesDefaultGenerator",
        "usesRandomUuid");
  }

  @Test
  @Krav("FX_R18.05")
  void iterationOrderRuleCatchesEveryPlantedViolation() {
    assertReportsEach(
        ArchitectureRules.stableIterationOrder(PLANTED + ".sim"),
        "usesHashMap",
        "usesHashSet",
        "usesIdentityHashMap",
        "usesHashtable",
        "usesWeakHashMap",
        "usesSetOf",
        "usesSetCopyOf",
        "usesMapOf",
        "usesMapOfEntries",
        "usesMapCopyOf",
        "usesCollectorsToSet",
        "usesCollectorsToMap",
        "usesCollectorsGroupingBy",
        "usesCollectorsGroupingByConcurrent",
        "usesCollectorsToConcurrentMap",
        "usesCollectorsToUnmodifiableSet",
        "usesCollectorsToUnmodifiableMap",
        "usesProperties",
        "usesIdentityHashCode");
  }

  @Test
  @Krav("FX_R04.03")
  void threadRuleCatchesEveryPlantedViolation() {
    assertReportsEach(
        ArchitectureRules.singleThreaded(PLANTED + ".sim"),
        "usesThread",
        "usesConcurrentMap",
        "usesParallelStream",
        "usesStreamParallel",
        "usesParallelSort");
  }

  @Test
  @Krav("FX_R04.03")
  void staticStateRuleCatchesThePlantedViolation() {
    assertReportsEach(ArchitectureRules.noMutableStaticState(PLANTED + ".sim"), "counter");
  }

  @Test
  @Krav("FX_R18.10")
  void consoleRuleCatchesEveryPlantedViolation() {
    assertReportsEach(
        ArchitectureRules.noConsoleOutput(PLANTED + ".sim"),
        "printsToStandardOut",
        "printsToStandardError",
        "printsAStackTrace",
        "asksForTheConsole",
        "writesToTheOutputDescriptor",
        "writesToTheErrorDescriptor",
        "dumpsTheStack",
        "logsThroughTheWindowLibrary");
  }

  @Test
  @Krav("FX_R18.04")
  void ownCodeRuleCatchesThePlantedViolation() {
    assertReportsEach(
        ArchitectureRules.ownCodeOnly(PLANTED + ".sim", PLANTED), "usesALibraryFromOutside");
  }

  @Test
  @Krav("FX_R19.07")
  void networkRuleCatchesThePlantedViolation() {
    assertReportsEach(
        ArchitectureRules.noNetwork(PLANTED + ".sim"),
        "usesTheNetwork",
        "opensASocketChannel",
        "usesSecureSockets",
        "usesTheWindowLibrarysNetwork",
        "usesTheWindowLibrarysNetPackage",
        "opensAServerSocketChannel",
        "opensADatagramChannel",
        "opensAnAsynchronousSocketChannel",
        "opensAnAsynchronousServerSocketChannel");
  }

  @Test
  @Krav("FX_R18.03")
  void presentationRuleCatchesThePlantedViolation() {
    assertReportsEach(
        ArchitectureRules.noPresentationLibraries(PLANTED + ".sim"),
        "usesPresentationCode",
        "usesSwing",
        "usesJavaSound",
        "usesImageIo",
        "usesTheWindowLibrarysGraphics",
        "usesLwjgl");
  }

  @Test
  @Krav("FX_R18.10")
  void noCatchBlockInTheProgramSwallowsItsError() throws java.io.IOException {
    List<String> swallowing = new ArrayList<>();
    List<String> scanned = new ArrayList<>();
    try (var modules = java.nio.file.Files.list(java.nio.file.Path.of(".."))) {
      for (java.nio.file.Path module : modules.sorted().toList()) {
        java.nio.file.Path main = module.resolve("src/main/java");
        if (java.nio.file.Files.isDirectory(main)) {
          scanned.add(module.getFileName().toString());
          swallowing.addAll(CatchBlocks.swallowing(main));
        }
      }
    }
    // Every module with code of its own; a new one must be added here.
    assertEquals(
        List.of(
            "ai",
            "client-core",
            "client-gdx",
            "desktop",
            "editor-core",
            "format",
            "kravtool",
            "lab",
            "session",
            "sim",
            "testkit"),
        scanned,
        "the modules whose catch blocks were read");
    assertEquals(List.of(), swallowing, "catch blocks that neither throw nor log");
  }

  @Test
  @Krav("FX_R18.10")
  void theCatchBlockRuleFindsThePlantedSwallowedError() {
    assertEquals(
        List.of(
            "Violations.java:" + plantedSwallowLine("swallowsAnError"),
            "Violations.java:" + plantedSwallowLine("logsAnErrorWhereNoOneLooks"),
            "Violations.java:" + plantedSwallowLine("onlySaysItWouldThrow")),
        CatchBlocks.swallowing(
            java.nio.file.Path.of("src/test/java/net/force2dev/fysix2/archtest/planted")));
  }

  /** The line of the catch block in a planted method. */
  private static int plantedSwallowLine(String method) {
    try {
      List<String> lines =
          java.nio.file.Files.readAllLines(
              java.nio.file.Path.of(
                  "src/test/java/net/force2dev/fysix2/archtest/planted/sim/Violations.java"));
      boolean inside = false;
      for (int i = 0; i < lines.size(); i++) {
        inside |= lines.get(i).contains(" " + method + "(");
        if (inside && lines.get(i).contains("catch (NumberFormatException e)")) {
          return i + 1;
        }
      }
    } catch (java.io.IOException e) {
      throw new java.io.UncheckedIOException(e);
    }
    throw new AssertionError("the planted catch block is gone");
  }

  @Test
  @Krav("FX_R18.03")
  void packageLayoutRuleCatchesThePlantedViolation() {
    assertReportsEach(ArchitectureRules.onlyApiAndInternalPackages(PLANTED + ".sim"), "Violations");
  }

  @Test
  @Krav("FX_R18.03")
  void internalPackageRuleCatchesThePlantedViolation() {
    assertReportsEach(ArchitectureRules.internalsStayInside(PLANTED + ".sim", PLANTED), "Intruder");
  }

  /**
   * The modules whose words the player never sees, which the rule on Swedish literals leaves out:
   * the requirement tables, the physics lab's reports and the tests' helpers. Every other module is
   * read, a new one too.
   */
  private static final List<String> NOT_SHOWN = List.of("kravtool", "lab", "testkit");

  /** The modules the rule on Swedish literals reads. */
  private static List<String> shownModules() {
    List<String> modules = new ArrayList<>();
    try (var all = java.nio.file.Files.list(Path.of(".."))) {
      for (Path module : all.sorted().toList()) {
        String name = module.getFileName().toString();
        if (java.nio.file.Files.isDirectory(module.resolve("src/main/java"))
            && !NOT_SHOWN.contains(name)) {
          modules.add(name);
        }
      }
    } catch (java.io.IOException e) {
      throw new java.io.UncheckedIOException(e);
    }
    return modules;
  }

  private static java.util.Map<String, String> texts(String language) {
    Path file = Path.of("../assets/text/" + language + ".json");
    try (var in = java.nio.file.Files.newInputStream(file)) {
      return net.force2dev.fysix2.format.api.Formats.readTexts(in, file.toString()).texts();
    } catch (java.io.IOException e) {
      throw new java.io.UncheckedIOException(e);
    }
  }

  /** The words that mark a literal as Swedish: the Swedish texts' words that the English lack. */
  private static java.util.Set<String> swedishWords() {
    java.util.Set<String> words = SwedishLiterals.words(texts("sv").values());
    words.removeAll(SwedishLiterals.words(texts("en").values()));
    return words;
  }

  private static List<String> swedishLiterals(List<SwedishLiterals.Exemption> exempt) {
    List<String> found = new ArrayList<>();
    for (String module : shownModules()) {
      found.addAll(
          SwedishLiterals.found(Path.of("..", module, "src/main/java"), swedishWords(), exempt));
    }
    return found;
  }

  @Test
  @Krav("FX_R16.09")
  void noInterfaceTextIsWrittenInSwedishInTheCodeButOnlyInTheTextFiles() {
    assertTrue(swedishWords().containsAll(List.of("spela", "avsluta", "tillbaka", "liv")));
    assertTrue(
        shownModules().containsAll(List.of("client-core", "client-gdx", "desktop", "sim")),
        "the game's modules are read: " + shownModules());
    assertEquals(
        List.of(),
        swedishLiterals(SwedishLiterals.EXEMPT),
        "Swedish words in the code; they belong in assets/text/sv.json, with their English in"
            + " en.json");
    // Every literal let stand is still there, so that the list says what the code holds.
    List<String> all = swedishLiterals(List.of());
    for (SwedishLiterals.Exemption exemption : SwedishLiterals.EXEMPT) {
      assertTrue(
          all.stream()
              .anyMatch(
                  f ->
                      f.startsWith(exemption.file() + ":")
                          && f.endsWith(": \"" + exemption.literal() + "\"")),
          "no longer in the code: " + exemption);
    }
  }

  @Test
  @Krav("FX_R16.09")
  void theRuleOnSwedishLiteralsFindsThePlantedWordsAndNothingElse() {
    Path planted = Path.of("src/test/java/net/force2dev/fysix2/archtest/planted/text");
    assertEquals(
        List.of(
            "Words.java:" + plantedLine("return \"Avsluta\";") + ": \"Avsluta\"",
            "Words.java:" + plantedLine("return \"Sköld \"") + ": \"Sköld \"",
            "Words.java:" + plantedLine("return \"W/S väljer") + ": \"W/S väljer, A/D ändrar\""),
        SwedishLiterals.found(planted, swedishWords(), List.of()));
  }

  /** The line of the planted words that holds a piece of code. */
  private static int plantedLine(String code) {
    try {
      List<String> lines =
          java.nio.file.Files.readAllLines(
              Path.of("src/test/java/net/force2dev/fysix2/archtest/planted/text/Words.java"));
      for (int i = 0; i < lines.size(); i++) {
        if (lines.get(i).contains(code)) {
          return i + 1;
        }
      }
    } catch (java.io.IOException e) {
      throw new java.io.UncheckedIOException(e);
    }
    throw new AssertionError("the planted words are gone: " + code);
  }

  @Test
  @Krav("FX_R18.18")
  void namesInTheGamesCodeAreInEnglish() {
    EnglishNames.namesAreEnglish(swedishWords(), GAME_CODE).check(production);
  }

  @Test
  @Krav("FX_R18.18")
  void theRuleOnNamesReportsEveryPlantedSwedishNameAndNoEnglishOne() {
    ArchRule rule = EnglishNames.namesAreEnglish(swedishWords(), PLANTED + ".names");
    assertReportsEach(rule, "Avsluta", "livKvar", "spelaIgen");
    AssertionError error = assertThrows(AssertionError.class, () -> rule.check(planted));
    for (String english : List.of("shieldLeft", "kravCheck", "playAgain")) {
      assertTrue(!error.getMessage().contains(english), english + ":\n" + error.getMessage());
    }
  }
}
