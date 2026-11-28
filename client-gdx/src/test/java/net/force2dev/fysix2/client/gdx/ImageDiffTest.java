package net.force2dev.fysix2.client.gdx;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.image.BufferedImage;
import org.junit.jupiter.api.Test;

class ImageDiffTest {

  private static BufferedImage filled(int width, int height, int argb) {
    BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
    for (int y = 0; y < height; y++) {
      for (int x = 0; x < width; x++) {
        image.setRGB(x, y, argb);
      }
    }
    return image;
  }

  @Test
  void identicalImagesMatchExactly() {
    ImageDiff.Result result =
        ImageDiff.compare(filled(8, 4, 0xFF102030), filled(8, 4, 0xFF102030), 0);
    assertTrue(result.matches(0.0));
    assertEquals(0, result.differingPixels());
    assertEquals(32, result.totalPixels());
    assertEquals(0, result.maxChannelDifference());
  }

  @Test
  void smallChannelDifferencesAreToleratedUpToTheLimit() {
    BufferedImage expected = filled(4, 4, 0xFF808080);
    BufferedImage actual = filled(4, 4, 0xFF838080);
    assertTrue(ImageDiff.compare(actual, expected, 3).matches(0.0));
    ImageDiff.Result strict = ImageDiff.compare(actual, expected, 2);
    assertFalse(strict.matches(0.0));
    assertEquals(16, strict.differingPixels());
    assertEquals(3, strict.maxChannelDifference());
  }

  @Test
  void aFewDifferingPixelsAreAcceptedWithinTheAllowedFraction() {
    BufferedImage expected = filled(10, 10, 0xFF000000);
    BufferedImage actual = filled(10, 10, 0xFF000000);
    actual.setRGB(0, 0, 0xFFFFFFFF);
    actual.setRGB(1, 0, 0xFFFFFFFF);
    ImageDiff.Result result = ImageDiff.compare(actual, expected, 0);
    assertEquals(0.02, result.differingFraction(), 1e-12);
    assertTrue(result.matches(0.02));
    assertFalse(result.matches(0.019));
  }

  @Test
  void alphaDifferencesCount() {
    ImageDiff.Result result =
        ImageDiff.compare(filled(2, 2, 0x00FFFFFF), filled(2, 2, 0xFFFFFFFF), 10);
    assertFalse(result.matches(0.0));
    assertEquals(255, result.maxChannelDifference());
  }

  @Test
  void imagesOfDifferentSizeNeverMatch() {
    ImageDiff.Result result = ImageDiff.compare(filled(4, 4, 0), filled(4, 5, 0), 255);
    assertFalse(result.sameSize());
    assertFalse(result.matches(1.0));
    assertEquals(1.0, result.differingFraction());
  }

  @Test
  void rejectsAToleranceOutsideTheChannelRange() {
    BufferedImage image = filled(1, 1, 0);
    assertThrows(IllegalArgumentException.class, () -> ImageDiff.compare(image, image, -1));
    assertThrows(IllegalArgumentException.class, () -> ImageDiff.compare(image, image, 256));
  }
}
