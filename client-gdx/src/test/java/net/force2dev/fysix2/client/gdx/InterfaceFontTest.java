package net.force2dev.fysix2.client.gdx;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import java.io.InputStream;
import net.force2dev.fysix2.clientcore.api.TextMetrics;
import org.junit.jupiter.api.Test;

/**
 * The numbers the client logic fits its lists by are the font's own (docs/adr/0070, addendum
 * 2026-12-03): {@link TextMetrics} against the file of libGDX's built-in font, which the painters
 * draw the interface with. Read without a window: the font's numbers, not its picture.
 */
class InterfaceFontTest {

  /** The font file {@code new BitmapFont()} loads, as libGDX names it. */
  private static final String FONT = "com/badlogic/gdx/utils/lsans-15.fnt";

  private static BitmapFont.BitmapFontData font() {
    return new BitmapFont.BitmapFontData(
        new FileHandle(FONT) {
          @Override
          public InputStream read() {
            InputStream in = BitmapFont.class.getResourceAsStream("/" + FONT);
            assertNotNull(in, "libGDX has the font " + FONT);
            return in;
          }
        },
        false);
  }

  @Test
  void theLineHeightAndEveryLettersWidthTheLogicCountsWithAreTheFontsOwn() {
    BitmapFont.BitmapFontData font = font();
    assertEquals(font.lineHeight, TextMetrics.LINE_HEIGHT);
    int letters = 0;
    for (BitmapFont.Glyph[] page : font.glyphs) {
      if (page == null) {
        continue;
      }
      for (BitmapFont.Glyph glyph : page) {
        if (glyph == null || glyph.id <= 0) {
          continue;
        }
        letters++;
        String letter = String.valueOf((char) glyph.id);
        assertEquals(glyph.xadvance, TextMetrics.width(letter), "'" + letter + "' " + glyph.id);
        // What makes a counted width the wide side of the drawn one, to within four pixels: no
        // pair of letters is drawn further apart than their advances, and no letter's shape
        // passes its advance by more than four pixels (an I with an accent does by four).
        assertTrue(glyph.xoffset + glyph.width - glyph.xadvance <= 4, "the shape of " + letter);
        if (glyph.kerning != null) {
          for (byte[] pairs : glyph.kerning) {
            if (pairs != null) {
              for (byte amount : pairs) {
                assertTrue(amount <= 0, "a pair after '" + letter + "' is drawn wider apart");
              }
            }
          }
        }
      }
    }
    assertTrue(letters > 150, "the font's letters were read: " + letters);
  }

  @Test
  void aLetterTheFontLacksCountsAsTheMarkDrawnInItsPlaceAndTheRaisedTwoAsTheDigit() {
    BitmapFont.BitmapFontData font = font();
    assertNotNull(font.missingGlyph, "the font has a mark for a letter it lacks");
    for (char letter = 32; letter < 1024; letter++) {
      if (font.getGlyph(letter) == null && letter != '²') {
        assertEquals(
            font.missingGlyph.xadvance, TextMetrics.width(String.valueOf(letter)), "" + letter);
      }
    }
    assertEquals(font.missingGlyph.xadvance, TextMetrics.width("★"));
    // The painters write the raised two, which the font lacks, as the plain digit.
    assertEquals(font.getGlyph('2').xadvance, TextMetrics.width("²"));
    assertEquals(
        TextMetrics.width("Öppnas av") + TextMetrics.width(" ") + TextMetrics.width("1: Övningen"),
        TextMetrics.width("Öppnas av 1: Övningen"),
        "a text's width is the sum of its letters'");
  }
}
