// Runs a match: feeds the simulation its input at a fixed pace, records and replays it.
plugins { id("fysix.pure-module") }

dependencies {
  api(project(":sim"))
  api(project(":ai"))
  testImplementation(project(":testkit"))
}
