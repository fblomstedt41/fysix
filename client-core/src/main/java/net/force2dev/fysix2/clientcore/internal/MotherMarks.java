package net.force2dev.fysix2.clientcore.internal;

import java.util.List;
import java.util.function.IntFunction;
import net.force2dev.fysix2.clientcore.api.DrawList;
import net.force2dev.fysix2.clientcore.api.Palette;
import net.force2dev.fysix2.format.api.MotherShipDef;
import net.force2dev.fysix2.format.api.PartDef;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.format.api.ShipDef;
import net.force2dev.fysix2.sim.api.Crew;
import net.force2dev.fysix2.sim.api.MotherShipState;
import net.force2dev.fysix2.sim.api.ShipState;
import net.force2dev.fysix2.sim.api.WorldView;

/**
 * How a mother ship is shown (FX_R03.12, docs/adr/0084): in the picture, its outline and each part
 * by its kind, a lost part as a faint cross, and its shield as a faint ring while it has any; on
 * the display, its parts and their state while it is near; and on the radar, one large mark.
 */
final class MotherMarks {

  /** How faint a lost part is drawn. */
  private static final float LOST = 0.3f;

  /** How long a turret's barrel is, in its radii. */
  private static final double BARREL = 1.8;

  /** The fewest pixels a part's circle is drawn across, at the reference height. */
  private static final double SMALLEST_PART = 2;

  /** The fewest pixels a mother ship's mark on the radar has across, at the reference height. */
  private static final double RADAR_MARK = 5;

  private MotherMarks() {}

  /** How far beyond a crewed mother ship's radius its gunner's aim is drawn, in e. */
  private static final double AIM_REACH = 120;

  /**
   * Adds the mother ships to a pane's scene in play, in the computer's colour: the outline of its
   * class, and its parts. A mother ship with players aboard (FX_R03.13, docs/adr/0117) has its
   * outline in the colour of the player at its helm, or else at its guns, and its gunner's aim as a
   * faint line from its centre past its rim, in the gunner's colour.
   *
   * @param view the world
   * @param classes the classes of the computer's ships, which hold the mother ships'
   * @param colourOf the colour of a player's slot
   */
  static void add(
      WorldView view,
      List<ShipDef> classes,
      IntFunction<Palette> colourOf,
      CameraState camera,
      int width,
      int height,
      DrawList out) {
    double scale = Camera.screenScale(height);
    for (MotherShipState mother : view.motherShips()) {
      if (mother.destroyed()) {
        continue;
      }
      ShipDef ship = classOf(mother.ship(), classes);
      int crew = mother.helm() != Crew.NONE ? mother.helm() : mother.gunner();
      Palette colour = crew != Crew.NONE ? colourOf.apply(crew) : Palette.RED;
      if (ship != null) {
        out.add(
            outline(
                ship.shape(),
                mother.x(),
                mother.y(),
                mother.heading(),
                colour,
                camera,
                width,
                height));
      }
      if (mother.gunner() != Crew.NONE && !Double.isNaN(mother.aim())) {
        double reach = mother.radius() + AIM_REACH;
        out.add(
            new DrawList.Polyline(
                new float[] {
                  camera.screenX(mother.x(), width),
                  camera.screenY(mother.y(), height),
                  camera.screenX(mother.x() + Math.cos(mother.aim()) * reach, width),
                  camera.screenY(mother.y() + Math.sin(mother.aim()) * reach, height)
                },
                false,
                colourOf.apply(mother.gunner()),
                0.5f));
      }
      if (mother.shield() > 0) {
        float alpha = (float) (0.15 + 0.35 * mother.shield() / Math.max(1, mother.fullShield()));
        out.add(
            new DrawList.Disc(
                camera.screenX(mother.x(), width),
                camera.screenY(mother.y(), height),
                (float) (mother.radius() * 1.08 * camera.zoom()),
                false,
                Palette.WHITE,
                alpha));
      }
      for (MotherShipState.Part part : mother.parts()) {
        addPart(part, mother.heading(), camera, width, height, scale, out);
      }
    }
  }

  private static ShipDef classOf(String id, List<ShipDef> classes) {
    for (ShipDef ship : classes) {
      if (ship.id().equals(id) && ship.mother() != null) {
        return ship;
      }
    }
    return null;
  }

