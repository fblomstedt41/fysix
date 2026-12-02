// Conventions shared by every Java module: Java 21 toolchain, warnings as errors, Error Prone,
// formatting and JUnit.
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

// Fast tests: run by `quick` at every commit. Tests tagged "render" need a window and run in the
// render test task of the module that has them; tests tagged "soak" are long runs for the wave gate
// and nightly, run by `./gradlew soak` (docs/adr/0028); tests tagged "perf" measure the step time,
// run by `./gradlew perf` (docs/adr/0045); tests tagged "slow" take too long for every commit and
// run in `check` (docs/adr/0008, 0063).
tasks.named<Test>("test") {
  useJUnitPlatform { excludeTags("render", "soak", "perf", "slow") }
}

val slowTest =
    tasks.register<Test>("slowTest") {
      description = "Runs the tests tagged slow: too long for every commit, part of check."
      group = "verification"
      testClassesDirs = project.the<SourceSetContainer>()["test"].output.classesDirs
      classpath = project.the<SourceSetContainer>()["test"].runtimeClasspath
      useJUnitPlatform { includeTags("slow") }
    }

tasks.named("check") { dependsOn(slowTest) }

tasks.withType<Test>().configureEach {
  // Tests read the files the game ships with; a change to one must run them again, or the commit
  // hook passes on an old result (the bomb's commit, docs/adr/0045).
  inputs.dir(rootProject.layout.projectDirectory.dir("assets")).withPathSensitivity(PathSensitivity.RELATIVE)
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
