package net.force2dev.fysix2.sim.api;

/**
 * What a ship has left, as it is after the latest step (FX_R03.08). The flight lab's ship, which is
 * made of the tuning values, has no resources: everything is zero and it is never destroyed.
 *
 * @param hull hull points; at zero the ship is destroyed
 * @param shield shield points, taken before the hull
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
    boolean braking) {}
