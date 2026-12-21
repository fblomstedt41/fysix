// Root build: the lifecycle tasks that hooks, CI and wave gates call.
//
//   ./gradlew quick         every commit: formatting, fast tests, architecture rules, requirement check
//   ./gradlew check         every push:   quick + slow tests + render tests
//   ./gradlew soak          wave gate:    a thousand bot duels and W8's team and class matches, report in build/soak/rapport.md
//   ./gradlew sounds        makes assets/sounds/*.wav from the parameter files beside them
//   ./gradlew kravGenerate  regenerates docs/krav/matris.md and the tables in the specification
plugins { base }

val kravRuntime: Configuration = configurations.create("kravRuntime")

dependencies { kravRuntime(project(":kravtool")) }

fun kravTask(name: String, command: String, about: String) =
    tasks.register<JavaExec>(name) {
      description = about
      group = "verification"
      classpath = kravRuntime
      mainClass = "net.force2dev.fysix2.kravtool.KravTool"
      args(command, rootDir.absolutePath)
      // Inputs are read straight from the working tree, so always run.
      outputs.upToDateWhen { false }
    }

val labRuntime: Configuration = configurations.create("labRuntime")

dependencies { labRuntime(project(":lab")) }

tasks.register<JavaExec>("labb") {
  description = "Runs the physics lab and writes its report to build/labb."
  group = "verification"
  classpath = labRuntime
  mainClass = "net.force2dev.fysix2.lab.LabRunner"
  args(rootDir.resolve("assets").absolutePath, layout.buildDirectory.dir("labb").get().asFile.absolutePath)
  // Measures the running machine too, so always run.
  outputs.upToDateWhen { false }
}

val soundRuntime: Configuration = configurations.create("soundRuntime")

dependencies { soundRuntime(project(":client-core")) }

tasks.register<JavaExec>("sounds") {
  description = "Makes the sound files under assets/sounds from their parameter files (docs/adr/0032)."
  group = "build"
  classpath = soundRuntime
  mainClass = "net.force2dev.fysix2.clientcore.internal.SoundFiles"
  args(rootDir.resolve("assets").absolutePath)
}

tasks.register("perf") {
  description =
      "Measures the step time and a frame of particles under full load; writes build/perf/."
  group = "verification"
  dependsOn(":sim:perfTest", ":client-core:perfTest")
}

tasks.register("soak") {
  description = "Runs a thousand bot duels and W8's team modes and class duels; writes build/soak/rapport.md (docs/adr/0028, 0092)."
  group = "verification"
  dependsOn(":ai:soakTest")
}

val kravGenerate =
    kravTask("kravGenerate", "generate", "Regenerates the requirement matrix and specification tables.")

val kravCheck =
    kravTask("kravCheck", "check", "Fails when requirements, tests and generated documents disagree.")

val quick =
    tasks.register("quick") {
      description = "Everything a commit must pass: formatting, fast tests, architecture, requirements."
      group = "verification"
      dependsOn(kravCheck)
      subprojects.forEach { sub ->
        dependsOn(
            sub.tasks.matching {
              it.name == "spotlessCheck" || it.name == "test" || it.name == "timedTest"
            })
      }
    }

// A test whose limit is a time runs once every module's other fast tests are done, so that the
// machine is not busy with them (docs/adr/0087).
subprojects {
  tasks.matching { it.name == "timedTest" }.configureEach {
    mustRunAfter(rootProject.subprojects.map { sub -> sub.tasks.matching { it.name == "test" } })
  }
}

tasks.named("check") {
  dependsOn(quick)
  subprojects.forEach { sub -> dependsOn(sub.tasks.matching { it.name == "check" }) }
}

// Which modules a module may depend on: first in production code, then additionally in tests.
// This table is the architecture (docs/arkitektur/moduler.md); a dependency that is not listed
// here fails the build, and a new module must be added here before it can be built (FX_R18.03).
// It catches mistakes, not intent: a dependency given as a jar file is not seen.
val allowedModuleDependencies =
    mapOf(
        ":format" to (setOf<String>() to setOf(":testkit")),
        ":sim" to (setOf(":format") to setOf(":testkit")),
        ":ai" to (setOf(":sim") to setOf(":testkit")),
        ":session" to (setOf(":sim", ":ai") to setOf(":testkit")),
        ":client-core" to (setOf(":session", ":editor-core") to setOf(":testkit")),
        ":editor-core" to (setOf(":format", ":sim") to setOf(":testkit")),
        ":testkit" to (setOf<String>() to setOf<String>()),
        ":kravtool" to (setOf<String>() to setOf(":testkit")),
        ":lab" to (setOf(":sim", ":format") to setOf(":testkit")),
        ":archtest" to
            (setOf<String>() to
                setOf(
                    ":format", ":sim", ":ai", ":session", ":client-core", ":editor-core", ":testkit")),
        ":client-gdx" to (setOf(":client-core") to setOf(":testkit")),
        ":desktop" to (setOf(":client-gdx") to setOf(":testkit")),
    )

subprojects {
  afterEvaluate {
    // Every module must declare which kind it is, so that no module escapes the boundary rules:
    // pure (no libGDX on the classpath) or gdx (thin adapters).
    val kind = listOf("fysix.pure-module", "fysix.gdx-module").filter { plugins.hasPlugin(it) }
    if (kind.size != 1) {
      throw GradleException(
          "Module $path must apply exactly one of fysix.pure-module and fysix.gdx-module")
    }
    val (production, testOnly) =
        allowedModuleDependencies[path]
            ?: throw GradleException(
                "Module $path is not in the module dependency table in the root build.gradle.kts")
    configurations.forEach { configuration ->
      val allowed = if (configuration.name.startsWith("test")) production + testOnly else production
      configuration.dependencies.withType<ProjectDependency>().forEach { dependency ->
        if (dependency.path !in allowed) {
          throw GradleException(
              "Module $path must not depend on ${dependency.path} in ${configuration.name}; " +
                  "allowed: $allowed (root build.gradle.kts, FX_R18.03)")
        }
      }
    }
  }
}
