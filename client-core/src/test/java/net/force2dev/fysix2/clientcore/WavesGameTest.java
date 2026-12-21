package net.force2dev.fysix2.clientcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.force2dev.fysix2.clientcore.api.DrawList;
import net.force2dev.fysix2.clientcore.api.GamePane;
import net.force2dev.fysix2.clientcore.api.HudBlock;
import net.force2dev.fysix2.clientcore.api.Palette;
import net.force2dev.fysix2.format.api.EnemyDef;
import net.force2dev.fysix2.format.api.Formats;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.format.api.ShipDef;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * The mode Waves in the game (FX_R09.01.04): chosen in the setup with how hard the computer's ships
 * fly, played with the wave on the display, and ended with its results; and recorded, so that it
 * plays back.
 */
class WavesGameTest {

  /**
   * A level of the player's own for the waves: one wave of one drone, which comes in after a second
   * inside a zone that burns it once its protection is over.
   */
  private static final String ONE_WAVE =
      """
      { "formatVersion" : 6, "name" : "Provvågen", "width" : 6000, "height" : 4000,
        "walls" : [ ], "bodies" : [ ], "freeBodies" : [ ],
        "spawns" : [ { "x" : 1000, "y" : 2000, "headingDegrees" : 0 }, { "x" : 1000, "y" : 1500, "headingDegrees" : 0 },
          { "x" : 1000, "y" : 2500, "headingDegrees" : 0 }, { "x" : 1000, "y" : 3000, "headingDegrees" : 0 } ],
        "uniformGravity" : { "x" : 0, "y" : 0 }, "deadlyWalls" : false,
        "description" : "Ett prov", "builder" : "Provet", "edge" : "wall", "drag" : 0,
        "fuel" : "plenty", "modes" : [ "waves" ], "gravityRole" : "none",
        "minView" : 180, "maxView" : 2400, "gravityPoints" : [ ], "pads" : [ ],
        "zones" : [ { "id" : "eld", "points" : [ { "x" : 4000, "y" : 1500 },
          { "x" : 5000, "y" : 1500 }, { "x" : 5000, "y" : 2500 }, { "x" : 4000, "y" : 2500 } ],
          "gravity" : { "x" : 0, "y" : 0 }, "drag" : 0, "current" : { "x" : 0, "y" : 0 },
          "damage" : 1000, "noFire" : false } ],
        "gates" : [ ], "turrets" : [ ], "pickups" : [ ], "containers" : [ ], "mines" : [ ],
        "enemies" : [ { "id" : "d1", "ship" : "enemy-drone", "x" : 4500, "y" : 2000,
          "headingDegrees" : 180, "team" : 1, "behaviour" : "hunt", "path" : "", "zone" : "",
          "escort" : "", "group" : "a" } ],
        "paths" : [ ],
        "waves" : [ { "groups" : [ "a" ], "pause" : 1 } ] }
      """;

  @Test
  @Krav({"FX_R09.01.04", "FX_R16.04", "FX_R01.09"})
  void theWavesAreChosenPlayedShownEndedWithTheirResultsAndRecorded() {
    MemoryHome home = new MemoryHome();
    home.files.put("banor/provvagen.json", ONE_WAVE.getBytes(StandardCharsets.UTF_8));
    GameSessionTest.Game game =
        new GameSessionTest.Game(Map.of(), null, System.getLogger("test"), home);
    game.press("Enter");
    game.select("Läge");
    for (int i = 0; i < 3; i++) {
      game.press("Right");
    }
    assertEquals("Vågor", game.value("Läge"));
    assertEquals("Vågor", game.menu().title());
    assertEquals("Vågbrytaren", game.value("Bana"), "the shipped level for the waves first");
    game.select("Bana");
    game.press("Right");
    assertEquals("Provvågen (egen)", game.value("Bana"));
    // The row of the series chooses how hard the computer's ships fly.
    game.select("Fiender");
    List<String> levels = new ArrayList<>();
    for (int i = 0; i < 3; i++) {
      levels.add(game.value("Fiender"));
      game.press("Right");
    }
    assertEquals(List.of("medel", "svåra", "lätta"), levels);
    // One player is enough: the second seat is left empty.
    game.selectNth("Spelare 2", 1);
    game.press("Left");
    assertEquals("ingen", game.value("Spelare 2"));
    game.select("Starta");
    game.press("Enter");
    assertTrue(game.session.matchVisible());
    List<String> shown = new ArrayList<>();
    for (int f = 0; f < 60 * 30 && game.menu() == null; f++) {
      game.session.frame(GameSessionTest.FRAME);
      if (f % 30 == 0) {
        for (GamePane pane : game.session.panes(1280, 720)) {
          for (HudBlock block : pane.hud()) {
            shown.addAll(block.lines());
          }
        }
      }
    }
    assertTrue(shown.contains("Våg 1 av 1 om 1 s"), "the wave coming: " + shown);
    assertTrue(shown.contains("Våg 1 av 1 är här!   Fiender 1"), "the wave's coming in: " + shown);
    assertTrue(shown.contains("Våg 1 av 1   Fiender kvar 1"), "the wave under way: " + shown);
    assertTrue(shown.contains("Liv 3   Överlev vågorna"), shown.toString());
    for (int f = 0; f < 200; f++) {
      game.session.frame(GameSessionTest.FRAME);
    }
    assertEquals("Alla vågor slagna (1)", game.menu().title());
    assertTrue(
        game.menu().lines().contains("Vågor slagna: 1 av 1   Fiender nedskjutna: 0"),
        game.menu().lines().toString());
    assertEquals(1, game.menu().lines().stream().filter(l -> l.startsWith("Spelare")).count());
    var recording = game.recordings.get(0);
    assertTrue(
        recording.header().setup().startsWith("waves banor/provvagen.json "),
        recording.header().setup());
    assertEquals(2, recording.header().players(), "the player's slot and the wave's");
  }

