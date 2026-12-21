package net.force2dev.fysix2.clientcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.force2dev.fysix2.clientcore.api.InterfaceDrawing;
import net.force2dev.fysix2.clientcore.api.MenuScreen;
import net.force2dev.fysix2.clientcore.internal.MenuLooks;
import net.force2dev.fysix2.clientcore.internal.Texts;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * Every screen of the menus and a match fits from the smallest window, 1024 by 640, in Swedish and
 * in English, at the standard, a larger and the largest text size (FX_R16.18, docs/adr/0103):
 * nothing passes an edge, reaches the key help or the column beside it, and nothing is cut with
 * "..." ({@link ScreenFit}). What a window has no room for is read on to with the keys, every line
 * and row of it (docs/adr/0103, addendum 2026-12-11). The screens are walked with the shipped
 * texts, as a player reaches them with the keys.
 */
class ScreenWalkFitTest {

  /** The window the game opens with, and the smallest. */
  private static final int[][] WINDOWS = {{1280, 720}, {1024, 640}};

  /** The tester's file that opens every mission of the shipped campaign. */
  private static byte[] allOpen() {
    try {
      return java.nio.file.Files.readAllBytes(
          java.nio.file.Path.of(System.getProperty("fysix.assets"))
              .resolveSibling("tools/playtest/framsteg-alla-oppna.json"));
    } catch (java.io.IOException e) {
      throw new java.io.UncheckedIOException(e);
    }
  }

  /** The standard text size, one between, and the largest the settings offer. */
  private static final double[] SIZES = {1.0, 1.5, 2.0};

  /** What one walk found. */
  private static final class Walk {
    final GameSessionTest.Game game;
    final Texts texts;
    final double size;
    final String language;
    final List<String> faults = new ArrayList<>();
    final int[][] windows;

    /** Every text drawn on the screens looked at and read through, without its padding. */
    final java.util.Set<String> drawn = new java.util.LinkedHashSet<>();

    int screens;
    int readOn;

    Walk(String language, double size, Map<String, byte[]> files) {
      this(language, size, files, new MemoryHome());
    }

    Walk(String language, double size, Map<String, byte[]> files, MemoryHome home) {
      this(language, size, files, home, WINDOWS);
    }

    Walk(
        String language, double size, Map<String, byte[]> files, MemoryHome home, int[][] windows) {
      this.windows = windows;
      this.language = language;
      this.size = size;
      this.texts = ClientFixtures.texts(language);
      this.game =
          new GameSessionTest.Game(
              files, LanguageTest.speaking(language, size), System.getLogger("test"), home);
    }

    String text(String key) {
      return texts.get(key);
    }

    /** Measures the screen shown now in both windows. */
    void look(String where) {
      screens++;
      for (int[] window : windows) {
        String at = language + " " + size + " " + window[0] + "x" + window[1] + " " + where + ": ";
        MenuScreen menu = game.session.menu(window[0], window[1]);
        if (menu != null) {
          view(menu, window);
          // The drawing the game shows: the menu, and beside the setup's panels its picture.
          ScreenFit.faults(
                  game.session.menuDrawing(window[0], window[1]), window[0], window[1], size)
              .forEach(f -> faults.add(at + f));
          readThrough(at, window);
        }
        ScreenFit.faults(game.session.panes(window[0], window[1]), size)
            .forEach(f -> faults.add(at + f));
        ScreenFit.cuts(game.session.panes(window[0], window[1])).forEach(f -> faults.add(at + f));
      }
    }

