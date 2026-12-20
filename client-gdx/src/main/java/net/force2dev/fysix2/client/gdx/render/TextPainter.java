package net.force2dev.fysix2.client.gdx.render;

import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.Disposable;
import java.util.List;
import net.force2dev.fysix2.clientcore.api.ColourVision;
import net.force2dev.fysix2.clientcore.api.InterfaceDrawing;
import net.force2dev.fysix2.clientcore.api.Palette;
import net.force2dev.fysix2.clientcore.api.TextMetrics;

/**
 * Draws lines of text in the interface's two fonts (FX_R16.17, docs/adr/0103, docs/adr/0124), made
 * sharp at the size they are drawn at, each letter where {@link TextMetrics} places it.
 */
public final class TextPainter implements Disposable {

  private final SpriteBatch batch = new SpriteBatch();
  private final InterfaceFont fonts = new InterfaceFont(TextMetrics.Face.BODY);
  private final InterfaceFont headings = new InterfaceFont(TextMetrics.Face.HEADING);
  private final GlyphLayout layout = new GlyphLayout();
  private float scale = 1f;
  private ColourVision colours = ColourVision.NORMAL;

  /** Creates the painter and opens the font. */
  public TextPainter() {}

  /**
   * Sets the colours the text is drawn in, for the player's colour vision (FX_R16.10).
   *
   * @param colours the colours
   */
  public void colours(ColourVision colours) {
    this.colours = colours;
  }

  /**
   * Starts drawing text on a target of the given size.
   *
   * @param width width of the target in pixels
   * @param height height of the target in pixels
   * @param scale size of the text; 1 is the standard size, {@link TextMetrics#SIZE} pixels
   */
  public void begin(int width, int height, float scale) {
    this.scale = scale;
    batch.getProjectionMatrix().setToOrtho2D(0, 0, width, height);
    batch.enableBlending();
    // Colours blend by their strength; the target's own alpha adds up, so that a clear layer of
    // the interface keeps how much the text covers (docs/adr/0103).
    batch.setBlendFunctionSeparate(
        GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA, GL20.GL_ONE, GL20.GL_ONE_MINUS_SRC_ALPHA);
    batch.begin();
  }

  /**
   * Draws lines downward from a point.
   *
   * @param lines the lines, top first
   * @param x left edge of the text
   * @param top y of the top of the first line: the top of its capitals
   * @param colour the colour
   * @param strength 0 to 1
   * @return y just below the last line, for placing more text under it
   */
  public float lines(List<String> lines, float x, float top, Palette colour, float strength) {
    return lines(lines, x, top, colour, strength, TextMetrics.Face.BODY);
  }

  /**
   * Draws lines downward from a point in a face.
   *
   * @param lines the lines, top first
   * @param x left edge of the text
   * @param top y of the top of the first line: the top of its capitals
   * @param colour the colour
   * @param strength 0 to 1
   * @param face the face
   * @return y just below the last line, for placing more text under it
   */
  public float lines(
      List<String> lines,
      float x,
      float top,
      Palette colour,
      float strength,
      TextMetrics.Face face) {
    BitmapFont font = face == TextMetrics.Face.HEADING ? headings.at(scale) : fonts.at(scale);
    font.setColor(colours.red(colour), colours.green(colour), colours.blue(colour), strength);
    float y = top;
    for (String line : lines) {
      layout.setText(font, line);
      InterfaceFont.place(layout, scale, face);
      font.draw(batch, layout, x, y);
      y -= TextMetrics.LINE_HEIGHT * scale;
    }
    return y;
  }

  /**
   * Draws a placed text at its own size, between {@link #begin} and {@link #end}. The size stays
   * the painter's until the next text or {@link #begin}.
   *
   * @param text the text, its place, size, face, colour and strength
   */
  public void text(InterfaceDrawing.Text text) {
    scale = text.scale();
    lines(
        List.of(text.text()), text.left(), text.top(), text.colour(), text.strength(), text.face());
  }

  /** Finishes drawing text. */
  public void end() {
    batch.end();
  }

  @Override
  public void dispose() {
    batch.dispose();
    fonts.dispose();
    headings.dispose();
  }
}
