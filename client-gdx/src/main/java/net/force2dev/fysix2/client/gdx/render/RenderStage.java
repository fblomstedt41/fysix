package net.force2dev.fysix2.client.gdx.render;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.utils.Disposable;
import net.force2dev.fysix2.clientcore.api.FrameContext;

/**
 * One step of the render pipeline. A stage draws into the render target that the pipeline has bound
 * and cleared for it; it never binds a target itself.
 */
public interface RenderStage extends Disposable {

  /**
   * Draws this stage's result.
   *
   * @param context the frame being drawn
   * @param input the result of the previous stage, or null for the first stage
   */
  void render(FrameContext context, Texture input);
}