  private static DrawList.Polyline outline(
      List<Point> shape,
      double x,
      double y,
      double heading,
      Palette colour,
      CameraState camera,
      int width,
      int height) {
    double cos = Math.cos(heading);
    double sin = Math.sin(heading);
    float[] xy = new float[shape.size() * 2];
    for (int i = 0; i < shape.size(); i++) {
      Point p = shape.get(i);
      xy[i * 2] = camera.screenX(x + p.x() * cos - p.y() * sin, width);
      xy[i * 2 + 1] = camera.screenY(y + p.x() * sin + p.y() * cos, height);
    }
    return new DrawList.Polyline(xy, true, colour, 1f);
  }

  /**
   * A part by its kind: a hull section a faint ring; a turret a ring with its barrel; the shield
   * generator two rings; the engine a ring with a flame toward the stern; the core a filled disc;
   * the hangar a ring with its door. A lost part is a faint ring with a cross.
   */
  private static void addPart(
      MotherShipState.Part part,
      double heading,
      CameraState camera,
      int width,
      int height,
      double scale,
      DrawList out) {
    float x = camera.screenX(part.x(), width);
    float y = camera.screenY(part.y(), height);
    float r = (float) Math.max(SMALLEST_PART * scale, part.radius() * camera.zoom());
    if (part.destroyed()) {
      out.add(new DrawList.Disc(x, y, r, false, Palette.RED, LOST));
      out.add(
          new DrawList.Polyline(
              new float[] {x - r, y - r, x + r, y + r}, false, Palette.RED, LOST));
      out.add(
          new DrawList.Polyline(
              new float[] {x - r, y + r, x + r, y - r}, false, Palette.RED, LOST));
      return;
    }
    // What is left of its hull shows as how bright it is.
    float whole = (float) (0.45 + 0.55 * part.hull() / Math.max(1, part.fullHull()));
    switch (part.kind()) {
      case PartDef.HULL -> out.add(new DrawList.Disc(x, y, r, false, Palette.RED, 0.5f * whole));
      case PartDef.TURRET -> {
        out.add(new DrawList.Disc(x, y, r, false, Palette.RED, whole));
        float barrel = (float) (r * BARREL);
        out.add(
            new DrawList.Polyline(
                new float[] {
                  x,
                  y,
                  x + (float) Math.cos(part.barrel()) * barrel,
                  y + (float) Math.sin(part.barrel()) * barrel
                },
                false,
                Palette.RED,
                whole));
      }
      case PartDef.SHIELD -> {
        out.add(new DrawList.Disc(x, y, r, false, Palette.WHITE, whole));
        out.add(new DrawList.Disc(x, y, r * 0.6f, false, Palette.WHITE, whole));
      }
      case PartDef.ENGINE -> {
        out.add(new DrawList.Disc(x, y, r, false, Palette.RED, whole));
        out.add(
            new DrawList.Polyline(
                new float[] {
                  x - (float) Math.cos(heading) * r,
                  y - (float) Math.sin(heading) * r,
                  x - (float) Math.cos(heading) * r * 1.8f,
                  y - (float) Math.sin(heading) * r * 1.8f
                },
                false,
                Palette.YELLOW,
                whole));
      }
      case PartDef.CORE -> out.add(new DrawList.Disc(x, y, r, true, Palette.RED, 0.8f * whole));
      default -> {
        // The hangar: a ring with a bar across, its door.
        out.add(new DrawList.Disc(x, y, r, false, Palette.RED, whole));
        out.add(
            new DrawList.Polyline(
                new float[] {x - r * 0.6f, y, x + r * 0.6f, y}, false, Palette.RED, whole));
      }
    }
  }

  /**
   * The display's lines for the mother ships near a ship (FX_R03.12): within the camera's fighting
   * distance of its nearest part, each standing one's shield, or that its generator is lost; what
   * is left of its core and its engine; and its turrets and hull sections standing and the fighters
   * its hangar has left.
   *
   * @param ship the ship whose display it is
   * @param reach the fighting distance
   * @param lines the display's lines, to which these are added
   */
  static void display(
      WorldView view, ShipState ship, double reach, Texts texts, List<String> lines) {
    for (MotherShipState mother : view.motherShips()) {
      if (mother.destroyed() || !near(mother, ship, reach)) {
        continue;
      }
      // Three short lines, so that they fit a display in the screen's right corner too.
      lines.add(
          texts.format(
              "hud.motherShip",
              name(mother.id()),
              standing(mother, PartDef.SHIELD) > 0
                  ? Texts.number(mother.shield(), 0)
                  : texts.get("hud.shieldDown")));
      lines.add(
          texts.format(
              "hud.motherCore", percent(mother, PartDef.CORE), percent(mother, PartDef.ENGINE)));
      lines.add(
          texts.format(
              "hud.motherParts",
              standing(mother, PartDef.TURRET),
              count(mother, PartDef.TURRET),
              standing(mother, PartDef.HULL),
              count(mother, PartDef.HULL),
              mother.fightersLeft()));
    }
  }

