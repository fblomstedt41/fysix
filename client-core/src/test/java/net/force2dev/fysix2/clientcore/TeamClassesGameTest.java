package net.force2dev.fysix2.clientcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.force2dev.fysix2.clientcore.api.DrawList;
import net.force2dev.fysix2.clientcore.api.Palette;
import net.force2dev.fysix2.clientcore.internal.DuelRecording;
import net.force2dev.fysix2.format.api.Formats;
import net.force2dev.fysix2.session.api.Replay;
import net.force2dev.fysix2.session.api.ReplayHeader;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * The ship classes in the team modes (docs/adr/0083): every class is offered in every mode with
 * players' choices, the team modes too; a team match of mixed classes is recorded with each slot's
 * class and team and plays back; and a recording's line from before the classes still reads as the
 * fighter.
 */
class TeamClassesGameTest {

  private static final String CLASS_ROW = "   skepp och utrustning";

  private static double radius(String ship) throws IOException {
    Path path = Path.of("..", "assets", "data", "ships", ship + ".json");
    try (InputStream in = Files.newInputStream(path)) {
      return Formats.readShip(in, path.toString()).radius();
    }
  }

  /** Moves a player's class row the given number of choices on. */
  private static void choose(GameSessionTest.Game game, int player, int presses) {
    game.selectNth(CLASS_ROW, player);
    for (int press = 0; press < presses; press++) {
      game.press("Right");
    }
  }

  @Test
  @Krav({"FX_R13.10", "FX_R16.04"})
  void everyModeWithPlayersChoicesOffersEveryClassWithAllItsEquipmentFromTheStart() {
    // A game with no profile and no progress: what the setup offers is open to anyone.
    GameSessionTest.Game game =
        new GameSessionTest.Game(Map.of(), null, System.getLogger("test"), new MemoryHome());
    game.press("Enter");
    List<String> expected = new ArrayList<>();
    for (String ship : List.of("jagare", "spanare", "bombare", "försvarare")) {
      for (String item :
          List.of("efterbrännare", "broms", "hopp", "sköldstöt", "ingen utrustning")) {
        expected.add(ship + ", " + item);
      }
    }
    List<String> modes = new ArrayList<>();
    for (int m = 0; m < 10; m++) {
      game.select("Läge");
      String mode = game.value("Läge");
      modes.add(mode);
      if (!mode.equals("Uppdrag")) {
        // A mission's player flies what the mission gives it; every other mode is chosen freely.
        game.selectNth(CLASS_ROW, 1);
        Set<String> offered = new LinkedHashSet<>();
        for (int press = 0; press < 20; press++) {
          offered.add(game.menu().rows().get(game.menu().selected()).value());
          game.press("Right");
        }
        assertEquals(expected, List.copyOf(offered), mode + ": every class with all its kit");
        assertEquals(
            "jagare, efterbrännare",
            game.menu().rows().get(game.menu().selected()).value(),
            mode + ": and round");
        game.select("Läge");
      }
      game.press("Right");
    }
    assertEquals(
        List.of(
            "Duell",
            "Lopp",
            "Lopp, först i mål",
            "Vågor",
            "Uppdrag",
            "Strid",
            "Erövra flaggan",
            "Samlarkamp",
            "Boll",
            "Håll zonen"),
        modes,
        "every mode the game has");
  }

  @Test
  @Krav({"FX_R13.10", "FX_R18.09", "FX_R09.09"})
  void aTeamMatchOfMixedClassesIsRecordedWithEachSlotsClassAndTeamAndPlaysBack()
      throws IOException {
    GameSessionTest.Game game =
        new GameSessionTest.Game(Map.of(), null, System.getLogger("test"), new MemoryHome());
    game.press("Enter");
    game.select("Läge");
    for (int i = 0; i < 12 && !"Erövra flaggan".equals(game.value("Läge")); i++) {
      game.press("Right");
    }
    assertEquals("Erövra flaggan", game.value("Läge"));
    game.select("Tid");
    game.press("Left");
    assertEquals("2 min", game.value("Tid"));
    assertEquals("4", game.value("Skepp"));
    // Player 1 a scout, player 2 a defender; the two free places are the bots'.
    choose(game, 1, 5);
    assertEquals("spanare, efterbrännare", game.menu().rows().get(game.menu().selected()).value());
    choose(game, 2, 15);
    assertEquals(
        "försvarare, efterbrännare", game.menu().rows().get(game.menu().selected()).value());
    game.select("Starta");
    game.press("Enter");
    assertTrue(game.session.matchVisible());
    var view = game.session.view();
    assertEquals(4, view.shipCount());
    assertEquals(radius("scout"), view.ship(0).radius(), 1e-9);
    assertEquals(radius("defender"), view.ship(1).radius(), 1e-9);
    // The bots of the free places fly the fighter, the first class, with its first equipment.
    assertEquals(radius("fighter"), view.ship(2).radius(), 1e-9);
    assertEquals(radius("fighter"), view.ship(3).radius(), 1e-9);
    assertEquals(
        List.of(0, 1, 0, 1), List.of(0, 1, 2, 3).stream().map(s -> teamOf(game, s)).toList());
    game.playUntilResults(130);
    Replay recorded = game.recordings.get(0);
    String setup = recorded.header().setup();
    assertTrue(setup.startsWith("flag/3/120 "), setup);
    assertTrue(setup.contains(":person:scout:0 "), setup);
    assertTrue(setup.contains(":person:defender:1 "), setup);
    assertTrue(setup.contains(":AFTERBURNER:0,4:medium:fighter:0 "), setup);
    assertTrue(setup.endsWith(":AFTERBURNER:0,4:medium:fighter:1"), setup);
    assertEquals(
        recorded.endHash(),
        DuelRecording.play(GameSessionTest.data(Map.of()), "test-build", recorded),
        "it plays back, each slot in its class and team");
  }

