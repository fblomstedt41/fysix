pluginManagement {
  includeBuild("build-logic")
  repositories {
    gradlePluginPortal()
    mavenCentral()
  }
}

plugins {
  // Lets Gradle download a JDK 21 toolchain when none is installed (Homebrew JDKs are not auto-detected).
  id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

dependencyResolutionManagement {
  repositoriesMode = RepositoriesMode.FAIL_ON_PROJECT_REPOS
  repositories { mavenCentral() }
}

rootProject.name = "fysix2"

// Modules are added in the wave that first needs them (FX_R18.11). See docs/arkitektur/moduler.md.
include(
    "format",
    "sim",
    "ai",
    "session",
    "client-core",
    "editor-core",
    "testkit",
    "kravtool",
    "lab",
    "archtest",
    "client-gdx",
    "desktop")
