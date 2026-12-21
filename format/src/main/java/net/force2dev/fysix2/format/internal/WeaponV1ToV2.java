package net.force2dev.fysix2.format.internal;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

/**
 * Weapon format 1 to 2. Version 2 lets a shot set off a shockwave where it ends, as a bomb's does
 * (FX_R06.04.07). A weapon made before that does not explode.
 */
public final class WeaponV1ToV2 implements Migration {

  private static final String[] FIELDS = {"blastImpulse", "blastReach", "blastDamagePerImpulse"};

  /** Creates the migration. */
  public WeaponV1ToV2() {}

  @Override
  public int from() {
    return 1;
  }

  @Override
  public JsonNode apply(JsonNode document) {
    if (document instanceof ObjectNode weapon) {
      for (String field : FIELDS) {
        if (weapon.has(field)) {
          // Version 1 had no such field, and an unknown field is an error in any version.
          throw new IllegalArgumentException("unknown field '" + field + "' in version 1");
        }
        weapon.put(field, 0.0);
      }
    }
    return document;
  }
}
