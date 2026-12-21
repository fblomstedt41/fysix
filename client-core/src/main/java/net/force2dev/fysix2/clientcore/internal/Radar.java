package net.force2dev.fysix2.clientcore.internal;

import java.util.List;
import net.force2dev.fysix2.clientcore.api.DrawList;
import net.force2dev.fysix2.clientcore.api.Palette;
import net.force2dev.fysix2.format.api.BaseDef;
import net.force2dev.fysix2.format.api.GateDef;
import net.force2dev.fysix2.format.api.LevelChecks;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.format.api.WallDef;
import net.force2dev.fysix2.sim.api.BodyState;
import net.force2dev.fysix2.sim.api.FlagStatus;
import net.force2dev.fysix2.sim.api.FreeBodyState;
import net.force2dev.fysix2.sim.api.ShipState;
import net.force2dev.fysix2.sim.api.SimConstants;
import net.force2dev.fysix2.sim.api.WorldView;
import net.force2dev.fysix2.sim.api.ZoneStatus;

/**
 * The radar and the arrows at the edge of a pane (FX_R08.14). The radar is a map of the whole level
 * at the bottom of the pane: its bodies, walls, loose objects and ships, the pane's own players'
 * ships ringed, and a frame round the part the pane shows. An arrow at the edge of the picture
 * points toward the nearest enemy of each player the pane is for, when that enemy is outside the
 * picture. Both are interface: drawn after the distortion, in the pane's own pixels (FX_R14.03).
 */
final class Radar {

  /** The radar's side, as a share of the pane's height. */
  static final double SIDE = 0.22;

  /** Room between the radar or an arrow and the edge of the pane, in reference pixels. */
  static final double MARGIN = 10;

  /** The length of an arrow, in reference pixels. */
  static final double ARROW = 16;

  /** How wide an arrow is at its base, as a share of its length: narrow, so its tip is plain. */
  private static final double WIDTH = 0.5;

  /** How much of the round screen's width the level's diagonal takes, inside the rim's marks. */
  private static final double FILL = 0.9;

  /** How long the sweep takes to turn once, in seconds of the match. */
  private static final double TURN = 4;

  /** How many lines the sweep and its trail are drawn with. */
  private static final int TRAIL = 12;

  /** The radius of the smallest ship's mark on the radar, in reference pixels. */
  static final double SHIP = 4;

  /** How many times the smallest ship's mark a larger ship's is at most. */
  static final double LARGEST = 2;

  /**
   * How far outside its dot the ring round the own ship's dot lies, in reference pixels: 7 round
   * the smallest ship's, and outside a larger ship's dot as much.
   */
  private static final double OWN_RING_GAP = 3;

  /** How strongly the radar is drawn while a ship is under it. */
  static final float FADED = 0.25f;

  private Radar() {}

  /**
   * Builds the interface shapes of a pane.
   *
   * @param view the world
   * @param camera where the pane's camera looks
   * @param width width of the pane in pixels
   * @param height height of the pane in pixels
   * @param players the player who flies each slot, for the colours
   * @param owners the slots whose nearest enemy, or in a race next gate, is pointed out
   * @param gates the race's gates; empty in a duel
   * @param goals the places of a mission's goals still to reach, x and y each (FX_R10.08); empty
   *     for a match that is no mission
   * @param wraps whether the level's edge wraps: an arrow then points the short way, across it
   * @return the shapes, in the pane's pixels
   */
  static DrawList build(
      WorldView view,
      CameraState camera,
      int width,
      int height,
      List<Integer> players,
      List<Integer> owners,
      List<GateDef> gates,
      List<double[]> goals,
      boolean wraps) {
    double scale = Camera.screenScale(height);
    DrawList out = new DrawList((float) Math.max(1.0, scale));
    map(
        view,
        camera,
        width,
        height,
        players,
        scale,
        out,
        owners,
        gates,
        nextGates(view, owners, gates),
        goals);
    for (int owner : owners) {
      double[] goal = nearestGoal(view, owner, goals);
      if (goal != null) {
        // In a mission the nearest goal is pointed out (FX_R10.08, FX_R08.14).
        arrow(
            nearest(goal[0], camera.x(), view.width(), wraps),
            nearest(goal[1], camera.y(), view.height(), wraps),
            camera,
            width,
            height,
            Palette.YELLOW,
            scale,
            out);
      }
      GateDef next = nextGate(view, owner, gates);
      if (next != null) {
        // In a race the goal is the next gate (FX_R08.14); rivals are pointed out as well.
        arrow(
            nearest(next.x(), camera.x(), view.width(), wraps),
            nearest(next.y(), camera.y(), view.height(), wraps),
            camera,
            width,
            height,
            Palette.WHITE,
            scale,
            out);
      }
      int enemy = nearestEnemy(view, owner);
      if (enemy >= 0) {
        ShipState target = view.ship(enemy);
        arrow(
            nearest(target.x(), camera.x(), view.width(), wraps),
            nearest(target.y(), camera.y(), view.height(), wraps),
            camera,
            width,
            height,
            colour(players, enemy),
            scale,
            out);
      }
    }
    return out;
  }

