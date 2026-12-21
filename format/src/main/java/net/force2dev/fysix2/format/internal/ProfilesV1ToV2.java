package net.force2dev.fysix2.format.internal;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

/**
 * Profiles format 1 to 2. Version 2 keeps the looks a profile has chosen and the points of the
 * aerobatics it has flown, which unlock looks (FX_R13.12, docs/adr/0106); a profile of version 1
 * has the standard looks and no points. A version 1 file that names either is refused.
 */
public final class ProfilesV1ToV2 implements Migration {

  /** Creates the migration. */
  public ProfilesV1ToV2() {}

  @Override
  public int from() {
    return 1;
  }

  @Override
  public JsonNode apply(JsonNode document) {
    if (document.get("profiles") != null && document.get("profiles").isArray()) {
      for (JsonNode node : document.get("profiles")) {
        if (node instanceof ObjectNode profile) {
          if (profile.has("look")) {
            // Version 1 had no such field, and an unknown field is an error in any version.
            throw new IllegalArgumentException("unknown field 'look' in version 1");
          }
          ObjectNode look = profile.putObject("look");
          look.put("shape", "standard");
          look.put("flame", "standard");
          look.put("explosion", "standard");
          if (profile.get("stats") instanceof ObjectNode stats) {
            if (stats.has("stuntPoints")) {
              throw new IllegalArgumentException("unknown field 'stuntPoints' in version 1");
            }
            stats.put("stuntPoints", 0);
          }
        }
      }
    }
    return document;
  }
}
