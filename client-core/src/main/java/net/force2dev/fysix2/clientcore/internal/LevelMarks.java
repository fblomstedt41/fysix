package net.force2dev.fysix2.clientcore.internal;

import java.util.List;
import net.force2dev.fysix2.clientcore.api.DrawList;
import net.force2dev.fysix2.clientcore.api.Palette;
import net.force2dev.fysix2.format.api.GravityPointDef;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.PadDef;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.format.api.ZoneDef;
import net.force2dev.fysix2.sim.api.WorldView;

/**
 * The level's objects that are neither walls nor bodies, drawn so that a player can tell what they
 * do (FX_R07.03.03, FX_R07.03.08, FX_R07.03.09):
 *
 * <ul>
 *   <li>a pad's top in its team's colour, or white when it is open to all (FX_R07.08), with a mark
 *       above it per service: yellow for fuel, green for repair, white for equipment, and a flag
 *       for a checkpoint;
 *   <li>a zone's outline in the colour of what it does: red when it hurts, white when it forbids
 *       fire, grey when it drags or flows, sand when it pulls; with an arrow for its current and
 *       its pull;
 *   <li>a gravity point's core, and faintly the edge of its reach, sand when it pulls and red when
 *       it pushes.
 * </ul>
 */
final class LevelMarks {

  /** How faint a zone's outline is: it marks an area, and must not hide the battle. */
  private static final float ZONE = 0.35f;

  /** How faint a gravity point's reach is. */
  private static final float REACH = 0.15f;

  /** The length of a zone's arrows, in pixels at the reference height. */
  private static final double ARROW = 36;

  /** The size of a pad's service marks, and the gap between them, in pixels. */
  private static final double MARK = 5;

  private LevelMarks() {}

  /**
   * Adds the marks to a pane's scene.
   *
   * @param level the level
   * @param view the world, for the teams of the slots; null in the editor, where a pad is drawn in
   *     the colour of no team
   * @param camera the pane's camera
   * @param width the pane's width in pixels
   * @param height the pane's height in pixels
   * @param players the player who flies each slot
   * @param out the scene
   */
  static void add(
      LevelDef level,
      WorldView view,
      CameraState camera,
      int width,
      int height,
      List<Integer> players,
      DrawList out) {
    double scale = Camera.screenScale(height);
    for (ZoneDef zone : level.zones()) {
      addZone(zone, camera, width, height, scale, out);
    }
    for (GravityPointDef point : level.gravityPoints()) {
      Palette colour = point.strength() < 0 ? Palette.EMBER : Palette.BODY;
      float x = camera.screenX(point.x(), width);
      float y = camera.screenY(point.y(), height);
      out.add(
          new DrawList.Disc(
              x,
              y,
              (float) Math.max(2 * scale, point.coreRadius() * camera.zoom()),
              false,
              colour,
              0.8f));
      out.add(
          new DrawList.Disc(x, y, (float) (point.range() * camera.zoom()), false, colour, REACH));
    }
    for (PadDef pad : level.pads()) {
      addPad(pad, view, camera, width, height, players, scale, out);
    }
  }

  private static void addZone(
      ZoneDef zone, CameraState camera, int width, int height, double scale, DrawList out) {
    Palette colour =
        zone.damage() > 0
            ? Palette.EMBER
            : zone.noFire()
                ? Palette.LIGHT
                : zone.drag() > 0 || moves(zone.current()) ? Palette.SMOKE : Palette.BODY;
    float[] xy = new float[zone.points().size() * 2];
    double cx = 0;
    double cy = 0;
    for (int i = 0; i < zone.points().size(); i++) {
      Point p = zone.points().get(i);
      xy[i * 2] = camera.screenX(p.x(), width);
      xy[i * 2 + 1] = camera.screenY(p.y(), height);
      cx += xy[i * 2] / zone.points().size();
      cy += xy[i * 2 + 1] / zone.points().size();
    }
    out.add(new DrawList.Polyline(xy, true, colour, ZONE));
    arrow(zone.current(), (float) cx, (float) cy, scale, Palette.SMOKE, out);
    arrow(zone.gravity(), (float) cx, (float) cy, scale, Palette.BODY, out);
    if (zone.noFire()) {
      // A cross: no firing here.
      float r = (float) (MARK * 2 * scale);
      out.add(
          new DrawList.Polyline(
              new float[] {(float) cx - r, (float) cy - r, (float) cx + r, (float) cy + r},
              false,
              Palette.LIGHT,
              ZONE));
      out.add(
          new DrawList.Polyline(
              new float[] {(float) cx - r, (float) cy + r, (float) cx + r, (float) cy - r},
              false,
              Palette.LIGHT,
              ZONE));
    }
  }

  private static boolean moves(Point vector) {
    return vector.x() != 0 || vector.y() != 0;
  }

  /** An arrow from a zone's middle along a vector, of fixed length; screen y grows upward. */
  private static void arrow(
      Point vector, float x, float y, double scale, Palette colour, DrawList out) {
    if (!moves(vector)) {
      return;
    }
    double size = Math.hypot(vector.x(), vector.y());
    double length = ARROW * scale;
    SceneBuilder.addHeadedLine(
        x,
        y,
        x + (float) (vector.x() / size * length),
        y + (float) (vector.y() / size * length),
        scale,
        colour,
        ZONE * 2,
        out);
  }

  private static void addPad(
      PadDef pad,
      WorldView view,
      CameraState camera,
      int width,
      int height,
      List<Integer> players,
      double scale,
      DrawList out) {
    Palette owner = Palette.LIGHT;
    for (int slot = 0; view != null && slot < view.shipCount(); slot++) {
      if (pad.team() >= 0 && view.status(slot).team() == pad.team()) {
        owner = GameScene.colour(players, slot);
      }
    }
    float left = camera.screenX(pad.x() - pad.width() / 2, width);
    float right = camera.screenX(pad.x() + pad.width() / 2, width);
    float top = camera.screenY(pad.y(), height);
    out.add(new DrawList.Polyline(new float[] {left, top, right, top}, false, owner, 1f));
    float mark = (float) (MARK * scale);
    float x = (left + right) / 2 - (pad.services().size() - 1) * mark;
    float y = top + mark * 2;
    for (String service : pad.services()) {
      switch (service) {
        case PadDef.FUEL -> out.add(new DrawList.Dot(x, y, mark, Palette.FLAME, 1f));
        case PadDef.REPAIR -> out.add(new DrawList.Dot(x, y, mark, Palette.SHIP, 1f));
        case PadDef.EQUIPMENT -> out.add(new DrawList.Dot(x, y, mark, Palette.LIGHT, 1f));
        default ->
            // A flag on a pole: the checkpoint.
            out.add(
                new DrawList.Polyline(
                    new float[] {x, top, x, y + mark, x + mark, y + mark / 2, x, y},
                    false,
                    owner,
                    1f));
      }
      x += mark * 2;
    }
  }
}
