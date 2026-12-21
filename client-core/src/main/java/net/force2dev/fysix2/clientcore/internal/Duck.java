package net.force2dev.fysix2.clientcore.internal;

/**
 * How far the rest of the sound is lowered after a pressure wave has passed the camera (FX_R15.05):
 * down over an attack, held, and back over a release, as deep as the strongest wave of the moment.
 * Time is the caller's.
 */
public final class Duck {

  private final double attack;
  private final double hold;
  private final double release;

  /** The strength of the wave being ducked under, 0 to 1. */
  private double strength;

  /** Seconds since it began, counted from where the attack would have started. */
  private double age = Double.MAX_VALUE;

  /**
   * Creates a duck that is up: nothing lowered.
   *
   * @param attack seconds to go down
   * @param hold seconds to stay down
   * @param release seconds to come back
   */
  public Duck(double attack, double hold, double release) {
    this.attack = attack;
    this.hold = hold;
    this.release = release;
  }

  /**
   * A wave passes. A wave stronger than the duck is now goes down from where it is, without a jump;
   * a weaker one changes nothing.
   *
   * @param strength the wave's strength where it passes, 0 to 1
   */
  public void trigger(double strength) {
    double now = level();
    if (strength > now) {
      this.strength = strength;
      age = attack * now / strength;
    }
  }

  /**
   * Lets time pass.
   *
   * @param seconds the time since the previous frame
   */
  public void pass(double seconds) {
    if (age < Double.MAX_VALUE) {
      age += seconds;
    }
  }

  /**
   * How far down the rest of the sound is now.
   *
   * @return 0 for not at all, up to the strength of the wave
   */
  public double level() {
    if (age < attack) {
      return strength * age / attack;
    }
    if (age <= attack + hold) {
      return strength;
    }
    if (age < attack + hold + release) {
      return strength * (1 - (age - attack - hold) / release);
    }
    return 0;
  }
}
