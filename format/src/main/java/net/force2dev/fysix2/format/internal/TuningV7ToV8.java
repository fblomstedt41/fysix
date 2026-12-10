package net.force2dev.fysix2.format.internal;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

/**
 * Tuning format 7 to 8. Version 8 holds the values of wave W8, one version for both its parts
 * (docs/adr/0083). Those of the ships and weapons (docs/adr/0080) are the jump's distance and
 * charge time (FX_R06.04.11), and the shield pulse's impulse per shield point, reach and damage per
 * unit of impulse (FX_R06.04.12). Those of the team modes (docs/adr/0081) are how far beyond
 * touching a ship reaches a flag or a crystal to take it, how many crystals a ship carries at most,
 * and how long a ship flies on an empty tank before it is brought back (docs/adr/0090). That of the
 * mother ship (docs/adr/0084) is the fighting distance within which the camera shows the whole of a
 * large enemy ship. A version 7 file gets them with the values the game ships with.
 */
public final class TuningV7ToV8 implements Migration {

  // The ships' and weapons' names (docs/adr/0080), then the team modes' (docs/adr/0081), then the
  // mother ship's (docs/adr/0084), then the team modes' time a dry ship flies (docs/adr/0090).
  private static final String[] NAMES = {
    "jump.distance",
    "jump.charge",
    "shieldPulse.impulsePerShield",
    "shieldPulse.reach",
    "shieldPulse.damagePerImpulse",
    "mode.reach",
    "collect.carry",
    "camera.fightDistance",
    "mode.dryTime"
  };

  private static final double[] VALUES = {120, 6, 15, 160, 0.012, 4, 3, 1200, 10};

  /** Creates the migration. */
  public TuningV7ToV8() {}

  @Override
  public int from() {
    return 7;
  }

  @Override
  public JsonNode apply(JsonNode document) {
    if (document.get("values") instanceof ObjectNode values) {
      for (int i = 0; i < NAMES.length; i++) {
        if (!values.has(NAMES[i])) {
          values.put(NAMES[i], VALUES[i]);
        }
      }
    }
    return document;
  }
}
