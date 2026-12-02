package net.force2dev.fysix2.clientcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.force2dev.fysix2.clientcore.api.GamePane;
import net.force2dev.fysix2.clientcore.api.HudBlock;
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
  @Krav({"FX_R09.01.04", "FX_R16.04"})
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
