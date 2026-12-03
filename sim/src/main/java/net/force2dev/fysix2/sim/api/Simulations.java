package net.force2dev.fysix2.sim.api;

import java.util.List;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.TuningSet;
import net.force2dev.fysix2.sim.internal.LevelRules;
import net.force2dev.fysix2.sim.internal.Tuning;
import net.force2dev.fysix2.sim.internal.World;

/** Creates simulations and checks that a level can be played. */
public final class Simulations {

  private Simulations() {}

  /**
   * Lists what makes a level unplayable under the given tuning. It never throws, whatever the level
   * holds: a level the format would refuse ({@link
   * net.force2dev.fysix2.format.api.LevelChecks#structure}) gives the format's message as its one
   * problem. Otherwise it lists:
   *
   * <ul>
   *   <li>a start point inside a wall or a body, in the path of a moving body, outside the field,
   *       or where gravity is stronger than the ship's engine (FX_R07.09);
   *   <li>a loose object, container, mine or turret that starts inside a wall or a body, or a
   *       pickup whose middle does; a turret or an anchored mine in the path of a moving body; a
   *       mine whose trigger is shorter than a ship's reach to touch it; and more loose objects,
   *       containers, mines and turrets than level A holds with the ships;
   *   <li>on a level for races, a gate whose centre, where a racer comes back, is inside a wall or
   *       a body or outside the field (FX_R09.05);
   *   <li>where the edge wraps, a place along a seam that is open on one side and walled on the
   *       other, for a ship or a loose object, which would come in inside the wall (FX_R04.19);
   *   <li>since W7 (docs/adr/0068): a door whose end lies outside the field; anything placed where
   *       a door can come, every door counted as a wall closed; a cargo inside or touching a wall,
   *       a body or a door; an anchored loose object that starts moving, or an anchored loose
   *       object or container in the path of a moving body; and cargo counted in level A.
   * </ul>
   *
   * @param level the level
   * @param tuning the tuning values the level is to be played with
   * @param players the number of player slots wanted
   * @return the problems, each naming the offending entry; empty when the level can be played
   */
  public static List<String> check(LevelDef level, TuningSet tuning, int players) {
    return LevelRules.problems(level, tuning, players);
  }

  /**
   * Lists what makes a match unplayable: what {@link #check(LevelDef, TuningSet, int)} finds for
   * any of its ship classes, a level not made for the match's mode, and a ship class or a turret
   * that carries a weapon the match does not have. Every start point must fit the largest ship and
   * let the weakest engine lift off, since a ship may come back at any of them; the engine is
   * weighed down by the equipment and the rounds each pilot starts with (FX_R03.06). Like the other
   * check it never throws.
   *
   * @param setup the match
   * @return the problems; empty when the match can be played
   */
  public static List<String> check(MatchSetup setup) {
    return LevelRules.problems(setup);
  }

  /**
   * Creates a match at tick 0: one ship per pilot, of the pilot's class, at the level's start
   * points, under the setup's rules.
   *
   * @param setup the match
   * @return the simulation
   * @throws IllegalArgumentException listing every problem when {@link #check(MatchSetup)} finds
   *     any
   */
  public static Simulation create(MatchSetup setup) {
    List<String> problems = check(setup);
    if (!problems.isEmpty()) {
      throw new IllegalArgumentException(
          "the match on '"
              + setup.level().name()
              + "' cannot be played: "
              + String.join("; ", problems));
    }
    return new World(setup);
  }

  /**
   * The names of the tuning values the simulation uses. A value with any other name is refused.
   *
   * @return the names, in a fixed order
   */
  public static List<String> tuningNames() {
    return Tuning.names();
  }

  /**
   * Says what is wrong with giving a tuning value to the simulation, so that a program can ask
   * before it sends the command.
   *
   * @param name the name of the value
   * @param value the value
   * @return the problem in words, or an empty text when the simulation would take the value
   */
  public static String tuningProblem(String name, double value) {
    String problem = Tuning.problem(name, value);
    return problem == null ? "" : problem;
  }

  /**
   * Creates a simulation at tick 0 with the seed 0. See {@link #create(LevelDef, TuningSet, int,
   * long)}.
   *
   * @param level the level
   * @param tuning the tuning values
   * @param players the number of player slots, at least 1
   * @return the simulation
   * @throws IllegalArgumentException listing every problem when {@link #check} finds any
   */
  public static Simulation create(LevelDef level, TuningSet tuning, int players) {
    return create(level, tuning, players, 0L);
  }

  /**
   * Creates a simulation at tick 0, with one ship per player slot at the level's start points.
   *
   * @param level the level
   * @param tuning the tuning values
   * @param players the number of player slots, at least 1
   * @param seed the seed of everything random in the match; the same level, tuning values, seed and
   *     input always give the same course (FX_R18.09). Nothing in the simulation is random yet, but
   *     the seed is part of its state from the start so that recordings carry it.
   * @return the simulation
   * @throws IllegalArgumentException listing every problem when {@link #check} finds any, so that
   *     an unplayable level never starts
   */
  public static Simulation create(LevelDef level, TuningSet tuning, int players, long seed) {
    List<String> problems = check(level, tuning, players);
    if (!problems.isEmpty()) {
      throw new IllegalArgumentException(
          "level '" + level.name() + "' cannot be played: " + String.join("; ", problems));
    }
    return new World(level, tuning, players, seed);
  }
}
