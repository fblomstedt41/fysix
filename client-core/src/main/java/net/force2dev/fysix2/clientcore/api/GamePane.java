package net.force2dev.fysix2.clientcore.api;

import java.util.List;

/**
 * A part of the screen with a camera of its own: the whole screen when all ships fit in one view,
 * one part per player when the screen is split (FX_R08.12). Coordinates are in screen pixels with
 * the origin at the lower left corner.
 *
 * @param x left edge
 * @param y lower edge
 * @param width width
 * @param height height
 * @param scene what to draw of the world, in the pane's own pixels
 * @param rings the explosion fronts to bend the pane's image with
 * @param lights the sources of light that light up the pane's world, strongest first (FX_R14.12)
 * @param glow how the pane's lines glow (FX_R14.12)
 * @param colours the colours the pane is drawn in, for the player's colour vision (FX_R16.10)
 * @param overlay interface shapes drawn after the distortion, in the pane's own pixels: the radar
 *     and the arrows at the edge (FX_R08.14)
 * @param hud the heads-up display of the players shown in the pane: what it says
 * @param display the heads-up display as the logic composed it in the cockpit look, its panels,
 *     dials and texts, in the pane's own pixels (docs/adr/0126): its shapes are drawn before the
 *     overlay, so that the radar and the arrows stand over its grounds, and its texts after
 */
public record GamePane(
    int x,
    int y,
    int width,
    int height,
    DrawList scene,
    List<Ring> rings,
    List<Light> lights,
    Glow glow,
    ColourVision colours,
    DrawList overlay,
    List<HudBlock> hud,
    InterfaceDrawing display) {

  /** Copies the lists. */
  public GamePane {
    rings = List.copyOf(rings);
    lights = List.copyOf(lights);
    hud = List.copyOf(hud);
  }

  /**
   * What the render chain needs to draw the pane's world: its size, fronts, lights, glow and
   * colours for the player's colour vision.
   *
   * @return the frame
   */
  public FrameContext frame() {
    return new FrameContext(width, height, rings, lights, glow, colours);
  }
}
