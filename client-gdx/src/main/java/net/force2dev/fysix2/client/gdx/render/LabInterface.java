package net.force2dev.fysix2.client.gdx.render;

import net.force2dev.fysix2.clientcore.api.InterfaceDrawing;

/**
 * Draws the flight lab's text on the screen. Where each line stands and how large it is drawn,
 * measurements in the upper left corner, the tuning panel under them and key help at the bottom,
 * are the lab's ({@code LabSession.drawing}).
 */
public final class LabInterface {

  private LabInterface() {}

  /**
   * Draws the lab's text as the lab places it, at the player's text size (FX_R16.15).
   *
   * @param text the text painter
   * @param width width of the target in pixels
   * @param height height of the target in pixels
   * @param drawing the lab's texts, placed in the target's pixels
   */
  public static void paint(TextPainter text, int width, int height, InterfaceDrawing drawing) {
    text.begin(width, height, 1f);
    drawing.texts().forEach(text::text);
    text.end();
  }
}
