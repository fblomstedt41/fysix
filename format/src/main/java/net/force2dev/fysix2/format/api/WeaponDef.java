package net.force2dev.fysix2.format.api;

/**
 * A weapon: what it fires and what that costs (FX_R06.02).
 *
 * @param formatVersion version of the file format, see {@link FormatVersion}
 * @param id name of the weapon
 * @param muzzleSpeed speed of a shot relative to the ship that fires it, in e/s (FX_R06.01)
 * @param fireRate shots per second while the button is held
 * @param shotMass mass of one shot, in the mass units of the ship classes
 * @param shotRadius radius of a shot, in e
 * @param damage damage of a hit, before the share that comes from the speed of the hit
 * @param impactDamage damage added per unit of kinetic energy in the hit, measured against the
 *     motion of what is hit (FX_R06.06)
 * @param life seconds a shot lives
 * @param gravityFactor how much of gravity a shot feels, 0 to 2 (FX_R05.11)
 * @param energyCost energy one shot takes from the ship
 * @param ammoCost ammunition one shot takes; no ship carries ammunition yet, so it must be 0
 * @param maxLive the most shots of this weapon one ship may have in the air (FX_R06.03)
 */
public record WeaponDef(
    int formatVersion,
    String id,
    double muzzleSpeed,
    double fireRate,
    double shotMass,
    double shotRadius,
    double damage,
    double impactDamage,
    double life,
    double gravityFactor,
    double energyCost,
    double ammoCost,
    int maxLive) {}
