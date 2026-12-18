package net.force2dev.fysix2.clientcore.internal;

import java.util.SplittableRandom;
import net.force2dev.fysix2.clientcore.api.Palette;
import net.force2dev.fysix2.sim.api.ShipState;
import net.force2dev.fysix2.sim.api.Vec2;
import net.force2dev.fysix2.sim.api.WorldView;

/**
 * Exhaust, sparks and smoke (level C of chapter 5): they are seen and nothing else. Each is born
 * with the velocity of what made it plus its own, and then moves freely in the gravity field
 * (FX_R05.06). They bounce off walls, die at fixed bodies and swirl aside for bodies that pass
 * through them (FX_R05.07).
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

  /**
   * The colour each exhaust particle or spark has after its white-hot start and before it turns
   * red: yellow, or the colour of a look the player has chosen (FX_R13.12, docs/adr/0106).
   */
  private final Palette[] hot;

  private final SplittableRandom random;

  /** The walls the particles bounce off (FX_R05.07). */
  private final WallIndex walls = new WallIndex();

  /** The bodies, read once a frame, at which the particles die (FX_R05.07). */
  private final BodyDiscs bodies = new BodyDiscs();

  /** The bodies passing through the particles push them aside (FX_R05.07). */
  private final Wakes wakes = new Wakes();

  private int count;
  private double owed;

  /** The side thrusters' exhaust owed, as {@link #owed} is the engine's (docs/adr/0112). */
  private double sideOwed;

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
    hot = new Palette[capacity];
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
    emitExhaust(ship, thrust, seconds, tuning, Palette.YELLOW);
  }

  /**
   * Emits exhaust behind a ship, hot in a colour of its own: the colour of the engine's flame a
   * player has chosen (FX_R13.12, docs/adr/0106). It is white at the nozzle, then that colour, then
   * red and grey, as every exhaust is (FX_R14.07).
   *
   * @param ship the ship
   * @param thrust the engine's share
   * @param seconds the time to emit for
   * @param tuning the client's values
   * @param flame the colour between white and red
   */
  public void emitExhaust(
      ShipState ship, double thrust, double seconds, ClientTuning tuning, Palette flame) {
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
          false,
          flame);
    }
  }

  /**
   * Emits the side thrusters' exhaust (FX_R03.14, docs/adr/0112): out of the ship's side opposite
   * the way they push, square to its nose, in proportion to their force as the engine's exhaust is
   * to its force, and in the engine's colours.
   *
   * @param ship the ship, whose {@link ShipState#side} tells the push
   * @param share how much of the exhaust the player's settings draw, 0 to 1
   * @param seconds the time to emit for
   * @param tuning the client's values
   * @param flame the colour between white and red
   */
  public void emitSideExhaust(
      ShipState ship, double share, double seconds, ClientTuning tuning, Palette flame) {
    if (ship.side() == 0) {
      return;
    }
    // Pushed to the left, the gas leaves to the right.
    double out = ship.heading() - Math.signum(ship.side()) * Math.PI / 2;
    sideOwed += Math.abs(ship.side()) * share * tuning.exhaustRate() * seconds;
    while (sideOwed >= 1.0) {
      sideOwed -= 1.0;
      double spread = Math.toRadians(tuning.exhaustSpread()) * (random.nextDouble() * 2.0 - 1.0);
      double direction = out + spread;
      double speed = tuning.exhaustSpeed() * (0.7 + 0.6 * random.nextDouble());
      spawn(
          ship.x() + Math.cos(out) * ship.radius(),
          ship.y() + Math.sin(out) * ship.radius(),
          ship.velocityX() + Math.cos(direction) * speed,
          ship.velocityY() + Math.sin(direction) * speed,
          tuning.exhaustLife() * (0.6 + 0.8 * random.nextDouble()),
          false,
          flame);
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
    emitBurst(px, py, pvx, pvy, sparks, speed, lifetime, Palette.YELLOW);
  }

  /**
   * Throws out sparks in every direction, hot in a colour of their own: embers in the player's
   * colour, as a look of an explosion (FX_R13.12, docs/adr/0106).
   *
   * @param px x of the point
   * @param py y of the point
   * @param pvx the velocity the sparks share, to the right
   * @param pvy the velocity the sparks share, upward
   * @param sparks how many
   * @param speed the fastest spark's speed, in e/s
   * @param lifetime the longest life of a spark, in seconds
   * @param colour the colour between white and red
   */
  public void emitBurst(
      double px,
      double py,
      double pvx,
      double pvy,
      int sparks,
      double speed,
      double lifetime,
      Palette colour) {
    emit(px, py, pvx, pvy, sparks, speed, lifetime, false, colour);
  }

  /**
   * Throws out sparks in a ring: one way each, evenly round, all as fast, so that they spread as a
   * growing ring, as a look of an explosion (FX_R13.12, docs/adr/0106).
   *
   * @param px x of the point
   * @param py y of the point
   * @param sparks how many
   * @param speed the sparks' speed, in e/s
   * @param lifetime the sparks' life, in seconds
   */
  public void emitRing(double px, double py, int sparks, double speed, double lifetime) {
    for (int i = 0; i < sparks; i++) {
      double direction = 2 * Math.PI * i / sparks;
      spawn(
          px,
          py,
          Math.cos(direction) * speed,
          Math.sin(direction) * speed,
          lifetime,
          false,
          Palette.YELLOW);
    }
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
    emit(px, py, 0, 0, puffs, speed, lifetime, true, Palette.YELLOW);
  }

  private void emit(
      double px,
      double py,
      double pvx,
      double pvy,
      int n,
      double speed,
      double lifetime,
      boolean isSmoke,
      Palette colour) {
    for (int i = 0; i < n; i++) {
      double direction = random.nextDouble() * 2 * Math.PI;
      double fast = speed * (0.2 + 0.8 * random.nextDouble());
      spawn(
          px,
          py,
          pvx + Math.cos(direction) * fast,
          pvy + Math.sin(direction) * fast,
          lifetime * (0.4 + 0.6 * random.nextDouble()),
          isSmoke,
          colour);
    }
  }

  private void spawn(
      double px,
      double py,
      double pvx,
      double pvy,
      double lifetime,
      boolean isSmoke,
      Palette colour) {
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
    hot[count] = colour;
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
    hot[i] = hot[count];
  }

  /**
   * Moves every particle; one whose time is up or that has reached a body is removed, one that
   * reaches a wall bounces off it, and those a ship, a loose object or a moving body passes through
   * swirl aside (FX_R05.07).
   *
   * @param view the world, for its gravity, bodies and walls
   * @param seconds time passed
   * @param tuning the client's tuning values
   */
  public void update(WorldView view, double seconds, ClientTuning tuning) {
    walls.use(WornMarks.standing(view));
    bodies.read(view);
    double keep = tuning.particleBounce();
    for (int i = count - 1; i >= 0; i--) {
      age[i] += seconds;
      if (age[i] >= life[i]) {
        remove(i);
        continue;
      }
      Vec2 gravity = view.gravityAt(x[i], y[i]);
      vx[i] += gravity.x() * tuning.exhaustGravityFactor() * seconds;
      vy[i] += gravity.y() * tuning.exhaustGravityFactor() * seconds;
      double fromX = x[i];
      double fromY = y[i];
      x[i] += vx[i] * seconds;
      y[i] += vy[i] * seconds;
      walls.bounce(x, y, vx, vy, i, fromX, fromY, keep);
      if (bodies.inside(x[i], y[i])) {
        remove(i);
      }
    }
    wakes.push(
        view, x, y, vx, vy, count, tuning.particleWakeReach(), tuning.particleWakePush(), seconds);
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
   * white and yellow over red to grey. Grey is white drawn faint (docs/adr/0100).
   *
   * @param i 0 to {@link #count()} - 1
   * @return the colour
   */
  public Palette colour(int i) {
    return smoke[i] ? Palette.WHITE : colourAt(ageFraction(i), hot[i]);
  }

  /**
   * How strongly a particle is drawn now: fading to nothing at the end of its life, smoke fainter.
   *
   * @param i 0 to {@link #count()} - 1
   * @return 1 to 0
   */
  public float strength(int i) {
    if (smoke[i]) {
      return fadeAt(ageFraction(i)) * SMOKE_STRENGTH * Palette.GREY;
    }
    return strengthAt(ageFraction(i));
  }

  /** Exhaust is white-hot at the nozzle for this share of its life, then yellow. */
  private static final double WHITE_HOT = 0.08;

  /** Exhaust is yellow until this share of its life, then red. */
  private static final double YELLOW_UNTIL = 0.25;

  /** Exhaust is red until this share of its life, then grey. */
  private static final double RED_UNTIL = 0.6;

  /**
   * The colour of exhaust at a given age: white and yellow at the nozzle, then red, then grey,
   * which is white drawn faint (FX_R14.07).
   *
   * @param ageFraction 0 to 1
   * @return the base colour
   */
  public static Palette colourAt(double ageFraction) {
    return colourAt(ageFraction, Palette.YELLOW);
  }

  /**
   * The colour of exhaust at a given age, hot in a colour of its own after the white of the nozzle
   * (FX_R13.12): white, then that colour, then red, then grey.
   *
   * @param ageFraction 0 to 1
   * @param hot the colour between white and red, yellow as standard
   * @return the base colour
   */
  public static Palette colourAt(double ageFraction, Palette hot) {
    if (ageFraction < WHITE_HOT) {
      return Palette.WHITE;
    }
    if (ageFraction < YELLOW_UNTIL) {
      return hot;
    }
    return ageFraction < RED_UNTIL ? Palette.RED : Palette.WHITE;
  }

  /**
   * Whether exhaust of a given age is grey: old, and drawn as faint white.
   *
   * @param ageFraction 0 to 1
   * @return true once it has passed red
   */
  public static boolean greyAt(double ageFraction) {
    return ageFraction >= RED_UNTIL;
  }

  /**
   * How strongly exhaust is drawn at a given age: full at birth, fading to nothing at the end of
   * its life, and once grey as faint as grey is drawn (FX_R14.07).
   *
   * @param ageFraction 0 to 1
   * @return 1 to 0
   */
  public static float strengthAt(double ageFraction) {
    float fade = fadeAt(ageFraction);
    return greyAt(ageFraction) ? fade * Palette.GREY : fade;
  }

  private static float fadeAt(double ageFraction) {
    return (float) Math.max(0.0, 1.0 - ageFraction);
  }
}
