package net.force2dev.fysix2.format.api;

/**
 * A team's home in the team modes (FX_R07.03.13, FX_R09.01.06–.08): a circle on the field. In
 * Erövra flaggan the team's flag stands in it and an enemy flag is brought into it; in Samlarkamp
 * the team brings its crystals into it; in Boll it is the goal the team defends, and a ball that
 * comes into it scores for the other team. It has no body and stops nothing. Level format 8.
 *
 * @param id name of the base, unique within the level
 * @param x x of its middle
 * @param y y of its middle
 * @param radius how far from its middle a ship's or a ball's centre counts as inside it, in e
 * @param team the team it belongs to, from 0; {@link #ANY_TEAM} for a base of every team, where in
 *     Samlarkamp anyone brings crystals home
 */
public record BaseDef(String id, double x, double y, double radius, int team) {

  /** The team of a base of every team. */
  public static final int ANY_TEAM = -1;
}
