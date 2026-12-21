package net.force2dev.fysix2.sim.api;

/** Receives the events of a simulation step, in the order they happened. */
@FunctionalInterface
public interface EventSink {

  /**
   * Called once per event.
   *
   * @param event the event; never null
   */
  void accept(SimEvent event);
}
