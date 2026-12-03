package net.force2dev.fysix2.format.internal;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

/**
 * Level format 6 to 7. Version 6 is frozen as W6's gate left it (docs/adr/0069); version 7 holds
 * what wave W7 adds to a level (docs/adr/0067, 0068, 0072): doors and cargo, loose objects and
 * containers that are anchored or put back, and the mode Mission. A level of version 6 gets no
 * doors and no cargo, and none of its loose objects and containers is anchored or put back; it
 * plays exactly as it did. A version 6 file that names the mode {@code mission}, or holds a field
 * of version 7, is refused.
 */
public final class LevelV6ToV7 implements Migration {

  private static final String[] LISTS = {"doors", "cargo"};

  private static final String[] OBJECT_LISTS = {"freeBodies", "containers"};

  private static final String[] OBJECT_FIELDS = {"anchored", "resets"};

  /** The mode version 7 adds; version 6 had no missions. */
  private static final String MISSION = "mission";

  /** Creates the migration. */
  public LevelV6ToV7() {}

  @Override
  public int from() {
    return 6;
  }

  @Override
  public JsonNode apply(JsonNode document) {
    if (document instanceof ObjectNode level) {
      for (String list : LISTS) {
        if (level.has(list)) {
          // Version 6 had no such field, and an unknown field is an error in any version.
          throw new IllegalArgumentException("unknown field '" + list + "' in version 6");
        }
        level.putArray(list);
      }
      for (String list : OBJECT_LISTS) {
        JsonNode objects = level.get(list);
        if (objects == null) {
          continue;
        }
        for (int i = 0; i < objects.size(); i++) {
          if (objects.get(i) instanceof ObjectNode object) {
            for (String field : OBJECT_FIELDS) {
              if (object.has(field)) {
                throw new IllegalArgumentException(
                    list + "[" + i + "]." + field + ": unknown field in version 6");
              }
              object.put(field, false);
            }
          }
        }
      }
      JsonNode modes = level.get("modes");
      if (modes != null) {
        for (JsonNode mode : modes) {
          if (MISSION.equals(mode.asText(null))) {
            throw new IllegalArgumentException(
                "modes: '" + MISSION + "' is no mode of version 6; it came with version 7");
          }
        }
      }
    }
    return document;
  }
}
