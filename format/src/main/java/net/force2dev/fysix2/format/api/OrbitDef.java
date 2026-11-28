package net.force2dev.fysix2.format.api;

/**
 * The fixed circular path of a planet or moon. The position is a pure function of game time, so it
 * is the same in every match and never has to be sent over a network (FX_R04.12).
 *
 * @param around id of the body this one circles, or null to circle the fixed point ({@code
 *     centerX}, {@code centerY})
 * @param centerX x of the fixed centre; ignored when {@code around} is set
 * @param centerY y of the fixed centre; ignored when {@code around} is set
 * @param radius distance from the centre to this body's centre
 * @param periodSeconds time for one lap; negative for clockwise
 * @param phaseDegrees where on the circle the body is at time zero, counter-clockwise from the
 *     positive x axis
 */
public record OrbitDef(
    String around,
    double centerX,
    double centerY,
    double radius,
    double periodSeconds,
    double phaseDegrees) {}
