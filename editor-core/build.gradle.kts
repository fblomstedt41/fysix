// The level editor's logic: the document, its commands with undo, the schema of the level format,
// the check, the mirror and the physics aids (docs/adr/0058). The editor's window is client-gdx's.
plugins { id("fysix.pure-module") }

dependencies {
  api(project(":format"))
  api(project(":sim"))
  testImplementation(project(":testkit"))
}