  /** The goal's place nearest a slot's ship, or null when it has none or is destroyed. */
  static double[] nearestGoal(WorldView view, int slot, List<double[]> goals) {
    if (goals.isEmpty() || view.status(slot).destroyed()) {
      return null;
    }
    ShipState ship = view.ship(slot);
    double[] best = null;
    double bestDistance = Double.MAX_VALUE;
    for (double[] goal : goals) {
      double distance = Math.hypot(goal[0] - ship.x(), goal[1] - ship.y());
      if (distance < bestDistance) {
        best = goal;
        bestDistance = distance;
      }
    }
    return best;
  }

  /** The gate a slot must pass next in a race, or null when there is none to pass. */
  static GateDef nextGate(WorldView view, int slot, List<GateDef> gates) {
    int number = view.race(slot).nextGate();
    if (number <= 0 || view.status(slot).destroyed()) {
      return null;
    }
    for (GateDef gate : gates) {
      if (gate.number() == number) {
        return gate;
      }
    }
    return null;
  }

  private static List<GateDef> nextGates(
      WorldView view, List<Integer> owners, List<GateDef> gates) {
    List<GateDef> next = new java.util.ArrayList<>();
    for (int owner : owners) {
      GateDef gate = nextGate(view, owner, gates);
      if (gate != null) {
        next.add(gate);
      }
    }
    return next;
  }

  private static Palette colour(List<Integer> players, int slot) {
    return GameScene.colour(players, slot);
  }

  /**
   * Where the radar stands in a pane: a square at the bottom middle, its side a share of the pane's
   * height, a margin above the bottom edge.
   *
   * @param width width of the pane in pixels
   * @param height height of the pane in pixels
   * @return its left, bottom, right and top edges, in pixels from the pane's bottom left corner
   */
  static double[] square(int width, int height) {
    double side = SIDE * height;
    double left = (width - side) / 2;
    double bottom = MARGIN * Camera.screenScale(height);
    return new double[] {left, bottom, left + side, bottom + side};
  }

