package net.force2dev.fysix2.format.api;

/**
 * How a weapon's shot seeks its target, as the homing missile does (FX_R06.04.04). In each step the
 * shot turns its flight toward the nearest ship of another team that it can see, by at most its
 * turn rate; it keeps its speed in the turn, and falls in gravity as any shot does, by the weapon's
 * gravity factor. It sees a ship within its reach, inside its cone ahead, and with no wall or body
 * between them, so it can be led round a body and lose its target behind it.
 *
 * @param turnRate how fast the shot can turn its flight, in degrees per second
 * @param seek how far the shot sees a ship, in e
 * @param cone how far off its flight, either way, the shot sees a ship, in degrees, at most 180
 */
public record HomingDef(double turnRate, double seek, double cone) {}
