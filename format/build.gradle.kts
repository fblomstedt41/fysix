plugins { id("fysix.pure-module") }

dependencies {
  // Jackson reads and writes the JSON files. It stays inside this module: no other module sees it.
  implementation(libs.jackson.databind)
  testImplementation(project(":testkit"))
}

// FormatVersionRowTest reads the interface table's FormatVersion row; a change to the table must
// run it again, or the commit hook passes on an old result (docs/adr/0096, addendum of 2026-12-10).
tasks.named<Test>("test") {
  inputs
      .file(rootProject.layout.projectDirectory.file("docs/arkitektur/granssnitt.md"))
      .withPathSensitivity(PathSensitivity.RELATIVE)
}
