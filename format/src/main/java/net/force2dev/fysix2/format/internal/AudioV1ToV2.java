package net.force2dev.fysix2.format.internal;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

/**
 * Audio format 1 to 2. Version 2 holds the engine's sound and how far sound carries, which were
 * numbers in the code until release 1.0 (docs/adr/0137, FX_R01.07): the engine's volume and pitch
 * at idle, the pitch the throttle and the afterburner add, and over how many half widths of the
 * view a sound beyond it fades to nothing. A version 1 file gets them with the values the game
 * ships, which are the numbers the code had.
 */
public final class AudioV1ToV2 implements Migration {

  private static final String[] NAMES = {
    "engine.idleVolume",
    "engine.idlePitch",
    "engine.throttlePitch",
    "engine.afterburnerPitch",
    "hearing.fadeViews"
  };

  private static final double[] VALUES = {0.25, 0.8, 0.5, 0.3, 2};

  /** Creates the migration. */
  public AudioV1ToV2() {}

  @Override
  public int from() {
    return 1;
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
