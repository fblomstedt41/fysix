package net.force2dev.fysix2.clientcore.api;

import java.util.EnumSet;
import java.util.Set;
import net.force2dev.fysix2.session.api.InputSource;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.ShipState;
import net.force2dev.fysix2.sim.api.WorldView;

/**
 * Which controls are held right now, and which were pressed since last asked.
 *
 * <p>Flying controls act for as long as they are held. One-off controls such as the panel keys act
 * once per press, however long the key is held (FX_R02.14).
 */
public final class Controls implements InputSource {

  /** Below this speed there is no direction of travel to turn against. */
  private static final double SLOWEST_RETRO = 1.0;

  private final Set<Control> held = EnumSet.noneOf(Control.class);
  private final Set<Control> pressed = EnumSet.noneOf(Control.class);

  /** Creates controls with nothing held. */
  public Controls() {}

  /**
   * Reports that a control went down or up.
   *
   * @param control the control
   * @param down true when pressed, false when released
   */
  public void set(Control control, boolean down) {
    if (down) {
      if (held.add(control)) {
        pressed.add(control);
      }
    } else {
      held.remove(control);
    }
  }

  /**
   * Tells whether a control is held.
   *
   * @param control the control
   * @return true while it is down
   */
  public boolean isHeld(Control control) {
    return held.contains(control);
  }

  /**
   * Tells whether a control has been pressed since this was last asked about it. Asking clears the
   * answer, so one press is reported once.
   *
   * @param control the control
   * @return true once per press
   */
  public boolean takePress(Control control) {
    return pressed.remove(control);
  }

  /**
   * The flying controls as the simulation wants them. Left and right together cancel out. Holding
   * the retro control points the ship against its direction of travel in the world, unless a turn
   * key is held (FX_R02.15).
   */
  @Override
  public PlayerInput inputFor(long tick, WorldView view) {
    float turn = (isHeld(Control.TURN_RIGHT) ? 1f : 0f) - (isHeld(Control.TURN_LEFT) ? 1f : 0f);
    float aim = Float.NaN;
    if (isHeld(Control.RETRO) && view != null && turn == 0f) {
      ShipState ship = view.ship(0);
      if (ship.speed() > SLOWEST_RETRO) {
        aim = (float) Math.atan2(-ship.velocityY(), -ship.velocityX());
      }
    }
    return new PlayerInput(turn, isHeld(Control.THRUST) ? 1f : 0f, 0, aim);
  }
}
