package net.force2dev.fysix2.clientcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import net.force2dev.fysix2.clientcore.api.GamepadState;
import net.force2dev.fysix2.clientcore.api.PadControl;
import net.force2dev.fysix2.clientcore.internal.Texts;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * The menus' help lines name the buttons of the device the player steers the menus with (FX_R16.19,
 * docs/adr/0103): the keys while the keyboard is used, the gamepad's buttons once a gamepad is
 * used, and the keys again at the next key. The W8 play test found them naming only keys (`0099`).
 */
class HelpLinesTest {

  private static void padPress(GameSessionTest.Game game, PadControl button) {
    game.session.input().gamepad(1, new GamepadState(0f, 0f, 0f, 0f, EnumSet.of(button)));
    game.session.frame(GameSessionTest.FRAME);
    game.session.input().gamepad(1, GamepadState.IDLE);
    game.session.frame(GameSessionTest.FRAME);
  }

  /** Tilts the stick down and back, one step down in a menu. */
  private static void padDown(GameSessionTest.Game game) {
    game.session
        .input()
        .gamepad(1, new GamepadState(0f, -1f, 0f, 0f, EnumSet.noneOf(PadControl.class)));
    game.session.frame(GameSessionTest.FRAME);
    game.session.input().gamepad(1, GamepadState.IDLE);
    game.session.frame(GameSessionTest.FRAME);
  }

  private static void padSelect(GameSessionTest.Game game, String label) {
    for (int i = 0; i < 40 && !game.selected().equals(label); i++) {
      padDown(game);
    }
    assertEquals(label, game.selected());
  }

  /** Whether a help line names the gamepad's buttons for the menus and none of the keys. */
  private static void namesThePad(String help, Texts texts, String where) {
    assertTrue(help.contains(texts.get("pad.a")) || help.contains(texts.get("pad.start")), where);
    for (String key : List.of("Enter", "Esc")) {
      assertFalse(help.contains(key), where + " names a key: " + help);
    }
  }

  private static void namesTheKeys(String help, String where) {
    assertTrue(help.contains("Enter") || help.contains("Esc"), where + ": " + help);
    assertFalse(help.contains("Start"), where + " names a button: " + help);
  }

  @Test
  @Krav("FX_R16.19")
  void onceAGamepadMovesThroughTheMenusEveryHelpLineNamesItsButtonsInBothLanguages() {
    for (String language : List.of("sv", "en")) {
      Texts texts = ClientFixtures.texts(language);
      GameSessionTest.Game game =
          new GameSessionTest.Game(
              Map.of(), LanguageTest.speaking(language), System.getLogger("test"));
      namesTheKeys(game.menu().help(), language + " main menu, at the start");
      padDown(game);
      namesThePad(game.menu().help(), texts, language + " main menu");
      // Into the setup with A, and on into the settings and the key tester.
      padPress(game, PadControl.A);
      namesThePad(game.menu().help(), texts, language + " setup");
      assertTrue(game.menu().help().contains(texts.get("pad.start")), "the button that goes back");
      padPress(game, PadControl.START);
      padSelect(game, texts.get("main.settings"));
      padPress(game, PadControl.A);
      assertEquals(texts.get("settings.title"), game.menu().title());
      namesThePad(game.menu().help(), texts, language + " settings");
      // A match, paused from the pad.
      padPress(game, PadControl.START);
      padSelect(game, texts.get("main.play"));
      padPress(game, PadControl.A);
      padSelect(game, texts.get("setup.start"));
      padPress(game, PadControl.A);
      assertTrue(game.session.matchVisible());
      padPress(game, PadControl.START);
      assertEquals(texts.get("pause.title"), game.menu().title());
      namesThePad(game.menu().help(), texts, language + " pause");
      // A key goes back to the keys.
      game.press("Down");
      namesTheKeys(game.menu().help(), language + " pause after a key");
    }
  }

