package net.force2dev.fysix2.clientcore.internal;

import java.util.List;
import net.force2dev.fysix2.clientcore.api.DrawList;
import net.force2dev.fysix2.clientcore.api.Palette;
import net.force2dev.fysix2.format.api.DecorDef;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.format.api.ProfilesDef;
import net.force2dev.fysix2.format.api.ShipDef;
import net.force2dev.fysix2.sim.api.PredictedPath;
import net.force2dev.fysix2.sim.api.ShipState;
import net.force2dev.fysix2.sim.api.ShipStatus;
import net.force2dev.fysix2.sim.api.ShotState;
import net.force2dev.fysix2.sim.api.SimConstants;
import net.force2dev.fysix2.sim.api.WorldView;

/**
 * Builds what one pane of a duel shows: the world, the star dust, the predicted paths, the exhaust,
 * sparks and smoke, the flashes of explosions, the shots, the mother ships and what the ships
 * carry, the ships, each player in a colour and with a mark of its own (FX_R14.19), and the level's
 * decor behind and in front of all that (docs/adr/0106). The shots, the mother ships, a carried
 * flag, the teams' rings and the ships come after every effect, so that no effect hides them
 * (FX_R14.17).
 */
final class GameScene {

  /** A protected ship blinks: this many times a second. */
  private static final double BLINKS = 5.0;

  private GameScene() {}

  static DrawList build(
      WorldView view,
      double alpha,
      CameraState camera,
      Particles particles,
      Dust dust,
      Flashes flashes,
      ShieldHits shieldHits,
      List<ShipDef> playerShapes,
      List<ShipDef> computerShapes,
      List<String> darts,
      List<double[]> beams,
      List<Integer> players,
      List<PredictedPath> paths,
      List<ProfilesDef.Look> worn,
      List<DecorDef> decor,
      int width,
      int height,
      boolean calm,
      float steady,
      ClientTuning tuning,
      java.util.function.Consumer<DrawList> background,
      java.util.function.Consumer<DrawList> level,
      java.util.function.Consumer<DrawList> overEffects) {
    double scale = Camera.screenScale(height);
    DrawList out = new DrawList(SceneBuilder.lineWidth(scale));
    double ahead = alpha * SimConstants.TICK_SECONDS;
    // Behind the play field, in this order (docs/adr/0105, 0106): the stars, their light bent by
    // the
    // bodies; the level's decor behind the field; the background grid; then the field itself.
    SceneBuilder.addWorld(
        view,
        ahead,
        camera,
        width,
        height,
        scale,
        tuning.lensStrength(),
        behind -> {
          DecorMarks.add(
              decor, DecorDef.BACK, view.width(), view.height(), camera, width, height, behind);
          background.accept(behind);
        },
        out);
    SceneBuilder.addDust(dust, camera, width, height, scale, tuning, out);
    // The level's marks and gates lie on the world, under everything that flies (bildgranskare
    // W5, B2): a ship on a pad or in a gate is drawn whole over them.
    level.accept(out);
    for (int slot = 0; slot < Math.min(view.shipCount(), paths.size()); slot++) {
      PredictedPath path = paths.get(slot);
      if (path != null && !path.points().isEmpty() && !view.status(slot).destroyed()) {
        SceneBuilder.addPath(
            path,
            view.ship(slot),
            ahead,
            view.width(),
            view.height(),
            camera,
            width,
            height,
            scale,
            colour(players, slot),
            out);
      }
    }
    SceneBuilder.addParticles(particles, camera, width, height, scale, out);
    for (int i = 0; i < flashes.count(); i++) {
      out.add(
          new DrawList.Disc(
              camera.screenX(flashes.x(i), width),
              camera.screenY(flashes.y(i), height),
              (float) (flashes.radius(i) * camera.zoom()),
              true,
              Palette.WHITE,
              flashes.strength(i)));
    }
    for (int i = 0; i < view.shotCount(); i++) {
      ShotState shot = view.shot(i);
      double sx = shot.x() + shot.velocityX() * ahead;
      double sy = shot.y() + shot.velocityY() * ahead;
      Palette colour = shot.owner() < 0 ? Palette.RED : colour(players, shot.owner());
      if (darts.contains(shot.weaponId())) {
        // A rocket or a missile is a dart with a tail along its flight (docs/adr/0080).
        double speed = Math.hypot(shot.velocityX(), shot.velocityY());
        double tail = shot.radius() * DART_TAIL / Math.max(speed, 1);
        out.add(
            new DrawList.Polyline(
                new float[] {
                  camera.screenX(sx, width),
                  camera.screenY(sy, height),
                  camera.screenX(sx - shot.velocityX() * tail, width),
                  camera.screenY(sy - shot.velocityY() * tail, height)
                },
                false,
                colour,
                1f));
      }
      out.add(
          new DrawList.Dot(
              camera.screenX(sx, width),
              camera.screenY(sy, height),
              (float) Math.max(2.5 * scale, shot.radius() * 2 * camera.zoom()),
              colour,
              1f));
    }
    for (double[] beam : beams) {
      // A laser's beam, a straight line that fades (FX_R06.04.05).
      out.add(
          new DrawList.Polyline(
              new float[] {
                camera.screenX(beam[0], width),
                camera.screenY(beam[1], height),
                camera.screenX(beam[2], width),
                camera.screenY(beam[3], height)
              },
              false,
              colour(players, (int) beam[4]),
              (float) beam[5]));
    }
    // The mother ships, the flags and crystals the ships carry and the rings of their teams are
    // ships' and what is on them: over the smoke and sparks, under the small ships (bildgranskare
    // W8, D2).
    overEffects.accept(out);
    for (int slot = 0; slot < view.shipCount(); slot++) {
      ShipStatus status = view.status(slot);
      if (status.destroyed()) {
        continue;
      }
      float strength = 1f;
      if (status.invulnerable() > 0 && calm) {
        // With fewer flashes a protected ship does not blink: it is drawn steadily faint.
        strength = steady;
      } else if (status.invulnerable() > 0) {
        long phase = (long) Math.floor(view.tick() * SimConstants.TICK_SECONDS * BLINKS * 2);
        strength = phase % 2 == 0 ? 1f : 0.3f;
      }
      // A ship the computer flies has the outline of its own class (FX_R12.06), and so has a bot
      // in a team mode's free place, whose class is among the slots' (docs/adr/0083).
      boolean computer = slot >= players.size();
      ShipDef shape =
          slot < playerShapes.size()
              ? playerShapes.get(slot)
              : shapeOf(view.enemy(slot), computerShapes, playerShapes.get(0));
      addShip(
          view.ship(slot),
          status,
          ahead,
          camera,
          shape,
          computer ? -1 : players.get(slot),
          computer || slot >= worn.size() ? ProfilesDef.STANDARD : worn.get(slot).shape(),
          strength,
          width,
          height,
          scale,
          out);
      if (!status.sectors().isEmpty()) {
        shieldParts(
            view.ship(slot),
            status.sectors(),
            shape.shield(),
            ahead,
            colour(players, slot),
            strength,
            camera,
            width,
            height,
            out);
      }
      float mark = computer ? 0f : shieldHits.strength(slot);
      if (mark > 0) {
        shieldMark(
            view.ship(slot), ahead, shieldHits.angle(slot), mark, camera, width, height, out);
      }
    }
    // The decor in front of the field, over everything of it; faint lines that hide nothing.
    DecorMarks.add(decor, DecorDef.FRONT, view.width(), view.height(), camera, width, height, out);
    return out;
  }

