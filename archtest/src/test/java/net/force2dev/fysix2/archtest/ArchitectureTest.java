package net.force2dev.fysix2.archtest;

import static org.junit.jupiter.api.Assertions.assertThrows;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class ArchitectureTest {

  private static final String ROOT = "net.force2dev.fysix2";
  private static final String SIM = ROOT + ".sim";
  private static final String FORMAT = ROOT + ".format";
  private static final String PLANTED = ROOT + ".archtest.planted";

  private static JavaClasses production;
  private static JavaClasses planted;

  @BeforeAll
  static void importClasses() {
    production =
        new ClassFileImporter()
            .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
            .importPackages(SIM, FORMAT);
    planted = new ClassFileImporter().importPackages(PLANTED);
  }

  @Test
  @Krav({"FX_R04.03", "FX_R18.05"})
  void simulationAndFormatAreDeterministic() {
    for (String root : new String[] {SIM, FORMAT}) {
      ArchitectureRules.noWallClock(root).allowEmptyShould(true).check(production);
      ArchitectureRules.strictMathOnly(root).allowEmptyShould(true).check(production);
      ArchitectureRules.noUnseededRandomOrHashOrder(root).allowEmptyShould(true).check(production);
    }
  }

  @Test
  @Krav("FX_R18.03")
  void pureModulesHaveNoPresentationCodeAndKeepInternalsPrivate() {
    for (String root : new String[] {SIM, FORMAT}) {
      ArchitectureRules.noPresentationLibraries(root).allowEmptyShould(true).check(production);
      ArchitectureRules.internalsStayInside(root, ROOT).allowEmptyShould(true).check(production);
    }
  }

  // The tests below run the same rules against classes that break them on purpose. If a rule ever
  // stops detecting its violation, these fail.

  @Test
  @Krav("FX_R04.03")
  void wallClockRuleCatchesAPlantedViolation() {
    assertThrows(
        AssertionError.class, () -> ArchitectureRules.noWallClock(PLANTED + ".sim").check(planted));
  }

  @Test
  @Krav("FX_R18.05")
  void strictMathRuleCatchesAPlantedViolation() {
    assertThrows(
        AssertionError.class,
        () -> ArchitectureRules.strictMathOnly(PLANTED + ".sim").check(planted));
  }

  @Test
  @Krav("FX_R18.05")
  void randomAndHashOrderRuleCatchesAPlantedViolation() {
    assertThrows(
        AssertionError.class,
        () -> ArchitectureRules.noUnseededRandomOrHashOrder(PLANTED + ".sim").check(planted));
  }

  @Test
  @Krav("FX_R18.03")
  void internalPackageRuleCatchesAPlantedViolation() {
    assertThrows(
        AssertionError.class,
        () -> ArchitectureRules.internalsStayInside(PLANTED + ".sim", PLANTED).check(planted));
  }

  @Test
  @Krav("FX_R18.03")
  void presentationRuleCatchesAPlantedViolation() {
    assertThrows(
        AssertionError.class,
        () -> ArchitectureRules.noPresentationLibraries(PLANTED + ".sim").check(planted));
  }
}
