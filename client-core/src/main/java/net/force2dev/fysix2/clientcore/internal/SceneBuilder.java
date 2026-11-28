package net.force2dev.fysix2.clientcore.internal;

import java.util.List;
import net.force2dev.fysix2.clientcore.api.DrawList;
import net.force2dev.fysix2.clientcore.api.Palette;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.format.api.ShipDef;
import net.force2dev.fysix2.format.api.WallDef;
import net.force2dev.fysix2.sim.api.BodyState;
import net.force2dev.fysix2.sim.api.FreeBodyState;
import net.force2dev.fysix2.sim.api.ShipState;
import net.force2dev.fysix2.sim.api.SimConstants;
import net.force2dev.fysix2.sim.api.WorldView;

/**
 * Turns the state of the world into a list of shapes to draw. Pure: the same world, camera and
 * particles always give the same list, and nothing is drawn here.
 *
 * <p>Drawing order, back to front: stars, bodies, walls, loose objects, exhaust, ships. Ships are
 * last so that nothing drawn for effect can hide them (FX_R14.17).
 */
public final class SceneBuilder {

  /**
   * The smallest size the ship is drawn at, in pixels on the reference screen: below it a point of
   * this size is drawn under the outline.
   */
  private static final double SHIP_MARKER = 3.0;

  private SceneBuilder() {}

  /**
   * Builds the draw list of one frame.
   *
   * @param view the world
   * @param alpha how far real time has come into the next step, 0 to 1; moving things are drawn
   *     that much further along their velocity, so motion is smooth between steps
   * @param camera where the camera looks; its zoom is in pixels of this screen
   * @param particles the exhaust particles
   * @param shipShape the outline of the ship
   * @param screenWidth width of the screen in pixels
   * @param screenHeight height of the screen in pixels
   * @return the shapes in drawing order
   */
  public static DrawList build(
      WorldView view,
      double alpha,
      CameraState camera,
      Particles particles,
      ShipDef shipShape,
      int screenWidth,
      int screenHeight) {
    // Sizes given in pixels are meant for the reference screen and grow with the screen.
    double scale = Camera.screenScale(screenHeight);
    DrawList out = new DrawList((float) Math.max(1.0, scale));
    double ahead = alpha * SimConstants.TICK_SECONDS;
    Starfield.draw(camera, screenWidth, screenHeight, out);

    for (int i = 0; i < view.bodyCount(); i++) {
      BodyState body = view.body(i);
      float x = camera.screenX(body.x() + body.velocityX() * ahead, screenWidth);
      float y = camera.screenY(body.y() + body.velocityY() * ahead, screenHeight);
      float radius = (float) (body.radius() * camera.zoom());
      // A body is solid: it hides the stars behind it before it is tinted.
      out.add(new DrawList.Disc(x, y, radius, true, Palette.BACKGROUND, 1f));
      out.add(new DrawList.Disc(x, y, radius, true, Palette.BODY, 0.18f));
      out.add(new DrawList.Disc(x, y, radius, false, Palette.BODY, 1f));
      // The edge of the body's pull, faint, so the field can be read.
      out.add(
          new DrawList.Disc(
              x, y, (float) (body.range() * camera.zoom()), false, Palette.BODY, 0.12f));
    }

    for (WallDef wall : view.walls()) {
      List<Point> points = wall.points();
      float[] xy = new float[points.size() * 2];
      for (int i = 0; i < points.size(); i++) {
        xy[i * 2] = camera.screenX(points.get(i).x(), screenWidth);
        xy[i * 2 + 1] = camera.screenY(points.get(i).y(), screenHeight);
      }
      out.add(new DrawList.Polyline(xy, true, Palette.WALL, 1f));
    }

    for (int i = 0; i < view.freeBodyCount(); i++) {
      FreeBodyState free = view.freeBody(i);
      out.add(
          new DrawList.Disc(
              camera.screenX(free.x() + free.velocityX() * ahead, screenWidth),
              camera.screenY(free.y() + free.velocityY() * ahead, screenHeight),
              (float) Math.max(1.5 * scale, free.radius() * camera.zoom()),
              false,
              Palette.SMOKE,
              1f));
    }

    for (int i = 0; i < particles.count(); i++) {
      double age = particles.ageFraction(i);
      out.add(
          new DrawList.Dot(
              camera.screenX(particles.x(i), screenWidth),
              camera.screenY(particles.y(i), screenHeight),
              (float) Math.max(scale, 2.0 * camera.zoom()),
              Particles.colourAt(age),
              Particles.strengthAt(age)));
    }

    for (int slot = 0; slot < view.shipCount(); slot++) {
      ShipState ship = view.ship(slot);
      if (ship.radius() * 2 * camera.zoom() < SHIP_MARKER * scale * 2 / 3) {
        // Zoomed out so far that the outline would vanish: a point keeps the ship findable.
        out.add(
            new DrawList.Dot(
                camera.screenX(ship.x() + ship.velocityX() * ahead, screenWidth),
                camera.screenY(ship.y() + ship.velocityY() * ahead, screenHeight),
                (float) (SHIP_MARKER * scale),
                Palette.SHIP,
                1f));
      }
      out.add(shipOutline(ship, ahead, camera, shipShape, screenWidth, screenHeight));
    }
    return out;
  }

  private static DrawList.Polyline shipOutline(
      ShipState ship,
      double ahead,
      CameraState camera,
      ShipDef shape,
      int screenWidth,
      int screenHeight) {
    double heading = ship.heading() + ship.turnRate() * ahead;
    double cos = Math.cos(heading);
    double sin = Math.sin(heading);
    double shipX = ship.x() + ship.velocityX() * ahead;
    double shipY = ship.y() + ship.velocityY() * ahead;
    List<Point> points = shape.shape();
    float[] xy = new float[points.size() * 2];
    for (int i = 0; i < points.size(); i++) {
      Point p = points.get(i);
      xy[i * 2] = camera.screenX(shipX + p.x() * cos - p.y() * sin, screenWidth);
      xy[i * 2 + 1] = camera.screenY(shipY + p.x() * sin + p.y() * cos, screenHeight);
    }
    return new DrawList.Polyline(xy, true, Palette.SHIP, 1f);
  }
}
