/**
 * The client's logic: what the camera shows, which particles exist, what is to be drawn and in what
 * order, how keys become controls. Pure Java; the libGDX module only carries it out.
 *
 * <p>Nothing here can change the simulation: this module sees the world only through the read-only
 * {@link net.force2dev.fysix2.sim.api.WorldView} (FX_R05.15).
 */
package net.force2dev.fysix2.clientcore.api;
