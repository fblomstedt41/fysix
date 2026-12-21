package net.force2dev.fysix2.client.gdx;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.g2d.freetype.FreeType;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.function.Consumer;
import java.util.stream.Stream;
import net.force2dev.fysix2.clientcore.api.TextMetrics;
import net.force2dev.fysix2.clientcore.api.TextMetrics.Face;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

/**
 * The numbers the client logic fits its lists by are the fonts' own (docs/adr/0070, addendum
 * 2026-12-03; docs/adr/0103; docs/adr/0124): {@link TextMetrics} against the two font files the
 * painters draw the interface with, read by FreeType, the library that draws them. Read without a
 * window: the fonts' numbers, not their pictures.
 */
class InterfaceFontTest {

  private static Path assets() {
    return Path.of(System.getProperty("fysix.assets"));
  }

  /** Opens a face's font at the standard size, without hinting: its own shapes and advances. */
  private static void withFont(Face face, Consumer<FreeType.Face> use) {
    FreeType.Library library = FreeType.initFreeType();
    try {
      FreeType.Face font =
          library.newFace(new FileHandle(assets().resolve(TextMetrics.font(face)).toFile()), 0);
      try {
        assertTrue(font.setPixelSizes(0, TextMetrics.SIZE));
        use.accept(font);
      } finally {
        font.dispose();
      }
    } finally {
      library.dispose();
    }
  }

  private static FreeType.GlyphSlot load(FreeType.Face font, char letter) {
    assertTrue(font.loadChar(letter, FreeType.FT_LOAD_NO_HINTING), "load " + letter);
    return font.getGlyph();
  }

  private static int ownAdvance(FreeType.Face font, char letter) {
    // The linear advance is in 1/65536 pixels, unhinted: the font's own spacing.
    return Math.round(load(font, letter).getLinearHoriAdvance() / 65536f);
  }

  @Krav("FX_R16.17")
  @Test
  void bothFontsAndTheirLicencesShipWithTheGame() throws Exception {
    for (Face face : Face.values()) {
      assertTrue(
          Files.isRegularFile(assets().resolve(TextMetrics.font(face))), TextMetrics.font(face));
    }
    String body = Files.readString(assets().resolve("fonts/TitilliumWeb-OFL.txt"));
    assertTrue(body.contains("SIL OPEN FONT LICENSE Version 1.1"), "the licence's own text");
    assertTrue(
        body.contains("Accademia di Belle Arti di Urbino"), "the licence names the font's makers");
    String heading = Files.readString(assets().resolve("fonts/Audiowide-OFL.txt"));
    assertTrue(heading.contains("SIL OPEN FONT LICENSE Version 1.1"), "the licence's own text");
    assertTrue(heading.contains("Astigmatic"), "the licence names the font's maker");
  }

  @Krav("FX_R16.17")
  @ParameterizedTest
  @EnumSource(Face.class)
  void everyLetterTheLogicCountsWithIsTheFontsOwnAdvanceAtTheStandardSize(Face face) {
    withFont(
        face,
        font -> {
          int widestDigit = 0;
          for (char digit = '0'; digit <= '9'; digit++) {
            widestDigit = Math.max(widestDigit, ownAdvance(font, digit));
          }
          int letters = 0;
          for (char letter : TextMetrics.letters(face).toCharArray()) {
            if (letter == 0) {
              continue;
            }
            assertNotEquals(0, font.getCharIndex(letter), "the font has " + letter);
            boolean digit = letter >= '0' && letter <= '9';
            // The headings' digits all take the widest digit's room (docs/adr/0124).
            int expected = face == Face.HEADING && digit ? widestDigit : ownAdvance(font, letter);
            assertEquals(
                expected,
                TextMetrics.width(face, String.valueOf(letter)),
                face + " '" + letter + "' " + (int) letter);
            letters++;
          }
          assertTrue(letters > 190, "the letters were read: " + letters);
          // A letter the font lacks counts as the mark the font draws in its place.
          assertEquals(0, font.getCharIndex('★'));
          assertTrue(font.loadGlyph(0, FreeType.FT_LOAD_NO_HINTING));
          float missing = font.getGlyph().getLinearHoriAdvance() / 65536f;
          assertEquals(Math.round(missing), TextMetrics.width(face, "★"));
        });
  }

