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

// The program's jars. A native library for another system, or for another architecture of this
// one, is left out of the package, from every jar that carries one, as it can never be loaded
// there; the build's class path keeps them all (FX_R18.26, docs/adr/0102, addendum 2026-12-11).
//
// The system and architecture a library is for, from its name in its jar: LWJGL puts it under
// <system>/<architecture>/; libGDX, its FreeType extension and Jamepad end the file's name with the
// architecture ("64" x64, "arm" arm32, "arm64", "riscv64", nothing for x86). Null for what is not a
// native library.
fun nativeTarget(entry: String): String? {
  val name = entry.lowercase(Locale.ROOT)
  val system =
      when {
        name.endsWith(".dll") -> "windows"
        name.endsWith(".so") -> "linux"
        name.endsWith(".dylib") || name.endsWith(".jnilib") -> "macos"
        else -> return null
      }
  val parts = name.split('/')
  val stem = parts.last().substringBeforeLast('.')
  val architecture =
      parts.dropLast(1).firstOrNull { it in listOf("x64", "x86", "arm64", "arm32") }
          ?: when {
            stem.endsWith("arm64") -> "arm64"
            stem.endsWith("riscv64") -> "riscv64"
            stem.endsWith("arm") -> "arm32"
            stem.endsWith("64") -> "x64"
            else -> "x86"
          }
  return "$system $architecture"
}

val hostTarget =
    (if (os.isWindows) "windows" else if (os.isMacOsX) "macos" else "linux") +
        " " +
        when (val arch = System.getProperty("os.arch")) {
          "aarch64", "arm64" -> "arm64"
          "amd64", "x86_64" -> "x64"
          else -> arch
        }

fun hasNatives(jar: File) = ZipFile(jar).use { zip -> zip.entries().toList().any { nativeTarget(it.name) != null } }

// Every native library in the jars of a folder and below that is not for this system and
// architecture, as "jar!entry (system architecture)".
fun foreignNatives(dir: File): List<String> =
    dir.walkTopDown()
        .filter { it.isFile && it.name.endsWith(".jar") }
        .flatMap { jar ->
          ZipFile(jar).use { zip ->
            zip.entries()
                .toList()
                .mapNotNull { entry ->
                  nativeTarget(entry.name)
                      ?.takeIf { it != hostTarget }
                      ?.let { "${jar.name}!${entry.name} ($it)" }
                }
          }
        }
        .toList()

val nativesForThisSystem by
    tasks.registering {
      description = "Copies the jars that carry native code with only this system's libraries."
      val runtime = configurations.runtimeClasspath
      val out = packageDir.map { it.dir("natives") }
      val host = hostTarget
      inputs.files(runtime)
      inputs.property("host", host)
      outputs.dir(out)
      doLast {
        val dir = out.get().asFile
        dir.deleteRecursively()
        dir.mkdirs()
        for (jar in runtime.get().files.filter { it.name.endsWith(".jar") && hasNatives(it) }) {
          ZipFile(jar).use { zip ->
            val kept =
                zip.entries().toList().filter { entry ->
                  nativeTarget(entry.name).let { it == null || it == host }
                }
            // A jar of only another system's libraries is left out whole.
            if (kept.none { !it.isDirectory && !it.name.startsWith("META-INF/") }) {
              return@use
            }
            ZipOutputStream(dir.resolve(jar.name).outputStream()).use { copy ->
              for (entry in kept) {
                copy.putNextEntry(ZipEntry(entry.name))
                zip.getInputStream(entry).use { it.copyTo(copy) }
                copy.closeEntry()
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
      from(configurations.runtimeClasspath) { exclude { hasNatives(it.file) } }
      from(nativesForThisSystem)
      into(packageDir.map { it.dir("input") })
    }

// The fonts' licences travel beside the program, where a player can open them, as the credits say
// (FX_R16.17, docs/adr/0103, addendum; docs/adr/0124): in the package's own files, in a folder
// named "fonts".
val packageContent by
    tasks.registering(Sync::class) {
      description = "Gathers the files that travel beside the program in the package."
      from(rootProject.layout.projectDirectory.file("assets/fonts/TitilliumWeb-OFL.txt"))
      from(rootProject.layout.projectDirectory.file("assets/fonts/Audiowide-OFL.txt"))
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
    // The fonts' licences beside the program, where the credits say they are (docs/adr/0103,
    // docs/adr/0124).
    for (licenceName in listOf("TitilliumWeb-OFL.txt", "Audiowide-OFL.txt")) {
      val licence =
          image.get().asFile.walkTopDown().any {
            it.name == licenceName && it.parentFile.name == "fonts"
          }
      if (!licence) {
        throw GradleException("The package lacks fonts/$licenceName beside the program")
      }
    }
    // Only this system's native code in the package's jars (docs/adr/0102, addendum 2026-12-11).
    // The rule is first shown to name planted libraries of every other system and architecture, in
    // both ways of naming them, and to pass this system's own.
    val plantDir = work.get().asFile.resolve("planted").apply { deleteRecursively(); mkdirs() }
    val plants =
        listOf(
            "windows/x64/org/planted/planted.dll",
            "windows/x86/org/planted/planted.dll",
            "linux/x64/org/planted/libplanted.so",
            "linux/arm64/org/planted/libplanted.so",
            "macos/x64/org/planted/libplanted.dylib",
            "macos/arm64/org/planted/libplanted.dylib",
            "planted64.dll",
            "planted.dll",
            "libplanted64.so",
            "libplantedarm.so",
            "libplantedarm64.so",
            "libplantedriscv64.so",
            "libplanted64.dylib",
            "libplantedarm64.dylib")
    ZipOutputStream(plantDir.resolve("planted.jar").outputStream()).use { jar ->
      for (plant in plants) {
        jar.putNextEntry(ZipEntry(plant))
        jar.closeEntry()
      }
    }
    val named = foreignNatives(plantDir)
    val missed = plants.filter { nativeTarget(it) != hostTarget && named.none { n -> n.contains("!$it ") } }
    val wronglyNamed = plants.filter { nativeTarget(it) == hostTarget && named.any { n -> n.contains("!$it ") } }
    if (missed.isNotEmpty() || wronglyNamed.isNotEmpty() || plants.none { nativeTarget(it) == hostTarget }) {
      throw GradleException(
          "The check of native code does not tell $hostTarget's from others': missed $missed, " +
              "named this system's $wronglyNamed")
    }
    val foreign = foreignNatives(image.get().asFile)
    if (foreign.isNotEmpty()) {
      throw GradleException(
          "The package carries native code not for $hostTarget:\n" + foreign.joinToString("\n"))
    }
    logger.lifecycle(
        "Native code: only $hostTarget's in the package; the check named all ${named.size} planted others")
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
