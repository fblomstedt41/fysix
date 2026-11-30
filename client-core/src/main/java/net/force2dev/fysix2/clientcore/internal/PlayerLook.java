package net.force2dev.fysix2.clientcore.internal;

import java.util.List;
import net.force2dev.fysix2.clientcore.api.Palette;

/**
 * How the players are told apart: by colour and by shape (FX_R14.19). The colours are four of the
 * game's eight; each player's ship also carries a mark of its own, so that colour alone never has
 * to tell them apart.
 */
final class PlayerLook {

  /** The colours of player 1 to 4. */
  static final List<Palette> COLOURS =
      List.of(Palette.SHIP, Palette.FLAME, Palette.LIGHT, Palette.EMBER);

  /** The marks, in the ship's own coordinates (e, nose along x): none, a dot, a bar, a tail. */
  enum Mark {
    NONE,
    DOT,
    BAR,
    TAIL
  }

  static final List<Mark> MARKS = List.of(Mark.NONE, Mark.DOT, Mark.BAR, Mark.TAIL);

  private PlayerLook() {}
}
