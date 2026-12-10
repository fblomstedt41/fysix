package net.force2dev.fysix2.clientcore.api;

import java.util.List;

/**
 * What every stage needs to know about the frame being drawn.
 *
 * @param width width of the render target in pixels
 * @param height height of the render target in pixels
 * @param rings the shockwave fronts to distort the image with, at most {@link #MAX_RINGS}
 * @param lights the sources of light that light up the world (FX_R14.12), at most {@link
 *     #MAX_LIGHTS}, strongest first
 * @param glow how the lines glow (FX_R14.12)
 * @param colours the colours to draw in, for the player's colour vision (FX_R16.10)
 */
public record FrameContext(
    int width, int height, List<Ring> rings, List<Light> lights, Glow glow, ColourVision colours) {

  /** Largest number of simultaneous fronts the distortion stage draws (FX_R14.04). */
  public static final int MAX_RINGS = 8;

  /** Largest number of sources of light the light stage draws (FX_R14.12). */
  public static final int MAX_LIGHTS = 16;

  /** Copies the lists and rejects more fronts or lights than the shaders have room for. */
  public FrameContext {
    if (width <= 0 || height <= 0) {
      throw new IllegalArgumentException("size must be positive: " + width + "x" + height);
    }
    rings = List.copyOf(rings);
    if (rings.size() > MAX_RINGS) {
      throw new IllegalArgumentException("at most " + MAX_RINGS + " rings, got " + rings.size());
    }
    lights = List.copyOf(lights);
    if (lights.size() > MAX_LIGHTS) {
      throw new IllegalArgumentException("at most " + MAX_LIGHTS + " lights, got " + lights.size());
    }
  }

  /**
   * A frame in style B's own colours.
   *
   * @param width width of the render target in pixels
   * @param height height of the render target in pixels
   * @param rings the shockwave fronts, at most {@link #MAX_RINGS}
   * @param lights the sources of light, at most {@link #MAX_LIGHTS}
   * @param glow how the lines glow
   */
  public FrameContext(int width, int height, List<Ring> rings, List<Light> lights, Glow glow) {
    this(width, height, rings, lights, glow, ColourVision.NORMAL);
  }

  /**
   * A frame with fronts but no light and no glow, in style B's own colours: for tests of a single
   * stage.
   *
   * @param width width of the render target in pixels
   * @param height height of the render target in pixels
   * @param rings the shockwave fronts, at most {@link #MAX_RINGS}
   */
  public FrameContext(int width, int height, List<Ring> rings) {
    this(width, height, rings, List.of(), Glow.NONE, ColourVision.NORMAL);
  }

  /**
   * A frame of the interface, drawn after the chain: no front, light or glow, in the given colours.
   *
   * @param width width of the target in pixels
   * @param height height of the target in pixels
   * @param colours the colours to draw in
   * @return the frame
   */
  public static FrameContext plain(int width, int height, ColourVision colours) {
    return new FrameContext(width, height, List.of(), List.of(), Glow.NONE, colours);
  }
}
