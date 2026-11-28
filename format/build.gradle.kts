plugins { id("fysix.pure-module") }

dependencies {
  // Jackson reads and writes the JSON files. It stays inside this module: no other module sees it.
  implementation(libs.jackson.databind)
  testImplementation(project(":testkit"))
}
