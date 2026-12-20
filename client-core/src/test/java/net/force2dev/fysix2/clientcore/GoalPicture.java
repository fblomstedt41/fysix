package net.force2dev.fysix2.clientcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.fail;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.force2dev.fysix2.clientcore.api.DrawList;
import net.force2dev.fysix2.clientcore.api.GamePane;
import net.force2dev.fysix2.clientcore.api.HudBlock;
import net.force2dev.fysix2.clientcore.api.Palette;
import net.force2dev.fysix2.format.api.GateDef;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.MissionDef;
import net.force2dev.fysix2.format.api.PadDef;
import net.force2dev.fysix2.format.api.PickupDef;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.format.api.ZoneDef;
import net.force2dev.fysix2.sim.api.GoalStatus;
import net.force2dev.fysix2.sim.api.WorldView;

/**
 * What FX_R10.08 asks of the screen, said once for the tests, for every kind of goal the mission
 * format has and every state a goal can be in (docs/adr/0067, the third audit); and the readers
 * that take the same off a pane: the goals the display lists, the rings in the world, the dots on
 * the radar and the rings on the map.
 *
 * <p>The table the model is written from:
 *
 * <ul>
 *   <li><b>Listed:</b> each goal the player is shown, in the mission's order, and none that is
 *       hidden. Pending, a required goal is {@code [ ] text} and an optional one {@code ( ) text
 *       (valfritt)}, with {@code (amount/needed)} after the text of a goal that is counted; reached
 *       it is {@code [x] text: klart}; failed it is {@code [!] text: misslyckades}.
 *   <li><b>Marked</b>, while the goal is shown and pending, and not otherwise: for reach and hold
 *       the place (the middle of a zone, a gate, a pad); for collect each pickup still lying, and
 *       the place to bring them to when it has one; for destroy and protect each object named,
 *       where it is now and while it is there, and for destroy each ship in play of its group; for
 *       deliver each cargo named, where it is now, and the place to leave it at; for aerobatics the
 *       body to fly round and the body to sling round, where they are now. Survive and unseen have
 *       no place and no mark.
 * </ul>
 */
final class GoalPicture {

  /** A place in the world, in e. */
  record Place(double x, double y) {
    @Override
    public String toString() {
      return String.format(Locale.ROOT, "(%.0f, %.0f)", x, y);
    }
  }

  private GoalPicture() {}

  // ---- The model

  /** The lines the display lists the goals with. */
  static List<String> displayLines(MissionDef mission, List<GoalStatus> status) {
    List<String> lines = new ArrayList<>();
    for (int g = 0; g < mission.goals().size(); g++) {
      GoalStatus goal = status.get(g);
      MissionDef.Goal def = mission.goals().get(g);
      if (!goal.shown()) {
        continue;
      }
      String counted =
          goal.needed() > 0
              ? String.format(
                  Locale.ROOT, "%s (%.0f/%.0f)", def.text(), goal.amount(), goal.needed())
              : def.text();
      lines.add(
          switch (goal.state()) {
            case DONE -> "[x] " + def.text() + ": klart";
            case FAILED -> "[!] " + def.text() + ": misslyckades";
            case PENDING -> def.required() ? "[ ] " + counted : "( ) " + counted + " (valfritt)";
          });
    }
    return lines;
  }

  /**
   * The goals the goal box shows (docs/adr/0130), as {@link DrawnDisplay#goals} reads them: each
   * goal shown, its mark for its state, its whole text, and its count while it is pending.
   */
  static List<String> boxLines(MissionDef mission, List<GoalStatus> status) {
    List<String> lines = new ArrayList<>();
    for (int g = 0; g < mission.goals().size(); g++) {
      GoalStatus goal = status.get(g);
      MissionDef.Goal def = mission.goals().get(g);
      if (!goal.shown()) {
        continue;
      }
      String counted =
          goal.needed() > 0
              ? String.format(
                  Locale.ROOT, "%s (%.0f/%.0f)", def.text(), goal.amount(), goal.needed())
              : def.text();
      lines.add(
          switch (goal.state()) {
            case DONE -> "[x] " + def.text();
            case FAILED -> "[!] " + def.text();
            case PENDING -> (def.required() ? "[ ] " : "( ) ") + counted;
          });
    }
    return lines;
  }

