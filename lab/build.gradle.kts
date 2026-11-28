// The physics lab: staged scenes that measure what the simulation does and compare it with the
// requirements and the start values of chapter 21. Run with the root task `labb`; its tests run
// the same scenes at every commit. A tool module: not part of the game.
plugins { id("fysix.pure-module") }

dependencies {
  implementation(project(":sim"))
  implementation(project(":format"))
  testImplementation(project(":testkit"))
}

val assets = rootDir.resolve("assets")

tasks.test {
  inputs.dir(assets).withPathSensitivity(PathSensitivity.RELATIVE)
  systemProperty("fysix.assets", assets.absolutePath)
}
