package net.force2dev.fysix2.format.internal;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

/**
 * Tuning format 8 to 9. Version 9 holds the values of W9's glow and light (docs/adr/0100): how much
 * the lines glow in their tight and their wide step and how bright a part of the picture must be to
 * glow; and how strongly engines, explosions and suns light up what is near them, how far their
 * light reaches, and how much of it shows as a haze on the empty ground; and how much of a flash is
 * kept with fewer flashes (FX_R16.10); and since part C2 (docs/adr/0105) how the particles bounce
 * off walls and swirl aside for passing bodies (FX_R05.07), the star dust (FX_R14.08), the bending
 * grid (FX_R14.10), the bent starlight (FX_R14.11), the speed lines (FX_R14.15) and the slowdown at
 * huge explosions (FX_R14.18). A version 8 file gets them with the values the game ships with.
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
    "particle.bounce",
    "particle.wakeReach",
    "particle.wakePush",
    "dust.most",
    "dust.gravity",
    "dust.swirl",
    "dust.drag",
    "dust.jetReach",
    "dust.jetPush",
    "dust.wavePush",
    "grid.spacing",
    "grid.bend",
    "grid.ripple",
    "lens.strength",
    "speedLines.seconds",
    "speedLines.fullOver",
    "slowdown.size",
    "slowdown.pace",
    "slowdown.seconds",
    "grid.strength",
    "dust.strength",
    "dust.size",
    "dust.streak",
    "dust.longestStreak",
    "speedLines.count",
    "speedLines.strength",
    "speedLines.length"
  };

  private static final double[] VALUES = {
    0.9, 0.8, 0.08, 0.9, 70, 1.0, 2.5, 0.7, 5, 0.1, 0.3, 0.4, 4, 8, 4000, 0.6, 0.5, 0.4, 220, 1200,
    150, 64, 1.5, 40, 0.5, 0.8, 400, 3.5, 0.35, 0.6, 0.12, 0.45, 1.5, 0.25, 14, 8, 0.55, 46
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
