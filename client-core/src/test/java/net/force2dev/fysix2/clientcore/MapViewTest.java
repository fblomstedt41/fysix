package net.force2dev.fysix2.clientcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.force2dev.fysix2.clientcore.api.DrawList;
import net.force2dev.fysix2.clientcore.api.GamePane;
import net.force2dev.fysix2.clientcore.api.Palette;
import net.force2dev.fysix2.format.api.BodyDef;
import net.force2dev.fysix2.format.api.Formats;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.MissionDef;
import net.force2dev.fysix2.format.api.Point;
import net.force2dev.fysix2.format.api.WallDef;
import net.force2dev.fysix2.sim.api.BodyState;
import net.force2dev.fysix2.sim.api.FreeBodyState;
import net.force2dev.fysix2.sim.api.GoalStatus;
import net.force2dev.fysix2.sim.api.WorldView;
import net.force2dev.fysix2.testkit.Krav;
import net.force2dev.fysix2.testkit.TestFiles;
import org.junit.jupiter.api.Test;

/**
 * The map view (FX_R16.08): while a player holds the map key, the pane shows the whole level, with
 * its bodies, their orbits, the goals and the player's own position.
 */
class MapViewTest {

  private static final int WIDTH = 1280;
  private static final int HEIGHT = 720;

  private static LevelDef level(String path) throws IOException {
    try (InputStream in =
        new java.io.ByteArrayInputStream(GameSessionTest.file(java.util.Map.of(), path))) {
      return Formats.readLevel(in, path);
    }
  }

  /** Where the map puts the field: left, bottom, and pixels per e, read off its frame. */
  private record Fit(double left, double bottom, double scale) {
    double x(double worldX) {
      return left + worldX * scale;
    }

    double y(double worldY) {
      return bottom + worldY * scale;
    }
  }

  /** The map's frame: the closed outline of the field, in the light colour. */
  private static Fit fit(GamePane pane, LevelDef level) {
    DrawList scene = pane.scene();
    for (DrawList.Shape shape : scene.shapes()) {
      if (shape instanceof DrawList.Polyline line
          && line.closed()
          && line.colour() == Palette.WHITE
          && line.size() == 4) {
        double left = Math.min(line.x(0), line.x(2));
        double right = Math.max(line.x(0), line.x(2));
        double bottom = Math.min(line.y(0), line.y(2));
        double top = Math.max(line.y(0), line.y(2));
        assertEquals(
            level.width() / level.height(), (right - left) / (top - bottom), 0.01, "the field");
        assertTrue(
            left >= 0 && right <= pane.width() && bottom >= 0 && top <= pane.height(),
            "in the pane");
        assertTrue(
            right - left > pane.width() * 0.8 || top - bottom > pane.height() * 0.8,
            "it fills the pane");
        return new Fit(left, bottom, (right - left) / level.width());
      }
    }
    throw new AssertionError("no frame of the field in " + scene.shapes().size() + " shapes");
  }

  private static boolean disc(
      DrawList scene, double x, double y, double radius, boolean filled, Palette colour) {
    for (DrawList.Shape shape : scene.shapes()) {
      if (shape instanceof DrawList.Disc disc
          && disc.filled() == filled
          && disc.colour() == colour
          && Math.abs(disc.x() - x) < 1.5
          && Math.abs(disc.y() - y) < 1.5
          && (radius < 0 || Math.abs(disc.radius() - radius) < 1.5)) {
        return true;
      }
    }
    return false;
  }

  /** The pane while player 1 holds the map key (N in the shipped settings). */
  private static GamePane held(GameSessionTest.Game game) {
    game.session.input().keyDown("N");
    game.session.frame(GameSessionTest.FRAME);
    GamePane pane = game.session.panes(WIDTH, HEIGHT).get(0);
    game.session.input().keyUp("N");
    return pane;
  }

