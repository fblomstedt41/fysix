package net.force2dev.fysix2.editorcore.api;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.DoubleUnaryOperator;
import net.force2dev.fysix2.editorcore.internal.ProbeWorld;
import net.force2dev.fysix2.format.api.GravityPointDef;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.OrbitDef;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.format.api.ShipDef;
import net.force2dev.fysix2.format.api.TuningSet;
import net.force2dev.fysix2.sim.api.BodyState;
import net.force2dev.fysix2.sim.api.PredictedPath;
import net.force2dev.fysix2.sim.api.SimConstants;
import net.force2dev.fysix2.sim.api.Vec2;
import net.force2dev.fysix2.sim.api.WorldView;

/**
 * What gravity does in a level, as data the editor draws (FX_R11.07, FX_R11.08, FX_R11.09,
 * FX_R11.25). Every answer comes from the simulation, through a world that holds the level's
 * gravity alone; the aids repeat none of its physics. Times are game time in seconds from the start
 * of a match, and are rounded to the simulation's steps.
 *
 * <p>The aids keep that world and step it forward, so asking for later and later times, as a time
 * slider does, is cheap; asking for an earlier time makes it again. They are used from one thread,
 * and made again when the level changes.
 */
public final class PhysicsAids {

  private final LevelDef level;
  private final TuningSet tuning;
  private final double acceleration;
  private final double shipFactor;
  private final ProbeWorld world;
  private final Map<String, ProbeWorld> points = new LinkedHashMap<>();

  private PhysicsAids(LevelDef level, TuningSet tuning, ShipDef fighter) {
    this.level = level;
    this.tuning = tuning;
    this.acceleration = fighter.engineForce() / fighter.totalMass(fighter.fuel());
    this.shipFactor = tuning.value("gravity.shipFactor");
    Map<String, Object> keep = new LinkedHashMap<>();
    keep.put("bodies", level.bodies());
    keep.put("gravityPoints", level.gravityPoints());
    keep.put("zones", level.zones());
    keep.put("uniformGravity", level.uniformGravity());
    this.world = new ProbeWorld(level, tuning, keep);
  }

  /**
   * The aids for a level.
   *
   * @param level the level, which may be unfinished
   * @param tuning the tuning values it is played with
   * @param fighter the Fighter's ship class, as {@code data/ships/fighter.json} has it: its engine
   *     with a full tank is the measure of a pull that is too strong
   * @return the aids
   * @throws IllegalArgumentException when the level's bodies, gravity points or zones are
   *     malformed, naming the problem, as the check also lists it
   */
  public static PhysicsAids of(LevelDef level, TuningSet tuning, ShipDef fighter) {
    return new PhysicsAids(level, tuning, fighter);
  }

  /**
   * The Fighter's acceleration with a full tank: its engine's force over its mass.
   *
   * @return the acceleration, in e/s²
   */
  public double fighterAcceleration() {
    return acceleration;
  }

  /**
   * Every body and gravity point, with its reach and the circle within which its pull alone is
   * stronger than the Fighter's engine (FX_R11.07).
   *
   * @param seconds the game time, for where the bodies are
   * @return the bodies in level order, then the gravity points
   */
  public List<GravitySource> sources(double seconds) {
    WorldView view = world.at(tick(seconds));
    List<GravitySource> sources = new ArrayList<>();
    for (int i = 0; i < view.bodyCount(); i++) {
      BodyState body = view.body(i);
      int index = i;
      double boundary =
          boundary(body.radius(), body.range(), r -> view.pullFrom(index, body.x() + r, body.y()));
      sources.add(
          new GravitySource(
              ObjectKind.BODY, body.id(), body.x(), body.y(), body.range(), boundary));
    }
    for (GravityPointDef point : level.gravityPoints()) {
      WorldView alone = alone(point).at(0);
      double boundary =
          boundary(
              point.coreRadius(),
              point.range(),
              r -> alone.gravityAt(point.x() + r, point.y()).length());
      sources.add(
          new GravitySource(
              ObjectKind.GRAVITY_POINT, point.id(), point.x(), point.y(), point.range(), boundary));
    }
    return sources;
  }

