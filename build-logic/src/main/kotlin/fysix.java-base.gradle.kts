// Conventions shared by every Java module: Java 21 toolchain, warnings as errors, Error Prone,
// formatting and JUnit.
import java.time.Duration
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
// run in `check` (docs/adr/0008, 0063); tests tagged "timed" are fast tests whose limit is a time,
// run by `quick` in the task timedTest once the other fast tests are done (docs/adr/0087).
tasks.named<Test>("test") {
  useJUnitPlatform { excludeTags("render", "soak", "perf", "slow", "timed") }
  // A module's fast tests run side by side in its one test JVM, so that `quick` keeps under its
  // 90 s (docs/adr/0087). Each test has its own instance of its class; a class that changes what
  // the whole JVM shares is marked @Isolated and runs alone, and one whose tests share what is not
  // known to be safe from two threads is marked @Execution(SAME_THREAD).
  // The modules' test JVMs share the machine's cores: a collector of one thread leaves them to the
  // tests, and the heap has room for a module's tests run side by side (docs/adr/0087).
  maxHeapSize = "1g"
  jvmArgs("-XX:+UseSerialGC")
  systemProperty("junit.jupiter.execution.parallel.enabled", "true")
  systemProperty("junit.jupiter.execution.parallel.mode.default", "concurrent")
  systemProperty("junit.jupiter.execution.parallel.mode.classes.default", "concurrent")
}

// The fast tests that measure how long something takes, against a limit a player would notice:
// run one at a time, after every module's other fast tests (the root build orders it), so that a
// busy machine does not fail them (docs/adr/0087).
tasks.register<Test>("timedTest") {
  description = "Runs the fast tests tagged timed, alone, once the other fast tests are done."
  group = "verification"
  testClassesDirs = project.the<SourceSetContainer>()["test"].output.classesDirs
  classpath = project.the<SourceSetContainer>()["test"].runtimeClasspath
  useJUnitPlatform { includeTags("timed") }
  // Three tests of a few seconds each: a run that stands still fails by name instead of holding up
  // quick (docs/adr/0087, addendum of 2026-12-10).
  timeout = Duration.ofMinutes(10)
}

val slowTest =
    tasks.register<Test>("slowTest") {
      description = "Runs the tests tagged slow: too long for every commit, part of check."
      group = "verification"
      testClassesDirs = project.the<SourceSetContainer>()["test"].output.classesDirs
      classpath = project.the<SourceSetContainer>()["test"].runtimeClasspath
      useJUnitPlatform { includeTags("slow") }
      // The longest slow class takes about 13 minutes alone and the whole of ai's slowTest about 25:
      // an hour stops a run that hangs with a failure that names the task, where one once stood
      // ten hours with no verdict. The JVM gets the fast tests' heap and collector, so that a slow
      // run does not take a quarter of the machine's memory beside other builds (docs/adr/0087,
      // addendum of 2026-12-10).
      timeout = Duration.ofMinutes(60)
      maxHeapSize = "1g"
      jvmArgs("-XX:+UseSerialGC")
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
