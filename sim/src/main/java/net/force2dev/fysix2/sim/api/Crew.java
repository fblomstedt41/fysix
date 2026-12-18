package net.force2dev.fysix2.sim.api;

/**
 * Two players aboard one of the level's mother ships (FX_R03.13, docs/adr/0117): one at the helm,
 * who flies it by its engine and rudder, and one at its guns, who aims and fires its turrets. While
 * they are aboard their own ships are out of play, with their lives kept; when the mother ship is
 * destroyed each loses a life and comes back in a ship of its own.
 *
 * @param motherShip the mother ship, by its place among the level's mother ships
 * @param helm the slot at the helm, or {@link #NONE}: the ship then moves by its behaviour
 * @param gunner the slot at the guns, or {@link #NONE}: its turrets then aim by themselves
 */
public record Crew(int motherShip, int helm, int gunner) {

  /** No player at a post. */
  public static final int NONE = -1;
}
