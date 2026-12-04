package net.force2dev.fysix2.format.api;

/**
 * A team's flag in Erövra flaggan (FX_R07.03.13, FX_R09.07, FX_R09.08): an object of level A with a
 * mass. It stands at its place, its home, in its team's base, and stays there until a ship of
 * another team takes it. A ship that carries it is heavier by its mass; a flag dropped falls in
 * gravity and can be pushed until it is taken again or returned. Level format 8.
 *
 * @param id name of the flag, unique within the level
 * @param x x of its place at home
 * @param y y of its place at home
 * @param radius the radius of the circle it collides with, and that a ship touches to take it
 * @param mass its mass, which a carrier carries
 * @param team the team it belongs to, from 0; its home base is that team's
 */
public record FlagDef(String id, double x, double y, double radius, double mass, int team) {}
