package net.force2dev.fysix2.clientcore.api;

import java.util.List;

/**
 * One player's lines of the heads-up display (FX_R16.01), in the player's colour.
 *
 * @param colour the player's colour
 * @param lines the lines, top to bottom
 * @param corner where in the pane: 0 upper left, 1 upper right, 2 lower left, 3 lower right
 */
public record HudBlock(Palette colour, List<String> lines, int corner) {

  /** Copies the list. */
  public HudBlock {
    lines = List.copyOf(lines);
  }
}
