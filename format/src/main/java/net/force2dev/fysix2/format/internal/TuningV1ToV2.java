package net.force2dev.fysix2.format.internal;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

/**
 * Tuning format 1 to 2. Version 1 is the file as it was when wave W1 closed. Wave W2 added the
 * values for the soft speed cap, landing, the automatic zoom, the flight aid and the sandbox; a
 * version 1 file gets them with the values the game shipped with when W2 closed. Values the old
 * file has are kept as they are.
 *
 * <p>The meaning of {@code camera.zoom} changed in the same wave, from the zoom itself to the
 * player's own factor on top of the automatic zoom. The number is carried over unchanged.
 */
public final class TuningV1ToV2 implements Migration {

  private static final String[] NAMES = {
    "speed.softCap",
    "speed.softCapTime",
    "landing.maxSpeed",
    "landing.maxTilt",
    "landing.maxSlide",
    "camera.baseView",
    "camera.openView",
    "camera.maxView",
    "camera.speedSeconds",
    "camera.gravityThreshold",
    "camera.zoomOutTime",
    "camera.zoomInTime",
    "assist.pathSeconds",
    "sandbox.distance",
    "sandbox.objectRadius",
    "sandbox.objectMass",
    "blast.push",
    "blast.radius",
    "blast.frontSpeed"
  };

  private static final double[] VALUES = {
    450, 3, 60, 20, 20, 160, 300, 2400, 0.3, 25, 0.5, 2.0, 6, 150, 14, 400, 300, 1000, 800
  };

  /** Creates the migration. */
  public TuningV1ToV2() {}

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
