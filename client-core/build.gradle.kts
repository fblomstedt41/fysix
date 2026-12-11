// Everything the client decides that needs no graphics card: camera, particles, what to draw,
// controls, the developer panel and the editor's window logic (docs/adr/0058). Tested without a
// window.
plugins { id("fysix.pure-module") }

dependencies {
  api(project(":session"))
  implementation(project(":editor-core"))
  testImplementation(project(":testkit"))
}

val assets = rootDir.resolve("assets")

tasks.test {
  inputs.dir(assets).withPathSensitivity(PathSensitivity.RELATIVE)
  systemProperty("fysix.assets", assets.absolutePath)
  // SoakLimitsTest reads the soak's copy of the setup's limits of points; a change to the copy must
  // run it again, or the commit hook passes on an old result (docs/adr/0109).
  inputs
      .file(rootDir.resolve("ai/src/test/java/net/force2dev/fysix2/ai/SoakTest.java"))
      .withPathSensitivity(PathSensitivity.RELATIVE)
}

// The fast tests whose limit is a time read the game's files too (docs/adr/0087).
tasks.named<Test>("timedTest") { systemProperty("fysix.assets", assets.absolutePath) }

// The long chaos run over the shipped missions reads the game's files too (docs/adr/0073), and
// writes its counts, mission by mission, to a report (docs/adr/0077).
tasks.named<Test>("slowTest") {
  val report = layout.buildDirectory.file("chaos/uppdrag.md")
  systemProperty("fysix.assets", assets.absolutePath)
  systemProperty("fysix.chaos.report", report.get().asFile.absolutePath)
  outputs.file(report)
}

// The client's share of a frame with 20,000 particles (FX_R05.01.03). Not part of `quick` or
// `check`; run with `./gradlew perf` at the wave gate (docs/adr/0045).
tasks.register<Test>("perfTest") {
  description = "Measures a frame of 20,000 particles of level C."
  group = "verification"
  testClassesDirs = sourceSets["test"].output.classesDirs
  classpath = sourceSets["test"].runtimeClasspath
  useJUnitPlatform { includeTags("perf") }
  systemProperty("fysix.assets", assets.absolutePath)
  systemProperty(
      "fysix.perf.report",
      rootProject.layout.buildDirectory.file("perf/partiklar.md").get().asFile.absolutePath)
  outputs.upToDateWhen { false }
}
