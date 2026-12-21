package net.force2dev.fysix2.format.internal;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.BooleanNode;
import com.fasterxml.jackson.databind.node.JsonNodeFactory;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.util.LinkedHashMap;
import java.util.Map;
import net.force2dev.fysix2.format.api.SettingsDef;

/**
 * Settings format 2 to 3. Version 3 holds what wave W9 adds to the settings, one version for the
 * wave (docs/adr/0100, 0103, 0106): the colours for the player's colour vision and fewer flashes
 * (FX_R16.10), whether a race shows the ghost of the best lap (FX_R09.06), whether the background
 * grid is shown (FX_R14.10, docs/adr/0105), and whether thrust and the ability are held or toggled
 * (FX_R16.10, docs/adr/0103). Each field W9 adds is one line of {@link #ADDED}: its name and what a
 * file of version 2 gets, which is how the game behaved before. A version 2 file that already names
 * one is refused.
 */
public final class SettingsV2ToV3 implements Migration {

  /** The settings' fields that W9 adds, in order, each with its value for a file of version 2. */
  private static final Map<String, JsonNode> ADDED = new LinkedHashMap<>();

  static {
    // Style B's own colours (docs/adr/0100).
    ADDED.put("colourVision", JsonNodeFactory.instance.textNode(SettingsDef.NORMAL_COLOURS));
    // Every flash (docs/adr/0100).
    ADDED.put("fewerFlashes", BooleanNode.FALSE);
    // The ghost of the best lap shown in a race (docs/adr/0106).
    ADDED.put("ghost", BooleanNode.TRUE);
    // The background grid shown (docs/adr/0105).
    ADDED.put("grid", BooleanNode.TRUE);
    // Thrust and the ability held (docs/adr/0103).
    ADDED.put("toggleThrust", BooleanNode.FALSE);
    ADDED.put("toggleAbility", BooleanNode.FALSE);
  }

  /** Creates the migration. */
  public SettingsV2ToV3() {}

  @Override
  public int from() {
    return 2;
  }

  @Override
  public JsonNode apply(JsonNode document) {
    if (document instanceof ObjectNode settings) {
      for (Map.Entry<String, JsonNode> field : ADDED.entrySet()) {
        if (settings.has(field.getKey())) {
          // Version 2 had no such field, and an unknown field is an error in any version.
          throw new IllegalArgumentException("unknown field '" + field.getKey() + "' in version 2");
        }
        settings.set(field.getKey(), field.getValue().deepCopy());
      }
    }
    return document;
  }
}
