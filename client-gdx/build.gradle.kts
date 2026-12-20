import org.gradle.internal.os.OperatingSystem

// Thin libGDX adapters: render stages, shaders, the text of menus and HUD, audio and gamepads.
plugins { id("fysix.gdx-module") }

dependencies {
  api(project(":client-core"))
  api(libs.gdx)
  api(libs.gdx.controllers.core)
  // The editor's widgets: scene2d with the VisUI skin (docs/adr/0058).
  implementation(libs.visui)
  // The interface's font, drawn sharp at each size it is shown at (docs/adr/0103).
  implementation(libs.gdx.freetype)
  testImplementation(project(":testkit"))
  testImplementation(libs.gdx.backend.lwjgl3)
  testRuntimeOnly(variantOf(libs.gdx.platform) { classifier("natives-desktop") })
  testRuntimeOnly(variantOf(libs.gdx.freetype.platform) { classifier("natives-desktop") })
}

val renderDir = layout.buildDirectory.dir("render")
val assetsDir = rootProject.layout.projectDirectory.dir("assets")

// The font test reads the interface's font from the game's files (docs/adr/0103); only the fonts'
// folder is an input, so that a change to the game's data does not run these tests again.
tasks.test {
  inputs.dir(assetsDir.dir("fonts")).withPathSensitivity(PathSensitivity.RELATIVE)
  systemProperty("fysix.assets", assetsDir.asFile.absolutePath)
}

// Renders the probe scenes through the real pipeline in a hidden window and writes PNG files.
// It runs outside the test worker because GLFW must own the first thread on macOS.
// Writes the advance tables of TextMetrics for a font file, as FreeType reads it (docs/adr/0124):
// ./gradlew :client-gdx:fontTable -Pfont=fonts/Audiowide-Regular.ttf -Pdigits
tasks.register<JavaExec>("fontTable") {
  description = "Writes TextMetrics' advance tables for a font: -Pfont=<file under assets> [-Pdigits]."
  group = "help"
  classpath = sourceSets.test.get().runtimeClasspath
  mainClass = "net.force2dev.fysix2.client.gdx.FontTable"
  args(assetsDir.asFile.absolutePath, (findProperty("font") ?: "fonts/TitilliumWeb-SemiBold.ttf").toString())
  if (findProperty("digits") != null) {
    args("digits")
  }
}

val renderProbe =
    tasks.register<JavaExec>("renderProbe") {
      description = "Renders the probe scenes to build/render for the render tests."
      group = "verification"
      classpath = sourceSets.test.get().runtimeClasspath
      mainClass = "net.force2dev.fysix2.client.gdx.RenderProbe"
      workingDir = assetsDir.asFile
      args(renderDir.get().asFile.absolutePath)
      val onMac = OperatingSystem.current().isMacOsX
      val wakeDisplay = (findProperty("fysix.wakeDisplay") ?: "true") == "true"
      if (onMac) {
        jvmArgs("-XstartOnFirstThread")
      }
      // A sleeping display has no monitor for the window system to open a window on, and the probe
      // then fails. On macOS, wake the display, wait until it reports awake, and keep it awake
      // while the probe runs. Turn off with -Pfysix.wakeDisplay=false.
      var keepAwake: Process? = null
      doFirst {
        if (onMac && wakeDisplay) {
          keepAwake = ProcessBuilder("caffeinate", "-d", "-u", "-t", "60").start()
          val deadline = System.nanoTime() + 20_000_000_000L
          while (System.nanoTime() < deadline) {
            val query =
                ProcessBuilder("system_profiler", "SPDisplaysDataType")
                    .redirectErrorStream(true)
                    .start()
            val report = query.inputStream.bufferedReader().readText()
            query.waitFor()
            if (!report.contains("Display Asleep: Yes")) {
              break
            }
            Thread.sleep(500)
          }
        }
      }
      doLast { keepAwake?.destroy() }
      // Every asset the probe reads: the shaders, the game's own files for its screens, and the
      // interface's texts, whose words are on the images (FX_R16.09).
      inputs.dir(assetsDir)
      inputs.files(sourceSets.test.get().runtimeClasspath)
      outputs.dir(renderDir)
    }

val renderTest =
    tasks.register<Test>("renderTest") {
      description = "Compares the probe images with the reference images (tag \"render\")."
      group = "verification"
      dependsOn(renderProbe)
      testClassesDirs = sourceSets.test.get().output.classesDirs
      classpath = sourceSets.test.get().runtimeClasspath
      useJUnitPlatform { includeTags("render") }
      systemProperty("fysix.renderDir", renderDir.get().asFile.absolutePath)
      inputs.dir(renderDir)
    }

tasks.named("check") { dependsOn(renderTest) }
