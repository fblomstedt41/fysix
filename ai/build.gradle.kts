// Bots: they read the world and give controls, like a player at the keyboard (FX_R12.01).
plugins { id("fysix.pure-module") }

dependencies {
  api(project(":sim"))
  testImplementation(project(":testkit"))
}
