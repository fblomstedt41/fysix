package net.force2dev.fysix2.sim.api;

import java.util.List;

/**
 * What a ship has left, as it is after the latest step (FX_R03.08). The flight lab's ship, which is
 * made of the tuning values, has no resources: everything is zero and it is never destroyed.
 *
 * @param hull hull points; at zero the ship is destroyed
 * @param shield shield points, taken before the hull; for a shield in directions, the sum of its
 *     parts
 * @param energy energy points
 * @param fuel fuel in the tank
 * @param destroyed true from the step in which the hull ran out until the ship comes back
 * @param team the slot's team
 * @param lives lives the slot has left, counting the ship in play (FX_R09.04)
 * @param respawnIn seconds until a destroyed ship comes back; 0 when it is in play or has no life
 *     left
 * @param invulnerable seconds the ship cannot be hurt for, after it came back (FX_R02.10)
 * @param afterburner true while an afterburner burst burns (FX_R06.04.09)
 * @param braking true while the brake is on (FX_R06.04.10)
 * @param ability the piece of equipment carried, which an equipment pad can change (FX_R03.07)
 * @param rounds the rounds of ammunition left, one number per weapon mount (FX_R03.06)
 * @param mass the ship's total mass: hull, equipment, ammunition and fuel (FX_R03.02, FX_R03.05)
 * @param acceleration the engine's force over that mass, in e/s² (FX_R03.05)
 * @param massChange what a pickup has multiplied the ship's mass by for a while; 1 for none
 *     (FX_R03.10)
 * @param sizeChange what a pickup has multiplied the ship's size by for a while; 1 for none
 * @param changeLeft seconds until the ship's mass and size are as they were; 0 when unchanged
 * @param abilityCharge seconds until the ability can be used again: the jump's charge
 *     (FX_R06.04.11); 0 when it is ready, or charges nothing
 * @param sectors the parts of a shield in directions, front, left, back and right, each taking what
 *     hits its side (FX_R06.11, docs/adr/0114); empty for a shield that is one whole
 */
public record ShipStatus(
    double hull,
    double shield,
    double energy,
    double fuel,
    boolean destroyed,
    int team,
    int lives,
    double respawnIn,
    double invulnerable,
    boolean afterburner,
    boolean braking,
    Ability ability,
    List<Integer> rounds,
    double mass,
    double acceleration,
    double massChange,
    double sizeChange,
    double changeLeft,
    double abilityCharge,
    List<Double> sectors) {

  /** Copies the lists. */
  public ShipStatus {
    rounds = List.copyOf(rounds);
    sectors = List.copyOf(sectors);
  }

  /**
   * A ship's status as W9 had it, with a shield that is one whole.
   *
   * @param hull hull points
   * @param shield shield points
   * @param energy energy points
   * @param fuel fuel in the tank
   * @param destroyed true while the ship is destroyed
   * @param team the slot's team
   * @param lives lives the slot has left
   * @param respawnIn seconds until a destroyed ship comes back
   * @param invulnerable seconds the ship cannot be hurt for
   * @param afterburner true while an afterburner burst burns
   * @param braking true while the brake is on
   * @param ability the piece of equipment carried
   * @param rounds the rounds left per weapon mount
   * @param mass the ship's total mass
   * @param acceleration the engine's force over that mass
   * @param massChange what a pickup has multiplied the mass by
   * @param sizeChange what a pickup has multiplied the size by
   * @param changeLeft seconds until mass and size are as they were
   * @param abilityCharge seconds until the ability can be used again
   */
  public ShipStatus(
      double hull,
      double shield,
      double energy,
      double fuel,
      boolean destroyed,
      int team,
      int lives,
      double respawnIn,
      double invulnerable,
      boolean afterburner,
      boolean braking,
      Ability ability,
      List<Integer> rounds,
      double mass,
      double acceleration,
      double massChange,
      double sizeChange,
      double changeLeft,
      double abilityCharge) {
    this(
        hull,
        shield,
        energy,
        fuel,
        destroyed,
        team,
        lives,
        respawnIn,
        invulnerable,
        afterburner,
        braking,
        ability,
        rounds,
        mass,
        acceleration,
        massChange,
        sizeChange,
        changeLeft,
        abilityCharge,
        List.of());
  }

  /**
   * A ship's status as W6 had it, with an ability that charges nothing.
   *
   * @param hull hull points
   * @param shield shield points
   * @param energy energy points
   * @param fuel fuel in the tank
   * @param destroyed true while the ship is destroyed
   * @param team the slot's team
   * @param lives lives the slot has left
   * @param respawnIn seconds until a destroyed ship comes back
   * @param invulnerable seconds the ship cannot be hurt for
   * @param afterburner true while an afterburner burst burns
   * @param braking true while the brake is on
   * @param ability the piece of equipment carried
   * @param rounds the rounds left per weapon mount
   * @param mass the ship's total mass
   * @param acceleration the engine's force over that mass
   * @param massChange what a pickup has multiplied the mass by
   * @param sizeChange what a pickup has multiplied the size by
   * @param changeLeft seconds until mass and size are as they were
   */
  public ShipStatus(
      double hull,
      double shield,
      double energy,
      double fuel,
      boolean destroyed,
      int team,
      int lives,
      double respawnIn,
      double invulnerable,
      boolean afterburner,
      boolean braking,
      Ability ability,
      List<Integer> rounds,
      double mass,
      double acceleration,
      double massChange,
      double sizeChange,
      double changeLeft) {
    this(
        hull,
        shield,
        energy,
        fuel,
        destroyed,
        team,
        lives,
        respawnIn,
        invulnerable,
        afterburner,
        braking,
        ability,
        rounds,
        mass,
        acceleration,
        massChange,
        sizeChange,
        changeLeft,
        0);
  }
}
