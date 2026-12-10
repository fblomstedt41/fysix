package net.force2dev.fysix2.clientcore.internal;

import net.force2dev.fysix2.clientcore.api.DrawList;
import net.force2dev.fysix2.clientcore.api.Palette;
import net.force2dev.fysix2.format.api.CargoDef;
import net.force2dev.fysix2.sim.api.FreeBodyState;
import net.force2dev.fysix2.sim.api.TetherState;
import net.force2dev.fysix2.sim.api.WorldView;

/**
 * A cargo and a ship's tether, drawn so that they can be read (FX_R07.03.12, FX_R04.24). A cargo is
 * a sand-coloured crate with a band round it and a ring on top to hook it by, told from the
 * container's yellow crossed crate by its shape. A tether is a line from the ship to what it holds:
 * slack, it sags, faint; taut, it is straight, white while it pulls lightly, yellow from half its
 * breaking pull and red near the break.
 */
final class CargoMarks {

  /** The fewest pixels a cargo is drawn across, at the reference height. */
  private static final double SMALLEST = 3;

  /** How many pieces a slack tether is drawn of. */
  private static final int PIECES = 8;

  /** The share of the breaking pull from which a taut tether is drawn yellow, and red. */
  private static final double STRAINED = 0.5;

  private static final double NEAR_BREAK = 0.85;

  private CargoMarks() {}

  /** A cargo in play, at its place on the screen. */
  static void addCargo(
      FreeBodyState cargo, float x, float y, CameraState camera, double scale, DrawList out) {
    crate(x, y, (float) Math.max(SMALLEST * scale, cargo.radius() * camera.zoom()), out);
  }

  /** A cargo as the level places it, in the editor. */
  static void addPlaced(
      CargoDef cargo, CameraState camera, int width, int height, double scale, DrawList out) {
    crate(
        camera.screenX(cargo.x(), width),
        camera.screenY(cargo.y(), height),
        (float) Math.max(SMALLEST * scale, cargo.radius() * camera.zoom()),
        out);
  }

  /**
   * A crate: white, as everything shared is, so that it is not taken for a piece of a wall
   * (docs/adr/0100).
   */
  private static void crate(float x, float y, float r, DrawList out) {
    float h = r * 0.8f;
    out.add(
        new DrawList.Polyline(
            new float[] {x - h, y - h, x + h, y - h, x + h, y + h, x - h, y + h},
            true,
            Palette.WHITE,
            1f));
    // A band across it; screen y grows upward.
    out.add(new DrawList.Polyline(new float[] {x - h, y, x + h, y}, false, Palette.WHITE, 0.7f));
    // A ring on top, to hook it by.
    out.add(new DrawList.Disc(x, y + h + r * 0.3f, r * 0.3f, false, Palette.WHITE, 0.9f));
  }

  /**
   * A ship's tether, from the ship to what it holds, each where it will be drawn.
   *
   * @param ahead how far ahead of the step the picture is, in seconds, as the bodies are drawn
   */
  static void addTether(
      TetherState tether,
      WorldView view,
      double ahead,
      CameraState camera,
      int width,
      int height,
      DrawList out) {
    double sx = view.ship(tether.slot()).x() + view.ship(tether.slot()).velocityX() * ahead;
    double sy = view.ship(tether.slot()).y() + view.ship(tether.slot()).velocityY() * ahead;
    double ox = tether.x();
    double oy = tether.y();
    if (tether.towed() >= 0) {
      ox += view.ship(tether.towed()).velocityX() * ahead;
      oy += view.ship(tether.towed()).velocityY() * ahead;
    } else {
      for (int i = 0; i < view.freeBodyCount(); i++) {
        FreeBodyState held = view.freeBody(i);
        if (held.id().equals(tether.cargo())) {
          ox += held.velocityX() * ahead;
          oy += held.velocityY() * ahead;
        }
      }
    }
    double apart = Math.hypot(ox - sx, oy - sy);
    if (tether.tension() <= 0 && apart < tether.length()) {
      // Slack: it sags below the straight line between its ends, the more the slacker.
      double sag = Math.sqrt(tether.length() * tether.length() - apart * apart) / 2;
      float[] xy = new float[(PIECES + 1) * 2];
      for (int k = 0; k <= PIECES; k++) {
        double t = (double) k / PIECES;
        double drop = sag * 4 * t * (1 - t);
        xy[k * 2] = camera.screenX(sx + (ox - sx) * t, width);
        xy[k * 2 + 1] = camera.screenY(sy + (oy - sy) * t - drop, height);
      }
      out.add(new DrawList.Polyline(xy, false, Palette.WHITE, 0.7f * Palette.GREY));
      return;
    }
    Palette colour =
        tether.tension() >= NEAR_BREAK
            ? Palette.RED
            : tether.tension() >= STRAINED ? Palette.YELLOW : Palette.WHITE;
    out.add(
        new DrawList.Polyline(
            new float[] {
              camera.screenX(sx, width),
              camera.screenY(sy, height),
              camera.screenX(ox, width),
              camera.screenY(oy, height)
            },
            false,
            colour,
            1f));
  }
}
