package net.force2dev.fysix2.client.gdx;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.imageio.ImageIO;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/**
 * Checks the flight lab images that {@link RenderProbe} wrote: that the ship, its exhaust and the
 * stars really reach the screen through the real drawing code. How the picture looks is for the
 * image reviewer.
 */
@Tag("render")
class FlightLabRenderTest {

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

  private static int red(int argb) {
    return (argb >> 16) & 0xFF;
  }

  private static int green(int argb) {
    return (argb >> 8) & 0xFF;
  }

  private static int blue(int argb) {
    return argb & 0xFF;
  }

  /** The ship's green: strong green, clearly less red and blue. */
  private static boolean isShip(int argb) {
    return green(argb) > 150 && red(argb) < green(argb) - 60 && blue(argb) < green(argb) - 40;
  }

  /** Old exhaust: strong red, little green and blue. */
  private static boolean isEmber(int argb) {
    return red(argb) > 150 && green(argb) < 130 && blue(argb) < 90;
  }

  /** Fresh exhaust: near white with a yellow tint. */
  private static boolean isFlame(int argb) {
    return red(argb) > 200 && green(argb) > 190 && blue(argb) > 90 && blue(argb) < red(argb) - 40;
  }

  private interface Kind {
    boolean test(int argb);
  }

  private static int count(BufferedImage image, Kind kind, int x0, int y0, int x1, int y1) {
    int n = 0;
    for (int y = Math.max(0, y0); y < Math.min(image.getHeight(), y1); y++) {
      for (int x = Math.max(0, x0); x < Math.min(image.getWidth(), x1); x++) {
        n += kind.test(image.getRGB(x, y)) ? 1 : 0;
      }
    }
    return n;
  }

  private static int countAll(BufferedImage image, Kind kind) {
    return count(image, kind, 0, 0, image.getWidth(), image.getHeight());
  }

  @Test
  @Krav("FX_R03.11")
  void theShipIsDrawnAsAnOutlineNearTheMiddleOfTheScreen() {
    BufferedImage lab = rendered("lab.png");
    assertEquals(1280, lab.getWidth());
    assertEquals(720, lab.getHeight());
    // Looking ahead moves the ship at most a quarter of the screen height from the centre.
    int nearCentre = count(lab, FlightLabRenderTest::isShip, 440, 160, 840, 560);
    assertTrue(nearCentre >= 30, "ship-coloured pixels near the centre: " + nearCentre);
    assertEquals(
        nearCentre,
        countAll(lab, FlightLabRenderTest::isShip),
        "nothing else on the screen has the ship's colour");
    // An outline, not a filled shape: a filled triangle 26 by 18 e at this zoom would have
    // about 900 pixels.
    assertTrue(nearCentre < 500, "the ship is an outline: " + nearCentre);
  }

  @Test
  @Krav("FX_R14.07")
  void theExhaustTrailShowsBothFreshAndOldParticles() {
    BufferedImage lab = rendered("lab.png");
    int flame = countAll(lab, FlightLabRenderTest::isFlame);
    int ember = countAll(lab, FlightLabRenderTest::isEmber);
    assertTrue(flame >= 20, "near-white pixels of fresh exhaust: " + flame);
    assertTrue(ember >= 20, "red pixels of older exhaust: " + ember);
  }

  @Test
  @Krav("FX_R14.19")
  void theBackgroundIsDarkWithStars() {
    BufferedImage lab = rendered("lab-wide.png");
    int dark = 0;
    int bright = 0;
    for (int y = 0; y < lab.getHeight(); y++) {
      for (int x = 0; x < lab.getWidth(); x++) {
        int argb = lab.getRGB(x, y);
        int sum = red(argb) + green(argb) + blue(argb);
        dark += sum < 60 ? 1 : 0;
        bright += sum > 300 ? 1 : 0;
      }
    }
    int total = lab.getWidth() * lab.getHeight();
    assertTrue(dark > total * 0.8, "dark pixels: " + dark + " of " + total);
    assertTrue(bright > 100, "bright pixels (stars, lines): " + bright);
  }

  /** Anything clearly lighter than the background. */
  private static boolean isLit(int argb) {
    return red(argb) + green(argb) + blue(argb) > 150;
  }

  /** Bright pixels in a part of the image: text is the only bright thing in the corners. */
  private static int bright(BufferedImage image, int x0, int y0, int x1, int y1) {
    return count(image, argb -> red(argb) + green(argb) + blue(argb) > 380, x0, y0, x1, y1);
  }

  @Test
  @Krav({"FX_R16.11", "FX_R18.16"})
  void measurementsAndTheTuningPanelAreDrawnOnTopOfTheLab() {
    BufferedImage plain = rendered("lab.png");
    BufferedImage screen = rendered("lab-screen.png");
    // The four measurement lines at the top left, the panel's two columns under them, and the
    // key help at the bottom; the image without interface has only a few stars there.
    assertTrue(bright(plain, 0, 0, 340, 90) < 60, "the world alone is nearly dark up there");
    assertTrue(bright(screen, 0, 0, 340, 90) > 600, "measurement lines");
    assertTrue(bright(screen, 10, 120, 200, 500) > 1500, "the names of the tuning values");
    assertTrue(bright(screen, 220, 120, 330, 500) > 800, "the values, in their own column");
    // The key help is drawn at half strength, so it is counted with a lower limit.
    int help = count(screen, FlightLabRenderTest::isLit, 0, 680, 540, 710);
    assertTrue(help > 300, "key help along the bottom: " + help);
    assertTrue(count(plain, FlightLabRenderTest::isLit, 0, 680, 540, 710) < 60, "not there before");
    // The interface is drawn on top, not instead: the ship is still there.
    assertEquals(
        countAll(plain, FlightLabRenderTest::isShip),
        countAll(screen, FlightLabRenderTest::isShip));
  }

  @Test
  @Krav("FX_R07.10")
  void whenTheLabCannotStartTheScreenSaysSoAndShowsNothingElse() {
    BufferedImage failure = rendered("lab-failure.png");
    int message = count(failure, FlightLabRenderTest::isEmber, 0, 0, 500, 100);
    assertTrue(message > 300, "the message, in the warning colour: " + message);
    int elsewhere =
        countAll(failure, FlightLabRenderTest::isLit)
            - count(failure, FlightLabRenderTest::isLit, 0, 0, 500, 100);
    assertEquals(0, elsewhere, "nothing but the message is drawn");
  }

  @Test
  void aScreenTwiceAsDenseShowsTheSamePictureTwiceAsLarge() {
    BufferedImage lab = rendered("lab.png");
    BufferedImage dense = rendered("lab-dense.png");
    assertEquals(2 * lab.getWidth(), dense.getWidth());
    int ship = countAll(lab, FlightLabRenderTest::isShip);
    int shipDense = countAll(dense, FlightLabRenderTest::isShip);
    // Twice the length and twice the line width: four times the pixels, give or take the edges.
    assertTrue(
        shipDense > ship * 2.5 && shipDense < ship * 6.0,
        "ship pixels " + ship + " on the normal screen and " + shipDense + " on the dense one");
  }
}
