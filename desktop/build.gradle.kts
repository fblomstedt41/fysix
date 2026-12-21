import org.gradle.internal.os.OperatingSystem
import java.awt.AlphaComposite
import java.awt.BasicStroke
import java.awt.Color
import java.awt.GradientPaint
import java.awt.Graphics2D
import java.awt.RenderingHints
import java.awt.geom.Ellipse2D
import java.awt.geom.Path2D
import java.awt.geom.Point2D
import java.awt.geom.RoundRectangle2D
import java.awt.image.BufferedImage
import javax.imageio.ImageIO
import java.security.MessageDigest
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

// The release version, from gradle.properties, the one place it is set (docs/adr/0136).
val releaseVersion = project.version.toString()

// The program version every recording carries (FX_R18.23): the release version, a plus and the
// commit the program was built from, with "-dirty" when the working tree had changes, as
// `1.0.0+693c59f25e5f`. The commit is git's, not a label set by hand; tags are left out, so that the
// commit is named also at the release's own tag.
val programVersion =
    providers
        .exec {
          commandLine("git", "describe", "--always", "--dirty", "--abbrev=12", "--exclude=*")
          workingDir = rootProject.projectDir
          isIgnoreExitValue = true
        }
        .standardOutput
        .asText
        .map { "$releaseVersion+" + it.trim().ifEmpty { "unknown" } }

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

// The version test compares the program's version with the release version set in the build.
tasks.withType<Test>().configureEach { systemProperty("fysix.releaseVersion", releaseVersion) }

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

// Files a library's jar carries that the game never loads and whose licence the jar does not carry:
// libGDX's default font, Liberation Sans as "lsans-15", read only by `new BitmapFont()`, which
// neither the game nor its libraries call (docs/material.md, FX_R15.12). Left out of the package.
val unusedEntries = setOf("com/badlogic/gdx/utils/lsans-15.fnt", "com/badlogic/gdx/utils/lsans-15.png")

