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
 * @param ammoCost the rounds of ammunition one shot takes, whole; 0 for a weapon that takes none. A
 *     round weighs what its shot weighs (FX_R03.06)
 * @param maxLive the most shots of this weapon one ship may have in the air (FX_R06.03)
 * @param blastImpulse the impulse of the shockwave a shot sets off where it ends, as a bomb's does
 *     (FX_R06.04.07); 0 for a shot that does not explode
 * @param blastReach how far that shockwave reaches; 0 when there is none
 * @param blastDamagePerImpulse what that shockwave does to a ship near its centre, per unit of
 *     impulse (`0040`); a bomb pushes more than it hurts
 * @param mine the mine the weapon lays instead of firing a shot, as the minelayer's does
 *     (FX_R06.04.06); null for a weapon that fires shots. For a weapon that lays mines, {@code
 *     life} is how long a mine lies before it is gone, {@code maxLive} how many of one ship's mines
 *     may lie at once, {@code muzzleSpeed} how fast a mine that is not anchored leaves the ship
 *     backward, and the blast is the mine's; a mine hurts by its blast alone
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
    int maxLive,
    double blastImpulse,
    double blastReach,
    double blastDamagePerImpulse,
    LaidMineDef mine) {

  /**
   * A weapon that fires shots, as format 2 had it.
   *
   * @param formatVersion version of the file format
   * @param id name of the weapon
   * @param muzzleSpeed speed of a shot relative to the ship that fires it, in e/s
   * @param fireRate shots per second while the button is held
   * @param shotMass mass of one shot
   * @param shotRadius radius of a shot, in e
   * @param damage damage of a hit
   * @param impactDamage damage added per unit of kinetic energy in the hit
   * @param life seconds a shot lives
   * @param gravityFactor how much of gravity a shot feels, 0 to 2
   * @param energyCost energy one shot takes from the ship
   * @param ammoCost ammunition one shot takes
   * @param maxLive the most shots of this weapon one ship may have in the air
   * @param blastImpulse the impulse of the shockwave a shot sets off where it ends
   * @param blastReach how far that shockwave reaches
   * @param blastDamagePerImpulse what that shockwave does to a ship near its centre
   */
  public WeaponDef(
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
      int maxLive,
      double blastImpulse,
      double blastReach,
      double blastDamagePerImpulse) {
    this(
        formatVersion,
        id,
        muzzleSpeed,
        fireRate,
        shotMass,
        shotRadius,
        damage,
        impactDamage,
        life,
        gravityFactor,
        energyCost,
        ammoCost,
        maxLive,
        blastImpulse,
        blastReach,
        blastDamagePerImpulse,
        null);
  }

  /**
   * A weapon whose shots do not explode.
   *
   * @param formatVersion version of the file format
   * @param id name of the weapon
   * @param muzzleSpeed speed of a shot relative to the ship that fires it, in e/s
   * @param fireRate shots per second while the button is held
   * @param shotMass mass of one shot
   * @param shotRadius radius of a shot, in e
   * @param damage damage of a hit
   * @param impactDamage damage added per unit of kinetic energy in the hit
   * @param life seconds a shot lives
   * @param gravityFactor how much of gravity a shot feels, 0 to 2
   * @param energyCost energy one shot takes from the ship
   * @param ammoCost ammunition one shot takes
   * @param maxLive the most shots of this weapon one ship may have in the air
   */
  public WeaponDef(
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
      int maxLive) {
    this(
        formatVersion,
        id,
        muzzleSpeed,
        fireRate,
        shotMass,
        shotRadius,
        damage,
        impactDamage,
        life,
        gravityFactor,
        energyCost,
        ammoCost,
        maxLive,
        0,
        0,
        0,
        null);
  }

  /**
   * Tells whether a shot of this weapon sets off a shockwave where it ends.
   *
   * @return true for a bomb; false for a weapon that lays mines, whose mines explode instead
   */
  public boolean explodes() {
    return blastImpulse > 0 && mine == null;
  }

  /**
   * Tells whether the weapon lays mines instead of firing shots (FX_R06.04.06).
   *
   * @return true for the minelayer's weapon
   */
  public boolean laysMines() {
    return mine != null;
  }
}
