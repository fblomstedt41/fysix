package net.force2dev.fysix2.client.gdx.input;

import com.badlogic.gdx.controllers.Controller;
import com.badlogic.gdx.controllers.ControllerMapping;
import com.badlogic.gdx.controllers.Controllers;
import com.badlogic.gdx.utils.Array;
import net.force2dev.fysix2.clientcore.api.GamepadState;
import net.force2dev.fysix2.clientcore.api.InputMapper;

/**
 * Reads up to four gamepads into the game's terms each frame (FX_R02.04, FX_R02.06): the left stick
 * steers, the right trigger is the throttle without steps, A fires and chooses, B is the ability, Y
 * zooms out fully, Start goes back and pauses.
 */
public final class GdxGamepads {

  /** The right trigger's axis, as SDL numbers the axes of a standard gamepad. */
  private static final int RIGHT_TRIGGER = 5;

  private GdxGamepads() {}

  /**
   * Reports every connected gamepad to the input mapper; gamepad 1 is the first connected.
   *
   * @param input the mapper
   */
  public static void read(InputMapper input) {
    Array<Controller> controllers = Controllers.getControllers();
    for (int pad = 0; pad < InputMapper.PLAYERS; pad++) {
      if (pad >= controllers.size) {
        input.gamepad(pad + 1, GamepadState.IDLE);
        continue;
      }
      Controller controller = controllers.get(pad);
      ControllerMapping map = controller.getMapping();
      float trigger = controller.getAxis(RIGHT_TRIGGER);
      float throttle = Math.max(trigger, controller.getButton(map.buttonR2) ? 1f : 0f);
      input.gamepad(
          pad + 1,
          new GamepadState(
              controller.getAxis(map.axisLeftX),
              -controller.getAxis(map.axisLeftY),
              Math.max(0f, Math.min(1f, throttle)),
              controller.getButton(map.buttonA) || controller.getButton(map.buttonR1),
              controller.getButton(map.buttonB) || controller.getButton(map.buttonL1),
              controller.getButton(map.buttonY),
              controller.getButton(map.buttonA),
              controller.getButton(map.buttonStart) || controller.getButton(map.buttonBack)));
    }
  }
}
