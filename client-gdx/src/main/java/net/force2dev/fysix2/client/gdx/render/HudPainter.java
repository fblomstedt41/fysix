package net.force2dev.fysix2.client.gdx.render;

import java.util.List;
import net.force2dev.fysix2.clientcore.api.HudBlock;
import net.force2dev.fysix2.clientcore.api.ScreenLayout;

/**
 * Places the players' heads-up displays in the corners of a pane (FX_R16.01), where {@link
 * ScreenLayout.Hud} says they stand.
 */
public final class HudPainter {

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
    ScreenLayout.Hud layout = new ScreenLayout.Hud(width, height, textScale);
    text.begin(width, height, layout.scale());
    for (HudBlock block : blocks) {
      float x = layout.left(block.corner());
      float top = layout.top(block.corner(), block.lines().size());
      for (int i = 0; i < block.lines().size(); i++) {
        top = text.lines(List.of(block.lines().get(i)), x, top, block.lineColour(i), 0.95f);
      }
    }
    text.end();
  }
}