  /**
   * A level of the player's own for the waves where the burning zone lies on the player's start:
   * the player's ship burns once its protection is over, and again each time it comes back.
   */
  private static final String BURNING_START =
      ONE_WAVE
          .replace("\"Provvågen\"", "\"Brännan\"")
          .replace("\"x\" : 4000, \"y\" : 1500", "\"x\" : 500, \"y\" : 1500")
          .replace("\"x\" : 5000, \"y\" : 1500", "\"x\" : 1500, \"y\" : 1500")
          .replace("\"x\" : 5000, \"y\" : 2500", "\"x\" : 1500, \"y\" : 2500")
          .replace("\"x\" : 4000, \"y\" : 2500", "\"x\" : 500, \"y\" : 2500");

  @Test
  @Krav("FX_R16.01")
  void theLivesDrawnInTheWavesAreTheLivesTheShipHasLeft() {
    assertTrue(BURNING_START.contains("\"x\" : 1500, \"y\" : 2500"), "the zone moved");
    MemoryHome home = new MemoryHome();
    home.files.put("banor/brannan.json", BURNING_START.getBytes(StandardCharsets.UTF_8));
    GameSessionTest.Game game =
        new GameSessionTest.Game(Map.of(), null, System.getLogger("test"), home);
    game.press("Enter");
    game.select("Läge");
    while (!game.value("Läge").equals("Vågor")) {
      game.press("Right");
    }
    game.select("Bana");
    game.press("Right");
    assertEquals("Brännan (egen)", game.value("Bana"));
    game.selectNth("Spelare 2", 1);
    game.press("Left");
    game.select("Starta");
    game.press("Enter");
    assertTrue(game.session.matchVisible());
    game.session.frame(GameSessionTest.FRAME);
    GamePane pane = game.session.panes(1280, 720).get(0);
    String name = pane.hud().get(0).lines().get(0).strip().toUpperCase(java.util.Locale.ROOT);
    // The lives the player reads, as small ships after the name (docs/adr/0130), are the ship's
    // own: three at the start, a ship fewer for each one burnt (the requirements auditor's F13).
    assertEquals(3, game.session.view().status(0).lives());
    assertEquals(3, DrawnDisplay.lives(pane, name), "three ships drawn");
    for (int f = 0; f < 60 * 20 && game.session.view().status(0).lives() > 1; f++) {
      game.session.frame(GameSessionTest.FRAME);
      int lives = game.session.view().status(0).lives();
      if (game.menu() == null && lives < 3 && f % 10 == 0) {
        assertEquals(
            lives,
            DrawnDisplay.lives(game.session.panes(1280, 720).get(0), name),
            "the lives drawn with " + lives + " left");
      }
    }
    assertEquals(1, game.session.view().status(0).lives(), "two ships burnt");
  }

  /**
   * A level of the player's own for the waves: one wave of one drone that hunts, which comes in
   * after a second, near the player.
   */
  private static final String ONE_DRONE =
      ONE_WAVE
          .replace("\"Provvågen\"", "\"Drönaren\"")
          .replace("\"damage\" : 1000", "\"damage\" : 0")
          .replace("\"x\" : 4500, \"y\" : 2000", "\"x\" : 1700, \"y\" : 2000")
          .replace("\"minView\" : 180", "\"minView\" : 1200");