  @Test
  @Krav("FX_R16.08")
  void theMapShowsTheWholeLevelItsBodiesTheirOrbitsAndThePlayersOwnPosition() throws IOException {
    GameSessionTest.Game game = new GameSessionTest.Game();
    game.press("Enter");
    game.select("Starta");
    game.press("Enter");
    assertTrue(game.session.matchVisible());
    assertFalse(game.session.panes(WIDTH, HEIGHT).get(0).overlay().shapes().isEmpty(), "radar");
    LevelDef level = level("levels/tvillingarna.json");
    GamePane pane = held(game);
    Fit fit = fit(pane, level);
    BodyDef east = level.bodies().stream().filter(b -> b.id().equals("öster")).findFirst().get();
    assertTrue(
        disc(pane.scene(), fit.x(east.x()), fit.y(east.y()), -1, true, Palette.SOLID),
        "a body where it lies");
    BodyDef moon =
        level.bodies().stream().filter(b -> b.id().equals("lillmånen")).findFirst().get();
    assertTrue(
        disc(
            pane.scene(),
            fit.x(east.x()),
            fit.y(east.y()),
            moon.orbit().radius() * fit.scale(),
            false,
            Palette.WHITE),
        "the moon's orbit round its planet");
    // Player 1, at the first start point, ringed in its own colour.
    double sx = level.spawns().get(0).x();
    double sy = level.spawns().get(0).y();
    assertTrue(
        pane.scene().shapes().stream()
            .anyMatch(
                s ->
                    s instanceof DrawList.Disc d
                        && !d.filled()
                        && d.colour() == Palette.MINT
                        && Math.abs(d.x() - fit.x(sx)) < 4
                        && Math.abs(d.y() - fit.y(sy)) < 4),
        "the player's own position");
    // Only the displays' backdrops (docs/adr/0103): no radar over the map.
    assertTrue(
        pane.overlay().shapes().stream()
            .allMatch(shape -> shape instanceof net.force2dev.fysix2.clientcore.api.DrawList.Panel),
        "no radar over the map");
    assertTrue(pane.rings().isEmpty(), "the map is not bent by explosions");
    // Let go, and the world is back.
    game.session.frame(GameSessionTest.FRAME);
    assertFalse(game.session.panes(WIDTH, HEIGHT).get(0).overlay().shapes().isEmpty());
  }

  private static BodyState moon(GameSessionTest.Game game) {
    WorldView view = game.session.view();
    for (int b = 0; b < view.bodyCount(); b++) {
      if (view.body(b).id().equals("lillmånen")) {
        return view.body(b);
      }
    }
    throw new AssertionError("no moon");
  }

  /** The rings the map draws in player 1's colour: its own position. */
  private static List<DrawList.Disc> ownRings(GamePane pane) {
    List<DrawList.Disc> rings = new java.util.ArrayList<>();
    for (DrawList.Shape shape : pane.scene().shapes()) {
      if (shape instanceof DrawList.Disc d && !d.filled() && d.colour() == Palette.MINT) {
        rings.add(d);
      }
    }
    return rings;
  }

  @Test
  @Krav("FX_R16.08")
  void theMapsOwnPositionFollowsTheShipAndABodyInOrbitIsWhereItIsNow() throws IOException {
    GameSessionTest.Game game = new GameSessionTest.Game();
    game.press("Enter");
    game.select("Starta");
    game.press("Enter");
    assertTrue(game.session.matchVisible());
    LevelDef level = level("levels/tvillingarna.json");
    BodyState moonAtFirst = moon(game);
    double startX = level.spawns().get(0).x();
    double startY = level.spawns().get(0).y();
    // Player 1 burns for three seconds and glides for two; the moon goes on round its planet.
    game.session.input().keyDown("Up");
    for (int f = 0; f < 60 * 3; f++) {
      game.session.frame(GameSessionTest.FRAME);
    }
    game.session.input().keyUp("Up");
    for (int f = 0; f < 60 * 2; f++) {
      game.session.frame(GameSessionTest.FRAME);
    }
    GamePane pane = held(game);
    Fit fit = fit(pane, level);
    WorldView view = game.session.view();
    assertFalse(view.status(0).destroyed());
    double shipX = view.ship(0).x();
    double shipY = view.ship(0).y();
    double flown = Math.hypot(shipX - startX, shipY - startY) * fit.scale();
    assertTrue(flown > 50, "the ship is well away from its start point on the map: " + flown);
    List<DrawList.Disc> own = ownRings(pane);
    assertEquals(1, own.size(), "one ring for the pane's own player");
    assertEquals(fit.x(shipX), own.get(0).x(), 1.5, "the own position, where the ship is now");
    assertEquals(fit.y(shipY), own.get(0).y(), 1.5, "the own position, where the ship is now");
    // The moon is drawn where it is after five seconds of its orbit, not where it started.
    BodyState moonNow = moon(game);
    double moved =
        Math.hypot(moonNow.x() - moonAtFirst.x(), moonNow.y() - moonAtFirst.y()) * fit.scale();
    assertTrue(moved > 30, "the moon has moved on the map: " + moved);
    assertTrue(
        disc(
            pane.scene(),
            fit.x(moonNow.x()),
            fit.y(moonNow.y()),
            moonNow.radius() * fit.scale(),
            true,
            Palette.SOLID),
        "the moon where it is now");
    assertFalse(
        disc(pane.scene(), fit.x(moonAtFirst.x()), fit.y(moonAtFirst.y()), -1, true, Palette.SOLID),
        "no moon where it started");
  }

