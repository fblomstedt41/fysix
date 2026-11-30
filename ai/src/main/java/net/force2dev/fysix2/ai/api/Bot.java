package net.force2dev.fysix2.ai.api;

import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.WorldView;

/**
 * A computer player: decides the controls of one ship from what it sees of the world. A bot may
 * remember what it decided before, so each slot has a bot of its own, and it is asked once for
 * every step, from the first, as {@code InputSource} promises; then the same course of the game
 * always gives the same controls.
 */
@FunctionalInterface
public interface Bot {

  /**
   * Decides the controls for the next step.
   *
   * @param view the world as it is before the step
   * @param slot the slot of the ship the bot flies
   * @return the controls
   */
  PlayerInput decide(WorldView view, int slot);
}
