package net.force2dev.fysix2.clientcore.internal;

import java.util.List;
import net.force2dev.fysix2.clientcore.api.DrawList;
import net.force2dev.fysix2.clientcore.api.Palette;
import net.force2dev.fysix2.format.api.BodyDef;
import net.force2dev.fysix2.format.api.LevelChecks;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.format.api.WallDef;
import net.force2dev.fysix2.sim.api.BodyState;
import net.force2dev.fysix2.sim.api.DoorState;
import net.force2dev.fysix2.sim.api.ShipState;
import net.force2dev.fysix2.sim.api.WorldView;

/**
 * The map view (FX_R16.08): the whole level fitted into a pane, with its walls and doors, its
 * bodies where they are, the orbit each moving body follows, the goals still to reach, and the
 * ships, the pane's own players ringed in their colours.
 */
final class MapView {

  /** The margin round the field, as a share of the pane's smaller side. */
  private static final double MARGIN = 0.05;

  /** The smallest a body or a mark is drawn, in pixels, so that a small one is still seen. */
  private static final float LEAST = 3f;

  /** The ring round a player's own ship, in pixels. */
  private static final float OWN_RING = 9f;

  /** The ring round a goal, in pixels. */
  private static final float GOAL_RING = 7f;

  private MapView() {}

  /**
   * Draws the map.
   *
   * @param level the level
   * @param view the world
   * @param goals the places of the goals still to reach (see {@link MissionMarks#of})
   * @param owners the slots of the pane's players, whose positions are ringed
   * @param looks the colour of each slot, 0 to 3
   * @param width the pane's width in pixels
   * @param height the pane's height in pixels
   * @return what to draw, in the pane's pixels
   */
  static DrawList build(
      LevelDef level,
      WorldView view,
      List<double[]> goals,
      List<Integer> owners,
      List<Integer> looks,
      int width,
      int height) {
    double margin = Math.min(width, height) * MARGIN;
    double scale =
        Math.min((width - 2 * margin) / view.width(), (height - 2 * margin) / view.height());
    double left = (width - view.width() * scale) / 2;
    double bottom = (height - view.height() * scale) / 2;
    DrawList out = new DrawList();
    out.add(
        new DrawList.Polyline(
            new float[] {
              (float) left,
              (float) bottom,
              (float) (left + view.width() * scale),
              (float) bottom,
              (float) (left + view.width() * scale),
              (float) (bottom + view.height() * scale),
              (float) left,
              (float) (bottom + view.height() * scale)
            },
            true,
            Palette.WHITE,
            0.5f));
    // A wall that wears as it stands (FX_R07.07).
    boolean[] worn = WornMarks.wornAt(view);
    WornMarks.addEdges(view, x -> left + x * scale, y -> bottom + y * scale, 0.8f, out);
    for (int w = 0; w < view.walls().size(); w++) {
      WallDef wall = view.walls().get(w);
      if (worn[w] || wall.id().startsWith(LevelChecks.EDGE_WALL_PREFIX)) {
        // The walls round the field lie just outside it; the frame is the field's edge.
        continue;
      }
      List<Point> points = wall.points();
      float[] xy = new float[points.size() * 2];
      for (int i = 0; i < points.size(); i++) {
        xy[i * 2] = (float) (left + points.get(i).x() * scale);
        xy[i * 2 + 1] = (float) (bottom + points.get(i).y() * scale);
      }
      out.add(new DrawList.Polyline(xy, true, Palette.SOLID, 0.8f));
    }
    for (int d = 0; d < view.doorCount(); d++) {
      DoorState door = view.door(d);
      double reach = door.out();
      out.add(
          new DrawList.Polyline(
              new float[] {
                (float) (left + door.x() * scale),
                (float) (bottom + door.y() * scale),
                (float) (left + (door.x() + (door.toX() - door.x()) * reach) * scale),
                (float) (bottom + (door.y() + (door.toY() - door.y()) * reach) * scale)
              },
              false,
              Palette.SOLID,
              0.8f));
    }
    for (int b = 0; b < view.bodyCount(); b++) {
      BodyState body = view.body(b);
      BodyDef def = level.bodies().get(b);
      if (def.orbit() != null) {
        // The orbit it follows: round the body it circles, where that body is now, or a fixed
        // point.
        double cx = def.orbit().centerX();
        double cy = def.orbit().centerY();
        String around = def.orbit().around();
        if (around != null && !around.isEmpty()) {
          for (int a = 0; a < view.bodyCount(); a++) {
            if (view.body(a).id().equals(around)) {
              cx = view.body(a).x();
              cy = view.body(a).y();
            }
          }
        }
        out.add(
            new DrawList.Disc(
                (float) (left + cx * scale),
                (float) (bottom + cy * scale),
                (float) (def.orbit().radius() * scale),
                false,
                Palette.WHITE,
                0.6f * Palette.GREY));
      }
      out.add(
          new DrawList.Disc(
              (float) (left + body.x() * scale),
              (float) (bottom + body.y() * scale),
              (float) Math.max(LEAST, body.radius() * scale),
              true,
              Palette.SOLID,
              0.9f));
    }
    for (double[] goal : goals) {
      out.add(
          new DrawList.Disc(
              (float) (left + goal[0] * scale),
              (float) (bottom + goal[1] * scale),
              GOAL_RING,
              false,
              Palette.YELLOW,
              0.9f));
    }
    for (int slot = 0; slot < view.shipCount(); slot++) {
      if (view.status(slot).destroyed()) {
        continue;
      }
      ShipState ship = view.ship(slot);
      float x = (float) (left + ship.x() * scale);
      float y = (float) (bottom + ship.y() * scale);
      boolean own = owners.contains(slot);
      Palette colour = slot < looks.size() ? PlayerLook.COLOURS.get(looks.get(slot)) : Palette.RED;
      out.add(new DrawList.Dot(x, y, own ? LEAST * 2 : LEAST, colour, own ? 1f : 0.7f));
      if (own) {
        // The player's own position, ringed so that it is found at once.
        out.add(new DrawList.Disc(x, y, OWN_RING, false, colour, 1f));
      }
    }
    return out;
  }
}
