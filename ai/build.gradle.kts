import java.time.Duration

// Bots: they read the world and give controls, like a player at the keyboard (FX_R12.01).
plugins { id("fysix.pure-module") }

dependencies {
  api(project(":sim"))
  testImplementation(project(":testkit"))
}

// The long run of bot matches (docs/adr/0028). Not part of `quick` or `check`; run with `./gradlew soak`.
val soakTest =
    tasks.register<Test>("soakTest") {
      description = "Runs a thousand bot duels and W8's team modes and class duels; writes build/soak/rapport.md."
      group = "verification"
      testClassesDirs = sourceSets["test"].output.classesDirs
      classpath = sourceSets["test"].runtimeClasspath
      useJUnitPlatform { includeTags("soak") }
      systemProperty("fysix.soak.report", rootProject.layout.buildDirectory.file("soak/rapport.md").get().asFile.absolutePath)
      System.getProperty("fysix.soak.matches")?.let { systemProperty("fysix.soak.matches", it) }
      System.getProperty("fysix.soak.w8seeds")?.let { systemProperty("fysix.soak.w8seeds", it) }
      System.getProperty("fysix.soak.threads")?.let { systemProperty("fysix.soak.threads", it) }
      outputs.upToDateWhen { false }
      // The team modes are played to the setup's limits of points since docs/adr/0109, which makes
      // the run longer: a run that stands still stops with a failure that names the task, as
      // slowTest does (docs/adr/0087, addendum of 2026-12-10).
      timeout = Duration.ofMinutes(90)
    }
