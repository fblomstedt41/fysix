import org.gradle.internal.os.OperatingSystem
import java.util.Locale
import java.util.concurrent.TimeUnit
import java.util.zip.ZipEntry
import java.util.zip.ZipFile
import java.util.zip.ZipOutputStream

// The program a player starts: its window and the start check of its package, and the tasks that
// package it, check the package and measure the frame time (docs/adr/0102).
plugins {
  id("fysix.gdx-module")
  application
}

dependencies {
  implementation(project(":client-gdx"))
  implementation(libs.gdx.backend.lwjgl3)
  runtimeOnly(libs.gdx.controllers.desktop)
  runtimeOnly(variantOf(libs.gdx.platform) { classifier("natives-desktop") })
  // FreeType's native code for Windows, Linux and macOS, for the interface's font (docs/adr/0103).
  runtimeOnly(variantOf(libs.gdx.freetype.platform) { classifier("natives-desktop") })
  testImplementation(project(":testkit"))
}

application { mainClass = "net.force2dev.fysix2.desktop.DesktopLauncher" }

// The program version every recording carries (FX_R18.23): the commit the program was built from,
// with "-dirty" when the working tree had changes. Not a label set by hand.
val programVersion =
    providers
        .exec {
          commandLine("git", "describe", "--always", "--dirty", "--abbrev=12")
          workingDir = rootProject.projectDir
          isIgnoreExitValue = true
        }
        .standardOutput
        .asText
        .map { it.trim().ifEmpty { "unknown" } }

val writeVersion by
    tasks.registering {
      description = "Writes the program version, from git, into the program's resources."
      val out = layout.buildDirectory.dir("generated/version")
      val version = programVersion
      inputs.property("version", version)
      outputs.dir(out)
      doLast {
        val file = out.get().file("fysix2/version.txt").asFile
        file.parentFile.mkdirs()
        file.writeText(version.get())
      }
    }

// The game's files travel in the program itself, so that it finds them wherever it is started
// from (FX_R18.14): libGDX's internal files fall back to the class path.
sourceSets.main {
  resources.srcDir(writeVersion)
  resources.srcDir(rootProject.layout.projectDirectory.dir("assets"))
}

