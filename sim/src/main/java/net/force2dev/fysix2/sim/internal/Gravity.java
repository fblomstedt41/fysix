package net.force2dev.fysix2.sim.internal;

/**
 * The pull at a point: from the bodies and the gravity points, plus the level's pull in a fixed
 * direction (FX_R04.10), all scaled by the rules' gravity factor. How much of it a ship or a loose
 * object feels is up to the tuning values.
 */
final class Gravity {

  private final Bodies bodies;
  private final GravityPoints points;
  private final Zones zones;
  private final Rules rules;

  /** The mother ships, whose own weak pull adds to the rest (FX_R07.12); none until given. */
  private MotherShips motherShips;

  Gravity(Bodies bodies, GravityPoints points, Zones zones, Rules rules) {
    this.bodies = bodies;
    this.points = points;
    this.zones = zones;
    this.rules = rules;
  }

  /**
   * Tells whether the level moves things at a place: it is within a body's range (its pull on or
   * off, docs/adr/0132), a gravity point pulls there, or a zone pulls or carries. There the soft
   * cap takes nothing, so that what the level gives is not braked away (FX_R04.15; flyglabb.md W5,
   * B1).
   */
  boolean moves(double x, double y) {
    return bodies.inAnyRange(x, y) || movesBesideBodies(x, y);
  }

  /** Tells whether a gravity point or a zone moves things at a place; see {@link #moves}. */
  boolean movesBesideBodies(double x, double y) {
    return points.inAnyRange(x, y)
        || zones.moves(x, y)
        || (motherShips != null && motherShips.pulls(x, y));
  }

  /** Adds the mother ships' own pull (FX_R07.12, docs/adr/0084). */
  void pullOf(MotherShips ships) {
    this.motherShips = ships.count > 0 ? ships : null;
  }

  /** The pull at a point, in e/s², written into {@code out}. */
  void at(double x, double y, double[] out) {
    bodies.gravityAt(x, y, out);
    finish(x, y, out);
  }

  /**
   * Adds the pull of the gravity points (FX_R07.03.03) and the pull in a fixed direction to a pull
   * from the bodies at a place, and scales the sum.
   */
  void finish(double x, double y, double[] fromBodies) {
    points.addAt(x, y, fromBodies);
    if (motherShips != null) {
      motherShips.addPull(x, y, fromBodies);
    }
    zones.addGravity(x, y, fromBodies);
    fromBodies[0] = (fromBodies[0] + rules.uniformX) * rules.gravityFactor;
    fromBodies[1] = (fromBodies[1] + rules.uniformY) * rules.gravityFactor;
  }
}
