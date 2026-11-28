plugins { id("fysix.pure-module") }

// The dependency on :format is added in wave W1, when the simulation first reads a level.
dependencies { testImplementation(project(":testkit")) }
