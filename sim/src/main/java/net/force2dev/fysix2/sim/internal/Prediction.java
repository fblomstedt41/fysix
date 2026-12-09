package net.force2dev.fysix2.sim.internal;

import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.sim.api.PredictedPath;
import net.force2dev.fysix2.sim.api.SimConstants;
import net.force2dev.fysix2.sim.api.Vec2;

/**
 * Works out where a ship would go with the engine off (FX_R04.21): the same gravity, speed limits,
 * drag, currents, soft edge and wrap as the step, with the bodies where they will be. Walls are not
 * considered.
 */
final class Prediction {

  private static final double DT = SimConstants.TICK_SECONDS;

  private final Bodies bodies;
  private final Tuning tuning;
  private final Gravity gravity;
  private final Rules rules;
  private final Ships ships;
  private final double[] velocity = new double[2];
  private final double[] pull = new double[2];
  private final Zones zones;
  private final double keep;
  private final boolean soft;
  private final boolean wraps;
  private final double width;
  private final double height;

  Prediction(
      Bodies bodies,
      Tuning tuning,
      Gravity gravity,
      Rules rules,
      Ships ships,
      LevelDef level,
      Zones zones) {
    this.bodies = bodies;
    this.tuning = tuning;
    this.gravity = gravity;
    this.rules = rules;
    this.ships = ships;
    this.zones = zones;
    this.keep = StrictMath.exp(-level.drag() * DT);
    this.soft = LevelDef.EDGE_SOFT.equals(level.edge());
    this.wraps = LevelDef.EDGE_WRAP.equals(level.edge());
    this.width = level.width();
    this.height = level.height();
  }

  PredictedPath path(
      long tick,
      double x,
      double y,
      double velocityX,
      double velocityY,
      double seconds,
      int points) {
    if (points < 1 || !(seconds > 0)) {
      throw new IllegalArgumentException("a path needs at least one point and some time");
    }
    int steps = (int) StrictMath.ceil(seconds / DT);
    int every = StrictMath.max(1, steps / points);
    List<Vec2> path = new ArrayList<>();
    double px = x;
    double py = y;
    velocity[0] = velocityX;
    velocity[1] = velocityY;
    String endsOn = "";
    for (int step = 1; step <= steps && endsOn.isEmpty(); step++) {
      long at = tick + step - 1;
      double ax = 0;
      double ay = 0;
      boolean inRange = false;
      for (int b = 0; b < bodies.count; b++) {
        double dx = bodies.positionX(b, at) - px;
        double dy = bodies.positionY(b, at) - py;
        double distance = StrictMath.sqrt(dx * dx + dy * dy);
        double pull = bodies.pullOf(b, distance);
        if (pull > 0 && distance > 0) {
          ax += dx / distance * pull;
          ay += dy / distance * pull;
        }
        inRange |= bodies.reaches(b, distance);
      }
      pull[0] = ax;
      pull[1] = ay;
      gravity.finish(px, py, pull);
      velocity[0] += pull[0] * tuning.gravityShipFactor * DT;
      velocity[1] += pull[1] * tuning.gravityShipFactor * DT;
      SpeedLimits.fallBack(velocity, inRange || gravity.movesBesideBodies(px, py), tuning, rules);
      SpeedLimits.cap(velocity, tuning);
      px += velocity[0] * DT;
      py += velocity[1] * DT;
      // As the step does after moving a ship: the level's drag, the soft edge, the zones' drag
      // toward their current, the bodies' air (FX_R04.30), and then the wrap (flyglabb.md W5,
      // B2).
      if (keep != 1 || soft || zones.any() || bodies.anyAir) {
        velocity[0] =
            velocity[0] * keep + (soft ? Edges.back(px, width, tuning.edgeSoftPush, DT) : 0);
        velocity[1] =
            velocity[1] * keep + (soft ? Edges.back(py, height, tuning.edgeSoftPush, DT) : 0);
        if (zones.any()) {
          zones.drag(px, py, velocity, DT);
        }
        // The bodies where the step has them as it slows: at the step's start, moving over it.
        for (int b = 0; b < bodies.count && bodies.anyAir; b++) {
          double bx = bodies.positionX(b, at);
          double by = bodies.positionY(b, at);
          bodies.air(
              b,
              px,
              py,
              bx,
              by,
              (bodies.positionX(b, at + 1) - bx) / DT,
              (bodies.positionY(b, at + 1) - by) / DT,
              velocity);
        }
      }
      if (wraps) {
        px = Edges.around(px, width);
        py = Edges.around(py, height);
      }
      for (int b = 0; b < bodies.count; b++) {
        double dx = bodies.positionX(b, at + 1) - px;
        double dy = bodies.positionY(b, at + 1) - py;
        double reach = bodies.defs[b].radius() + ships.radius(0, tuning);
        if (dx * dx + dy * dy < reach * reach) {
          endsOn = bodies.defs[b].id();
        }
      }
      if (step % every == 0 || !endsOn.isEmpty()) {
        path.add(new Vec2(px, py));
      }
    }
    return new PredictedPath(path, every * DT, endsOn);
  }
}