  /**
   * The shipped bots, but for one level, which thinks again only every two seconds and keeps to its
   * plan between; the other levels think again within a third of a second.
   */
  private static byte[] slowBots(String level) throws java.io.IOException {
    java.nio.file.Path assets = java.nio.file.Path.of(System.getProperty("fysix.assets"));
    String bots = java.nio.file.Files.readString(assets.resolve("data/bots.json"));
    java.util.regex.Matcher shipped =
        java.util.regex.Pattern.compile(
                "\"id\" : \"" + level + "\",\\n    \"reactionTime\" : [0-9.]+")
            .matcher(bots);
    assertTrue(shipped.find(), "the shipped " + level + " level");
    return (bots.substring(0, shipped.start())
            + "\"id\" : \""
            + level
            + "\",\n    \"reactionTime\" : 2"
            + bots.substring(shipped.end()))
        .getBytes(StandardCharsets.UTF_8);
  }

  /**
   * Plays the waves of {@link #ONE_DRONE} alone, with the enemies chosen in the setup, until the
   * drone has flown for six seconds, and leaves the match.
   */
  private static GameSessionTest.Game oneDrone(String enemies, List<GamePane> drawn)
      throws java.io.IOException {
    return oneDrone(enemies, "hard", drawn);
  }

  /** As {@link #oneDrone(String, List)}, with the given level of the bots' data the slow one. */
  private static GameSessionTest.Game oneDrone(String enemies, String slow, List<GamePane> drawn)
      throws java.io.IOException {
    MemoryHome home = new MemoryHome();
    home.files.put("banor/dronaren.json", ONE_DRONE.getBytes(StandardCharsets.UTF_8));
    GameSessionTest.Game game =
        new GameSessionTest.Game(
            Map.of("data/bots.json", slowBots(slow)), null, System.getLogger("test"), home);
    game.press("Enter");
    game.select("Läge");
    for (int i = 0; i < 3; i++) {
      game.press("Right");
    }
    game.select("Bana");
    game.press("Right");
    assertEquals("Drönaren (egen)", game.value("Bana"));
    game.select("Fiender");
    for (int i = 0; i < 3 && !game.value("Fiender").equals(enemies); i++) {
      game.press("Right");
    }
    assertEquals(enemies, game.value("Fiender"));
    game.selectNth("Spelare 2", 1);
    game.press("Left");
    game.select("Starta");
    game.press("Enter");
    for (int f = 0; f < 60 * 7; f++) {
      game.session.frame(GameSessionTest.FRAME);
      if (f == 30 || f == 60 * 3) {
        // Before the wave, and while the drone is in play.
        drawn.addAll(game.session.panes(1280, 720));
      }
    }
    assertTrue(!game.session.view().status(1).destroyed(), "the drone is in play");
    game.press("Escape");
    game.select("Avbryt matchen");
    game.press("Enter");
    return game;
  }

  /**
   * How many times the drone's pilot changed its plan, from the step it came in: its turn, thrust
   * and aim, which a bot keeps between the times it thinks; whether it fires is checked each step.
   */
  private static int plansOfTheDrone(net.force2dev.fysix2.session.api.Replay recorded) {
    int changes = 0;
    net.force2dev.fysix2.sim.api.PlayerInput before = null;
    for (net.force2dev.fysix2.sim.api.TickInput step : recorded.steps()) {
      net.force2dev.fysix2.sim.api.PlayerInput now = step.players().get(1);
      if (before != null
          && (now.turn() != before.turn()
              || now.thrust() != before.thrust()
              || now.aimAngle() != before.aimAngle())) {
        changes++;
      }
      if (before != null || !now.equals(net.force2dev.fysix2.sim.api.PlayerInput.NONE)) {
        before = now;
      }
    }
    return changes;
  }

  @Test
  @Krav({"FX_R12.04", "FX_R09.01.04"})
  void theEnemiesDifficultyChosenInTheSetupIsTheOneTheirPilotsFlyAt() throws Exception {
    // The hard level is made to think every two seconds: chosen, the drone's pilot changes its
    // plan at most once in each two seconds of its six; at the medium level, many times.
    GameSessionTest.Game hard = oneDrone("svåra", new ArrayList<>());
    int hardPlans = plansOfTheDrone(hard.recordings.get(0));
    assertTrue(hardPlans <= 3, "the hard pilot thinks every two seconds: " + hardPlans);
    GameSessionTest.Game medium = oneDrone("medel", new ArrayList<>());
    int mediumPlans = plansOfTheDrone(medium.recordings.get(0));
    assertTrue(mediumPlans > 15, "the medium pilot thinks again and again: " + mediumPlans);
    // And the easy level, made the slow one in its turn (krav.md W6, N3).
    GameSessionTest.Game easy = oneDrone("lätta", "easy", new ArrayList<>());
    int easyPlans = plansOfTheDrone(easy.recordings.get(0));
    assertTrue(easyPlans <= 3, "the easy pilot, chosen, is the slowed one: " + easyPlans);
  }

