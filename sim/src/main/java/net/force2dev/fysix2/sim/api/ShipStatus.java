package net.force2dev.fysix2.sim.api;

/**
 * What a ship has left, as it is after the latest step (FX_R03.08). The flight lab's ship, which is
 * made of the tuning values, has no resources: everything is zero and it is never destroyed.
 *
 * @param hull hull points; at zero the ship is destroyed
 * @param shield shield points, taken before the hull
 * @param energy energy points
 * @param fuel fuel in the tank
 * @param destroyed true from the step in which the hull ran out
 * @param team the slot's team
 */
public record ShipStatus(
    double hull, double shield, double energy, double fuel, boolean destroyed, int team) {}
