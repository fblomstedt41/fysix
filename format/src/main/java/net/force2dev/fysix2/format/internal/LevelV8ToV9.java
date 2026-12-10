package net.force2dev.fysix2.format.internal;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.JsonNodeFactory;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Level format 8 to 9. Version 8 is frozen as W8's gate left it (docs/adr/0098); version 9 holds
 * what wave W9 adds to a level, one version for the wave (docs/adr/0101). Each field W9 adds is one
 * line of {@link #ADDED}: its name and what a level of version 8 gets. A level of version 8 plays
 * as it did, now with the standard music, {@code orbit}, with no decor and with the standard star
 * dust, 30 grains per square of 1000 e. A version 8 file that holds a field of version 9 is
 * refused.
 */
public final class LevelV8ToV9 implements Migration {

  /**
   * The level's fields that W9 adds, in order, each with its value for a level of version 8. A
   * later part of W9 adds its field here, and to {@code LevelDef}'s constructor of version 8.
   */
  private static final Map<String, JsonNode> ADDED = new LinkedHashMap<>();

  static {
    // The music a level is played to: LevelDef.MUSIC_DEFAULT (docs/adr/0101).
    ADDED.put("music", JsonNodeFactory.instance.textNode("orbit"));
    // Decor behind and in front of the play field: none (docs/adr/0106).
    ADDED.put("decor", JsonNodeFactory.instance.arrayNode());
    // How thick the star dust lies: LevelDef.DUST_DEFAULT (docs/adr/0105).
    ADDED.put("dust", JsonNodeFactory.instance.numberNode(30.0));
  }

  /** Creates the migration. */
  public LevelV8ToV9() {}

  @Override
  public int from() {
    return 8;
  }

  @Override
  public JsonNode apply(JsonNode document) {
    if (document instanceof ObjectNode level) {
      for (Map.Entry<String, JsonNode> field : ADDED.entrySet()) {
        if (level.has(field.getKey())) {
          // Version 8 had no such field, and an unknown field is an error in any version.
          throw new IllegalArgumentException("unknown field '" + field.getKey() + "' in version 8");
        }
        level.set(field.getKey(), field.getValue().deepCopy());
      }
    }
    return document;
  }
}
