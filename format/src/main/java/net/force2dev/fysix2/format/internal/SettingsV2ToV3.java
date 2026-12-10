package net.force2dev.fysix2.format.internal;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import net.force2dev.fysix2.format.api.SettingsDef;

/**
 * Settings format 2 to 3. Version 3 adds the colours for the player's colour vision and fewer
 * flashes (FX_R16.10, docs/adr/0100), and whether thrust and the ability are held or toggled
 * (FX_R16.10, docs/adr/0103); a version 2 file gets style B's own colours, every flash, and thrust
 * and the ability held, as the game had them.
 */
public final class SettingsV2ToV3 implements Migration {

  /** Creates the migration. */
  public SettingsV2ToV3() {}

  @Override
  public int from() {
    return 2;
  }

  @Override
  public JsonNode apply(JsonNode document) {
    if (document instanceof ObjectNode settings) {
      for (String field :
          new String[] {"colourVision", "fewerFlashes", "toggleThrust", "toggleAbility"}) {
        if (settings.has(field)) {
          // Version 2 had no such field, and an unknown field is an error in any version.
          throw new IllegalArgumentException("unknown field '" + field + "' in version 2");
        }
      }
      settings.put("colourVision", SettingsDef.NORMAL_COLOURS);
      settings.put("fewerFlashes", false);
      settings.put("toggleThrust", false);
      settings.put("toggleAbility", false);
    }
    return document;
  }
}
