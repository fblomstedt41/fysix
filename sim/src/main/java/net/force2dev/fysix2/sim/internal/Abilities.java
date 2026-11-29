package net.force2dev.fysix2.sim.internal;

import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.SimConstants;

/**
 * The ability button: the afterburner gives a short burst at a multiple of the engine's force and
 * draws fuel while it burns (FX_R06.04.09); the brake pushes against the direction of travel
 * without turning the ship (FX_R06.04.10).
 */
final class Abilities {

  private static final double DT = SimConstants.TICK_SECONDS;

  private final Ships ships;
  private final Rules rules;
  private final Tuning tuning;

  Abilities(Ships ships, Rules rules, Tuning tuning) {
    this.ships = ships;
    this.rules = rules;
    this.tuning = tuning;
  }

  /**
   * Reads the button for this step. A burst starts on a new press, when none is burning and there
   * is fuel; it then burns for its time whatever the button does, and draws its fuel.
   */
  void use(int i, PlayerInput input) {
    boolean held = input.isHeld(PlayerInput.BUTTON_ABILITY);
    boolean pressed = held && !ships.abilityHeld[i];
    ships.abilityHeld[i] = held;
    ships.braking[i] = false;
    switch (ships.ability[i]) {
      case AFTERBURNER -> {
        if (pressed && ships.burst[i] == 0 && (!rules.fuel || ships.fuel[i] > 0)) {
          ships.burst[i] =
              (int) StrictMath.round(tuning.afterburnerTime * SimConstants.TICKS_PER_SECOND);
        }
        if (ships.burst[i] > 0 && rules.fuel) {
          ships.fuel[i] = StrictMath.max(0, ships.fuel[i] - tuning.afterburnerFuelRate * DT);
        }
      }
      case BRAKE -> ships.braking[i] = held;
      case NONE -> {}
    }
  }

  /** The engine's push this step as a share of its full force: the burst's multiple, or the gas. */
  double thrustShare(int i) {
    return ships.burst[i] > 0 ? tuning.afterburnerFactor : ships.thrust[i];
  }

  /** Counts the burst down after the step it burned in; an empty tank ends it. */
  void afterStep(int i) {
    if (ships.burst[i] > 0) {
      ships.burst[i]--;
      if (rules.fuel && ships.fuel[i] <= 0) {
        ships.burst[i] = 0;
      }
    }
  }

  /**
   * Adds the brake's push to a push for the step: the engine's force straight against the velocity,
   * never more than it takes to stop.
   */
  void brake(int i, double[] velocity, double[] push) {
    if (!ships.braking[i]) {
      return;
    }
    double speed = StrictMath.sqrt(velocity[0] * velocity[0] + velocity[1] * velocity[1]);
    if (speed == 0) {
      return;
    }
    double change = StrictMath.min(ships.acceleration(i, tuning) * DT, speed);
    push[0] -= velocity[0] / speed * change;
    push[1] -= velocity[1] / speed * change;
  }
}
