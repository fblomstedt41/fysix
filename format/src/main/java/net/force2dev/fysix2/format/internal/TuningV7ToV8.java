package net.force2dev.fysix2.format.internal;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

/**
 * Tuning format 7 to 8. Version 8 holds the values of wave W8. Those of the team modes
 * (docs/adr/0081) are how far beyond touching a ship reaches a flag or a crystal to take it, and
 * how many crystals a ship carries at most. A version 7 file gets them with the values the game
 * ships with.
 */
public final class TuningV7ToV8 implements Migration {

  /** The team modes' values (docs/adr/0081), together. */
  private static final String[] NAMES = {"mode.reach", "collect.carry"};

  private static final double[] VALUES = {4, 3};

  /** Creates the migration. */
  public TuningV7ToV8() {}

  @Override
  public int from() {
    return 7;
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