  /**
   * The gravity over a part of the field, on a grid (FX_R11.07).
   *
   * @param seconds the game time, for where the bodies are
   * @param minX the left edge of the part
   * @param minY the bottom edge
   * @param maxX the right edge
   * @param maxY the top edge
   * @param columns the number of samples across, at least 1
   * @param rows the number of samples up, at least 1
   * @return the samples at the middles of the grid's cells, row by row from the bottom
   */
  public List<FieldSample> field(
      double seconds, double minX, double minY, double maxX, double maxY, int columns, int rows) {
    if (columns < 1 || rows < 1) {
      throw new IllegalArgumentException(
          "a grid needs a column and a row: " + columns + ", " + rows);
    }
    WorldView view = world.at(tick(seconds));
    List<FieldSample> samples = new ArrayList<>();
    for (int j = 0; j < rows; j++) {
      for (int i = 0; i < columns; i++) {
        double x = minX + (maxX - minX) * (i + 0.5) / columns;
        double y = minY + (maxY - minY) * (j + 0.5) / rows;
        Vec2 pull = view.gravityAt(x, y);
        double ax = pull.x() * shipFactor;
        double ay = pull.y() * shipFactor;
        samples.add(new FieldSample(x, y, ax, ay, StrictMath.hypot(ax, ay) >= acceleration));
      }
    }
    return samples;
  }

  /**
   * Where every planet and moon is at a game time, and the circle it follows (FX_R11.08).
   *
   * @param seconds the game time
   * @return the bodies, in level order
   */
  public List<BodyPlace> bodies(double seconds) {
    WorldView view = world.at(tick(seconds));
    List<BodyPlace> places = new ArrayList<>();
    for (int i = 0; i < view.bodyCount(); i++) {
      BodyState body = view.body(i);
      OrbitDef orbit = level.bodies().get(i).orbit();
      BodyPlace.Circle circle = null;
      if (orbit != null) {
        Point centre = new Point(orbit.centerX(), orbit.centerY());
        for (int j = 0; j < view.bodyCount(); j++) {
          if (view.body(j).id().equals(orbit.around())) {
            centre = new Point(view.body(j).x(), view.body(j).y());
          }
        }
        circle =
            new BodyPlace.Circle(centre.x(), centre.y(), orbit.radius(), orbit.periodSeconds() < 0);
      }
      places.add(new BodyPlace(body.id(), body.x(), body.y(), body.radius(), circle));
    }
    return places;
  }

  /**
   * The path of a probe body let go at a game time with a velocity (FX_R11.09): where a ship would
   * go with its engine off, under gravity alone, with the bodies moving as they will. Walls are not
   * considered.
   *
   * @param seconds the game time it is let go at
   * @param x x of where it is let go
   * @param y y of where it is let go
   * @param velocityX its velocity to the right, in e/s
   * @param velocityY its velocity upward, in e/s
   * @param ahead how far ahead to look, in seconds
   * @param points how many positions to give, at least 1
   * @return the path, shorter than asked for when it runs into a body
   */
  public PredictedPath probe(
      double seconds,
      double x,
      double y,
      double velocityX,
      double velocityY,
      double ahead,
      int points) {
    return world.at(tick(seconds)).predictPath(x, y, velocityX, velocityY, ahead, points);
  }

