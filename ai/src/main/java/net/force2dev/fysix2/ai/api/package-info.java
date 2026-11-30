/**
 * Public API of the bots. A bot reads the read-only {@link net.force2dev.fysix2.sim.api.WorldView}
 * and gives a {@link net.force2dev.fysix2.sim.api.PlayerInput}, the same controls a player gives,
 * so it obeys the same physics and can do nothing a player cannot (FX_R12.01). Bots are
 * deterministic: a bot asked once for every step from the first, as an input source is, gives the
 * same controls for the same course of the game. A bot remembers its plan between steps, so each
 * slot has a bot of its own.
 */
package net.force2dev.fysix2.ai.api;
