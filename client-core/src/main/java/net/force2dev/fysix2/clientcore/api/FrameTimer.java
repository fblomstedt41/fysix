package net.force2dev.fysix2.clientcore.api;

import java.util.function.LongSupplier;

/**
 * Measures how long a recurring piece of work takes, as a smoothed mean, with a clock given by the
 * caller. The window program measures the drawing of each frame with it (FX_R18.16).
 */
public final class FrameTimer {

  /** How much of each new measurement goes into the mean. */
  private static final double WEIGHT = 0.05;

  private final LongSupplier nanoClock;
  private long began;
  private boolean running;
  private boolean measured;
  private double meanMillis;

  /**
   * Creates a timer.
   *
   * @param nanoClock a clock in nanoseconds
   */
  public FrameTimer(LongSupplier nanoClock) {
    this.nanoClock = nanoClock;
  }

  /** Marks the beginning of the work. */
  public void begin() {
    began = nanoClock.getAsLong();
    running = true;
  }

  /**
   * Marks the end of the work begun with {@link #begin()}.
   *
   * @throws IllegalStateException when nothing was begun
   */
  public void end() {
    if (!running) {
      throw new IllegalStateException("end without begin");
    }
    running = false;
    double millis = (nanoClock.getAsLong() - began) / 1_000_000.0;
    // The first measurement is the mean; later ones move it a little at a time.
    meanMillis = measured ? meanMillis + (millis - meanMillis) * WEIGHT : millis;
    measured = true;
  }

  /**
   * The smoothed mean of the measurements so far.
   *
   * @return milliseconds; 0 before the first measurement
   */
  public double meanMillis() {
    return meanMillis;
  }
}
