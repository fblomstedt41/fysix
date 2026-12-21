package net.force2dev.fysix2.format.internal;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

/**
 * Tuning format 9 to 10. Version 10 holds the camera's values that were numbers in the code until
 * release 1.0 (docs/adr/0137, FX_R01.07): the room the shared camera leaves round the ships, how
 * fast the zoom keys zoom, the Classic rules' fixed view as a multiple of the open view, over how
 * many half widths beyond a camera's view an explosion's shake fades, the room a player's own
 * automatic zoom leaves round what it frames, and how much its view grows with the free space to
 * the nearest wall. A version 9 file gets them with the values the game ships, which are the
 * numbers the code had.
 */
public final class TuningV9ToV10 implements Migration {

  private static final String[] NAMES = {
    "camera.sharedMargin",
    "camera.zoomKeySeconds",
    "camera.classicFactor",
    "shake.fadeViews",
    "camera.ownMargin",
    "camera.wallViewPerFree"
  };

  private static final double[] VALUES = {1.2, 0.6, 2, 2, 1.15, 1.5};

  /** Creates the migration. */
  public TuningV9ToV10() {}

  @Override
  public int from() {
    return 9;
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
