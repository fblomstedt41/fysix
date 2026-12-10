package net.force2dev.fysix2.format.internal;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

/**
 * Settings format 3 to 4. Version 4 adds whether a race shows the ghost of the best lap (FX_R09.06,
 * docs/adr/0106); a version 3 file shows it, as a new player's settings do.
 */
public final class SettingsV3ToV4 implements Migration {

  /** Creates the migration. */
  public SettingsV3ToV4() {}

  @Override
  public int from() {
    return 3;
  }

  @Override
  public JsonNode apply(JsonNode document) {
    if (document instanceof ObjectNode settings) {
      if (settings.has("ghost")) {
        // Version 3 had no such field, and an unknown field is an error in any version.
        throw new IllegalArgumentException("unknown field 'ghost' in version 3");
      }
      settings.put("ghost", true);
    }
    return document;
  }
}
