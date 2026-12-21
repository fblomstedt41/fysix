package net.force2dev.fysix2.client.gdx.render;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.FloatArray;
import java.util.LinkedHashMap;
import java.util.Map;
import net.force2dev.fysix2.clientcore.api.TextMetrics;

/**
 * One of the interface's two fonts (FX_R16.17, docs/adr/0103, docs/adr/0124), made by FreeType from
 * its file at each size it is drawn at, so that it is sharp at every size, and placed letter by
 * letter by the advances of {@link TextMetrics}, so that what the logic fits is what is drawn.
 */
public final class InterfaceFont implements Disposable {

  /** How many sizes are kept made; the one used longest ago is freed first. */
  private static final int SIZES_KEPT = 8;

  private final TextMetrics.Face face;
  private final FreeTypeFontGenerator generator;

  private final Map<Integer, BitmapFont> sizes =
      new LinkedHashMap<>(16, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<Integer, BitmapFont> eldest) {
          if (size() > SIZES_KEPT) {
            eldest.getValue().dispose();
            return true;
          }
          return false;
        }
      };

  /** Opens the body's font file. */
  public InterfaceFont() {
    this(TextMetrics.Face.BODY);
  }

  /**
   * Opens a face's font file.
   *
   * @param face the face
   */
  public InterfaceFont(TextMetrics.Face face) {
    this.face = face;
    this.generator = new FreeTypeFontGenerator(Gdx.files.internal(TextMetrics.font(face)));
  }

  /**
   * The font made for a size of the interface's text.
   *
   * @param scale the size, 1 for the standard size ({@link TextMetrics#SIZE} pixels)
   * @return the font, made at the nearest whole number of pixels; owned by this object
   */
  public BitmapFont at(float scale) {
    int pixels = Math.max(1, Math.round(TextMetrics.SIZE * scale));
    return sizes.computeIfAbsent(pixels, this::make);
  }

  private BitmapFont make(int pixels) {
    FreeTypeFontGenerator.FreeTypeFontParameter parameter =
        new FreeTypeFontGenerator.FreeTypeFontParameter();
    parameter.size = pixels;
    parameter.characters = TextMetrics.letters(face);
    // The letters are placed by the advances of TextMetrics, not by pairs.
    parameter.kerning = false;
    BitmapFont font = generator.generateFont(parameter);
    font.setUseIntegerPositions(true);
    return font;
  }

  /**
   * Places a line's letters by the advances of {@link TextMetrics} at a size: the first at the
   * line's start, each next its letter's advance times the size further right. The font rounds each
   * letter to a whole pixel when it draws it, so each is sharp.
   *
   * @param layout a layout of one line of text in the font
   * @param scale the size, 1 for the standard size
   */
  public static void place(GlyphLayout layout, float scale) {
    place(layout, scale, TextMetrics.Face.BODY);
  }

  /**
   * Places a line's letters by a face's advances, as {@link #place(GlyphLayout, float)} does by the
   * body's. In the headings' face, where every digit has the widest digit's advance, a narrower
   * digit stands in the middle of its room.
   *
   * @param layout a layout of one line of text in the face's font
   * @param scale the size, 1 for the standard size
   * @param face the face
   */
  public static void place(GlyphLayout layout, float scale, TextMetrics.Face face) {
    for (GlyphLayout.GlyphRun run : layout.runs) {
      Array<BitmapFont.Glyph> glyphs = run.glyphs;
      FloatArray advances = run.xAdvances;
      if (glyphs.size == 0) {
        continue;
      }
      // xAdvances[i] is how far letter i stands right of the one before it.
      float carried = 0f;
      for (int i = 0; i < glyphs.size; i++) {
        BitmapFont.Glyph glyph = glyphs.get(i);
        char letter = (char) glyph.id;
        float extra = 0f;
        if (face == TextMetrics.Face.HEADING && letter >= '0' && letter <= '9') {
          float room = TextMetrics.advance(face, letter) * scale;
          extra = Math.max(0f, room - glyph.xadvance) / 2f;
        }
        float before = i == 0 ? 0f : TextMetrics.advance(face, (char) glyphs.get(i - 1).id) * scale;
        advances.set(i, before - carried + extra);
        carried = extra;
      }
    }
  }

  /**
   * The font at the standard size with each letter's advance set to that of {@link TextMetrics},
   * for widgets that lay text out by the font's own numbers: the editor's panel.
   *
   * @return the font; the caller disposes it
   */
  public static BitmapFont standard() {
    return standard(1f);
  }

  /**
   * The font at a size of the interface's text with each letter's advance set to that of {@link
   * TextMetrics} at the size, for widgets that lay text out by the font's own numbers: the editor's
   * panel at the player's text size (FX_R16.15).
   *
   * @param scale the size, 1 for the standard size
   * @return the font; the caller disposes it
   */
  public static BitmapFont standard(float scale) {
    FreeTypeFontGenerator generator =
        new FreeTypeFontGenerator(Gdx.files.internal(TextMetrics.FONT));
    // The editor's panel keeps the body's font.
    try {
      FreeTypeFontGenerator.FreeTypeFontParameter parameter =
          new FreeTypeFontGenerator.FreeTypeFontParameter();
      parameter.size = Math.max(1, Math.round(TextMetrics.SIZE * scale));
      parameter.characters = TextMetrics.LETTERS;
      parameter.kerning = false;
      BitmapFont font = generator.generateFont(parameter);
      for (BitmapFont.Glyph[] page : font.getData().glyphs) {
        if (page == null) {
          continue;
        }
        for (BitmapFont.Glyph glyph : page) {
          if (glyph != null) {
            glyph.xadvance = Math.round(TextMetrics.advance((char) glyph.id) * scale);
          }
        }
      }
      font.getData().spaceXadvance = Math.round(TextMetrics.advance(' ') * scale);
      font.getData().setLineHeight(TextMetrics.LINE_HEIGHT * scale);
      return font;
    } finally {
      generator.dispose();
    }
  }

  @Override
  public void dispose() {
    for (BitmapFont font : sizes.values()) {
      font.dispose();
    }
    sizes.clear();
    generator.dispose();
  }
}
