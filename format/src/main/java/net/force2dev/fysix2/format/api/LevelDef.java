package net.force2dev.fysix2.format.api;

import java.util.List;

/**
 * A level as stored on disk, format version 3.
 *
 * @param formatVersion version of the file format, see {@link FormatVersion}
 * @param name name shown to the player
 * @param width width of the playing field in e; the field spans x from 0 to {@code width}
 * @param height height of the playing field in e; the field spans y from 0 to {@code height}
 * @param walls solid walls
 * @param bodies planets and moons
 * @param freeBodies loose objects
 * @param spawns start points, at least one
 * @param uniformGravity a pull in a fixed direction over the whole field, in e/s², for cave levels
 *     (FX_R04.10); zero for none. It is added to the pull of the bodies
 * @param deadlyWalls true when any contact with a wall destroys a ship (FX_R02.09)
 */
public record LevelDef(
    int formatVersion,
    String name,
    double width,
    double height,
    List<WallDef> walls,
    List<BodyDef> bodies,
    List<FreeBodyDef> freeBodies,
    List<SpawnDef> spawns,
    Point uniformGravity,
    boolean deadlyWalls) {

  /** Copies the lists. */
  public LevelDef {
    walls = List.copyOf(walls);
    bodies = List.copyOf(bodies);
    freeBodies = List.copyOf(freeBodies);
    spawns = List.copyOf(spawns);
    if (uniformGravity == null) {
      throw new IllegalArgumentException("uniformGravity must be given; use (0, 0) for none");
    }
  }
}
