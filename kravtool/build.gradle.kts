// Requirement traceability tool: reads docs/krav/krav.yaml and the @Krav annotations in the test
// sources, generates the matrix and the tables in the specification, and fails on mismatches.
// Run through the root tasks kravGenerate and kravCheck.
plugins { id("fysix.pure-module") }

dependencies {
  implementation(libs.snakeyaml.engine)
  testImplementation(project(":testkit"))
}