// Whether a jar must be copied trimmed into the package: it carries native code, or an unused entry.
fun needsTrimming(jar: File) =
    ZipFile(jar).use { zip ->
      zip.entries().toList().any { nativeTarget(it.name) != null || it.name in unusedEntries }
    }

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
        for (jar in runtime.get().files.filter { it.name.endsWith(".jar") && needsTrimming(it) }) {
          ZipFile(jar).use { zip ->
            val kept =
                zip.entries().toList().filter { entry ->
                  nativeTarget(entry.name).let { it == null || it == host } &&
                      entry.name !in unusedEntries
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
      from(configurations.runtimeClasspath) { exclude { needsTrimming(it.file) } }
      from(nativesForThisSystem)
      into(packageDir.map { it.dir("input") })
    }

// The fonts' licences travel beside the program, where a player can open them, as the credits say
// (FX_R16.17, docs/adr/0103, addendum; docs/adr/0124): in the package's own files, in a folder
// named "fonts". Beside them, in "licenses", the licences of every other third-party part the
// package carries, as found in it (docs/adr/0136); the Java runtime keeps its own in its "legal".
val packageContent by
    tasks.registering(Sync::class) {
      description = "Gathers the files that travel beside the program in the package."
      into(packageDir.map { it.dir("content") })
      into("fonts") {
        from(rootProject.layout.projectDirectory.file("assets/fonts/TitilliumWeb-OFL.txt"))
        from(rootProject.layout.projectDirectory.file("assets/fonts/Audiowide-OFL.txt"))
      }
      into("licenses") { from(layout.projectDirectory.dir("licenses")) }
    }

// The third-party licences the package must carry (docs/adr/0136): the fonts', in "fonts", the
// others', in "licenses", and the Java runtime's own, under its "legal".
val requiredLicences =
    listOf("fonts/TitilliumWeb-OFL.txt", "fonts/Audiowide-OFL.txt") +
        layout.projectDirectory.dir("licenses").asFile.list()!!.sorted().map { "licenses/$it" }

// Every unused entry in the jars of a folder and below, as "jar!entry".
fun unusedInJars(dir: File): List<String> =
    dir.walkTopDown()
        .filter { it.isFile && it.name.endsWith(".jar") }
        .flatMap { jar ->
          ZipFile(jar).use { zip ->
            zip.entries().toList().filter { it.name in unusedEntries }.map { "${jar.name}!${it.name}" }
          }
        }
        .toList()

/**
 * What the package must hold besides the program (docs/adr/0136): the licences, the Java runtime's
 * legal folder, and on macOS the icon and the release version in its Info.plist. Returns what is
 * missing; empty when nothing is.
 */
fun missingFromPackage(app: File): List<String> {
  val missing = mutableListOf<String>()
  val contents = if (os.isMacOsX) app.resolve("Contents") else app
  for (licence in requiredLicences) {
    if (!contents.walkTopDown().any { it.isFile && it.path.endsWith("/$licence") }) {
      missing += licence
    }
  }
  if (!contents.walkTopDown().any { it.isFile && it.path.endsWith("/legal/java.base/LICENSE") }) {
    missing += "the Java runtime's legal/java.base/LICENSE"
  }
  // Not a lack but a surplus: a file the game never loads, with no licence beside it.
  for (unused in unusedInJars(contents)) {
    missing += "$unused left out (unused, no licence; docs/material.md)"
  }
  if (os.isMacOsX) {
    val plist = contents.resolve("Info.plist").readText()
    // The game's own icon, not the one jpackage puts there when given none.
    val icon = contents.resolve("Resources/$appName.icns")
    val drawn = layout.buildDirectory.file("icon/$appName.icns").get().asFile
    if (!icon.isFile || !drawn.isFile || !icon.readBytes().contentEquals(drawn.readBytes()) ||
        !Regex("<key>CFBundleIconFile</key>\\s*<string>$appName.icns</string>").containsMatchIn(plist)) {
      missing += "the game's icon, Contents/Resources/$appName.icns"
    }
    if (!Regex("<key>CFBundleShortVersionString</key>\\s*<string>${Regex.escape(releaseVersion)}</string>")
        .containsMatchIn(plist)) {
      missing += "the release version $releaseVersion in Info.plist"
    }
  }
  return missing
}

// The program's icon (docs/adr/0136), drawn from the game's own look: the fighter's outline, from
// its ship file, in player 1's mint, with the exhaust of its engine, over the edge of a planet and
// its orbit, on the dark of empty space, each with its glow. Drawn with Java2D at every size macOS
// asks for, the same each time; on macOS iconutil makes them one .icns for jpackage.
val iconSizes = listOf(16, 32, 64, 128, 256, 512, 1024)

fun drawIcon(size: Int, ship: List<Pair<Double, Double>>): BufferedImage {
  fun colour(rgb: Int, alpha: Double = 1.0) =
      Color((rgb shr 16) and 0xFF, (rgb shr 8) and 0xFF, rgb and 0xFF, (alpha * 255).toInt().coerceIn(0, 255))
  val background = 0x05040F
  val solid = 0x3399E0
  val mint = 0x59F2A6
  val yellow = 0xFFDB40
  val red = 0xFF4C26
  val s = size.toDouble()
  // macOS's grid: the tile is 824 of 1024, its corners rounded.
  val tile = RoundRectangle2D.Double(0.1 * s, 0.1 * s, 0.8 * s, 0.8 * s, 0.36 * s, 0.36 * s)
  // The fighter, nose up and to the right, a little above the middle.
  val heading = Math.toRadians(40.0)
  val scale = 0.035 * s
  val centre = Point2D.Double(0.53 * s, 0.47 * s)
  fun place(x: Double, y: Double) =
      Point2D.Double(
          centre.x + scale * (x * Math.cos(heading) - y * Math.sin(heading)),
          centre.y - scale * (x * Math.sin(heading) + y * Math.cos(heading)))
  val outline = Path2D.Double()
  ship.forEachIndexed { i, (x, y) ->
    val p = place(x - 1.0, y)
    if (i == 0) outline.moveTo(p.x, p.y) else outline.lineTo(p.x, p.y)
  }
  outline.closePath()
  val planet = Ellipse2D.Double(-0.38 * s, 0.56 * s, 0.84 * s, 0.84 * s)
  val orbit = Ellipse2D.Double(-0.62 * s, 0.32 * s, 1.32 * s, 1.32 * s)
  val line = maxOf(1.0, 0.0105 * s)

  // Everything that glows, drawn once into its own layer and blurred.
  fun lines(g: Graphics2D, width: Double) {
    g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON)
    g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE)
    g.clip = tile
    g.stroke = BasicStroke(width.toFloat(), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND)
    g.color = colour(solid)
    g.draw(planet)
    g.color = colour(mint)
    g.draw(outline)
    // The exhaust: from the engine back along the way the ship came, fresh yellow to cooling red.
    val dots = 6
    for (i in 0 until dots) {
      val f = i / (dots - 1.0)
      val p = place(-5.4 - i * 1.5, 0.0)
      val r = width * (0.95 - 0.45 * f)
      val c = colour(if (i < 2) yellow else red, 1.0 - 0.75 * f)
      g.color = c
      g.fill(Ellipse2D.Double(p.x - r, p.y - r, 2 * r, 2 * r))
    }
  }

  val image = BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB)
  val g = image.createGraphics()
  g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON)
  g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE)
  g.paint =
      GradientPaint(0f, (0.1 * s).toFloat(), colour(0x0D0B26), 0f, (0.9 * s).toFloat(), colour(background))
  g.fill(tile)
  g.clip = tile
  // The planet's dark body and the faint orbit, dashed as the main menu draws it.
  g.color = colour(0x0A1A33)
  g.fill(planet)
  g.color = colour(solid, 0.45)
  g.stroke =
      BasicStroke(
          maxOf(1.0, 0.006 * s).toFloat(),
          BasicStroke.CAP_BUTT,
          BasicStroke.JOIN_ROUND,
          10f,
          floatArrayOf((0.03 * s).toFloat(), (0.022 * s).toFloat()),
          0f)
  g.draw(orbit)
  // The stars: a few, fixed, faint.
  for ((x, y, r) in listOf(Triple(0.24, 0.22, 0.006), Triple(0.78, 0.2, 0.005), Triple(0.84, 0.62, 0.004), Triple(0.38, 0.36, 0.003), Triple(0.68, 0.78, 0.004))) {
    if (size >= 64) {
      g.color = colour(0xEBF0FF, 0.6)
      g.fill(Ellipse2D.Double((x - r) * s, (y - r) * s, 2 * r * s, 2 * r * s))
    }
  }
  // The glow: the lines drawn wide and blurred, laid on twice, a wide one and a tight one.
  for ((spread, strength) in listOf(0.045 to 0.9, 0.014 to 1.0)) {
    val glow = BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB)
    val gg = glow.createGraphics()
    lines(gg, line * 2.2)
    gg.dispose()
    val blurred = boxBlur(glow, maxOf(1, (spread * s / 3).toInt()))
    g.composite = AlphaComposite.getInstance(AlphaComposite.SRC_OVER, strength.toFloat())
    g.drawImage(blurred, 0, 0, null)
  }
  g.composite = AlphaComposite.SrcOver
  val crisp = image.createGraphics()
  lines(crisp, line)
  crisp.dispose()
  g.dispose()
  return image
}

