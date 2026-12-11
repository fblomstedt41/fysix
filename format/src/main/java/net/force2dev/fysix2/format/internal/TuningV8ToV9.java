package net.force2dev.fysix2.format.internal;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

/**
 * Tuning format 8 to 9. Version 9 holds the values of W9's glow and light (docs/adr/0100): how much
 * the lines glow in their tight and their wide step, how wide each step's blur spreads, and how
 * bright a part of the picture must be to glow; how strongly engines, explosions and suns light up
 * what is near them, how far their light reaches, and how much of it shows as a haze on the empty
 * ground; where an engine's light sits and how long an explosion's light stays yellow; and how much
 * of a flash is kept, and how strongly a protected ship is drawn, with fewer flashes (FX_R16.10).
 * And, since W9's part C1 (docs/adr/0104), the share of a wave's push that reaches behind a wall or
 * a body (FX_R14.06), and a loose object's inertia and the friction of an impact with one, which
 * turn it (FX_R04.25); and, after that part's reviews, how near a wave's centre a wall may be
 * crossed without shading and the fastest an object turns. And, since part E (docs/adr/0106), below
 * what share of the largest view the panes of a split screen join (FX_R08.17), and how often a
 * racing ship's place is kept for the ghost of the best lap and how strongly the ghost is drawn
 * (FX_R09.06). And, since part C2 (docs/adr/0105), how the particles bounce off walls and swirl
 * aside for passing bodies (FX_R05.07), the star dust (FX_R14.08), the bending grid (FX_R14.10),
 * the bent starlight (FX_R14.11), the speed lines (FX_R14.15) and the slowdown at huge explosions
 * (FX_R14.18), with how strongly the grid, the dust and the speed lines are drawn. And, since part
 * B (docs/adr/0103), how much of the ground the backdrop under text over the world lays
 * (FX_R16.20). A version 8 file gets them with the values the game ships with.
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
    // Since the reviews of part A (docs/adr/0100, addendum 2026-12-10).
    "glow.tightSpread",
    "glow.wideSpread",
    "light.nozzle",
    "light.explosionYellow",
    "flash.calmProtected",
    // Part C1 and its reviews (docs/adr/0104).
    "wave.shadowShare",
    "spin.inertia",
    "object.friction",
    "wave.shadowGrace",
    "spin.most",
    // Part E (docs/adr/0106).
    "camera.joinShare",
    "ghost.sampleSeconds",
    "ghost.strength",
    // Part C2 (docs/adr/0105).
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
    "speedLines.length",
    // Part B, since its review (docs/adr/0103, addendum 2026-12-10).
    "backdrop.strength",
    // The customer's answer 12 of 2026-12-11 (docs/adr/0090, addendum 2026-12-11; 0107).
    "dry.noticeSeconds"
  };

  private static final double[] VALUES = {
    0.9, 0.8, 0.08, 0.9, 70, 1.0, 2.5, 0.7, 5, 0.1, 0.3, 1.0, 1.6, 1.2, 0.4, 0.55, 0.4, 0.5, 0.2, 1,
    25, 0.8, 0.1, 0.3, 0.4, 4, 8, 4000, 0.6, 0.5, 0.4, 220, 1200, 150, 64, 1.5, 40, 0.5, 0.8, 400,
    3.5, 0.35, 0.6, 0.12, 0.45, 1.5, 0.25, 14, 8, 0.55, 46, 0.9, 4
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