  @Test
  @Krav("FX_R16.08")
  void inAMissionTheMapRingsTheGoalsStillToReach() throws IOException {
    GameSessionTest.Game game = new GameSessionTest.Game();
    game.press("Enter");
    game.select("Läge");
    for (int i = 0; i < 4; i++) {
      game.press("Right");
    }
    game.select("Starta");
    game.press("Enter");
    game.press("Enter");
    assertTrue(game.session.matchVisible());
    LevelDef level = level("levels/uppdragsprov.json");
    GamePane pane = held(game);
    Fit fit = fit(pane, level);
    assertTrue(
        disc(pane.scene(), fit.x(1500), fit.y(1000), 150 * fit.scale(), true, Palette.SOLID),
        "the sphere in the middle");
    // The three crystals and the home pad, each ringed where it lies.
    for (double[] at :
        List.of(
            new double[] {900, 600},
            new double[] {1500, 1500},
            new double[] {2400, 400},
            new double[] {300, 40})) {
      assertTrue(
          disc(pane.scene(), fit.x(at[0]), fit.y(at[1]), -1, false, Palette.YELLOW),
          "a goal at " + at[0] + ", " + at[1]);
    }
    // The hidden goal at the lookout is not shown.
    assertFalse(disc(pane.scene(), fit.x(2500), fit.y(1500), -1, false, Palette.YELLOW));
  }

  // ---- From the second requirements audit (krav-runda-2 D2)

