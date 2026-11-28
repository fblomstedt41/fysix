// A "pure" module: plain Java with no graphics, audio or windowing on the classpath (FX_R18.03).
// libGDX is deliberately not available here, so an import of it does not compile.
plugins {
  id("fysix.java-base")
  `java-library`
}

configurations.configureEach {
  resolutionStrategy.eachDependency {
    if (requested.group == "com.badlogicgames.gdx" || requested.group.startsWith("org.lwjgl")) {
      throw GradleException(
          "Pure module ${project.path} must not depend on ${requested.group}:${requested.name} (FX_R18.03)")
    }
  }
}
