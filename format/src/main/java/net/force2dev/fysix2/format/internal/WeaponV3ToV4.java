package net.force2dev.fysix2.format.internal;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

/**
 * Weapon format 3 to 4. Version 4 lets a weapon fire a fan of shots (the spreader, FX_R06.04.02), a
 * shot that seeks its target (the homing missile, FX_R06.04.04) or a beam that hits at once (the
 * laser, FX_R06.04.05). A weapon made before that fires one shot at a time that flies where it is
 * fired, or lays mines, as it did.
 */
public final class WeaponV3ToV4 implements Migration {

  private static final String[] FIELDS = {"spread", "homing", "beam"};

  /** Creates the migration. */
  public WeaponV3ToV4() {}

  @Override
  public int from() {
    return 3;
  }

  @Override
  public JsonNode apply(JsonNode document) {
    if (document instanceof ObjectNode weapon) {
      for (String field : FIELDS) {
        if (weapon.has(field)) {
          // Version 3 had no such field, and an unknown field is an error in any version.
          throw new IllegalArgumentException("unknown field '" + field + "' in version 3");
        }
      }
      for (String field : FIELDS) {
        weapon.putNull(field);
      }
    }
    return document;
  }
}
