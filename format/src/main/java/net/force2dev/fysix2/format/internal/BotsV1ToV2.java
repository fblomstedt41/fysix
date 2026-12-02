package net.force2dev.fysix2.format.internal;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

/**
 * Bots' data format 1 to 2. Version 2 holds what the ships the computer flies need besides the duel
 * bot's values: how near a ship of another team draws one that follows a path, guards or escorts,
 * how near a point of its path counts as reached, how far behind the ship it escorts it keeps, how
 * far apart it lays its mines, and how near its bomb must pass the target (FX_R12.06, FX_R12.07). A
 * file of version 1 gets the values the game shipped with when version 2 came.
 */
public final class BotsV1ToV2 implements Migration {

  private static final String[] FIELDS = {
    "notice", "waypoint", "escortDistance", "mineSpacing", "bombMiss"
  };

  private static final double[] SHIPPED = {600, 60, 80, 120, 50};

  /** Creates the migration. */
  public BotsV1ToV2() {}

  @Override
  public int from() {
    return 1;
  }

  @Override
  public JsonNode apply(JsonNode document) {
    if (document instanceof ObjectNode bots && bots.get("behaviour") instanceof ObjectNode values) {
      for (int i = 0; i < FIELDS.length; i++) {
        if (values.has(FIELDS[i])) {
          // Version 1 had no such field, and an unknown field is an error in any version.
          throw new IllegalArgumentException(
              "unknown field 'behaviour." + FIELDS[i] + "' in version 1");
        }
        values.put(FIELDS[i], SHIPPED[i]);
      }
    }
    return document;
  }
}
