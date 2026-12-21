package net.force2dev.fysix2.format.api;

/**
 * The fan a weapon fires its shots in, as the spreader does (FX_R06.04.02): several shots at once,
 * spread evenly over an angle centred on the nose. Each shot is a shot of the weapon, with its
 * muzzle speed, mass, damage and life; the volley takes the weapon's energy and ammunition once,
 * and fires only when all its shots fit under the weapon's most shots in the air.
 *
 * @param count how many shots one volley fires, at least 2
 * @param angle the angle the volley is spread over, from the first shot to the last, in degrees
 */
public record SpreadDef(int count, double angle) {}
