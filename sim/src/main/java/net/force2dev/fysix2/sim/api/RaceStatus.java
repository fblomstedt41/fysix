package net.force2dev.fysix2.sim.api;

/**
 * How far a ship has come in a race (FX_R09.01.02, FX_R09.05).
 *
 * @param nextGate the number of the gate to pass next, or 0 when the ship has passed the last
 * @param gates how many gates the race has
 * @param finished true from the step in which the ship passed the last gate
 * @param seconds the ship's race time: the time since the start, or its time at the finish, plus
 *     the penalties for coming back after being destroyed
 */
public record RaceStatus(int nextGate, int gates, boolean finished, double seconds) {}
