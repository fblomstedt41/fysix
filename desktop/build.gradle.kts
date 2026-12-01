import org.gradle.internal.os.OperatingSystem

// The program a player starts. Only window set-up lives here.
plugins {
  id("fysix.gdx-module")
  application
}

dependencies {
  implementation(project(":client-gdx"))
  implementation(libs.gdx.backend.lwjgl3)
  runtimeOnly(libs.gdx.controllers.desktop)
  runtimeOnly(variantOf(libs.gdx.platform) { classifier("natives-desktop") })
  testImplementation(project(":testkit"))
}

application { mainClass = "net.force2dev.fysix2.desktop.DesktopLauncher" }

tasks.named<JavaExec>("run") {
  workingDir = rootProject.layout.projectDirectory.dir("assets").asFile
  // Every flight is saved here, for the reviewers of a test flight. Ignored by git.
  systemProperty(
      "fysix.flightDir", rootProject.layout.projectDirectory.dir("flygningar").asFile.absolutePath)
  if (OperatingSystem.current().isMacOsX) {
    jvmArgs("-XstartOnFirstThread")
  }
}

// The smoke test of the real window: two bots play a duel with sound and gamepads for a minute,
// and the report lists what was logged (docs/adr/0033). Not part of quick or check; run at the
// wave gate. Needs an awake display.
tasks.register<JavaExec>("smoke") {
  description = "Runs a duel between two bots in the real window and writes build/smoke/rapport.md."
  group = "verification"
  classpath = sourceSets.test.get().runtimeClasspath
  mainClass = "net.force2dev.fysix2.desktop.SmokeRun"
  workingDir = rootProject.layout.projectDirectory.dir("assets").asFile
  args(
      (findProperty("fysix.smokeSeconds") ?: "60").toString(),
      rootProject.layout.buildDirectory.file("smoke/rapport.md").get().asFile.absolutePath)
  if (OperatingSystem.current().isMacOsX) {
    jvmArgs("-XstartOnFirstThread")
  }
  var keepAwake: Process? = null
  doFirst {
    if (OperatingSystem.current().isMacOsX) {
      keepAwake = ProcessBuilder("caffeinate", "-d", "-u", "-t", "150").start()
    }
  }
  doLast { keepAwake?.destroy() }
  outputs.upToDateWhen { false }
}
