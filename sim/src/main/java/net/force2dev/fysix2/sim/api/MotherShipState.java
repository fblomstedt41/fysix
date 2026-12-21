package net.force2dev.fysix2.sim.api;

import java.util.List;

/**
 * A mother ship as it is after the latest step (FX_R03.12, FX_R12.08, docs/adr/0084): where it is,
 * its shield, and each of its parts with what is left of its hull.
 *
 * @param id name of the mother ship in the level
 * @param ship its ship class, by id
 * @param x x of its centre
 * @param y y of its centre
 * @param heading where its nose points, in radians counter-clockwise from the x axis
 * @param velocityX its velocity to the right, in e/s
 * @param velocityY its velocity upward, in e/s
 * @param team its team, whose ships its turrets and fighters spare
 * @param radius how far its farthest part reaches from its centre, in e
 * @param length its length from the back of its rearmost part to the front of its foremost, in e
 * @param shield what is left of its shield; 0 once its shield generators are lost
 * @param fullShield the shield its class has when full
 * @param destroyed true once its core is lost, when the whole ship is
 * @param moving false once its last engine is lost: it has stopped and moves no more
 * @param fightersLeft how many fighters its hangar still holds; 0 once its last hangar is lost
 * @param parts its parts, in its class's order, the lost ones too
 * @param helm the player's slot at its helm, or {@link Crew#NONE} (FX_R03.13, docs/adr/0117)
 * @param gunner the player's slot at its guns, or {@link Crew#NONE}
 * @param aim where its gunner aims its turrets, in radians counter-clockwise from the x axis; NaN
 *     with no gunner
 */
public record MotherShipState(
    String id,
    String ship,
    double x,
    double y,
    double heading,
    double velocityX,
    double velocityY,
    int team,
    double radius,
    double length,
    double shield,
    double fullShield,
    boolean destroyed,
    boolean moving,
    int fightersLeft,
    List<Part> parts,
    int helm,
    int gunner,
    double aim) {

  /** Copies the list. */
  public MotherShipState {
    parts = List.copyOf(parts);
  }

  /**
   * A mother ship with no player aboard, as every one before W9b.
   *
   * @param id name of the mother ship in the level
   * @param ship its ship class
   * @param x x of its centre
   * @param y y of its centre
   * @param heading where its nose points
   * @param velocityX its velocity to the right
   * @param velocityY its velocity upward
   * @param team its team
   * @param radius how far its farthest part reaches
   * @param length its length
   * @param shield what is left of its shield
   * @param fullShield its shield when full
   * @param destroyed true once its core is lost
   * @param moving false once its last engine is lost
   * @param fightersLeft how many fighters its hangar still holds
   * @param parts its parts
   */
  public MotherShipState(
      String id,
      String ship,
      double x,
      double y,
      double heading,
      double velocityX,
      double velocityY,
      int team,
      double radius,
      double length,
      double shield,
      double fullShield,
      boolean destroyed,
      boolean moving,
      int fightersLeft,
      List<Part> parts) {
    this(
        id,
        ship,
        x,
        y,
        heading,
        velocityX,
        velocityY,
        team,
        radius,
        length,
        shield,
        fullShield,
        destroyed,
        moving,
        fightersLeft,
        parts,
        Crew.NONE,
        Crew.NONE,
        Double.NaN);
  }

  /**
   * Tells whether a player's slot is aboard: at its helm or at its guns.
   *
   * @param slot the slot
   * @return true when the slot is its helm or its gunner
   */
  public boolean aboard(int slot) {
    return slot >= 0 && (slot == helm || slot == gunner);
  }

  /**
   * A part of a mother ship as it is after the latest step.
   *
   * @param id the part's name in the level: the mother ship's name, a full stop and its own
   * @param kind what it is, one of {@code PartDef.KINDS}
   * @param x x of its centre
   * @param y y of its centre
   * @param radius the radius of its circle, in e
   * @param hull what is left of its hull; 0 once it is lost
   * @param fullHull its hull when whole
   * @param destroyed true once it is lost
   * @param barrel where a turret's barrel points, in radians counter-clockwise from the x axis; NaN
   *     for every other kind
   */
  public record Part(
      String id,
      String kind,
      double x,
      double y,
      double radius,
      double hull,
      double fullHull,
      boolean destroyed,
      double barrel) {}
}
