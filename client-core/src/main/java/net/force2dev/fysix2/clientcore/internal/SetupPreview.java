package net.force2dev.fysix2.clientcore.internal;

import java.util.List;
import net.force2dev.fysix2.clientcore.api.DrawList;
import net.force2dev.fysix2.clientcore.api.Palette;
import net.force2dev.fysix2.format.api.BodyDef;
import net.force2dev.fysix2.format.api.LevelChecks;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.format.api.ShipDef;
import net.force2dev.fysix2.format.api.SpawnDef;
import net.force2dev.fysix2.format.api.WallDef;

/**
 * The picture beside the setup's panels (docs/adr/0129): the level chosen, as the map draws it, or
 * the class of the ship of the player whose ship row is chosen, by its outline. The shapes are in
 * the picture's own units, y up; the menu's look fits them into its panel.
 */
final class SetupPreview {

  /** The least radius of a body in the picture, in its units as a share of the level's side. */
  private static final double LEAST_BODY = 0.012;

  /** How large a start point's dot is, in pixels. */
  private static final float SPAWN_DOT = 3f;

  private SetupPreview() {}

  /**
   * A picture for the setup.
   *
   * @param caption its name over it
   * @param width its width in its units
   * @param height its height in its units
   * @param shapes what it draws, in its units, y up; a dot's size is in pixels
   */
  record Preview(String caption, double width, double height, DrawList shapes) {}

  /**
   * The level as the map draws it before the match: its field, its walls, its bodies where they
   * start and the rings they orbit on, and its start points.
   *
   * @param level the level
   * @param name the level's name in the language in force (FX_R16.09)
   * @return the picture, named by the level
   */
  static Preview level(LevelDef level, String name) {
    DrawList out = new DrawList();
    float w = (float) level.width();
    float h = (float) level.height();
    out.add(new DrawList.Polyline(new float[] {0, 0, w, 0, w, h, 0, h}, true, Palette.WHITE, 0.5f));
    for (WallDef wall : level.walls()) {
      if (wall.id().startsWith(LevelChecks.EDGE_WALL_PREFIX)) {
        // The walls round the field lie just outside it; the frame is the field's edge.
        continue;
      }
      List<Point> points = wall.points();
      float[] xy = new float[points.size() * 2];
      for (int i = 0; i < points.size(); i++) {
        xy[i * 2] = (float) points.get(i).x();
        xy[i * 2 + 1] = (float) points.get(i).y();
      }
      out.add(new DrawList.Polyline(xy, true, Palette.SOLID, 0.8f));
    }
    double least = Math.min(w, h) * LEAST_BODY;
    for (BodyDef body : level.bodies()) {
      double x = body.x();
      double y = body.y();
      if (body.orbit() != null) {
        double cx = body.orbit().centerX();
        double cy = body.orbit().centerY();
        for (BodyDef other : level.bodies()) {
          if (other.id().equals(body.orbit().around())) {
            cx = other.x();
            cy = other.y();
          }
        }
        double phase = Math.toRadians(body.orbit().phaseDegrees());
        x = cx + body.orbit().radius() * Math.cos(phase);
        y = cy + body.orbit().radius() * Math.sin(phase);
        out.add(
            new DrawList.Disc(
                (float) cx,
                (float) cy,
                (float) body.orbit().radius(),
                false,
                Palette.WHITE,
                0.6f * Palette.GREY));
      }
      out.add(
          new DrawList.Disc(
              (float) x,
              (float) y,
              (float) Math.max(least, body.radius()),
              true,
              Palette.SOLID,
              0.9f));
    }
    for (SpawnDef spawn : level.spawns()) {
      out.add(
          new DrawList.Dot((float) spawn.x(), (float) spawn.y(), SPAWN_DOT, Palette.WHITE, 0.8f));
    }
    return new Preview(name, w, h, out);
  }

  /**
   * A class of ship by its outline, its nose up, in the player's colour.
   *
   * @param ship the class
   * @param colour the player's colour
   * @param caption the class's name
   * @return the picture
   */
  static Preview ship(ShipDef ship, Palette colour, String caption) {
    List<Point> shape = ship.shape();
    double left = Double.MAX_VALUE;
    double bottom = Double.MAX_VALUE;
    double right = -Double.MAX_VALUE;
    double top = -Double.MAX_VALUE;
    // Turned a quarter: the nose, along x, points up.
    for (Point p : shape) {
      left = Math.min(left, -p.y());
      right = Math.max(right, -p.y());
      bottom = Math.min(bottom, p.x());
      top = Math.max(top, p.x());
    }
    float[] xy = new float[shape.size() * 2];
    for (int i = 0; i < shape.size(); i++) {
      xy[i * 2] = (float) (-shape.get(i).y() - left);
      xy[i * 2 + 1] = (float) (shape.get(i).x() - bottom);
    }
    DrawList out = new DrawList();
    out.add(new DrawList.Polyline(xy, true, colour, 1f));
    return new Preview(caption, right - left, top - bottom, out);
  }
}
