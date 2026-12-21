package net.force2dev.fysix2.clientcore.api;

/**
 * A control of a standard gamepad, named as on an Xbox pad (libGDX's {@code ControllerMapping}).
 * Which action each one drives is the input mapper's (FX_R02.06, docs/adr/0095).
 */
public enum PadControl {
  /** The left stick, tilted: steering, and steps in the menus. */
  LEFT_STICK,
  /** The left stick pressed in, a button. */
  LEFT_STICK_PRESS,
  /** The right trigger, pulled: the throttle without steps. */
  RIGHT_TRIGGER,
  /** The left trigger, pulled past half. */
  LEFT_TRIGGER,
  /** The A button, the lower of the four face buttons. */
  A,
  /** The B button, the right face button. */
  B,
  /** The X button, the left face button. */
  X,
  /** The Y button, the upper face button. */
  Y,
  /** The left bumper, the button above the left trigger. */
  LEFT_BUMPER,
  /** The right bumper, the button above the right trigger. */
  RIGHT_BUMPER,
  /** The Back or Select button, left of the middle. */
  BACK,
  /** The Start button, right of the middle. */
  START,
  /** The d-pad pressed up. */
  DPAD_UP,
  /** The d-pad pressed down. */
  DPAD_DOWN,
  /** The d-pad pressed left. */
  DPAD_LEFT,
  /** The d-pad pressed right. */
  DPAD_RIGHT
}
