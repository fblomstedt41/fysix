package net.force2dev.fysix2.format.internal;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

/**
 * Level format 1 to 2. Version 2 gave every body a slingshot bonus (FX_R04.14). A level made before
 * that has none, so each of its bodies gets a bonus of zero and plays exactly as it did.
 */
public final class LevelV1ToV2 implements Migration {

  /** Creates the migration. */
  public LevelV1ToV2() {}

  @Override
  public int from() {
    return 1;
  }

  @Override
  public JsonNode apply(JsonNode document) {
    JsonNode bodies = document.get("bodies");
    if (bodies != null && bodies.isArray()) {
      for (JsonNode body : bodies) {
        if (body instanceof ObjectNode object && !object.has("slingBonus")) {
          object.put("slingBonus", 0.0);
        }
      }
    }
    return document;
  }
}
