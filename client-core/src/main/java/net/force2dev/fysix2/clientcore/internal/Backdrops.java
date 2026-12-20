package net.force2dev.fysix2.clientcore.internal;

import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.clientcore.api.DrawList;
import net.force2dev.fysix2.clientcore.api.InterfaceDrawing;
import net.force2dev.fysix2.clientcore.api.Palette;
import net.force2dev.fysix2.clientcore.api.TextMetrics;
import net.force2dev.fysix2.sim.api.ShipState;
import net.force2dev.fysix2.sim.api.ShotState;
import net.force2dev.fysix2.sim.api.WorldView;

/**
 * The backdrops under text drawn over the world (FX_R16.20, docs/adr/0103): a panel of the ground's
 * colour under a menu shown over a match, so that the text reads whatever the world draws under it;
 * and what in play a display's ground must not hide, over which it fades as the radar does, so that
 * the interface never hides what is in play (the W9 image review's D1). Each display's panel is its
 * own ground (docs/adr/0126).
 */
final class Backdrops {

  /** The room kept round the text, in pixels at the standard size. */
  private static final float PAD = 8f;

  private Backdrops() {}

  /** The panel round a box, padded, as left, bottom, right and top. */
  private static DrawList.Panel panel(
      float left, float bottom, float right, float top, float pad, float strength) {
    return new DrawList.Panel(
        left - pad,
        bottom - pad,
        right - left + 2 * pad,
        top - bottom + 2 * pad,
        Palette.BACKGROUND,
        strength);
  }

  /**
   * The backdrop under a menu shown over a match: one panel round all that the menu draws, its
   * panels and its texts (docs/adr/0125).
   *
   * @param drawing the menu as it is drawn
   * @param scale the size its text is drawn at
   * @param strength how much of the ground the panel lays over the world: the tuning's {@code
   *     backdrop.strength}
   * @return the panel
   */
  static DrawList.Panel menu(InterfaceDrawing drawing, float scale, float strength) {
    float left = Float.MAX_VALUE;
    float bottom = Float.MAX_VALUE;
    float right = -Float.MAX_VALUE;
    float top = -Float.MAX_VALUE;
    for (InterfaceDrawing.Text text : drawing.texts()) {
      left = Math.min(left, text.left());
      right = Math.max(right, text.right());
      bottom = Math.min(bottom, text.bottom());
      top = Math.max(top, text.top() + TextMetrics.rise(text.face()) * text.scale());
    }
    for (DrawList list : drawing.shapes()) {
      for (DrawList.Shape shape : list.shapes()) {
        if (shape instanceof DrawList.Panel panel) {
          left = Math.min(left, panel.x());
          right = Math.max(right, panel.x() + panel.width());
          bottom = Math.min(bottom, panel.y());
          top = Math.max(top, panel.y() + panel.height());
        }
      }
    }
    if (left > right) {
      return panel(0, 0, 0, 0, 0, 0f);
    }
    return panel(left, bottom, right, top, PAD * scale, strength);
  }

  /**
   * What in play a display's backdrop must not hide: each ship not destroyed and each shot, as a
   * circle on the pane.
   *
   * @param view the world
   * @param camera the camera the pane's picture is drawn through
   * @param width width of the pane in pixels
   * @param height height of the pane in pixels
   * @return each as its centre's x and y and its radius, in pixels from the pane's bottom left
   */
  static List<float[]> inPlay(WorldView view, CameraState camera, int width, int height) {
    List<float[]> shown = new ArrayList<>();
    for (int slot = 0; slot < view.shipCount(); slot++) {
      if (view.status(slot).destroyed()) {
        continue;
      }
      ShipState ship = view.ship(slot);
      shown.add(circle(ship.x(), ship.y(), ship.radius(), camera, width, height));
    }
    for (int i = 0; i < view.shotCount(); i++) {
      ShotState shot = view.shot(i);
      shown.add(circle(shot.x(), shot.y(), shot.radius(), camera, width, height));
    }
    return shown;
  }

  private static float[] circle(
      double x, double y, double radius, CameraState camera, int width, int height) {
    return new float[] {
      camera.screenX(x, width), camera.screenY(y, height), (float) (radius * camera.zoom())
    };
  }

  /** The same panel, faded as the radar fades while a ship is under it. */
  static DrawList.Panel faded(DrawList.Panel panel) {
    return new DrawList.Panel(
        panel.x(),
        panel.y(),
        panel.width(),
        panel.height(),
        panel.colour(),
        panel.strength() * Radar.FADED);
  }

  /** Tells whether any of the circles reaches into a panel. */
  static boolean overAny(DrawList.Panel panel, List<float[]> circles) {
    for (float[] circle : circles) {
      float nearX = Math.clamp(circle[0], panel.x(), panel.x() + panel.width());
      float nearY = Math.clamp(circle[1], panel.y(), panel.y() + panel.height());
      float dx = circle[0] - nearX;
      float dy = circle[1] - nearY;
      if (dx * dx + dy * dy <= circle[2] * circle[2]) {
        return true;
      }
    }
    return false;
  }
}