  @Test
  @Krav("FX_R16.19")
  void everyHelpLineHasAGamepadsWordingThatNamesItsButtons() {
    for (String language : List.of("sv", "en")) {
      Texts texts = ClientFixtures.texts(language);
      for (String key :
          List.of(
              "help.choose",
              "help.change",
              "help.briefing",
              "help.pause",
              "help.controls",
              "help.keyTest",
              "help.failed")) {
        namesTheKeys(texts.get(key), language + " " + key);
        String pad = texts.get(key + ".pad");
        assertTrue(
            pad.contains(texts.get("pad.a")) || pad.contains(texts.get("pad.start")),
            language + " " + key + ".pad: " + pad);
        assertFalse(pad.contains("Enter") || pad.contains("Esc"), language + " " + key + ".pad");
      }
    }
  }

  @Test
  @Krav("FX_R16.19")
  void theGamepadsHelpStaysWhenTheSettingsOrAMatchAreLeftWithTheGamepad() {
    Texts texts = ClientFixtures.texts("sv");
    GameSessionTest.Game game = new GameSessionTest.Game();
    padSelect(game, texts.get("main.settings"));
    padPress(game, PadControl.A);
    padPress(game, PadControl.START);
    assertEquals(texts.get("main.title"), game.menu().title());
    namesThePad(game.menu().help(), texts, "the main menu after the settings");
    padSelect(game, texts.get("main.play"));
    padPress(game, PadControl.A);
    padSelect(game, texts.get("setup.start"));
    padPress(game, PadControl.A);
    padPress(game, PadControl.START);
    padSelect(game, texts.get("pause.abandon"));
    padPress(game, PadControl.A);
    assertFalse(game.session.matchVisible(), "the match is left");
    namesThePad(game.menu().help(), texts, "the menu after the match");
  }

  /**
   * The keys a keyboard's help line may name, as each language writes them, and the menu keys each
   * stands for: the arrows, Enter and Escape, which always act in the menus (InputMapper's menu
   * keys). And the gamepad's: the stick's steps, A and Start.
   */
  private static final Map<String, List<String>> KEYS =
      Map.of(
          "sv", List.of("Upp/ned", "Vänster/höger", "Enter", "Esc"),
          "en", List.of("Up/Down", "Left/Right", "Enter", "Esc"));

  private static final Map<String, List<String>> PAD =
      Map.of(
          "sv", List.of("Spaken upp/ned", "Spaken åt sidan", "A", "Start"),
          "en", List.of("Stick up/down", "Stick left/right", "A", "Start"));

  @Test
  @Krav({"FX_R02.07", "FX_R16.19"})
  void everyHelpLineNamesOnlyTheKeysAndButtonsThatActInTheMenus() {
    for (String language : List.of("sv", "en")) {
      Texts texts = ClientFixtures.texts(language);
      for (String key :
          List.of(
              "help.choose",
              "help.change",
              "help.briefing",
              "help.pause",
              "help.controls",
              "help.keyTest",
              "help.failed",
              "name.help")) {
        held(texts.get(key), KEYS.get(language), language + " " + key);
        if (!key.equals("name.help")) {
          held(texts.get(key + ".pad"), PAD.get(language), language + " " + key + ".pad");
        }
      }
    }
  }

  /** Each part of a help line, "key: what it does", names one of the keys given. */
  private static void held(String help, List<String> keys, String where) {
    for (String part : help.split("  ·  ", -1)) {
      int colon = part.indexOf(':');
      if (colon < 0) {
        // A part without a key: what to do, such as "Hold the keys you want to use together".
        continue;
      }
      assertTrue(keys.contains(part.substring(0, colon)), where + " names " + part);
    }
  }

