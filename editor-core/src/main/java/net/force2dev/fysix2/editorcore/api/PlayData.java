package net.force2dev.fysix2.editorcore.api;

import java.util.List;
import net.force2dev.fysix2.format.api.RuleSet;
import net.force2dev.fysix2.format.api.ShipDef;
import net.force2dev.fysix2.format.api.TuningSet;
import net.force2dev.fysix2.format.api.WeaponDef;

/**
 * What a level is played with, as the game reads it from its data files: the check judges a level
 * with these, as the game does before a match (FX_R11.12).
 *
 * @param tuning the tuning values, {@code data/tuning.json}
 * @param fighter the Fighter's ship class, {@code data/ships/fighter.json}
 * @param ruleSets the rule sets the game offers, {@code data/rules/}; a start point must do under
 *     every one, at least one
 * @param weapons the weapons the game has, {@code data/weapons/}
 * @param players how many players the game seats on a level, each with a Fighter: a level the game
 *     offers must have a start point for each; the game checks its levels with four
 */
public record PlayData(
    TuningSet tuning,
    ShipDef fighter,
    List<RuleSet> ruleSets,
    List<WeaponDef> weapons,
    int players) {

  /** Copies the lists, and refuses data without a rule set or a player. */
  public PlayData {
    ruleSets = List.copyOf(ruleSets);
    weapons = List.copyOf(weapons);
    if (tuning == null || fighter == null || ruleSets.isEmpty() || players < 1) {
      throw new IllegalArgumentException(
          "a level is played with tuning, a ship, a rule set and a player");
    }
  }
}
