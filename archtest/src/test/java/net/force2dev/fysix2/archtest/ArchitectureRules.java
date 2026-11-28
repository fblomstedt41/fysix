package net.force2dev.fysix2.archtest;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import com.tngtech.archunit.lang.ArchRule;

/**
 * The architecture rules that Gradle's module dependencies cannot express.
 *
 * <p>Each rule takes the root package it applies to, so that the same rule can be run against the
 * real code and against deliberately broken fixture classes that prove the rule bites.
 */
final class ArchitectureRules {

  private ArchitectureRules() {}

  /** Simulation and format code must be deterministic: no wall clock (FX_R04.03). */
  static ArchRule noWallClock(String root) {
    return noClasses()
        .that()
        .resideInAPackage(root + "..")
        .should()
        .callMethod(System.class, "currentTimeMillis")
        .orShould()
        .callMethod(System.class, "nanoTime")
        .orShould()
        .dependOnClassesThat()
        .resideInAPackage("java.time..")
        .as("code in " + root + " must not read the clock (FX_R04.03)");
  }

  /** {@code Math} may differ between platforms; {@code StrictMath} does not (FX_R18.05). */
  static ArchRule strictMathOnly(String root) {
    return noClasses()
        .that()
        .resideInAPackage(root + "..")
        .should()
        .dependOnClassesThat()
        .belongToAnyOf(Math.class)
        .as("code in " + root + " must use StrictMath instead of Math (FX_R18.05)");
  }

  /** Unseeded randomness and hash-ordered collections make runs differ (FX_R18.05). */
  static ArchRule noUnseededRandomOrHashOrder(String root) {
    return noClasses()
        .that()
        .resideInAPackage(root + "..")
        .should()
        .dependOnClassesThat()
        .belongToAnyOf(
            java.util.Random.class,
            java.util.concurrent.ThreadLocalRandom.class,
            java.security.SecureRandom.class,
            java.util.HashMap.class,
            java.util.HashSet.class,
            java.util.IdentityHashMap.class)
        .as(
            "code in "
                + root
                + " must use SplittableRandom with a seed and insertion-ordered collections"
                + " (FX_R18.05)");
  }

  /** Only a module's {@code api} package is visible to other modules (FX_R18.03). */
  static ArchRule internalsStayInside(String moduleRoot, String allRoot) {
    return noClasses()
        .that()
        .resideInAPackage(allRoot + "..")
        .and()
        .resideOutsideOfPackage(moduleRoot + "..")
        .should()
        .dependOnClassesThat()
        .resideInAPackage(moduleRoot + ".internal..")
        .as("only " + moduleRoot + " itself may use " + moduleRoot + ".internal (FX_R18.03)");
  }

  /** The pure modules must not touch graphics, audio or windowing (FX_R18.03). */
  static ArchRule noPresentationLibraries(String root) {
    return noClasses()
        .that()
        .resideInAPackage(root + "..")
        .should()
        .dependOnClassesThat()
        .resideInAnyPackage(
            "com.badlogic..", "org.lwjgl..", "java.awt..", "javax.swing..", "javax.sound..")
        .as("code in " + root + " must not use graphics, audio or windowing (FX_R18.03)");
  }
}
