package net.force2dev.fysix2.client.gdx.render;

import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.Disposable;
import java.util.List;
import net.force2dev.fysix2.clientcore.api.ColourVision;
import net.force2dev.fysix2.clientcore.api.Palette;

/**
 * Draws lines of text with libGDX's built-in font. Used for the interface, which is drawn after the
 * world and never distorted.
 */
public final class TextPainter implements Disposable {

  private final SpriteBatch batch = new SpriteBatch();
  private final BitmapFont font = new BitmapFont();
  private ColourVision colours = ColourVision.NORMAL;

  /** Creates the painter and loads the font. */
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
   * @param scale size of the text; 1 is the font's own size
   */
  public void begin(int width, int height, float scale) {
    batch.getProjectionMatrix().setToOrtho2D(0, 0, width, height);
    font.getData().setScale(scale);
    batch.enableBlending();
    batch.begin();
  }

  /**
   * Draws lines downward from a point.
   *
   * @param lines the lines, top first
   * @param x left edge of the text
   * @param top y of the top of the first line
   * @param colour the colour
   * @param strength 0 to 1
   * @return y just below the last line, for placing more text under it
   */
  public float lines(List<String> lines, float x, float top, Palette colour, float strength) {
    font.setColor(colours.red(colour), colours.green(colour), colours.blue(colour), strength);
    float y = top;
    for (String line : lines) {
      font.draw(batch, printable(line), x, y);
      y -= font.getLineHeight();
    }
    return y;
  }

  /** The built-in font has no raised two; write the plain digit instead of dropping it. */
  private String printable(String line) {
    // hasGlyph answers true for any character once the font has a stand-in glyph; ask directly.
    return font.getData().getGlyph('²') != null ? line : line.replace('²', '2');
  }

  /** Finishes drawing text. */
  public void end() {
    batch.end();
  }

  @Override
  public void dispose() {
    batch.dispose();
    font.dispose();
  }
}