    /**
     * Reads on, with the keys, through what a menu has no room for in a window, measuring each
     * step, and back again, so that the walk goes on from where it was. What the menu says stands
     * below what is shown (or above, on the briefing's board, which shows its latest lines) must be
     * reached, a line or row a press: nothing is left out where the player cannot reach it.
     */
    void readThrough(String at, int[] window) {
      MenuScreen menu = game.session.menu(window[0], window[1]);
      boolean back = ScreenFit.below(menu) == 0;
      String on = back ? "Up" : "Down";
      String undo = back ? "Down" : "Up";
      int hidden = back ? ScreenFit.above(menu) : ScreenFit.below(menu);
      if (hidden == 0) {
        return;
      }
      readOn++;
      int presses = 0;
      List<String> before = view(menu, window);
      // Down moves the choice to the last row before it reads on: at most a press a row.
      for (int limit = hidden + menu.rows().size() + 60; hidden > 0 && presses < limit; ) {
        game.press(on);
        presses++;
        menu = game.session.menu(window[0], window[1]);
        hidden = back ? ScreenFit.above(menu) : ScreenFit.below(menu);
        ScreenFit.faults(menu, window[0], window[1], size)
            .forEach(f -> faults.add(at + "read on: " + f));
        // Each press reads on a line or moves the choice: what is shown changes.
        List<String> now = view(menu, window);
        if (!now.isEmpty() && now.equals(before)) {
          faults.add(at + "read on: a press showed nothing new: " + now);
        }
        before = now;
      }
      if (hidden > 0) {
        faults.add(at + hidden + " lines or rows not reached in " + presses + " presses");
      }
      for (int p = 0; p < presses; p++) {
        game.session.menu(window[0], window[1]);
        game.press(undo);
      }
    }

