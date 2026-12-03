package net.force2dev.fysix2.format.internal;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

/**
 * Level format 5 to 6. Version 6 holds the objects of wave W6: a body can be a star, and a level
 * can hold cannon turrets, pickups, explosive containers and mines, ships the computer flies, the
 * paths they follow and the waves of the mode Waves, and, from wave W7, doors and cargo. A level of
 * version 5 gets none of them, no loose object is anchored or put back, and every body stays a
 * planet or moon; it plays exactly as it did. Version 6 grew while wave W6 was built, and again in
 * W7's second part (docs/adr/0068); a version 6 file written before that lacks the new fields and
 * is refused.
 */
public final class LevelV5ToV6 implements Migration {

  private static final String[] LISTS = {
    "turrets", "pickups", "containers", "mines", "enemies", "paths", "waves", "doors", "cargo"
  };

  /** Creates the migration. */
  public LevelV5ToV6() {}

  @Override
  public int from() {
    return 5;
  }

  @Override
  public JsonNode apply(JsonNode document) {
    if (document instanceof ObjectNode level) {
      for (String list : LISTS) {
        if (level.has(list)) {
          // Version 5 had no such field, and an unknown field is an error in any version.
          throw new IllegalArgumentException("unknown field '" + list + "' in version 5");
        }
        level.putArray(list);
      }
      if (level.get("freeBodies") != null) {
        // Version 6 lets a loose object be anchored and be put back (FX_R07.15); none was.
        for (JsonNode free : level.get("freeBodies")) {
          if (free instanceof ObjectNode object) {
            for (String field : new String[] {"anchored", "resets"}) {
              if (object.has(field)) {
                throw new IllegalArgumentException("unknown field '" + field + "' in version 5");
              }
              object.put(field, false);
            }
          }
        }
      }
      if (level.get("bodies") != null) {
        for (JsonNode body : level.get("bodies")) {
          if (body instanceof ObjectNode object) {
            if (object.has("star")) {
              throw new IllegalArgumentException("unknown field 'star' in version 5");
            }
            object.putNull("star");
          }
        }
      }
    }
    return document;
  }
}
