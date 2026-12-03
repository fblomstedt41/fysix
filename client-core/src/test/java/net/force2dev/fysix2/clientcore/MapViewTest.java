package net.force2dev.fysix2.clientcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import net.force2dev.fysix2.clientcore.api.DrawList;
import net.force2dev.fysix2.clientcore.api.GamePane;
import net.force2dev.fysix2.clientcore.api.Palette;
import net.force2dev.fysix2.format.api.BodyDef;
import net.force2dev.fysix2.format.api.Formats;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.sim.api.BodyState;
import net.force2dev.fysix2.sim.api.WorldView;
import net.force2dev.fysix2.testkit.Krav;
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
          && line.colour() == Palette.LIGHT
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
        disc(pane.scene(), fit.x(east.x()), fit.y(east.y()), -1, true, Palette.BODY),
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
            Palette.SMOKE),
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
                        && d.colour() == Palette.SHIP
                        && Math.abs(d.x() - fit.x(sx)) < 4
                        && Math.abs(d.y() - fit.y(sy)) < 4),
        "the player's own position");
    assertTrue(pane.overlay().shapes().isEmpty(), "no radar over the map");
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
      if (shape instanceof DrawList.Disc d && !d.filled() && d.colour() == Palette.SHIP) {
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
            Palette.BODY),
        "the moon where it is now");
    assertFalse(
        disc(pane.scene(), fit.x(moonAtFirst.x()), fit.y(moonAtFirst.y()), -1, true, Palette.BODY),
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
        disc(pane.scene(), fit.x(1500), fit.y(1000), 150 * fit.scale(), true, Palette.BODY),
        "the sphere in the middle");
    // The three crystals and the home pad, each ringed where it lies.
    for (double[] at :
        List.of(
            new double[] {900, 600},
            new double[] {1500, 1500},
            new double[] {2400, 400},
            new double[] {300, 40})) {
      assertTrue(
          disc(pane.scene(), fit.x(at[0]), fit.y(at[1]), -1, false, Palette.FLAME),
          "a goal at " + at[0] + ", " + at[1]);
    }
    // The hidden goal at the lookout is not shown.
    assertFalse(disc(pane.scene(), fit.x(2500), fit.y(1500), -1, false, Palette.FLAME));
  }
}
