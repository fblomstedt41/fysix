package net.force2dev.fysix2.format.api;

/**
 * A zone to hold in Håll zonen (FX_R09.01.09): a ring round a place, or round a body that it
 * follows as the body goes round, such as an orbit round a moon. A ship whose centre lies between
 * the two radii is in it. A team that alone has ships in it scores a point for each second. Level
 * format 8.
 *
 * @param id name of the zone, unique within the level
 * @param x x of the ring's middle when it follows no body
 * @param y y of the ring's middle when it follows no body
 * @param body the id of the body whose middle is the ring's, or empty for the place (x, y)
 * @param inner the inner radius, in e; 0 for a disc
 * @param outer the outer radius, in e, beyond the inner
 */
public record HoldZoneDef(String id, double x, double y, String body, double inner, double outer) {}