  /** The map of the level, with the world's longer side across the radar. */
  private static void map(
      WorldView view,
      CameraState camera,
      int width,
      int height,
      List<Integer> players,
      double scale,
      DrawList out,
      List<Integer> owners,
      List<GateDef> gates,
      List<GateDef> next,
      List<double[]> goals) {
    double[] square = square(width, height);
    double left = square[0];
    double bottom = square[1];
    double side = SIDE * height;
    // The round screen holds the whole level: its diagonal across the screen, inside its rim.
    double k = side * FILL / Math.hypot(view.width(), view.height());
    double x0 = left + (side - view.width() * k) / 2;
    double y0 = bottom + (side - view.height() * k) / 2;
    // A ship under the radar is not hidden by it: the radar fades while one is there.
    float fade = 1f;
    double margin = MARGIN * scale;
    for (int slot = 0; slot < view.shipCount(); slot++) {
      if (view.status(slot).destroyed()) {
        continue;
      }
      double sx = camera.screenX(view.ship(slot).x(), width);
      double sy = camera.screenY(view.ship(slot).y(), height);
      if (sx > left - margin
          && sx < left + side + margin
          && sy > bottom - margin
          && sy < bottom + side + margin) {
        fade = FADED;
      }
    }
    // Nor is a team mode's object that the shared camera could not keep clear of it
    // (docs/adr/0089).
    for (float[] object : SharedFrame.objects(view, camera, width, height)) {
      if (object[0] > left - margin
          && object[0] < left + side + margin
          && object[1] > bottom - margin
          && object[1] < bottom + side + margin) {
        fade = FADED;
      }
    }
    screen(view, left + side / 2, bottom + side / 2, side / 2, scale, fade, out);
    out.add(
        rectangle(
            x0, y0, x0 + view.width() * k, y0 + view.height() * k, Palette.WHITE, 0.35f * fade));
    // A wall that wears as it stands (FX_R07.07).
    boolean[] worn = WornMarks.wornAt(view);
    WornMarks.addEdges(view, x -> x0 + x * k, y -> y0 + y * k, 0.8f * fade, out);
    for (int w = 0; w < view.walls().size(); w++) {
      WallDef wall = view.walls().get(w);
      if (worn[w] || wall.id().startsWith(LevelChecks.EDGE_WALL_PREFIX)) {
        // The walls round the field lie just outside it; the radar draws the field's edge itself.
        continue;
      }
      List<Point> points = wall.points();
      float[] xy = new float[points.size() * 2];
      for (int i = 0; i < points.size(); i++) {
        xy[i * 2] = (float) (x0 + points.get(i).x() * k);
        xy[i * 2 + 1] = (float) (y0 + points.get(i).y() * k);
      }
      out.add(new DrawList.Polyline(xy, true, Palette.SOLID, 0.8f * fade));
    }
    for (int b = 0; b < view.bodyCount(); b++) {
      BodyState body = view.body(b);
      out.add(
          new DrawList.Disc(
              (float) (x0 + body.x() * k),
              (float) (y0 + body.y() * k),
              (float) Math.max(1.5 * scale, body.radius() * k),
              true,
              Palette.SOLID,
              0.9f * fade));
    }
    for (int f = 0; f < view.freeBodyCount(); f++) {
      FreeBodyState free = view.freeBody(f);
      if (free.kind() == FreeBodyState.Kind.PART) {
        // A mother ship's parts are its one mark, below.
        continue;
      }
      // A team mode's flag, ball and crystal are marked larger, a flag in its team's colour
      // (docs/adr/0081).
      boolean mode =
          free.kind() == FreeBodyState.Kind.FLAG
              || free.kind() == FreeBodyState.Kind.BALL
              || free.kind() == FreeBodyState.Kind.CRYSTAL;
      out.add(
          new DrawList.Dot(
              (float) (x0 + free.x() * k),
              (float) (y0 + free.y() * k),
              (float) ((mode ? free.kind() == FreeBodyState.Kind.CRYSTAL ? 3 : 5 : 2) * scale),
              free.kind() == FreeBodyState.Kind.FLAG
                  ? TeamMarks.colour(free.team())
                  : Palette.WHITE,
              (mode ? 0.9f : 0.9f * Palette.GREY) * fade));
    }
    MotherMarks.radar(view, x0, y0, k, scale, fade, out);
    // The bases, and a flag carried, over its carrier.
    for (BaseDef base : view.bases()) {
      out.add(
          new DrawList.Disc(
              (float) (x0 + base.x() * k),
              (float) (y0 + base.y() * k),
              (float) Math.max(3 * scale, base.radius() * k),
              false,
              TeamMarks.colour(base.team()),
              0.8f * fade));
    }
    for (FlagStatus flag : view.teams().flags()) {
      if (flag.carrier() >= 0) {
        out.add(
            new DrawList.Dot(
                (float) (x0 + flag.x() * k),
                (float) (y0 + flag.y() * k),
                (float) (5 * scale),
                TeamMarks.colour(flag.team()),
                fade));
      }
    }
    for (ZoneStatus zone : view.teams().zones()) {
      out.add(
          new DrawList.Disc(
              (float) (x0 + zone.x() * k),
              (float) (y0 + zone.y() * k),
              (float) Math.max(3 * scale, zone.outer() * k),
              false,
              zone.holder() >= 0 ? TeamMarks.colour(zone.holder()) : Palette.WHITE,
              0.8f * fade));
    }
    // The part of the world the pane shows, kept inside the map.
    double halfWidth = width / 2.0 / camera.zoom();
    double halfHeight = height / 2.0 / camera.zoom();
    out.add(
        rectangle(
            x0 + clamp(camera.x() - halfWidth, view.width()) * k,
            y0 + clamp(camera.y() - halfHeight, view.height()) * k,
            x0 + clamp(camera.x() + halfWidth, view.width()) * k,
            y0 + clamp(camera.y() + halfHeight, view.height()) * k,
            Palette.WHITE,
            0.6f * fade));
    // The gates of a race, and larger the next gate of the pane's players: the goals (FX_R08.14).
    for (GateDef gate : gates) {
      boolean goal = next.contains(gate);
      out.add(
          new DrawList.Dot(
              (float) (x0 + gate.x() * k),
              (float) (y0 + gate.y() * k),
              (float) ((goal ? 5 : 3) * scale),
              Palette.WHITE,
              (goal ? 1f : 0.5f) * fade));
    }
    // A mission's goals still to reach (FX_R10.08).
    for (double[] goal : goals) {
      out.add(
          new DrawList.Dot(
              (float) (x0 + goal[0] * k),
              (float) (y0 + goal[1] * k),
              (float) (5 * scale),
              Palette.YELLOW,
              fade));
    }
    // A ship's mark grows with its size, from the smallest ship in play (FX_R03.03).
    double smallest = Double.MAX_VALUE;
    for (int slot = 0; slot < view.shipCount(); slot++) {
      if (!view.status(slot).destroyed()) {
        smallest = Math.min(smallest, view.ship(slot).radius());
      }
    }
    for (int slot = 0; slot < view.shipCount(); slot++) {
      if (view.status(slot).destroyed()) {
        continue;
      }
      ShipState ship = view.ship(slot);
      float x = (float) (x0 + ship.x() * k);
      float y = (float) (y0 + ship.y() * k);
      double dot = SHIP * scale * shipSize(ship.radius(), smallest);
      out.add(new DrawList.Dot(x, y, (float) dot, colour(players, slot), fade));
      if (owners.contains(slot)) {
        // The pane's own player's ship is marked by its shape, a ring round its dot, and not by
        // its colour alone: in a shared pane every person's ship, each in its own colour.
        out.add(
            new DrawList.Disc(
                x, y, (float) (dot + OWN_RING_GAP * scale), false, colour(players, slot), fade));
      }
    }
  }

