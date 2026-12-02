package net.force2dev.fysix2.sim.internal;

import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.format.api.BodyDef;
import net.force2dev.fysix2.format.api.FormatException;
import net.force2dev.fysix2.format.api.FreeBodyDef;
import net.force2dev.fysix2.format.api.GateDef;
import net.force2dev.fysix2.format.api.LevelChecks;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.OrbitDef;
import net.force2dev.fysix2.format.api.ShipDef;
import net.force2dev.fysix2.format.api.SpawnDef;
import net.force2dev.fysix2.format.api.TuningSet;
import net.force2dev.fysix2.format.api.WeaponDef;
import net.force2dev.fysix2.sim.api.Ability;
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
    return problems(level, tuningSet, players, List.of(), List.of(), Rules.lab(level));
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
            setup.weapons(),
            Rules.of(setup.rules(), setup.level())));
    return problems;
  }

  private static List<String> problems(
      LevelDef level,
      TuningSet tuningSet,
      int players,
      List<Pilot> pilots,
      List<WeaponDef> weapons,
      Rules rules) {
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
    try {
      LevelChecks.structure(level, "the level");
    } catch (FormatException e) {
      // A malformed level cannot be built: its field may not fit in memory, or a body's reach be
      // negative. The format's own words say what is wrong.
      return failed(e, problems);
    }
    Tuning tuning = new Tuning(tuningSet);
    Walls walls = new Walls(level.walls(), level.width(), level.height());
    Bodies bodies = new Bodies(level.bodies());
    bodies.update(0);
    if (players < 1) {
      problems.add("at least one player slot is needed");
    }
    if (level.freeBodies().size() + players > SimConstants.MAX_LEVEL_A) {
      problems.add(
          "the level has "
              + level.freeBodies().size()
              + " loose objects; with "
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
        // As laden as the pilot starts: the equipment and the rounds weigh (FX_R03.06).
        engine = StrictMath.min(engine, ship.engineForce() / laden(pilot, weapons));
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
      liftOff(pullAt, spawn.x(), spawn.y(), engine, tuning, gravity, where, problems);
    }
    if (level.modes().contains(MatchSetup.RACE)) {
      // A racer that runs dry or is lost comes back at its last gate's centre (FX_R09.05).
      for (GateDef gate : level.gates()) {
        String where = "gates[" + gate.id() + "] (where a racer comes back)";
        // A racer already there is pushed two radii aside, and must have room there too; and the
        // one who comes back must be able to leave (flight lab W5, round 2, D2 and D3).
        placement(level, walls, bodies, gate.x(), gate.y(), 3 * radius + 1, false, where, problems);
        liftOff(pullAt, gate.x(), gate.y(), engine, tuning, gravity, where, problems);
      }
    }
    if (LevelDef.EDGE_WRAP.equals(level.edge())) {
      seams(level, walls, radius, "a ship", problems);
      List<Double> radii = new ArrayList<>();
      for (FreeBodyDef free : level.freeBodies()) {
        if (!radii.contains(free.radius())) {
          radii.add(free.radius());
          seams(level, walls, free.radius(), "freeBodies[" + free.id() + "]", problems);
        }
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

  /**
   * Where the edge wraps, what leaves the field on one side comes in on the other at the same place
   * along the edge. It must not come in inside a wall, which it could not leave (FX_R04.19): each
   * place along a seam must be as open on one side as on the other, for an object of the radius.
   * Places are tried at half the radius apart, and the first of each side is named.
   */
  private static void seams(
      LevelDef level, Walls walls, double radius, String what, List<String> problems) {
    double step = StrictMath.max(radius / 2, 1);
    double w = level.width();
    double h = level.height();
    seam(
        walls,
        radius,
        step,
        w,
        (t, d) -> new double[] {t, h - d},
        (t, d) -> new double[] {t, d},
        what + ": what leaves through the top at x = %d comes in inside a wall at the bottom",
        what + ": what leaves through the bottom at x = %d comes in inside a wall at the top",
        problems);
    seam(
        walls,
        radius,
        step,
        h,
        (t, d) -> new double[] {w - d, t},
        (t, d) -> new double[] {d, t},
        what + ": what leaves through the right at y = %d comes in inside a wall at the left",
        what + ": what leaves through the left at y = %d comes in inside a wall at the right",
        problems);
  }

  /** One seam: the side a place is on, and the side it comes in on across the seam. */
  private static void seam(
      Walls walls,
      double radius,
      double step,
      double length,
      java.util.function.BiFunction<Double, Double, double[]> high,
      java.util.function.BiFunction<Double, Double, double[]> low,
      String outHigh,
      String outLow,
      List<String> problems) {
    Probe highSide = new Probe(walls, radius);
    Probe lowSide = new Probe(walls, radius);
    boolean highNamed = false;
    boolean lowNamed = false;
    for (double t = 0; t <= length && !(highNamed && lowNamed); t += step) {
      boolean highOpen = highSide.open(high.apply(t, radius));
      boolean lowOpen = lowSide.open(low.apply(t, radius));
      if (highOpen && !lowOpen && !highNamed) {
        problems.add(String.format(java.util.Locale.ROOT, outHigh, StrictMath.round(t)));
        highNamed = true;
      } else if (lowOpen && !highOpen && !lowNamed) {
        problems.add(String.format(java.util.Locale.ROOT, outLow, StrictMath.round(t)));
        lowNamed = true;
      }
    }
  }

  /**
   * Whether an object of a radius can be at the places along one side of a seam, tried in order.
   * The grid tells whether an edge is near. Whether the place is inside a wall is asked of every
   * wall only at the first place, and after a step that a wall edge crosses: with no edge across
   * the step, two places are both inside or both outside (architecture review W5, rounds 2 and 3,
   * D4). This holds however far apart the places are, so a small object costs no more than a large
   * one.
   */
  private static final class Probe {
    private final Walls walls;
    private final double radius;
    private final int[] near;
    private boolean known;
    private boolean inside;
    private double lastX;
    private double lastY;

    Probe(Walls walls, double radius) {
      this.walls = walls;
      this.radius = radius;
      this.near = new int[walls.edgeCount];
    }

    boolean open(double[] place) {
      double x = place[0];
      double y = place[1];
      if (!known || walls.edgeCrosses(lastX, lastY, x, y, near)) {
        inside = walls.contains(x, y);
        known = true;
      }
      lastX = x;
      lastY = y;
      return !inside && !walls.edgeWithin(x, y, radius, near);
    }
  }

  /** The mass a pilot's ship starts with: hull, a full tank, its equipment and its rounds. */
  private static double laden(Pilot pilot, List<WeaponDef> weapons) {
    ShipDef ship = pilot.ship();
    double mass = ship.totalMass(ship.fuel());
    if (pilot.ability() != Ability.NONE) {
      mass += ship.equipment().get(pilot.ability().item());
    }
    for (int w = 0; w < pilot.rounds().size(); w++) {
      mass += pilot.rounds().get(w) * Ships.shotMass(weapons, ship.weapons().get(w));
    }
    return mass;
  }

  /** A place where gravity is stronger than the weakest engine is a problem (FX_R07.09). */
  private static void liftOff(
      Gravity pullAt,
      double x,
      double y,
      double engine,
      Tuning tuning,
      double[] gravity,
      String where,
      List<String> problems) {
    pullAt.at(x, y, gravity);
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

  /** Hands the format's refusal on to the caller as the one problem that can be judged. */
  private static List<String> failed(FormatException e, List<String> problems) {
    problems.add(e.getMessage());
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
