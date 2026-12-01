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
 * @param mode how the match is played and won: {@link #DUEL} or {@link #RACE}; the level must name
 *     it among its modes (FX_R09.02)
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

  /** Copies the lists, and refuses a mode the game does not know. */
  public MatchSetup {
    weapons = List.copyOf(weapons);
    pilots = List.copyOf(pilots);
    if (!DUEL.equals(mode) && !RACE.equals(mode)) {
      throw new IllegalArgumentException("unknown mode: " + mode);
    }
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