  /** The lines the results list the goals with: each goal shown, reached, failed or neither. */
  static List<String> resultLines(MissionDef mission, List<GoalStatus> status) {
    List<String> lines = new ArrayList<>();
    for (int g = 0; g < mission.goals().size(); g++) {
      GoalStatus goal = status.get(g);
      String text = mission.goals().get(g).text();
      if (!goal.shown()) {
        continue;
      }
      lines.add(
          switch (goal.state()) {
            case DONE -> "[x] " + text + ": klart";
            case FAILED -> "[!] " + text + ": misslyckades";
            case PENDING -> "[ ] " + text;
          });
    }
    return lines;
  }

  /**
   * The lines as a display with too little room for them lists them (docs/adr/0070, the list's
   * fit): the first of them, and a last line that says how many more there are. Whether the room
   * was too little is read off the display's own last line.
   */
  static List<String> fitted(List<String> lines, List<String> listed) {
    if (listed.isEmpty() || !listed.get(listed.size() - 1).matches("\\(\\d+ mål till\\)")) {
      return lines;
    }
    int shown = Math.min(listed.size() - 1, lines.size());
    List<String> fitted = new ArrayList<>(lines.subList(0, shown));
    fitted.add("(" + (lines.size() - shown) + " mål till)");
    return fitted;
  }

  /** The places marked: those of the goals shown and still pending. */
  static List<Place> marks(MissionDef mission, LevelDef level, WorldView view) {
    List<Place> marks = new ArrayList<>();
    for (int g = 0; g < mission.goals().size(); g++) {
      GoalStatus goal = view.mission().goals().get(g);
      if (goal.shown() && goal.state() == GoalStatus.State.PENDING) {
        marks.addAll(places(mission.goals().get(g), level, view));
      }
    }
    return marks;
  }

  /** The places of one goal, whatever its state. */
  static List<Place> places(MissionDef.Goal goal, LevelDef level, WorldView view) {
    List<Place> places = new ArrayList<>();
    switch (goal.type()) {
      case MissionDef.Goal.REACH, MissionDef.Goal.HOLD -> place(goal.place(), level, places);
      case MissionDef.Goal.COLLECT -> {
        for (PickupDef pickup : view.pickups()) {
          places.add(new Place(pickup.x(), pickup.y()));
        }
        place(goal.place(), level, places);
      }
      case MissionDef.Goal.DESTROY, MissionDef.Goal.PROTECT -> {
        for (String name : goal.objects()) {
          object(name, view, places);
        }
        for (int s = 0; s < view.shipCount() && !goal.group().isEmpty(); s++) {
          if (view.enemy(s) != null
              && view.enemy(s).group().equals(goal.group())
              && !view.status(s).destroyed()) {
            places.add(new Place(view.ship(s).x(), view.ship(s).y()));
          }
        }
      }
      case MissionDef.Goal.DELIVER -> {
        for (String name : goal.objects()) {
          object(name, view, places);
        }
        place(goal.place(), level, places);
      }
      case MissionDef.Goal.AEROBATICS -> {
        for (int b = 0; b < view.bodyCount(); b++) {
          String id = view.body(b).id();
          if (id.equals(goal.body()) || id.equals(goal.sling())) {
            places.add(new Place(view.body(b).x(), view.body(b).y()));
          }
        }
      }
      case MissionDef.Goal.SURVIVE, MissionDef.Goal.UNSEEN -> {
        // No place.
      }
      default -> fail("a kind of goal the table does not have: " + goal.type());
    }
    return places;
  }