  /** A dart's tail is this many times its shot's radius long. */
  private static final double DART_TAIL = 4;

  /** How far round the shield the mark of a hit reaches, on each side of where it struck. */
  private static final double MARK_HALF_ANGLE = Math.toRadians(40);

  /**
   * The mark is drawn this many times the ship's radius out, and never closer than these pixels.
   */
  private static final double MARK_RADIUS = 1.7;

  private static final double MARK_LEAST_PIXELS = 9;

  /** How far round each part of a shield in directions is drawn, on each side of its middle. */
  private static final double PART_HALF_ANGLE = Math.toRadians(30);

  /** The faintest a part with shield left is drawn, and how much brighter a full one is. */
  private static final float PART_FAINTEST = 0.15f;

  private static final float PART_RANGE = 0.45f;

  /** How far outside the ring of a ship too small to read the parts are drawn, in pixels. */
  private static final double PART_CLEARANCE = 4.0;

  /**
   * The parts of a shield in directions (FX_R06.11, docs/adr/0114): an arc to the front, the left,
   * the back and the right of the ship, turning with it, each as bright as it is full. A part
   * knocked out is not drawn, so the side it leaves open can be seen.
   */
  private static void shieldParts(
      ShipState ship,
      List<Double> parts,
      double full,
      double ahead,
      Palette colour,
      float strength,
      CameraState camera,
      int width,
      int height,
      DrawList out) {
    double cx = camera.screenX(ship.x() + ship.velocityX() * ahead, width);
    double cy = camera.screenY(ship.y() + ship.velocityY() * ahead, height);
    // Never inside the ring a ship too small to read is drawn as, which would hide the parts.
    double radius =
        Math.max(
            ship.radius() * MARK_RADIUS * camera.zoom(),
            (SceneBuilder.RING_RADIUS + PART_CLEARANCE) * Camera.screenScale(height));
    int points = 7;
    for (int part = 0; part < parts.size(); part++) {
      double left = parts.get(part);
      if (!(left > 0) || !(full > 0)) {
        continue;
      }
      // The heading the outline is drawn at, so that the arcs turn with it.
      double middle = ship.heading() + ship.turnRate() * ahead + part * Math.PI / 2;
      float[] xy = new float[points * 2];
      for (int i = 0; i < points; i++) {
        double a = middle - PART_HALF_ANGLE + 2 * PART_HALF_ANGLE * i / (points - 1);
        xy[i * 2] = (float) (cx + Math.cos(a) * radius);
        xy[i * 2 + 1] = (float) (cy + Math.sin(a) * radius);
      }
      float bright = PART_FAINTEST + PART_RANGE * (float) Math.min(1.0, left / full);
      out.add(new DrawList.Polyline(xy, false, colour, bright * strength));
    }
  }