  /**
   * How much larger than the smallest ship's a ship's mark on the radar is: by the square root of
   * their radii, so that its area follows the size, and at most {@link #LARGEST} times.
   */
  static double shipSize(double radius, double smallest) {
    if (smallest <= 0) {
      return 1;
    }
    return Math.min(LARGEST, Math.sqrt(Math.max(radius, smallest) / smallest));
  }

  /**
   * The round screen the map is drawn on, in the cockpit look (docs/adr/0123, docs/adr/0127): its
   * dark plate, two faint rings of range and a cross through its middle, the sweep with its fading
   * trail, turning once in {@link #TURN} seconds of the match, the rim and the marks round it.
   */
  private static void screen(
      WorldView view, double cx, double cy, double r, double scale, float fade, DrawList out) {
    float x = (float) cx;
    float y = (float) cy;
    out.add(new DrawList.Disc(x, y, (float) r, true, Palette.BACKGROUND, 0.8f * fade));
    for (int ring = 1; ring <= 2; ring++) {
      out.add(new DrawList.Disc(x, y, (float) (r * ring / 3), false, Palette.WHITE, 0.08f * fade));
    }
    Strokes.line(out, (float) (cx - r), y, (float) (cx + r), y, Palette.WHITE, 0.06f * fade);
    Strokes.line(out, x, (float) (cy - r), x, (float) (cy + r), Palette.WHITE, 0.06f * fade);
    double turned = view.tick() * SimConstants.TICK_SECONDS / TURN * 360;
    for (int i = 0; i < TRAIL; i++) {
      // Clockwise, as a radar's sweep turns; the trail behind it fades.
      double a = Math.toRadians(90 - turned + i * 2.5);
      Strokes.line(
          out,
          x,
          y,
          (float) (cx + r * Math.cos(a)),
          (float) (cy + r * Math.sin(a)),
          Palette.MINT,
          (i == 0 ? 0.55f : 0.18f * (1 - i / (float) TRAIL)) * fade);
    }
    out.add(new DrawList.Disc(x, y, (float) r, false, Palette.SOLID, 0.75f * fade));
    for (int t = 0; t < 36; t++) {
      double a = Math.toRadians(t * 10);
      double in = r - (t % 3 == 0 ? 6 : 3) * scale;
      Strokes.line(
          out,
          (float) (cx + in * Math.cos(a)),
          (float) (cy + in * Math.sin(a)),
          (float) (cx + r * Math.cos(a)),
          (float) (cy + r * Math.sin(a)),
          Palette.SOLID,
          (t % 3 == 0 ? 0.7f : 0.35f) * fade);
    }
  }

