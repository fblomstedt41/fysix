package net.force2dev.fysix2.clientcore.internal;

import java.util.List;
import net.force2dev.fysix2.clientcore.api.DrawList;
import net.force2dev.fysix2.clientcore.api.Palette;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.format.api.ShipDef;
import net.force2dev.fysix2.sim.api.PredictedPath;
import net.force2dev.fysix2.sim.api.ShipState;
import net.force2dev.fysix2.sim.api.ShipStatus;
import net.force2dev.fysix2.sim.api.ShotState;
import net.force2dev.fysix2.sim.api.SimConstants;
import net.force2dev.fysix2.sim.api.WorldView;

/**
 * Builds what one pane of a duel shows: the world, the predicted paths, the exhaust and sparks, the
 * shots and the ships, each player in a colour and with a mark of its own (FX_R14.19).
 */
final class GameScene {

  private static final double SMALLEST_SHIP = 6.0;
  private static final double RING_BELOW = 12.0;
  private static final double RING_RADIUS = 10.0;
  private static final double RING_ARROW = 9.0;

  /** A protected ship blinks: this many times a second. */
  private static final double BLINKS = 5.0;

  private GameScene() {}

  static DrawList build(
      WorldView view,
      double alpha,
      CameraState camera,
      Particles particles,
      ShipDef shipShape,
      List<Integer> players,
      List<PredictedPath> paths,
      int width,
      int height) {
    double scale = Camera.screenScale(height);
    DrawList out = new DrawList((float) Math.max(1.0, scale));
    double ahead = alpha * SimConstants.TICK_SECONDS;
    SceneBuilder.addWorld(view, ahead, camera, width, height, scale, out);
    for (int slot = 0; slot < view.shipCount(); slot++) {
      PredictedPath path = paths.get(slot);
      if (path != null && !path.points().isEmpty() && !view.status(slot).destroyed()) {
        SceneBuilder.addPath(
            path, view.ship(slot), ahead, camera, width, height, scale, colour(players, slot), out);
      }
    }
    for (int i = 0; i < particles.count(); i++) {
      double age = particles.ageFraction(i);
      out.add(
          new DrawList.Dot(
              camera.screenX(particles.x(i), width),
              camera.screenY(particles.y(i), height),
              (float) Math.max(scale, 2.0 * camera.zoom()),
              Particles.colourAt(age),
              Particles.strengthAt(age)));
    }
    for (int i = 0; i < view.shotCount(); i++) {
      ShotState shot = view.shot(i);
      out.add(
          new DrawList.Dot(
              camera.screenX(shot.x() + shot.velocityX() * ahead, width),
              camera.screenY(shot.y() + shot.velocityY() * ahead, height),
              (float) Math.max(2.5 * scale, shot.radius() * 2 * camera.zoom()),
              colour(players, shot.owner()),
              1f));
    }
    for (int slot = 0; slot < view.shipCount(); slot++) {
      ShipStatus status = view.status(slot);
      if (status.destroyed()) {
        continue;
      }
      float strength = 1f;
      if (status.invulnerable() > 0) {
        long phase = (long) Math.floor(view.tick() * SimConstants.TICK_SECONDS * BLINKS * 2);
        strength = phase % 2 == 0 ? 1f : 0.3f;
      }
      addShip(
          view.ship(slot),
          ahead,
          camera,
          shipShape,
          players.get(slot),
          strength,
          width,
          height,
          scale,
          out);
    }
    return out;
  }

  static Palette colour(List<Integer> players, int slot) {
    return PlayerLook.COLOURS.get(players.get(slot));
  }

  private static void addShip(
      ShipState ship,
      double ahead,
      CameraState camera,
      ShipDef shape,
      int player,
      float strength,
      int width,
      int height,
      double scale,
      DrawList out) {
    Palette colour = PlayerLook.COLOURS.get(player);
    double heading = ship.heading() + ship.turnRate() * ahead;
    double cos = Math.cos(heading);
    double sin = Math.sin(heading);
    double shipX = ship.x() + ship.velocityX() * ahead;
    double shipY = ship.y() + ship.velocityY() * ahead;
    float x = camera.screenX(shipX, width);
    float y = camera.screenY(shipY, height);
    double length = ship.radius() * 2 * camera.zoom();
    if (length < RING_BELOW * scale) {
      // Too small to read: a ring shows where the ship is and an arrow which way it points
      // (FX_R08.10), as in the flight lab.
      float ring = (float) (RING_RADIUS * scale);
      out.add(new DrawList.Disc(x, y, ring, false, colour, 0.6f * strength));
      float tip = ring + (float) (RING_ARROW * scale);
      SceneBuilder.addHeadedLine(
          x + (float) cos * ring,
          y + (float) sin * ring,
          x + (float) cos * tip,
          y + (float) sin * tip,
          scale,
          colour,
          0.9f * strength,
          out);
    }
    double enlarge = Math.max(1.0, SMALLEST_SHIP * scale / length);
    List<Point> points = shape.shape();
    float[] xy = new float[points.size() * 2];
    for (int i = 0; i < points.size(); i++) {
      double px = points.get(i).x() * enlarge;
      double py = points.get(i).y() * enlarge;
      xy[i * 2] = camera.screenX(shipX + px * cos - py * sin, width);
      xy[i * 2 + 1] = camera.screenY(shipY + px * sin + py * cos, height);
    }
    out.add(new DrawList.Polyline(xy, true, colour, strength));
    double unit = camera.zoom() * enlarge;
    switch (PlayerLook.MARKS.get(player)) {
      case NONE -> {}
      case DOT ->
          out.add(
              new DrawList.Disc(x, y, (float) Math.max(1.0, 1.2 * unit), true, colour, strength));
      case BAR ->
          out.add(
              segment(
                  shipX, shipY, cos, sin, -1, -3, -1, 3, enlarge, camera, width, height, colour,
                  strength));
      case TAIL ->
          out.add(
              segment(
                  shipX, shipY, cos, sin, -5, 0, -9, 0, enlarge, camera, width, height, colour,
                  strength));
    }
  }

  private static DrawList.Polyline segment(
      double shipX,
      double shipY,
      double cos,
      double sin,
      double ax,
      double ay,
      double bx,
      double by,
      double enlarge,
      CameraState camera,
      int width,
      int height,
      Palette colour,
      float strength) {
    float[] xy = {
      camera.screenX(shipX + (ax * cos - ay * sin) * enlarge, width),
      camera.screenY(shipY + (ax * sin + ay * cos) * enlarge, height),
      camera.screenX(shipX + (bx * cos - by * sin) * enlarge, width),
      camera.screenY(shipY + (bx * sin + by * cos) * enlarge, height)
    };
    return new DrawList.Polyline(xy, false, colour, strength);
  }
}
