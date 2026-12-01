package net.force2dev.fysix2.format.internal;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

/**
 * Settings format 1 to 2. Version 2 sets the distortion, the screen shake, the flashes and the
 * particles each on its own (FX_R14.16); version 1 had one share for all, which each now gets.
 */
public final class SettingsV1ToV2 implements Migration {

  private static final String[] FIELDS = {"distortion", "shake", "flashes", "particles"};

  /** Creates the migration. */
  public SettingsV1ToV2() {}

  @Override
  public int from() {
    return 1;
  }

  @Override
  public JsonNode apply(JsonNode document) {
    if (document instanceof ObjectNode settings) {
      for (String field : FIELDS) {
        if (settings.has(field)) {
          // Version 1 had no such field, and an unknown field is an error in any version.
          throw new IllegalArgumentException("unknown field '" + field + "' in version 1");
        }
      }
      JsonNode effects = settings.remove("effects");
      double share = effects == null ? 1.0 : effects.asDouble();
      for (String field : FIELDS) {
        settings.put(field, share);
      }
    }
    return document;
  }
}
