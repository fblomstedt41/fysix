package net.force2dev.fysix2.format.api;

/**
 * What makes a body a star (FX_R07.03.02): it pulls as a planet does, its surface destroys a ship
 * that touches it, and its heat hurts a ship near it. A star shines.
 *
 * @param heat the hull and shield a ship at the surface loses per second; it falls evenly to
 *     nothing at the reach
 * @param reach the distance from the centre beyond which the heat hurts nothing, in e; beyond the
 *     surface
 */
public record StarDef(double heat, double reach) {}
