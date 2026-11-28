package net.force2dev.fysix2.archtest;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.lang.ArchRule;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class ArchitectureTest {

  private static final String ROOT = "net.force2dev.fysix2";
  private static final String SIM = ROOT + ".sim";
  private static final String FORMAT = ROOT + ".format";
  private static final String TESTKIT = ROOT + ".testkit";
  private static final String PLANTED = ROOT + ".archtest.planted";

  /** The game modules: rules about determinism and package layout apply to these. */
  private static final String[] GAME_MODULES = {SIM, FORMAT};

  private static JavaClasses production;
  private static JavaClasses planted;

  @BeforeAll
  static void importClasses() {
    production =
        new ClassFileImporter()
            .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
            .importPackages(SIM, FORMAT, TESTKIT);
    planted = new ClassFileImporter().importPackages(PLANTED);
  }

  // Each rule fails on its own if it matches no classes, so a rule cannot pass by looking at
  // nothing.

  @Test
  @Krav({"FX_R04.03", "FX_R18.05"})
  void simulationAndFormatAreDeterministic() {
    for (String root : GAME_MODULES) {
      ArchitectureRules.noWallClock(root).check(production);
      ArchitectureRules.strictMathOnly(root).check(production);
      ArchitectureRules.seededRandomOnly(root).check(production);
      ArchitectureRules.stableIterationOrder(root).check(production);
      ArchitectureRules.singleThreaded(root).check(production);
      ArchitectureRules.noMutableStaticState(root).check(production);
    }
  }

  @Test
  @Krav("FX_R18.03")
  void pureModulesHaveNoPresentationCode() {
    for (String root : new String[] {SIM, FORMAT, TESTKIT}) {
      ArchitectureRules.noPresentationLibraries(root).check(production);
    }
  }

  @Test
  @Krav("FX_R18.03")
  void gameModulesShowOnlyTheirApi() {
    for (String root : GAME_MODULES) {
      ArchitectureRules.onlyApiAndInternalPackages(root).check(production);
      ArchitectureRules.internalsStayInside(root, ROOT).check(production);
    }
  }

  // The tests below run the same rules against classes that break them on purpose, and require
  // every planted violation to be reported by name. If a rule stops detecting one, or the
  // fixture disappears, they fail.

  private static void assertReportsEach(ArchRule rule, String... plantedMembers) {
    AssertionError error = assertThrows(AssertionError.class, () -> rule.check(planted));
    for (String member : plantedMembers) {
      assertTrue(
          error.getMessage().contains(member),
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
        "readsFileTime");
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
        "usesSetOf",
        "usesMapOf",
        "usesCollectorsToSet",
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
        "usesParallelSort");
  }

  @Test
  @Krav("FX_R04.03")
  void staticStateRuleCatchesThePlantedViolation() {
    assertReportsEach(ArchitectureRules.noMutableStaticState(PLANTED + ".sim"), "counter");
  }

  @Test
  @Krav("FX_R18.03")
  void presentationRuleCatchesThePlantedViolation() {
    assertReportsEach(
        ArchitectureRules.noPresentationLibraries(PLANTED + ".sim"), "usesPresentationCode");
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
}
