package net.force2dev.fysix2.sim.api;

/**
 * A cannon turret of the level as it is after the latest step (FX_R07.03.07).
 *
 * @param id name of the turret in the level
 * @param x x of its centre
 * @param y y of its centre
 * @param radius the radius of the circle it is hit with
 * @param heading where its barrel points, in radians counter-clockwise from the x axis
 * @param team the team it belongs to, whose ships it does not aim at; -1 for none
 * @param direction the middle of its field of view, in radians
 * @param fieldOfView how wide its field of view is, in radians; 2π for all round
 * @param destroyed true once it has been destroyed; it no longer aims or fires
 */
public record TurretState(
    String id,
    double x,
    double y,
    double radius,
    double heading,
    int team,
    double direction,
    double fieldOfView,
    boolean destroyed) {}
