package net.force2dev.fysix2.format.internal;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

/**
 * Weapon format 2 to 3. Version 3 lets a weapon lay mines instead of firing shots, as the
 * minelayer's does (FX_R06.04.06). A weapon made before that fires shots.
 */
public final class WeaponV2ToV3 implements Migration {

  /** Creates the migration. */
  public WeaponV2ToV3() {}

  @Override
  public int from() {
    return 2;
  }

  @Override
  public JsonNode apply(JsonNode document) {
    if (document instanceof ObjectNode weapon) {
      if (weapon.has("mine")) {
        // Version 2 had no such field, and an unknown field is an error in any version.
        throw new IllegalArgumentException("unknown field 'mine' in version 2");
      }
      weapon.putNull("mine");
    }
    return document;
  }
}
