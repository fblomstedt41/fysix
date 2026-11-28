// Root build: the lifecycle tasks that hooks, CI and wave gates call.
//
//   ./gradlew quick         every commit: formatting, fast tests, architecture rules, requirement check
//   ./gradlew check         every push:   quick + slow tests + render tests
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
        dependsOn(sub.tasks.matching { it.name == "spotlessCheck" || it.name == "test" })
      }
    }

tasks.named("check") {
  dependsOn(quick)
  subprojects.forEach { sub -> dependsOn(sub.tasks.matching { it.name == "check" }) }
}

// Every module must declare which kind it is, so that no module escapes the boundary rules
// (FX_R18.03): pure (no libGDX on the classpath) or gdx (thin adapters).
subprojects {
  afterEvaluate {
    val kind = listOf("fysix.pure-module", "fysix.gdx-module").filter { plugins.hasPlugin(it) }
    if (kind.size != 1) {
      throw GradleException(
          "Module $path must apply exactly one of fysix.pure-module and fysix.gdx-module")
    }
  }
}
