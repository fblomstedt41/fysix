package net.force2dev.fysix2.editorcore.api;

import java.util.List;
import net.force2dev.fysix2.editorcore.internal.Checks;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.TuningSet;

/**
 * Lists what is wrong with a level (FX_R11.12), as the editor shows it while the level is built.
 *
 * <p>Errors: a start point in a wall or a body, in the path of a moving body or outside the field,
 * or where gravity is stronger than the ship's engine (the simulation's own check, {@code
 * Simulations.check}); a reference to a body that is missing, or bodies that circle each other; a
 * zone that lies wholly inside walls; a mode without what it needs (a duel two start points, a race
 * a gate); and what would make the file unreadable ({@code LevelChecks.structure}), of which only
 * the first is found, since the format stops there. Warnings: a body whose path crosses a wall, the
 * path of another body, or a body that stands still (FX_R11.27).
 *
 * <p>Goals and events, which can point at objects and zones that are missing, come with the
 * missions in W7.
 */
public final class LevelCheck {

  private LevelCheck() {}

  /**
   * Checks a level.
   *
   * @param level the level, which may be unfinished
   * @param tuning the tuning values it is played with, for the strength of the engine and the size
   *     of the ship
   * @return the problems, errors first, each naming its object; empty when there is nothing to
   *     report
   */
  public static List<Problem> check(LevelDef level, TuningSet tuning) {
    return Checks.problems(level, tuning);
  }
}
