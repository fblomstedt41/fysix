plugins { id("fysix.pure-module") }

dependencies {
  api(project(":format"))
  testImplementation(project(":testkit"))
}

// The step time under full load (FX_R19.02). Not part of `quick` or `check`; run with
// `./gradlew perf` at the wave gate (docs/adr/0045).
tasks.register<Test>("perfTest") {
  description = "Measures the step time with 200 objects of level A and 2000 of level B."
  group = "verification"
  testClassesDirs = sourceSets["test"].output.classesDirs
  classpath = sourceSets["test"].runtimeClasspath
  useJUnitPlatform { includeTags("perf") }
  systemProperty(
      "fysix.perf.report",
      rootProject.layout.buildDirectory.file("perf/rapport.md").get().asFile.absolutePath)
  outputs.upToDateWhen { false }
}
