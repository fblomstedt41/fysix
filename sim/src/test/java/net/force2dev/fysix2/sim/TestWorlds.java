package net.force2dev.fysix2.sim;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.force2dev.fysix2.format.api.BodyDef;
import net.force2dev.fysix2.format.api.FormatVersion;
import net.force2dev.fysix2.format.api.FreeBodyDef;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.OrbitDef;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.format.api.SpawnDef;
import net.force2dev.fysix2.format.api.TuningSet;
import net.force2dev.fysix2.format.api.WallDef;
import net.force2dev.fysix2.sim.api.EventSink;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.SimEvent;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.sim.api.TickInput;

/** Builds small levels and drives simulations in tests. */
public final class TestWorlds {

  private TestWorlds() {}

  /** The start values of chapter 21, as far as the simulation uses them. */
  public static TuningSet tuning() {
    Map<String, Double> values = new LinkedHashMap<>();
    values.put("ship.radius", 6.0);
    values.put("ship.thrustAccel", 200.0);
    values.put("ship.turnRate", 300.0);
    values.put("ship.turnRamp", 0.1);
    values.put("ship.turnStop", 0.05);
    values.put("gravity.shipFactor", 1.0);
    values.put("gravity.freeBodyFactor", 1.0);
    values.put("wall.restitution", 0.5);
    values.put("wall.friction", 0.1);
    values.put("body.restitution", 0.3);
    values.put("body.friction", 0.2);
    values.put("speed.hardCap", 1500.0);
    values.put("speed.softCap", 450.0);
    values.put("speed.softCapTime", 3.0);
    values.put("landing.maxSpeed", 60.0);
    values.put("landing.maxTilt", 20.0);
    values.put("landing.maxSlide", 20.0);
    return new TuningSet(1, values);
  }

  /** A level under construction. */
  public static final class Builder {
    private final double width;
    private final double height;
    private final List<WallDef> walls = new ArrayList<>();
    private final List<BodyDef> bodies = new ArrayList<>();
    private final List<FreeBodyDef> free = new ArrayList<>();
    private final List<SpawnDef> spawns = new ArrayList<>();
    private Point uniformGravity = new Point(0, 0);
    private boolean deadlyWalls;

    Builder(double width, double height) {
      this.width = width;
      this.height = height;
    }

    /** Adds an axis-aligned rectangular wall. */
    public Builder box(String id, double x0, double y0, double x1, double y1) {
      return wall(id, x0, y0, x1, y0, x1, y1, x0, y1);
    }

    /** Adds a polygon wall from x,y pairs. */
    public Builder wall(String id, double... xy) {
      List<Point> points = new ArrayList<>();
      for (int i = 0; i < xy.length; i += 2) {
        points.add(new Point(xy[i], xy[i + 1]));
      }
      walls.add(new WallDef(id, points));
      return this;
    }

    /** Adds a body that stands still, with Newtonian falloff. */
    public Builder body(
        String id, double x, double y, double radius, double gravity, double range) {
      bodies.add(new BodyDef(id, x, y, radius, gravity, 2.0, range, null, 0));
      return this;
    }

    /** Adds a body that stands still and gives a slingshot bonus. */
    public Builder body(
        String id, double x, double y, double radius, double gravity, double range, double bonus) {
      bodies.add(new BodyDef(id, x, y, radius, gravity, 2.0, range, null, bonus));
      return this;
    }

    /** Adds a body with any definition. */
    public Builder body(BodyDef body) {
      bodies.add(body);
      return this;
    }

    /** Adds a body circling a fixed point. */
    public Builder orbiting(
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
              0,
              0,
              radius,
              gravity,
              2.0,
              range,
              new OrbitDef(null, centreX, centreY, orbitRadius, period, phaseDegrees),
              0));
      return this;
    }

    /** Adds a loose object. */
    public Builder free(String id, double x, double y, double vx, double vy, double radius) {
      free.add(new FreeBodyDef(id, x, y, vx, vy, radius, 100.0));
      return this;
    }

    /** Adds a loose object of a given mass. */
    public Builder free(
        String id, double x, double y, double vx, double vy, double radius, double mass) {
      free.add(new FreeBodyDef(id, x, y, vx, vy, radius, mass));
      return this;
    }

    /** Adds a start point. */
    public Builder spawn(double x, double y, double headingDegrees) {
      spawns.add(new SpawnDef(x, y, headingDegrees));
      return this;
    }

    /** Gives the level a pull in a fixed direction, in e/s². */
    public Builder uniformGravity(double x, double y) {
      uniformGravity = new Point(x, y);
      return this;
    }

    /** Makes every wall destroy a ship that touches it. */
    public Builder deadlyWalls() {
      deadlyWalls = true;
      return this;
    }

    /** Finishes the level. */
    public LevelDef build() {
      return new LevelDef(
          FormatVersion.LEVEL,
          "test",
          width,
          height,
          walls,
          bodies,
          free,
          spawns,
          uniformGravity,
          deadlyWalls);
    }
  }

  /** Starts a level of the given size. */
  public static Builder level(double width, double height) {
    return new Builder(width, height);
  }

  /** Steps a one-ship simulation with the same input a number of times, collecting events. */
  public static List<SimEvent> run(Simulation sim, int ticks, PlayerInput input) {
    List<SimEvent> events = new ArrayList<>();
    EventSink sink = events::add;
    for (int i = 0; i < ticks; i++) {
      sim.step(new TickInput(sim.tick(), List.of(input), List.of()), sink);
    }
    return events;
  }

  private static final List<PlayerInput> IDLE = List.of(PlayerInput.NONE);
  private static final EventSink IGNORE = event -> {};

  /** One step of a one-ship simulation with no controls touched and events dropped. */
  public static void step(Simulation sim) {
    sim.step(new TickInput(sim.tick(), IDLE, List.of()), IGNORE);
  }

  /** Coasts: steps with no controls touched. */
  public static List<SimEvent> coast(Simulation sim, int ticks) {
    return run(sim, ticks, PlayerInput.NONE);
  }

  /** Full throttle, no turn. */
  public static PlayerInput thrust() {
    return new PlayerInput(0f, 1f, 0, Float.NaN);
  }

  /** A turn command without throttle. */
  public static PlayerInput turn(float turn) {
    return new PlayerInput(turn, 0f, 0, Float.NaN);
  }
}
