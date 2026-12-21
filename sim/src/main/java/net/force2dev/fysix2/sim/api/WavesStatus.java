package net.force2dev.fysix2.sim.api;

/**
 * How far the mode Waves has come (FX_R09.01.04). Not to be confused with {@link WaveState}, a
 * shockwave.
 *
 * @param wave the number of the wave under way, or of the one coming, from 1; 0 when the match is
 *     not of the mode Waves
 * @param waves how many waves the level has
 * @param nextIn seconds until the coming wave is sent in; 0 while a wave is under way
 * @param left how many computer ships of the wave under way are still in play
 * @param beaten how many waves the players have beaten
 */
public record WavesStatus(int wave, int waves, double nextIn, int left, int beaten) {}