    /**
     * What a menu shows in a window, but for the lines that tell what stands above and below: each
     * text where it stands and in its colour, which shows the choice. Each text is kept in {@link
     * #drawn}.
     */
    List<String> view(MenuScreen menu, int[] window) {
      List<String> view = new ArrayList<>();
      for (InterfaceDrawing.Text text : MenuLooks.draw(menu, window[0], window[1], size).texts()) {
        drawn.add(text.text().strip());
        if (!ScreenFit.marker(text.text())) {
          view.add(text.text() + "@" + text.left() + "," + text.top() + " " + text.colour());
        }
      }
      return view;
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

  /**
   * With two profiles: a profile's page, with the looks it wears (docs/adr/0106), and the table of
   * a tournament between them.
   */
  private static void walkTheProfiles(Walk walk) {
    walk.open("main.profiles");
    walk.game.select("Anna");
    walk.game.press("Enter");
    walk.look("a profile's page");
    walk.game.press("Escape");
    walk.game.press("Escape");
    walk.open("main.tournament");
    walk.look("a tournament's setup");
    for (String[] entrant : List.of(new String[] {"1", "Anna"}, new String[] {"2", "Bo"})) {
      String row = walk.texts.format("tournament.entrant", Integer.parseInt(entrant[0]));
      walk.game.select(row);
      for (int i = 0; i < 30 && !walk.game.value(row).equals(entrant[1]); i++) {
        walk.game.press("Right");
      }
    }
    walk.open("tournament.start");
    assertEquals(walk.text("tournament.title"), walk.game.menu().title());
    walk.look("a tournament's table");
  }

  /**
   * Flykten (docs/adr/0104), with every mission open: its briefing, its displays as the star
   * explodes, and its results when the wave has caught the ship that waited.
   */
  private static void walkFlykten(Walk walk) {
    walk.open("main.play");
    walk.select("setup.mode");
    for (int i = 0;
        i < 10 && !walk.game.value(walk.text("setup.mode")).equals(walk.text("setup.mission"));
        i++) {
      walk.game.press("Right");
    }
    walk.select("setup.missionRow");
    // Its name in the language walked (FX_R16.09).
    String name = walk.language.equals("en") ? "The Escape" : "Flykten";
    for (int i = 0;
        i < 20 && !walk.game.value(walk.text("setup.missionRow")).startsWith(name);
        i++) {
      walk.game.press("Right");
    }
    assertTrue(walk.game.value(walk.text("setup.missionRow")).startsWith(name));
    walk.look("Flykten's setup");
    walk.open("setup.start");
    walk.look("Flykten's briefing");
    walk.game.press("Enter");
    for (int f = 0; f < 7 * 60; f++) {
      walk.game.session.frame(GameSessionTest.FRAME);
    }
    walk.look("Flykten's displays");
    walk.game.playUntilResults(60);
    for (int f = 0; f < 1200; f++) {
      walk.game.session.frame(GameSessionTest.FRAME);
    }
    walk.look("Flykten's results");
  }

  /**
   * Every shipped mission's setup and its briefing typed out whole, every mission open, in the
   * language walked (FX_R16.09).
   */
  private static void walkEveryBriefing(Walk walk) {
    walk.open("main.play");
    walk.select("setup.mode");
    for (int i = 0;
        i < 10 && !walk.game.value(walk.text("setup.mode")).equals(walk.text("setup.mission"));
        i++) {
      walk.game.press("Right");
    }
    walk.select("setup.missionRow");
    java.util.Set<String> seen = new java.util.LinkedHashSet<>();
    while (seen.add(walk.game.value(walk.text("setup.missionRow")))) {
      String name = walk.game.value(walk.text("setup.missionRow"));
      walk.look(name + "'s setup");
      walk.open("setup.start");
      // The board types the briefing out; a minute types the longest whole.
      walk.game.session.frame(60);
      walk.look(name + "'s briefing");
      walk.game.press("Escape");
      walk.select("setup.missionRow");
      walk.game.press("Right");
    }
    assertEquals(13, seen.size(), "the shipped missions: " + seen);
  }

  @Test
  @org.junit.jupiter.api.Tag("slow")
  @Krav({"FX_R16.18", "FX_R16.09"})
  void everyShippedMissionsBriefingFitsTheSmallestWindowInBothLanguagesAtEveryTextSize() {
    List<String> faults = new ArrayList<>();
    for (String language : List.of("sv", "en")) {
      for (double size : SIZES) {
        MemoryHome open = new MemoryHome();
        open.files.put("framsteg.json", allOpen());
        Walk walk = new Walk(language, size, GameSessionTest.shipped(), open);
        walkEveryBriefing(walk);
        faults.addAll(walk.faults);
      }
    }
    assertEquals(List.of(), faults, faults.size() + " faults");
  }

  @Test
  @Krav("FX_R16.18")
  void everyScreenFitsTheSmallestWindowInBothLanguagesAtEveryTextSizeUpToTheLargest() {
    List<String> faults = new ArrayList<>();
    int screens = 0;
    int readOn = 0;
    for (String language : List.of("sv", "en")) {
      for (double size : SIZES) {
        Walk menus = new Walk(language, size, Map.of());
        walkTheMenus(menus);
        walkAMatch(menus);
        Walk mission =
            new Walk(
                language, size, Map.of("missions/prov.json", MissionGameTest.wonAfterASecond()));
        walkAMission(mission);
        Walk profiles = new Walk(language, size, Map.of(), TournamentGameTest.annaAndBo());
        walkTheProfiles(profiles);
        MemoryHome open = new MemoryHome();
        open.files.put("framsteg.json", allOpen());
        Walk flykten = new Walk(language, size, GameSessionTest.shipped(), open);
        walkFlykten(flykten);
        for (Walk walk : List.of(menus, mission, profiles, flykten)) {
          faults.addAll(walk.faults);
          screens += walk.screens;
          readOn += walk.readOn;
        }
      }
    }
    assertTrue(screens > 120, "screens looked at: " + screens);
    // Text the window has no room for, at the larger sizes, is read on to with the keys.
    assertTrue(readOn > 0, "screens read on through: " + readOn);
    assertEquals(List.of(), faults, faults.size() + " faults");
  }

  @Test
  @Krav("FX_R16.18")
  void aTournamentsTableIsReadThroughRowByRowWhereTheWindowHasRoomForOneLine() {
    // At the largest text size these windows have room for one line under the rows: each row of
    // the table must come into view in its turn (docs/adr/0128).
    Walk walk =
        new Walk(
            "sv",
            2.0,
            Map.of(),
            TournamentGameTest.annaAndBo(),
            new int[][] {{1024, 680}, {1280, 680}});
    walkTheProfiles(walk);
    assertTrue(walk.readOn > 0, "read on through: " + walk.readOn);
    for (String name : List.of("Anna", "Bo")) {
      assertTrue(
          walk.drawn.stream().anyMatch(t -> t.matches("\\d+\\. " + name)),
          name + "'s row of the table drawn: " + walk.drawn);
    }
    assertEquals(List.of(), walk.faults, walk.faults.size() + " faults");
  }
}
