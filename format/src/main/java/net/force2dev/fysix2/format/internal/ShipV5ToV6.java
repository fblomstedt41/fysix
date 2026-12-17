package net.force2dev.fysix2.format.internal;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

/**
 * Ship format 5 to 6. Version 6 lets a class have side thrusters (field {@code sideThrusters},
 * docs/adr/0112). A version 5 class has none, and flies as it did. A version 5 file that already
 * holds the field is refused, since no game of version 5 could have read it.
 */
public final class ShipV5ToV6 implements Migration {

  /** Creates the migration. */
  public ShipV5ToV6() {}

  @Override
  public int from() {
    return 5;
  }

  @Override
  public JsonNode apply(JsonNode document) {
    if (document instanceof ObjectNode ship) {
      if (ship.has("sideThrusters")) {
        throw new IllegalArgumentException("unknown field 'sideThrusters' in version 5");
      }
      ship.putNull("sideThrusters");
    }
    return document;
  }
}