  private static void place(String name, LevelDef level, List<Place> places) {
    for (ZoneDef zone : level.zones()) {
      if (zone.id().equals(name)) {
        double x = 0;
        double y = 0;
        for (Point corner : zone.points()) {
          x += corner.x() / zone.points().size();
          y += corner.y() / zone.points().size();
        }
        places.add(new Place(x, y));
      }
    }
    for (GateDef gate : level.gates()) {
      if (gate.id().equals(name)) {
        places.add(new Place(gate.x(), gate.y()));
      }
    }
    for (PadDef pad : level.pads()) {
      if (pad.id().equals(name)) {
        places.add(new Place(pad.x(), pad.y()));
      }
    }
  }

  /** A loose object, container, turret or cargo of the name, or a computer ship in play. */
  private static void object(String name, WorldView view, List<Place> places) {
    for (int f = 0; f < view.freeBodyCount(); f++) {
      if (view.freeBody(f).id().equals(name)) {
        places.add(new Place(view.freeBody(f).x(), view.freeBody(f).y()));
        return;
      }
    }
    for (int s = 0; s < view.shipCount(); s++) {
      if (view.enemy(s) != null && view.enemy(s).id().equals(name) && !view.status(s).destroyed()) {
        places.add(new Place(view.ship(s).x(), view.ship(s).y()));
        return;
      }
    }
  }

  // ---- The readers

  /** The goals as the display lists them: its lines that begin with a goal's mark. */
  static List<String> listed(GamePane pane) {
    List<String> lines = new ArrayList<>();
    for (HudBlock block : pane.hud()) {
      for (String line : block.lines()) {
        if (line.startsWith("[ ] ")
            || line.startsWith("( ) ")
            || line.startsWith("[x] ")
            || line.startsWith("[!] ")
            || line.matches("\\(\\d+ mål till\\)")) {
          lines.add(line);
        }
      }
    }
    return lines;
  }

  /** The rings of the goals' colour in the world's picture. */
  private static List<DrawList.Disc> rings(GamePane pane) {
    List<DrawList.Disc> rings = new ArrayList<>();
    for (DrawList.Shape shape : pane.scene().shapes()) {
      if (shape instanceof DrawList.Disc d && !d.filled() && d.colour() == Palette.YELLOW) {
        rings.add(d);
      }
    }
    return rings;
  }

  /**
   * The radar's two outlines in the light colour, the field's first and then the part of the world
   * the pane shows: left, bottom, right and top of each, in pixels.
   */
  private static double[][] radarOutlines(GamePane pane, String when) {
    List<double[]> outlines = new ArrayList<>();
    for (DrawList.Shape shape : pane.overlay().shapes()) {
      if (shape instanceof DrawList.Polyline line
          && line.closed()
          && line.colour() == Palette.WHITE
          && line.size() == 4) {
        outlines.add(
            new double[] {
              Math.min(line.x(0), line.x(2)),
              Math.min(line.y(0), line.y(2)),
              Math.max(line.x(0), line.x(2)),
              Math.max(line.y(0), line.y(2))
            });
      }
    }
    assertEquals(2, outlines.size(), "the radar's frame of the field and of the view " + when);
    return outlines.toArray(new double[0][]);
  }

