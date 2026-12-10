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
import net.force2dev.fysix2.sim.api.Ability;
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

  /** Moves player 1's class row on to the bomber with the first of its equipment. */
  private static void bomber(GameSessionTest.Game game) {
    bomber(game, "efterbrännare");
  }

  /** Moves player 1's class row on to the bomber with a piece of its equipment. */
  private static void bomber(GameSessionTest.Game game, String equipment) {
    String wanted = "bombare, " + equipment;
    game.selectNth(CLASS_ROW, 1);
    for (int press = 0; press < 20 && !selectedValue(game).equals(wanted); press++) {
      game.press("Right");
    }
    assertEquals(wanted, selectedValue(game));
  }

  private static String selectedValue(GameSessionTest.Game game) {
    return game.menu().rows().get(game.menu().selected()).value();
  }

  @Test
  @Krav("FX_R13.10")
  void everyModeWithPlayersChoicesFliesTheClassChosen() throws IOException {
    // Each mode is started with player 1 in the bomber with the brake, neither the first piece of
    // equipment nor none (the W8 gate's requirements audit, round 2, N2), and left again from the
    // pause.
    GameSessionTest.Game game =
        new GameSessionTest.Game(Map.of(), null, System.getLogger("test"), new MemoryHome());
    game.press("Enter");
    List<String> flown = new ArrayList<>();
    for (String mode :
        List.of(
            "Duell",
            "Lopp",
            "Lopp, först i mål",
            "Vågor",
            "Strid",
            "Erövra flaggan",
            "Samlarkamp",
            "Boll",
            "Håll zonen")) {
      game.select("Läge");
      for (int i = 0; i < 12 && !mode.equals(game.value("Läge")); i++) {
        game.press("Right");
      }
      assertEquals(mode, game.value("Läge"));
      bomber(game, "broms");
      game.select("Starta");
      game.press("Enter");
      assertTrue(game.session.matchVisible(), mode + ": the match starts");
      assertEquals(radius("bomber"), game.session.view().ship(0).radius(), 1e-9, mode);
      assertEquals(Ability.BRAKE, game.session.view().status(0).ability(), mode + ": the brake");
      flown.add(mode);
      game.press("Escape");
      game.select("Avbryt matchen");
      game.press("Enter");
      game.press("Enter");
    }
    assertEquals(9, flown.size(), "every mode but Uppdrag: " + flown);
  }

  @Test
  void aClassThatCannotLiftOffAPlayersOwnLevelIsRefusedAndTheSetupSaysSo() throws IOException {
    // A player's own level is judged with the fighter alone. A level pulling 140 e/s² down at its
    // start points: the fighter's engine lifts it off with its heaviest load (163 e/s²), the
    // bomber's not (120 e/s², docs/adr/0080). Chosen in the bomber, the setup stays and says so.
    String twins =
        java.nio.file.Files.readString(
            Path.of(System.getProperty("fysix.assets")).resolve("levels/tvillingarna.json"));
    String heavy =
        twins
            .replaceFirst("\"name\"\\s*:\\s*\"[^\"]*\"", "\"name\": \"Tung\"")
            .replaceFirst(
                "\"uniformGravity\"\\s*:\\s*\\{[^}]*\\}",
                "\"uniformGravity\": {\"x\": 0, \"y\": -140}");
    assertTrue(heavy.contains("\"y\": -140"), "the level pulls down");
    MemoryHome home = new MemoryHome();
    home.files.put("banor/tung.json", heavy.getBytes(java.nio.charset.StandardCharsets.UTF_8));
    ClientFixtures.Kept log = new ClientFixtures.Kept();
    GameSessionTest.Game game = new GameSessionTest.Game(Map.of(), null, log, home);
    assertEquals(List.of(), game.menu().lines(), "the game opens with the level");
    game.press("Enter");
    game.select("Bana");
    for (int i = 0; i < 8 && !"Tung (egen)".equals(game.value("Bana")); i++) {
      game.press("Right");
    }
    assertEquals("Tung (egen)", game.value("Bana"));
    bomber(game);
    game.select("Starta");
    game.press("Enter");
    assertTrue(!game.session.matchVisible(), "no match starts");
    assertTrue(
        game.menu().lines().contains("Ett av de valda skeppen kan inte spelas på den här banan"),
        game.menu().lines().toString());
    assertEquals(1, log.count("WARNING the match cannot be played"), log.lines.toString());
    // In the fighter it starts.
    game.selectNth(CLASS_ROW, 1);
    for (int press = 0;
        press < 20 && !selectedValue(game).equals("jagare, efterbrännare");
        press++) {
      game.press("Right");
    }
    game.select("Starta");
    game.press("Enter");
    assertTrue(game.session.matchVisible(), "the fighter lifts off it");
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
