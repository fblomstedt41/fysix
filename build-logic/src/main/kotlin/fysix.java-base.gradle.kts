// Conventions shared by every Java module: Java 21 toolchain, warnings as errors, Error Prone,
// formatting, JUnit, and the split between fast tests (every commit) and gate tests (every push).
import net.ltgt.gradle.errorprone.errorprone

plugins {
  java
  id("com.diffplug.spotless")
  id("net.ltgt.errorprone")
}

group = "net.force2dev.fysix2"

val libs = the<VersionCatalogsExtension>().named("libs")

java { toolchain { languageVersion = JavaLanguageVersion.of(21) } }

dependencies {
  "errorprone"(libs.findLibrary("errorprone-core").get())
  "testImplementation"(platform(libs.findLibrary("junit-bom").get()))
  "testImplementation"(libs.findLibrary("junit-jupiter").get())
  "testRuntimeOnly"(libs.findLibrary("junit-launcher").get())
}

tasks.withType<JavaCompile>().configureEach {
  options.encoding = "UTF-8"
  options.release = 21
  options.compilerArgs.addAll(listOf("-Xlint:all,-processing", "-Werror", "-parameters"))
  options.errorprone.disableWarningsInGeneratedCode = true
}

// Everything public in production code must be documented: the api packages are the contract
// between modules, and an undocumented contract cannot be reviewed.
tasks.named<JavaCompile>("compileJava") { options.compilerArgs.add("-Xdoclint:all/protected") }

// Fast tests: run by `quick` at every commit. Tests tagged "slow" or "render" are gate tests.
tasks.named<Test>("test") {
  useJUnitPlatform { excludeTags("slow", "render") }
}

val testSourceSet = the<SourceSetContainer>()["test"]

val gateTest =
    tasks.register<Test>("gateTest") {
      description = "Runs the slow tests (tag \"slow\") that are too long for every commit."
      group = "verification"
      testClassesDirs = testSourceSet.output.classesDirs
      classpath = testSourceSet.runtimeClasspath
      useJUnitPlatform { includeTags("slow") }
      shouldRunAfter(tasks.named("test"))
    }

tasks.named("check") { dependsOn(gateTest) }

tasks.withType<Test>().configureEach {
  testLogging {
    events("failed", "skipped")
    showStandardStreams = false
    exceptionFormat = org.gradle.api.tasks.testing.logging.TestExceptionFormat.FULL
  }
  // A module without tests of a given kind is fine; a test task that silently runs nothing is not
  // a failure here because the requirement matrix (kravCheck) is what demands tests.
  failOnNoDiscoveredTests = false
}

spotless {
  java {
    target("src/**/*.java")
    googleJavaFormat(libs.findVersion("googleJavaFormat").get().requiredVersion)
    removeUnusedImports()
    trimTrailingWhitespace()
    endWithNewline()
  }
}
