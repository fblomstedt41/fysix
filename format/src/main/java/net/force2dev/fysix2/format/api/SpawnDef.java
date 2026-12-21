package net.force2dev.fysix2.format.api;

/**
 * Where a ship starts and comes back to (FX_R07.03.16).
 *
 * @param x x of the ship's centre
 * @param y y of the ship's centre
 * @param headingDegrees direction of the nose, counter-clockwise from the positive x axis
 * @param team the team whose ships start and come back here in a match played in teams, from 0;
 *     {@link #ANY_TEAM} for every team. Level format 8; every start point of an older level is
 *     every team's
 */
public record SpawnDef(double x, double y, double headingDegrees, int team) {

  /** A start point of every team, as a level of format 7 or older has them. */
  public static final int ANY_TEAM = -1;

  /**
   * A start point of every team.
   *
   * @param x x of the ship's centre
   * @param y y of the ship's centre
   * @param headingDegrees direction of the nose, counter-clockwise from the positive x axis
   */
  public SpawnDef(double x, double y, double headingDegrees) {
    this(x, y, headingDegrees, ANY_TEAM);
  }
}
