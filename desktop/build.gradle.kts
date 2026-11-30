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
