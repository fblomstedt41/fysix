package net.force2dev.fysix2.clientcore.internal;

import java.util.SplittableRandom;
import net.force2dev.fysix2.sim.api.ShipState;
import net.force2dev.fysix2.sim.api.Vec2;
import net.force2dev.fysix2.sim.api.WaveState;
import net.force2dev.fysix2.sim.api.WorldView;

/**
 * Star dust (FX_R14.08): sparse grains spread over the level, drawn toward the bodies and swirling
 * round them, pushed by the ships, by their engines' jets and by the pressure waves. How thick it
 * lies is the level's ({@code LevelDef.dust}), times the player's share of particles (FX_R14.16).
 *
 * <p>The dust is seen and nothing else: it reads the world through {@link WorldView} and has no way
 * to change it (FX_R05.15). A grain that reaches a body or leaves the level comes back somewhere
 * else in it, fading in, so that the dust stays as thick as the level says.
 */
public final class Dust {

  /** A grain comes in over this many seconds, so that none appears all at once. */
  static final double FADE_SECONDS = 1.0;

  /** How many places are tried for a grain before it is put wherever the last try fell. */
  private static final int TRIES = 8;

  /** The level's density is in grains per this many square e: a square of 1000 e by 1000 e. */
  private static final double SQUARE = 1e6;

  private final SplittableRandom random;
  private final WallIndex walls = new WallIndex();
  private final Wakes wakes = new Wakes();
  private final BodyDiscs bodies = new BodyDiscs();
  private double[] x = new double[0];
  private double[] y = new double[0];
  private double[] vx = new double[0];
  private double[] vy = new double[0];
  private double[] age = new double[0];
  private int count;
  private boolean filled;
  private double[] jetScratch = new double[0];
  private double[] waveScratch = new double[0];

  private double[] jetScratch(int ships) {
    if (jetScratch.length < ships * 5) {
      jetScratch = new double[ships * 5];
    }
    return jetScratch;
  }

  private double[] waveScratch(int waves) {
    if (waveScratch.length < waves * 5) {
      waveScratch = new double[waves * 5];
    }
    return waveScratch;
  }

  /**
   * Creates dust that is not yet spread.
   *
   * @param seed seed for where the grains lie
   */
  public Dust(long seed) {
    random = new SplittableRandom(seed);
  }

  /**
   * Spreads the dust over the level, each grain at rest and fully seen.
   *
   * @param view the world, for its size, bodies and walls
   * @param density the level's dust, in grains per square of 1000 e by 1000 e
   * @param share the player's share of particles, 0 to 1 (FX_R14.16)
   * @param tuning the client's values, for the most grains there may be
   */
  public void fill(WorldView view, double density, double share, ClientTuning tuning) {
    double area = Math.max(0, view.width()) * Math.max(0, view.height());
    double asked = Math.rint(Math.max(0, density) * area / SQUARE * Math.max(0, share));
    int wanted = (int) Math.min(tuning.dustMost(), asked);
    x = new double[wanted];
    y = new double[wanted];
    vx = new double[wanted];
    vy = new double[wanted];
    age = new double[wanted];
    walls.use(WornMarks.standing(view));
    bodies.read(view);
    count = wanted;
    for (int i = 0; i < count; i++) {
      place(view, i);
      age[i] = FADE_SECONDS;
    }
    filled = true;
  }

  /**
   * Tells whether the dust has been spread.
   *
   * @return true after {@link #fill}
   */
  public boolean filled() {
    return filled;
  }

  /** Puts a grain at rest somewhere in the level, outside the bodies and walls if it can. */
  private void place(WorldView view, int i) {
    for (int t = 0; t < TRIES; t++) {
      x[i] = random.nextDouble() * view.width();
      y[i] = random.nextDouble() * view.height();
      if (!bodies.inside(x[i], y[i]) && !walls.inside(x[i], y[i])) {
        break;
      }
    }
    vx[i] = 0;
    vy[i] = 0;
    age[i] = 0;
  }

  /**
   * Puts one grain where it is wanted, moving as given and fully seen. The game never calls it: it
   * is the tests' way to set a grain up exactly, part of their specification of the dust. It takes
   * the place of the grain of that number.
   *
   * @param i 0 to {@link #count()} - 1
   * @param px x of the grain
   * @param py y of the grain
   * @param pvx its velocity to the right
   * @param pvy its velocity upward
   */
  public void put(int i, double px, double py, double pvx, double pvy) {
    x[i] = px;
    y[i] = py;
    vx[i] = pvx;
    vy[i] = pvy;
    age[i] = FADE_SECONDS;
  }

