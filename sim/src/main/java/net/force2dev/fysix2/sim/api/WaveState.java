package net.force2dev.fysix2.sim.api;

/**
 * A shockwave as it is after the latest step (FX_R14.01): a ring growing from its centre.
 *
 * @param x x of the centre
 * @param y y of the centre
 * @param radius how far the front has come
 * @param frontWidth how thick the front is; it pushes what lies within this distance inside it
 * @param reach how far the front travels before the wave is gone
 * @param impulse the push at the centre, in mass units times e/s
 * @param frontSpeed how fast the front travels, in e/s
 */
public record WaveState(
    double x,
    double y,
    double radius,
    double frontWidth,
    double reach,
    double impulse,
    double frontSpeed) {}
