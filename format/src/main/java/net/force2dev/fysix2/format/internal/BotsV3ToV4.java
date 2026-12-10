package net.force2dev.fysix2.format.internal;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

/**
 * Bots' data format 3 to 4. Version 4 holds how full a tank a duel bot lights its afterburner from,
 * a number in the bots' code before, which the W8 gate's bot fixes raised from half the tank
 * (docs/adr/0092). A file of version 3 gets the value the game ships with version 4, so that every
 * file the game shipped before flies as the game now flies.
 */
public final class BotsV3ToV4 implements Migration {

  private static final String FIELD = "burstAbove";

  private static final double SHIPPED = 0.8;

  /** Creates the migration. */
  public BotsV3ToV4() {}

  @Override
  public int from() {
    return 3;
  }

  @Override
  public JsonNode apply(JsonNode document) {
    if (document instanceof ObjectNode bots && bots.get("behaviour") instanceof ObjectNode values) {
      if (values.has(FIELD)) {
        // Version 3 had no such field, and an unknown field is an error in any version.
        throw new IllegalArgumentException("unknown field 'behaviour." + FIELD + "' in version 3");
      }
      values.put(FIELD, SHIPPED);
    }
    return document;
  }
}
