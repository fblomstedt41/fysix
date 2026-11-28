// Everything the client decides that needs no graphics card: camera, particles, what to draw,
// controls and the developer panel. Tested without a window.
plugins { id("fysix.pure-module") }

dependencies {
  api(project(":session"))
  testImplementation(project(":testkit"))
}
