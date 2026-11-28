package net.force2dev.fysix2.clientcore.api;

/** The things a player can ask for in the flight lab, independent of which key asks. */
public enum Control {
  /** Rotate counter-clockwise. */
  TURN_LEFT,
  /** Rotate clockwise. */
  TURN_RIGHT,
  /** Run the engine. */
  THRUST,
  /** Show or hide the developer panel. */
  PANEL_TOGGLE,
  /** Select the previous tuning value. */
  PANEL_UP,
  /** Select the next tuning value. */
  PANEL_DOWN,
  /** Lower the selected tuning value. */
  PANEL_LESS,
  /** Raise the selected tuning value. */
  PANEL_MORE,
  /** Show less of the world, larger; acts for as long as it is held. */
  ZOOM_IN,
  /** Show more of the world, smaller; acts for as long as it is held. */
  ZOOM_OUT,
  /** Put the ship back at the start point. */
  RESTART,
  /** Switch between window and full screen. */
  FULLSCREEN,
  /** Leave. */
  QUIT
}
