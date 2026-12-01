package net.force2dev.fysix2.format.internal;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

/**
 * Level format 3 to 4. Version 4 gives a loose object a hull and an outline, so that it can be an
 * asteroid (FX_R07.03.04). A loose object made before that cannot be destroyed and is round, and
 * plays exactly as it did.
 */
public final class LevelV3ToV4 implements Migration {

  /** Creates the migration. */
  public LevelV3ToV4() {}

  @Override
  public int from() {
    return 3;
  }

  @Override
  public JsonNode apply(JsonNode document) {
    if (document instanceof ObjectNode level && level.get("freeBodies") != null) {
      for (JsonNode free : level.get("freeBodies")) {
        if (free instanceof ObjectNode object) {
          for (String field : new String[] {"hull", "shape"}) {
            if (object.has(field)) {
              // Version 3 had no such field, and an unknown field is an error in any version.
              throw new IllegalArgumentException("unknown field '" + field + "' in version 3");
            }
          }
          object.put("hull", 0.0);
          object.putArray("shape");
        }
      }
    }
    return document;
  }
}