// Three passes of a box blur, near enough a Gaussian, on every channel of an ARGB image.
fun boxBlur(source: BufferedImage, radius: Int): BufferedImage {
  val w = source.width
  val h = source.height
  var pixels = source.getRGB(0, 0, w, h, null, 0, w)
  fun pass(input: IntArray, horizontal: Boolean): IntArray {
    val out = IntArray(input.size)
    val lines = if (horizontal) h else w
    val length = if (horizontal) w else h
    val span = 2 * radius + 1
    for (l in 0 until lines) {
      fun at(i: Int) = input[if (horizontal) l * w + i.coerceIn(0, length - 1) else i.coerceIn(0, length - 1) * w + l]
      val sum = IntArray(4)
      for (i in -radius..radius) {
        val p = at(i)
        for (c in 0 until 4) sum[c] += (p ushr (c * 8)) and 0xFF
      }
      for (i in 0 until length) {
        var p = 0
        for (c in 0 until 4) p = p or ((sum[c] / span) shl (c * 8))
        out[if (horizontal) l * w + i else i * w + l] = p
        val gone = at(i - radius)
        val come = at(i + radius + 1)
        for (c in 0 until 4) sum[c] += ((come ushr (c * 8)) and 0xFF) - ((gone ushr (c * 8)) and 0xFF)
      }
    }
    return out
  }
  repeat(3) {
    pixels = pass(pass(pixels, true), false)
  }
  return BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB).apply { setRGB(0, 0, w, h, pixels, 0, w) }
}

