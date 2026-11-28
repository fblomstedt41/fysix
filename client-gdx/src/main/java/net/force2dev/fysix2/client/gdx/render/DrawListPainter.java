package net.force2dev.fysix2.client.gdx.render;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import net.force2dev.fysix2.clientcore.api.DrawList;
import net.force2dev.fysix2.clientcore.api.FrameContext;
import net.force2dev.fysix2.clientcore.api.Palette;

/**
 * Draws a {@link DrawList} with libGDX, shape by shape in list order. It decides nothing: what is
 * drawn, where and in which order is all in the list.
 */
public final class DrawListPainter implements WorldStage.Painter {

  private DrawList list = new DrawList();

  /** Creates a painter with an empty list. */
  public DrawListPainter() {}

  /**
   * Sets what the next frame shows.
   *
   * @param list the shapes to draw
   */
  public void show(DrawList list) {
    this.list = list;
  }

  @Override
  public void paint(ShapeRenderer shapes, FrameContext context) {
    Gdx.gl.glEnable(GL20.GL_BLEND);
    Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
    shapes.setAutoShapeType(true);
    shapes.begin(ShapeRenderer.ShapeType.Line);
    // Wide lines are drawn as filled strips: the line width of the graphics driver cannot be
    // relied on above one pixel.
    float width = list.lineWidth();
    boolean wide = width > 1.01f;
    for (DrawList.Shape shape : list.shapes()) {
      Palette colour = shape.colour();
      shapes.setColor(colour.red(), colour.green(), colour.blue(), shape.strength());
      switch (shape) {
        case DrawList.Polyline line -> {
          shapes.set(wide ? ShapeRenderer.ShapeType.Filled : ShapeRenderer.ShapeType.Line);
          int n = line.size();
          for (int i = 0; i + 1 < n; i++) {
            segment(shapes, line.x(i), line.y(i), line.x(i + 1), line.y(i + 1), width);
          }
          if (line.closed() && n > 2) {
            segment(shapes, line.x(n - 1), line.y(n - 1), line.x(0), line.y(0), width);
          }
        }
        case DrawList.Disc disc -> {
          int segments = Math.max(16, Math.min(240, (int) (disc.radius() * 0.8f)));
          if (disc.filled()) {
            shapes.set(ShapeRenderer.ShapeType.Filled);
            shapes.circle(disc.x(), disc.y(), disc.radius(), segments);
          } else if (wide) {
            shapes.set(ShapeRenderer.ShapeType.Filled);
            ring(shapes, disc, segments, width);
          } else {
            shapes.set(ShapeRenderer.ShapeType.Line);
            shapes.circle(disc.x(), disc.y(), disc.radius(), segments);
          }
        }
        case DrawList.Dot dot -> {
          shapes.set(ShapeRenderer.ShapeType.Filled);
          float half = dot.size() / 2f;
          shapes.rect(dot.x() - half, dot.y() - half, dot.size(), dot.size());
        }
      }
    }
    shapes.end();
    Gdx.gl.glDisable(GL20.GL_BLEND);
  }

  private static void segment(
      ShapeRenderer shapes, float x1, float y1, float x2, float y2, float width) {
    if (width > 1.01f) {
      shapes.rectLine(x1, y1, x2, y2, width);
    } else {
      shapes.line(x1, y1, x2, y2);
    }
  }

  private static void ring(ShapeRenderer shapes, DrawList.Disc disc, int segments, float width) {
    float previousX = disc.x() + disc.radius();
    float previousY = disc.y();
    for (int i = 1; i <= segments; i++) {
      double angle = 2.0 * Math.PI * i / segments;
      float x = disc.x() + disc.radius() * (float) Math.cos(angle);
      float y = disc.y() + disc.radius() * (float) Math.sin(angle);
      shapes.rectLine(previousX, previousY, x, y, width);
      previousX = x;
      previousY = y;
    }
  }
}
