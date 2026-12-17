package net.force2dev.fysix2.clientcore.internal;

import java.util.List;
import net.force2dev.fysix2.clientcore.api.DrawList;
import net.force2dev.fysix2.clientcore.api.Palette;
import net.force2dev.fysix2.format.api.CargoDef;
import net.force2dev.fysix2.format.api.DoorDef;
import net.force2dev.fysix2.format.api.EnemyDef;
import net.force2dev.fysix2.format.api.GravityPointDef;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.PadDef;
import net.force2dev.fysix2.format.api.PickupDef;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.format.api.TurretDef;
import net.force2dev.fysix2.format.api.WormholeDef;
import net.force2dev.fysix2.format.api.ZoneDef;
import net.force2dev.fysix2.sim.api.TurretState;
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
 *       it pushes;
 *   <li>a cannon turret's ring and barrel in its team's colour, red when it aims at every ship, and
 *       the edges of its field of view (FX_R07.03.07);
 *   <li>a pickup as a white diamond, with a mark for each thing it gives (FX_R07.03.11);
 *   <li>a door as {@link DoorMarks} draws it (FX_R07.03.06);
 *   <li>a wormhole's mouth as three white rings, the outer at its edge, fainter inward
 *       (FX_R07.03.15, docs/adr/0115).
 * </ul>
 */
final class LevelMarks {

  /** How faint a zone's outline is: it marks an area, and must not hide the battle. */
  private static final float ZONE = 0.35f;

  /** The fewest pixels a wormhole's outer ring is drawn across, at the reference height. */
  private static final double SMALLEST_MOUTH = 6;

  /** How strong each of a wormhole's rings is drawn, from its edge inward. */
  private static final float[] MOUTH = {0.7f, 0.4f, 0.2f};

  /** How faint a gravity point's reach is. */
  private static final float REACH = 0.15f;

  /** The length of a zone's arrows, in pixels at the reference height. */
  private static final double ARROW = 36;

  /** The size of a pad's service marks, and the gap between them, in pixels. */
  private static final double MARK = 5;

  private LevelMarks() {}

  /**
   * Adds the marks to a pane's scene in play: the turrets as they aim now, and the pickups still
   * there.
   *
   * @param level the level
   * @param view the world, for the teams of the slots, the turrets and the pickups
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
    addFixed(level, view, camera, width, height, players, scale, out);
    for (int t = 0; t < view.turretCount(); t++) {
      addTurret(view.turret(t), view, camera, width, height, players, scale, out);
    }
    for (PickupDef pickup : view.pickups()) {
      addPickup(pickup, camera, width, height, scale, out);
    }
    for (int d = 0; d < view.doorCount(); d++) {
      DoorMarks.add(view.door(d), camera, width, height, scale, out);
    }
  }

  /**
   * Adds the marks to the editor's canvas, where nothing runs: a pad in the colour of no team, and
   * each turret and pickup as the level places it, the turret's barrel along its direction.
   *
   * @param level the level
   * @param turretRadius the radius a turret is made with, from the tuning values
   * @param camera the canvas's camera
   * @param width the canvas's width in pixels
   * @param height the canvas's height in pixels
   * @param out the canvas's shapes
   */
  static void addPlaced(
      LevelDef level,
      double turretRadius,
      CameraState camera,
      int width,
      int height,
      DrawList out) {
    double scale = Camera.screenScale(height);
    addFixed(level, null, camera, width, height, List.of(), scale, out);
    TeamMarks.addPlaced(level, camera, width, height, out);
    for (TurretDef turret : level.turrets()) {
      double direction = Math.toRadians(turret.directionDegrees());
      TurretState placed =
          new TurretState(
              turret.id(),
              turret.x(),
              turret.y(),
              turretRadius,
              direction,
              turret.team(),
              direction,
              Math.toRadians(turret.fieldOfViewDegrees()),
              false);
      addTurret(placed, null, camera, width, height, List.of(), scale, out);
    }
    for (PickupDef pickup : level.pickups()) {
      addPickup(pickup, camera, width, height, scale, out);
    }
    for (EnemyDef enemy : level.enemies()) {
      addEnemy(enemy, camera, width, height, scale, out);
    }
    for (DoorDef door : level.doors()) {
      DoorMarks.addPlaced(door, camera, width, height, scale, out);
    }
    for (CargoDef cargo : level.cargo()) {
      CargoMarks.addPlaced(cargo, camera, width, height, scale, out);
    }
  }

  /** How large the mark of a computer ship is drawn in the editor, in pixels before the scale. */
  private static final double ENEMY_MARK = 12;

