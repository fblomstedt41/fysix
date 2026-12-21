package net.force2dev.fysix2.format.internal;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

/**
 * Ship format 4 to 5. Version 5 lets a class be a mother ship, with parts, motion and fighters of
 * its own (field {@code mother}, docs/adr/0084). A version 4 class is a ship of one piece: it gets
 * none, and flies as it did. A version 4 file that already holds the field is refused, since no
 * game of version 4 could have read it.
 */
public final class ShipV4ToV5 implements Migration {

  /** Creates the migration. */
  public ShipV4ToV5() {}

  @Override
  public int from() {
    return 4;
  }

  @Override
  public JsonNode apply(JsonNode document) {
    if (document instanceof ObjectNode ship) {
      if (ship.has("mother")) {
        throw new IllegalArgumentException("unknown field 'mother' in version 4");
      }
      ship.putNull("mother");
    }
    return document;
  }
}