  /** Whether the map has the closed outline of a wall, corner for corner, in the walls' colour. */
  private static boolean outline(DrawList scene, Fit fit, WallDef wall) {
    List<Point> points = wall.points();
    for (DrawList.Shape shape : scene.shapes()) {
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
        if (same) {
          return true;
        }
      }
    }
    return false;
  }

  @Test
  @Krav("FX_R16.08")
  void theMapShowsTheLevelsWallsEachWhereItStands() throws IOException {
    GameSessionTest.Game game = new GameSessionTest.Game();
    game.press("Enter");
    game.select("Starta");
    game.press("Enter");
    assertTrue(game.session.matchVisible());
    LevelDef level = level("levels/tvillingarna.json");
    assertEquals(4, level.walls().size(), "the level's four walls");
    GamePane pane = held(game);
    Fit fit = fit(pane, level);
    for (WallDef wall : level.walls()) {
      assertTrue(outline(pane.scene(), fit, wall), "the wall " + wall.id());
    }
    long outlines =
        pane.scene().shapes().stream()
            .filter(s -> s instanceof DrawList.Polyline l && l.colour() == Palette.SOLID)
            .count();
    assertEquals(4, outlines, "and no other: the field's edge is the frame");
  }

  /** The rings of the size the map draws round a pane's own player, whatever their colour. */
  private static List<DrawList.Disc> ringsOfOwn(GamePane pane) {
    List<DrawList.Disc> rings = new ArrayList<>();
    for (DrawList.Shape shape : pane.scene().shapes()) {
      if (shape instanceof DrawList.Disc d && !d.filled() && Math.abs(d.radius() - 9) < 0.01) {
        rings.add(d);
      }
    }
    return rings;
  }

  @Test
  @Krav("FX_R16.08")
  void inAMatchOfTwoEachPanesMapRingsItsOwnPlayerAndNotTheOther() throws IOException {
    GameSessionTest.Game game = new GameSessionTest.Game();
    game.press("Enter");
    game.select("Starta");
    game.press("Enter");
    assertTrue(game.session.matchVisible());
    LevelDef level = level("levels/tvillingarna.json");
    // Both hold their map keys: N for player 1 and Tab for player 2 in the shipped settings.
    game.session.input().keyDown("N");
    game.session.input().keyDown("Tab");
    game.session.frame(GameSessionTest.FRAME);
    List<GamePane> panes = game.session.panes(WIDTH, HEIGHT);
    game.session.input().keyUp("N");
    game.session.input().keyUp("Tab");
    assertEquals(2, panes.size());
    WorldView view = game.session.view();
    assertTrue(
        Math.hypot(view.ship(0).x() - view.ship(1).x(), view.ship(0).y() - view.ship(1).y()) > 500,
        "the two ships are far apart");
    Palette[] colours = {Palette.MINT, Palette.YELLOW};
    for (int slot = 0; slot < 2; slot++) {
      GamePane pane = panes.get(slot);
      Fit fit = fit(pane, level);
      List<DrawList.Disc> own = ringsOfOwn(pane);
      assertEquals(1, own.size(), "one ring in the pane of player " + (slot + 1));
      assertEquals(fit.x(view.ship(slot).x()), own.get(0).x(), 1.5, "at its own ship");
      assertEquals(fit.y(view.ship(slot).y()), own.get(0).y(), 1.5, "at its own ship");
      assertEquals(colours[slot], own.get(0).colour(), "in its own colour");
    }
  }

  /**
   * The test mission with two events: a second in, the optional goal of the gate is reached; two
   * seconds in, the hidden goal of the boulder is shown.
   */
  private static byte[] aGoalReachedAndAGoalShown() {
    String path = "missions/prov.json";
    MissionDef prov = Formats.readMission(new ByteArrayInputStream(TestFiles.bytes(path)), path);
    List<MissionDef.Event> events = new ArrayList<>(prov.events());
    events.add(
        new MissionDef.Event(
            "portenKlar",
            new MissionDef.Trigger(MissionDef.Trigger.TIME, "", "", "", 1, ""),
            List.of(),
            List.of(
                new MissionDef.Action(
                    MissionDef.Action.SET_GOAL, "porten", "", "done", 0, 0, 0, 0)),
            false,
            0));
    events.add(
        new MissionDef.Event(
            "visaBlocket",
            new MissionDef.Trigger(MissionDef.Trigger.TIME, "", "", "", 2, ""),
            List.of(),
            List.of(
                new MissionDef.Action(
                    MissionDef.Action.SHOW_GOAL, "stenblocket", "", "show", 0, 0, 0, 0)),
            false,
            0));
    MissionDef changed =
        new MissionDef(
            prov.formatVersion(),
            prov.name(),
            prov.level(),
            prov.briefing(),
            prov.start(),
            prov.timeLimit(),
            prov.counters(),
            prov.flags(),
            prov.timers(),
            prov.texts(),
            prov.goals(),
            events,
            prov.stars(),
            prov.summaryWon(),
            prov.summaryLost());
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    Formats.writeMission(changed, out);
    return out.toByteArray();
  }

  private static GoalStatus goal(GameSessionTest.Game game, String id) {
    return game.session.view().mission().goals().stream()
        .filter(g -> g.id().equals(id))
        .findFirst()
        .orElseThrow();
  }

  /** Where the boulder of the test level is now; it falls. */
  private static FreeBodyState boulder(GameSessionTest.Game game) {
    WorldView view = game.session.view();
    for (int f = 0; f < view.freeBodyCount(); f++) {
      if (view.freeBody(f).id().equals("stenblocket")) {
        return view.freeBody(f);
      }
    }
    throw new AssertionError("no boulder");
  }

  /**
   * Whether the world's picture rings a goal at a place: a goal's ring that lies from the home
   * pad's ring as the place lies from the pad, at the picture's own scale. A goal's ring is 40 e in
   * the world, and the pad's goal is pending through the test.
   */
  private static boolean ringedInTheWorld(GamePane pane, double x, double y) {
    List<DrawList.Disc> rings = new ArrayList<>();
    for (DrawList.Shape shape : pane.scene().shapes()) {
      if (shape instanceof DrawList.Disc d && !d.filled() && d.colour() == Palette.YELLOW) {
        rings.add(d);
      }
    }
    for (DrawList.Disc pad : rings) {
      double zoom = pad.radius() / 40;
      for (DrawList.Disc other : rings) {
        if (Math.abs(other.x() - pad.x() - (x - 300) * zoom) < 1.5
            && Math.abs(other.y() - pad.y() - (y - 40) * zoom) < 1.5) {
          return true;
        }
      }
    }
    return false;
  }

  /**
   * Whether the radar dots a goal at a place: the radar is a map of the field, fitted by its frame.
   */
  private static boolean dottedOnTheRadar(GamePane pane, LevelDef level, double x, double y) {
    DrawList radar = pane.overlay();
    for (DrawList.Shape shape : radar.shapes()) {
      if (shape instanceof DrawList.Polyline frame
          && frame.closed()
          && frame.colour() == Palette.WHITE
          && frame.size() == 4) {
        // The first such outline is the field's.
        double left = Math.min(frame.x(0), frame.x(2));
        double right = Math.max(frame.x(0), frame.x(2));
        double bottom = Math.min(frame.y(0), frame.y(2));
        double scale = (right - left) / level.width();
        for (DrawList.Shape mark : radar.shapes()) {
          if (mark instanceof DrawList.Dot dot
              && dot.colour() == Palette.YELLOW
              && Math.abs(dot.x() - (left + x * scale)) < 1
              && Math.abs(dot.y() - (bottom + y * scale)) < 1) {
            return true;
          }
        }
        return false;
      }
    }
    throw new AssertionError("no frame of the field on the radar");
  }

  private static boolean ringedOnTheMap(GamePane map, Fit fit, double x, double y) {
    return disc(map.scene(), fit.x(x), fit.y(y), 7, false, Palette.YELLOW);
  }

  @Test
  @Krav({"FX_R16.08", "FX_R10.08"})
  void aGoalReachedLosesItsMarkInTheWorldOnTheRadarAndOnTheMapAndAGoalShownLaterGetsOne()
      throws IOException {
    GameSessionTest.Game game =
        new GameSessionTest.Game(
            Map.of("missions/prov.json", aGoalReachedAndAGoalShown()),
            InputMapperTest.shipped(),
            System.getLogger("test"));
    game.press("Enter");
    game.select("Läge");
    for (int i = 0; i < 4; i++) {
      game.press("Right");
    }
    game.select("Starta");
    game.press("Enter");
    game.press("Enter");
    assertTrue(game.session.matchVisible());
    LevelDef level = level("levels/uppdragsprov.json");
    // At the start the gate's goal is pending and marked, and the boulder's goal is hidden.
    assertEquals(GoalStatus.State.PENDING, goal(game, "porten").state());
    assertFalse(goal(game, "stenblocket").shown());
    GamePane world = game.session.panes(WIDTH, HEIGHT).get(0);
    assertTrue(ringedInTheWorld(world, 300, 40), "the pad, which the others are measured from");
    assertTrue(ringedInTheWorld(world, 1500, 400), "the gate in the world");
    assertTrue(dottedOnTheRadar(world, level, 1500, 400), "the gate on the radar");
    assertFalse(ringedInTheWorld(world, boulder(game).x(), boulder(game).y()));
    assertFalse(dottedOnTheRadar(world, level, boulder(game).x(), boulder(game).y()));
    GamePane map = held(game);
    assertTrue(ringedOnTheMap(map, fit(map, level), 1500, 400), "the gate on the map");
    assertFalse(ringedOnTheMap(map, fit(map, level), boulder(game).x(), boulder(game).y()));
    // A second and a half in, the gate's goal is reached: its mark is gone from all three.
    for (int f = 0; f < 90; f++) {
      game.session.frame(GameSessionTest.FRAME);
    }
    assertEquals(GoalStatus.State.DONE, goal(game, "porten").state());
    assertFalse(goal(game, "stenblocket").shown());
    world = game.session.panes(WIDTH, HEIGHT).get(0);
    assertTrue(ringedInTheWorld(world, 300, 40), "the pad's goal is still to reach");
    assertFalse(ringedInTheWorld(world, 1500, 400), "no ring at the gate in the world");
    assertFalse(dottedOnTheRadar(world, level, 1500, 400), "no dot at the gate on the radar");
    assertTrue(dottedOnTheRadar(world, level, 300, 40), "the pad on the radar still");
    map = held(game);
    assertFalse(ringedOnTheMap(map, fit(map, level), 1500, 400), "no ring at the gate on the map");
    assertTrue(ringedOnTheMap(map, fit(map, level), 300, 40), "the pad on the map still");
    // Two and a half seconds in, the boulder's goal is shown: it is marked in all three.
    for (int f = 0; f < 60; f++) {
      game.session.frame(GameSessionTest.FRAME);
    }
    assertTrue(goal(game, "stenblocket").shown());
    assertEquals(GoalStatus.State.PENDING, goal(game, "stenblocket").state());
    world = game.session.panes(WIDTH, HEIGHT).get(0);
    double x = boulder(game).x();
    double y = boulder(game).y();
    assertTrue(ringedInTheWorld(world, x, y), "the boulder in the world");
    assertTrue(dottedOnTheRadar(world, level, x, y), "the boulder on the radar");
    map = held(game);
    assertTrue(
        ringedOnTheMap(map, fit(map, level), boulder(game).x(), boulder(game).y()),
        "the boulder on the map");
  }
}