  private static double clamp(double value, double most) {
    return Math.max(0, Math.min(most, value));
  }

  private static DrawList.Polyline rectangle(
      double x1, double y1, double x2, double y2, Palette colour, float strength) {
    return new DrawList.Polyline(
        new float[] {
          (float) x1,
          (float) y1,
          (float) x2,
          (float) y1,
          (float) x2,
          (float) y2,
          (float) x1,
          (float) y2
        },
        true,
        colour,
        strength);
  }

  /**
   * The nearest ship in play of another team.
   *
   * @return its slot, or -1 when the owner is not in play or has no enemy in play
   */
  static int nearestEnemy(WorldView view, int owner) {
    if (view.status(owner).destroyed()) {
      return -1;
    }
    ShipState own = view.ship(owner);
    int team = view.status(owner).team();
    int nearest = -1;
    double best = Double.MAX_VALUE;
    for (int slot = 0; slot < view.shipCount(); slot++) {
      if (slot == owner || view.status(slot).destroyed() || view.status(slot).team() == team) {
        continue;
      }
      ShipState other = view.ship(slot);
      double distance = Math.hypot(other.x() - own.x(), other.y() - own.y());
      if (distance < best) {
        best = distance;
        nearest = slot;
      }
    }
    return nearest;
  }

  /**
   * Where a target lies seen from the camera: on a level whose edge wraps, the copy across the edge
   * when that is nearer, so that the arrow points the short way (docs/waves/W5/banor.md, B2).
   */
  private static double nearest(double target, double from, double size, boolean wraps) {
    if (!wraps) {
      return target;
    }
    double d = target - from;
    if (d > size / 2) {
      return target - size;
    }
    if (d < -size / 2) {
      return target + size;
    }
    return target;
  }

  /**
   * An arrow just inside the edge of the picture, on the line from its middle toward a ship outside
   * it, pointing at the ship. Nothing when the ship is in the picture.
   */
  private static void arrow(
      double targetX,
      double targetY,
      CameraState camera,
      int width,
      int height,
      Palette colour,
      double scale,
      DrawList out) {
    double sx = camera.screenX(targetX, width);
    double sy = camera.screenY(targetY, height);
    if (sx >= 0 && sx <= width && sy >= 0 && sy <= height) {
      return;
    }
    double cx = width / 2.0;
    double cy = height / 2.0;
    double dx = sx - cx;
    double dy = sy - cy;
    double inset = (MARGIN + ARROW) * scale;
    // How far along the line the inset edge is met.
    double reach =
        Math.min(
            dx == 0 ? Double.MAX_VALUE : (cx - inset) / Math.abs(dx),
            dy == 0 ? Double.MAX_VALUE : (cy - inset) / Math.abs(dy));
    double length = Math.hypot(dx, dy);
    double ux = dx / length;
    double uy = dy / length;
    double tipX = cx + dx * reach + ux * ARROW * scale;
    double tipY = cy + dy * reach + uy * ARROW * scale;
    double baseX = cx + dx * reach;
    double baseY = cy + dy * reach;
    double wing = ARROW * scale * WIDTH / 2;
    out.add(
        new DrawList.Polyline(
            new float[] {
              (float) tipX,
              (float) tipY,
              (float) (baseX - uy * wing),
              (float) (baseY + ux * wing),
              (float) (baseX + uy * wing),
              (float) (baseY - ux * wing)
            },
            true,
            colour,
            1f));
  }
}
