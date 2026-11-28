plugins { id("fysix.pure-module") }

dependencies {
  api(project(":format"))
  testImplementation(project(":testkit"))
}
