package net.force2dev.fysix2.sim.api;

/**
 * A change to the world that does not come from a player's controls: a sandbox action, an editor
 * injection or a live tuning change.
 *
 * <p>Commands enter through {@link TickInput} and are recorded in replays like any other input.
 * That keeps the simulation deterministic even while values are being tuned (FX_R18.20). Concrete
 * command types are added by the waves that need them.
 */
public interface Command {}
