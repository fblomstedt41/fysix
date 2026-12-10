package net.force2dev.fysix2.client.gdx.render;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import net.force2dev.fysix2.clientcore.api.ColourVision;
import net.force2dev.fysix2.clientcore.api.DrawList;
import net.force2dev.fysix2.clientcore.api.FrameContext;
import net.force2dev.fysix2.clientcore.api.Palette;

/**
 * Draws a {@link DrawList} with libGDX, shape by shape in list order. It decides nothing: what is
 * drawn, where and in which order is all in the list.
 *
 * <p>Lines and the edges of filled circles are drawn smooth (docs/adr/0100): each line is a strip
 * of full strength as wide as the list's lines less one pixel, with an edge one pixel wide on
 * either side that fades from the line's strength to nothing, so that a slanted line has no steps.
 */
public final class DrawListPainter implements WorldStage.Painter {

  /** How wide the fading edge of a line or a filled circle is, in pixels. */
  private static final float EDGE = 1f;

  private final Color solid = new Color();
  private final Color clear = new Color();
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
    // Colours blend by their strength; the target's own alpha adds up, so that a clear layer of
    // the interface keeps how much it covers (docs/adr/0103). An opaque target stays opaque.
    Gdx.gl.glBlendFuncSeparate(
        GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA, GL20.GL_ONE, GL20.GL_ONE_MINUS_SRC_ALPHA);
    shapes.setAutoShapeType(true);
    // Everything is drawn as filled triangles: the line width of the graphics driver cannot be
    // relied on above one pixel, and its lines have no smooth edge.
    shapes.begin(ShapeRenderer.ShapeType.Filled);
    float width = list.lineWidth();
    // The colours for the player's colour vision (FX_R16.10).
    ColourVision colours = context.colours();
    for (DrawList.Shape shape : list.shapes()) {
      Palette colour = shape.colour();
      float red = colours.red(colour);
      float green = colours.green(colour);
      float blue = colours.blue(colour);
      solid.set(red, green, blue, shape.strength());
      clear.set(red, green, blue, 0f);
      shapes.setColor(solid);
      switch (shape) {
        case DrawList.Polyline line -> {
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
            shapes.circle(disc.x(), disc.y(), disc.radius(), segments);
            ring(shapes, disc.x(), disc.y(), disc.radius(), segments, 0f);
          } else {
            ring(shapes, disc.x(), disc.y(), disc.radius(), segments, width);
          }
        }
        case DrawList.Dot dot -> {
          float half = dot.size() / 2f;
          shapes.rect(dot.x() - half, dot.y() - half, dot.size(), dot.size());
        }
        case DrawList.Panel panel ->
            shapes.rect(panel.x(), panel.y(), panel.width(), panel.height());
      }
    }
    shapes.end();
    Gdx.gl.glDisable(GL20.GL_BLEND);
  }

  /**
   * A line from one point to another: a strip of full strength as wide as the line less its edges,
   * and on either side an edge that fades to nothing.
   */
  private void segment(ShapeRenderer shapes, float x1, float y1, float x2, float y2, float width) {
    float dx = x2 - x1;
    float dy = y2 - y1;
    float length = (float) Math.sqrt(dx * dx + dy * dy);
    if (length < 1e-4f) {
      return;
    }
    // The unit normal of the line.
    float nx = -dy / length;
    float ny = dx / length;
    float core = Math.max(0f, (width - EDGE) / 2f);
    float outer = core + EDGE;
    if (core > 0f) {
      quad(shapes, x1, y1, x2, y2, nx * core, ny * core, -nx * core, -ny * core, solid, solid);
    }
    quad(shapes, x1, y1, x2, y2, nx * core, ny * core, nx * outer, ny * outer, solid, clear);
    quad(shapes, x1, y1, x2, y2, -nx * core, -ny * core, -nx * outer, -ny * outer, solid, clear);
  }

  /** The band between two offsets from a line, the inner in one colour and the outer in another. */
  private static void quad(
      ShapeRenderer shapes,
      float x1,
      float y1,
      float x2,
      float y2,
      float innerX,
      float innerY,
      float outerX,
      float outerY,
      Color inner,
      Color outer) {
    shapes.triangle(
        x1 + innerX,
        y1 + innerY,
        x2 + innerX,
        y2 + innerY,
        x2 + outerX,
        y2 + outerY,
        inner,
        inner,
        outer);
    shapes.triangle(
        x1 + innerX,
        y1 + innerY,
        x2 + outerX,
        y2 + outerY,
        x1 + outerX,
        y1 + outerY,
        inner,
        outer,
        outer);
  }

  /**
   * A circle's outline as wide as a line, or, with no width, only the fading edge just outside a
   * filled circle.
   */
  private void ring(
      ShapeRenderer shapes, float cx, float cy, float radius, int segments, float width) {
    float core = Math.max(0f, (width - EDGE) / 2f);
    float inside = width > 0f ? radius - core : radius;
    float outside = width > 0f ? radius + core : radius;
    float previousCos = 1f;
    float previousSin = 0f;
    for (int i = 1; i <= segments; i++) {
      double angle = 2.0 * Math.PI * i / segments;
      float cos = (float) Math.cos(angle);
      float sin = (float) Math.sin(angle);
      if (outside > inside) {
        band(shapes, cx, cy, previousCos, previousSin, cos, sin, inside, outside, solid, solid);
      }
      band(
          shapes,
          cx,
          cy,
          previousCos,
          previousSin,
          cos,
          sin,
          outside,
          outside + EDGE,
          solid,
          clear);
      if (width > 0f) {
        band(
            shapes,
            cx,
            cy,
            previousCos,
            previousSin,
            cos,
            sin,
            inside,
            Math.max(0f, inside - EDGE),
            solid,
            clear);
      }
      previousCos = cos;
      previousSin = sin;
    }
  }

  /** The band between two radii over one step of a circle. */
  private static void band(
      ShapeRenderer shapes,
      float cx,
      float cy,
      float cos0,
      float sin0,
      float cos1,
      float sin1,
      float from,
      float to,
      Color inner,
      Color outer) {
    shapes.triangle(
        cx + cos0 * from,
        cy + sin0 * from,
        cx + cos1 * from,
        cy + sin1 * from,
        cx + cos1 * to,
        cy + sin1 * to,
        inner,
        inner,
        outer);
    shapes.triangle(
        cx + cos0 * from,
        cy + sin0 * from,
        cx + cos1 * to,
        cy + sin1 * to,
        cx + cos0 * to,
        cy + sin0 * to,
        inner,
        outer,
        outer);
  }
}
