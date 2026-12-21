package net.force2dev.fysix2.format.api;

/**
 * The ball of Boll (FX_R07.03.13, FX_R09.01.08, FX_R09.08): a heavy object of level A that a ship
 * pulls on its tether (FX_R04.24) into the other team's goal, its base. It lies at rest at its
 * place at the start, its home, falls in gravity and can be pushed; after a goal, or when it is
 * lost, it is put back there (FX_R07.13). Level format 8.
 *
 * @param id name of the ball, unique within the level
 * @param x x of its home
 * @param y y of its home
 * @param radius the radius of the circle it collides with
 * @param mass its mass, which the tether drags the ship with
 */
public record BallDef(String id, double x, double y, double radius, double mass) {}
