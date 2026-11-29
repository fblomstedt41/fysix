package net.force2dev.fysix2.format.internal;

import net.force2dev.fysix2.format.api.FormatException;
import net.force2dev.fysix2.format.api.RuleSet;
import net.force2dev.fysix2.format.api.ShipDef;
import net.force2dev.fysix2.format.api.WeaponDef;

/** Rejects ship classes, weapons and rule sets whose values the game has no meaning for. */
public final class DataChecks {

  private DataChecks() {}

  private static void require(boolean ok, String source, String problem) {
    if (!ok) {
      throw new FormatException(source, problem);
    }
  }

  private static boolean positive(double value) {
    return value > 0 && Double.isFinite(value);
  }

  private static boolean notNegative(double value) {
    return value >= 0 && Double.isFinite(value);
  }

  /**
   * Checks a ship class.
   *
   * @param ship the class
   * @param source name used in the error message
   * @return the same class
   * @throws FormatException naming the first value that is wrong
   */
  public static ShipDef ship(ShipDef ship, String source) {
    require(ship.shape().size() >= 3, source, "shape: a ship outline needs at least three points");
    require(positive(ship.radius()), source, "radius: must be positive");
    require(positive(ship.mass()), source, "mass: must be positive");
    require(notNegative(ship.engineForce()), source, "engineForce: must not be negative");
    require(notNegative(ship.turnRate()), source, "turnRate: must not be negative");
    require(positive(ship.hull()), source, "hull: must be positive");
    require(notNegative(ship.shield()), source, "shield: must not be negative");
    require(notNegative(ship.shieldDelay()), source, "shieldDelay: must not be negative");
    require(notNegative(ship.shieldRate()), source, "shieldRate: must not be negative");
    require(notNegative(ship.energy()), source, "energy: must not be negative");
    require(notNegative(ship.energyRate()), source, "energyRate: must not be negative");
    require(notNegative(ship.fuel()), source, "fuel: must not be negative");
    require(notNegative(ship.fuelMass()), source, "fuelMass: must not be negative");
    for (String weapon : ship.weapons()) {
      require(weapon != null && !weapon.isBlank(), source, "weapons: an empty name");
    }
    return ship;
  }

  /**
   * Checks a weapon.
   *
   * @param weapon the weapon
   * @param source name used in the error message
   * @return the same weapon
   * @throws FormatException naming the first value that is wrong
   */
  public static WeaponDef weapon(WeaponDef weapon, String source) {
    require(notNegative(weapon.muzzleSpeed()), source, "muzzleSpeed: must not be negative");
    require(positive(weapon.fireRate()), source, "fireRate: must be positive");
    require(positive(weapon.shotMass()), source, "shotMass: must be positive");
    require(positive(weapon.shotRadius()), source, "shotRadius: must be positive");
    require(notNegative(weapon.damage()), source, "damage: must not be negative");
    require(notNegative(weapon.impactDamage()), source, "impactDamage: must not be negative");
    require(positive(weapon.life()), source, "life: must be positive");
    require(
        weapon.gravityFactor() >= 0 && weapon.gravityFactor() <= 2,
        source,
        "gravityFactor: must be 0 to 2");
    require(notNegative(weapon.energyCost()), source, "energyCost: must not be negative");
    require(weapon.ammoCost() == 0, source, "ammoCost: no ship carries ammunition yet; use 0");
    require(weapon.maxLive() >= 1, source, "maxLive: at least one shot");
    return weapon;
  }

  /**
   * Checks a rule set.
   *
   * @param rules the rule set
   * @param source name used in the error message
   * @return the same rule set
   * @throws FormatException naming the first value that is wrong
   */
  public static RuleSet rules(RuleSet rules, String source) {
    require(!rules.name().isBlank(), source, "name: must not be empty");
    require(rules.lives() >= 1 && rules.lives() <= 99, source, "lives: must be 1 to 99");
    require(notNegative(rules.timeLimit()), source, "timeLimit: must not be negative");
    require(
        rules.damageFactor() >= 0 && rules.damageFactor() <= 10,
        source,
        "damageFactor: must be 0 to 10");
    require(
        rules.gravityFactor() >= 0 && rules.gravityFactor() <= 2,
        source,
        "gravityFactor: must be 0 to 2");
    require(
        rules.gameSpeed() >= 0.5 && rules.gameSpeed() <= 1.5,
        source,
        "gameSpeed: must be 0.5 to 1.5");
    return rules;
  }
}
