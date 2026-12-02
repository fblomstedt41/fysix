package net.force2dev.fysix2.format.api;

/**
 * A cargo (FX_R07.03.12): a body a ship carries on its tether (FX_R04.24). It lies at rest at its
 * place at the start, and falls, is pushed and collides as a loose object does. Knocks, shots and
 * shockwaves hurt it by its fragility; when its hull, the same for every cargo in the tuning
 * values, is used up, it breaks. A cargo is always put back where it started when it is broken or
 * lost (FX_R07.13): a mode or mission that has a cargo needs it.
 *
 * @param id name of the cargo, unique within the level
 * @param x x of its centre at the start
 * @param y y of its centre at the start
 * @param radius the radius of the circle it collides with
 * @param mass its mass, which the tether drags the ship with
 * @param fragility what the damage of a knock, a shot or a wave is multiplied by: 0 for a cargo
 *     that cannot be hurt, 1 for one hurt as a ship's hull is by the same knock
 */
public record CargoDef(
    String id, double x, double y, double radius, double mass, double fragility) {}
