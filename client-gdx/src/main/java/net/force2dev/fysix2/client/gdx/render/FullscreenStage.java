package net.force2dev.fysix2.client.gdx.render;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import net.force2dev.fysix2.clientcore.api.FrameContext;

/**
 * Base for stages that redraw the previous stage's image through a fragment shader, covering the
 * whole target.
 */
abstract class FullscreenStage implements RenderStage {

  private final ShaderProgram shader;
  private final SpriteBatch batch;

  FullscreenStage(String fragmentName) {
    this.shader = Shaders.fullscreenPass(fragmentName);
    this.batch = new SpriteBatch(1, shader);
  }

  /**
   * Sets the uniforms of this stage. Called with the shader bound, before the image is drawn.
   *
   * @param shader the stage's shader
   * @param context the frame being drawn
   */
  abstract void setUniforms(ShaderProgram shader, FrameContext context);

  @Override
  public final void render(FrameContext context, Texture input) {
    if (input == null) {
      throw new IllegalStateException(getClass().getSimpleName() + " cannot be the first stage");
    }
    int width = context.width();
    int height = context.height();
    batch.getProjectionMatrix().setToOrtho2D(0, 0, width, height);
    batch.disableBlending();
    batch.begin();
    setUniforms(shader, context);
    // Off-screen images are stored bottom row first; flipping keeps every stage upright.
    batch.draw(input, 0, 0, width, height, 0, 0, input.getWidth(), input.getHeight(), false, true);
    batch.end();
  }

  @Override
  public void dispose() {
    batch.dispose();
    shader.dispose();
  }
}
