package net.force2dev.fysix2.format.api;

/**
 * The beam a weapon fires instead of a shot, as the laser does (FX_R06.04.05). The beam hits at
 * once, in the step it is fired, the first wall, body, loose object or ship on a straight line from
 * the ship's centre along the nose, within its range. It is not bent by gravity, carries no mass
 * and pushes nothing; a ship it hits takes the weapon's damage. How long it takes to charge again
 * is the weapon's fire rate.
 *
 * @param range how far the beam reaches, in e
 */
public record BeamDef(double range) {}