tasks.named<JavaExec>("run") {
  workingDir = rootProject.layout.projectDirectory.dir("assets").asFile
  // Every flight and every duel's recording is saved here, for the reviewers of a test flight or
  // a playtest. Ignored by git.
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

// The game as a program with its own Java (FX_R19.08, docs/adr/0102): jpackage, from the JDK the
// build compiles with, makes a program for the system the build runs on (an .app on macOS, a
// folder with Fysix2.exe on Windows, one with bin/Fysix2 on Linux), with a runtime of only the Java
// modules the game uses. The game's files travel in its jar. Not signed.
val os: OperatingSystem = OperatingSystem.current()
val jdkHome =
    javaToolchains
        .launcherFor { languageVersion = JavaLanguageVersion.of(21) }
        .map { it.metadata.installationPath.asFile }
val packageDir = layout.buildDirectory.dir("package")
val appName = "Fysix2"

// The Java modules the game and its libraries use, as jdeps finds them in the program's jars
// (`jdeps --print-module-deps`), and java.logging, which carries the game's log (docs/adr/0102).
// java.desktop is there for Jackson and libGDX's backend; parts the game does not call, but
// leaving it out has not been shown safe.
val runtimeModules =
    listOf("java.base", "java.desktop", "java.logging", "java.sql", "jdk.unsupported")

// The program's jars. A library's native code for another system is left out of the package, as
// it can never be loaded there; the build's class path keeps them all (FX_R18.26).
val otherSystems =
    listOf("windows", "linux", "macos").filter {
      it != (if (os.isWindows) "windows" else if (os.isMacOsX) "macos" else "linux")
    }
// The native code of this system in a jar that carries every system's (`-natives-desktop`, of
// libGDX and of its FreeType extension): the other systems' libraries are left out (docs/adr/0103,
// addendum).
val thisSystemsLibraries =
    if (os.isWindows) listOf(".dll") else if (os.isMacOsX) listOf(".dylib") else listOf(".so")
val allSystemsLibraries = listOf(".dll", ".dylib", ".so")
val nativesForThisSystem by
    tasks.registering {
      description = "Copies the desktop natives jars with only this system's libraries."
      val runtime = configurations.runtimeClasspath
      val out = packageDir.map { it.dir("natives") }
      inputs.files(runtime)
      outputs.dir(out)
      doLast {
        val dir = out.get().asFile
        dir.deleteRecursively()
        dir.mkdirs()
        for (jar in runtime.get().files.filter { it.name.endsWith("-natives-desktop.jar") }) {
          ZipFile(jar).use { zip ->
            ZipOutputStream(dir.resolve(jar.name).outputStream()).use { kept ->
              for (entry in zip.entries().toList()) {
                val library = allSystemsLibraries.any { entry.name.endsWith(it) }
                if (library && thisSystemsLibraries.none { entry.name.endsWith(it) }) {
                  continue
                }
                kept.putNextEntry(ZipEntry(entry.name))
                zip.getInputStream(entry).use { it.copyTo(kept) }
                kept.closeEntry()
              }
            }
          }
        }
      }
    }

val packageInput by
    tasks.registering(Sync::class) {
      description = "Gathers the jars of the program for jpackage."
      from(tasks.jar)
      from(configurations.runtimeClasspath) {
        exclude { file ->
          otherSystems.any { file.name.contains("-natives-$it") } ||
              file.name.endsWith("-natives-desktop.jar")
        }
      }
      from(nativesForThisSystem)
      into(packageDir.map { it.dir("input") })
    }

// The font's licence travels beside the program, where a player can open it, as the credits say
// (FX_R16.17, docs/adr/0103, addendum): in the package's own files, in a folder named "fonts".
val packageContent by
    tasks.registering(Sync::class) {
      description = "Gathers the files that travel beside the program in the package."
      from(rootProject.layout.projectDirectory.file("assets/fonts/TitilliumWeb-OFL.txt"))
      into(packageDir.map { it.dir("content/fonts") })
    }

val appImage by
    tasks.registering(Exec::class) {
      description =
          "Builds the game with its own Java for this system into desktop/build/package/image."
      group = "distribution"
      dependsOn(packageInput, packageContent)
      val input = packageDir.map { it.dir("input") }
      val content = packageDir.map { it.dir("content/fonts") }
      inputs.dir(content)
      val image = packageDir.map { it.dir("image") }
      val mainJar = tasks.jar.flatMap { it.archiveFileName }
      inputs.dir(input)
      outputs.dir(image)
      doFirst {
        delete(image)
        executable = jdkHome.get().resolve("bin/jpackage" + if (os.isWindows) ".exe" else "").path
        args(
            "--type",
            "app-image",
            "--name",
            appName,
            "--app-version",
            "1.0",
            "--input",
            input.get().asFile.path,
            "--main-jar",
            mainJar.get(),
            "--main-class",
            "net.force2dev.fysix2.desktop.DesktopLauncher",
            "--dest",
            image.get().asFile.path,
            "--add-modules",
            runtimeModules.joinToString(","),
            "--app-content",
            content.get().asFile.path,
            "--jlink-options",
            "--compress=zip-6 --strip-debug --no-header-files --no-man-pages --strip-native-commands")
        if (os.isMacOsX) {
          args(
              "--java-options",
              "-XstartOnFirstThread",
              "--mac-package-identifier",
              "net.force2dev.fysix2",
              "--mac-package-name",
              "Fysix 2")
        }
      }
      doLast {
        val root = image.get().asFile
        fun megabytes(dir: File) =
            dir.walkTopDown().filter { it.isFile }.sumOf { it.length() } / 1_000_000.0
        val runtime = root.walkTopDown().first { it.isDirectory && it.name == "runtime" }
        logger.lifecycle(
            String.format(
                Locale.ROOT,
                "The package: %s, %.1f MB, of which the Java runtime %.1f MB",
                root.listFiles()!!.first().path,
                megabytes(root),
                megabytes(runtime)))
      }
    }

// The scripted run of the package (W9's automatic proof): starts the packaged program, not the
// build's class path, from an empty folder and with a home folder of its own, as on a computer that
// has never run the game; it fails unless the main menu is drawn within FX_R19.04's 5 s and nothing
// is logged as an error (StartCheck). The report is build/package-check/report.md. Needs an awake
// display.
tasks.register("packageCheck") {
  description = "Starts the packaged game, checks that it reaches its main menu in time."
  group = "verification"
  dependsOn(appImage)
  val image = packageDir.map { it.dir("image") }
  val work = rootProject.layout.buildDirectory.dir("package-check")
  outputs.upToDateWhen { false }
  doLast {
    val launcher =
        image.get().asFile.resolve(
            when {
              os.isMacOsX -> "$appName.app/Contents/MacOS/$appName"
              os.isWindows -> "$appName/$appName.exe"
              else -> "$appName/bin/$appName"
            })
    // The font's licence beside the program, where the credits say it is (docs/adr/0103).
    val licence =
        image.get().asFile.walkTopDown().any {
          it.name == "TitilliumWeb-OFL.txt" && it.parentFile.name == "fonts"
        }
    if (!licence) {
      throw GradleException("The package lacks fonts/TitilliumWeb-OFL.txt beside the program")
    }
    val dir = work.get().asFile
    dir.deleteRecursively()
    val cwd = dir.resolve("start-folder").apply { mkdirs() }
    val home = dir.resolve("home").apply { mkdirs() }
    val report = dir.resolve("report.md")
    val output = dir.resolve("output.log")
    val keepAwake =
        if (os.isMacOsX) ProcessBuilder("caffeinate", "-d", "-i", "-u", "-t", "120").start()
        else null
    try {
      val process =
          ProcessBuilder(launcher.path, "--start-check", report.path)
              .directory(cwd)
              .redirectErrorStream(true)
              .redirectOutput(output)
              .apply { environment()["JAVA_TOOL_OPTIONS"] = "-Duser.home=${home.path}" }
              .start()
      if (!process.waitFor(90, TimeUnit.SECONDS)) {
        process.destroyForcibly()
        throw GradleException("The packaged game did not end in 90 s; its output: $output")
      }
      val text = if (report.exists()) report.readText() else "(no report)"
      logger.lifecycle(text)
      // libGDX and GLFW write their own errors past the game's log, to the program's output.
      val unlogged =
          output.readLines().filter { line ->
            listOf("Exception", "GLFW Error", "ERROR").any { line.contains(it) }
          }
      if (unlogged.isNotEmpty()) {
        throw GradleException(
            "The packaged game wrote errors past its log ($output):\n" + unlogged.joinToString("\n"))
      }
      if (process.exitValue() != 0) {
        throw GradleException(
            "The start check of the package failed (exit ${process.exitValue()}): $report, $output")
      }
    } finally {
      keepAwake?.destroy()
    }
  }
}

// The frame time of FX_R19.01 (docs/adr/0102): the stress level in the real window at 1920 × 1080
// pixels, without vertical sync, for a minute after ten seconds of warm-up; the report is
// build/frame-time/report.md, every frame's time build/frame-time/frames.csv. A measurement, not a
// test: it does not fail on the time. Run it on the reference computer, awake and with nothing else
// running. -Pfysix.frameSeconds sets the measured time. The collector's log is
// build/frame-time/gc.log.
tasks.register<JavaExec>("frameTime") {
  description = "Measures the frame time in the stress level; writes build/frame-time/report.md."
  group = "verification"
  classpath = sourceSets.test.get().runtimeClasspath
  mainClass = "net.force2dev.fysix2.desktop.FrameTimeRun"
  workingDir = rootProject.layout.projectDirectory.dir("assets").asFile
  // The collector's pauses, to tell them from the game's own time in a long frame.
  val gcLog = rootProject.layout.buildDirectory.file("frame-time/gc.log").get().asFile
  jvmArgs("-Xlog:gc:file=${gcLog.absolutePath}")
  doFirst { gcLog.parentFile.mkdirs() }
  // -Pfysix.frameProfile=true also records a profile for Java Flight Recorder, profile.jfr.
  if (findProperty("fysix.frameProfile") == "true") {
    val profile = gcLog.resolveSibling("profile.jfr")
    jvmArgs("-XX:StartFlightRecording=settings=profile,filename=${profile.absolutePath}")
  }
  val seconds = (findProperty("fysix.frameSeconds") ?: "60").toString()
  args(
      "10",
      seconds,
      rootProject.layout.buildDirectory.file("frame-time/report.md").get().asFile.absolutePath)
  if (os.isMacOsX) {
    jvmArgs("-XstartOnFirstThread")
  }
  var keepAwake: Process? = null
  doFirst {
    if (os.isMacOsX) {
      keepAwake =
          ProcessBuilder("caffeinate", "-d", "-i", "-u", "-t", (seconds.toDouble() + 60).toInt().toString())
              .start()
    }
  }
  doLast {
    keepAwake?.destroy()
    logger.lifecycle(
        rootProject.layout.buildDirectory.file("frame-time/report.md").get().asFile.readText())
  }
  outputs.upToDateWhen { false }
}
