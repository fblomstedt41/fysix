package net.force2dev.fysix2.clientcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.force2dev.fysix2.clientcore.api.DrawList;
import net.force2dev.fysix2.clientcore.api.GamePane;
import net.force2dev.fysix2.clientcore.api.Palette;
import net.force2dev.fysix2.format.api.BodyDef;
import net.force2dev.fysix2.format.api.LevelChecks;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.PadDef;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.format.api.WallDef;
import net.force2dev.fysix2.sim.api.BodyState;
import net.force2dev.fysix2.sim.api.DoorState;
import net.force2dev.fysix2.sim.api.WorldView;

/**
 * What FX_R16.08 asks of the map, said once for the tests, for every kind of thing the map draws
 * (docs/adr/0070, "What the map shows", and the third audit), and asserted of a pane whole: each
 * thing the level and the world have is on the map where it is now, and the map has no such thing
 * more.
 *
 * <ul>
 *   <li><b>The whole level:</b> the field's edge as a frame, in the field's proportions, inside the
 *       pane and filling it one way; each wall of the level as its outline, corner for corner; each
 *       door as a line from its frame end, as far as it is out now.
 *   <li><b>Bodies:</b> each where it is now, at its size, at least three pixels.
 *   <li><b>Orbits:</b> for each body with an orbit, and no other, the circle it follows: round its
 *       fixed centre, or round the body it circles where that body is now.
 *   <li><b>Goals:</b> a ring at each place of a goal still to reach, and nowhere else.
 *   <li><b>The own position:</b> each ship in play as a dot in its colour; each of the pane's own
 *       players larger and ringed, at its ship, in its colour; and no other ship ringed.
 * </ul>
 */
final class MapPicture {

  /** The smallest a body is drawn, in pixels. */
  private static final double LEAST = 3;

  /** The ring round a pane's own player, in pixels. */
  private static final double OWN_RING = 9;

  private MapPicture() {}

  /** Where the map puts the field: left, bottom, and pixels per e, read off its frame. */
  record Fit(double left, double bottom, double scale) {
    double x(double worldX) {
      return left + worldX * scale;
    }

    double y(double worldY) {
      return bottom + worldY * scale;
    }
  }

  /** The map's frame: the one closed outline of four corners in the light colour. */
  static Fit fit(GamePane pane, LevelDef level) {
    List<DrawList.Polyline> frames = new ArrayList<>();
    for (DrawList.Shape shape : pane.scene().shapes()) {
      if (shape instanceof DrawList.Polyline line && line.colour() == Palette.WHITE) {
        frames.add(line);
      }
    }
    assertEquals(1, frames.size(), "one frame of the field");
    DrawList.Polyline line = frames.get(0);
    assertTrue(line.closed() && line.size() == 4, "the frame is the field's four corners");
    double left = Math.min(line.x(0), line.x(2));
    double right = Math.max(line.x(0), line.x(2));
    double bottom = Math.min(line.y(0), line.y(2));
    double top = Math.max(line.y(0), line.y(2));
    assertEquals(
        level.width() / level.height(),
        (right - left) / (top - bottom),
        0.01,
        "the frame has the field's proportions");
    assertTrue(
        left >= 0 && right <= pane.width() && bottom >= 0 && top <= pane.height(),
        "the whole field is in the pane");
    assertTrue(
        right - left > pane.width() * 0.8 || top - bottom > pane.height() * 0.8,
        "and fills it one way");
    return new Fit(left, bottom, (right - left) / level.width());
  }

  private static String at(double x, double y) {
    return String.format(Locale.ROOT, "(%.0f, %.0f)", x, y);
  }

  /** How many shapes of the scene are discs of a kind, and whether one of them is this one. */
  private static int discs(
      GamePane pane, boolean filled, Palette colour, double x, double y, double radius) {
    int same = 0;
    for (DrawList.Shape shape : pane.scene().shapes()) {
      if (shape instanceof DrawList.Disc d
          && d.filled() == filled
          && d.colour() == colour
          && Math.abs(d.x() - x) < 1.5
          && Math.abs(d.y() - y) < 1.5
          && Math.abs(d.radius() - radius) < 1.5) {
        same++;
      }
    }
    return same;
  }

  private static long count(GamePane pane, java.util.function.Predicate<DrawList.Shape> kind) {
    return pane.scene().shapes().stream().filter(kind).count();
  }