  /**
   * The numbers at the cursor (FX_R11.25): the escape speed, the speed of a circular orbit, and how
   * far a pass at a given speed turns.
   *
   * @param seconds the game time, for where the bodies are
   * @param x x of the cursor
   * @param y y of the cursor
   * @param passSpeed the speed of the pass, in e/s, greater than zero
   * @param passSeconds how long before and after the cursor the pass is followed, greater than
   *     zero; a pass still in range at either end is measured that far
   * @return the reading
   */
  public CursorReading reading(
      double seconds, double x, double y, double passSpeed, double passSeconds) {
    if (!(passSpeed > 0) || !(passSeconds > 0)) {
      throw new IllegalArgumentException("a pass needs a speed and a time: " + passSpeed);
    }
    WorldView view = world.at(tick(seconds));
    double escape = view.escapeSpeedAt(x, y) * StrictMath.sqrt(shipFactor);
    int strongest = -1;
    double pull = 0;
    for (int i = 0; i < view.bodyCount(); i++) {
      double p = view.pullFrom(i, x, y);
      if (p > pull) {
        pull = p;
        strongest = i;
      }
    }
    double circular = 0;
    String around = "";
    // The pass goes at right angles to the direction of the body, counter-clockwise round it.
    double dirX = 1;
    double dirY = 0;
    if (strongest >= 0) {
      BodyState body = view.body(strongest);
      double dx = body.x() - x;
      double dy = body.y() - y;
      double distance = StrictMath.hypot(dx, dy);
      circular = StrictMath.sqrt(pull * shipFactor * distance);
      around = body.id();
      if (distance > 0) {
        dirX = -dy / distance;
        dirY = dx / distance;
      }
    }
    return new CursorReading(
        escape, circular, around, pass(view, x, y, passSpeed, escape, dirX, dirY, passSeconds));
  }

  private static CursorReading.Pass pass(
      WorldView view,
      double x,
      double y,
      double speed,
      double escape,
      double dirX,
      double dirY,
      double seconds) {
    int steps = (int) StrictMath.ceil(seconds * SimConstants.TICKS_PER_SECOND);
    double vx = speed * dirX;
    double vy = speed * dirY;
    PredictedPath after = view.predictPath(x, y, vx, vy, seconds, steps);
    // Before the cursor: the path followed backwards, as an object thrown the other way goes.
    PredictedPath before = view.predictPath(x, y, -vx, -vy, seconds, steps);
    for (PredictedPath path : List.of(after, before)) {
      if (!path.endsOn().isEmpty()) {
        return new CursorReading.Pass(CursorReading.Outcome.HITS, Double.NaN, path.endsOn());
      }
    }
    if (speed < escape) {
      return new CursorReading.Pass(CursorReading.Outcome.BOUND, Double.NaN, "");
    }
    // The path back is the path in reversed, so its turning counts the other way.
    double turn = turning(x, y, vx, vy, after) - turning(x, y, -vx, -vy, before);
    return new CursorReading.Pass(
        CursorReading.Outcome.LEAVES, StrictMath.abs(StrictMath.toDegrees(turn)), "");
  }

  /** How far a path turns, counter-clockwise, from its first direction, in radians. */
  private static double turning(double x, double y, double vx, double vy, PredictedPath path) {
    double total = 0;
    double dx = vx;
    double dy = vy;
    double px = x;
    double py = y;
    for (Vec2 p : path.points()) {
      double nx = p.x() - px;
      double ny = p.y() - py;
      if (nx != 0 || ny != 0) {
        total += StrictMath.atan2(dx * ny - dy * nx, dx * nx + dy * ny);
        dx = nx;
        dy = ny;
      }
      px = p.x();
      py = p.y();
    }
    return total;
  }

  /** Where a pull that weakens outward from {@code near} equals the Fighter's acceleration. */
  private double boundary(double near, double far, DoubleUnaryOperator pullAt) {
    if (pullAt.applyAsDouble(near) * shipFactor < acceleration) {
      return 0;
    }
    double low = near;
    double high = far;
    for (int i = 0; i < 64; i++) {
      double middle = (low + high) / 2;
      if (pullAt.applyAsDouble(middle) * shipFactor >= acceleration) {
        low = middle;
      } else {
        high = middle;
      }
    }
    return low;
  }

  /** A world with one gravity point and nothing else, to measure that point's pull alone. */
  private ProbeWorld alone(GravityPointDef point) {
    return points.computeIfAbsent(
        point.id(),
        id -> {
          Map<String, Object> keep = new LinkedHashMap<>();
          keep.put("gravityPoints", List.of(point));
          return new ProbeWorld(level, tuning, keep);
        });
  }

  private static long tick(double seconds) {
    if (!(seconds >= 0) || !Double.isFinite(seconds)) {
      throw new IllegalArgumentException("a game time from 0: " + seconds);
    }
    return StrictMath.round(seconds * SimConstants.TICKS_PER_SECOND);
  }
}