  /** An arc of the shield on the side a hit came from (FX_R14.14). */
  private static void shieldMark(
      ShipState ship,
      double ahead,
      double angle,
      float strength,
      CameraState camera,
      int width,
      int height,
      DrawList out) {
    double cx = camera.screenX(ship.x() + ship.velocityX() * ahead, width);
    double cy = camera.screenY(ship.y() + ship.velocityY() * ahead, height);
    double radius =
        Math.max(
            ship.radius() * MARK_RADIUS * camera.zoom(),
            MARK_LEAST_PIXELS * Camera.screenScale(height));
    int points = 7;
    float[] xy = new float[points * 2];
    for (int i = 0; i < points; i++) {
      double a = angle - MARK_HALF_ANGLE + 2 * MARK_HALF_ANGLE * i / (points - 1);
      xy[i * 2] = (float) (cx + Math.cos(a) * radius);
      xy[i * 2 + 1] = (float) (cy + Math.sin(a) * radius);
    }
    out.add(new DrawList.Polyline(xy, false, Palette.WHITE, strength));
  }

  static Palette colour(List<Integer> players, int slot) {
    return slot < players.size() ? PlayerLook.COLOURS.get(players.get(slot)) : COMPUTER;
  }

  /**
   * The colour of a ship the computer flies and of its shots (FX_R12.06): red, which no player has
   * (docs/adr/0100). Its ships also have outlines of their own and no player's mark.
   */
  static final Palette COMPUTER = Palette.RED;

  /** The class a computer ship flies, by its id, for its outline; the player's when none. */
  private static ShipDef shapeOf(
      net.force2dev.fysix2.format.api.EnemyDef enemy, List<ShipDef> shapes, ShipDef fallback) {
    for (ShipDef shape : shapes) {
      if (enemy != null && shape.id().equals(enemy.ship())) {
        return shape;
      }
    }
    return fallback;
  }

  /**
   * How much smaller a heavier ship's inner outline is, and how much larger a lighter one's halo.
   */
  private static final double HEAVY_OUTLINE = 0.6;

  private static final double LIGHT_OUTLINE = 1.4;

