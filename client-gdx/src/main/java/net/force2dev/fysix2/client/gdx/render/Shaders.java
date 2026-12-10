package net.force2dev.fysix2.client.gdx.render;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import net.force2dev.fysix2.clientcore.api.FrameContext;

/** Loads shader programs from the {@code shaders} asset directory and fails loudly on errors. */
final class Shaders {

  private Shaders() {}

  /**
   * Compiles a full-screen pass: the shared vertex shader plus the named fragment shader. The
   * constants {@code MAX_RINGS} and {@code MAX_LIGHTS} are defined for the shader from {@link
   * FrameContext#MAX_RINGS} and {@link FrameContext#MAX_LIGHTS}.
   *
   * @param fragmentName file name without extension, for example {@code "distortion"}
   * @return the compiled program; the caller disposes it
   * @throws IllegalStateException with the compiler log when the shader does not compile
   */
  static ShaderProgram fullscreenPass(String fragmentName) {
    String vertex = Gdx.files.internal("shaders/pass.vert").readString("UTF-8");
    String fragment =
        "#define MAX_RINGS "
            + FrameContext.MAX_RINGS
            + "\n#define MAX_LIGHTS "
            + FrameContext.MAX_LIGHTS
            + "\n"
            + Gdx.files.internal("shaders/" + fragmentName + ".frag").readString("UTF-8");
    ShaderProgram program = new ShaderProgram(vertex, fragment);
    if (!program.isCompiled()) {
      String log = program.getLog();
      program.dispose();
      throw new IllegalStateException("Shader '" + fragmentName + "' did not compile: " + log);
    }
    return program;
  }
}
