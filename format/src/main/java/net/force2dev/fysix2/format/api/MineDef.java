package net.force2dev.fysix2.format.api;

/**
 * A mine laid out on a level (FX_R06.04.06): it goes off when a ship comes near, and like an
 * explosive container when it is hurt or a strong shockwave passes it (FX_R05.10). Its size, mass
 * and hull are the same for every mine, in the tuning values.
 *
 * @param id name of the mine, unique within the level
 * @param x x of its centre at the start
 * @param y y of its centre at the start
 * @param anchored true when it stays where it is laid; false when it falls in gravity and can be
 *     pushed
 * @param team the team whose ships it lets pass; -1 for a mine that goes off for every ship
 * @param trigger how near a ship's centre must come to the mine's to set it off, in e
 * @param strength the impulse of its blast's shockwave, in mass units times e/s
 */
public record MineDef(
    String id, double x, double y, boolean anchored, int team, double trigger, double strength) {}
