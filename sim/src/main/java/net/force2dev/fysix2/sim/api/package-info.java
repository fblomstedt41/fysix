/**
 * Public API of the simulation. What is frozen at the W1 gate and what is still a draft is listed
 * in docs/arkitektur/granssnitt.md and decided in docs/adr/0013 and 0014. Frozen means that
 * signatures and the moment things happen do not change; new methods, new commands, new events and
 * new questions to the view are additions.
 *
 * <p>The simulation is a pure function of its start state and the inputs it is stepped with: no
 * clock, no unseeded randomness, no graphics or audio. {@link
 * net.force2dev.fysix2.sim.api.Simulation#step} is the only way in and the {@link
 * net.force2dev.fysix2.sim.api.EventSink} and the read-only {@link
 * net.force2dev.fysix2.sim.api.WorldView} the only ways out (FX_R18.19).
 */
package net.force2dev.fysix2.sim.api;