  /**
   * A ship the computer flies, where the level puts it (FX_R12.06): a ring in the computer's colour
   * with an arrow the way its nose points; one that comes in with a group is drawn fainter.
   */
  private static void addEnemy(
      EnemyDef enemy, CameraState camera, int width, int height, double scale, DrawList out) {
    float x = camera.screenX(enemy.x(), width);
    float y = camera.screenY(enemy.y(), height);
    float r = (float) (ENEMY_MARK * scale);
    float strength = enemy.group().isEmpty() ? 1f : 0.5f;
    out.add(new DrawList.Disc(x, y, r, false, GameScene.COMPUTER, strength));
    double heading = Math.toRadians(enemy.headingDegrees());
    SceneBuilder.addHeadedLine(
        x,
        y,
        x + (float) (Math.cos(heading) * r * 1.8),
        y + (float) (Math.sin(heading) * r * 1.8),
        scale,
        GameScene.COMPUTER,
        strength,
        out);
  }

  /** The zones, the gravity points, the wormholes and the pads, which do not move. */
  private static void addFixed(
      LevelDef level,
      WorldView view,
      CameraState camera,
      int width,
      int height,
      List<Integer> players,
      double scale,
      DrawList out) {
    for (ZoneDef zone : level.zones()) {
      addZone(zone, camera, width, height, scale, out);
    }
    for (GravityPointDef point : level.gravityPoints()) {
      Palette colour = point.strength() < 0 ? Palette.RED : Palette.SOLID;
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
    for (WormholeDef mouth : level.wormholes()) {
      float x = camera.screenX(mouth.x(), width);
      float y = camera.screenY(mouth.y(), height);
      // Never so small that its three rings run together (image review W9b part D, A4).
      double r = Math.max(SMALLEST_MOUTH * scale, mouth.radius() * camera.zoom());
      for (int ring = 0; ring < MOUTH.length; ring++) {
        out.add(
            new DrawList.Disc(
                x,
                y,
                (float) (r * (MOUTH.length - ring) / MOUTH.length),
                false,
                Palette.WHITE,
                MOUTH[ring]));
      }
    }
    for (PadDef pad : level.pads()) {
      addPad(pad, view, camera, width, height, players, scale, out);
    }
  }

  /** The fewest pixels a turret's body is drawn across, at the reference height. */
  private static final double SMALLEST_TURRET = 4;

  /** How much longer than its body a turret's barrel is, and the edges of its view. */
  private static final double BARREL = 2.2;

  private static final double VIEW_EDGE = 4;

  /**
   * A cannon turret (FX_R07.03.07): a ring with a barrel along where it aims, in its team's colour,
   * or red when it aims at every ship; faint lines mark the edges of its field of view. A destroyed
   * turret is a faint ring with a cross, and no barrel.
   */
  private static void addTurret(
      TurretState turret,
      WorldView view,
      CameraState camera,
      int width,
      int height,
      List<Integer> players,
      double scale,
      DrawList out) {
    Palette colour =
        turret.team() < 0 ? Palette.RED : teamColour(view, turret.team(), players, Palette.WHITE);
    float x = camera.screenX(turret.x(), width);
    float y = camera.screenY(turret.y(), height);
    float r = (float) Math.max(SMALLEST_TURRET * scale, turret.radius() * camera.zoom());
    if (turret.destroyed()) {
      out.add(new DrawList.Disc(x, y, r, false, colour, 0.3f));
      out.add(new DrawList.Polyline(new float[] {x - r, y - r, x + r, y + r}, false, colour, 0.3f));
      out.add(new DrawList.Polyline(new float[] {x - r, y + r, x + r, y - r}, false, colour, 0.3f));
      return;
    }
    out.add(new DrawList.Disc(x, y, r, false, colour, 1f));
    float barrel = (float) (r * BARREL);
    out.add(
        new DrawList.Polyline(
            new float[] {
              x,
              y,
              x + (float) Math.cos(turret.heading()) * barrel,
              y + (float) Math.sin(turret.heading()) * barrel
            },
            false,
            colour,
            1f));
    if (turret.fieldOfView() < 2 * Math.PI) {
      float edge = (float) (r * VIEW_EDGE);
      for (double side : new double[] {-1, 1}) {
        double angle = turret.direction() + side * turret.fieldOfView() / 2;
        out.add(
            new DrawList.Polyline(
                new float[] {
                  x + (float) Math.cos(angle) * r,
                  y + (float) Math.sin(angle) * r,
                  x + (float) Math.cos(angle) * edge,
                  y + (float) Math.sin(angle) * edge
                },
                false,
                colour,
                ZONE * 0.6f));
      }
    }
  }

  /** Half the width of a pickup's diamond, in pixels at the reference height. */
  private static final double PICKUP = 9;

  /**
   * A pickup (FX_R07.03.11): a white diamond with a mark inside for each thing it gives, by shape:
   * a yellow dot for fuel, a white ring for energy, red ticks for rounds, and an arrow for a change
   * of mass (down for heavier, up for lighter) or a square for a change of size.
   */
  private static void addPickup(
      PickupDef pickup, CameraState camera, int width, int height, double scale, DrawList out) {
    float x = camera.screenX(pickup.x(), width);
    float y = camera.screenY(pickup.y(), height);
    float h = (float) (PICKUP * scale);
    out.add(
        new DrawList.Polyline(
            new float[] {x, y - h, x + h, y, x, y + h, x - h, y}, true, Palette.WHITE, 1f));
    float mark = (float) (MARK * scale * 0.5);
    float at = x - h / 2;
    if (pickup.fuel() > 0) {
      out.add(new DrawList.Dot(at, y, mark * 2, Palette.YELLOW, 1f));
      at += h / 3;
    }
    if (pickup.energy() > 0) {
      out.add(new DrawList.Disc(at, y, mark, false, Palette.WHITE, 1f));
      at += h / 3;
    }
    if (pickup.rounds() > 0) {
      out.add(
          new DrawList.Polyline(new float[] {at, y - mark, at, y + mark}, false, Palette.RED, 1f));
      at += h / 3;
    }
    if (pickup.mass() != 1) {
      float tip = pickup.mass() > 1 ? -mark * 1.5f : mark * 1.5f;
      SceneBuilder.addHeadedLine(
          at, y - tip, at, y + tip, scale * 0.4, Palette.WHITE, Palette.GREY, out);
      at += h / 3;
    }
    if (pickup.size() != 1) {
      float s = pickup.size() > 1 ? mark * 1.4f : mark * 0.7f;
      out.add(
          new DrawList.Polyline(
              new float[] {at - s, y - s, at + s, y - s, at + s, y + s, at - s, y + s},
              true,
              Palette.WHITE,
              Palette.GREY));
    }
  }

  private static void addZone(
      ZoneDef zone, CameraState camera, int width, int height, double scale, DrawList out) {
    Palette colour =
        zone.damage() > 0
            ? Palette.RED
            : zone.noFire()
                ? Palette.WHITE
                : zone.drag() > 0 || moves(zone.current()) ? Palette.WHITE : Palette.SOLID;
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
    // A zone that slows or carries along is white drawn faint, the grey of what drifts
    // (docs/adr/0100).
    boolean grey = colour == Palette.WHITE && !zone.noFire();
    out.add(new DrawList.Polyline(xy, true, colour, grey ? ZONE * Palette.GREY : ZONE));
    arrow(zone.current(), (float) cx, (float) cy, scale, Palette.WHITE, out);
    arrow(zone.gravity(), (float) cx, (float) cy, scale, Palette.SOLID, out);
    if (zone.noFire()) {
      // A cross: no firing here.
      float r = (float) (MARK * 2 * scale);
      out.add(
          new DrawList.Polyline(
              new float[] {(float) cx - r, (float) cy - r, (float) cx + r, (float) cy + r},
              false,
              Palette.WHITE,
              ZONE));
      out.add(
          new DrawList.Polyline(
              new float[] {(float) cx - r, (float) cy + r, (float) cx + r, (float) cy - r},
              false,
              Palette.WHITE,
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

  /**
   * The colour of a team's mark: its one ship's colour, or, for a team that several ships share as
   * the players do in the waves, the light of no one player (bildgranskare W6, B3).
   */
  private static Palette teamColour(WorldView view, int team, List<Integer> players, Palette none) {
    Palette colour = none;
    int ships = 0;
    for (int slot = 0; view != null && team >= 0 && slot < view.shipCount(); slot++) {
      if (view.status(slot).team() == team) {
        colour = GameScene.colour(players, slot);
        ships++;
      }
    }
    return ships == 1 ? colour : none;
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
    Palette owner = teamColour(view, pad.team(), players, Palette.WHITE);
    float left = camera.screenX(pad.x() - pad.width() / 2, width);
    float right = camera.screenX(pad.x() + pad.width() / 2, width);
    float top = camera.screenY(pad.y(), height);
    out.add(new DrawList.Polyline(new float[] {left, top, right, top}, false, owner, 1f));
    float mark = (float) (MARK * scale);
    float x = (left + right) / 2 - (pad.services().size() - 1) * mark;
    float y = top + mark * 2;
    for (String service : pad.services()) {
      switch (service) {
        case PadDef.FUEL -> out.add(new DrawList.Dot(x, y, mark, Palette.YELLOW, 1f));
        case PadDef.REPAIR -> out.add(new DrawList.Dot(x, y, mark, Palette.MINT, 1f));
        case PadDef.EQUIPMENT -> out.add(new DrawList.Dot(x, y, mark, Palette.WHITE, 1f));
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
