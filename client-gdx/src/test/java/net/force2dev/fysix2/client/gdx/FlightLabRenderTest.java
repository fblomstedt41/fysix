package net.force2dev.fysix2.client.gdx;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.imageio.ImageIO;
import net.force2dev.fysix2.clientcore.api.Palette;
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

  /**
   * Player 1's mint, told by its hue: green well above red and above blue, which tells it from the
   * solid blue. Since style B (docs/adr/0100) its lines are smooth and 1.6 px wide, so their edge
   * pixels are mint fading into the ground; the old test of strong green missed them.
   */
  private static boolean isShip(int argb) {
    return green(argb) > 80 && green(argb) > red(argb) + 40 && green(argb) > blue(argb) + 15;
  }

  /**
   * Old exhaust: red well above green and blue. Near the engine its light and the glow brighten it
   * towards orange (docs/adr/0100), so it is told by its hue, not by a low green.
   */
  private static boolean isEmber(int argb) {
    return red(argb) > 150 && red(argb) > green(argb) + 80 && red(argb) > blue(argb) + 80;
  }

  /**
   * Fresh exhaust: yellow or a warm white. Since style B it is white-hot at the nozzle and then
   * yellow (docs/adr/0100); the stars are a bluish white, which this leaves out.
   */
  private static boolean isFlame(int argb) {
    return red(argb) > 230 && green(argb) > 200 && blue(argb) < red(argb) - 20;
  }

  /**
   * The flight lab's images are compared far more strictly than the pipeline's: at most 0.005 % of
   * the pixels, 46 of them, may differ. With that a missing ship, a ship moved by one pixel, a
   * missing ring and a missing line of text all show; with the pipeline's 0.2 % none of them did,
   * and with 0.02 % the ring and a ship moved one pixel did not (docs/adr/0020). The images are the
   * same bit for bit from run to run on the machine they were made on.
   */
  private static final double MAX_DIFFERING_FRACTION = 0.00005;

  @Test
  @Krav("FX_R18.06")
  void theLabAtItsStartZoomMatchesItsReference() {
    RenderChainTest.assertMatchesReference("lab.png", MAX_DIFFERING_FRACTION);
  }

  @Test
  @Krav("FX_R18.06")
  void theLabZoomedOutMatchesItsReference() {
    RenderChainTest.assertMatchesReference("lab-wide.png", MAX_DIFFERING_FRACTION);
  }

  @Test
  @Krav("FX_R18.06")
  void theFirstViewOfTheGameMatchesItsReference() {
    RenderChainTest.assertMatchesReference("lab-start.png", MAX_DIFFERING_FRACTION);
  }

  @Test
  @Krav({"FX_R18.06", "FX_R16.11"})
  void theLabScreenWithMeasurementsAndPanelMatchesItsReference() {
    RenderChainTest.assertMatchesReference("lab-screen.png", MAX_DIFFERING_FRACTION);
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
    // An outline, not a filled shape: the outline is about 130 pixels with its smooth 1.6 px lines
    // and glow (docs/adr/0100), a filled ship about 250.
    assertTrue(nearCentre < 180, "the ship is an outline: " + nearCentre);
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

  /** A star: light with a touch of blue, unlike the yellow-white of fresh exhaust. */
  private static boolean isStar(int argb) {
    return red(argb) > 120 && green(argb) > 120 && blue(argb) >= red(argb);
  }

  @Test
  @Krav({"FX_R14.19", "FX_R14.09"})
  void theBackgroundIsDarkWithStars() {
    // At the start zoom nothing but the ship, its exhaust and a faint ring is in view, so what is
    // light and bluish here can only be stars.
    BufferedImage lab = rendered("lab.png");
    int dark = 0;
    for (int y = 0; y < lab.getHeight(); y++) {
      for (int x = 0; x < lab.getWidth(); x++) {
        int argb = lab.getRGB(x, y);
        dark += red(argb) + green(argb) + blue(argb) < 60 ? 1 : 0;
      }
    }
    int total = lab.getWidth() * lab.getHeight();
    assertTrue(dark > total * 0.95, "dark pixels: " + dark + " of " + total);
    int stars = countAll(lab, FlightLabRenderTest::isStar);
    assertTrue(stars >= 60, "star pixels: " + stars);
    // Spread over the screen, not gathered in one place.
    for (int quarter = 0; quarter < 4; quarter++) {
      int x0 = quarter % 2 * 640;
      int y0 = quarter / 2 * 360;
      int here = count(lab, FlightLabRenderTest::isStar, x0, y0, x0 + 640, y0 + 360);
      assertTrue(here >= 8, "star pixels in quarter " + quarter + ": " + here);
    }
  }

  @Test
  void aPlanetHidesTheStarsBehindIt() {
    // Zoomed out, the home planet is a disc about 100 pixels across in the left half of the
    // image. Inside it, away from its edge, nothing may be lighter than its own tint: a star seen
    // through the tint is warm white, not bluish, so everything light is counted.
    BufferedImage wide = rendered("lab-wide.png");
    int[] centre = planetCentre(wide, 640);
    int light = 0;
    int tinted = 0;
    for (int y = centre[1] - 40; y <= centre[1] + 40; y++) {
      for (int x = centre[0] - 40; x <= centre[0] + 40; x++) {
        if (Math.hypot(x - centre[0], y - centre[1]) <= 40) {
          int argb = wide.getRGB(x, y);
          light += red(argb) + green(argb) + blue(argb) > 150 ? 1 : 0;
          // Since style B the planet is tinted with the solid blue (docs/adr/0100).
          tinted += blue(argb) >= 35 ? 1 : 0;
        }
      }
    }
    assertEquals(0, light, "light pixels inside the planet at " + centre[0] + ", " + centre[1]);
    assertTrue(tinted > 4500, "the disc is tinted all over: " + tinted);
  }

  /** The smallest box around every ship-coloured pixel: left, top, right, bottom. */
  private static int[] shipBox(BufferedImage image) {
    int[] box = {Integer.MAX_VALUE, Integer.MAX_VALUE, -1, -1};
    for (int y = 0; y < image.getHeight(); y++) {
      for (int x = 0; x < image.getWidth(); x++) {
        if (isShip(image.getRGB(x, y))) {
          box[0] = Math.min(box[0], x);
          box[1] = Math.min(box[1], y);
          box[2] = Math.max(box[2], x);
          box[3] = Math.max(box[3], y);
        }
      }
    }
    assertTrue(box[2] >= 0, "no ship in the image");
    return box;
  }

  @Test
  @Krav("FX_R03.11")
  void theFirstViewShowsTheShipStandingOnThePlanetWithReadableText() {
    BufferedImage start = rendered("lab-start.png");
    int[] ship = shipBox(start);
    int length = ship[3] - ship[1] + 1;
    int width = ship[2] - ship[0] + 1;
    // With the whole planet in view the ship is too small to read, so it has a ring 20 pixels
    // across around it and an arrow 9 pixels long out of the ring's top, the way the nose points.
    assertTrue(length >= 27 && length <= 33, "ring and arrow, height in pixels: " + length);
    assertTrue(width >= 19 && width <= 24, "ring, width in pixels: " + width);
    assertTrue(
        Math.abs((ship[0] + ship[2]) / 2 - 640) <= 2, "it stands in the middle of the screen");
    // Under it is the planet. Beside the gravity arrow, which points down into it from the ship,
    // the planet is tinted and holds nothing light.
    int light = 0;
    int tinted = 0;
    for (int y = ship[3] + 60; y < ship[3] + 160; y++) {
      for (int x = 660; x < 740; x++) {
        int argb = start.getRGB(x, y);
        light += red(argb) + green(argb) + blue(argb) > 150 ? 1 : 0;
        // Since style B the planet is tinted with the solid blue (docs/adr/0100).
        tinted += blue(argb) >= 35 ? 1 : 0;
      }
    }
    assertEquals(0, light, "light pixels in the planet beside the arrow");
    assertTrue(tinted > 7200, "the planet under the ship: " + tinted + " tinted pixels of 8000");
    // The gravity arrow itself, straight down from the ship into the planet. It is drawn in the
    // colour of what is solid (Palette.SOLID, the bodies' blue since style B, docs/adr/0100) at the
    // strength of an arrow (SceneBuilder.addArrow), over the planet's tint: so at least half the
    // solid blue's green and blue, and blue over green over red as the solid blue is. Neither the
    // tint nor the ship's mint is (the requirements audit at the W9 gate, O1).
    int solid = Palette.SOLID.rgb();
    int solidGreen = (solid >> 8) & 0xFF;
    int solidBlue = solid & 0xFF;
    int arrow = 0;
    int first = -1;
    int last = -1;
    int widest = 0;
    int widestAt = -1;
    // From a little under the ship's ring, past the planet's outline on which the ship stands.
    for (int y = ship[3] + 4; y < ship[3] + 60; y++) {
      int across = 0;
      for (int x = 632; x <= 647; x++) {
        int argb = start.getRGB(x, y);
        across +=
            blue(argb) >= solidBlue / 2
                    && green(argb) >= solidGreen / 2
                    && red(argb) < green(argb)
                    && green(argb) < blue(argb)
                ? 1
                : 0;
      }
      if (across > 0) {
        arrow++;
        first = first < 0 ? y : first;
        last = y;
      }
      if (across > widest) {
        widest = across;
        widestAt = y;
      }
    }
    assertTrue(arrow >= 15, "the gravity arrow under the ship: " + arrow + " rows");
    // Its head, the widest part, is at its far end: it points down, into the planet.
    assertTrue(widest >= 4, "the arrow's head: " + widest + " pixels across");
    assertTrue(
        widestAt > (first + last) / 2,
        "the arrow points down: its head at " + widestAt + ", from " + first + " to " + last);
    // The measurement lines and the key help are there, the help lying over the planet.
    assertTrue(bright(start, 0, 0, 340, 90) > 600, "measurement lines");
    assertTrue(count(start, FlightLabRenderTest::isLit, 0, 680, 640, 710) > 300, "key help");
  }

  @Test
  void theFirstViewIsTheSameOnADenserScreen() {
    int[] normal = shipBox(rendered("lab-start.png"));
    int[] dense = shipBox(rendered("lab-start-dense.png"));
    for (int i = 0; i < 4; i++) {
      assertTrue(
          Math.abs(dense[i] - 2 * normal[i]) <= 4,
          "edge " + i + ": " + normal[i] + " and " + dense[i]);
    }
  }

  @Test
  @Krav("FX_R14.07")
  void aSecondOfThrustLiftsTheShipAndLeavesExhaustDownToThePlanet() {
    BufferedImage liftoff = rendered("lab-liftoff.png");
    int[] ship = shipBox(liftoff);
    assertTrue(countAll(liftoff, FlightLabRenderTest::isFlame) >= 20, "fresh exhaust");
    // Near the engine its light and the glow turn much of the red exhaust orange or white
    // (docs/adr/0100): fewer pixels are plainly red than before style B, which needed twenty.
    assertTrue(countAll(liftoff, FlightLabRenderTest::isEmber) >= 10, "older exhaust");
    // The exhaust is below the ship, not above it: below its middle, since the glow round the
    // fresh exhaust is mint enough to reach the ship's box.
    int middle = (ship[1] + ship[3]) / 2;
    assertEquals(0, count(liftoff, FlightLabRenderTest::isEmber, 0, 0, 1280, ship[1]));
    assertTrue(count(liftoff, FlightLabRenderTest::isEmber, 0, middle, 1280, 720) >= 10);
  }

  /**
   * The middle of the tinted disc of the planet that lies left of a given column: the mean place of
   * its dim, warm pixels.
   */
  private static int[] planetCentre(BufferedImage image, int leftOf) {
    long sumX = 0;
    long sumY = 0;
    int n = 0;
    for (int y = 0; y < image.getHeight(); y++) {
      for (int x = 0; x < leftOf; x++) {
        int argb = image.getRGB(x, y);
        // The tint: since style B the solid blue at 0.07 over the ground, about (8, 13, 42)
        // (docs/adr/0100); darker than the dashed edge of the pull and the glow round the rim.
        if (blue(argb) >= 38 && blue(argb) <= 48 && green(argb) <= 17 && red(argb) <= 12) {
          sumX += x;
          sumY += y;
          n++;
        }
      }
    }
    assertTrue(n > 5000, "the planet's disc should be in view: " + n + " pixels");
    return new int[] {(int) (sumX / n), (int) (sumY / n)};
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
    // The key help is drawn at half strength, so it is counted with a lower limit; the exhaust
    // trail may pass through the same part of the screen, so it is the difference that counts.
    int help =
        count(screen, FlightLabRenderTest::isLit, 0, 680, 640, 710)
            - count(plain, FlightLabRenderTest::isLit, 0, 680, 640, 710);
    assertTrue(help > 300, "key help along the bottom: " + help);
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

  /** The grey of a loose object's outline. */
  private static boolean isObject(int argb) {
    return Math.abs(red(argb) - green(argb)) < 12
        && blue(argb) >= red(argb)
        && blue(argb) - red(argb) < 40
        && red(argb) > 90
        && red(argb) < 170;
  }

  @Test
  @Krav("FX_R09.13")
  void anObjectPutOutInTheSandboxIsDrawnInFrontOfTheShip() {
    // Two frames apart: the one before the object was put out and the one after. The nose points
    // up, so the object is straight above the ship; nothing else grey comes or goes there.
    BufferedImage before = rendered("lab-object-before.png");
    BufferedImage after = rendered("lab-object.png");
    int[] ship = shipBox(after);
    int middle = (ship[0] + ship[2]) / 2;
    int was =
        count(before, FlightLabRenderTest::isObject, middle - 40, 0, middle + 40, ship[1] - 20);
    int is = count(after, FlightLabRenderTest::isObject, middle - 40, 0, middle + 40, ship[1] - 20);
    assertTrue(
        is - was >= 12, "grey outline pixels above the ship: " + was + " before, " + is + " after");
    // And only there: to the sides the two frames hold the same grey.
    int sidesBefore =
        countAll(before, FlightLabRenderTest::isObject)
            - count(before, FlightLabRenderTest::isObject, middle - 40, 0, middle + 40, 720);
    int sidesAfter =
        countAll(after, FlightLabRenderTest::isObject)
            - count(after, FlightLabRenderTest::isObject, middle - 40, 0, middle + 40, 720);
    assertTrue(Math.abs(sidesAfter - sidesBefore) <= 6, sidesBefore + " then " + sidesAfter);
  }

  @Test
  @Krav("FX_R09.13")
  void anExplosionInTheSandboxBendsTheImageAlongItsFront() {
    // The same moment drawn with the explosion's front and without it. The two differ, and they
    // differ in a band around the explosion, not all over the picture.
    BufferedImage bent = rendered("lab-blast.png");
    BufferedImage flat = rendered("lab-blast-flat.png");
    int changed = 0;
    int minX = Integer.MAX_VALUE;
    int maxX = -1;
    int minY = Integer.MAX_VALUE;
    int maxY = -1;
    for (int y = 0; y < bent.getHeight(); y++) {
      for (int x = 0; x < bent.getWidth(); x++) {
        if (isLit(bent.getRGB(x, y)) != isLit(flat.getRGB(x, y))) {
          changed++;
          minX = Math.min(minX, x);
          maxX = Math.max(maxX, x);
          minY = Math.min(minY, y);
          maxY = Math.max(maxY, y);
        }
      }
    }
    assertTrue(changed > 400, "pixels that the front changed: " + changed);
    // A third of a second at 800 e/s is 267 e; with the front's width and the bending it reaches
    // into, the change measured 328 by 318 pixels. A front twice as far out would not fit in 450.
    assertTrue(
        maxX - minX < 450 && maxY - minY < 450,
        "the change is local: " + (maxX - minX) + " by " + (maxY - minY));
    assertTrue(countAll(bent, FlightLabRenderTest::isShip) > 0, "the ship is still drawn");
  }
}
