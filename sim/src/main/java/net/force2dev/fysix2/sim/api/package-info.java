/**
 * Public API of the simulation. Draft in wave W0, frozen at the W1 gate (see docs/adr/0003).
 *
 * <p>The simulation is a pure function of its start state and the inputs it is stepped with: no
 * clock, no unseeded randomness, no graphics or audio. {@link
 * net.force2dev.fysix2.sim.api.Simulation#step} is the only way in and the {@link
 * net.force2dev.fysix2.sim.api.EventSink} the only way out (FX_R18.19).
 */
package net.force2dev.fysix2.sim.api;
