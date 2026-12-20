package net.force2dev.fysix2.clientcore.internal;

import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.clientcore.api.DrawList;
import net.force2dev.fysix2.clientcore.api.HudBlock;
import net.force2dev.fysix2.clientcore.api.InterfaceDrawing;
import net.force2dev.fysix2.clientcore.api.Palette;
import net.force2dev.fysix2.clientcore.api.ScreenLayout;
import net.force2dev.fysix2.clientcore.api.TextMetrics;
import net.force2dev.fysix2.sim.api.ShipState;
import net.force2dev.fysix2.sim.api.ShotState;
import net.force2dev.fysix2.sim.api.WorldView;

/**
 * The backdrops under text drawn over the world (FX_R16.20, docs/adr/0103): a panel of the ground's
 * colour under a menu shown over a match, and under each player's display, laid where the painters
 * place the text ({@link ScreenLayout}, {@link TextMetrics}), so that the text reads whatever the
 * world draws under it. A display's backdrop fades while a ship or a shot is under it, as the radar
 * does, so that the interface never hides what is in play (the W9 image review's D1).
 */
final class Backdrops {

  /** The room kept round the text, in pixels at the standard size. */
  private static final float PAD = 8f;

  /** How far above its top a line's letters may rise: the rings and dots of Å and Ö. */
  private static final float RISE = TextMetrics.rise(TextMetrics.Face.BODY);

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
  private static DrawList.Panel faded(DrawList.Panel panel) {
    return new DrawList.Panel(
        panel.x(),
        panel.y(),
        panel.width(),
        panel.height(),
        panel.colour(),
        panel.strength() * Radar.FADED);
  }

  /** Tells whether any of the circles reaches into a panel. */
  private static boolean overAny(DrawList.Panel panel, List<float[]> circles) {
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

  /**
   * Lays a backdrop under each display of a pane, before the shapes given, so that those are drawn
   * over it. A backdrop with a ship or a shot under it fades as the radar does ({@link
   * Radar#FADED}), so that what is in play shows through it.
   *
   * @param hud the displays
   * @param at where they stand in the pane
   * @param over the shapes drawn over the backdrops: the radar and the arrows
   * @param strength how much of the ground a panel lays over the world
   * @param inPlay what in play the backdrops must not hide, from {@link #inPlay}
   * @return the backdrops and then the shapes
   */
  static DrawList under(
      List<HudBlock> hud,
      ScreenLayout.Hud at,
      DrawList over,
      float strength,
      List<float[]> inPlay) {
    DrawList list = new DrawList(over.lineWidth());
    float scale = at.scale();
    for (HudBlock block : hud) {
      float widest = 0;
      for (String line : block.lines()) {
        widest = Math.max(widest, TextMetrics.width(line) * scale);
      }
      if (widest == 0) {
        continue;
      }
      float left = at.left(block.corner());
      float top = at.top(block.corner(), block.lines().size());
      float bottom = top - block.lines().size() * at.lineHeight();
      DrawList.Panel panel =
          panel(left, bottom, left + widest, top + RISE * scale, PAD / 2 * scale, strength);
      list.add(overAny(panel, inPlay) ? faded(panel) : panel);
    }
    over.shapes().forEach(list::add);
    return list;
  }
}
