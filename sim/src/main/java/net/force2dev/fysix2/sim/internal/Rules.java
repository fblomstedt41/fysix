package net.force2dev.fysix2.sim.internal;

import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.RuleSet;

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

  private Rules(double gravityFactor, LevelDef level, boolean softCap, boolean slingBonus) {
    this.gravityFactor = gravityFactor;
    this.uniformX = level.uniformGravity().x();
    this.uniformY = level.uniformGravity().y();
    this.softCap = softCap;
    this.slingBonus = slingBonus;
  }

  /** The rules of the flight lab: everything as the level and the tuning values say. */
  static Rules lab(LevelDef level) {
    return new Rules(1.0, level, true, true);
  }

  /** The rules of a match. */
  static Rules of(RuleSet set, LevelDef level) {
    return new Rules(set.gravityFactor(), level, set.softCap(), set.slingBonus());
  }
}
