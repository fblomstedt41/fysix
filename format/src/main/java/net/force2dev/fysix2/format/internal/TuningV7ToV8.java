package net.force2dev.fysix2.format.internal;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

/**
 * Tuning format 7 to 8. Version 8 holds the values of wave W8. Those of the ships and weapons
 * (docs/adr/0080) are the jump's distance and charge time (FX_R06.04.11), and the shield pulse's
 * impulse per shield point, reach and damage per unit of impulse (FX_R06.04.12). A version 7 file
 * gets them with the values the game ships with.
 */
public final class TuningV7ToV8 implements Migration {

  // The ships' and weapons' names of W8 (docs/adr/0080), kept together.
  private static final String[] NAMES = {
    "jump.distance",
    "jump.charge",
    "shieldPulse.impulsePerShield",
    "shieldPulse.reach",
    "shieldPulse.damagePerImpulse"
  };

  private static final double[] VALUES = {120, 6, 15, 160, 0.012};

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
