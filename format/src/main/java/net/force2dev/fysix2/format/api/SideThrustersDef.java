package net.force2dev.fysix2.format.api;

/**
 * A ship class's side thrusters (FX_R03.14, docs/adr/0112): they push the ship to its left or its
 * right, square to its nose, while the player holds the button for that side. Their force acts
 * ahead of or behind the ship's centre of mass, not through it, so it also turns the ship. The
 * class's stabiliser takes that turn away again once the thrusters stop.
 *
 * @param force the thrusters' force, in the unit of the engine's force: over the ship's mass it is
 *     the sideways acceleration, in e/s²
 * @param offset where along the nose the force acts, in e from the centre of mass: positive ahead
 *     of it, negative behind it, 0 through it. A push to the left ahead of the centre turns the
 *     ship to the left, counter-clockwise; behind it, to the right
 * @param settle the seconds the stabiliser takes to stop a turn from the thrusters as fast as the
 *     class's full turn rate; a slower one it stops sooner
 */
public record SideThrustersDef(double force, double offset, double settle) {}