  @Krav("FX_R16.17")
  @ParameterizedTest
  @EnumSource(Face.class)
  void bothFontsHaveTheSwedishLettersTheRaisedTwoAndDigitsOfOneWidth(Face face) {
    withFont(
        face,
        font -> {
          for (char letter : "åäöÅÄÖ²×−–…".toCharArray()) {
            assertNotEquals(0, font.getCharIndex(letter), face + " has " + letter);
            assertTrue(
                TextMetrics.letters(face).indexOf(letter) >= 0, "the painters make " + letter);
          }
          for (char digit = '1'; digit <= '9'; digit++) {
            assertEquals(
                TextMetrics.width(face, "0"),
                TextMetrics.width(face, String.valueOf(digit)),
                face + ": the width of " + digit);
          }
          if (face == Face.BODY) {
            // The body's font has digits of one width of its own.
            int zero = load(font, '0').getLinearHoriAdvance();
            for (char digit = '1'; digit <= '9'; digit++) {
              assertEquals(zero, load(font, digit).getLinearHoriAdvance(), "the width of " + digit);
            }
          }
        });
  }

  @ParameterizedTest
  @EnumSource(Face.class)
  void everyLetterStandsWithinItsLineAtTheStandardSize(Face face) {
    withFont(
        face,
        font -> {
          float capital = load(font, 'H').getMetrics().getHoriBearingY() / 64f;
          for (char letter : TextMetrics.letters(face).toCharArray()) {
            if (letter == 0 || letter == ' ') {
              continue;
            }
            FreeType.GlyphMetrics metrics = load(font, letter).getMetrics();
            float top = metrics.getHoriBearingY() / 64f;
            float bottom = top - metrics.getHeight() / 64f;
            // The top of a line is the top of its capitals; the line below starts a line height
            // down, so a letter may reach down to its top and up by the rise.
            assertTrue(
                top <= capital + TextMetrics.rise(face),
                face + ": the top of " + letter + ": " + top);
            assertTrue(
                capital - bottom <= TextMetrics.LINE_HEIGHT,
                face + ": the foot of " + letter + ": " + (capital - bottom));
          }
        });
  }

  @Krav("FX_R16.17")
  @Test
  void everyLetterOfTheGamesTextsIsInBothFonts() throws IOException {
    List<Path> files;
    try (Stream<Path> texts = Files.walk(assets().resolve("text"))) {
      files = texts.filter(path -> path.toString().endsWith(".json")).sorted().toList();
    }
    assertTrue(files.size() >= 3, "the texts were found: " + files);
    for (Path file : files) {
      String text = Files.readString(file);
      for (int i = 0; i < text.length(); i++) {
        char letter = text.charAt(i);
        if (letter < ' ') {
          continue;
        }
        for (Face face : Face.values()) {
          assertTrue(
              TextMetrics.letters(face).indexOf(letter) >= 0,
              face + " lacks '" + letter + "' (" + (int) letter + ") of " + file.getFileName());
        }
      }
    }
  }

  @Test
  void aTextsWidthIsTheSumOfItsLetters() {
    for (Face face : Face.values()) {
      assertEquals(
          TextMetrics.width(face, "Öppnas av")
              + TextMetrics.width(face, " ")
              + TextMetrics.width(face, "1: Övningen"),
          TextMetrics.width(face, "Öppnas av 1: Övningen"));
    }
    assertEquals(TextMetrics.width(Face.BODY, "Spela"), TextMetrics.width("Spela"));
  }
}
