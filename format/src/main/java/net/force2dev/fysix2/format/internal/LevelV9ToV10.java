package net.force2dev.fysix2.format.internal;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.JsonNodeFactory;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Level format 9 to 10. Version 9 is W9's (docs/adr/0101); version 10 holds what wave W9b adds to a
 * level, one version for the wave (docs/adr/0115). Each field W9b adds to the level itself is one
 * line of {@link #ADDED}: its name and what a level of version 9 gets. A field W9b adds to a wall's
 * material is given by hand below: every wall's material gains its toughness, 0 for a wall that
 * does not wear, as no wall of version 9 does (FX_R07.07, docs/adr/0116). A level of version 9
 * plays as it did, with no wormholes and no wall that wears. A version 9 file that holds a field of
 * version 10 is refused.
 */
public final class LevelV9ToV10 implements Migration {

  /**
   * The level's fields that W9b adds, in order, each with its value for a level of version 9. A
   * later part of W9b adds its field here, and to {@code LevelDef}'s constructor of version 9.
   */
  private static final Map<String, JsonNode> ADDED = new LinkedHashMap<>();

  static {
    // The wormholes: none (docs/adr/0115).
    ADDED.put("wormholes", JsonNodeFactory.instance.arrayNode());
  }

  /** Creates the migration. */
  public LevelV9ToV10() {}

  @Override
  public int from() {
    return 9;
  }

  @Override
  public JsonNode apply(JsonNode document) {
    if (document instanceof ObjectNode level) {
      for (Map.Entry<String, JsonNode> field : ADDED.entrySet()) {
        if (level.has(field.getKey())) {
          // Version 9 had no such field, and an unknown field is an error in any version.
          throw new IllegalArgumentException("unknown field '" + field.getKey() + "' in version 9");
        }
        level.set(field.getKey(), field.getValue().deepCopy());
      }
      if (level.get("walls") != null) {
        for (JsonNode wall : level.get("walls")) {
          if (wall.get("material") instanceof ObjectNode material) {
            if (material.has("toughness")) {
              throw new IllegalArgumentException("unknown field 'toughness' in version 9");
            }
            material.put("toughness", 0.0);
          }
        }
      }
    }
    return document;
  }
}
