package net.force2dev.fysix2.format.api;

/**
 * A cannon turret: a fixed weapon that aims by itself (FX_R07.03.07, FX_R06.10). It turns its
 * barrel toward the ship of another team its shot would meet soonest within its field of view, no
 * faster than its turn rate, leading the ship for the speed of its shot but not for gravity, and
 * fires when the barrel points where the shot will meet the ship.
 *
 * @param id name of the turret, unique within the level
 * @param x x of the turret's centre
 * @param y y of the turret's centre
 * @param team the team it belongs to, whose ships it never aims at; -1 for a turret that aims at
 *     every ship
 * @param weapon the weapon it fires, by id, from the weapons of the match; its shot's speed and
 *     life decide how far the turret reaches
 * @param directionDegrees the middle of its field of view, in degrees counter-clockwise from the x
 *     axis; the barrel points this way at the start
 * @param fieldOfViewDegrees how wide its field of view is, in degrees, centred on its direction;
 *     360 for a turret that sees all round. The barrel never leaves it
 * @param turnRate how fast the barrel turns, in degrees per second
 * @param hull what it takes to destroy it; 0 for a turret that cannot be destroyed
 */
public record TurretDef(
    String id,
    double x,
    double y,
    int team,
    String weapon,
    double directionDegrees,
    double fieldOfViewDegrees,
    double turnRate,
    double hull) {}
