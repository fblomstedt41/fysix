package net.force2dev.fysix2.client.gdx;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Properties;
import javax.imageio.ImageIO;
import net.force2dev.fysix2.client.gdx.render.ProbeScene;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/**
 * Checks the images that {@link RenderProbe} wrote. Runs in the {@code renderTest} task, after the
 * probe; not part of the fast tests.
 */
@Tag("render")
@Krav("FX_R18.06")
class RenderChainTest {

  /** Driver differences within one platform: a few levels per channel on a few edge pixels. */
  private static final int CHANNEL_TOLERANCE = 8;

  private static final double MAX_DIFFERING_FRACTION = 0.002;

  private static Path renderDir() {
    String dir = System.getProperty("fysix.renderDir");
    assertTrue(dir != null, "system property fysix.renderDir is not set; run ./gradlew renderTest");
    return Path.of(dir);
  }

  private static BufferedImage rendered(String name) {
    Path file = renderDir().resolve(name);
    assertTrue(Files.exists(file), "the render probe did not write " + file);
    try {
      return ImageIO.read(file.toFile());
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }

  /** Reference images are kept per platform, because graphics drivers round differently. */
  private static String platform() {
    String os = System.getProperty("os.name").toLowerCase(Locale.ROOT);
    String family = os.contains("mac") ? "macos" : os.contains("win") ? "windows" : "linux";
    return family + "-" + System.getProperty("os.arch").toLowerCase(Locale.ROOT);
  }

  /**
   * The reference of an image. On a platform that keeps references, a missing one fails the test,
   * so that an image nobody approved cannot pass by being skipped; on any other platform the test
   * is skipped.
   */
  private static BufferedImage reference(String name) {
    String folder = "/golden/" + platform() + "/";
    String resource = folder + name;
    try (InputStream in = RenderChainTest.class.getResourceAsStream(resource)) {
      String missing =
          "no reference image "
              + resource
              + "; review build/render/"
              + name
              + " and add it under client-gdx/src/test/resources";
      if (RenderChainTest.class.getResource(folder) != null) {
        assertTrue(in != null, missing);
      } else {
        assumeTrue(in != null, missing);
      }
      return ImageIO.read(in);
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }

  private static void assertMatchesReference(String name) {
    assertMatchesReference(name, MAX_DIFFERING_FRACTION);
  }

  static void assertMatchesReference(String name, double maxDifferingFraction) {
    ImageDiff.Result result = ImageDiff.compare(rendered(name), reference(name), CHANNEL_TOLERANCE);
    assertTrue(
        result.matches(maxDifferingFraction),
        name + " differs from its reference image: " + result);
  }

  @Test
  void worldStageMatchesItsReference() {
    assertMatchesReference("world.png");
  }

  @Test
  void fullChainMatchesItsReference() {
    assertMatchesReference("chain.png");
  }

  @Test
  void presentedScreenMatchesItsReference() {
    assertMatchesReference("screen.png");
  }

  @Test
  @Krav("FX_R14.03")
  void interfaceIsDrawnLastAndIsNotDistorted() {
    BufferedImage screen = rendered("screen.png");
    BufferedImage chain = rendered("chain.png");
    int magenta = 0xFF00FF;
    for (int y = 0; y < screen.getHeight(); y++) {
      for (int x = 0; x < screen.getWidth(); x++) {
        // Image rows run top to bottom, the marker is given with the origin at the bottom.
        int bottomUpY = screen.getHeight() - 1 - y;
        boolean inMarker =
            x >= RenderProbe.MARKER_X
                && x < RenderProbe.MARKER_X + RenderProbe.MARKER_SIZE
                && bottomUpY >= RenderProbe.MARKER_Y
                && bottomUpY < RenderProbe.MARKER_Y + RenderProbe.MARKER_SIZE;
        int actual = screen.getRGB(x, y) & 0xFFFFFF;
        if (inMarker) {
          assertTrue(actual == magenta, "interface pixel " + x + "," + y + " is not the marker");
        } else {
          int expected = chain.getRGB(x, y) & 0xFFFFFF;
          assertTrue(
              actual == expected,
              "outside the interface, the screen must equal the world image at " + x + "," + y);
        }
      }
    }
  }

  @Test
  void distortionWithoutShockwavesLeavesTheImageUnchanged() {
    ImageDiff.Result result = ImageDiff.compare(rendered("norings.png"), rendered("world.png"), 1);
    assertTrue(result.matches(0.0), "distortion with no rings changed the image: " + result);
  }

  @Test
  void theFullChainLooksDifferentFromThePlainWorldImage() {
    ImageDiff.Result result = ImageDiff.compare(rendered("chain.png"), rendered("world.png"), 8);
    assertTrue(
        result.differingFraction() > 0.01,
        "the full chain looks the same as the plain world image: " + result);
  }

  /**
   * Each stage of the full chain changes its image on its own (bildgranskare W9 A, D2): the chain
   * drawn without one stage's part differs from {@code chain.png} where that stage acts.
   */
  @Test
  @Krav("FX_R14.12")
  void eachStageOfTheFullChainChangesTheImage() {
    BufferedImage chain = rendered("chain.png");
    for (String without : new String[] {"chain-flat.png", "chain-unlit.png", "chain-noglow.png"}) {
      ImageDiff.Result result = ImageDiff.compare(chain, rendered(without), 8);
      assertTrue(
          result.differingFraction() > 0.002,
          "the chain looks the same as " + without + ", drawn without one stage: " + result);
    }
  }

  @Test
  void worldImageIsNotEmptyAndNotMirroredSideways() {
    BufferedImage world = rendered("world.png");
    int centre = world.getRGB(world.getWidth() / 2, world.getHeight() / 2) & 0xFFFFFF;
    int corner = world.getRGB(2, 2) & 0xFFFFFF;
    assertTrue(centre != 0, "the centre of the image is black; the scene was not drawn");
    // Since style B the ground is a deep blue-black, not black (docs/adr/0100).
    assertTrue(
        corner == net.force2dev.fysix2.clientcore.api.Palette.BACKGROUND.rgb(),
        "the corner should be empty background: " + Integer.toHexString(corner));
    // The ship's nose points right: the hull reaches further right than left of centre.
    int right = brightColumns(world, world.getWidth() / 2, world.getWidth());
    int left = brightColumns(world, 0, world.getWidth() / 2);
    assertTrue(right > left, "the ship should extend further to the right: " + left + "/" + right);
  }

  private static int brightColumns(BufferedImage image, int fromX, int toX) {
    int count = 0;
    // A row just off the centre line, because a grid line runs exactly through the centre.
    int y = image.getHeight() / 2 + 10;
    for (int x = fromX; x < toX; x++) {
      int green = (image.getRGB(x, y) >> 8) & 0xFF;
      if (green > 40) {
        count++;
      }
    }
    return count;
  }

  /** True when the pixel has the bright hull colour of the orientation square. */
  private static boolean isHull(BufferedImage image, int x, int y) {
    return ((image.getRGB(x, y) >> 8) & 0xFF) > 200;
  }

  @Test
  void everyImageIsTheRightWayUp() {
    // The scene has a square high up on the left. Image rows run top to bottom, so it must be
    // found near the top, and its mirror positions must not hold it.
    for (String name : new String[] {"world.png", "norings.png", "screen.png"}) {
      BufferedImage image = rendered(name);
      int w = image.getWidth();
      int h = image.getHeight();
      int x = Math.round(w * ProbeScene.BEACON_X);
      int fromTop = Math.round(h * (1f - ProbeScene.BEACON_Y));
      assertTrue(isHull(image, x, fromTop), name + ": the square is missing from the upper left");
      assertTrue(!isHull(image, x, h - 1 - fromTop), name + " is upside down");
      assertTrue(!isHull(image, w - 1 - x, fromTop), name + " is mirrored sideways");
    }
  }

  @Test
  @Krav("FX_R14.03")
  void theShockwaveBendsTheImageAroundItsOwnCentre() {
    BufferedImage world = rendered("world.png");
    BufferedImage distorted = rendered("distorted.png");
    long count = 0;
    long sumX = 0;
    long sumY = 0;
    for (int y = 0; y < world.getHeight(); y++) {
      for (int x = 0; x < world.getWidth(); x++) {
        if (world.getRGB(x, y) != distorted.getRGB(x, y)) {
          count++;
          sumX += x;
          sumY += y;
        }
      }
    }
    assertTrue(count > 500, "the shockwave changed only " + count + " pixels");
    double centreX = (double) sumX / count;
    double centreFromTop = (double) sumY / count;
    double expectedFromTop = world.getHeight() - RenderProbe.RING_Y;
    assertTrue(
        Math.abs(centreX - RenderProbe.RING_X) < 12,
        "the changed pixels centre on x=" + centreX + ", expected " + RenderProbe.RING_X);
    assertTrue(
        Math.abs(centreFromTop - expectedFromTop) < 12,
        "the changed pixels centre on row " + centreFromTop + ", expected " + expectedFromTop);
  }

  @Test
  void fullChainWithEightShockwavesIsMeasured() throws IOException {
    Properties timing = new Properties();
    try (InputStream in = Files.newInputStream(renderDir().resolve("timing.properties"))) {
      timing.load(in);
    }
    double meanMillis = Double.parseDouble(timing.getProperty("meanFrameMillis"));
    assertTrue(timing.getProperty("rings").equals("8"), "expected eight rings in the measurement");
    // The 60 fps target (FX_R19.01) is judged at the W4 and W9 gates; this only catches a chain
    // that has become absurdly slow.
    assertTrue(meanMillis < 100.0, "full chain takes " + meanMillis + " ms per frame");
  }
}
