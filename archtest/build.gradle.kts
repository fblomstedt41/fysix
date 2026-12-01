// Architecture rules. Test-only module: it has every pure module on its class path, and reads the
// compiled classes of the libGDX modules as files, so that libGDX never comes onto the class path.
plugins { id("fysix.pure-module") }

val gdxModuleClasses =
    files(
        project(":client-gdx").layout.buildDirectory.dir("classes/java/main"),
        project(":desktop").layout.buildDirectory.dir("classes/java/main"),
    )

// The rule on catch blocks reads the source of every module (FX_R18.10), so a change in any of them
// must run the tests again.
val moduleSources = files(rootProject.subprojects.map { it.layout.projectDirectory.dir("src/main/java") })

// The rule on Swedish literals takes its words from the interface's text files (FX_R16.09).
val interfaceTexts = rootDir.resolve("assets/text")

tasks.test {
  dependsOn(":client-gdx:compileJava", ":desktop:compileJava")
  inputs.files(gdxModuleClasses).withPathSensitivity(PathSensitivity.RELATIVE)
  inputs.files(moduleSources).withPathSensitivity(PathSensitivity.RELATIVE)
  inputs.dir(interfaceTexts).withPathSensitivity(PathSensitivity.RELATIVE)
  systemProperty("fysix.gdxModuleClasses", gdxModuleClasses.asPath)
}

dependencies {
  testImplementation(project(":format"))
  testImplementation(project(":sim"))
  testImplementation(project(":ai"))
  testImplementation(project(":session"))
  testImplementation(project(":client-core"))
  testImplementation(project(":editor-core"))
  testImplementation(project(":testkit"))
  testImplementation(libs.archunit)
}
