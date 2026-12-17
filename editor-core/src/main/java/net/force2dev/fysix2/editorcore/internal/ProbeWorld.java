package net.force2dev.fysix2.editorcore.internal;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.force2dev.fysix2.format.api.FormatException;
import net.force2dev.fysix2.format.api.LevelChecks;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.format.api.SpawnDef;
import net.force2dev.fysix2.format.api.TuningSet;
import net.force2dev.fysix2.sim.api.PlayerInput;
import net.force2dev.fysix2.sim.api.Simulation;
import net.force2dev.fysix2.sim.api.Simulations;
import net.force2dev.fysix2.sim.api.TickInput;
import net.force2dev.fysix2.sim.api.WorldView;

/**
 * A simulation of a level's gravity alone, for the editor's physics aids, so that the aids show
 * what the game does rather than a copy of it. It holds the level's bodies, gravity points, zones
 * and pull in a fixed direction, and nothing a ship could run into, take or set off; its one ship
 * is put where no body is, and its engine is not judged, since it never fires. It is stepped
 * forward to the time asked for, and made again when an earlier time is asked for.
 */
public final class ProbeWorld {

  /** How many places across the field, each way, are tried for the ship. */
  private static final int TRIES = 8;

  private final LevelDef level;
  private final TuningSet tuning;
  private Simulation simulation;

  /**
   * Makes the world of a level's gravity.
   *
   * @param level the level, which may be unfinished
   * @param tuning the tuning values the level is played with
   * @param keep the level's fields to keep, besides its size: the sources of gravity it shows
   * @throws IllegalArgumentException when the level's bodies or the other kept fields are
   *     malformed, naming the problem, or no place in the field is free of bodies
   */
  public ProbeWorld(LevelDef level, TuningSet tuning, Map<String, Object> keep) {
    // The ship of this world never fires its engine; its strength must not keep the world from
    // being made where gravity is strong.
    this.tuning = tuning.with("ship.thrustAccel", Double.MAX_VALUE);
    Map<String, Object> fields = new LinkedHashMap<>();
    fields.put("walls", List.of());
    fields.put("freeBodies", List.of());
    fields.put("pads", List.of());
    fields.put("gates", List.of());
    fields.put("turrets", List.of());
    fields.put("pickups", List.of());
    fields.put("containers", List.of());
    fields.put("mines", List.of());
    fields.put("enemies", List.of());
    fields.put("paths", List.of());
    fields.put("waves", List.of());
    fields.put("doors", List.of());
    fields.put("cargo", List.of());
    fields.put("flags", List.of());
    fields.put("balls", List.of());
    fields.put("crystals", List.of());
    fields.put("bases", List.of());
    fields.put("holdZones", List.of());
    fields.put("motherShips", List.of());
    fields.put("bodies", List.of());
    fields.put("gravityPoints", List.of());
    fields.put("wormholes", List.of());
    fields.put("zones", List.of());
    fields.put("uniformGravity", new Point(0, 0));
    fields.put("modes", List.of(LevelDef.MODES.get(0)));
    fields.putAll(keep);
    this.level = placed(RecordFields.copy(level, fields), this.tuning);
  }

  /**
   * The world at a time.
   *
   * @param tick the step, from 0
   * @return the world's view at that step
   */
  public WorldView at(long tick) {
    if (tick < 0) {
      throw new IllegalArgumentException("a game time is not negative: " + tick);
    }
    if (simulation == null || simulation.tick() > tick) {
      simulation = Simulations.create(level, tuning, 1);
    }
    while (simulation.tick() < tick) {
      simulation.step(
          new TickInput(simulation.tick(), List.of(PlayerInput.NONE), List.of()), event -> {});
    }
    return simulation.view();
  }

  private static LevelDef withSpawn(LevelDef level, SpawnDef spawn) {
    return RecordFields.with(level, "spawns", List.of(spawn));
  }

  /** The level with a start point the simulation accepts. */
  private static LevelDef placed(LevelDef level, TuningSet tuning) {
    List<SpawnDef> tries = new ArrayList<>();
    for (SpawnDef spawn : level.spawns()) {
      // Every team's: this world is for a duel of one ship.
      tries.add(new SpawnDef(spawn.x(), spawn.y(), spawn.headingDegrees()));
    }
    for (int i = 0; i < TRIES; i++) {
      for (int j = 0; j < TRIES; j++) {
        tries.add(
            new SpawnDef(level.width() * (i + 0.5) / TRIES, level.height() * (j + 0.5) / TRIES, 0));
      }
    }
    LevelDef first = withSpawn(level, tries.get(0));
    try {
      LevelChecks.structure(first, "level");
    } catch (FormatException e) {
      throw new IllegalArgumentException(
          "the level's gravity cannot be shown until it is fixed: " + e.getMessage(), e);
    }
    for (SpawnDef spawn : tries) {
      LevelDef candidate = withSpawn(level, spawn);
      if (Simulations.check(candidate, tuning, 1).isEmpty()) {
        return candidate;
      }
    }
    throw new IllegalArgumentException(
        "the level's gravity cannot be shown: bodies cover every place tried in the field");
  }
}
