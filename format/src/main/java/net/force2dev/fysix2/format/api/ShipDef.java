package net.force2dev.fysix2.format.api;

import java.util.List;

/**
 * A ship class: how it looks and how it flies (FX_R03.01). Masses are in mass units, which only
 * matter relative to each other; a force divided by a mass is an acceleration in e/s².
 *
 * @param formatVersion version of the file format, see {@link FormatVersion}
 * @param id name of the ship class
 * @param shape outline as a closed polygon in e, with the nose along the positive x axis and the
 *     origin at the centre of mass (FX_R03.11)
 * @param radius radius of the circle the ship collides and is hit with, in e (FX_R03.03)
 * @param mass mass of the hull and its equipment, without fuel
 * @param engineForce the engine's force at full throttle; the acceleration is this divided by the
 *     ship's total mass (FX_R03.02)
 * @param turnRate full rotation speed, in degrees per second
 * @param hull hull points; at zero the ship is destroyed
 * @param shield shield points, taken before the hull
 * @param shieldDelay seconds without damage before the shield starts to recharge
 * @param shieldRate shield points recharged per second, drawn from the energy
 * @param energy energy points, used by the shield's recharge and by energy weapons
 * @param energyRate energy points recharged per second
 * @param fuel how much fuel the tank holds
 * @param fuelMass the mass of one unit of fuel
 * @param weapons the weapons on the ship's mounts, by id; the first is the primary weapon
 */
public record ShipDef(
    int formatVersion,
    String id,
    List<Point> shape,
    double radius,
    double mass,
    double engineForce,
    double turnRate,
    double hull,
    double shield,
    double shieldDelay,
    double shieldRate,
    double energy,
    double energyRate,
    double fuel,
    double fuelMass,
    List<String> weapons) {

  /** Copies the lists. */
  public ShipDef {
    shape = List.copyOf(shape);
    weapons = List.copyOf(weapons);
  }

  /**
   * The ship's mass with a given amount of fuel in the tank.
   *
   * @param fuelLeft the fuel in the tank
   * @return the total mass
   */
  public double totalMass(double fuelLeft) {
    return mass + fuelLeft * fuelMass;
  }
}
