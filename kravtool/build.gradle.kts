// Requirement traceability tool: reads docs/krav/krav.yaml and the @Krav annotations in the test
// sources, generates the matrix and the tables in the specification, and fails on mismatches.
plugins {
  id("fysix.pure-module")
  application
}

dependencies {
  implementation(libs.snakeyaml.engine)
  testImplementation(project(":testkit"))
}

application { mainClass = "net.force2dev.fysix2.kravtool.KravTool" }
