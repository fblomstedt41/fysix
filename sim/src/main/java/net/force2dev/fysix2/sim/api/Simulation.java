package net.force2dev.fysix2.sim.api;

/**
 * The game world and its rules, advanced one fixed step at a time.
 *
 * <p>Given the same start state and the same sequence of {@link TickInput}, two instances produce
 * exactly the same states and events on every supported platform (FX_R04.03).
 */
public interface Simulation {

  /**
   * Advances the world by one step of {@link SimConstants#TICK_SECONDS}.
   *
   * @param input controls and commands for this step; its tick must equal {@link #tick()}
   * @param out receives the events of the step, in order
   */
  void step(TickInput input, EventSink out);

  /**
   * Gives read-only access to the current state.
   *
   * @return a view that stays valid and reflects each new step
   */
  WorldView view();

  /**
   * The number of steps taken so far.
   *
   * @return 0 for a fresh simulation
   */
  long tick();

  /**
   * A checksum of the complete game state, used to prove that two runs are identical.
   *
   * @return a value that differs, with overwhelming probability, whenever the states differ
   */
  long stateHash();
}
