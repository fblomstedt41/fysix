package net.force2dev.fysix2.sim.api;

import java.util.List;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.format.api.WallDef;

/**
 * A wall that wears as it stands after the latest step (FX_R07.07, docs/adr/0116): the pieces of it
 * not yet worn away, and its edges in play, the outline of what is left. A wall that has lost no
 * piece has the edges of its own outline, cut where the squares of its pieces cross it.
 *
 * @param wall the wall's place among {@link WorldView#walls()}
 * @param pieces the pieces that stand, each as a wall of the wall's id and material: together, the
 *     part of the wall that is left
 * @param edges the edges in play, two points each: the first's start, its end, the second's start,
 *     and so on
 */
public record WornWall(int wall, List<WallDef> pieces, List<Point> edges) {

  /** Copies the lists. */
  public WornWall {
    pieces = List.copyOf(pieces);
    edges = List.copyOf(edges);
  }
}
