package net.force2dev.fysix2.sim.internal;

/**
 * The pull at a point: from the bodies, plus the level's pull in a fixed direction (FX_R04.10), all
 * scaled by the rules' gravity factor. How much of it a ship or a loose object feels is up to the
 * tuning values.
 */
final class Gravity {

  private final Bodies bodies;
  private final Rules rules;

  Gravity(Bodies bodies, Rules rules) {
    this.bodies = bodies;
    this.rules = rules;
  }

  /** The pull at a point, in e/s², written into {@code out}. */
  void at(double x, double y, double[] out) {
    bodies.gravityAt(x, y, out);
    out[0] = (out[0] + rules.uniformX) * rules.gravityFactor;
    out[1] = (out[1] + rules.uniformY) * rules.gravityFactor;
  }

  /** Adds the pull in a fixed direction to a pull from the bodies, and scales the sum. */
  void finish(double[] fromBodies) {
    fromBodies[0] = (fromBodies[0] + rules.uniformX) * rules.gravityFactor;
    fromBodies[1] = (fromBodies[1] + rules.uniformY) * rules.gravityFactor;
  }
}
