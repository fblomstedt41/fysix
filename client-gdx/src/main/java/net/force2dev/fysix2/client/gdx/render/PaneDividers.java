package net.force2dev.fysix2.client.gdx.render;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.Disposable;
import java.util.List;
import net.force2dev.fysix2.clientcore.api.GamePane;
import net.force2dev.fysix2.clientcore.api.Palette;

/** Draws a line between the panes of a split screen, so that each player's part is clear. */
public final class PaneDividers implements Disposable {

  private final ShapeRenderer shapes = new ShapeRenderer();

  /** Creates the painter. */
  public PaneDividers() {}

  /**
   * Draws the lines along the inner edges of the panes.
   *
   * @param width width of the screen in pixels
   * @param height height of the screen in pixels
   * @param panes the panes; nothing is drawn for one
   */
  public void paint(int width, int height, List<GamePane> panes) {
    if (panes.size() < 2) {
      return;
    }
    float thickness = Math.max(2f, height / 360f);
    Gdx.gl.glViewport(0, 0, width, height);
    Gdx.gl.glEnable(GL20.GL_BLEND);
    shapes.getProjectionMatrix().setToOrtho2D(0, 0, width, height);
    shapes.updateMatrices();
    shapes.begin(ShapeRenderer.ShapeType.Filled);
    // Not the walls' colour, so that the line is never taken for a wall.
    Palette colour = Palette.WHITE;
    shapes.setColor(colour.red(), colour.green(), colour.blue(), 0.45f);
    for (GamePane pane : panes) {
      if (pane.x() > 0) {
        shapes.rect(pane.x() - thickness / 2, pane.y(), thickness, pane.height());
      }
      if (pane.y() > 0) {
        shapes.rect(pane.x(), pane.y() - thickness / 2, pane.width(), thickness);
      }
    }
    shapes.end();
  }

  @Override
  public void dispose() {
    shapes.dispose();
  }
}