  /** A mother ship's name as the display shows it: the level's name, as it is. */
  private static String name(String id) {
    return id;
  }

  private static boolean near(MotherShipState mother, ShipState ship, double reach) {
    for (MotherShipState.Part part : mother.parts()) {
      if (!part.destroyed()
          && Math.hypot(part.x() - ship.x(), part.y() - ship.y()) - part.radius() <= reach) {
        return true;
      }
    }
    return false;
  }

  /**
   * What is left of the hull of a mother ship's parts of a kind, in percent; 0 when all are lost.
   */
  private static String percent(MotherShipState mother, String kind) {
    double left = 0;
    double whole = 0;
    for (MotherShipState.Part part : mother.parts()) {
      if (part.kind().equals(kind)) {
        left += part.hull();
        whole += part.fullHull();
      }
    }
    return Texts.number(whole > 0 ? 100 * left / whole : 0, 0);
  }

  private static int standing(MotherShipState mother, String kind) {
    int n = 0;
    for (MotherShipState.Part part : mother.parts()) {
      n += part.kind().equals(kind) && !part.destroyed() ? 1 : 0;
    }
    return n;
  }

  private static int count(MotherShipState mother, String kind) {
    int n = 0;
    for (MotherShipState.Part part : mother.parts()) {
      n += part.kind().equals(kind) ? 1 : 0;
    }
    return n;
  }

  /**
   * Adds the mother ships to the radar: one large mark each, a ring of its size, at least a few
   * pixels across, in the computer's colour.
   *
   * @param x0 where the field's left edge lies on the screen
   * @param y0 where its bottom lies
   * @param k pixels per e
   */
  static void radar(
      WorldView view, double x0, double y0, double k, double scale, float fade, DrawList out) {
    for (MotherShipState mother : view.motherShips()) {
      if (mother.destroyed()) {
        continue;
      }
      float x = (float) (x0 + mother.x() * k);
      float y = (float) (y0 + mother.y() * k);
      float r = (float) Math.max(RADAR_MARK * scale, mother.radius() * k);
      out.add(new DrawList.Disc(x, y, r, true, Palette.RED, 0.6f * fade));
      out.add(new DrawList.Disc(x, y, r, false, Palette.RED, 0.95f * fade));
    }
  }

  /**
   * Adds a level's mother ships to the editor's canvas, where nothing runs: its class's outline
   * where the level places it, with its parts as rings, or a ring with an arrow when its class is
   * not one of the game's.
   */
  static void addPlaced(
      List<MotherShipDef> motherShips,
      List<ShipDef> classes,
      CameraState camera,
      int width,
      int height,
      DrawList out) {
    for (MotherShipDef mother : motherShips) {
      double heading = Math.toRadians(mother.headingDegrees());
      ShipDef ship = classOf(mother.ship(), classes);
      float x = camera.screenX(mother.x(), width);
      float y = camera.screenY(mother.y(), height);
      if (ship == null) {
        float r = (float) Math.max(6, 60 * camera.zoom());
        out.add(new DrawList.Disc(x, y, r, false, Palette.RED, 0.8f));
        out.add(
            new DrawList.Polyline(
                new float[] {
                  x, y, x + (float) Math.cos(heading) * r, y + (float) Math.sin(heading) * r
                },
                false,
                Palette.RED,
                0.8f));
        continue;
      }
      out.add(
          outline(
              ship.shape(), mother.x(), mother.y(), heading, Palette.RED, camera, width, height));
      double cos = Math.cos(heading);
      double sin = Math.sin(heading);
      for (PartDef part : ship.mother().parts()) {
        out.add(
            new DrawList.Disc(
                camera.screenX(mother.x() + part.x() * cos - part.y() * sin, width),
                camera.screenY(mother.y() + part.x() * sin + part.y() * cos, height),
                (float) Math.max(1, part.radius() * camera.zoom()),
                PartDef.CORE.equals(part.kind()),
                Palette.RED,
                0.6f));
      }
    }
  }
}