val appIcon by
    tasks.registering {
      description = "Draws the program's icon from the fighter's outline into desktop/build/icon."
      group = "distribution"
      val shipFile = rootProject.layout.projectDirectory.file("assets/data/ships/fighter.json")
      val out = layout.buildDirectory.dir("icon")
      inputs.file(shipFile)
      outputs.dir(out)
      doLast {
        if (System.getProperty("java.awt.headless") == null) {
          System.setProperty("java.awt.headless", "true")
        }
        @Suppress("UNCHECKED_CAST")
        val shape =
            ((groovy.json.JsonSlurper().parse(shipFile.asFile) as Map<String, Any>)["shape"] as List<Map<String, Number>>)
                .map { it.getValue("x").toDouble() to it.getValue("y").toDouble() }
        val dir = out.get().asFile
        dir.deleteRecursively()
        val iconset = dir.resolve("$appName.iconset").apply { mkdirs() }
        val drawn = iconSizes.associateWith { drawIcon(it, shape) }
        ImageIO.write(drawn.getValue(1024), "png", dir.resolve("icon.png"))
        // The names iconutil reads: each size, and each at twice its pixels.
        for (size in listOf(16, 32, 128, 256, 512)) {
          ImageIO.write(drawn.getValue(size), "png", iconset.resolve("icon_${size}x$size.png"))
          ImageIO.write(drawn.getValue(size * 2), "png", iconset.resolve("icon_${size}x$size@2x.png"))
        }
        if (os.isMacOsX) {
          val made =
              ProcessBuilder("iconutil", "-c", "icns", "-o", dir.resolve("$appName.icns").path, iconset.path)
                  .inheritIO()
                  .start()
                  .waitFor()
          if (made != 0) {
            throw GradleException("iconutil could not make the icon (exit $made)")
          }
        }
      }
    }

