package net.force2dev.fysix2.format.internal;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

/**
 * Tuning format 5 to 6. Version 6 holds the values that wave W6 adds: a mine's size, mass and hull,
 * how far an explosive's blast reaches and what sets it off, a turret's size, mass and aim, and how
 * near a ship takes a pickup and how long its change of mass or size lasts, and how long the
 * display tells that a wave has come in. A version 5 file gets them with the values the game ships
 * with. Version 6 grows while wave W6 is built and is fixed at its gate.
 */
public final class TuningV5ToV6 implements Migration {

  private static final String[] NAMES = {
    "mine.radius",
    "mine.mass",
    "mine.hull",
    "explosive.reachPerImpulse",
    "explosive.waveTrigger",
    "turret.radius",
    "turret.mass",
    "turret.aimTolerance",
    "pickup.radius",
    "pickup.changeTime",
    "waves.bannerSeconds"
  };

  private static final double[] VALUES = {5, 2, 1, 0.5, 300, 8, 20, 2, 10, 10, 3};

  /** Creates the migration. */
  public TuningV5ToV6() {}

  @Override
  public int from() {
    return 5;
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
