package net.force2dev.fysix2.clientcore.api;

/**
 * What a gamepad says right now, in the game's own terms. The window program reads the device and
 * fills this in.
 *
 * @param stickX the steering stick to the right, -1 to 1
 * @param stickY the steering stick upward, -1 to 1
 * @param throttle the throttle, 0 to 1, without steps (FX_R02.04)
 * @param fire the fire button
 * @param ability the ability button
 * @param zoomFull the button that zooms all the way out while held
 * @param confirm the button that chooses in the menus
 * @param back the button that goes back in the menus or pauses
 */
public record GamepadState(
    float stickX,
    float stickY,
    float throttle,
    boolean fire,
    boolean ability,
    boolean zoomFull,
    boolean confirm,
    boolean back) {

  /** Nothing touched. */
  public static final GamepadState IDLE =
      new GamepadState(0f, 0f, 0f, false, false, false, false, false);
}
