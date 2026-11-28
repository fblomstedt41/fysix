package net.force2dev.fysix2.client.gdx.render;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import net.force2dev.fysix2.clientcore.api.FrameContext;

/**
 * First stage: draws the world. In wave W0 the "world" is whatever the given painter draws; from
 * wave W1 it draws the draw list built from the simulation.
 */
public final class WorldStage implements RenderStage {

  /** Draws a scene with the shape renderer, which is already set up for pixel coordinates. */
  @FunctionalInterface
  public interface Painter {

    /**
     * Draws the scene.
     *
     * @param shapes renderer with a projection of one unit per pixel, origin lower left
     * @param context the frame being drawn
     */
    void paint(ShapeRenderer shapes, FrameContext context);
  }

  private final ShapeRenderer shapes = new ShapeRenderer();
  private final Painter painter;

  /**
   * Creates the stage.
   *
   * @param painter draws the scene
   */
  public WorldStage(Painter painter) {
    this.painter = painter;
  }

  @Override
  public void render(FrameContext context, Texture input) {
    shapes.getProjectionMatrix().setToOrtho2D(0, 0, context.width(), context.height());
    shapes.updateMatrices();
    painter.paint(shapes, context);
  }

  @Override
  public void dispose() {
    shapes.dispose();
  }
}
