package net.force2dev.fysix2.format.internal;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

/**
 * Bots' data format 2 to 3. Version 3 holds how the bots share the team modes' tasks, which were
 * numbers in the bots' code before (docs/adr/0088): how many ships of a team make one defender, and
 * in Boll where a ship waits to hook the ball, where a defender waits, and how near the ball it
 * presses to hook it. A file of version 2 gets the values the game shipped with when version 3
 * came, which are the ones the code had.
 */
public final class BotsV2ToV3 implements Migration {

  private static final String[] FIELDS = {"defendEvery", "ballWait", "ballGuard", "hookReach"};

  private static final double[] SHIPPED = {3, 0.7, 0.3, 0.97};

  /** Creates the migration. */
  public BotsV2ToV3() {}

  @Override
  public int from() {
    return 2;
  }

  @Override
  public JsonNode apply(JsonNode document) {
    if (document instanceof ObjectNode bots && bots.get("behaviour") instanceof ObjectNode values) {
      for (int i = 0; i < FIELDS.length; i++) {
        if (values.has(FIELDS[i])) {
          // Version 2 had no such field, and an unknown field is an error in any version.
          throw new IllegalArgumentException(
              "unknown field 'behaviour." + FIELDS[i] + "' in version 2");
        }
        values.put(FIELDS[i], SHIPPED[i]);
      }
    }
    return document;
  }
}
