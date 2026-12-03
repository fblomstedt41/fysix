package net.force2dev.fysix2.sim.internal;

import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.format.api.LevelChecks;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.format.api.WallDef;

/**
 * The edge of a level's field (FX_R07.05). An edge that is a wall is four walls just outside the
 * field, which nothing passes; they are walls like any other, seen and hit as such.
 */
final class Edges {

  /**
   * The walls round the field are named with this prefix, which a level's own walls may not use.
   */
  static final String PREFIX = LevelChecks.EDGE_WALL_PREFIX;

  /** How thick the walls round the field are, in e. */
  private static final double THICKNESS = 200;

  private Edges() {}

  /**
   * Every wall a ship meets in play: the level's own, its pads' slabs, the walls round the field,
   * and its doors as they stand closed (FX_R07.03.06). The world and the check both take their
   * walls from here, so that a place is judged against the walls it will meet (architecture review
   * W6, round 3, N8): the check judges every door closed, whether it starts open or not, and the
   * world moves the doors, which come last, one wall each in the level's order.
   *
   * @param level the level
   * @return the walls, the doors' slabs last
   */
  static List<WallDef> inPlay(LevelDef level) {
    List<WallDef> all = new ArrayList<>(walls(level, new Pads(level.pads()).walls()));
    all.addAll(Doors.slabs(level.doors()));
    return List.copyOf(all);
  }

  /**
   * The level's walls, then its pads' slabs (FX_R07.03.08), then the walls round the field when its
   * edge is a wall.
   */
  private static List<WallDef> walls(LevelDef level, List<WallDef> pads) {
    List<WallDef> all = new ArrayList<>(level.walls());
    all.addAll(pads);
    if (!LevelDef.EDGE_WALL.equals(level.edge())) {
      return all;
    }
    double w = level.width();
    double h = level.height();
    double t = THICKNESS;
    all.add(box(PREFIX + "nere", -t, -t, w + t, 0));
    all.add(box(PREFIX + "uppe", -t, h, w + t, h + t));
    all.add(box(PREFIX + "vänster", -t, 0, 0, h));
    all.add(box(PREFIX + "höger", w, 0, w + t, h));
    return all;
  }

  /**
   * The change of speed in a step that a soft edge gives at a place along one axis: none inside the
   * field, and beyond it a pull back that grows with the distance (FX_R07.05).
   */
  static double back(double at, double size, double push, double dt) {
    double beyond = at < 0 ? at : (at > size ? at - size : 0);
    return -beyond * push * dt;
  }

  /** Where a place along one axis comes in when the edge wraps (FX_R07.05). */
  static double around(double at, double size) {
    double inside = at - StrictMath.floor(at / size) * size;
    return inside >= size ? 0 : inside;
  }

  private static WallDef box(String id, double x0, double y0, double x1, double y1) {
    return new WallDef(
        id, List.of(new Point(x0, y0), new Point(x1, y0), new Point(x1, y1), new Point(x0, y1)));
  }
}
