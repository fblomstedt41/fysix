package net.force2dev.fysix2.format.api;

/**
 * A body's atmosphere (FX_R04.30, docs/adr/0086): a shell of air from the body's surface to a
 * height above it, in which a ship, a shot, a loose object or a cargo is slowed against the body.
 * The air goes round with the body, so what moves with the body is not slowed; what moves through
 * it loses the share {@code 1 - e^(-drag·t)} of its speed against the body in {@code t} seconds,
 * the same at every height in the shell.
 *
 * @param height how far the shell reaches above the surface, in e; positive
 * @param drag how hard the air slows what moves through it, per second; positive, at most 10 (as a
 *     zone's drag)
 */
public record AtmosphereDef(double height, double drag) {}
