package net.force2dev.fysix2.clientcore.internal;

import net.force2dev.fysix2.clientcore.api.DrawList;
import net.force2dev.fysix2.clientcore.api.Palette;
import net.force2dev.fysix2.format.api.DoorDef;
import net.force2dev.fysix2.sim.api.DoorState;

/**
 * A door drawn so that its state can be read (FX_R07.03.06): where it can come is a faint outline;
 * the part of it that is out is a wall with yellow stripes across it, so that it is told from a
 * wall that never moves by its shape and not only by its colour; and while it moves, a yellow
 * chevron at its end points the way it goes. A door that is open is the faint outline alone.
 */
final class DoorMarks {

  /** How faint the place a door can come is drawn. */
  private static final float TRACK = 0.25f;

  /** How strong the stripes across a door are. */
  private static final float STRIPES = 0.8f;

  /** The fewest pixels between two stripes, at the reference height. */
  private static final double STRIPE_GAP = 8;

  /** How far a moving door's chevron reaches, in pixels at the reference height. */
  private static final double CHEVRON = 9;

  private DoorMarks() {}

  /**
   * Adds a door of the level as it is now in play.
   *
   * @param door the door's state
   * @param camera the pane's camera
   * @param width the pane's width in pixels
   * @param height the pane's height in pixels
   * @param scale the screen's scale against the reference height
   * @param out the scene
   */
  static void add(
      DoorState door, CameraState camera, int width, int height, double scale, DrawList out) {
    double dx = door.toX() - door.x();
    double dy = door.toY() - door.y();
    double length = Math.hypot(dx, dy);
    double ux = dx / length;
    double uy = dy / length;
    double nx = -uy * door.width() / 2;
    double ny = ux * door.width() / 2;
    out.add(slab(door.x(), door.y(), ux, uy, nx, ny, length, camera, width, height, TRACK));
    double reach = length * door.out();
    if (reach <= 0) {
      return;
    }
    out.add(slab(door.x(), door.y(), ux, uy, nx, ny, reach, camera, width, height, 1f));
    // Stripes across the part out, at least the gap apart on screen however near the camera is.
    double gap = Math.max(door.width(), STRIPE_GAP * scale / camera.zoom());
    for (double at = 0; at + door.width() <= reach; at += 2 * gap) {
      out.add(
          new DrawList.Polyline(
              new float[] {
                camera.screenX(door.x() + ux * at + nx, width),
                camera.screenY(door.y() + uy * at + ny, height),
                camera.screenX(door.x() + ux * (at + door.width()) - nx, width),
                camera.screenY(door.y() + uy * (at + door.width()) - ny, height)
              },
              false,
              Palette.YELLOW,
              STRIPES));
    }
    if (door.moving()) {
      // A chevron at its end, pointing the way it goes. The screen's y goes up, as the world's:
      // the tip is ahead of the end along the door, and the arms start across it.
      double way = door.closing() ? 1 : -1;
      double endX = door.x() + ux * reach;
      double endY = door.y() + uy * reach;
      float tipX = camera.screenX(endX, width) + (float) (ux * way * CHEVRON * scale);
      float tipY = camera.screenY(endY, height) + (float) (uy * way * CHEVRON * scale);
      float sideX = (float) (-uy * CHEVRON * scale);
      float sideY = (float) (ux * CHEVRON * scale);
      float baseX = camera.screenX(endX, width);
      float baseY = camera.screenY(endY, height);
      out.add(
          new DrawList.Polyline(
              new float[] {baseX + sideX, baseY + sideY, tipX, tipY, baseX - sideX, baseY - sideY},
              false,
              Palette.YELLOW,
              1f));
    }
  }

  /**
   * Adds a door as the level places it, in the editor: closed, or open, as it starts.
   *
   * @param door the door
   * @param camera the canvas's camera
   * @param width the canvas's width in pixels
   * @param height the canvas's height in pixels
   * @param scale the screen's scale against the reference height
   * @param out the canvas's shapes
   */
  static void addPlaced(
      DoorDef door, CameraState camera, int width, int height, double scale, DrawList out) {
    add(
        new DoorState(
            door.id(),
            door.x(),
            door.y(),
            door.toX(),
            door.toY(),
            door.width(),
            door.open() ? 0 : 1,
            !door.open(),
            false),
        camera,
        width,
        height,
        scale,
        out);
  }

  /** The outline of a door from its frame end out to a length along it. */
  private static DrawList.Polyline slab(
      double x,
      double y,
      double ux,
      double uy,
      double nx,
      double ny,
      double length,
      CameraState camera,
      int width,
      int height,
      float strength) {
    double ex = x + ux * length;
    double ey = y + uy * length;
    return new DrawList.Polyline(
        new float[] {
          camera.screenX(x + nx, width),
          camera.screenY(y + ny, height),
          camera.screenX(ex + nx, width),
          camera.screenY(ey + ny, height),
          camera.screenX(ex - nx, width),
          camera.screenY(ey - ny, height),
          camera.screenX(x - nx, width),
          camera.screenY(y - ny, height)
        },
        true,
        Palette.SOLID,
        strength);
  }
}
