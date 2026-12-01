package net.force2dev.fysix2.clientcore.internal;

import java.util.SplittableRandom;
import net.force2dev.fysix2.clientcore.api.Palette;
import net.force2dev.fysix2.sim.api.ShipState;
import net.force2dev.fysix2.sim.api.Vec2;
import net.force2dev.fysix2.sim.api.WorldView;

/**
 * Exhaust, sparks and smoke (level C of chapter 5): they are seen and nothing else. Each is born
 * with the velocity of what made it plus its own, and then moves freely in the gravity field
 * (FX_R05.06).
 *
 * <p>The particles read the world through {@link WorldView} and have no way to change it
 * (FX_R05.15).
 */
public final class Particles {

  /** Smoke is drawn this much fainter than exhaust and sparks of the same age. */
  private static final float SMOKE_STRENGTH = 0.5f;

  private final int capacity;
  private final double[] x;
  private final double[] y;
  private final double[] vx;
  private final double[] vy;
  private final double[] age;
  private final double[] life;

  /** Whether each particle is smoke, which stays grey, and not exhaust or a spark. */
  private final boolean[] smoke;

  private final SplittableRandom random;
  private int count;
  private double owed;

  /**
   * Creates an empty particle store.
   *
   * @param capacity the largest number of particles alive at once
   * @param seed seed for the spread of the exhaust
   */
  public Particles(int capacity, long seed) {
    this.capacity = capacity;
    x = new double[capacity];
    y = new double[capacity];
    vx = new double[capacity];
    vy = new double[capacity];
    age = new double[capacity];
    life = new double[capacity];
    smoke = new boolean[capacity];
    random = new SplittableRandom(seed);
  }

  /**
   * Lets the ship's engine emit exhaust for a while.
   *
   * @param ship the ship
   * @param seconds time passed
   * @param tuning the client's tuning values
   */
  public void emitExhaust(ShipState ship, double seconds, ClientTuning tuning) {
    emitExhaust(ship, ship.thrust(), seconds, tuning);
  }

  /**
   * Emits exhaust behind a ship for a given share of the engine's force, such as 2 while an
   * afterburner burns.
   *
   * @param ship the ship
   * @param thrust the engine's share
   * @param seconds the time to emit for
   * @param tuning the client's values
   */
  public void emitExhaust(ShipState ship, double thrust, double seconds, ClientTuning tuning) {
    owed += thrust * tuning.exhaustRate() * seconds;
    while (owed >= 1.0) {
      owed -= 1.0;
      double spread = Math.toRadians(tuning.exhaustSpread()) * (random.nextDouble() * 2.0 - 1.0);
      double direction = ship.heading() + Math.PI + spread;
      double speed = tuning.exhaustSpeed() * (0.7 + 0.6 * random.nextDouble());
      double nozzle = ship.radius();
      spawn(
          ship.x() + Math.cos(ship.heading() + Math.PI) * nozzle,
          ship.y() + Math.sin(ship.heading() + Math.PI) * nozzle,
          ship.velocityX() + Math.cos(direction) * speed,
          ship.velocityY() + Math.sin(direction) * speed,
          tuning.exhaustLife() * (0.6 + 0.8 * random.nextDouble()),
          false);
    }
  }

  /**
   * Throws out sparks in every direction from a point, as when a ship is destroyed.
   *
   * @param px x of the point
   * @param py y of the point
   * @param pvx the velocity the sparks share, to the right
   * @param pvy the velocity the sparks share, upward
   * @param sparks how many
   * @param speed the fastest spark's speed, in e/s
   * @param lifetime the longest life of a spark, in seconds
   */
  public void emitBurst(
      double px, double py, double pvx, double pvy, int sparks, double speed, double lifetime) {
    emit(px, py, pvx, pvy, sparks, speed, lifetime, false);
  }

  /**
   * Leaves smoke drifting out from a point, as after an explosion (FX_R14.13).
   *
   * @param px x of the point
   * @param py y of the point
   * @param puffs how many
   * @param speed the fastest puff's speed, in e/s
   * @param lifetime the longest life of a puff, in seconds
   */
  public void emitSmoke(double px, double py, int puffs, double speed, double lifetime) {
    emit(px, py, 0, 0, puffs, speed, lifetime, true);
  }

  private void emit(
      double px,
      double py,
      double pvx,
      double pvy,
      int n,
      double speed,
      double lifetime,
      boolean isSmoke) {
    for (int i = 0; i < n; i++) {
      double direction = random.nextDouble() * 2 * Math.PI;
      double fast = speed * (0.2 + 0.8 * random.nextDouble());
      spawn(
          px,
          py,
          pvx + Math.cos(direction) * fast,
          pvy + Math.sin(direction) * fast,
          lifetime * (0.4 + 0.6 * random.nextDouble()),
          isSmoke);
    }
  }

