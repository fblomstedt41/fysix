package net.force2dev.fysix2.format.api;

import java.util.List;

/**
 * A level as stored on disk, format version 1.
 *
 * @param formatVersion version of the file format, see {@link FormatVersion}
 * @param name name shown to the player
 * @param width width of the playing field in e; the field spans x from 0 to {@code width}
 * @param height height of the playing field in e; the field spans y from 0 to {@code height}
 * @param walls solid walls
 * @param bodies planets and moons
 * @param freeBodies loose objects
 * @param spawns start points, at least one
 */
public record LevelDef(
    int formatVersion,
    String name,
    double width,
    double height,
    List<WallDef> walls,
    List<BodyDef> bodies,
    List<FreeBodyDef> freeBodies,
    List<SpawnDef> spawns) {

  /** Copies the lists. */
  public LevelDef {
    walls = List.copyOf(walls);
    bodies = List.copyOf(bodies);
    freeBodies = List.copyOf(freeBodies);
    spawns = List.copyOf(spawns);
  }
}
