package net.force2dev.fysix2.format.internal;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

/**
 * Tuning format 2 to 3. Version 3 holds the values that wave W3 adds for weapons and damage; a
 * version 2 file gets them with the values the game ships with. Values the old file has are kept as
 * they are. Version 3 grows while wave W3 is built and is fixed at its gate (docs/adr/0023).
 */
public final class TuningV2ToV3 implements Migration {

  private static final String[] NAMES = {
    "weapon.selfHitDelay",
    "damage.wallThreshold",
    "damage.wallFactor",
    "damage.shipThreshold",
    "damage.shipFactor",
    "ship.restitution",
    "respawn.delay",
    "respawn.invulnerable",
    "afterburner.factor",
    "afterburner.time",
    "afterburner.fuelRate"
  };

  private static final double[] VALUES = {0.5, 80, 0.5, 20, 0.3, 0.5, 2, 2, 2, 0.5, 20};

  /** Creates the migration. */
  public TuningV2ToV3() {}

  @Override
  public int from() {
    return 2;
  }

  @Override
  public JsonNode apply(JsonNode document) {
    if (document.get("values") instanceof ObjectNode values) {
      for (int i = 0; i < NAMES.length; i++) {
        if (!values.has(NAMES[i])) {
          values.put(NAMES[i], VALUES[i]);
        }
      }
    }
    return document;
  }
}
