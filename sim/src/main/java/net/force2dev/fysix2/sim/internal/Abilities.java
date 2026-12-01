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
  private final Tuning tuning;

  /**
   * Whether the engine and the afterburner burn fuel: when the rules use fuel and the level's fuel
   * is not unlimited (FX_R03.09, FX_R03.15).
   */
  private final boolean burns;

  Abilities(Ships ships, Rules rules, Tuning tuning, boolean unlimitedFuel) {
    this.ships = ships;
    this.tuning = tuning;
    this.burns = rules.fuel && !unlimitedFuel;
  }

  /** Tells whether a ship's tank is empty in a match where fuel is burnt: its engine is dead. */
  boolean dry(int i) {
    return burns && ships.fuel[i] <= 0;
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
        if (pressed && ships.burst[i] == 0 && !dry(i)) {
          ships.burst[i] =
              (int) StrictMath.round(tuning.afterburnerTime * SimConstants.TICKS_PER_SECOND);
        }
        if (ships.burst[i] > 0 && burns) {
          ships.fuel[i] = StrictMath.max(0, ships.fuel[i] - tuning.afterburnerFuelRate * DT);
        }
      }
      case BRAKE -> ships.braking[i] = held && !dry(i);
      case NONE -> {}
    }
    if (dry(i)) {
      // A dead engine gives no gas, and its exhaust is gone too.
      ships.thrust[i] = 0;
    }
    // The engine burns fuel by its push, and the brake is the engine pushing the other way.
    if (burns && ships.burst[i] == 0) {
      double share = ships.thrust[i] + (ships.braking[i] ? 1 : 0);
      ships.fuel[i] = StrictMath.max(0, ships.fuel[i] - tuning.fuelEngineRate * share * DT);
    }
  }

  /** The engine's push this step as a share of its full force: the burst's multiple, or the gas. */
  double thrustShare(int i) {
    if (ships.burst[i] > 0) {
      return tuning.afterburnerFactor;
    }
    return dry(i) ? 0 : ships.thrust[i];
  }

  /** Counts the burst down after the step it burned in; an empty tank ends it. */
  void afterStep(int i) {
    if (ships.burst[i] > 0) {
      ships.burst[i]--;
      if (dry(i)) {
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
