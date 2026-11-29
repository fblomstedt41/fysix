// Bots: they read the world and give controls, like a player at the keyboard (FX_R12.01).
plugins { id("fysix.pure-module") }

dependencies {
  api(project(":sim"))
  testImplementation(project(":testkit"))
}

// The long run of bot matches (docs/adr/0028). Not part of `quick` or `check`; run with `./gradlew soak`.
val soakTest =
    tasks.register<Test>("soakTest") {
      description = "Runs a thousand bot matches and writes build/soak/rapport.md."
      group = "verification"
      testClassesDirs = sourceSets["test"].output.classesDirs
      classpath = sourceSets["test"].runtimeClasspath
      useJUnitPlatform { includeTags("soak") }
      systemProperty("fysix.soak.report", rootProject.layout.buildDirectory.file("soak/rapport.md").get().asFile.absolutePath)
      System.getProperty("fysix.soak.matches")?.let { systemProperty("fysix.soak.matches", it) }
      outputs.upToDateWhen { false }
    }
