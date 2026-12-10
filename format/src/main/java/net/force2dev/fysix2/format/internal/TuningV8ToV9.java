package net.force2dev.fysix2.format.internal;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

/**
 * Tuning format 8 to 9. Version 9 holds the values of W9's glow and light (docs/adr/0100): how much
 * the lines glow in their tight and their wide step and how bright a part of the picture must be to
 * glow; and how strongly engines, explosions and suns light up what is near them, how far their
 * light reaches, and how much of it shows as a haze on the empty ground; and how much of a flash is
 * kept with fewer flashes (FX_R16.10). And, since W9's part C1 (docs/adr/0104), the share of a
 * wave's push that reaches behind a wall or a body (FX_R14.06), and a loose object's inertia and
 * the friction of an impact with one, which turn it (FX_R04.25); and, after the part's reviews, how
 * near a wave's centre a wall may be crossed without shading and the fastest an object turns. A
 * version 8 file gets them with the values the game ships with.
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
    "wave.shadowShare",
    "spin.inertia",
    "object.friction",
    "wave.shadowGrace",
    "spin.most"
  };

  private static final double[] VALUES = {
    0.9, 0.8, 0.08, 0.9, 70, 1.0, 2.5, 0.7, 5, 0.1, 0.3, 0.4, 0.5, 0.2, 1, 25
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
