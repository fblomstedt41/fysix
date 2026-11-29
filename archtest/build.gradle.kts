// Architecture rules. Test-only module: it has every pure module on its class path, and reads the
// compiled classes of the libGDX modules as files, so that libGDX never comes onto the class path.
plugins { id("fysix.pure-module") }

val gdxModuleClasses =
    files(
        project(":client-gdx").layout.buildDirectory.dir("classes/java/main"),
        project(":desktop").layout.buildDirectory.dir("classes/java/main"),
    )

tasks.test {
  dependsOn(":client-gdx:compileJava", ":desktop:compileJava")
  inputs.files(gdxModuleClasses).withPathSensitivity(PathSensitivity.RELATIVE)
  systemProperty("fysix.gdxModuleClasses", gdxModuleClasses.asPath)
}

dependencies {
  testImplementation(project(":format"))
  testImplementation(project(":sim"))
  testImplementation(project(":ai"))
  testImplementation(project(":session"))
  testImplementation(project(":client-core"))
  testImplementation(project(":testkit"))
  testImplementation(libs.archunit)
}
