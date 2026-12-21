package net.force2dev.fysix2.sim.api;

import java.util.List;
import net.force2dev.fysix2.format.api.Point;

/**
 * A loose object as it is after the latest step.
 *
 * @param id name of the object in the level
 * @param x x of the centre
 * @param y y of the centre
 * @param velocityX velocity to the right, in e/s
 * @param velocityY velocity upward, in e/s
 * @param radius radius of the collision circle
 * @param mass mass in mass units
 * @param hull what is left of the object's hull; 0 for an object that cannot be destroyed
 * @param shape its outline around its centre; empty for a round object
 * @param kind what the object is
 * @param anchored true when it stays where it is: nothing moves it
 * @param team a mine's team, whose ships it lets pass, a turret's, or a flag's; -1 for none
 * @param trigger how near a ship must come to set off a mine, in e; 0 for any other object
 * @param angle how far the object has turned since it came into the world, in radians counter
 *     clockwise, not wrapped: it grows past a whole turn; since W9 (FX_R04.25, docs/adr/0104)
 * @param spin how fast it turns, in radians per second counter clockwise; since W9
 */
public record FreeBodyState(
    String id,
    double x,
    double y,
    double velocityX,
    double velocityY,
    double radius,
    double mass,
    double hull,
    List<Point> shape,
    Kind kind,
    boolean anchored,
    int team,
    double trigger,
    double angle,
    double spin) {

  /** What a loose object is. */
  public enum Kind {
    /** A stone or an asteroid. */
    LOOSE,
    /** An explosive container, which blows up when it is set off (FX_R07.03.14). */
    CONTAINER,
    /** A mine, which goes off when a ship comes near or it is set off (FX_R06.04.06). */
    MINE,
    /** A cannon turret's body, which shots hit; its barrel is {@link WorldView#turret(int)}. */
    TURRET,
    /** A cargo, which a ship carries on its tether (FX_R07.03.12, FX_R04.24). */
    CARGO,
    /**
     * A team's flag of Erövra flaggan (FX_R07.03.13, FX_R09.07): anchored at home, loose when
     * dropped; a carried flag is not in the world.
     */
    FLAG,
    /** The ball of Boll, which a ship pulls on its tether (FX_R07.03.13, FX_R09.01.08). */
    BALL,
    /**
     * A crystal of Samlarkamp (FX_R07.03.13, FX_R09.01.07): anchored at home, loose when dropped; a
     * carried crystal is not in the world.
     */
    CRYSTAL,
    /**
     * A part of a mother ship (FX_R03.12, docs/adr/0084): anchored, moved by its ship; its kind and
     * its ship are in {@link WorldView#motherShips()}, where the ship's parts are drawn from.
     */
    PART
  }

  /** Copies the outline. */
  public FreeBodyState {
    shape = List.copyOf(shape);
  }

  /**
   * A loose object that has not turned, as before W9.
   *
   * @param id name of the object in the level
   * @param x x of the centre
   * @param y y of the centre
   * @param velocityX velocity to the right, in e/s
   * @param velocityY velocity upward, in e/s
   * @param radius radius of the collision circle
   * @param mass mass in mass units
   * @param hull what is left of the object's hull; 0 for an object that cannot be destroyed
   * @param shape its outline around its centre; empty for a round object
   * @param kind what the object is
   * @param anchored true when it stays where it is: nothing moves it
   * @param team a mine's team, whose ships it lets pass, a turret's, or a flag's; -1 for none
   * @param trigger how near a ship must come to set off a mine, in e; 0 for any other object
   */
  public FreeBodyState(
      String id,
      double x,
      double y,
      double velocityX,
      double velocityY,
      double radius,
      double mass,
      double hull,
      List<Point> shape,
      Kind kind,
      boolean anchored,
      int team,
      double trigger) {
    this(
        id, x, y, velocityX, velocityY, radius, mass, hull, shape, kind, anchored, team, trigger, 0,
        0);
  }
}
