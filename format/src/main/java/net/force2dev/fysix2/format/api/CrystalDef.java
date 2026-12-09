package net.force2dev.fysix2.format.api;

/**
 * A crystal of Samlarkamp (FX_R07.03.13, FX_R09.01.07, FX_R09.08): an object of level A with a
 * mass, lying at its place at the start, its home. A ship that touches it takes it and is heavier
 * by its mass until it brings it into its team's base, or is destroyed and drops it. A crystal
 * brought home, or lost, is put back at its home (FX_R07.13). Level format 8.
 *
 * @param id name of the crystal, unique within the level
 * @param x x of its home
 * @param y y of its home
 * @param radius the radius of the circle it collides with, and that a ship touches to take it
 * @param mass its mass, which a carrier carries
 */
public record CrystalDef(String id, double x, double y, double radius, double mass) {}
