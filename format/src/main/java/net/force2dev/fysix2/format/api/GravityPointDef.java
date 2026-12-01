package net.force2dev.fysix2.format.api;

/**
 * A source of gravity without a body: nothing to hit or land on, only a pull, or a push when its
 * strength is negative (FX_R07.03.03).
 *
 * @param id name of the point, unique within the level
 * @param x x of the point
 * @param y y of the point
 * @param coreRadius within this distance the pull is its full strength, so that it never grows
 *     without bound; beyond it falls off with the square of the distance
 * @param strength the pull at the core's edge in e/s², toward the point; negative pushes away
 * @param range beyond this distance the point pulls nothing; the pull fades to zero over the last
 *     fifth, as a body's does
 */
public record GravityPointDef(
    String id, double x, double y, double coreRadius, double strength, double range) {}
