package net.force2dev.fysix2.session.api;

import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.WorldView;

/**
 * Where the controls of one player slot come from: a person at the keyboard, a bot or a remote
 * player. They all reach the simulation the same way. (A recording is not an input source: it also
 * carries commands, and is played back by {@link Playback} straight into the simulation.)
 */
@FunctionalInterface
public interface InputSource {

  /**
   * Gives the controls for one step. Called exactly once for every step and player slot, in step
   * order, just before the step is taken.
   *
   * @param tick the step the controls are for
   * @param view the world as it is before the step
   * @return the controls
   */
  PlayerInput inputFor(long tick, WorldView view);
}
