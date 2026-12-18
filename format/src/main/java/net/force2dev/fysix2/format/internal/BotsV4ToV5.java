package net.force2dev.fysix2.format.internal;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

/**
 * Bots' data format 4 to 5. Version 5 holds how a duel bot slings itself round a body and searches
 * for a shot that gravity bends round one (FX_R12.05, docs/adr/0119): the values every bot would do
 * it by, a level's flag {@code slings}, and the level's aim {@code curved}. A file of version 4
 * gets the values the game ships with version 5, and no level of it slings or aims curved: a level
 * of it keeps its own aim, so that every file the game shipped before flies exactly as it flew.
 */
public final class BotsV4ToV5 implements Migration {

  private static final String[] FIELDS = {
    "slingPass",
    "slingEntry",
    "slingLook",
    "slingGiveUp",
    "slingRest",
    "curveSpan",
    "curveHeadings",
    "curveNarrow",
    "curveMiss",
    "curveAimed"
  };

  private static final double[] SHIPPED = {2.0, 0.6, 4, 15, 10, 1.3, 24, 6, 4, 0.02};

  private static final String SLINGS = "slings";

  private static final String CURVED = "curved";

  /** Creates the migration. */
  public BotsV4ToV5() {}

  @Override
  public int from() {
    return 4;
  }

  @Override
  public JsonNode apply(JsonNode document) {
    if (!(document instanceof ObjectNode bots)) {
      return document;
    }
    if (bots.get("behaviour") instanceof ObjectNode values) {
      for (int i = 0; i < FIELDS.length; i++) {
        if (values.has(FIELDS[i])) {
          // Version 4 had no such field, and an unknown field is an error in any version.
          throw new IllegalArgumentException(
              "unknown field 'behaviour." + FIELDS[i] + "' in version 4");
        }
        values.put(FIELDS[i], SHIPPED[i]);
      }
    }
    JsonNode levels = bots.get("levels");
    if (levels != null && levels.isArray()) {
      for (int i = 0; i < levels.size(); i++) {
        if (levels.get(i) instanceof ObjectNode level) {
          if (level.has(SLINGS)) {
            throw new IllegalArgumentException(
                "unknown field 'levels[" + i + "]." + SLINGS + "' in version 4");
          }
          if (level.get("aim") != null && CURVED.equals(level.get("aim").asText())) {
            throw new IllegalArgumentException(
                "levels[" + i + "].aim: '" + CURVED + "' came with version 5");
          }
          level.put(SLINGS, false);
        }
      }
    }
    return document;
  }
}
