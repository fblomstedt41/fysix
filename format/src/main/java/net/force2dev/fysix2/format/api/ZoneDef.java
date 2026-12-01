package net.force2dev.fysix2.format.api;

import java.util.List;

/**
 * An area with rules of its own (FX_R07.03.09). What lies inside the polygon feels the zone.
 *
 * @param id name of the zone, unique within the level
 * @param points the corners in order, at least three; the last connects back to the first
 * @param gravity a pull in a fixed direction inside the zone, in e/s², added to the rest
 * @param drag the share of its speed an object inside loses per second, added to the level's
 * @param current a flow inside the zone, in e/s: objects are drawn toward moving with it
 * @param damage hull and shield a ship inside loses per second
 * @param noFire true when no weapon may be fired inside
 */
public record ZoneDef(
    String id,
    List<Point> points,
    Point gravity,
    double drag,
    Point current,
    double damage,
    boolean noFire) {

  /** Copies the list. */
  public ZoneDef {
    points = List.copyOf(points);
  }
}