val appImage by
    tasks.registering(Exec::class) {
      description =
          "Builds the game with its own Java for this system into desktop/build/package/image."
      group = "distribution"
      dependsOn(packageInput, packageContent, appIcon)
      val input = packageDir.map { it.dir("input") }
      val content = packageDir.map { it.dir("content") }
      val icon = layout.buildDirectory.file("icon/$appName.icns")
      inputs.dir(content)
      inputs.dir(layout.buildDirectory.dir("icon"))
      inputs.property("version", releaseVersion)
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
            releaseVersion,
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
            content.get().asFile.listFiles()!!.sorted().joinToString(",") { it.path },
            "--jlink-options",
            "--compress=zip-6 --strip-debug --no-header-files --no-man-pages --strip-native-commands")
        if (os.isMacOsX) {
          args(
              "--java-options",
              "-XstartOnFirstThread",
              "--mac-package-identifier",
              "net.force2dev.fysix2",
              "--mac-package-name",
              "Fysix 2",
              "--icon",
              icon.get().asFile.path)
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

// Starts a packaged program from an empty folder and with a home folder of its own, as on a
// computer that has never run the game, and checks that it reaches its main menu in time, writes
// no error and keeps its log in the player's directory. Its files are in the folder given.
fun startPackage(launcher: File, dir: File) {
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
    // The game's log, in the player's own directory (docs/adr/0136).
    val log = home.resolve(".fysix2/logs/fysix2.0.log")
    if (!log.isFile || !log.readText().contains("Fysix 2 $releaseVersion+")) {
      throw GradleException("The packaged game wrote no log naming its version in $log")
    }
    logger.lifecycle("The game's log: $log")
    if (process.exitValue() != 0) {
      throw GradleException(
          "The start check of the package failed (exit ${process.exitValue()}): $report, $output")
    }
  } finally {
    keepAwake?.destroy()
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
    // The licences beside the program, where the credits say they are, the icon and the version
    // (docs/adr/0103, docs/adr/0124, docs/adr/0136).
    val app = image.get().asFile.listFiles()!!.single()
    // The check of unused entries is first shown to name libGDX's default font, planted by its own
    // names in a jar, and to pass a font of another name beside it.
    val unusedPlants = listOf("com/badlogic/gdx/utils/lsans-15.fnt", "com/badlogic/gdx/utils/lsans-15.png")
    val unusedDir = work.get().asFile.resolve("planted-unused").apply { deleteRecursively(); mkdirs() }
    ZipOutputStream(unusedDir.resolve("planted-gdx.jar").outputStream()).use { jar ->
      for (plant in unusedPlants + "com/badlogic/gdx/utils/arial-15.fnt") {
        jar.putNextEntry(ZipEntry(plant))
        jar.closeEntry()
      }
    }
    val unusedNamed = unusedInJars(unusedDir)
    if (unusedNamed != unusedPlants.map { "planted-gdx.jar!$it" }) {
      throw GradleException(
          "The check of unused entries does not name the planted $unusedPlants alone: $unusedNamed")
    }
    val missing = missingFromPackage(app)
    if (missing.isNotEmpty()) {
      throw GradleException("The package lacks:\n" + missing.joinToString("\n"))
    }
    logger.lifecycle(
        "The package holds the ${requiredLicences.size} licences, the runtime's legal folder" +
            (if (os.isMacOsX) ", the icon and the version $releaseVersion" else "") +
            ", and no unused entry; the check named both planted")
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
    startPackage(launcher, work.get().asFile)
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

// The release (docs/adr/0136): the package, as one zip for macOS on Apple silicon, with the
// handbook, the game's licence, the third-party licences and the release notes beside it, and the
// zip's SHA-256 in a file beside the zip. The handbook and the notes are written in Markdown under
// docs/ and travel as simple HTML pages, made by markdownPage below.

// A page of HTML from the Markdown the handbook and the notes are written in: headings,
// paragraphs, lists, tables, bold, italic, code and links, which is all they use.
fun markdownPage(markdown: String): String {
  fun escape(text: String) = text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
  fun inline(text: String) =
      escape(text)
          .replace(Regex("`([^`]+)`"), "<code>$1</code>")
          .replace(Regex("\\*\\*([^*]+)\\*\\*"), "<strong>$1</strong>")
          .replace(Regex("(?<![\\w])_([^_]+)_(?![\\w])"), "<em>$1</em>")
          .replace(Regex("\\[([^]]+)]\\(([^)]+)\\)"), "<a href=\"$2\">$1</a>")
  fun cells(row: String) = row.trim().removePrefix("|").removeSuffix("|").split("|").map { it.trim() }
  val body = StringBuilder()
  var title = "Fysix 2"
  val lines = markdown.replace(Regex("<!--.*?-->", RegexOption.DOT_MATCHES_ALL), "").lines()
  var i = 0
  while (i < lines.size) {
    val line = lines[i]
    when {
      line.isBlank() -> i++
      line.startsWith("#") -> {
        val level = line.takeWhile { it == '#' }.length
        val text = line.drop(level).trim()
        if (level == 1) title = text
        body.append("<h$level>${inline(text)}</h$level>\n")
        i++
      }
      line.startsWith("|") -> {
        val rows = lines.drop(i).takeWhile { it.startsWith("|") }
        body.append("<table>\n<tr>")
        cells(rows[0]).forEach { body.append("<th>${inline(it)}</th>") }
        body.append("</tr>\n")
        rows.drop(2).forEach { row ->
          body.append("<tr>")
          cells(row).forEach { body.append("<td>${inline(it)}</td>") }
          body.append("</tr>\n")
        }
        body.append("</table>\n")
        i += rows.size
      }
      Regex("^(- |\\d+\\. ).*").matches(line) -> {
        val ordered = line[0].isDigit()
        val items = lines.drop(i).takeWhile { Regex("^(- |\\d+\\. ).*").matches(it) }
        body.append(if (ordered) "<ol>\n" else "<ul>\n")
        items.forEach { body.append("<li>${inline(it.substringAfter(' '))}</li>\n") }
        body.append(if (ordered) "</ol>\n" else "</ul>\n")
        i += items.size
      }
      else -> {
        val paragraph =
            lines.drop(i).takeWhile {
              it.isNotBlank() && !it.startsWith("#") && !it.startsWith("|") &&
                  !Regex("^(- |\\d+\\. ).*").matches(it)
            }
        body.append("<p>${inline(paragraph.joinToString(" "))}</p>\n")
        i += paragraph.size
      }
    }
  }
  // In the game's colours: the dark of space, white text, mint headings, yellow links.
  return """
      |<!DOCTYPE html>
      |<html><head><meta charset="utf-8"><title>${escape(title)}</title>
      |<meta name="viewport" content="width=device-width, initial-scale=1">
      |<style>
      |body { background: #05040F; color: #EBF0FF; font: 16px/1.6 -apple-system, "Helvetica Neue", sans-serif; max-width: 46em; margin: 3em auto; padding: 0 1.5em; }
      |h1, h2, h3 { color: #59F2A6; font-weight: 600; letter-spacing: 0.02em; }
      |h1 { font-size: 2em; border-bottom: 2px solid #3399E0; padding-bottom: 0.3em; }
      |h2 { font-size: 1.35em; margin-top: 2em; }
      |a { color: #FFDB40; }
      |code { background: #12112A; padding: 0.1em 0.35em; border-radius: 4px; }
      |strong { color: #FFFFFF; }
      |table { border-collapse: collapse; margin: 1em 0; }
      |th, td { border: 1px solid #23305A; padding: 0.35em 0.9em; text-align: left; }
      |th { background: #0D0B26; color: #59F2A6; }
      |li { margin: 0.25em 0; }
      |</style></head>
      |<body>
      |""".trimMargin() + body + "</body></html>\n"
}

val releaseName = "$appName-$releaseVersion-macos-arm64"

// The release notes of a version are kept by its major and minor number: 1.0.0 and 1.0.1 share
// docs/release/1.0/, so that a release changes gradle.properties and nothing else (docs/adr/0136).
val releaseNotes = "release/${releaseVersion.split('.').take(2).joinToString(".")}/versionsanteckningar.md"

val releaseZip by
    tasks.registering {
      description =
          "Makes desktop/build/release/$releaseName.zip with the package, the handbook, the " +
              "licences and the release notes, and its SHA-256; then starts the app unpacked from it."
      group = "distribution"
      dependsOn(appImage)
      val image = packageDir.map { it.dir("image") }
      val out = layout.buildDirectory.dir("release")
      val docs = rootProject.layout.projectDirectory.dir("docs")
      val licence = rootProject.layout.projectDirectory.file("LICENSE")
      val licences = layout.projectDirectory.dir("licenses")
      val fonts = rootProject.layout.projectDirectory.dir("assets/fonts")
      inputs.dir(image)
      inputs.dir(docs.dir("handbok"))
      inputs.file(docs.file(releaseNotes))
      inputs.file(licence)
      inputs.dir(licences)
      outputs.dir(out)
      outputs.upToDateWhen { false }
      doLast {
        if (!os.isMacOsX || hostTarget != "macos arm64") {
          throw GradleException("The release is made on macOS on Apple silicon only (docs/adr/0136)")
        }
        fun run(vararg command: String) {
          val exit = ProcessBuilder(*command).inheritIO().start().waitFor()
          if (exit != 0) {
            throw GradleException("${command.joinToString(" ")} failed (exit $exit)")
          }
        }
        val dir = out.get().asFile
        dir.deleteRecursively()
        val stage = dir.resolve("stage/$releaseName").apply { mkdirs() }
        // ditto keeps the bundle as it is: its links, permissions and signature.
        run("ditto", image.get().asFile.resolve("$appName.app").path, stage.resolve("$appName.app").path)
        stage.resolve("Handbok.html").writeText(markdownPage(docs.file("handbok/handbok.md").asFile.readText()))
        stage.resolve("Handbook.html").writeText(markdownPage(docs.file("handbok/handbook.md").asFile.readText()))
        stage.resolve("Release notes.html")
            .writeText(markdownPage(docs.file(releaseNotes).asFile.readText()))
        licence.asFile.copyTo(stage.resolve("LICENSE.txt"))
        licences.asFile.copyRecursively(stage.resolve("Licenses"))
        for (font in listOf("TitilliumWeb-OFL.txt", "Audiowide-OFL.txt")) {
          fonts.file(font).asFile.copyTo(stage.resolve("Licenses/fonts/$font"))
        }
        val zip = dir.resolve("$releaseName.zip")
        run("ditto", "-c", "-k", "--keepParent", stage.path, zip.path)
        val sha =
            MessageDigest.getInstance("SHA-256")
                .digest(zip.readBytes())
                .joinToString("") { String.format(Locale.ROOT, "%02x", it) }
        // In the form `shasum -a 256 -c` reads.
        dir.resolve("$releaseName.zip.sha256").writeText("$sha  ${zip.name}\n")

        // The zip as a player gets it: unpacked, whole, signed as built, and it starts.
        val check = dir.resolve("check")
        val unpacked = check.resolve("unpacked").apply { mkdirs() }
        run("ditto", "-x", "-k", zip.path, unpacked.path)
        val root = unpacked.resolve(releaseName)
        val app = root.resolve("$appName.app")
        val missing =
            missingFromPackage(app) +
                listOf("Handbok.html", "Handbook.html", "Release notes.html", "LICENSE.txt", "Licenses/README.txt")
                    .filter { !root.resolve(it).isFile }
        if (missing.isNotEmpty()) {
          throw GradleException("The release's zip lacks:\n" + missing.joinToString("\n"))
        }
        run("codesign", "--verify", "--deep", "--strict", app.path)
        startPackage(app.resolve("Contents/MacOS/$appName"), check.resolve("start"))
        logger.lifecycle(
            String.format(
                Locale.ROOT,
                "The release: %s, %.1f MB, SHA-256 %s",
                zip.path,
                zip.length() / 1_000_000.0,
                sha))
      }
    }
