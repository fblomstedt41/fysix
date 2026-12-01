package net.force2dev.fysix2.editorcore.api;

import java.util.List;
import net.force2dev.fysix2.editorcore.internal.Checks;
import net.force2dev.fysix2.format.api.LevelDef;

/**
 * Lists what is wrong with a level (FX_R11.12), as the editor shows it while the level is built.
 *
 * <p>Errors: a start point in a wall or a body, in the path of a moving body or outside the field,
 * or where gravity is stronger than the Fighter's engine, under any of the game's rule sets, in any
 * mode the level names (the simulation's own check of a match, {@code Simulations.check}); a
 * reference to a body that is missing, or bodies that circle each other; a zone that lies wholly
 * inside walls; a mode without what it needs (a start point for each player the game seats, a race
 * a gate); a number that is infinite or not a number; and what would make the file unreadable
 * ({@code LevelChecks.structure}), of which only the first is found, since the format stops there.
 * Warnings: a body whose path crosses a wall, the path of another body, or a body that stands still
 * (FX_R11.27).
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
   * @param play what the level is played with: the tuning values, the Fighter, the rule sets and
   *     the weapons
   * @return the problems, errors first, each naming its object; empty when there is nothing to
   *     report
   */
  public static List<Problem> check(LevelDef level, PlayData play) {
    return Checks.problems(level, play);
  }
}
