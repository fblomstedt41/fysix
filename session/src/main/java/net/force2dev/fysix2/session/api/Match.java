package net.force2dev.fysix2.session.api;

import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.sim.api.Command;
import net.force2dev.fysix2.sim.api.EventSink;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.SimConstants;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.sim.api.TickInput;
import net.force2dev.fysix2.sim.api.WorldView;

/**
 * Drives a simulation at its fixed pace of 120 steps per second, whatever the frame rate of the
 * program showing it (FX_R04.01).
 *
 * <p>The caller reports how much real time has passed; the match takes as many whole steps as that
 * time holds, at most {@link #MAX_STEPS_PER_ADVANCE}, and keeps the remainder for next time. It
 * never reads a clock itself.
 */
public final class Match {

  /** Most steps taken in one call; beyond this the game slows down instead of freezing. */
  public static final int MAX_STEPS_PER_ADVANCE = 8;

  /** Is told the input of every step, for recording. */
  @FunctionalInterface
  public interface InputListener {

    /**
     * Called after each step the simulation has taken.
     *
     * @param input the input of the step
     */
    void stepped(TickInput input);
  }

  private final Simulation simulation;
  private final List<InputSource> sources;
  private final List<Command> pending = new ArrayList<>();
  private final List<InputListener> listeners = new ArrayList<>();
  private double unspent;

  /**
   * Creates a match.
   *
   * @param simulation the simulation to drive
   * @param sources one input source per player slot, in slot order
   */
  public Match(Simulation simulation, List<InputSource> sources) {
    if (sources.size() != simulation.view().shipCount()) {
      throw new IllegalArgumentException(
          "need one input source per player slot: "
              + simulation.view().shipCount()
              + " slots, "
              + sources.size()
              + " sources");
    }
    this.simulation = simulation;
    this.sources = List.copyOf(sources);
  }

  /**
   * Queues a command for the next step.
   *
   * @param command the command
   */
  public void submit(Command command) {
    pending.add(command);
  }

  /**
   * Registers a listener that is told the input of every step.
   *
   * @param listener the listener
   */
  public void addInputListener(InputListener listener) {
    listeners.add(listener);
  }

  /**
   * Lets real time pass.
   *
   * @param seconds real time since the last call; negative values count as zero
   * @param events receives the events of the steps taken
   * @return the number of steps taken, 0 to {@link #MAX_STEPS_PER_ADVANCE}
   */
  public int advance(double seconds, EventSink events) {
    if (!Double.isFinite(seconds)) {
      throw new IllegalArgumentException("elapsed time must be a finite number: " + seconds);
    }
    unspent += StrictMath.max(0, seconds);
    int steps = 0;
    while (unspent >= SimConstants.TICK_SECONDS && steps < MAX_STEPS_PER_ADVANCE) {
      step(events);
      unspent -= SimConstants.TICK_SECONDS;
      steps++;
    }
    if (steps == MAX_STEPS_PER_ADVANCE && unspent >= SimConstants.TICK_SECONDS) {
      // The program cannot keep up. Drop the backlog so the game slows down rather than trying
      // to catch up forever.
      unspent = 0;
    }
    return steps;
  }

  /**
   * Takes exactly one step, regardless of time.
   *
   * @param events receives the events of the step
   */
  public void step(EventSink events) {
    long tick = simulation.tick();
    List<PlayerInput> inputs = new ArrayList<>(sources.size());
    for (InputSource source : sources) {
      inputs.add(source.inputFor(tick, simulation.view()));
    }
    TickInput input = new TickInput(tick, inputs, pending);
    pending.clear();
    try {
      simulation.step(input, events);
    } finally {
      // A step the simulation took is part of the match, also when the receiver of its events
      // failed; a step it refused is not.
      if (simulation.tick() == tick + 1) {
        for (InputListener listener : listeners) {
          listener.stepped(input);
        }
      }
    }
  }

  /**
   * How far real time has come into the next step, for drawing between steps.
   *
   * @return 0 just after a step, approaching 1 just before the next
   */
  public double alpha() {
    return StrictMath.min(1.0, unspent / SimConstants.TICK_SECONDS);
  }

  /**
   * The read-only view of the world being simulated.
   *
   * @return the view
   */
  public WorldView view() {
    return simulation.view();
  }

  /**
   * The number of steps taken.
   *
   * @return the step counter of the simulation
   */
  public long tick() {
    return simulation.tick();
  }

  /**
   * The simulation's checksum of its state, for recordings and comparisons.
   *
   * @return the checksum
   */
  public long stateHash() {
    return simulation.stateHash();
  }
}
