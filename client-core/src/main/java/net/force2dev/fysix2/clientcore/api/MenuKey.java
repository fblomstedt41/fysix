package net.force2dev.fysix2.clientcore.api;

/**
 * The keys that move through the menus. The arrow keys, Enter, Space and Escape always do this,
 * whatever the settings say, so that no setting can lock a player out; each player's own turn,
 * thrust, retro and fire keys and every gamepad do it too.
 */
public enum MenuKey {
  /** The row above. */
  UP,
  /** The row below. */
  DOWN,
  /** The previous choice on the row. */
  LEFT,
  /** The next choice on the row. */
  RIGHT,
  /** Choose. */
  CONFIRM,
  /** Back, or pause during a match (FX_R16.05). */
  BACK
}
