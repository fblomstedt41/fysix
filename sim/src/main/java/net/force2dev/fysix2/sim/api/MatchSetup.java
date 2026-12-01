package net.force2dev.fysix2.sim.api;

import java.util.List;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.RuleSet;
import net.force2dev.fysix2.format.api.TuningSet;
import net.force2dev.fysix2.format.api.WeaponDef;

/**
 * Everything a match starts from. The same setup and the same input always give the same course
 * (FX_R18.09).
 *
 * @param level the level
 * @param tuning the tuning values
 * @param rules the rule set (FX_R09.10)
 * @param weapons the weapons the ship classes may carry, by id
 * @param pilots one per player slot, in slot order; slot i starts at the level's start point i
 * @param seed the seed of everything random in the match
 * @param mode how the match is played and won: {@link #DUEL}, {@link #RACE} or {@link #RACE_FIRST};
 *     the level must name it among its modes, a race of either kind as {@code race} (FX_R09.02)
 */
public record MatchSetup(
    LevelDef level,
    TuningSet tuning,
    RuleSet rules,
    List<WeaponDef> weapons,
    List<Pilot> pilots,
    long seed,
    String mode) {

  /** The last ship or team in play wins (FX_R09.01.01). */
  public static final String DUEL = "duel";

  /** The gates are passed in order on time (FX_R09.01.02). */
  public static final String RACE = "race";

  /**
   * The gates are passed in order, and the race ends when the first ship has passed the last: first
   * to the finish (FX_R09.01.02). It is played on the levels made for races.
   */
  public static final String RACE_FIRST = "race-first";

  /** Copies the lists, and refuses a mode the game does not know. */
  public MatchSetup {
    weapons = List.copyOf(weapons);
    pilots = List.copyOf(pilots);
    if (!DUEL.equals(mode) && !RACE.equals(mode) && !RACE_FIRST.equals(mode)) {
      throw new IllegalArgumentException("unknown mode: " + mode);
    }
  }

  /**
   * The mode a level must name for a match of a mode: a race of either kind needs a level made for
   * races.
   *
   * @param mode the mode of the match
   * @return the mode as levels name it
   */
  public static String levelMode(String mode) {
    return RACE_FIRST.equals(mode) ? RACE : mode;
  }

  /**
   * Tells whether a mode is a race of either kind.
   *
   * @return true for {@link #RACE} and {@link #RACE_FIRST}
   */
  public boolean race() {
    return RACE.equals(mode) || RACE_FIRST.equals(mode);
  }

  /**
   * A duel.
   *
   * @param level the level
   * @param tuning the tuning values
   * @param rules the rule set
   * @param weapons the weapons
   * @param pilots one per player slot
   * @param seed the seed
   */
  public MatchSetup(
      LevelDef level,
      TuningSet tuning,
      RuleSet rules,
      List<WeaponDef> weapons,
      List<Pilot> pilots,
      long seed) {
    this(level, tuning, rules, weapons, pilots, seed, DUEL);
  }
}
