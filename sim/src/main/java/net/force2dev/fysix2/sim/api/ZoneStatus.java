package net.force2dev.fysix2.sim.api;

/**
 * A zone to hold of Håll zonen as it is after the latest step (FX_R09.01.09): a ring round a place,
 * or round a body it goes round with.
 *
 * @param id the zone's name
 * @param x x of the ring's middle now
 * @param y y of the ring's middle now
 * @param inner the inner radius, in e
 * @param outer the outer radius, in e
 * @param holder the team that alone has ships in it, and scores; -1 when none or more than one has
 */
public record ZoneStatus(String id, double x, double y, double inner, double outer, int holder) {}