  /** The drone's outline: its sides, each as a share of the first. */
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

  /** The closed outlines of a pane drawn in a colour. */
  private static List<List<Double>> outlines(GamePane pane, Palette colour) {
    List<List<Double>> found = new ArrayList<>();
    for (DrawList.Shape shape : pane.scene().shapes()) {
      if (shape instanceof DrawList.Polyline line && line.closed() && line.colour() == colour) {
        List<double[]> points = new ArrayList<>();
        for (int i = 0; i < line.size(); i++) {
          points.add(new double[] {line.x(i), line.y(i)});
        }
        found.add(sides(points));
      }
    }
    return found;
  }

  @Test
  @Krav({"FX_R12.06", "FX_R14.19"})
  void aComputerShipIsDrawnWithItsClassesOutlineInTheEmbersColour() throws Exception {
    List<GamePane> drawn = new ArrayList<>();
    oneDrone("medel", drawn);
    java.nio.file.Path assets = java.nio.file.Path.of(System.getProperty("fysix.assets"));
    ShipDef drone =
        Formats.readShip(
            java.nio.file.Files.newInputStream(assets.resolve("data/ships/enemy-drone.json")),
            "drone");
    List<double[]> model = new ArrayList<>();
    drone.shape().forEach(p -> model.add(new double[] {p.x(), p.y()}));
    List<Double> droneSides = sides(model);
    assertEquals(List.of(), outlines(drawn.get(0), Palette.RED), "no computer ship yet");
    List<List<Double>> embers = outlines(drawn.get(1), Palette.RED);
    assertEquals(1, embers.size(), "one outline in the embers' colour: " + embers);
    assertEquals(droneSides.size(), embers.get(0).size(), "the drone's corners");
    for (int i = 0; i < droneSides.size(); i++) {
      assertEquals(droneSides.get(i), embers.get(0).get(i), 0.01, "the drone's side " + i);
    }
  }

  @Test
  @Krav("FX_R09.01.04")
  void onTheWaveLevelThePlayersStartOnThePlanetUnhurtAndTheirSharedPadIsNoOnesColour() {
    // Two players together on Vågbrytaren, before the first wave: both have come to rest landed
    // and whole, not fallen onto the planet's slope (bildgranskare W6, B2), and the pad of the
    // team they share is drawn in the light of no one player (B3).
    GameSessionTest.Game game = new GameSessionTest.Game();
    game.press("Enter");
    game.select("Läge");
    for (int i = 0; i < 3; i++) {
      game.press("Right");
    }
    assertEquals("Vågor", game.value("Läge"));
    assertEquals("Vågbrytaren", game.value("Bana"));
    game.select("Starta");
    game.press("Enter");
    for (int f = 0; f < 60 * 4; f++) {
      game.session.frame(1.0 / 60);
    }
    var view = game.session.view();
    for (int slot = 0; slot < 2; slot++) {
      assertTrue(view.ship(slot).landed(), "player " + (slot + 1) + ": " + view.ship(slot));
      assertEquals(100, view.status(slot).hull(), 1e-9, "player " + (slot + 1) + " is unhurt");
    }
    List<DrawList.Polyline> tops = new ArrayList<>();
    for (DrawList.Shape shape : game.session.panes(1280, 720).get(0).scene().shapes()) {
      if (shape instanceof DrawList.Polyline line
          && !line.closed()
          && line.size() == 2
          && line.y(0) == line.y(1)
          && line.strength() == 1f) {
        tops.add(line);
      }
    }
    assertEquals(1, tops.size(), "the pad's top");
    assertEquals(Palette.WHITE, tops.get(0).colour(), "the shared team's pad");
    // The first wave comes after 5 s. The line that it has come lasts waves.bannerSeconds (3 s):
    // six samples half a second apart, give or take one, while the wave lasts longer (krav.md W6,
    // N4).
    int announced = 0;
    int underWay = 0;
    for (int f = 0; f < 60 * 8; f++) {
      game.session.frame(1.0 / 60);
      if (f % 30 == 0) {
        List<String> now = game.session.panes(1280, 720).get(0).hud().get(0).lines();
        announced += now.stream().anyMatch(l -> l.startsWith("Våg 1 av 6 är här!")) ? 1 : 0;
        underWay += now.stream().anyMatch(l -> l.startsWith("Våg 1 av 6   Fiender kvar")) ? 1 : 0;
      }
    }
    assertTrue(underWay > 8, "the wave lasts longer than its line: " + underWay + " samples");
    assertTrue(announced >= 5 && announced <= 7, "the line stays 3 s: " + announced + " samples");
  }

