// Architecture rules for the pure modules. Test-only module: it sees every pure module at once.
plugins { id("fysix.pure-module") }

dependencies {
  testImplementation(project(":format"))
  testImplementation(project(":sim"))
  testImplementation(project(":testkit"))
  testImplementation(libs.archunit)
}
