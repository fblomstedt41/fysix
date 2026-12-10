package net.force2dev.fysix2.client.gdx;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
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

  private static Path written(String name) {
    String dir = System.getProperty("fysix.renderDir");
    assertTrue(dir != null, "system property fysix.renderDir is not set; run ./gradlew renderTest");
    Path file = Path.of(dir).resolve(name);
    assertTrue(Files.exists(file), "the render probe did not write " + file);
    return file;
  }

  private static BufferedImage rendered(String name) {
    try {
      return ImageIO.read(written(name).toFile());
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
        float[] after = Light.brighten(before, falling, new float[3]);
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

  /**
   * Whether a pixel, given as 0xRRGGBB, is in reach of a role's colour: its hue within 15 degrees
   * of the role's, and both its saturation and its brightness at least 0.6, so that neither white
   * nor a pale tint of the colour counts.
   */
  private static boolean inReach(int rgb, Palette role) {
    float[] pixel = Color.RGBtoHSB((rgb >> 16) & 0xFF, (rgb >> 8) & 0xFF, rgb & 0xFF, null);
    int own = role.rgb();
    float[] colour = Color.RGBtoHSB((own >> 16) & 0xFF, (own >> 8) & 0xFF, own & 0xFF, null);
    float hue = Math.abs(pixel[0] - colour[0]);
    hue = Math.min(hue, 1 - hue) * 360;
    return hue <= 15 && pixel[1] >= 0.6f && pixel[2] >= 0.6f;
  }

  @Test
  @Krav({"FX_R14.17", "FX_R14.12"})
  void aShipOnTheLargestFlashKeepsItsColourThroughTheLightAndTheGlow() {
    BufferedImage flash = rendered("flash.png");
    float[] ship = RenderProbe.FLASH_SHIP;
    float left = Float.MAX_VALUE;
    float right = -Float.MAX_VALUE;
    float bottom = Float.MAX_VALUE;
    float top = -Float.MAX_VALUE;
    for (int i = 0; i < ship.length; i += 2) {
      left = Math.min(left, ship[i]);
      right = Math.max(right, ship[i]);
      bottom = Math.min(bottom, ship[i + 1]);
      top = Math.max(top, ship[i + 1]);
    }
    int yellow = 0;
    for (int y = Math.round(bottom) - 2; y <= Math.round(top) + 2; y++) {
      for (int x = Math.round(left) - 2; x <= Math.round(right) + 2; x++) {
        yellow += inReach(flash.getRGB(x, flash.getHeight() - 1 - y), Palette.YELLOW) ? 1 : 0;
      }
    }
    // The outline is about 90 px long: most of it is player 2's yellow, not washed white.
    assertTrue(yellow >= 60, "player 2's yellow pixels on the flash: " + yellow);
    // The flash round the ship is not in reach of the yellow: the ship is told apart from it.
    for (int a = 0; a < 12; a++) {
      double angle = a * Math.PI / 6;
      int x = (int) Math.round(RenderProbe.FLASH_X + 40 * Math.cos(angle));
      int y = (int) Math.round(RenderProbe.FLASH_Y + 40 * Math.sin(angle));
      int rgb = flash.getRGB(x, flash.getHeight() - 1 - y);
      assertTrue(
          !inReach(rgb, Palette.YELLOW),
          "the flash at " + x + ", " + y + " looks like the ship: " + Integer.toHexString(rgb));
    }
  }

  @Test
  @Krav({"FX_R14.19", "FX_R14.12"})
  void theMapsFilledBodiesKeepTheSolidBlueThroughTheGlow() throws IOException {
    BufferedImage map = rendered("game-map.png");
    List<String> bodies = Files.readAllLines(written("game-map-bodies.txt"));
    assertTrue(!bodies.isEmpty(), "the map shows no filled body");
    for (String line : bodies) {
      String[] parts = line.trim().split(" +", -1);
      int x = Integer.parseInt(parts[0]);
      int y = Integer.parseInt(parts[1]);
      float strength = Float.parseFloat(parts[2]);
      int rgb = map.getRGB(x, y);
      // The solid blue as strongly as the map draws it on the ground, and the glow adds at most a
      // little to it: never the cyan of W9's first map (bildgranskare W9 A, D1).
      float[] solid = {Palette.SOLID.red(), Palette.SOLID.green(), Palette.SOLID.blue()};
      float[] ground = {
        Palette.BACKGROUND.red(), Palette.BACKGROUND.green(), Palette.BACKGROUND.blue()
      };
      for (int c = 0; c < 3; c++) {
        int expected = Math.round((solid[c] * strength + ground[c] * (1 - strength)) * 255);
        int now = (rgb >> (16 - 8 * c)) & 0xFF;
        assertEquals(
            expected,
            now,
            16,
            "the body at " + x + ", " + y + " in channel " + c + ": " + Integer.toHexString(rgb));
      }
    }
  }

  @Test
  @Krav("FX_R16.16")
  void theInterfacesLayerGlowsByTheWorldsRuleAndAYellowFillKeepsItsYellow() {
    BufferedImage image = rendered("interface-glow.png");
    int x = Math.round(RenderProbe.INTERFACE_X);
    int y = image.getHeight() - 1 - Math.round(RenderProbe.INTERFACE_Y);
    int middle = image.getRGB(x, y);
    // Glow.layer: yellow at full strength has no room left, so its halo adds nothing to it.
    int[] yellow = {
      Math.round(Palette.YELLOW.red() * 255),
      Math.round(Palette.YELLOW.green() * 255),
      Math.round(Palette.YELLOW.blue() * 255)
    };
    for (int c = 0; c < 3; c++) {
      int now = (middle >> (16 - 8 * c)) & 0xFF;
      assertEquals(yellow[c], now, 3, "channel " + c + " of " + Integer.toHexString(middle));
    }
    // Just outside the disc the halo lies on the ground.
    int outside = image.getRGB(x + Math.round(RenderProbe.INTERFACE_RADIUS) + 4, y);
    int ground = Math.round(Palette.BACKGROUND.red() * 255);
    assertTrue(((outside >> 16) & 0xFF) > ground + 20, "a halo: " + Integer.toHexString(outside));
  }
}
