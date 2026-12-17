package net.force2dev.fysix2.clientcore.api;

/**
 * What a player can do in a match, whichever key or button does it (FX_R02.05). The menus name each
 * action in the language in force, from the interface's text files (FX_R16.09).
 */
public enum Action {
  /** Rotate counter-clockwise. */
  TURN_LEFT,
  /** Rotate clockwise. */
  TURN_RIGHT,
  /** Run the engine. */
  THRUST,
  /** Turn the nose against the direction of travel while held (FX_R02.15). */
  RETRO,
  /** Fire the primary weapon. */
  FIRE,
  /** Use the ability: afterburner or brake. */
  ABILITY,
  /** Fire the weapon in the second mount, such as the bomb (FX_R06.04.07). */
  SECONDARY,
  /** Hook a cargo or another ship with the tether, or let go of it (FX_R06.04.08). */
  TETHER,
  /** Push the ship to its left with its side thrusters, for a class that has them (FX_R03.14). */
  SIDE_LEFT,
  /** Push the ship to its right with its side thrusters, for a class that has them (FX_R03.14). */
  SIDE_RIGHT,
  /** Zoom all the way out while held (FX_R08.11). */
  ZOOM_FULL,
  /** Zoom in while held. */
  ZOOM_IN,
  /** Zoom out while held. */
  ZOOM_OUT,
  /** Show the map of the whole level while held (FX_R16.08). */
  MAP
}
