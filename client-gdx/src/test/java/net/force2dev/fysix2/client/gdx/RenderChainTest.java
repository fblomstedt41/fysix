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

  private static BufferedImage reference(String name) {
    String resource = "/golden/" + platform() + "/" + name;
    try (InputStream in = RenderChainTest.class.getResourceAsStream(resource)) {
      assumeTrue(
          in != null,
          "no reference image "
              + resource
              + "; review build/render/"
              + name
              + " and add it under client-gdx/src/test/resources");
      return ImageIO.read(in);
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }

  private static void assertMatchesReference(String name) {
    ImageDiff.Result result = ImageDiff.compare(rendered(name), reference(name), CHANNEL_TOLERANCE);
    assertTrue(
        result.matches(MAX_DIFFERING_FRACTION),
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
  void aShockwaveAndGlowVisiblyChangeTheImage() {
    ImageDiff.Result result = ImageDiff.compare(rendered("chain.png"), rendered("world.png"), 8);
    assertTrue(
        result.differingFraction() > 0.01,
        "the full chain looks the same as the plain world image: " + result);
  }

  @Test
  void worldImageIsUprightAndNotEmpty() {
    BufferedImage world = rendered("world.png");
    int centre = world.getRGB(world.getWidth() / 2, world.getHeight() / 2) & 0xFFFFFF;
    int corner = world.getRGB(2, 2) & 0xFFFFFF;
    assertTrue(centre != 0, "the centre of the image is black; the scene was not drawn");
    assertTrue(corner == 0, "the corner should be empty background");
    // The ship's nose points right: the hull colour reaches further right than left of centre.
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
