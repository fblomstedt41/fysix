package net.force2dev.fysix2.format.api;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * A ship class: how it looks and how it flies (FX_R03.01). Masses are in mass units, which only
 * matter relative to each other; a force divided by a mass is an acceleration in e/s².
 *
 * @param formatVersion version of the file format, see {@link FormatVersion}
 * @param id name of the ship class
 * @param shape outline as a closed polygon in e, with the nose along the positive x axis and the
 *     origin at the centre of mass (FX_R03.11)
 * @param radius radius of the circle the ship collides and is hit with, in e (FX_R03.03)
 * @param mass mass of the hull, without equipment, ammunition or fuel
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
 * @param equipment the equipment the class can carry, by name, with the mass each adds: one of
 *     {@link #EQUIPMENT}. The pilot carries one of them, or none (FX_R03.06, FX_R03.07). Since
 *     format 4 a class may carry the jump and the shield pulse (FX_R06.04.11, FX_R06.04.12)
 * @param magazines the most rounds of ammunition the class carries, by weapon id; a weapon whose
 *     shot takes ammunition fires only while rounds are left, and each round weighs what its shot
 *     weighs (FX_R03.06). A weapon without one takes none
 * @param mother what makes the class a mother ship: its parts, how it moves and what it launches
 *     (FX_R03.12, docs/adr/0084); null for a ship of one piece, which every class flown in a slot
 *     is. Came in format 5
 * @param sideThrusters the side thrusters, which push the ship sideways and turn it as they do
 *     (FX_R03.14, docs/adr/0112); null for a class without them, which turns only as its pilot
 *     steers (FX_R02.01). A mother ship has none. Came in format 6
 * @param directionalShield true when the shield lies in four parts, to the front, the left, the
 *     back and the right, each holding {@code shield} points and knocked out on its own by what
 *     hits that side (FX_R06.11, docs/adr/0114); false for a shield that is one whole. A mother
 *     ship's shield is its own. Came in format 6, in W9b's part C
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
    List<String> weapons,
    Map<String, Double> equipment,
    Map<String, Integer> magazines,
    MotherDef mother,
    SideThrustersDef sideThrusters,
    boolean directionalShield) {

  /** The afterburner, which gives a short burst of the engine (FX_R06.04.09). */
  public static final String AFTERBURNER = "afterburner";

  /** The brake, which pushes against the direction of travel (FX_R06.04.10). */
  public static final String BRAKE = "brake";

  /** The jump, which moves the ship a short way along its nose (FX_R06.04.11). */
  public static final String JUMP = "jump";

  /** The shield pulse, which empties the shield in a small shockwave (FX_R06.04.12). */
  public static final String SHIELD_PULSE = "shieldPulse";

  /** The equipment a class can carry. The jump and the shield pulse came in format 4. */
  public static final List<String> EQUIPMENT = List.of(AFTERBURNER, BRAKE, JUMP, SHIELD_PULSE);

  /** Copies the lists and maps, keeping the maps' order. */
  public ShipDef {
    shape = List.copyOf(shape);
    weapons = List.copyOf(weapons);
    if (equipment == null || magazines == null) {
      throw new IllegalArgumentException("equipment and magazines must be given, maybe empty");
    }
    equipment = Collections.unmodifiableMap(new LinkedHashMap<>(equipment));
    magazines = Collections.unmodifiableMap(new LinkedHashMap<>(magazines));
  }

  /**
   * A class as format 6 had it before W9b's part C: a shield that is one whole.
   *
   * @param formatVersion version of the file format
   * @param id name of the ship class
   * @param shape outline as a closed polygon in e
   * @param radius radius of the collision circle, in e
   * @param mass mass of the hull
   * @param engineForce the engine's force at full throttle
   * @param turnRate full rotation speed, in degrees per second
   * @param hull hull points
   * @param shield shield points
   * @param shieldDelay seconds without damage before the shield recharges
   * @param shieldRate shield points recharged per second
   * @param energy energy points
   * @param energyRate energy points recharged per second
   * @param fuel how much fuel the tank holds
   * @param fuelMass the mass of one unit of fuel
   * @param weapons the weapons on the ship's mounts, by id
   * @param equipment the equipment the class can carry, with the mass of each
   * @param magazines the most rounds the class carries, by weapon id
   * @param mother what makes the class a mother ship; null for a ship of one piece
   * @param sideThrusters the side thrusters; null for a class without them
   */
  public ShipDef(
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
      List<String> weapons,
      Map<String, Double> equipment,
      Map<String, Integer> magazines,
      MotherDef mother,
      SideThrustersDef sideThrusters) {
    this(
        formatVersion,
        id,
        shape,
        radius,
        mass,
        engineForce,
        turnRate,
        hull,
        shield,
        shieldDelay,
        shieldRate,
        energy,
        energyRate,
        fuel,
        fuelMass,
        weapons,
        equipment,
        magazines,
        mother,
        sideThrusters,
        false);
  }

  /**
   * A class as format 5 had it: no side thrusters.
   *
   * @param formatVersion version of the file format
   * @param id name of the ship class
   * @param shape outline as a closed polygon in e
   * @param radius radius of the collision circle, in e
   * @param mass mass of the hull
   * @param engineForce the engine's force at full throttle
   * @param turnRate full rotation speed, in degrees per second
   * @param hull hull points
   * @param shield shield points
   * @param shieldDelay seconds without damage before the shield recharges
   * @param shieldRate shield points recharged per second
   * @param energy energy points
   * @param energyRate energy points recharged per second
   * @param fuel how much fuel the tank holds
   * @param fuelMass the mass of one unit of fuel
   * @param weapons the weapons on the ship's mounts, by id
   * @param equipment the equipment the class can carry, with the mass of each
   * @param magazines the most rounds the class carries, by weapon id
   * @param mother what makes the class a mother ship; null for a ship of one piece
   */
  public ShipDef(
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
      List<String> weapons,
      Map<String, Double> equipment,
      Map<String, Integer> magazines,
      MotherDef mother) {
    this(
        formatVersion,
        id,
        shape,
        radius,
        mass,
        engineForce,
        turnRate,
        hull,
        shield,
        shieldDelay,
        shieldRate,
        energy,
        energyRate,
        fuel,
        fuelMass,
        weapons,
        equipment,
        magazines,
        mother,
        null);
  }

  /**
   * A class as format 4 had it: a ship of one piece, no mother ship.
   *
   * @param formatVersion version of the file format
   * @param id name of the ship class
   * @param shape outline as a closed polygon in e
   * @param radius radius of the collision circle, in e
   * @param mass mass of the hull
   * @param engineForce the engine's force at full throttle
   * @param turnRate full rotation speed, in degrees per second
   * @param hull hull points
   * @param shield shield points
   * @param shieldDelay seconds without damage before the shield recharges
   * @param shieldRate shield points recharged per second
   * @param energy energy points
   * @param energyRate energy points recharged per second
   * @param fuel how much fuel the tank holds
   * @param fuelMass the mass of one unit of fuel
   * @param weapons the weapons on the ship's mounts, by id
   * @param equipment the equipment the class can carry, with the mass of each
   * @param magazines the most rounds the class carries, by weapon id
   */
  public ShipDef(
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
      List<String> weapons,
      Map<String, Double> equipment,
      Map<String, Integer> magazines) {
    this(
        formatVersion,
        id,
        shape,
        radius,
        mass,
        engineForce,
        turnRate,
        hull,
        shield,
        shieldDelay,
        shieldRate,
        energy,
        energyRate,
        fuel,
        fuelMass,
        weapons,
        equipment,
        magazines,
        null);
  }

  /**
   * A class as format 2 had it: it carries the afterburner or the brake, neither weighing anything,
   * and no ammunition.
   *
   * @param formatVersion version of the file format
   * @param id name of the ship class
   * @param shape outline as a closed polygon in e
   * @param radius radius of the collision circle, in e
   * @param mass mass of the hull
   * @param engineForce the engine's force at full throttle
   * @param turnRate full rotation speed, in degrees per second
   * @param hull hull points
   * @param shield shield points
   * @param shieldDelay seconds without damage before the shield recharges
   * @param shieldRate shield points recharged per second
   * @param energy energy points
   * @param energyRate energy points recharged per second
   * @param fuel how much fuel the tank holds
   * @param fuelMass the mass of one unit of fuel
   * @param weapons the weapons on the ship's mounts, by id
   */
  public ShipDef(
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
    this(
        formatVersion,
        id,
        shape,
        radius,
        mass,
        engineForce,
        turnRate,
        hull,
        shield,
        shieldDelay,
        shieldRate,
        energy,
        energyRate,
        fuel,
        fuelMass,
        weapons,
        weightless(),
        new LinkedHashMap<>());
  }

  private static Map<String, Double> weightless() {
    Map<String, Double> none = new LinkedHashMap<>();
    // Format 2 knew the afterburner and the brake only.
    none.put(AFTERBURNER, 0.0);
    none.put(BRAKE, 0.0);
    return none;
  }

  /**
   * The most rounds the class carries for a weapon.
   *
   * @param weapon the weapon's id
   * @return the rounds, 0 when it has no magazine for it
   */
  public int magazine(String weapon) {
    Integer rounds = magazines.get(weapon);
    return rounds == null ? 0 : rounds;
  }

  /**
   * The mass of the hull with a given amount of fuel in the tank, without equipment or ammunition.
   * The simulation adds those for what the pilot carries.
   *
   * @param fuelLeft the fuel in the tank
   * @return the total mass
   */
  public double totalMass(double fuelLeft) {
    return mass + fuelLeft * fuelMass;
  }

  /**
   * This class with other weapons and magazines, and all else as it is: as a rule set that gives
   * everyone one weapon arms it (docs/adr/0113). A field the class gains is to be carried here.
   *
   * @param weapons the weapon ids, one per mount
   * @param magazines the most rounds the class carries, by weapon id
   * @return the class so armed
   */
  public ShipDef withWeapons(List<String> weapons, Map<String, Integer> magazines) {
    return new ShipDef(
        formatVersion,
        id,
        shape,
        radius,
        mass,
        engineForce,
        turnRate,
        hull,
        shield,
        shieldDelay,
        shieldRate,
        energy,
        energyRate,
        fuel,
        fuelMass,
        weapons,
        equipment,
        magazines,
        mother,
        sideThrusters,
        directionalShield);
  }
}
