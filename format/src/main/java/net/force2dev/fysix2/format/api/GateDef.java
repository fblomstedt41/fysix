package net.force2dev.fysix2.format.api;

/**
 * A gate: a line that counts when a ship passes it the right way (FX_R07.03.10).
 *
 * @param id name of the gate, unique within the level
 * @param number its place in the order of the race, from 1
 * @param x x of the middle of the line
 * @param y y of the middle of the line
 * @param directionDegrees the way a ship must pass, in degrees counter-clockwise from the x axis;
 *     the line lies across it
 * @param width the length of the line, in e
 */
public record GateDef(
    String id, int number, double x, double y, double directionDegrees, double width) {}