  private static int teamOf(GameSessionTest.Game game, int slot) {
    return game.session.view().status(slot).team();
  }

  /** A closed outline's sides, each as a share of the first, so that its size does not matter. */
  private static List<Double> sides(List<double[]> points) {
    List<Double> sides = new ArrayList<>();
    double first = 0;
    for (int i = 0; i < points.size(); i++) {
      double[] a = points.get(i);
      double[] b = points.get((i + 1) % points.size());
      double side = Math.hypot(b[0] - a[0], b[1] - a[1]);
      first = i == 0 ? side : first;
      sides.add(side / first);
    }
    return sides;
  }

  private static List<Double> sides(String ship) throws IOException {
    Path path = Path.of("..", "assets", "data", "ships", ship + ".json");
    try (InputStream in = Files.newInputStream(path)) {
      List<double[]> model = new ArrayList<>();
      Formats.readShip(in, path.toString())
          .shape()
          .forEach(p -> model.add(new double[] {p.x(), p.y()}));
      return sides(model);
    }
  }

  @Test
  @Krav("FX_R09.09")
  void aBotInAFreePlaceIsDrawnInItsOwnClassNotInPlayerOnes() throws IOException {
    GameSessionTest.Game game =
        new GameSessionTest.Game(Map.of(), null, System.getLogger("test"), new MemoryHome());
    game.press("Enter");
    game.select("Läge");
    for (int i = 0; i < 12 && !"Strid".equals(game.value("Läge")); i++) {
      game.press("Right");
    }
    game.select("Skepp");
    game.press("Left");
    game.press("Left");
    assertEquals("2", game.value("Skepp"));
    game.selectNth("Spelare 2", 1);
    game.press("Left");
    assertEquals("ingen", game.value("Spelare 2"));
    // Player 1 a scout; the one free place's bot flies the fighter and comes to fight it.
    choose(game, 1, 5);
    game.select("Starta");
    game.press("Enter");
    List<Double> fighter = sides("fighter");
    List<Double> seen = null;
    for (int f = 0; f < 60 * 60 && seen == null; f++) {
      game.session.frame(GameSessionTest.FRAME);
      for (DrawList.Shape shape : game.session.panes(1280, 720).get(0).scene().shapes()) {
        if (shape instanceof DrawList.Polyline line
            && line.closed()
            && line.colour() == Palette.EMBER) {
          List<double[]> points = new ArrayList<>();
          for (int i = 0; i < line.size(); i++) {
            points.add(new double[] {line.x(i), line.y(i)});
          }
          seen = sides(points);
        }
      }
    }
    assertTrue(seen != null, "the bot came into player 1's view within a minute");
    assertEquals(fighter.size(), seen.size(), "the fighter's corners, not the scout's: " + seen);
    for (int i = 0; i < fighter.size(); i++) {
      assertEquals(fighter.get(i), seen.get(i), 0.01, "the fighter's side " + i);
    }
  }

  @Test
  @Krav("FX_R18.09")
  void aDuelsLineFromBeforeTheClassesIsReadAsTheFighter() {
    GameSessionTest.Game game = new GameSessionTest.Game();
    game.press("Enter");
    game.selectNth("Spelare 2", 1);
    game.press("Right");
    for (int player = 1; player <= 2; player++) {
      game.selectNth("   liv", player);
      game.press("Left");
      game.press("Left");
    }
    game.select("Starta");
    game.press("Enter");
    game.playUntilResults(300);
    Replay recorded = game.recordings.get(0);
    String setup = recorded.header().setup();
    assertTrue(setup.endsWith(":person:fighter 1:AFTERBURNER:0,4:easy:fighter"), setup);
    // The same match, its line as W7 wrote it: no slot names its class.
    String before = setup.replace(":fighter", "");
    assertTrue(before.endsWith(":person 1:AFTERBURNER:0,4:easy"), before);
    ReplayHeader header = recorded.header();
    Replay old =
        new Replay(
            new ReplayHeader(
                header.build(),
                header.levelChecksum(),
                header.dataChecksum(),
                header.players(),
                header.seed(),
                before),
            recorded.steps(),
            recorded.endHash());
    assertEquals(
        recorded.endHash(),
        DuelRecording.play(GameSessionTest.data(Map.of()), "test-build", old),
        "it plays back with every slot in the fighter");
  }
}