  private void spawn(
      double px, double py, double pvx, double pvy, double lifetime, boolean isSmoke) {
    if (count == capacity) {
      removeOldest();
    }
    x[count] = px;
    y[count] = py;
    vx[count] = pvx;
    vy[count] = pvy;
    age[count] = 0;
    life[count] = lifetime;
    smoke[count] = isSmoke;
    count++;
  }

  /** When the store is full the oldest particle gives way (FX_R05.14). */
  private void removeOldest() {
    int oldest = 0;
    for (int i = 1; i < count; i++) {
      if (age[i] > age[oldest]) {
        oldest = i;
      }
    }
    remove(oldest);
  }

  private void remove(int i) {
    count--;
    x[i] = x[count];
    y[i] = y[count];
    vx[i] = vx[count];
    vy[i] = vy[count];
    age[i] = age[count];
    life[i] = life[count];
    smoke[i] = smoke[count];
  }

  /**
   * Moves every particle and removes those whose time is up or that have reached a body.
   *
   * @param view the world, for its gravity and bodies
   * @param seconds time passed
   * @param tuning the client's tuning values
   */
  public void update(WorldView view, double seconds, ClientTuning tuning) {
    for (int i = count - 1; i >= 0; i--) {
      age[i] += seconds;
      if (age[i] >= life[i]) {
        remove(i);
        continue;
      }
      Vec2 gravity = view.gravityAt(x[i], y[i]);
      vx[i] += gravity.x() * tuning.exhaustGravityFactor() * seconds;
      vy[i] += gravity.y() * tuning.exhaustGravityFactor() * seconds;
      x[i] += vx[i] * seconds;
      y[i] += vy[i] * seconds;
      for (int b = 0; b < view.bodyCount(); b++) {
        double dx = x[i] - view.body(b).x();
        double dy = y[i] - view.body(b).y();
        double radius = view.body(b).radius();
        if (dx * dx + dy * dy < radius * radius) {
          remove(i);
          break;
        }
      }
    }
  }

  /**
   * The number of particles alive.
   *
   * @return 0 to the capacity
   */
  public int count() {
    return count;
  }

  /**
   * World x of a particle.
   *
   * @param i 0 to {@link #count()} - 1
   * @return the x coordinate
   */
  public double x(int i) {
    return x[i];
  }

  /**
   * World y of a particle.
   *
   * @param i 0 to {@link #count()} - 1
   * @return the y coordinate
   */
  public double y(int i) {
    return y[i];
  }

  /**
   * Velocity of a particle to the right.
   *
   * @param i 0 to {@link #count()} - 1
   * @return e/s
   */
  public double velocityX(int i) {
    return vx[i];
  }

  /**
   * Velocity of a particle upward.
   *
   * @param i 0 to {@link #count()} - 1
   * @return e/s
   */
  public double velocityY(int i) {
    return vy[i];
  }

  /**
   * How much of its life a particle has used.
   *
   * @param i 0 to {@link #count()} - 1
   * @return 0 when newborn, approaching 1 at the end
   */
  public double ageFraction(int i) {
    return age[i] / life[i];
  }

  /**
   * Whether a particle is smoke.
   *
   * @param i 0 to {@link #count()} - 1
   * @return true for smoke, false for exhaust and sparks
   */
  public boolean smoke(int i) {
    return smoke[i];
  }

  /**
   * The colour a particle is drawn in now: smoke is grey all its life, exhaust and sparks turn from
   * yellow over red to grey.
   *
   * @param i 0 to {@link #count()} - 1
   * @return the colour
   */
  public Palette colour(int i) {
    return smoke[i] ? Palette.SMOKE : colourAt(ageFraction(i));
  }

  /**
   * How strongly a particle is drawn now: fading to nothing at the end of its life, smoke fainter.
   *
   * @param i 0 to {@link #count()} - 1
   * @return 1 to 0
   */
  public float strength(int i) {
    float strength = strengthAt(ageFraction(i));
    return smoke[i] ? strength * SMOKE_STRENGTH : strength;
  }

  /**
   * The colour of exhaust at a given age: white-yellow at the nozzle, then red, then grey
   * (FX_R14.07).
   *
   * @param ageFraction 0 to 1
   * @return the base colour
   */
  public static Palette colourAt(double ageFraction) {
    if (ageFraction < 0.25) {
      return Palette.FLAME;
    }
    return ageFraction < 0.6 ? Palette.EMBER : Palette.SMOKE;
  }

  /**
   * How strongly exhaust is drawn at a given age: full at birth, fading to nothing at the end of
   * its life (FX_R14.07).
   *
   * @param ageFraction 0 to 1
   * @return 1 to 0
   */
  public static float strengthAt(double ageFraction) {
    return (float) Math.max(0.0, 1.0 - ageFraction);
  }
}
