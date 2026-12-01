package net.force2dev.fysix2.format.internal;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

/**
 * Ship format 2 to 3. Version 3 says what equipment a class can carry and what each piece weighs,
 * and how many rounds of ammunition it carries per weapon (FX_R03.06). A version 2 class carried
 * the afterburner or the brake without weight, and no weapon took ammunition; so it gets both
 * pieces at no mass and no magazines, and flies as it did.
 */
public final class ShipV2ToV3 implements Migration {

  /** Creates the migration. */
  public ShipV2ToV3() {}

  @Override
  public int from() {
    return 2;
  }

  @Override
  public JsonNode apply(JsonNode document) {
    if (document instanceof ObjectNode ship) {
      for (String name : new String[] {"equipment", "magazines"}) {
        if (ship.has(name)) {
          throw new IllegalArgumentException("unknown field '" + name + "' in version 2");
        }
      }
      ObjectNode equipment = ship.putObject("equipment");
      equipment.put("afterburner", 0.0);
      equipment.put("brake", 0.0);
      ship.putObject("magazines");
    }
    return document;
  }
}
