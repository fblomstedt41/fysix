/**
 * Public API of the bots. A bot reads the read-only {@link net.force2dev.fysix2.sim.api.WorldView}
 * and gives a {@link net.force2dev.fysix2.sim.api.PlayerInput}, the same controls a player gives,
 * so it obeys the same physics and can do nothing a player cannot (FX_R12.01). Bots are
 * deterministic: the same world gives the same controls.
 */
package net.force2dev.fysix2.ai.api;
