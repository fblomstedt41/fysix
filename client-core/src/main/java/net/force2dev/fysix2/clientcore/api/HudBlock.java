package net.force2dev.fysix2.clientcore.api;

import java.util.List;

/**
 * One player's lines of the heads-up display (FX_R16.01): the first names the player and is in the
 * player's colour, the rest are in white (docs/adr/0100).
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

  /**
   * The colour of one line: the first, which names the player, in the player's colour; the rest,
   * the player's numbers, in white, so that they read alike on any ground and for any colour vision
   * (docs/adr/0100).
   *
   * @param line 0 for the top line
   * @return the colour
   */
  public Palette lineColour(int line) {
    return line == 0 ? colour : Palette.WHITE;
  }
}
