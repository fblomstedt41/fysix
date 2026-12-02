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
   * <p>The step is completed first; then its events are handed to {@code out}, in the order they
   * happened (FX_R18.19). When the sink is called the world is already at the next tick, and {@link
   * SimEvent#tick()} tells in which step the event happened. The sink may read the view but cannot
   * step the simulation. If the sink throws, the step still stands and the remaining events of that
   * step are lost. Events are immutable and may be kept.
   *
   * @param input controls and commands for this step
   * @param out receives the events of the step
   * @throws IllegalArgumentException when {@code input.tick()} is not {@link #tick()}, when the
   *     number of inputs is not the number of slots, the players' and the computer's, or when a
   *     command names a tuning value that does not exist or gives it a value the simulation has no
   *     meaning for. The world is unchanged in that case.
   * @throws IllegalStateException when called from the sink of a step in progress
   */
  void step(TickInput input, EventSink out);

  /**
   * Gives read-only access to the current state.
   *
   * @return a view that stays valid and reflects each new step; it is not the simulation and cannot
   *     be used to change it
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