  /**
   * Asserts that the world's picture rings exactly these places, each with a ring 40 e wide in the
   * goals' colour. Where the picture looks and at what scale is read off the radar, which frames
   * the part of the world the pane shows; the picture may be shaken as a whole, a little, by an
   * explosion.
   */
  static void assertRingedInTheWorld(
      GamePane pane, WorldView view, List<Place> places, String when) {
    double[][] radar = radarOutlines(pane, when);
    double perE = (radar[0][2] - radar[0][0]) / view.width();
    double seenWide = (radar[1][2] - radar[1][0]) / perE;
    double seenHigh = (radar[1][3] - radar[1][1]) / perE;
    // A view wider or higher than the field is framed on the radar only as far as the field goes,
    // one way; the other way gives the scale.
    double zoom = Math.min(pane.width() / seenWide, pane.height() / seenHigh);
    double middleX = ((radar[1][0] + radar[1][2]) / 2 - radar[0][0]) / perE;
    double middleY = ((radar[1][1] + radar[1][3]) / 2 - radar[0][1]) / perE;
    List<DrawList.Disc> rings = new ArrayList<>();
    for (DrawList.Disc ring : rings(pane)) {
      // Another thing of the colour, a star's rim, is not of a goal's size.
      if (Math.abs(ring.radius() - 40 * zoom) < Math.max(1, 0.8 * zoom)) {
        rings.add(ring);
      }
    }
    String closest = "no ring";
    for (int shaken = 0; shaken < Math.max(1, rings.size()); shaken++) {
      // The shake, if any, is how far some one ring lies from the first place.
      double shakeX = 0;
      double shakeY = 0;
      if (!rings.isEmpty() && !places.isEmpty()) {
        shakeX =
            rings.get(shaken).x() - (pane.width() / 2.0 + (places.get(0).x() - middleX) * zoom);
        shakeY =
            rings.get(shaken).y() - (pane.height() / 2.0 + (places.get(0).y() - middleY) * zoom);
      }
      if (Math.hypot(shakeX, shakeY) > 40) {
        continue;
      }
      List<Place> ringed = new ArrayList<>();
      for (DrawList.Disc ring : rings) {
        ringed.add(
            new Place(
                middleX + (ring.x() - shakeX - pane.width() / 2.0) / zoom,
                middleY + (ring.y() - shakeY - pane.height() / 2.0) / zoom));
      }
      // The radar gives the picture's middle to a tenth of a pixel of its own.
      String differs = difference(places, ringed, 3 / zoom + 0.1 / perE);
      if (differs.isEmpty()) {
        return;
      }
      closest = differs;
    }
    if (rings.isEmpty() && places.isEmpty()) {
      return;
    }
    fail("the rings in the world " + when + " are not at the goals' places: " + closest);
  }

  /**
   * Asserts that the radar dots exactly these places. The radar is a map of the field, fitted by
   * its frame; a goal's dot has the goals' colour.
   */
  static void assertDottedOnTheRadar(
      GamePane pane, WorldView view, List<Place> places, String when) {
    double[] field = radarOutlines(pane, when)[0];
    double scale = (field[2] - field[0]) / view.width();
    List<Place> dotted = new ArrayList<>();
    for (DrawList.Shape mark : pane.overlay().shapes()) {
      if (mark instanceof DrawList.Dot dot && dot.colour() == Palette.YELLOW) {
        dotted.add(new Place((dot.x() - field[0]) / scale, (dot.y() - field[1]) / scale));
      }
    }
    assertEquals("", difference(places, dotted, 1 / scale), "the dots on the radar " + when);
  }

  /** Asserts that the map rings exactly these places: a goal's ring there is 7 pixels. */
  static void assertRingedOnTheMap(
      GamePane map, MapPicture.Fit fit, List<Place> places, String when) {
    List<Place> ringed = new ArrayList<>();
    for (DrawList.Disc ring : rings(map)) {
      if (Math.abs(ring.radius() - 7) < 0.01) {
        ringed.add(
            new Place(
                (ring.x() - fit.left()) / fit.scale(), (ring.y() - fit.bottom()) / fit.scale()));
      }
    }
    assertEquals("", difference(places, ringed, 1.5 / fit.scale()), "the rings on the map " + when);
  }

  /**
   * How two sets of places differ, a place counted once however many times it is named: empty when
   * each place of the one has a place of the other within the distance.
   */
  static String difference(List<Place> wanted, List<Place> found, double within) {
    List<Place> missing = new ArrayList<>();
    for (Place place : wanted) {
      if (found.stream()
          .noneMatch(f -> Math.hypot(f.x() - place.x(), f.y() - place.y()) <= within)) {
        missing.add(place);
      }
    }
    List<Place> more = new ArrayList<>();
    for (Place place : found) {
      if (wanted.stream()
          .noneMatch(w -> Math.hypot(w.x() - place.x(), w.y() - place.y()) <= within)) {
        more.add(place);
      }
    }
    return missing.isEmpty() && more.isEmpty()
        ? ""
        : "not marked " + missing + ", marked and no goal's place " + more;
  }
}
