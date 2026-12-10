package net.force2dev.fysix2.client.gdx;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.g2d.freetype.FreeType;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.function.Consumer;
import net.force2dev.fysix2.clientcore.api.TextMetrics;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * The numbers the client logic fits its lists by are the font's own (docs/adr/0070, addendum
 * 2026-12-03; docs/adr/0103): {@link TextMetrics} against the font file the painters draw the
 * interface with, read by FreeType, the library that draws it. Read without a window: the font's
 * numbers, not its picture.
 */
class InterfaceFontTest {

  /** How far above the top of a line a letter's shape may rise: the rings and dots of Å and Ö. */
  private static final float RISE = 4f;

  private static Path assets() {
    return Path.of(System.getProperty("fysix.assets"));
  }

  /** Opens the font at the standard size, without hinting: its own shapes and advances. */
  private static void withFont(Consumer<FreeType.Face> use) {
    FreeType.Library library = FreeType.initFreeType();
    try {
      FreeType.Face face =
          library.newFace(new FileHandle(assets().resolve(TextMetrics.FONT).toFile()), 0);
      try {
        assertTrue(face.setPixelSizes(0, TextMetrics.SIZE));
        use.accept(face);
      } finally {
        face.dispose();
      }
    } finally {
      library.dispose();
    }
  }

  private static FreeType.GlyphSlot load(FreeType.Face face, char letter) {
    assertTrue(face.loadChar(letter, FreeType.FT_LOAD_NO_HINTING), "load " + letter);
    return face.getGlyph();
  }

  @Krav("FX_R16.17")
  @Test
  void theFontAndItsLicenceShipWithTheGame() throws Exception {
    assertTrue(Files.isRegularFile(assets().resolve(TextMetrics.FONT)), TextMetrics.FONT);
    String licence = Files.readString(assets().resolve("fonts/TitilliumWeb-OFL.txt"));
    assertTrue(licence.contains("SIL OPEN FONT LICENSE Version 1.1"), "the licence's own text");
    assertTrue(
        licence.contains("Accademia di Belle Arti di Urbino"),
        "the licence names the font's makers");
  }

  @Krav("FX_R16.17")
  @Test
  void everyLetterTheLogicCountsWithIsTheFontsOwnAdvanceAtTheStandardSize() {
    withFont(
        face -> {
          int letters = 0;
          for (char letter : TextMetrics.LETTERS.toCharArray()) {
            if (letter == 0) {
              continue;
            }
            assertNotEquals(0, face.getCharIndex(letter), "the font has " + letter);
            // The linear advance is in 1/65536 pixels, unhinted: the font's own spacing.
            float advance = load(face, letter).getLinearHoriAdvance() / 65536f;
            assertEquals(
                Math.round(advance),
                TextMetrics.width(String.valueOf(letter)),
                "'" + letter + "' " + (int) letter);
            letters++;
          }
          assertTrue(letters > 190, "the letters were read: " + letters);
          // A letter the font lacks counts as the mark the font draws in its place.
          assertEquals(0, face.getCharIndex('★'));
          float missing = loadMissing(face);
          assertEquals(Math.round(missing), TextMetrics.width("★"));
        });
  }

  private static float loadMissing(FreeType.Face face) {
    assertTrue(face.loadGlyph(0, FreeType.FT_LOAD_NO_HINTING));
    return face.getGlyph().getLinearHoriAdvance() / 65536f;
  }

  @Krav("FX_R16.17")
  @Test
  void theFontHasTheSwedishLettersTheRaisedTwoAndDigitsOfOneWidth() {
    withFont(
        face -> {
          for (char letter : "åäöÅÄÖ²×−–…".toCharArray()) {
            assertNotEquals(0, face.getCharIndex(letter), "the font has " + letter);
            assertTrue(TextMetrics.LETTERS.indexOf(letter) >= 0, "the painters make " + letter);
          }
          int zero = load(face, '0').getLinearHoriAdvance();
          for (char digit = '1'; digit <= '9'; digit++) {
            assertEquals(zero, load(face, digit).getLinearHoriAdvance(), "the width of " + digit);
            assertEquals(TextMetrics.width("0"), TextMetrics.width(String.valueOf(digit)));
          }
        });
  }

  @Test
  void everyLetterStandsWithinItsLineAtTheStandardSize() {
    withFont(
        face -> {
          float capital = load(face, 'H').getMetrics().getHoriBearingY() / 64f;
          for (char letter : TextMetrics.LETTERS.toCharArray()) {
            if (letter == 0 || letter == ' ') {
              continue;
            }
            FreeType.GlyphMetrics metrics = load(face, letter).getMetrics();
            float top = metrics.getHoriBearingY() / 64f;
            float bottom = top - metrics.getHeight() / 64f;
            // The top of a line is the top of its capitals; the line below starts a line height
            // down, so a letter may reach down to its top and up by the rise.
            assertTrue(top <= capital + RISE, "the top of " + letter + ": " + top);
            assertTrue(
                capital - bottom <= TextMetrics.LINE_HEIGHT,
                "the foot of " + letter + ": " + (capital - bottom));
          }
        });
  }

  @Test
  void aTextsWidthIsTheSumOfItsLetters() {
    assertEquals(
        TextMetrics.width("Öppnas av") + TextMetrics.width(" ") + TextMetrics.width("1: Övningen"),
        TextMetrics.width("Öppnas av 1: Övningen"));
  }
}
