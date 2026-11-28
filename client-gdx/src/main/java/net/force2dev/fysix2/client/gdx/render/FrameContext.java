package net.force2dev.fysix2.client.gdx.render;

import java.util.List;

/**
 * What every stage needs to know about the frame being drawn.
 *
 * @param width width of the render target in pixels
 * @param height height of the render target in pixels
 * @param rings the shockwave fronts to distort the image with, at most {@link #MAX_RINGS}
 */
public record FrameContext(int width, int height, List<Ring> rings) {

  /** Largest number of simultaneous fronts the distortion stage draws (FX_R14.04). */
  public static final int MAX_RINGS = 8;

  /** Copies the list and rejects more fronts than the shader has room for. */
  public FrameContext {
    if (width <= 0 || height <= 0) {
      throw new IllegalArgumentException("size must be positive: " + width + "x" + height);
    }
    rings = List.copyOf(rings);
    if (rings.size() > MAX_RINGS) {
      throw new IllegalArgumentException("at most " + MAX_RINGS + " rings, got " + rings.size());
    }
  }
}
