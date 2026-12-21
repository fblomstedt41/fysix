package net.force2dev.fysix2.clientcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.force2dev.fysix2.clientcore.api.GamePane;
import net.force2dev.fysix2.clientcore.api.Palette;
import net.force2dev.fysix2.format.api.Formats;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.sim.api.WorldView;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * The map over every kind of thing it draws and every kind of pane (FX_R16.08, docs/adr/0070, the
 * third audit). A level made here has walls of three, four and five corners, a pad, a door closed
 * and a door open, a body that stands still, one that circles a fixed point, one that circles the
 * still one and a moon that circles that one as it goes. It is played as a duel in a pane the two
 * players share, alone against the computer, and with the screen split; in each the map is read
 * whole and compared with the table in {@link MapPicture}.
 *
 * <p>The goals on the map, a door that is partly out and a pane with one player in a mission are
 * {@link GoalKindsTest}'s.
 */
class MapKindsTest {

  /** The first level the duel offers, which the level made here takes the place of. */
  private static final String LEVEL = "levels/tvillingarna.json";

  private static final String LEVEL_JSON =
      """
      {
        "formatVersion" : 7,
        "name" : "Kartprov",
        "width" : 4000.0,
        "height" : 2400.0,
        "walls" : [
          { "id" : "klippan", "points" : [ { "x" : 600, "y" : 300 }, { "x" : 900, "y" : 300 }, { "x" : 750, "y" : 560 } ], "material" : { "bounce" : 0.5, "friction" : 0.1, "damage" : 1 } },
          { "id" : "muren", "points" : [ { "x" : 1800, "y" : 2000 }, { "x" : 2300, "y" : 2000 }, { "x" : 2300, "y" : 2100 }, { "x" : 1800, "y" : 2100 } ], "material" : { "bounce" : 0.5, "friction" : 0.1, "damage" : 1 } },
          { "id" : "kilen", "points" : [ { "x" : 200, "y" : 1800 }, { "x" : 500, "y" : 1800 }, { "x" : 560, "y" : 2000 }, { "x" : 350, "y" : 2150 }, { "x" : 140, "y" : 2000 } ], "material" : { "bounce" : 0.5, "friction" : 0.1, "damage" : 1 } }
        ],
        "bodies" : [
          { "id" : "månen", "x" : 0, "y" : 0, "radius" : 20, "surfaceGravity" : 10, "falloff" : 2, "range" : 60, "orbit" : { "around" : "planeten", "centerX" : 0, "centerY" : 0, "radius" : 160, "periodSeconds" : 8, "phaseDegrees" : 90 }, "slingBonus" : 0, "star" : null },
          { "id" : "solen", "x" : 2700, "y" : 1300, "radius" : 110, "surfaceGravity" : 60, "falloff" : 2, "range" : 300, "orbit" : null, "slingBonus" : 0.1, "star" : null },
          { "id" : "planeten", "x" : 0, "y" : 0, "radius" : 50, "surfaceGravity" : 30, "falloff" : 2, "range" : 120, "orbit" : { "around" : "solen", "centerX" : 0, "centerY" : 0, "radius" : 600, "periodSeconds" : 30, "phaseDegrees" : 0 }, "slingBonus" : 0, "star" : null },
          { "id" : "kometen", "x" : 0, "y" : 0, "radius" : 30, "surfaceGravity" : 20, "falloff" : 2, "range" : 80, "orbit" : { "around" : null, "centerX" : 1200, "centerY" : 1750, "radius" : 350, "periodSeconds" : -20, "phaseDegrees" : 200 }, "slingBonus" : 0, "star" : null }
        ],
        "freeBodies" : [ ],
        "spawns" : [ { "x" : 1000, "y" : 1000, "headingDegrees" : 90 }, { "x" : 1300, "y" : 1000, "headingDegrees" : 90 }, { "x" : 500, "y" : 1300, "headingDegrees" : 90 }, { "x" : 3200, "y" : 2100, "headingDegrees" : 90 } ],
        "uniformGravity" : { "x" : 0, "y" : 0 },
        "deadlyWalls" : false,
        "description" : "En bana för kartans alla slag. Gravitationen är ett hinder: solen drar den som kommer nära.",
        "builder" : "Fysix",
        "edge" : "wall",
        "drag" : 0,
        "fuel" : "plenty",
        "modes" : [ "duel" ],
        "gravityRole" : "obstacle",
        "minView" : 160,
        "maxView" : 2400,
        "gravityPoints" : [ ],
        "pads" : [ { "id" : "plattan", "x" : 2000, "y" : 500, "width" : 160, "team" : -1, "services" : [ "fuel" ] } ],
        "zones" : [ ],
        "gates" : [ ],
        "turrets" : [ ],
        "pickups" : [ ],
        "containers" : [ ],
        "mines" : [ ],
        "enemies" : [ ],
        "paths" : [ ],
        "waves" : [ ],
        "doors" : [
          { "id" : "stängd", "x" : 3400, "y" : 200, "toX" : 3400, "toY" : 700, "width" : 20, "open" : false, "speed" : 100 },
          { "id" : "öppen", "x" : 3700, "y" : 300, "toX" : 3300, "toY" : 900, "width" : 20, "open" : true, "speed" : 100 }
        ],
        "cargo" : [ ]
      }
      """;

