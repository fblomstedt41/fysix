package net.force2dev.fysix2.client.gdx.input;

import com.badlogic.gdx.controllers.Controller;
import com.badlogic.gdx.controllers.ControllerMapping;
import com.badlogic.gdx.controllers.Controllers;
import com.badlogic.gdx.utils.Array;
import java.util.EnumSet;
import java.util.Set;
import net.force2dev.fysix2.clientcore.api.GamepadState;
import net.force2dev.fysix2.clientcore.api.InputMapper;
import net.force2dev.fysix2.clientcore.api.PadControl;

/**
 * Reads up to four gamepads each frame (FX_R02.04, FX_R02.06): the left stick, the two triggers and
 * the buttons, as libGDX's standard mapping names them. What each one does is the input mapper's
 * (docs/adr/0095).
 */
public final class GdxGamepads {

  /** The left trigger's axis, as SDL numbers the axes of a standard gamepad. */
  private static final int LEFT_TRIGGER = 4;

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
      // A pad whose triggers are buttons rather than axes gives them all or nothing.
      float left = Math.max(controller.getAxis(LEFT_TRIGGER), pressed(controller, map.buttonL2));
      float right = Math.max(controller.getAxis(RIGHT_TRIGGER), pressed(controller, map.buttonR2));
      Set<PadControl> buttons = EnumSet.noneOf(PadControl.class);
      held(controller, map.buttonLeftStick, PadControl.LEFT_STICK_PRESS, buttons);
      held(controller, map.buttonA, PadControl.A, buttons);
      held(controller, map.buttonB, PadControl.B, buttons);
      held(controller, map.buttonX, PadControl.X, buttons);
      held(controller, map.buttonY, PadControl.Y, buttons);
      held(controller, map.buttonL1, PadControl.LEFT_BUMPER, buttons);
      held(controller, map.buttonR1, PadControl.RIGHT_BUMPER, buttons);
      held(controller, map.buttonBack, PadControl.BACK, buttons);
      held(controller, map.buttonStart, PadControl.START, buttons);
      held(controller, map.buttonDpadUp, PadControl.DPAD_UP, buttons);
      held(controller, map.buttonDpadDown, PadControl.DPAD_DOWN, buttons);
      held(controller, map.buttonDpadLeft, PadControl.DPAD_LEFT, buttons);
      held(controller, map.buttonDpadRight, PadControl.DPAD_RIGHT, buttons);
      input.gamepad(
          pad + 1,
          new GamepadState(
              controller.getAxis(map.axisLeftX),
              -controller.getAxis(map.axisLeftY),
              Math.max(0f, Math.min(1f, left)),
              Math.max(0f, Math.min(1f, right)),
              buttons));
    }
  }

  private static float pressed(Controller controller, int button) {
    return button != ControllerMapping.UNDEFINED && controller.getButton(button) ? 1f : 0f;
  }

  private static void held(
      Controller controller, int button, PadControl control, Set<PadControl> buttons) {
    if (pressed(controller, button) > 0f) {
      buttons.add(control);
    }
  }
}
