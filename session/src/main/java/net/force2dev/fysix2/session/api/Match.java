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
  private final List<EventSink> eventListeners = new ArrayList<>();
  private double unspent;
  private boolean paused;
  private double speed = 1.0;
  private double slowdown = 1.0;

  /** The slowest and fastest game speed a rule set may ask for (FX_R09.15). */
  public static final double MIN_SPEED = 0.5;

  /** See {@link #MIN_SPEED}. */
  public static final double MAX_SPEED = 1.5;

  /**
   * Creates a match.
   *
   * @param simulation the simulation to drive
   * @param sources one input source per slot of the simulation, in slot order: the players', and
   *     after them one for each slot of the ships the computer flies (docs/adr/0065)
   */
  public Match(Simulation simulation, List<InputSource> sources) {
    if (sources.size() != simulation.view().shipCount()) {
      throw new IllegalArgumentException(
          "need one input source per slot: "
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
   * Registers a listener that is told every event, after the receiver given to {@link #advance} or
   * {@link #step}. Statistics listen here.
   *
   * @param listener the listener
   */
  public void addEventListener(EventSink listener) {
    eventListeners.add(listener);
  }

  /**
   * Stops or resumes the game. While paused no time passes in the game: no step is taken and no
   * time is saved up for later (FX_R02.13).
   *
   * @param paused true to pause
   */
  public void setPaused(boolean paused) {
    this.paused = paused;
  }

  /**
   * Tells whether the game is paused.
   *
   * @return true while paused
   */
  public boolean paused() {
    return paused;
  }

  /**
   * Sets how fast the game runs against real time (FX_R09.15). The steps stay the same; only how
   * many are taken per second of real time changes, so the course of the game does not depend on
   * it.
   *
   * @param speed 0.5 to 1.5; 1 is real time
   * @throws IllegalArgumentException outside that range
   */
  public void setSpeed(double speed) {
    if (!(speed >= MIN_SPEED && speed <= MAX_SPEED)) {
      throw new IllegalArgumentException("the game speed must be 0.5 to 1.5: " + speed);
    }
    this.speed = speed;
  }

  /** The slowest a short slowdown may make the game, as a share of its speed (FX_R14.18). */
  public static final double LEAST_SLOWDOWN = 0.1;

  /**
   * Slows the game down for a moment on top of its speed, such as at a huge explosion in a game of
   * one player (FX_R14.18). As with {@link #setSpeed}, the steps stay the same and only how many
   * are taken per second of real time changes, so the course of the game, and its recording, do not
   * depend on it. The caller sets it each frame and sets it back to 1 when the moment is over.
   *
   * @param share {@link #LEAST_SLOWDOWN} to 1 of the game's speed; 1 for none
   * @throws IllegalArgumentException outside that range
   */
  public void setSlowdown(double share) {
    if (!(share >= LEAST_SLOWDOWN && share <= 1)) {
      throw new IllegalArgumentException("a slowdown must be 0.1 to 1 of the speed: " + share);
    }
    this.slowdown = share;
  }

  /**
   * Lets real time pass. Nothing happens while the game is paused.
   *
   * @param seconds real time since the last call; negative values count as zero
   * @param events receives the events of the steps taken
   * @return the number of steps taken, 0 to {@link #MAX_STEPS_PER_ADVANCE}
   */
  public int advance(double seconds, EventSink events) {
    if (!Double.isFinite(seconds)) {
      throw new IllegalArgumentException("elapsed time must be a finite number: " + seconds);
    }
    if (paused) {
      return 0;
    }
    unspent += StrictMath.max(0, seconds) * speed * slowdown;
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
    EventSink all =
        eventListeners.isEmpty()
            ? events
            : event -> {
              try {
                events.accept(event);
              } finally {
                for (EventSink listener : eventListeners) {
                  listener.accept(event);
                }
              }
            };
    try {
      simulation.step(input, all);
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
