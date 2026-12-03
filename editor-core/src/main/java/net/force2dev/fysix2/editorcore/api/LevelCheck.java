package net.force2dev.fysix2.editorcore.api;

import java.util.List;
import net.force2dev.fysix2.editorcore.internal.Checks;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.MissionDef;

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
 * <p>A level edited with a mission is checked with it ({@link #check(LevelDef, MissionDef,
 * PlayData)}): goals and events that name objects and zones that are missing, or of another kind,
 * are errors (FX_R10.12), as is anything else that stops the mission being played.
 *
 * <p>A level made for missions only is played in no match without its mission. Its first start
 * point, and its computer ships, are judged all the same (docs/adr/0074): by the mission's match
 * when a mission that is whole is in hand, with the ship the mission starts the player in; and
 * otherwise by the simulation's check of the level by itself, with one ship and the engine of the
 * tuning values, so that a start point in a wall is listed while the mission is still being built
 * or is not there.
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

  /**
   * Checks a level with the mission it is edited with (docs/adr/0071): the level's problems, and
   * the mission's, each of which begins with {@code "mission: "} or names the level's object it is
   * about. The mission's are the format's check of it by itself (its first problem only), each name
   * it holds that the level lacks or has of another kind, and the simulation's check of the mission
   * played on the level under each rule set.
   *
   * @param level the level, which may be unfinished
   * @param mission the mission, which may be unfinished; null for none, which checks the level only
   * @param play what the level is played with
   * @return the problems, errors first; empty when there is nothing to report
   */
  public static List<Problem> check(LevelDef level, MissionDef mission, PlayData play) {
    return Checks.problems(level, mission, play);
  }
}
