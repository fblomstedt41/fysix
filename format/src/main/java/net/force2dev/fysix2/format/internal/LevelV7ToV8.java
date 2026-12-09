package net.force2dev.fysix2.format.internal;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.util.List;

/**
 * Level format 7 to 8. Version 7 is frozen as W7's gate left it (docs/adr/0079); version 8 holds
 * what wave W8's team modes add to a level (docs/adr/0081): flags, balls, crystals, bases and zones
 * to hold, the team of a start point, and the modes Strid, Erövra flaggan, Samlarkamp, Boll and
 * Håll zonen; the mother ships (docs/adr/0084); and a body's atmosphere (docs/adr/0086). A level of
 * version 7 gets none of the objects, every start point is every team's, and no body has an
 * atmosphere; it plays exactly as it did. A version 7 file that names one of the new modes, or
 * holds a field of version 8, is refused.
 */
public final class LevelV7ToV8 implements Migration {

  private static final String[] LISTS = {
    "flags", "balls", "crystals", "bases", "holdZones", "motherShips"
  };

  /** The team of a start point of every team, as {@code SpawnDef.ANY_TEAM} has it. */
  private static final int ANY_TEAM = -1;

  /** The modes version 8 adds. */
  private static final List<String> NEW_MODES =
      List.of("battle", "flag", "collect", "ball", "hold");

  /** Creates the migration. */
  public LevelV7ToV8() {}

  @Override
  public int from() {
    return 7;
  }

  @Override
  public JsonNode apply(JsonNode document) {
    if (document instanceof ObjectNode level) {
      for (String list : LISTS) {
        if (level.has(list)) {
          // Version 7 had no such field, and an unknown field is an error in any version.
          throw new IllegalArgumentException("unknown field '" + list + "' in version 7");
        }
        level.putArray(list);
      }
      JsonNode spawns = level.get("spawns");
      if (spawns != null) {
        for (int i = 0; i < spawns.size(); i++) {
          if (spawns.get(i) instanceof ObjectNode spawn) {
            if (spawn.has("team")) {
              throw new IllegalArgumentException(
                  "spawns[" + i + "].team: unknown field in version 7");
            }
            spawn.put("team", ANY_TEAM);
          }
        }
      }
      JsonNode bodies = level.get("bodies");
      if (bodies != null) {
        for (int i = 0; i < bodies.size(); i++) {
          if (bodies.get(i) instanceof ObjectNode body) {
            if (body.has("atmosphere")) {
              throw new IllegalArgumentException(
                  "bodies[" + i + "].atmosphere: unknown field in version 7");
            }
            body.putNull("atmosphere");
          }
        }
      }
      JsonNode modes = level.get("modes");
      if (modes != null) {
        for (JsonNode mode : modes) {
          if (NEW_MODES.contains(mode.asText(""))) {
            throw new IllegalArgumentException(
                "modes: '" + mode.asText() + "' is no mode of version 7; it came with version 8");
          }
        }
      }
    }
    return document;
  }
}
