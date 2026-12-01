package net.force2dev.fysix2.format.internal;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import net.force2dev.fysix2.format.api.LevelDef;

/**
 * Level format 4 to 5. Version 5 states what a level is and how its world behaves: a description
 * and a builder, the edge, the drag of space, the fuel, the modes, what gravity is for, and the
 * camera's limits (FX_R07.01); and each wall states its material (FX_R07.06). A level of version 4
 * gets a wall at the edge, no drag, a full tank, the duel, no stated role for gravity, and the
 * camera's limits as they were; it plays exactly as it did. Version 5 grows while wave W5 is built
 * and is fixed at its gate.
 */
public final class LevelV4ToV5 implements Migration {

  private static final String[] FIELDS = {
    "description",
    "builder",
    "edge",
    "drag",
    "fuel",
    "modes",
    "gravityRole",
    "minView",
    "maxView",
    "gravityPoints",
    "pads",
    "zones",
    "gates"
  };

  /** Creates the migration. */
  public LevelV4ToV5() {}

  @Override
  public int from() {
    return 4;
  }

  @Override
  public JsonNode apply(JsonNode document) {
    if (document instanceof ObjectNode level) {
      for (String field : FIELDS) {
        if (level.has(field)) {
          // Version 4 had no such field, and an unknown field is an error in any version.
          throw new IllegalArgumentException("unknown field '" + field + "' in version 4");
        }
      }
      level.put("description", "");
      level.put("builder", "");
      level.put("edge", LevelDef.EDGE_WALL);
      level.put("drag", 0.0);
      level.put("fuel", LevelDef.FUEL_PLENTY);
      level.putArray("modes").add("duel");
      level.put("gravityRole", "none");
      level.put("minView", LevelDef.DEFAULT_MIN_VIEW);
      level.put("maxView", LevelDef.DEFAULT_MAX_VIEW);
      level.putArray("gravityPoints");
      level.putArray("pads");
      level.putArray("zones");
      level.putArray("gates");
      if (level.get("walls") != null) {
        for (JsonNode wall : level.get("walls")) {
          if (wall instanceof ObjectNode object) {
            if (object.has("material")) {
              throw new IllegalArgumentException("unknown field 'material' in version 4");
            }
            // Every wall of version 4 is of the standard material.
            ObjectNode material = object.putObject("material");
            material.put("bounce", 1.0);
            material.put("friction", 1.0);
            material.put("damage", 1.0);
          }
        }
      }
    }
    return document;
  }
}
