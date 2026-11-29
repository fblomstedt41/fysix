package net.force2dev.fysix2.format.internal;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

/**
 * Level format 2 to 3. Version 3 lets a level have a pull in a fixed direction (FX_R04.10) and
 * walls that destroy a ship on contact (FX_R02.09). A level made before that has neither, so it
 * gets no such pull and ordinary walls, and plays exactly as it did.
 */
public final class LevelV2ToV3 implements Migration {

  /** Creates the migration. */
  public LevelV2ToV3() {}

  @Override
  public int from() {
    return 2;
  }

  @Override
  public JsonNode apply(JsonNode document) {
    if (document instanceof ObjectNode level) {
      for (String field : new String[] {"uniformGravity", "deadlyWalls"}) {
        if (level.has(field)) {
          // Version 2 had no such field, and an unknown field is an error in any version.
          throw new IllegalArgumentException("unknown field '" + field + "' in version 2");
        }
      }
      ObjectNode gravity = level.putObject("uniformGravity");
      gravity.put("x", 0.0);
      gravity.put("y", 0.0);
      level.put("deadlyWalls", false);
    }
    return document;
  }
}
