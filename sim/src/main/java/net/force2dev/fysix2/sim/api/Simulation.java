package net.force2dev.fysix2.sim.api;

/**
 * The game world and its rules, advanced one fixed step at a time.
 *
 * <p>Given the same start state and the same sequence of {@link TickInput}, two instances produce
 * exactly the same states and events on every supported platform (FX_R04.03). A simulation is used
 * from one thread.
 */
public interface Simulation {

  /**
   * Advances the world by one step of {@link SimConstants#TICK_SECONDS}.
   *
   * <p>Events are handed to {@code out} during the call, in the order they happen. The sink must
   * not call back into the simulation. Events are immutable and may be kept.
   *
   * @param input controls and commands for this step
   * @param out receives the events of the step
   * @throws IllegalArgumentException when {@code input.tick()} is not {@link #tick()}, when the
   *     number of player inputs is not the number of player slots, or when a command names a tuning
   *     value that does not exist. The world is unchanged in that case.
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
   * A checksum of the complete game state, used to prove that two runs are identical. For the same
   * inputs it is the same on every supported platform.
   *
   * @return a value that differs, with overwhelming probability, whenever the states differ
   */
  long stateHash();
}
