package net.force2dev.fysix2.format.internal;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

/**
 * Tuning format 4 to 5. Version 5 holds the values that wave W5 adds: the fuel the engine burns,
 * the share of a tank on a level with scarce fuel, the push back beyond a soft edge, and what a pad
 * gives a landed ship. A version 4 file gets them with the values the game ships with. Version 5
 * grows while wave W5 is built and is fixed at its gate.
 */
public final class TuningV4ToV5 implements Migration {

  private static final String[] NAMES = {
    "fuel.engineRate",
    "fuel.scarceShare",
    "edge.softPush",
    "pad.fuelRate",
    "pad.repairRate",
    "race.respawnPenalty",
    "race.lostTime"
  };

  private static final double[] VALUES = {1, 0.3, 2, 25, 20, 5, 12};

  /** Creates the migration. */
  public TuningV4ToV5() {}

  @Override
  public int from() {
    return 4;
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
