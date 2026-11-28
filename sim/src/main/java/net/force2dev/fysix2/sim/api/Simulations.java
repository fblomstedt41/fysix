package net.force2dev.fysix2.sim.api;

import java.util.List;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.TuningSet;
import net.force2dev.fysix2.sim.internal.LevelRules;
import net.force2dev.fysix2.sim.internal.World;

/** Creates simulations and checks that a level can be played. */
public final class Simulations {

  private Simulations() {}

  /**
   * Lists what makes a level unplayable under the given tuning: a start point inside a wall or a
   * body, in the path of a moving body, outside the field, or where gravity is stronger than the
   * ship's engine; a loose object that starts inside a wall or a body (FX_R07.09).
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
   * Creates a simulation at tick 0, with one ship per player slot at the level's start points.
   *
   * @param level the level
   * @param tuning the tuning values
   * @param players the number of player slots, at least 1
   * @return the simulation
   * @throws IllegalArgumentException listing every problem when {@link #check} finds any, so that
   *     an unplayable level never starts
   */
  public static Simulation create(LevelDef level, TuningSet tuning, int players) {
    List<String> problems = check(level, tuning, players);
    if (!problems.isEmpty()) {
      throw new IllegalArgumentException(
          "level '" + level.name() + "' cannot be played: " + String.join("; ", problems));
    }
    return new World(level, tuning, players);
  }
}
