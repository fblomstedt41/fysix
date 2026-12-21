package net.force2dev.fysix2.lab;

import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.format.api.AtmosphereDef;
import net.force2dev.fysix2.format.api.BodyDef;
import net.force2dev.fysix2.format.api.FreeBodyDef;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.OrbitDef;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.format.api.SpawnDef;
import net.force2dev.fysix2.format.api.TuningSet;
import net.force2dev.fysix2.format.api.WallDef;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.SimEvent;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.sim.api.Simulations;
import net.force2dev.fysix2.sim.api.TickInput;
import net.force2dev.fysix2.sim.api.WorldView;

/**
 * Builds the lab's worlds and steps them. Every world is 100 000 e square with the ship parked in a
 * corner, far from everything; the measuring is done with loose objects, which fall exactly as a
 * ship does.
 */
final class Worlds {

  /** Side of every lab world. */
  static final double SIZE = 100_000;

  /** The bodies of chapter 21. */
  static final double PLANET_RADIUS = 300;

  static final double PLANET_GRAVITY = 80;
  static final double PLANET_RANGE = 1500;
  static final double GIANT_RADIUS = 500;
  static final double GIANT_GRAVITY = 250;
  static final double GIANT_RANGE = 4000;
  static final double MOON_RADIUS = 150;
  static final double MOON_GRAVITY = 200;
  static final double MOON_RANGE = 900;
  static final double MOON_SPEED = 120;

  /** Radius of the measuring probes. */
  static final double PROBE_RADIUS = 3;

  private Worlds() {}

  /** A level under construction. */
  static final class Builder {
    private final List<WallDef> walls = new ArrayList<>();
    private final List<BodyDef> bodies = new ArrayList<>();
    private final List<FreeBodyDef> free = new ArrayList<>();
    private double spawnX = 1000;
    private double spawnY = 1000;

    Builder body(String id, double x, double y, double radius, double gravity, double range) {
      bodies.add(new BodyDef(id, x, y, radius, gravity, 2, range, null, 0));
      return this;
    }

    Builder body(
        String id, double x, double y, double radius, double gravity, double range, double bonus) {
      bodies.add(new BodyDef(id, x, y, radius, gravity, 2, range, null, bonus));
      return this;
    }

    /** A body that stands still with a shell of air, or none for null (FX_R04.30). */
    Builder body(
        String id,
        double x,
        double y,
        double radius,
        double gravity,
        double range,
        AtmosphereDef air) {
      bodies.add(new BodyDef(id, x, y, radius, gravity, 2, range, null, 0, null, air));
      return this;
    }

    /** A body circling a fixed point with a shell of air (FX_R04.30). */
    Builder orbiting(
        String id,
        double radius,
        double gravity,
        double range,
        double centreX,
        double centreY,
        double orbitRadius,
        double period,
        double phaseDegrees,
        AtmosphereDef air) {
      bodies.add(
          new BodyDef(
              id,
              centreX,
              centreY,
              radius,
              gravity,
              2,
              range,
              new OrbitDef(null, centreX, centreY, orbitRadius, period, phaseDegrees),
              0,
              null,
              air));
      return this;
    }

    Builder orbiting(
        String id,
        double radius,
        double gravity,
        double range,
        double centreX,
        double centreY,
        double orbitRadius,
        double period,
        double phaseDegrees) {
      bodies.add(
          new BodyDef(
              id,
              centreX,
              centreY,
              radius,
              gravity,
              2,
              range,
              new OrbitDef(null, centreX, centreY, orbitRadius, period, phaseDegrees),
              0));
      return this;
    }

    Builder probe(String id, double x, double y, double vx, double vy) {
      free.add(new FreeBodyDef(id, x, y, vx, vy, PROBE_RADIUS, 1));
      return this;
    }

    Builder wall(String id, double x0, double y0, double x1, double y1) {
      walls.add(
          new WallDef(
              id,
              List.of(new Point(x0, y0), new Point(x1, y0), new Point(x1, y1), new Point(x0, y1))));
      return this;
    }

    Builder spawn(double x, double y) {
      spawnX = x;
      spawnY = y;
      return this;
    }

    LevelDef build() {
      return new LevelDef(
          1,
          "labb",
          SIZE,
          SIZE,
          walls,
          bodies,
          free,
          List.of(new SpawnDef(spawnX, spawnY, 0)),
          new Point(0, 0),
          false);
    }
  }

  static Builder level() {
    return new Builder();
  }

  static Simulation start(Builder level, TuningSet tuning) {
    return Simulations.create(level.build(), tuning, 1);
  }

  /** Takes one step with the ship's controls untouched; returns true if anything collided. */
  static boolean step(Simulation sim) {
    boolean[] collided = {false};
    sim.step(
        new TickInput(sim.tick(), List.of(PlayerInput.NONE), List.of()),
        (SimEvent event) -> collided[0] = true);
    return collided[0];
  }

  /**
   * The work gravity does on an object falling in along a ray from a point: the integral of the
   * pull from {@code from} to {@code to} along the +x direction from ({@code centreX}, {@code
   * centreY}). The escape speed from {@code from} is the square root of twice this.
   */
  static double potential(WorldView view, double centreX, double centreY, double from, double to) {
    double step = 0.25;
    double sum = 0;
    double previous = view.gravityAt(centreX + from, centreY).length();
    for (double r = from + step; r <= to + 1e-9; r += step) {
      double pull = view.gravityAt(centreX + r, centreY).length();
      sum += (previous + pull) / 2 * step;
      previous = pull;
    }
    return sum;
  }

  /** The escape speed at a distance from a lone body with the given centre and range. */
  static double escapeSpeed(
      WorldView view, double centreX, double centreY, double distance, double range) {
    if (distance >= range) {
      return 0;
    }
    return Math.sqrt(2 * potential(view, centreX, centreY, distance, range));
  }
}
