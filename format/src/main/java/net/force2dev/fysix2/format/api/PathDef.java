package net.force2dev.fysix2.format.api;

import java.util.List;

/**
 * A path that computer ships can follow (FX_R11.23, FX_R12.07): points in the field, flown in
 * order.
 *
 * @param id name of the path, unique within the level
 * @param points the points in order, at least two
 * @param loop true when a ship flies on from the last point to the first and round again; false
 *     when it turns at each end and flies back
 */
public record PathDef(String id, List<Point> points, boolean loop) {

  /** Copies the list. */
  public PathDef {
    points = List.copyOf(points);
  }
}
