package net.force2dev.fysix2.sim.internal;

import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.format.api.BodyDef;
import net.force2dev.fysix2.format.api.FreeBodyDef;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.OrbitDef;
import net.force2dev.fysix2.format.api.SpawnDef;
import net.force2dev.fysix2.format.api.TuningSet;
import net.force2dev.fysix2.sim.api.SimConstants;

/** Decides whether a level can be played with the given tuning (FX_R07.09). */
public final class LevelRules {

  private LevelRules() {}

  /**
   * Lists everything that makes the level unplayable.
   *
   * @param level the level
   * @param tuningSet the tuning values
   * @param players the number of player slots wanted
   * @return the problems; empty when the level can be played
   */
  public static List<String> problems(LevelDef level, TuningSet tuningSet, int players) {
    List<String> problems = new ArrayList<>();
    for (String name : Tuning.NAMES) {
      String problem = Tuning.problem(name, tuningSet.value(name));
      if (problem != null) {
        problems.add(problem);
      }
    }
    if (!problems.isEmpty()) {
      // Nothing more can be judged with values the simulation has no meaning for.
      return problems;
    }
    Tuning tuning = new Tuning(tuningSet);
    Walls walls = new Walls(level.walls(), level.width(), level.height());
    Bodies bodies = new Bodies(level.bodies());
    bodies.update(0);
    if (players < 1) {
      problems.add("at least one player slot is needed");
    }
    if (level.freeBodies().size() > SimConstants.MAX_FREE_BODIES) {
      problems.add(
          "the level has "
              + level.freeBodies().size()
              + " loose objects; a world holds at most "
              + SimConstants.MAX_FREE_BODIES);
    }
    if (players > level.spawns().size()) {
      problems.add(
          "the level has "
              + level.spawns().size()
              + " start points but "
              + players
              + " are needed");
    }
    double[] gravity = new double[2];
    for (int i = 0; i < level.spawns().size(); i++) {
      SpawnDef spawn = level.spawns().get(i);
      String where = "spawns[" + i + "]";
      placement(
          level, walls, bodies, spawn.x(), spawn.y(), tuning.shipRadius, true, where, problems);
      bodies.gravityAt(spawn.x(), spawn.y(), gravity);
      double pull =
          StrictMath.sqrt(gravity[0] * gravity[0] + gravity[1] * gravity[1])
              * tuning.gravityShipFactor;
      if (pull > tuning.shipThrustAccel) {
        problems.add(
            where
                + ": gravity here is "
                + StrictMath.round(pull)
                + " e/s², stronger than the ship's engine ("
                + StrictMath.round(tuning.shipThrustAccel)
                + " e/s²)");
      }
    }
    for (FreeBodyDef free : level.freeBodies()) {
      placement(
          level,
          walls,
          bodies,
          free.x(),
          free.y(),
          free.radius(),
          false,
          "freeBodies[" + free.id() + "]",
          problems);
    }
    return problems;
  }

  private static void placement(
      LevelDef level,
      Walls walls,
      Bodies bodies,
      double x,
      double y,
      double radius,
      boolean startPoint,
      String where,
      List<String> problems) {
    if (x < 0 || y < 0 || x > level.width() || y > level.height()) {
      problems.add(where + ": outside the playing field");
    }
    if (walls.contains(x, y) || walls.distanceToNearestEdge(x, y) < radius) {
      problems.add(where + ": inside or touching a wall");
    }
    for (int b = 0; b < bodies.count; b++) {
      BodyDef body = bodies.defs[b];
      OrbitDef orbit = body.orbit();
      double reach = body.radius() + radius;
      if (orbit == null) {
        if (distance(x, y, body.x(), body.y()) < reach) {
          problems.add(where + ": inside the body '" + body.id() + "'");
        }
      } else {
        // The body sweeps a ring around its centre, when that centre stands still.
        double centreX = orbit.centerX();
        double centreY = orbit.centerY();
        boolean fixedCentre = orbit.around() == null;
        for (BodyDef other : bodies.defs) {
          if (other.id().equals(orbit.around()) && other.orbit() == null) {
            centreX = other.x();
            centreY = other.y();
            fixedCentre = true;
          }
        }
        // A ship must not start where a body will run it over. A loose object may lie in a
        // body's path, as long as it does not start inside the body.
        if (fixedCentre && startPoint) {
          double fromCentre = distance(x, y, centreX, centreY);
          if (StrictMath.abs(fromCentre - orbit.radius()) < reach) {
            problems.add(where + ": in the path of the body '" + body.id() + "'");
          }
        } else if (distance(x, y, bodies.x[b], bodies.y[b]) < reach) {
          // Checked where the body is at the start.
          problems.add(where + ": inside the body '" + body.id() + "'");
        }
      }
    }
  }

  private static double distance(double ax, double ay, double bx, double by) {
    double dx = ax - bx;
    double dy = ay - by;
    return StrictMath.sqrt(dx * dx + dy * dy);
  }
}
