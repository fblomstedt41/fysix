package net.force2dev.fysix2.clientcore.api;

import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;

/**
 * What a gamepad says right now: its stick, its triggers and the buttons held. The window program
 * reads the device and fills this in; the input mapper decides what each control does (FX_R02.06,
 * docs/adr/0095).
 *
 * @param stickX the left stick to the right, -1 to 1
 * @param stickY the left stick upward, -1 to 1
 * @param leftTrigger the left trigger, 0 (released) to 1 (pulled all the way)
 * @param rightTrigger the right trigger, 0 to 1, without steps (FX_R02.04)
 * @param buttons the buttons held down; never {@link PadControl#LEFT_STICK}, {@link
 *     PadControl#LEFT_TRIGGER} or {@link PadControl#RIGHT_TRIGGER}, which the numbers give
 */
public record GamepadState(
    float stickX, float stickY, float leftTrigger, float rightTrigger, Set<PadControl> buttons) {

  /** Nothing touched. */
  public static final GamepadState IDLE =
      new GamepadState(0f, 0f, 0f, 0f, EnumSet.noneOf(PadControl.class));

  /**
   * Checks the state and keeps an unchangeable copy of the buttons.
   *
   * @throws IllegalArgumentException when the buttons name the stick or a trigger
   */
  public GamepadState {
    Set<PadControl> held = EnumSet.noneOf(PadControl.class);
    held.addAll(buttons);
    for (PadControl analogue :
        EnumSet.of(PadControl.LEFT_STICK, PadControl.LEFT_TRIGGER, PadControl.RIGHT_TRIGGER)) {
      if (held.contains(analogue)) {
        throw new IllegalArgumentException(analogue + " is given by a number, not as a button");
      }
    }
    buttons = Collections.unmodifiableSet(held);
  }
}