  /**
   * Moves the dust a frame on: the pull of the bodies and a swirl across it, the jets of thrusting
   * engines, the fronts of pressure waves that pass, a drag that brings the grains to rest, the
   * walls they bounce off, and the bodies passing through them (FX_R14.08, FX_R05.07).
   *
   * @param view the world
   * @param seconds time passed
   * @param tuning the client's values
   */
  public void update(WorldView view, double seconds, ClientTuning tuning) {
    if (count == 0 || seconds <= 0) {
      return;
    }
    walls.use(WornMarks.standing(view));
    bodies.read(view);
    double pull = tuning.dustGravity();
    double swirl = tuning.dustSwirl();
    double settle = Math.exp(-tuning.dustDrag() * seconds);
    double keep = tuning.particleBounce();
    double cone = Math.cos(Math.toRadians(2 * tuning.exhaustSpread()));
    // The jets and the waves are read from the world once a frame, not once a grain.
    int jets = 0;
    double[] jet = jetScratch(view.shipCount());
    for (int slot = 0; slot < view.shipCount(); slot++) {
      ShipState ship = view.ship(slot);
      if (ship.thrust() <= 0 || view.status(slot).destroyed()) {
        continue;
      }
      // The jet leaves the nozzle backward, as far as the engine is pushing.
      double dirX = -Math.cos(ship.heading());
      double dirY = -Math.sin(ship.heading());
      jet[jets * 5] = ship.x() + dirX * ship.radius();
      jet[jets * 5 + 1] = ship.y() + dirY * ship.radius();
      jet[jets * 5 + 2] = dirX;
      jet[jets * 5 + 3] = dirY;
      jet[jets * 5 + 4] = ship.thrust();
      jets++;
    }
    int waves = 0;
    double[] front = waveScratch(view.waveCount());
    for (int w = 0; w < view.waveCount(); w++) {
      WaveState wave = view.wave(w);
      double left = 1 - wave.radius() / wave.reach();
      if (left <= 0) {
        continue;
      }
      front[waves * 5] = wave.x();
      front[waves * 5 + 1] = wave.y();
      front[waves * 5 + 2] = wave.radius();
      front[waves * 5 + 3] = wave.radius() - wave.frontSpeed() * seconds;
      front[waves * 5 + 4] = tuning.dustWavePush() * left;
      waves++;
    }
    for (int i = 0; i < count; i++) {
      age[i] += seconds;
      Vec2 g = view.gravityAt(x[i], y[i]);
      // Toward the bodies, and across the pull, counterclockwise round them.
      double ax = g.x() * pull + g.y() * swirl;
      double ay = g.y() * pull - g.x() * swirl;
      for (int k = 0; k < jets; k++) {
        double dirX = jet[k * 5 + 2];
        double dirY = jet[k * 5 + 3];
        double thrust = jet[k * 5 + 4];
        double reach = tuning.dustJetReach() * thrust;
        double dx = x[i] - jet[k * 5];
        double dy = y[i] - jet[k * 5 + 1];
        double along = dx * dirX + dy * dirY;
        if (along > 0 && along < reach && along >= Math.sqrt(dx * dx + dy * dy) * cone) {
          double push = tuning.dustJetPush() * thrust * (1 - along / reach);
          ax += dirX * push;
          ay += dirY * push;
        }
      }
      vx[i] = (vx[i] + ax * seconds) * settle;
      vy[i] = (vy[i] + ay * seconds) * settle;
      for (int k = 0; k < waves; k++) {
        // A front that has passed the grain in this frame throws it outward, as hard as the wave
        // still is.
        double dx = x[i] - front[k * 5];
        double dy = y[i] - front[k * 5 + 1];
        double distance = Math.sqrt(dx * dx + dy * dy);
        if (distance > 0 && distance <= front[k * 5 + 2] && distance > front[k * 5 + 3]) {
          double kick = front[k * 5 + 4];
          vx[i] += dx / distance * kick;
          vy[i] += dy / distance * kick;
        }
      }
      double fromX = x[i];
      double fromY = y[i];
      x[i] += vx[i] * seconds;
      y[i] += vy[i] * seconds;
      walls.bounce(x, y, vx, vy, i, fromX, fromY, keep);
      if (x[i] < 0
          || y[i] < 0
          || x[i] > view.width()
          || y[i] > view.height()
          || bodies.inside(x[i], y[i])) {
        place(view, i);
      }
    }
    wakes.push(
        view, x, y, vx, vy, count, tuning.particleWakeReach(), tuning.particleWakePush(), seconds);
  }

  /**
   * The number of grains.
   *
   * @return 0 or more
   */
  public int count() {
    return count;
  }

  /**
   * World x of a grain.
   *
   * @param i 0 to {@link #count()} - 1
   * @return the x coordinate
   */
  public double x(int i) {
    return x[i];
  }

  /**
   * World y of a grain.
   *
   * @param i 0 to {@link #count()} - 1
   * @return the y coordinate
   */
  public double y(int i) {
    return y[i];
  }

  /**
   * Velocity of a grain to the right.
   *
   * @param i 0 to {@link #count()} - 1
   * @return e/s
   */
  public double velocityX(int i) {
    return vx[i];
  }

  /**
   * Velocity of a grain upward.
   *
   * @param i 0 to {@link #count()} - 1
   * @return e/s
   */
  public double velocityY(int i) {
    return vy[i];
  }

  /**
   * How much of a grain is seen: nothing as it comes, all of it a second later.
   *
   * @param i 0 to {@link #count()} - 1
   * @return 0 to 1
   */
  public double seen(int i) {
    return Math.min(1, age[i] / FADE_SECONDS);
  }
}
