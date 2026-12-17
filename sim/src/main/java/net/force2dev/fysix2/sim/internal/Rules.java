package net.force2dev.fysix2.sim.internal;

import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.RuleSet;
import net.force2dev.fysix2.sim.api.SimConstants;

/** The rules of play in force for a match: from its rule set and its level. */
final class Rules {

  /** All gravity is this strong. */
  final double gravityFactor;

  /** The pull in a fixed direction over the whole field, in e/s², before {@link #gravityFactor}. */
  final double uniformX;

  final double uniformY;

  /** Whether the engine is held back above the soft cap, and speed above it falls back. */
  final boolean softCap;

  /** Whether bodies give their slingshot bonus. */
  final boolean slingBonus;

  /** Whether weapons can be fired. */
  final boolean weapons;

  /** Everything that hurts a ship hurts it by this much. */
  final double damageFactor;

  /** Whether a ship's own shots can hit it, after the delay of the tuning values. */
  final boolean selfHit;

  /** Whether shots hurt ships of the same team. */
  final boolean friendlyFire;

  /** Whether fuel is used up. */
  final boolean fuel;

  /** The length of a match in steps; 0 for no limit. */
  final long timeLimitSteps;

  /** Whether the match ends when one team is left: true for a match, false for the flight lab. */
  final boolean lastStanding;

  /** Whether any contact with a wall destroys a ship: the level's or the rule set's say. */
  final boolean deadlyWalls;

  /** Whether one hit by a shot destroys a ship, whatever its shield and hull (FX_R06.12). */
  final boolean oneHit;

  /** The one weapon every player's ship carries, or null for the classes' own (FX_R06.12). */
  final String onlyWeapon;

  /** Whether every ship's shield lies in four parts, each knocked out on its own (FX_R06.11). */
  final boolean shieldsInDirections;

  private Rules(RuleSet set, LevelDef level) {
    this.oneHit = set != null && set.oneHit();
    this.shieldsInDirections = set != null && set.shieldsInDirections();
    this.onlyWeapon = set == null ? null : set.onlyWeapon();
    this.gravityFactor = set == null ? 1.0 : set.gravityFactor();
    this.uniformX = level.uniformGravity().x();
    this.uniformY = level.uniformGravity().y();
    this.softCap = set == null || set.softCap();
    this.slingBonus = set == null || set.slingBonus();
    this.weapons = set != null && set.weapons();
    this.damageFactor = set == null ? 0 : set.damageFactor();
    this.selfHit = set != null && set.selfHit();
    this.friendlyFire = set != null && set.friendlyFire();
    this.deadlyWalls = level.deadlyWalls() || (set != null && set.deadlyWalls());
    this.timeLimitSteps =
        set == null ? 0 : StrictMath.round(set.timeLimit() * SimConstants.TICKS_PER_SECOND);
    this.lastStanding = set != null;
    this.fuel = set != null && set.fuel();
  }

  /**
   * The rules of the flight lab: gravity, the soft cap and the slingshot bonus as the level and the
   * tuning values say; no weapons and no damage.
   */
  static Rules lab(LevelDef level) {
    return new Rules(null, level);
  }

  /** The rules of a match. */
  static Rules of(RuleSet set, LevelDef level) {
    return new Rules(set, level);
  }

  /** Adds the rules to a state sum, in a fixed order. */
  long hash(long hash) {
    long h = hash;
    for (double value :
        new double[] {gravityFactor, uniformX, uniformY, damageFactor, timeLimitSteps}) {
      h = StateHash.mix(h, Double.doubleToLongBits(value));
    }
    for (boolean on :
        new boolean[] {
          softCap, slingBonus, weapons, selfHit, friendlyFire, deadlyWalls, lastStanding, fuel
        }) {
      h = StateHash.mix(h, on ? 1 : 0);
    }
    // Only when set, so that every sum of a match under rules without them holds (0113).
    if (oneHit) {
      h = StateHash.mix(h, -1);
    }
    if (onlyWeapon != null) {
      h = StateHash.mix(h, -2 - onlyWeapon.length());
      for (int c = 0; c < onlyWeapon.length(); c++) {
        h = StateHash.mix(h, onlyWeapon.charAt(c));
      }
    }
    // Only when set, as the two above (docs/adr/0114).
    if (shieldsInDirections) {
      h = StateHash.mix(h, -1_000_001);
    }
    return h;
  }
}
