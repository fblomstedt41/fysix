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
 * @param hull what is left of an asteroid's hull; 0 for an object that cannot be destroyed
 * @param shape its outline around its centre; empty for a round object
 * @param kind what the object is
 * @param anchored true when it stays where it is: nothing moves it
 * @param team a mine's team, whose ships it lets pass, or a turret's; -1 for none
 * @param trigger how near a ship must come to set off a mine, in e; 0 for any other object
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
    double trigger) {

  /** What a loose object is. */
  public enum Kind {
    /** A stone or an asteroid. */
    LOOSE,
    /** An explosive container, which blows up when it is set off (FX_R07.03.14). */
    CONTAINER,
    /** A mine, which goes off when a ship comes near or it is set off (FX_R06.04.06). */
    MINE,
    /** A cannon turret's body, which shots hit; its barrel is {@link WorldView#turret(int)}. */
    TURRET
  }

  /** Copies the outline. */
  public FreeBodyState {
    shape = List.copyOf(shape);
  }

  /**
   * A stone or an asteroid, which moves freely.
   *
   * @param id name of the object in the level
   * @param x x of the centre
   * @param y y of the centre
   * @param velocityX velocity to the right, in e/s
   * @param velocityY velocity upward, in e/s
   * @param radius radius of the collision circle
   * @param mass mass in mass units
   * @param hull what is left of an asteroid's hull; 0 for an object that cannot be destroyed
   * @param shape its outline around its centre; empty for a round object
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
      List<Point> shape) {
    this(id, x, y, velocityX, velocityY, radius, mass, hull, shape, Kind.LOOSE, false, -1, 0);
  }
}
