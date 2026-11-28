plugins { id("fysix.pure-module") }

dependencies {
  // Jackson reads and writes the JSON files. It appears in the api because migrations work on
  // the JSON tree before it is bound to records.
  api(libs.jackson.databind)
  testImplementation(project(":testkit"))
}
