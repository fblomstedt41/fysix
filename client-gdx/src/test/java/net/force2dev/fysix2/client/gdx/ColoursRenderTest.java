package net.force2dev.fysix2.client.gdx;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.imageio.ImageIO;
import net.force2dev.fysix2.clientcore.api.ColourVision;
import net.force2dev.fysix2.clientcore.api.Palette;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/**
 * The painter draws in the colours the frame carries for the player's colour vision (FX_R16.10,
 * docs/adr/0100), checked on the swatches {@link RenderProbe} drew with no reference image: the
 * middle of each disc is the colour the choice gives its role.
 */
@Tag("render")
class ColoursRenderTest {

  private static BufferedImage rendered(String name) {
    String dir = System.getProperty("fysix.renderDir");
    assertTrue(dir != null, "system property fysix.renderDir is not set; run ./gradlew renderTest");
    Path file = Path.of(dir).resolve(name);
    assertTrue(Files.exists(file), "the render probe did not write " + file);
    try {
      return ImageIO.read(file.toFile());
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }

  @Test
  @Krav("FX_R16.10")
  void eachColourVisionsSwatchesAreDrawnInItsOwnColours() {
    for (ColourVision vision : ColourVision.values()) {
      BufferedImage image = rendered("colours-" + vision.id() + ".png");
      for (int i = 0; i < RenderProbe.SWATCHES.size(); i++) {
        Palette role = RenderProbe.SWATCHES.get(i);
        int x = Math.round(RenderProbe.swatchX(i));
        int y = image.getHeight() / 2;
        int drawn = image.getRGB(x, y) & 0xFFFFFF;
        int wanted = vision.rgb(role);
        for (int shift = 0; shift <= 16; shift += 8) {
          assertEquals(
              (wanted >> shift) & 0xFF,
              (drawn >> shift) & 0xFF,
              2,
              vision + " " + role + ": " + Integer.toHexString(drawn));
        }
      }
    }
    // The choices differ where they should: the red-green indigo is not style B's.
    assertTrue(ColourVision.RED_GREEN.rgb(Palette.INDIGO) != Palette.INDIGO.rgb());
  }
}
