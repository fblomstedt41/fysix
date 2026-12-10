package net.force2dev.fysix2.client.gdx;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.imageio.ImageIO;
import net.force2dev.fysix2.client.gdx.render.ProbeScene;
import net.force2dev.fysix2.clientcore.api.Light;
import net.force2dev.fysix2.clientcore.api.Palette;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/**
 * The light stage and the glow stage draw what the client logic decides (FX_R14.12, docs/adr/0100),
 * checked on the images {@link RenderProbe} wrote of the fixed scene. These need no reference
 * image: each is compared with the scene drawn without the stage.
 */
@Tag("render")
class GlowAndLightRenderTest {

  /** Rounding on the graphics card: a level or two of 255 per channel. */
  private static final int ROUNDING = 3;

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

  /** One channel of a pixel, 0 to 255; y counts from the bottom, as the scene's coordinates do. */
  private static int channel(BufferedImage image, int x, int y, int shift) {
    return (image.getRGB(x, image.getHeight() - 1 - y) >> shift) & 0xFF;
  }

  private static int brightness(BufferedImage image, int x, int y) {
    return channel(image, x, y, 16) + channel(image, x, y, 8) + channel(image, x, y, 0);
  }

  @Test
  @Krav("FX_R14.12")
  void aLightBrightensWhatIsDrawnNearItByItsFalloffAndNothingBeyondItsReach() {
    BufferedImage world = rendered("world.png");
    BufferedImage lit = rendered("lit.png");
    float[] tint = {Palette.WHITE.red(), Palette.WHITE.green(), Palette.WHITE.blue()};
    int brightened = 0;
    for (int y = 0; y < world.getHeight(); y++) {
      for (int x = 0; x < world.getWidth(); x++) {
        float strength = 0;
        for (Light light : RenderProbe.LIGHTS) {
          strength += (float) light.at(x + 0.5, y + 0.5);
        }
        float[] before = new float[3];
        float[] falling = new float[3];
        for (int c = 0; c < 3; c++) {
          before[c] = channel(world, x, y, 16 - 8 * c) / 255f;
          falling[c] = tint[c] * strength;
        }
        // The frame has no haze; the rule is client-core's, which the shader mirrors.
        float[] after = Light.brighten(before, falling, 0f);
        for (int c = 0; c < 3; c++) {
          int shift = 16 - 8 * c;
          int expected = Math.round(after[c] * 255);
          int now = channel(lit, x, y, shift);
          assertEquals(
              expected,
              now,
              ROUNDING,
              "at " + x + ", " + y + " in channel " + c + ", lit by " + strength);
          brightened += now > Math.round(before[c] * 255) + ROUNDING ? 1 : 0;
        }
      }
    }
    assertTrue(brightened > 50, "the grid near the light is brighter: " + brightened);
    // The ship's bright green nose, under the second light, keeps its colour: not washed white.
    int noseX = Math.round(RenderProbe.LIGHTS.get(1).x()) - 1;
    int noseY = Math.round(RenderProbe.LIGHTS.get(1).y());
    int red = channel(lit, noseX, noseY, 16);
    int green = channel(lit, noseX, noseY, 8);
    assertTrue(green > 200 && red < green - 80, "the lit nose stays green: " + red + ", " + green);
  }

  /** How much the glow added at a distance to the right of the scene's beacon. */
  private static int added(BufferedImage glowing, BufferedImage world, int beyond) {
    int y = Math.round(ProbeScene.BEACON_Y * world.getHeight());
    int edge =
        Math.round(
            ProbeScene.BEACON_X * world.getWidth()
                + ProbeScene.BEACON_SIDE * world.getHeight() / 2);
    int x = edge + beyond;
    return brightness(glowing, x, y) - brightness(world, x, y);
  }

  @Test
  @Krav("FX_R14.12")
  void theGlowHasATightStepCloseToTheLinesAndAWideStepThatReachesFarther() {
    BufferedImage world = rendered("world.png");
    BufferedImage tight = rendered("glow-tight.png");
    BufferedImage wide = rendered("glow-wide.png");
    // Just outside the bright beacon both steps add light.
    int tightNear = added(tight, world, 2);
    int wideNear = added(wide, world, 2);
    assertTrue(tightNear > 30, "the tight step close to the edge: " + tightNear);
    assertTrue(wideNear > 30, "the wide step close to the edge: " + wideNear);
    // Farther out only the wide step reaches.
    int tightFar = added(tight, world, 20);
    int wideFar = added(wide, world, 20);
    assertTrue(tightFar <= ROUNDING, "the tight step has ended 20 px out: " + tightFar);
    assertTrue(wideFar > 10, "the wide step reaches 20 px out: " + wideFar);
    // The dim grid is below the threshold, and the ground far from anything bright stays as it is.
    int x = 600;
    int y = 40;
    assertEquals(brightness(world, x, y), brightness(tight, x, y), ROUNDING);
    assertEquals(brightness(world, x, y), brightness(wide, x, y), ROUNDING);
  }
}
