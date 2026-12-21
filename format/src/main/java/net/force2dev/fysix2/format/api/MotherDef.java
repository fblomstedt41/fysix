package net.force2dev.fysix2.format.api;

import java.util.List;

/**
 * What makes a ship class a mother ship (FX_R03.12, FX_R12.08, docs/adr/0084): its parts, how it
 * moves, the fighters it launches, and its own weak gravity. A mother ship is a level's object
 * ({@link MotherShipDef}), never flown in a slot. Of its class's own fields it uses the outline
 * (drawn), the radius (how far its farthest part reaches), the mass and the engine's force (its
 * acceleration, the one divided by the other), the turn rate, the shield, its pause and its rate
 * (the shield generator's shield), and the weapons (those its turrets fire). The hull, the energy,
 * the fuel and the equipment of the class are not read: each part has its own hull, and a mother
 * ship needs neither energy nor fuel.
 *
 * @param parts its parts, at least one, exactly one of them the core
 * @param maxSpeed the most it moves at, in e/s
 * @param sight how far it sees a ship of another team, in e: one it hunts, and it launches its
 *     fighters only while one is within this
 * @param standoff how near, in e, it comes to the ship it hunts before it stops
 * @param launchShip the ship class of the fighters it launches, by id; empty for none
 * @param launchEvery the seconds between two launches; 0 when it launches none
 * @param launchMost the most of its fighters in play at once; 0 when it launches none
 * @param launchTotal how many fighters its hangar holds in all; 0 when it launches none
 * @param pull its own gravity at its radius, in e/s² (FX_R07.12); 0 for none
 * @param pullRange how far its pull reaches from its centre, in e; 0 for none
 */
public record MotherDef(
    List<PartDef> parts,
    double maxSpeed,
    double sight,
    double standoff,
    String launchShip,
    double launchEvery,
    int launchMost,
    int launchTotal,
    double pull,
    double pullRange) {

  /** Copies the list. */
  public MotherDef {
    parts = List.copyOf(parts);
  }

  /**
   * How long the ship is from the back of its rearmost part to the front of its foremost, in e:
   * what the camera compares with a ship's length (FX_R08.04).
   *
   * @return the length, in e
   */
  public double length() {
    double front = Double.NEGATIVE_INFINITY;
    double back = Double.POSITIVE_INFINITY;
    for (PartDef part : parts) {
      front = StrictMath.max(front, part.x() + part.radius());
      back = StrictMath.min(back, part.x() - part.radius());
    }
    return parts.isEmpty() ? 0 : front - back;
  }
}