  /**
   * Asserts the map whole.
   *
   * @param map the pane, while one of its players holds the map key
   * @param level the level played
   * @param view the world as the pane was made from it
   * @param goals the places of the goals still to reach; none in a match that is no mission
   * @param owners the slots of the pane's own players
   * @param colours each slot's colour, for the players' slots; a computer ship beyond them is
   *     looked for in any colour
   * @param when for a failure's message
   * @return where the map puts the field
   */
  static Fit assertShows(
      GamePane map,
      LevelDef level,
      WorldView view,
      List<GoalPicture.Place> goals,
      List<Integer> owners,
      List<Palette> colours,
      String when) {
    Fit fit = fit(map, level);
    // Only the displays' backdrops (docs/adr/0103): no radar over the map.
    assertTrue(
        map.overlay().shapes().stream()
            .allMatch(shape -> shape instanceof net.force2dev.fysix2.clientcore.api.DrawList.Panel),
        "no radar over the map " + when);
    assertTrue(map.rings().isEmpty(), "the map is not bent by explosions " + when);

    // The walls of the level, each as its own outline, and no other outline.
    int walls = 0;
    for (WallDef wall : level.walls()) {
      if (wall.id().startsWith(LevelChecks.EDGE_WALL_PREFIX)) {
        continue;
      }
      walls++;
      List<Point> points = wall.points();
      boolean found = false;
      for (DrawList.Shape shape : map.scene().shapes()) {
        if (shape instanceof DrawList.Polyline line
            && line.closed()
            && line.colour() == Palette.SOLID
            && line.size() == points.size()) {
          boolean same = true;
          for (int i = 0; i < points.size(); i++) {
            same &=
                Math.abs(line.x(i) - fit.x(points.get(i).x())) < 1.5
                    && Math.abs(line.y(i) - fit.y(points.get(i).y())) < 1.5;
          }
          found |= same;
        }
      }
      assertTrue(found, "the wall " + wall.id() + " corner for corner " + when);
    }
    // The pads, each a slab of wall: its top where the pad is, as wide as the pad.
    for (PadDef pad : level.pads()) {
      boolean found = false;
      for (DrawList.Shape shape : map.scene().shapes()) {
        if (shape instanceof DrawList.Polyline line
            && line.closed()
            && line.colour() == Palette.SOLID
            && line.size() == 4) {
          // Two corners at the top's two ends, and the other two under them.
          int left = 0;
          int right = 0;
          int top = 0;
          int under = 0;
          for (int i = 0; i < 4; i++) {
            left += Math.abs(line.x(i) - fit.x(pad.x() - pad.width() / 2)) < 1.5 ? 1 : 0;
            right += Math.abs(line.x(i) - fit.x(pad.x() + pad.width() / 2)) < 1.5 ? 1 : 0;
            top += Math.abs(line.y(i) - fit.y(pad.y())) < 1.5 ? 1 : 0;
            under += line.y(i) < fit.y(pad.y()) + 1.5 ? 1 : 0;
          }
          found |= left == 2 && right == 2 && top >= 2 && under == 4;
        }
      }
      assertTrue(found, "the pad " + pad.id() + " as a slab under " + at(pad.x(), pad.y()) + when);
    }
    assertEquals(
        walls + level.pads().size(),
        count(
            map,
            s -> s instanceof DrawList.Polyline l && l.closed() && l.colour() == Palette.SOLID),
        "the walls and the pads on the map " + when);

    // The doors, each as far out of its frame as it is now.
    assertEquals(level.doors().size(), view.doorCount());
    for (int d = 0; d < view.doorCount(); d++) {
      DoorState door = view.door(d);
      double endX = door.x() + (door.toX() - door.x()) * door.out();
      double endY = door.y() + (door.toY() - door.y()) * door.out();
      boolean found = false;
      for (DrawList.Shape shape : map.scene().shapes()) {
        found |=
            shape instanceof DrawList.Polyline line
                && !line.closed()
                && line.colour() == Palette.SOLID
                && line.size() == 2
                && Math.abs(line.x(0) - fit.x(door.x())) < 1.5
                && Math.abs(line.y(0) - fit.y(door.y())) < 1.5
                && Math.abs(line.x(1) - fit.x(endX)) < 1.5
                && Math.abs(line.y(1) - fit.y(endY)) < 1.5;
      }
      assertTrue(
          found,
          "the door "
              + door.id()
              + " from its frame end "
              + at(door.x(), door.y())
              + " to "
              + at(endX, endY)
              + ", "
              + door.out()
              + " out, "
              + when);
    }
    assertEquals(
        view.doorCount(),
        count(
            map,
            s -> s instanceof DrawList.Polyline l && !l.closed() && l.colour() == Palette.SOLID),
        "the doors on the map " + when);

    // The bodies where they are now, and the orbit of each that has one.
    assertEquals(level.bodies().size(), view.bodyCount());
    int orbits = 0;
    for (int b = 0; b < view.bodyCount(); b++) {
      BodyState body = view.body(b);
      BodyDef def =
          level.bodies().stream().filter(l -> l.id().equals(body.id())).findFirst().orElseThrow();
      assertTrue(
          discs(
                  map,
                  true,
                  Palette.SOLID,
                  fit.x(body.x()),
                  fit.y(body.y()),
                  Math.max(LEAST, body.radius() * fit.scale()))
              >= 1,
          "the body " + body.id() + " where it is now, " + at(body.x(), body.y()) + ", " + when);
      if (def.orbit() == null) {
        continue;
      }
      orbits++;
      double cx = def.orbit().centerX();
      double cy = def.orbit().centerY();
      String around = def.orbit().around();
      if (around != null && !around.isEmpty()) {
        BodyState centre = null;
        for (int a = 0; a < view.bodyCount(); a++) {
          centre = view.body(a).id().equals(around) ? view.body(a) : centre;
        }
        assertTrue(centre != null, "the level has the body " + around);
        cx = centre.x();
        cy = centre.y();
      }
      assertTrue(
          discs(map, false, Palette.WHITE, fit.x(cx), fit.y(cy), def.orbit().radius() * fit.scale())
              >= 1,
          "the orbit of "
              + body.id()
              + " round "
              + (around == null || around.isEmpty() ? "its fixed centre" : around + " as it is now")
              + ", "
              + at(cx, cy)
              + ", "
              + when);
      // The body is on the circle drawn for it.
      assertEquals(
          def.orbit().radius(),
          Math.hypot(body.x() - cx, body.y() - cy),
          1,
          body.id() + " is on its orbit");
    }
    assertEquals(
        view.bodyCount(),
        count(map, s -> s instanceof DrawList.Disc d && d.filled() && d.colour() == Palette.SOLID),
        "the bodies on the map " + when);
    assertEquals(
        orbits,
        count(map, s -> s instanceof DrawList.Disc d && !d.filled() && d.colour() == Palette.WHITE),
        "the orbits on the map " + when);

    // The goals still to reach.
    GoalPicture.assertRingedOnTheMap(map, fit, goals, when);

    // The ships in play, and the pane's own players ringed.
    int own = 0;
    for (int slot = 0; slot < view.shipCount(); slot++) {
      if (view.status(slot).destroyed()) {
        continue;
      }
      double x = fit.x(view.ship(slot).x());
      double y = fit.y(view.ship(slot).y());
      Palette colour = slot < colours.size() ? colours.get(slot) : null;
      boolean owner = owners.contains(slot);
      own += owner ? 1 : 0;
      boolean dot = false;
      int ringed = 0;
      for (DrawList.Shape shape : map.scene().shapes()) {
        dot |=
            shape instanceof DrawList.Dot d
                && (colour == null || d.colour() == colour)
                && Math.abs(d.x() - x) < 1.5
                && Math.abs(d.y() - y) < 1.5
                && Math.abs(d.size() - (owner ? 2 * LEAST : LEAST)) < 0.01;
        ringed +=
            shape instanceof DrawList.Disc d
                    && !d.filled()
                    && Math.abs(d.radius() - OWN_RING) < 0.01
                    && Math.abs(d.x() - x) < 1.5
                    && Math.abs(d.y() - y) < 1.5
                    && (colour == null || d.colour() == colour)
                ? 1
                : 0;
      }
      String who =
          "the ship of slot " + slot + " at " + at(view.ship(slot).x(), view.ship(slot).y());
      assertTrue(dot, who + " as a dot in its colour " + colour + ", " + when);
      assertEquals(
          owner ? 1 : 0,
          ringed,
          who
              + (owner ? " is the pane's own, ringed in " + colour : " is not ringed")
              + ", "
              + when);
    }
    assertEquals(
        own,
        count(
            map,
            s ->
                s instanceof DrawList.Disc d
                    && !d.filled()
                    && Math.abs(d.radius() - OWN_RING) < 0.01),
        "one ring for each of the pane's own players in play, and no other, " + when);
    return fit;
  }
}
