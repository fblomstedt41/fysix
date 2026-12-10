package net.force2dev.fysix2.clientcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.force2dev.fysix2.clientcore.api.MenuScreen;
import net.force2dev.fysix2.clientcore.internal.Texts;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * Every screen of the menus and a match fits from the smallest window, 1024 by 640, in Swedish and
 * in English, at the standard, a larger and the largest text size (FX_R16.18, docs/adr/0103):
 * nothing passes an edge, reaches the key help or the column beside it ({@link ScreenFit}). The
 * screens are walked with the shipped texts, as a player reaches them with the keys.
 */
class ScreenWalkFitTest {

  /** The window the game opens with, and the smallest. */
  private static final int[][] WINDOWS = {{1280, 720}, {1024, 640}};

  /** The standard text size, one between, and the largest the settings offer. */
  private static final double[] SIZES = {1.0, 1.5, 2.0};

  /** What one walk found. */
  private static final class Walk {
    final GameSessionTest.Game game;
    final Texts texts;
    final double size;
    final String language;
    final List<String> faults = new ArrayList<>();
    int screens;

    Walk(String language, double size, Map<String, byte[]> files) {
      this.language = language;
      this.size = size;
      this.texts = ClientFixtures.texts(language);
      this.game =
          new GameSessionTest.Game(
              files, LanguageTest.speaking(language, size), System.getLogger("test"));
    }

    String text(String key) {
      return texts.get(key);
    }

    /** Measures the screen shown now in both windows. */
    void look(String where) {
      screens++;
      for (int[] window : WINDOWS) {
        String at = language + " " + size + " " + window[0] + "x" + window[1] + " " + where + ": ";
        MenuScreen menu = game.session.menu(window[0], window[1]);
        if (menu != null) {
          ScreenFit.faults(menu, window[0], window[1], size).forEach(f -> faults.add(at + f));
        }
        ScreenFit.faults(game.session.panes(window[0], window[1]), size)
            .forEach(f -> faults.add(at + f));
      }
    }

    void select(String key) {
      game.select(text(key));
    }

    void open(String key) {
      select(key);
      game.press("Enter");
    }
  }

  private static void walkTheMenus(Walk walk) {
    walk.look("main menu");
    walk.open("main.play");
    walk.look("setup");
    // Every mode's setup: the duel, the race, the race to the finish, the waves, a mission and the
    // team modes.
    walk.select("setup.mode");
    for (int mode = 0; mode < 10; mode++) {
      walk.game.press("Right");
      walk.look("setup of mode " + walk.game.value(walk.text("setup.mode")));
    }
    walk.game.press("Escape");
    walk.open("main.tournament");
    walk.look("tournament");
    walk.game.press("Escape");
    walk.open("main.settings");
    walk.look("settings");
    walk.game.select(walk.texts.format("controls.title", 1));
    walk.game.press("Enter");
    walk.look("controls of player 1");
    walk.game.press("Escape");
    walk.game.select(walk.texts.format("controls.title", 3));
    walk.game.press("Enter");
    walk.look("controls of player 3, on a gamepad");
    walk.game.press("Escape");
    walk.open("keyTest.title");
    walk.look("key tester");
    walk.game.press("Escape");
    walk.game.press("Escape");
    walk.open("main.profiles");
    walk.look("profiles");
    walk.game.press("Escape");
    walk.open("main.credits");
    walk.look("credits");
    walk.game.press("Escape");
  }

  private static void walkAMatch(Walk walk) {
    walk.open("main.play");
    walk.game.select(walk.texts.format("player.name", 2));
    walk.game.press("Right");
    walk.open("setup.start");
    assertTrue(walk.game.session.matchVisible());
    for (int f = 0; f < 120; f++) {
      walk.game.session.frame(GameSessionTest.FRAME);
    }
    walk.look("a duel's displays");
    walk.game.press("Escape");
    walk.look("pause");
  }

  private static void walkAMission(Walk walk) {
    walk.open("main.play");
    walk.select("setup.mode");
    for (int i = 0;
        i < 10 && !walk.game.value(walk.text("setup.mode")).equals(walk.text("setup.mission"));
        i++) {
      walk.game.press("Right");
    }
    walk.open("setup.start");
    walk.look("briefing");
    walk.game.press("Enter");
    walk.game.session.frame(GameSessionTest.FRAME);
    walk.look("a mission's displays");
    walk.game.playUntilResults(10);
    for (int f = 0; f < 1200; f++) {
      walk.game.session.frame(GameSessionTest.FRAME);
    }
    walk.look("a mission's results");
  }

  @Test
  @Krav("FX_R16.18")
  void everyScreenFitsTheSmallestWindowInBothLanguagesAtEveryTextSizeUpToTheLargest() {
    List<String> faults = new ArrayList<>();
    int screens = 0;
    for (String language : List.of("sv", "en")) {
      for (double size : SIZES) {
        Walk menus = new Walk(language, size, Map.of());
        walkTheMenus(menus);
        walkAMatch(menus);
        Walk mission =
            new Walk(
                language, size, Map.of("missions/prov.json", MissionGameTest.wonAfterASecond()));
        walkAMission(mission);
        faults.addAll(menus.faults);
        faults.addAll(mission.faults);
        screens += menus.screens + mission.screens;
      }
    }
    assertTrue(screens > 80, "screens looked at: " + screens);
    assertEquals(List.of(), faults, faults.size() + " faults");
  }
}
