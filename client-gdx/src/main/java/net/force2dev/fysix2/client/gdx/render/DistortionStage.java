package net.force2dev.fysix2.client.gdx.render;

import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import java.util.List;
import net.force2dev.fysix2.clientcore.api.FrameContext;
import net.force2dev.fysix2.clientcore.api.Ring;

/**
 * Bends the whole world image along the shockwave fronts (FX_R14.03). With no fronts the image
 * passes through unchanged.
 */
public final class DistortionStage extends FullscreenStage {

  private final float[] rings = new float[FrameContext.MAX_RINGS * 4];
  private final float[] strengths = new float[FrameContext.MAX_RINGS];

  /** Compiles the distortion shader. */
  public DistortionStage() {
    super("distortion");
  }

  @Override
  void setUniforms(ShaderProgram shader, FrameContext context) {
    List<Ring> active = context.rings();
    for (int i = 0; i < FrameContext.MAX_RINGS; i++) {
      boolean used = i < active.size();
      rings[i * 4] = used ? active.get(i).centerX() : 0f;
      rings[i * 4 + 1] = used ? active.get(i).centerY() : 0f;
      rings[i * 4 + 2] = used ? active.get(i).radius() : 0f;
      rings[i * 4 + 3] = used ? active.get(i).width() : 1f;
      strengths[i] = used ? active.get(i).strength() : 0f;
    }
    shader.setUniformf("u_resolution", context.width(), context.height());
    shader.setUniformi("u_ringCount", active.size());
    shader.setUniform4fv("u_rings", rings, 0, rings.length);
    shader.setUniform1fv("u_strengths", strengths, 0, strengths.length);
  }
}