  private static void addShip(
      ShipState ship,
      ShipStatus status,
      double ahead,
      CameraState camera,
      ShipDef shape,
      int player,
      String look,
      float strength,
      int width,
      int height,
      double scale,
      DrawList out) {
    Palette colour = player < 0 ? COMPUTER : PlayerLook.COLOURS.get(player);
    double heading = ship.heading() + ship.turnRate() * ahead;
    double cos = Math.cos(heading);
    double sin = Math.sin(heading);
    double shipX = ship.x() + ship.velocityX() * ahead;
    double shipY = ship.y() + ship.velocityY() * ahead;
    float x = camera.screenX(shipX, width);
    float y = camera.screenY(shipY, height);
    double length = ship.radius() * 2 * camera.zoom();
    if (length < SceneBuilder.RING_BELOW * scale) {
      // Too small to read: a ring shows where the ship is and an arrow which way it points
      // (FX_R08.10), as in the flight lab.
      float ring = (float) (SceneBuilder.RING_RADIUS * scale);
      out.add(new DrawList.Disc(x, y, ring, false, colour, 0.6f * strength));
      float tip = ring + (float) (SceneBuilder.RING_ARROW * scale);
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
    // A pickup's change of size makes the outline as much larger or smaller (FX_R03.10).
    double enlarge =
        Math.max(1.0, SceneBuilder.SMALLEST_SHIP * scale / length) * status.sizeChange();
    out.add(
        outline(shape, shipX, shipY, cos, sin, enlarge, camera, width, height, colour, strength));
    // A change of mass shows as a second outline: inside the first when heavier, a faint halo
    // outside it when lighter.
    if (status.massChange() > 1) {
      out.add(
          outline(
              shape,
              shipX,
              shipY,
              cos,
              sin,
              enlarge * HEAVY_OUTLINE,
              camera,
              width,
              height,
              colour,
              strength));
    } else if (status.massChange() < 1) {
      out.add(
          outline(
              shape,
              shipX,
              shipY,
              cos,
              sin,
              enlarge * LIGHT_OUTLINE,
              camera,
              width,
              height,
              colour,
              strength * 0.4f));
    }
    double unit = camera.zoom() * enlarge;
    switch (player < 0 ? PlayerLook.Mark.NONE : PlayerLook.MARKS.get(player)) {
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
    addShapeLook(
        look, shape, shipX, shipY, cos, sin, enlarge, camera, width, height, colour, strength, out);
  }

  /** How far back a fin reaches, as a share of the class's length from nose to stern. */
  private static final double FIN_BACK = 0.3;

  /** How far out a fin reaches, as a share of the class's length. */
  private static final double FIN_OUT = 0.2;

  /** Where a spine begins behind the nose, as a share of the nose's distance from the middle. */
  private static final double SPINE_FROM = 0.9;

  /**
   * The lines a ship's shape look adds to its class's outline (FX_R13.12, docs/adr/0106): fins out
   * and back from the two stern corners, or a spine along the middle from near the nose to the
   * middle. The outline, its size and the player's mark stay as they are, so that the class and the
   * player are told apart as before (FX_R14.19); the lines are the player's colour.
   */
  private static void addShapeLook(
      String look,
      ShipDef shape,
      double shipX,
      double shipY,
      double cos,
      double sin,
      double enlarge,
      CameraState camera,
      int width,
      int height,
      Palette colour,
      float strength,
      DrawList out) {
    List<Point> points = shape.shape();
    double nose = Double.NEGATIVE_INFINITY;
    double stern = Double.POSITIVE_INFINITY;
    for (Point p : points) {
      nose = Math.max(nose, p.x());
      stern = Math.min(stern, p.x());
    }
    double length = nose - stern;
    switch (look) {
      case ProfilesDef.FINS -> {
        // The corner farthest back on each side.
        Point left = null;
        Point right = null;
        for (Point p : points) {
          if (p.y() > 0 && (left == null || p.x() < left.x())) {
            left = p;
          }
          if (p.y() < 0 && (right == null || p.x() < right.x())) {
            right = p;
          }
        }
        for (Point corner : java.util.Arrays.asList(left, right)) {
          if (corner != null) {
            out.add(
                segment(
                    shipX,
                    shipY,
                    cos,
                    sin,
                    corner.x(),
                    corner.y(),
                    corner.x() - FIN_BACK * length,
                    corner.y() + Math.signum(corner.y()) * FIN_OUT * length,
                    enlarge,
                    camera,
                    width,
                    height,
                    colour,
                    strength));
          }
        }
      }
      case ProfilesDef.SPINE ->
          out.add(
              segment(
                  shipX,
                  shipY,
                  cos,
                  sin,
                  SPINE_FROM * nose,
                  0,
                  0,
                  0,
                  enlarge,
                  camera,
                  width,
                  height,
                  colour,
                  strength));
      default -> {}
    }
  }

  private static DrawList.Polyline outline(
      ShipDef shape,
      double shipX,
      double shipY,
      double cos,
      double sin,
      double enlarge,
      CameraState camera,
      int width,
      int height,
      Palette colour,
      float strength) {
    List<Point> points = shape.shape();
    float[] xy = new float[points.size() * 2];
    for (int i = 0; i < points.size(); i++) {
      double px = points.get(i).x() * enlarge;
      double py = points.get(i).y() * enlarge;
      xy[i * 2] = camera.screenX(shipX + px * cos - py * sin, width);
      xy[i * 2 + 1] = camera.screenY(shipY + px * sin + py * cos, height);
    }
    return new DrawList.Polyline(xy, true, colour, strength);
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
