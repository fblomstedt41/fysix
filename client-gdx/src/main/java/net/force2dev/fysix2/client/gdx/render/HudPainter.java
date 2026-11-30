package net.force2dev.fysix2.client.gdx.render;

import java.util.List;
import net.force2dev.fysix2.clientcore.api.HudBlock;

/** Places the players' heads-up displays in the corners of a pane (FX_R16.01). */
public final class HudPainter {

  private static final float REFERENCE_HEIGHT = 720f;
  private static final float MARGIN = 14f;

  /** How wide a display is taken to be, for placing those on the right. */
  private static final float BLOCK_WIDTH = 230f;

  private HudPainter() {}

  /**
   * Draws the displays of a pane.
   *
   * @param text the text painter
   * @param width width of the pane in pixels
   * @param height height of the pane in pixels
   * @param blocks the displays
   * @param textScale the player's text size (FX_R16.15)
   */
  public static void paint(
      TextPainter text, int width, int height, List<HudBlock> blocks, double textScale) {
    float scale = (float) (Math.max(1f, height / REFERENCE_HEIGHT) * textScale);
    float margin = MARGIN * scale;
    text.begin(width, height, scale);
    for (HudBlock block : blocks) {
      boolean right = block.corner() % 2 == 1;
      boolean low = block.corner() >= 2;
      float x = right ? width - margin - BLOCK_WIDTH * scale : margin;
      float lineHeight = 18 * scale;
      float top = low ? margin + block.lines().size() * lineHeight : height - margin;
      text.lines(block.lines(), x, top, block.colour(), 0.95f);
    }
    text.end();
  }
}
