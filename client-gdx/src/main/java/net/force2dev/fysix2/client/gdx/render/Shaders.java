package net.force2dev.fysix2.client.gdx.render;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;

/** Loads shader programs from the {@code shaders} asset directory and fails loudly on errors. */
final class Shaders {

  private Shaders() {}

  /**
   * Compiles a full-screen pass: the shared vertex shader plus the named fragment shader.
   *
   * @param fragmentName file name without extension, for example {@code "distortion"}
   * @return the compiled program; the caller disposes it
   * @throws IllegalStateException with the compiler log when the shader does not compile
   */
  static ShaderProgram fullscreenPass(String fragmentName) {
    ShaderProgram program =
        new ShaderProgram(
            Gdx.files.internal("shaders/pass.vert"),
            Gdx.files.internal("shaders/" + fragmentName + ".frag"));
    if (!program.isCompiled()) {
      String log = program.getLog();
      program.dispose();
      throw new IllegalStateException("Shader '" + fragmentName + "' did not compile: " + log);
    }
    return program;
  }
}