  @Test
  @Krav("FX_R16.19")
  void everyMenuReachedWithTheGamepadAloneNamesItsButtons() {
    Texts texts = ClientFixtures.texts("sv");
    GameSessionTest.Game game =
        new GameSessionTest.Game(
            Map.of("missions/prov.json", MissionGameTest.wonAfterASecond()),
            InputMapperTest.shipped(),
            System.getLogger("test"));
    padDown(game);
    for (String[] way :
        List.of(
            new String[] {"main.settings", "controls 1"},
            new String[] {"main.settings", "keyTest.title"},
            new String[] {"main.profiles", ""},
            new String[] {"main.profiles", "profiles.ranking"},
            new String[] {"main.credits", ""},
            new String[] {"main.tournament", ""})) {
      padSelect(game, texts.get(way[0]));
      padPress(game, PadControl.A);
      if (way[1].equals("controls 1")) {
        padSelect(game, texts.format("controls.title", 1));
        padPress(game, PadControl.A);
      } else if (!way[1].isEmpty()) {
        padSelect(game, texts.get(way[1]));
        padPress(game, PadControl.A);
      }
      namesThePad(game.menu().help(), texts, game.menu().title());
      while (!game.menu().title().equals(texts.get("main.title"))) {
        padPress(game, PadControl.START);
      }
    }
    // A mission's briefing and results, reached and played with the gamepad alone.
    padSelect(game, texts.get("main.play"));
    padPress(game, PadControl.A);
    padSelect(game, texts.get("setup.mode"));
    for (int i = 0;
        i < 10 && !game.value(texts.get("setup.mode")).equals(texts.get("setup.mission"));
        i++) {
      game.session.input().gamepad(1, InputMapperTest.pad(1f, 0f, 0f));
      game.session.frame(GameSessionTest.FRAME);
      game.session.input().gamepad(1, GamepadState.IDLE);
      game.session.frame(GameSessionTest.FRAME);
    }
    padSelect(game, texts.get("setup.start"));
    padPress(game, PadControl.A);
    namesThePad(game.menu().help(), texts, "the briefing");
    padPress(game, PadControl.A);
    game.playUntilResults(10);
    namesThePad(game.menu().help(), texts, "the results");
  }

  /** Tilts the stick right and back: the value of the chosen row one step on. */
  private static void padRight(GameSessionTest.Game game) {
    game.session.input().gamepad(1, InputMapperTest.pad(1f, 0f, 0f));
    game.session.frame(GameSessionTest.FRAME);
    game.session.input().gamepad(1, GamepadState.IDLE);
    game.session.frame(GameSessionTest.FRAME);
  }

  @Test
  @Krav("FX_R16.19")
  void aProfilesPageAndTheTournamentsTableReachedWithTheGamepadAloneNameItsButtons() {
    Texts texts = ClientFixtures.texts("sv");
    GameSessionTest.Game game =
        new GameSessionTest.Game(
            Map.of(), null, System.getLogger("test"), TournamentGameTest.annaAndBo());
    padDown(game);
    padSelect(game, texts.get("main.profiles"));
    padPress(game, PadControl.A);
    padSelect(game, "Anna");
    padPress(game, PadControl.A);
    assertEquals("Anna", game.menu().title(), "a profile's page");
    namesThePad(game.menu().help(), texts, "a profile's page");
    while (!game.menu().title().equals(texts.get("main.title"))) {
      padPress(game, PadControl.START);
    }
    padSelect(game, texts.get("main.tournament"));
    padPress(game, PadControl.A);
    for (String[] entrant : List.of(new String[] {"1", "Anna"}, new String[] {"2", "Bo"})) {
      String row = texts.format("tournament.entrant", Integer.parseInt(entrant[0]));
      padSelect(game, row);
      for (int i = 0; i < 30 && !game.value(row).equals(entrant[1]); i++) {
        padRight(game);
      }
      assertEquals(entrant[1], game.value(row));
    }
    padSelect(game, texts.get("tournament.start"));
    padPress(game, PadControl.A);
    assertEquals(texts.get("tournament.title"), game.menu().title(), "the tournament's table");
    namesThePad(game.menu().help(), texts, "the tournament's table");
  }
}
