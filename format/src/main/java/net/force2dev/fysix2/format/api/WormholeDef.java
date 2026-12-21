package net.force2dev.fysix2.format.api;

/**
 * One mouth of a wormhole (FX_R07.03.15, docs/adr/0115): a circle that moves whatever comes into it
 * to its pair's, keeping its velocity. Two mouths make a wormhole, each naming the other.
 *
 * @param id name of the mouth, unique within the level
 * @param x x of the circle's centre
 * @param y y of the circle's centre
 * @param radius the circle's radius: what comes within it, by its centre, goes through
 * @param pair the id of the other mouth, which names this one; empty for a mouth not yet paired,
 *     which a level being built may hold and the simulation's check refuses
 */
public record WormholeDef(String id, double x, double y, double radius, String pair) {}