  /** The windows the panes are made for: wide, as the game opens, and tall. */
  private static final int[][] WINDOWS = {{1280, 720}, {800, 1200}};

  private static LevelDef level() {
    return Formats.readLevel(
        new ByteArrayInputStream(LEVEL_JSON.getBytes(StandardCharsets.UTF_8)), LEVEL);
  }

  private static GameSessionTest.Game game() {
    GameSessionTest.Game game =
        new GameSessionTest.Game(
            Map.of(LEVEL, LEVEL_JSON.getBytes(StandardCharsets.UTF_8)),
            InputMapperTest.shipped(),
            System.getLogger("test"));
    assertEquals("Fysix 2", game.menu().title(), game.menu().lines().toString());
    return game;
  }

  /** Starts a duel on the level from the main menu, the second seat a person or the computer. */
  private static void duel(GameSessionTest.Game game, boolean againstTheComputer) {
    game.select("Spela");
    game.press("Enter");
    assertEquals("Kartprov", game.value("Bana"));
    game.selectNth("Spelare 2", 1);
    for (int i = 0; i < 8 && game.value("Spelare 2").startsWith("bot") != againstTheComputer; i++) {
      game.press(againstTheComputer ? "Right" : "Left");
    }
    assertEquals(againstTheComputer ? "bot Bruno, lätt" : "människa", game.value("Spelare 2"));
    game.select("Starta");
    game.press("Enter");
    assertTrue(game.session.matchVisible());
  }

  private static void leave(GameSessionTest.Game game) {
    game.press("Escape");
    game.select("Avbryt matchen");
    game.press("Enter");
    assertEquals("Fysix 2", game.menu().title());
  }

  /** The panes while the keys named are held, for one frame; N is player 1's map and Tab 2's. */
  private static List<GamePane> held(GameSessionTest.Game game, int[] window, String... keys) {
    for (String key : keys) {
      game.session.input().keyDown(key);
    }
    game.session.frame(GameSessionTest.FRAME);
    List<GamePane> panes = game.session.panes(window[0], window[1]);
    for (String key : keys) {
      game.session.input().keyUp(key);
    }
    return panes;
  }

  private static boolean isTheWorld(GamePane pane) {
    return !pane.overlay().shapes().isEmpty();
  }

  /** Each slot's colour: that of its display. */
  private static List<Palette> colours(List<GamePane> panes) {
    List<Palette> colours = new ArrayList<>();
    for (GamePane pane : panes) {
      pane.hud().forEach(block -> colours.add(block.colour()));
    }
    return colours;
  }

