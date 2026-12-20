package net.force2dev.fysix2.clientcore.api;

import java.util.List;

/**
 * A part of the interface as it is to be drawn, composed by the client logic (docs/adr/0125): its
 * shapes, the panels, bars, rules and arrows, and over them its texts, each placed, sized and given
 * its face. The painters draw it as it is: the shapes in order, then the texts.
 *
 * @param shapes the shapes, each list with its own line width, drawn first in order
 * @param texts the texts, drawn over the shapes
 */
public record InterfaceDrawing(List<DrawList> shapes, List<InterfaceDrawing.Text> texts) {

  /** Copies the lists. */
  public InterfaceDrawing {
    shapes = List.copyOf(shapes);
    texts = List.copyOf(texts);
  }

  /**
   * One line of text, placed.
   *
   * @param text the text
   * @param left x of its left edge, in pixels from the target's left
   * @param top y of the top of its capitals, in pixels from the target's bottom
   * @param scale its size: 1 is {@link TextMetrics#SIZE} pixels
   * @param face the face it is drawn in
   * @param colour its colour
   * @param strength 0 to 1
   */
  public record Text(
      String text,
      float left,
      float top,
      float scale,
      TextMetrics.Face face,
      Palette colour,
      float strength) {

    /**
     * How wide the text is drawn, as {@link TextMetrics} places its letters.
     *
     * @return the width in pixels
     */
    public float width() {
      return TextMetrics.width(face, text) * scale;
    }

    /**
     * The x of the text's right edge.
     *
     * @return the edge in pixels
     */
    public float right() {
      return left + width();
    }

    /**
     * The y of the bottom of the text's line: its top less a line's height, under which no letter
     * reaches.
     *
     * @return the bottom in pixels
     */
    public float bottom() {
      return top - TextMetrics.LINE_HEIGHT * scale;
    }
  }
}
