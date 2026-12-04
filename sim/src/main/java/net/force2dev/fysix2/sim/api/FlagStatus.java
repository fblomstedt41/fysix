package net.force2dev.fysix2.sim.api;

/**
 * A team's flag in Erövra flaggan as it is after the latest step (FX_R09.07).
 *
 * @param id the flag's name
 * @param team the team it belongs to
 * @param where where it is
 * @param carrier the slot of the ship that carries it; -1 when none does
 * @param x x of where it is: its home, its carrier's centre, or where it lies
 * @param y y of where it is, as x
 */
public record FlagStatus(String id, int team, Where where, int carrier, double x, double y) {

  /** Where a flag is. */
  public enum Where {
    /** At its home, in its team's base, anchored. */
    HOME,
    /** Carried by a ship of the other team. */
    CARRIED,
    /** Dropped: it lies in the world as a loose object until it is taken or returned. */
    DROPPED,
    /** Lost or returned, and put back at home as soon as its place there is clear. */
    AWAY
  }
}
