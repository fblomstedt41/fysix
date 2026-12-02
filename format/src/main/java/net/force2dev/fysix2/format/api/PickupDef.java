package net.force2dev.fysix2.format.api;

/**
 * A pickup: taken by the first ship that touches it, which gets what it holds; then it is gone
 * (FX_R07.03.11). It can hold any of fuel, energy and rounds of a weapon, and can change the ship's
 * mass or size for a while (FX_R03.10); it holds at least one of them.
 *
 * @param id name of the pickup, unique within the level
 * @param x x of its centre
 * @param y y of its centre
 * @param fuel the fuel it gives, up to a full tank (FX_R03.15); 0 for none
 * @param energy the energy it gives, up to the ship's most; 0 for none
 * @param weapon the weapon whose rounds it gives, by id; empty when it gives no rounds
 * @param rounds the rounds of that weapon it gives, to a ship whose class carries the weapon, up to
 *     the class's magazine; 0 when it names no weapon
 * @param mass what the ship's mass is multiplied by for a while: below 1 lighter, above 1 heavier;
 *     1 for no change
 * @param size what the ship's size is multiplied by for a while: below 1 smaller, above 1 larger; 1
 *     for no change
 */
public record PickupDef(
    String id,
    double x,
    double y,
    double fuel,
    double energy,
    String weapon,
    int rounds,
    double mass,
    double size) {}
