package net.force2dev.fysix2.format.api;

import java.util.List;

/**
 * A mother ship of a level (FX_R07.03.17, docs/adr/0084): a large ship in parts that the simulation
 * itself moves, with turrets that aim one by one and a hangar that launches fighters (FX_R12.08).
 * Its parts, weapons and values are its ship class's ({@link ShipDef#mother}); here are where it
 * starts, whose it is, and how it behaves. What the names point at is the simulation's check, as
 * for a computer ship ({@link EnemyDef}).
 *
 * @param id name of the mother ship, unique within the level; its parts are named after it
 * @param ship the ship class it is, by id: a class with parts
 * @param x x of its centre at the start, in e
 * @param y y of its centre at the start, in e
 * @param headingDegrees where its nose points at the start, in degrees counter-clockwise from the x
 *     axis
 * @param team the team it belongs to, 0 or more: its turrets and fighters spare that team's ships
 * @param behaviour how it moves: one of {@link #BEHAVIOURS}
 * @param path the path it follows, by name, for the behaviour {@link #PATH}; empty otherwise, or
 *     before one is chosen
 */
public record MotherShipDef(
    String id,
    String ship,
    double x,
    double y,
    double headingDegrees,
    int team,
    String behaviour,
    String path) {

  /** It stays where it is, keeping its heading; its turrets and fighters fight for it. */
  public static final String GUARD = "guard";

  /** It follows its path, round on a loop and back at each end of a line. */
  public static final String PATH = "path";

  /** It turns toward the nearest ship of another team it sees and closes to its standoff. */
  public static final String HUNT = "hunt";

  /** The behaviours of a mother ship. */
  public static final List<String> BEHAVIOURS = List.of(GUARD, PATH, HUNT);

  /**
   * The name a part of a mother ship has in its level: the ship's name, a full stop, and the part's
   * own name. A mission names a part by it.
   *
   * @param motherShip the mother ship's name
   * @param part the part's name within its class
   * @return the part's name in the level
   */
  public static String partName(String motherShip, String part) {
    return motherShip + "." + part;
  }
}
