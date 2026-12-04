package net.force2dev.fysix2.format.internal;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

/**
 * Ship format 3 to 4. Version 4 lets a class carry the jump (FX_R06.04.11) and the shield pulse
 * (FX_R06.04.12) among its equipment. A version 3 class carries what it did: its fields are
 * unchanged, and a version 3 file that names either piece is refused, since no game of version 3
 * could have read it.
 */
public final class ShipV3ToV4 implements Migration {

  private static final String[] NEW_EQUIPMENT = {"jump", "shieldPulse"};

  /** Creates the migration. */
  public ShipV3ToV4() {}

  @Override
  public int from() {
    return 3;
  }

  @Override
  public JsonNode apply(JsonNode document) {
    if (document instanceof ObjectNode ship
        && ship.get("equipment") instanceof ObjectNode equipment) {
      for (String item : NEW_EQUIPMENT) {
        if (equipment.has(item)) {
          throw new IllegalArgumentException(
              "equipment: '" + item + "' is not a piece of equipment in version 3");
        }
      }
    }
    return document;
  }
}
