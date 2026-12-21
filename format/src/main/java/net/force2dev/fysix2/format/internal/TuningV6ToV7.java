package net.force2dev.fysix2.format.internal;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

/**
 * Tuning format 6 to 7. Version 7 holds the values of wave W7: the tether's length, stiffness,
 * damping and breaking limit, and a cargo's hull (docs/adr/0068); how fast a mission's message
 * board types, and when a pass is near and a shot curved and what each stunt is worth
 * (docs/adr/0070). A version 6 file gets them with the values the game ships with.
 */
public final class TuningV6ToV7 implements Migration {

  private static final String[] NAMES = {
    "tether.length",
    "tether.stiffness",
    "tether.damping",
    "tether.breakForce",
    "cargo.hull",
    "board.charsPerSecond",
    "feat.nearPass",
    "feat.curveDegrees",
    "feat.slingPoints",
    "feat.nearPassPoints",
    "feat.lapPoints",
    "feat.curvedShotPoints",
    "feat.movingLandingPoints",
    "feat.shownSeconds"
  };

  private static final double[] VALUES = {
    80, 800, 0.3, 8000, 100, 40, 0.25, 30, 100, 50, 200, 150, 100, 2.5
  };

  /** Creates the migration. */
  public TuningV6ToV7() {}

  @Override
  public int from() {
    return 6;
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
