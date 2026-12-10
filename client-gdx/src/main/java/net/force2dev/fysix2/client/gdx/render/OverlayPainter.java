package net.force2dev.fysix2.client.gdx.render;

import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.Disposable;
import net.force2dev.fysix2.clientcore.api.ColourVision;
import net.force2dev.fysix2.clientcore.api.DrawList;
import net.force2dev.fysix2.clientcore.api.FrameContext;

/**
 * Draws a pane's interface shapes, the radar and the arrows at the edge (FX_R08.14), on top of the
 * finished world image. It is called from the interface step of the chain, after every world stage,
 * so the shapes are never distorted (FX_R14.03).
 */
public final class OverlayPainter implements Disposable {

  private final ShapeRenderer shapes = new ShapeRenderer();
  private final DrawListPainter painter = new DrawListPainter();

  /** Creates the painter; the caller disposes it. */
  public OverlayPainter() {}

  /**
   * Draws the shapes in the bound target's own pixels.
   *
   * @param list the shapes
   * @param width width of the bound part of the target, in pixels
   * @param height height of the bound part of the target, in pixels
   * @param colours the colours for the player's colour vision (FX_R16.10)
   */
  public void paint(DrawList list, int width, int height, ColourVision colours) {
    shapes.getProjectionMatrix().setToOrtho2D(0, 0, width, height);
    shapes.updateMatrices();
    painter.show(list);
    painter.paint(shapes, FrameContext.plain(width, height, colours));
  }

  @Override
  public void dispose() {
    shapes.dispose();
  }
}
