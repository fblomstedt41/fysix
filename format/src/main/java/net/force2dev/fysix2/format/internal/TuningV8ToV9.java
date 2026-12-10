package net.force2dev.fysix2.format.internal;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

/**
 * Tuning format 8 to 9. Version 9 holds the values of W9's glow and light (docs/adr/0100): how much
 * the lines glow in their tight and their wide step and how bright a part of the picture must be to
 * glow; and how strongly engines, explosions and suns light up what is near them, how far their
 * light reaches, and how much of it shows as a haze on the empty ground; and how much of a flash is
 * kept with fewer flashes (FX_R16.10); and below what share of the largest view the panes of a
 * split screen join (FX_R08.17), and how often a racing ship's place is kept for the ghost of the
 * best lap and how strongly the ghost is drawn (FX_R09.06) (docs/adr/0106). A version 8 file gets
 * them with the values the game ships with.
 */
public final class TuningV8ToV9 implements Migration {

  private static final String[] NAMES = {
    "glow.tight",
    "glow.wide",
    "glow.threshold",
    "light.engine",
    "light.engineReach",
    "light.explosion",
    "light.explosionReach",
    "light.star",
    "light.starReach",
    "light.haze",
    "flash.calm",
    "camera.joinShare",
    "ghost.sampleSeconds",
    "ghost.strength"
  };

  private static final double[] VALUES = {
    0.9, 0.8, 0.08, 0.9, 70, 1.0, 2.5, 0.7, 5, 0.1, 0.3, 0.8, 0.1, 0.3
  };

  /** Creates the migration. */
  public TuningV8ToV9() {}

  @Override
  public int from() {
    return 8;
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
