package net.force2dev.fysix2.client.gdx.render;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;

/**
 * The fixed test scene of wave W0: a grid and a ship-like triangle in line graphics. It exists to
 * prove the pipeline end to end and is replaced by the real world drawing in wave W1.
 */
public final class ProbeScene implements WorldStage.Painter {

  private static final Color GRID = new Color(0.10f, 0.22f, 0.36f, 1f);
  private static final Color HULL = new Color(0.35f, 1f, 0.55f, 1f);
  private static final Color FILL = new Color(0.05f, 0.25f, 0.12f, 1f);

  /** Creates the scene. It has no state. */
  public ProbeScene() {}

  @Override
  public void paint(ShapeRenderer shapes, FrameContext context) {
    float w = context.width();
    float h = context.height();
    float step = h / 9f;

    shapes.begin(ShapeRenderer.ShapeType.Line);
    shapes.setColor(GRID);
    for (float x = step / 2f; x < w; x += step) {
      shapes.line(x, 0, x, h);
    }
    for (float y = step / 2f; y < h; y += step) {
      shapes.line(0, y, w, y);
    }
    shapes.end();

    float cx = w / 2f;
    float cy = h / 2f;
    float size = h / 4f;
    float noseX = cx + size;
    float tailX = cx - size * 0.6f;
    float wing = size * 0.6f;

    shapes.begin(ShapeRenderer.ShapeType.Filled);
    shapes.setColor(FILL);
    shapes.triangle(tailX, cy - wing, tailX, cy + wing, noseX, cy);
    shapes.end();

    shapes.begin(ShapeRenderer.ShapeType.Line);
    shapes.setColor(HULL);
    shapes.triangle(tailX, cy - wing, tailX, cy + wing, noseX, cy);
    shapes.end();
  }
}
