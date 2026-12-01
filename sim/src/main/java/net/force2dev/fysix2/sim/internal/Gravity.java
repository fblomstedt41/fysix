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

  Gravity(Bodies bodies, GravityPoints points, Zones zones, Rules rules) {
    this.bodies = bodies;
    this.points = points;
    this.zones = zones;
    this.rules = rules;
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
    zones.addGravity(x, y, fromBodies);
    fromBodies[0] = (fromBodies[0] + rules.uniformX) * rules.gravityFactor;
    fromBodies[1] = (fromBodies[1] + rules.uniformY) * rules.gravityFactor;
  }
}
