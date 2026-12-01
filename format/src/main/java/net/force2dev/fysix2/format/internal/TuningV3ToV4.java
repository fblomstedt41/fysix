package net.force2dev.fysix2.format.internal;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

/**
 * Tuning format 3 to 4. Version 4 holds the values that wave W4 adds for shockwaves, shrapnel and
 * the engine's jet; a version 3 file gets them with the values the game ships with. Values the old
 * file has are kept as they are. Version 4 grows while wave W4 is built and is fixed at its gate
 * (docs/adr/0040).
 */
public final class TuningV3ToV4 implements Migration {

  private static final String[] NAMES = {
    "wave.frontSpeed",
    "wave.frontWidth",
    "wave.smallRadius",
    "wave.mediumRadius",
    "wave.largeRadius",
    "wave.smallImpulse",
    "wave.mediumImpulse",
    "wave.largeImpulse",
    "wave.damageReach",
    "wave.damagePerImpulse",
    "wave.mediumMass",
    "wave.largeMass",
    "shrapnel.perMass",
    "wave.leastMass",
    "jet.range",
    "jet.halfAngle",
    "jet.referenceForce"
  };

  private static final double[] VALUES = {
    800, 60, 300, 1000, 4000, 600, 2000, 8000, 0.25, 0.02, 50, 500, 1.0, 5, 60, 15, 2200
  };

  /** Creates the migration. */
  public TuningV3ToV4() {}

  @Override
  public int from() {
    return 3;
  }

  @Override
  public JsonNode apply(JsonNode document) {
    if (document.get("values") instanceof ObjectNode values) {
      for (int i = 0; i < NAMES.length; i++) {
        if (!values.has(NAMES[i])) {
          values.put(NAMES[i], VALUES[i]);
        }
      }
      // The client drew its own fronts at this speed; it now draws the simulation's waves.
      values.remove("blast.frontSpeed");
    }
    return document;
  }
}
