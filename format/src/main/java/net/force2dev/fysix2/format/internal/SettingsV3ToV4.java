package net.force2dev.fysix2.format.internal;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.JsonNodeFactory;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.util.LinkedHashMap;
import java.util.Map;
import net.force2dev.fysix2.format.api.SettingsDef;

/**
 * Settings format 3 to 4 (docs/adr/0133). Version 4 holds what release 1.0 adds to the settings:
 * the window's size (FX_R16.06) and each player's own gamepad buttons (FX_R02.05). A file of
 * version 3 gets the window the game opened before, 1280 × 720, and the gamepad's default buttons
 * for every player, which an empty map means. A version 3 file that already names one is refused.
 */
public final class SettingsV3ToV4 implements Migration {

  /** The settings' fields that 1.0 adds, in order, each with its value for a file of version 3. */
  private static final Map<String, JsonNode> ADDED = new LinkedHashMap<>();

  static {
    JsonNodeFactory nodes = JsonNodeFactory.instance;
    // The window the game always opened (docs/adr/0070).
    ADDED.put("windowSize", nodes.textNode(SettingsDef.DEFAULT_WINDOW));
    // The default buttons for each of the four players (docs/adr/0095).
    ArrayNode buttons = nodes.arrayNode();
    for (int p = 0; p < SettingsDef.PLAYERS; p++) {
      buttons.addObject();
    }
    ADDED.put("padButtons", buttons);
  }

  /** Creates the migration. */
  public SettingsV3ToV4() {}

  @Override
  public int from() {
    return 3;
  }

  @Override
  public JsonNode apply(JsonNode document) {
    if (document instanceof ObjectNode settings) {
      for (Map.Entry<String, JsonNode> field : ADDED.entrySet()) {
        if (settings.has(field.getKey())) {
          // Version 3 had no such field, and an unknown field is an error in any version.
          throw new IllegalArgumentException("unknown field '" + field.getKey() + "' in version 3");
        }
        settings.set(field.getKey(), field.getValue().deepCopy());
      }
    }
    return document;
  }
}
