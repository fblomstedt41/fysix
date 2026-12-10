package net.force2dev.fysix2.client.gdx.render;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.utils.Disposable;
import net.force2dev.fysix2.clientcore.api.FrameContext;

/**
 * One step of the render pipeline. A stage draws into the render target that the pipeline has bound
 * and cleared for it; it never binds a target itself while it draws. A stage that needs images of
 * its own, such as the glow's blurred copies, makes them in {@link #prepare}, before the pipeline
 * binds its target.
 */
public interface RenderStage extends Disposable {

  /**
   * Makes what the stage needs before it draws, in targets of its own. Called with no target of the
   * pipeline bound; the stage binds and releases its own. Does nothing unless the stage needs it.
   *
   * @param context the frame being drawn
   * @param input the result of the previous stage, or null for the first stage
   */
  default void prepare(FrameContext context, Texture input) {}

  /**
   * Draws this stage's result.
   *
   * @param context the frame being drawn
   * @param input the result of the previous stage, or null for the first stage
   */
  void render(FrameContext context, Texture input);
}
