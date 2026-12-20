package net.force2dev.fysix2.client.gdx;

import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.g2d.freetype.FreeType;
import java.nio.file.Path;
import java.util.Locale;
import net.force2dev.fysix2.clientcore.api.TextMetrics;

/**
 * Writes the advance tables of {@link TextMetrics} for a font file, as FreeType reads them: each
 * letter's unhinted advance at {@link TextMetrics#SIZE} pixels, rounded, 0 for a letter the font
 * lacks; and, for the headings' font, every digit at the widest digit's advance, so that numbers in
 * the display keep their width (FX_R16.17, docs/adr/0124). Run by the task {@code fontTable}; the
 * tables it writes are pasted into {@link TextMetrics}, and {@code InterfaceFontTest} holds them to
 * the font.
 */
public final class FontTable {

  private FontTable() {}

  /**
   * Writes the tables.
   *
   * @param args the game's files, then the font file under them, then "digits" to give the digits
   *     one width
   */
  public static void main(String[] args) {
    Path font = Path.of(args[0]).resolve(args[1]);
    boolean digits = args.length > 2 && args[2].equals("digits");
    FreeType.Library library = FreeType.initFreeType();
    try {
      FreeType.Face face = library.newFace(new FileHandle(font.toFile()), 0);
      try {
        face.setPixelSizes(0, TextMetrics.SIZE);
        int widestDigit = 0;
        for (char digit = '0'; digit <= '9'; digit++) {
          widestDigit = Math.max(widestDigit, advance(face, digit));
        }
        StringBuilder out = new StringBuilder("ADVANCE (from ").append(args[1]).append("):\n");
        for (int row = 0; row < 14; row++) {
          out.append("    ");
          for (int col = 0; col < 16; col++) {
            char letter = (char) (32 + row * 16 + col);
            int advance = has(face, letter) ? advance(face, letter) : 0;
            if (digits && letter >= '0' && letter <= '9') {
              advance = widestDigit;
            }
            out.append(advance).append(col < 15 || row < 13 ? ", " : "");
          }
          out.append("// ").append(32 + row * 16).append('\n');
        }
        out.append("EXTRA:\n    ");
        String extra = TextMetrics.EXTRA;
        for (int i = 0; i < extra.length(); i++) {
          char letter = extra.charAt(i);
          out.append(has(face, letter) ? advance(face, letter) : 0)
              .append(i < extra.length() - 1 ? ", " : "\n");
        }
        face.loadGlyph(0, FreeType.FT_LOAD_NO_HINTING);
        out.append(
            String.format(
                Locale.ROOT,
                "MISSING: %d%n",
                Math.round(face.getGlyph().getLinearHoriAdvance() / 65536f)));
        System.out.print(out);
      } finally {
        face.dispose();
      }
    } finally {
      library.dispose();
    }
  }

  private static boolean has(FreeType.Face face, char letter) {
    if (letter >= 127 && letter < 160) {
      return false;
    }
    return face.getCharIndex(letter) != 0;
  }

  private static int advance(FreeType.Face face, char letter) {
    face.loadChar(letter, FreeType.FT_LOAD_NO_HINTING);
    return Math.round(face.getGlyph().getLinearHoriAdvance() / 65536f);
  }
}
