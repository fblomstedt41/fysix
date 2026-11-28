package net.force2dev.fysix2.client.gdx.render;

import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import net.force2dev.fysix2.clientcore.api.FrameContext;

/** Adds a soft glow around bright lines. A single-pass placeholder until wave W9 (FX_R14.12). */
public final class GlowStage extends FullscreenStage {

  private final float amount;

  /**
   * Compiles the glow shader.
   *
   * @param amount how much of the blurred image is added, 0 for none
   */
  public GlowStage(float amount) {
    super("glow");
    this.amount = amount;
  }

  @Override
  void setUniforms(ShaderProgram shader, FrameContext context) {
    shader.setUniformf("u_resolution", context.width(), context.height());
    shader.setUniformf("u_amount", amount);
  }
}
