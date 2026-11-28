package net.force2dev.fysix2.testkit;

import java.awt.image.BufferedImage;

/**
 * Compares a rendered image with a reference image, tolerating the small differences that occur
 * between graphics drivers.
 */
public final class ImageDiff {

  private ImageDiff() {}

  /**
   * Outcome of a comparison.
   *
   * @param sameSize whether the two images had the same dimensions
   * @param differingPixels number of pixels where any channel differs by more than the tolerance
   * @param totalPixels number of pixels compared
   * @param maxChannelDifference largest difference seen in any colour channel, 0 to 255
   */
  public record Result(
      boolean sameSize, long differingPixels, long totalPixels, int maxChannelDifference) {

    /**
     * Share of pixels that differ.
     *
     * @return a value from 0 to 1; 1 when the sizes differ
     */
    public double differingFraction() {
      if (!sameSize || totalPixels == 0) {
        return 1.0;
      }
      return (double) differingPixels / (double) totalPixels;
    }

    /**
     * Decides whether the images count as equal.
     *
     * @param maxDifferingFraction largest accepted share of differing pixels, 0 to 1
     * @return true when the sizes match and the share is within the limit
     */
    public boolean matches(double maxDifferingFraction) {
      return sameSize && differingFraction() <= maxDifferingFraction;
    }
  }

  /**
   * Compares two images pixel by pixel.
   *
   * @param actual the image under test
   * @param expected the reference image
   * @param channelTolerance largest per-channel difference (0 to 255) that still counts as equal
   * @return the comparison result
   */
  public static Result compare(BufferedImage actual, BufferedImage expected, int channelTolerance) {
    if (channelTolerance < 0 || channelTolerance > 255) {
      throw new IllegalArgumentException("channelTolerance must be 0..255: " + channelTolerance);
    }
    if (actual.getWidth() != expected.getWidth() || actual.getHeight() != expected.getHeight()) {
      return new Result(false, 0, 0, 255);
    }
    long differing = 0;
    int maxDifference = 0;
    for (int y = 0; y < actual.getHeight(); y++) {
      for (int x = 0; x < actual.getWidth(); x++) {
        int difference = channelDifference(actual.getRGB(x, y), expected.getRGB(x, y));
        maxDifference = Math.max(maxDifference, difference);
        if (difference > channelTolerance) {
          differing++;
        }
      }
    }
    return new Result(
        true, differing, (long) actual.getWidth() * actual.getHeight(), maxDifference);
  }

  private static int channelDifference(int argbA, int argbB) {
    int max = 0;
    for (int shift = 0; shift <= 24; shift += 8) {
      int a = (argbA >>> shift) & 0xFF;
      int b = (argbB >>> shift) & 0xFF;
      max = Math.max(max, Math.abs(a - b));
    }
    return max;
  }
}