  @Test
  @Krav("FX_R09.01.04")
  void eachWaveOfTheShippedLevelIsHarderThanTheOneBefore() throws java.io.IOException {
    java.nio.file.Path assets = java.nio.file.Path.of(System.getProperty("fysix.assets"));
    LevelDef level =
        Formats.readLevel(
            java.nio.file.Files.newInputStream(assets.resolve("levels/vagbrytaren.json")),
            "levels/vagbrytaren.json");
    Map<String, ShipDef> classes = new java.util.LinkedHashMap<>();
    for (String type : List.of("drone", "fighter", "bomber", "minelayer")) {
      String path = "data/ships/enemy-" + type + ".json";
      ShipDef ship =
          Formats.readShip(java.nio.file.Files.newInputStream(assets.resolve(path)), path);
      classes.put(ship.id(), ship);
    }
    double strength = 0;
    assertTrue(level.waves().size() >= 5, "waves enough to grow: " + level.waves().size());
    for (int w = 0; w < level.waves().size(); w++) {
      double hulls = 0;
      for (String group : level.waves().get(w).groups()) {
        for (EnemyDef enemy : level.enemies()) {
          if (enemy.group().equals(group)) {
            hulls += classes.get(enemy.ship()).hull() + classes.get(enemy.ship()).shield();
          }
        }
      }
      assertTrue(hulls > strength, "wave " + (w + 1) + " is stronger: " + hulls + " > " + strength);
      strength = hulls;
    }
  }

  @Test
  @Krav({"FX_R09.01.04", "FX_R18.09"})
  void fourSeatsFlyTheWavesTogetherAndTheMatchPlaysBack() {
    GameSessionTest.Game game = new GameSessionTest.Game();
    game.press("Enter");
    game.select("Läge");
    for (int i = 0; i < 3; i++) {
      game.press("Right");
    }
    for (int seat = 3; seat <= 4; seat++) {
      game.selectNth("Spelare " + seat, 1);
      // From no one, round to a person.
      game.press("Right");
      assertEquals("människa", game.value("Spelare " + seat));
    }
    game.select("Starta");
    game.press("Enter");
    assertTrue(game.session.matchVisible());
    for (int f = 0; f < 60; f++) {
      game.session.frame(GameSessionTest.FRAME);
    }
    List<String> shown = new ArrayList<>();
    for (GamePane pane : game.session.panes(1280, 720)) {
      for (HudBlock block : pane.hud()) {
        shown.add(block.lines().get(block.lines().size() - 2));
      }
    }
    assertEquals(
        java.util.Collections.nCopies(4, "Liv 3   Överlev vågorna"),
        shown,
        "four players, each with the lives of the waves");
    // The first wave comes after five seconds; a while into it the match is left, and its
    // recording, the computer's ships' controls with the players', plays back to the same end.
    for (int f = 0; f < 60 * 12; f++) {
      game.session.frame(GameSessionTest.FRAME);
    }
    assertTrue(game.session.view().shipCount() > 4, "the computer's slots after the players'");
    for (int slot = 0; slot < 4; slot++) {
      assertEquals(
          game.session.view().status(0).team(),
          game.session.view().status(slot).team(),
          "the four seats fly for one team");
    }
    assertTrue(
        game.session.view().status(4).team() != game.session.view().status(0).team(),
        "the computer's ship is of another");
    assertTrue(
        !game.session.view().status(4).destroyed(), "the first wave's first ship is in play");
    game.press("Escape");
    game.select("Avbryt matchen");
    game.press("Enter");
    net.force2dev.fysix2.session.api.Replay recorded = game.recordings.get(0);
    assertTrue(recorded.header().setup().startsWith("waves levels/vagbrytaren.json "));
    assertEquals(
        recorded.endHash(),
        net.force2dev.fysix2.clientcore.internal.DuelRecording.play(
            GameSessionTest.data(Map.of()),
            "test-build",
            net.force2dev.fysix2.session.api.Replay.read(recorded.write())),
        "it plays back, without the bots, to the same end");
  }
}
