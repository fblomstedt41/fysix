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
 */
public record MatchSetup(
    LevelDef level,
    TuningSet tuning,
    RuleSet rules,
    List<WeaponDef> weapons,
    List<Pilot> pilots,
    long seed) {

  /** Copies the lists. */
  public MatchSetup {
    weapons = List.copyOf(weapons);
    pilots = List.copyOf(pilots);
  }
}
