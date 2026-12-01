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
 * @param overlay interface shapes drawn after the distortion, in the pane's own pixels: the radar
 *     and the arrows at the edge (FX_R08.14)
 * @param hud the heads-up display of the players shown in the pane
 */
public record GamePane(
    int x,
    int y,
    int width,
    int height,
    DrawList scene,
    List<Ring> rings,
    DrawList overlay,
    List<HudBlock> hud) {

  /** Copies the lists. */
  public GamePane {
    rings = List.copyOf(rings);
    hud = List.copyOf(hud);
  }
}
