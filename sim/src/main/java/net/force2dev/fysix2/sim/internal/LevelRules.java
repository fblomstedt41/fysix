package net.force2dev.fysix2.sim.internal;

import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.format.api.BodyDef;
import net.force2dev.fysix2.format.api.ContainerDef;
import net.force2dev.fysix2.format.api.FreeBodyDef;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.MineDef;
import net.force2dev.fysix2.format.api.OrbitDef;
import net.force2dev.fysix2.format.api.PickupDef;
import net.force2dev.fysix2.format.api.ShipDef;
import net.force2dev.fysix2.format.api.SpawnDef;
import net.force2dev.fysix2.format.api.TuningSet;
import net.force2dev.fysix2.format.api.TurretDef;
import net.force2dev.fysix2.format.api.WeaponDef;
import net.force2dev.fysix2.sim.api.MatchSetup;
import net.force2dev.fysix2.sim.api.Pilot;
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
    return problems(level, tuningSet, players, List.of(), Rules.lab(level));
  }

  /**
   * Lists everything that makes a match unplayable: what makes its level unplayable for any of its
   * ship classes, and a ship class that carries a weapon the match does not have.
   *
   * @param setup the match
   * @return the problems; empty when the match can be played
   */
  public static List<String> problems(MatchSetup setup) {
    List<String> problems = new ArrayList<>();
    if (!setup.level().modes().contains(MatchSetup.levelMode(setup.mode()))) {
      problems.add("the level is not for the mode '" + setup.mode() + "' (FX_R09.02)");
    }
    if (setup.race() && setup.level().gates().isEmpty()) {
      problems.add("a race needs at least one gate");
    }
    List<String> weapons = new ArrayList<>();
    for (WeaponDef weapon : setup.weapons()) {
      weapons.add(weapon.id());
    }
    for (TurretDef turret : setup.level().turrets()) {
      if (!weapons.contains(turret.weapon())) {
        problems.add(
            "turrets["
                + turret.id()
                + "]: fires the weapon '"
                + turret.weapon()
                + "', which the match does not have");
      }
    }
    for (int i = 0; i < setup.pilots().size(); i++) {
      ShipDef ship = setup.pilots().get(i).ship();
      for (String weapon : ship.weapons()) {
        if (!weapons.contains(weapon)) {
          problems.add(
              "pilots["
                  + i
                  + "]: the ship class '"
                  + ship.id()
                  + "' carries the weapon '"
                  + weapon
                  + "', which the match does not have");
        }
      }
    }
    problems.addAll(
        problems(
            setup.level(),
            setup.tuning(),
            setup.pilots().size(),
            setup.pilots(),
            Rules.of(setup.rules(), setup.level())));
    return problems;
  }

  private static List<String> problems(
      LevelDef level, TuningSet tuningSet, int players, List<Pilot> pilots, Rules rules) {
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
    int loose =
        level.freeBodies().size()
            + level.containers().size()
            + level.mines().size()
            + level.turrets().size();
    if (loose + players > SimConstants.MAX_LEVEL_A) {
      problems.add(
          "the level has "
              + loose
              + " loose objects, containers, mines and turrets; with "
              + players
              + " ships that is more than the "
              + SimConstants.MAX_LEVEL_A
              + " a world holds (FX_R05.01.01)");
    }
    if (players > level.spawns().size()) {
      problems.add(
          "the level has "
              + level.spawns().size()
              + " start points but "
              + players
              + " are needed");
    }
    // A ship may come back at any start point, so every one must fit the largest ship and let the
    // weakest engine lift off.
    double radius = tuning.shipRadius;
    double engine = tuning.shipThrustAccel;
    if (!pilots.isEmpty()) {
      radius = 0;
      engine = Double.MAX_VALUE;
      for (Pilot pilot : pilots) {
        ShipDef ship = pilot.ship();
        radius = StrictMath.max(radius, ship.radius());
        engine = StrictMath.min(engine, ship.engineForce() / ship.totalMass(ship.fuel()));
      }
    }
    Gravity pullAt =
        new Gravity(
            bodies, new GravityPoints(level.gravityPoints()), new Zones(level.zones()), rules);
    double[] gravity = new double[2];
    for (int i = 0; i < level.spawns().size(); i++) {
      SpawnDef spawn = level.spawns().get(i);
      String where = "spawns[" + i + "]";
      placement(level, walls, bodies, spawn.x(), spawn.y(), radius, true, where, problems);
      pullAt.at(spawn.x(), spawn.y(), gravity);
      double pull =
          StrictMath.sqrt(gravity[0] * gravity[0] + gravity[1] * gravity[1])
              * tuning.gravityShipFactor;
      if (pull > engine) {
        problems.add(
            where
                + ": gravity here is "
                + StrictMath.round(pull)
                + " e/s² with the tuning value gravity.shipFactor at "
                + tuning.gravityShipFactor
                + ", stronger than the ship's engine ("
                + StrictMath.round(engine)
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
    for (ContainerDef container : level.containers()) {
      placement(
          level,
          walls,
          bodies,
          container.x(),
          container.y(),
          container.radius(),
          false,
          "containers[" + container.id() + "]",
          problems);
    }
    for (TurretDef turret : level.turrets()) {
      placement(
          level,
          walls,
          bodies,
          turret.x(),
          turret.y(),
          tuning.turretRadius,
          true,
          "turrets[" + turret.id() + "]",
          problems);
    }
    for (PickupDef pickup : level.pickups()) {
      // A pickup has no circle of its own to collide with: its middle must be where a ship can go.
      placement(
          level,
          walls,
          bodies,
          pickup.x(),
          pickup.y(),
          0,
          false,
          "pickups[" + pickup.id() + "]",
          problems);
    }
    for (MineDef mine : level.mines()) {
      placement(
          level,
          walls,
          bodies,
          mine.x(),
          mine.y(),
          tuning.mineRadius,
          mine.anchored(),
          "mines[" + mine.id() + "]",
          problems);
      if (mine.trigger() < tuning.mineRadius + radius) {
        // A ship would bounce off the mine before it came near enough to set it off.
        problems.add(
            "mines["
                + mine.id()
                + "].trigger: shorter than a ship's reach to touch it, "
                + StrictMath.round(tuning.mineRadius + radius)
                + " e");
      }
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
      boolean fixed,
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
        // A ship must not start where a body will run it over, nor stand there anchored, as a
        // turret or an anchored mine does: nothing pushes it aside. A loose object may lie in a
        // body's path, as long as it does not start inside the body.
        if (fixedCentre && fixed) {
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
