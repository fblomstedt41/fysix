package net.force2dev.fysix2.format.internal;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

/**
 * Rule format 1 to 2. Version 2 may give every player's ship one weapon only ({@code onlyWeapon})
 * and let one hit destroy a ship ({@code oneHit}, docs/adr/0113), and may lay every ship's shield
 * in four parts ({@code shieldsInDirections}, docs/adr/0114). A version 1 rule set has none of
 * them, and plays as it did. A version 1 file that already holds one is refused, since no game of
 * version 1 could have read it.
 */
public final class RulesV1ToV2 implements Migration {

  /** Creates the migration. */
  public RulesV1ToV2() {}

  @Override
  public int from() {
    return 1;
  }

  @Override
  public JsonNode apply(JsonNode document) {
    if (document instanceof ObjectNode rules) {
      for (String field : new String[] {"onlyWeapon", "oneHit", "shieldsInDirections"}) {
        if (rules.has(field)) {
          throw new IllegalArgumentException("unknown field '" + field + "' in version 1");
        }
      }
      rules.putNull("onlyWeapon");
      rules.put("oneHit", false);
      rules.put("shieldsInDirections", false);
    }
    return document;
  }
}
