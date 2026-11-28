package net.force2dev.fysix2.format.api;

import java.util.List;

/**
 * A solid wall: a closed polygon. The last point connects back to the first.
 *
 * @param id name of the wall, unique within the level
 * @param points the corners in order, at least three
 */
public record WallDef(String id, List<Point> points) {

  /** Copies the corner list. */
  public WallDef {
    points = List.copyOf(points);
  }
}