  @Test
  @Krav("FX_R16.08")
  void inAPaneTwoPlayersShareTheMapIsShownWhenEitherHoldsTheKeyAndRingsBothEachInItsColour() {
    GameSessionTest.Game game = game();
    LevelDef level = level();
    duel(game, false);
    for (int round = 0; round < 2; round++) {
      for (int[] window : WINDOWS) {
        for (String[] keys : new String[][] {{"N"}, {"Tab"}, {"N", "Tab"}}) {
          List<GamePane> panes = held(game, window, keys);
          WorldView view = game.session.view();
          assertEquals(1, panes.size(), "the two fly close: one pane for both");
          List<Palette> colours = colours(panes);
          assertEquals(List.of(Palette.MINT, Palette.YELLOW), colours, "the players' colours");
          String when =
              "with " + String.join(" and ", keys) + " held in a window " + window[0] + " wide";
          MapPicture.assertShows(
              panes.get(0), level, view, List.of(), List.of(0, 1), colours, when);
        }
        // With the keys let go the world is back, with its radar.
        game.session.frame(GameSessionTest.FRAME);
        assertTrue(isTheWorld(game.session.panes(window[0], window[1]).get(0)));
      }
      // Four seconds on, the bodies have gone on round their orbits, and the map with them.
      for (int f = 0; f < 240; f++) {
        game.session.frame(GameSessionTest.FRAME);
      }
    }
  }

  @Test
  @Krav("FX_R16.08")
  void aloneAgainstTheComputerTheMapRingsThePlayerAndNotTheComputersShip() {
    GameSessionTest.Game game = game();
    LevelDef level = level();
    duel(game, true);
    for (int[] window : WINDOWS) {
      List<GamePane> panes = held(game, window, "N");
      WorldView view = game.session.view();
      assertEquals(1, panes.size());
      List<Palette> colours = colours(panes);
      assertEquals(2, colours.size(), "a display for each ship");
      MapPicture.assertShows(
          panes.get(0), level, view, List.of(), List.of(0), colours, "against the computer");
      // The second seat's map key is no one's: the computer holds no keys.
      panes = held(game, window, "Tab");
      assertTrue(isTheWorld(panes.get(0)), "the world, when only the second seat's key is held");
    }
  }

  @Test
  @Krav("FX_R16.08")
  void withTheScreenSplitEachPanesMapIsItsOwnPlayersAndTheOtherPaneKeepsTheWorld() {
    GameSessionTest.Game game = game();
    LevelDef level = level();
    // The screen is split from the start, by the setting, though the two fly close.
    game.select("Inställningar");
    game.press("Enter");
    game.select("Delad skärm från början");
    assertEquals("av", game.value("Delad skärm från början"));
    game.press("Right");
    assertEquals("på", game.value("Delad skärm från början"));
    game.press("Escape");
    duel(game, false);
    for (int[] window : WINDOWS) {
      for (String[] keys : new String[][] {{"N"}, {"Tab"}, {"N", "Tab"}}) {
        List<GamePane> panes = held(game, window, keys);
        WorldView view = game.session.view();
        assertEquals(2, panes.size(), "a pane for each player");
        List<Palette> colours = colours(panes);
        assertEquals(List.of(Palette.MINT, Palette.YELLOW), colours);
        for (int slot = 0; slot < 2; slot++) {
          boolean holds = List.of(keys).contains(slot == 0 ? "N" : "Tab");
          String when =
              "in the pane of player "
                  + (slot + 1)
                  + " with "
                  + String.join(" and ", keys)
                  + " held in a window "
                  + window[0]
                  + " wide";
          if (holds) {
            MapPicture.assertShows(
                panes.get(slot), level, view, List.of(), List.of(slot), colours, when);
          } else {
            assertTrue(isTheWorld(panes.get(slot)), "the world " + when);
          }
        }
      }
    }
    assertFalse(game.session.view().status(0).destroyed());
    leave(game);
  }
}
