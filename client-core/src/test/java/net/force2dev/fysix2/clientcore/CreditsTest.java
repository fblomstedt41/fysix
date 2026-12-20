package net.force2dev.fysix2.clientcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.force2dev.fysix2.clientcore.api.MenuScreen;
import net.force2dev.fysix2.clientcore.internal.Texts;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * The credits (FX_R16.13, docs/adr/0103): a screen from the main menu that names the game, the font
 * and its licence (FX_R16.17), and the libraries the game is built with, in both languages; every
 * line of it is reached in the smallest window at every text size (FX_R16.18).
 */
class CreditsTest {

  @Test
  @Krav({"FX_R16.13", "FX_R16.17"})
  void theCreditsNameTheGameTheFontAndItsLicenceAndTheLibrariesInBothLanguages() {
    for (String language : List.of("sv", "en")) {
      Texts texts = ClientFixtures.texts(language);
      GameSessionTest.Game game =
          new GameSessionTest.Game(
              Map.of(), LanguageTest.speaking(language), System.getLogger("test"));
      List<String> main =
          game.menu().rows().stream()
              .map(net.force2dev.fysix2.clientcore.api.MenuRow::label)
              .toList();
      assertEquals(texts.get("main.credits"), main.get(main.size() - 2), "before the way out");
      game.select(texts.get("main.credits"));
      game.press("Enter");
      MenuScreen credits = game.menu();
      assertEquals(texts.get("credits.title"), credits.title());
      String all = String.join(" ", credits.lines());
      for (String named :
          List.of(
              "Fysix 2",
              "Audiowide",
              "Titillium Web",
              "SIL Open Font License 1.1",
              "fonts/Audiowide-OFL.txt",
              "fonts/TitilliumWeb-OFL.txt",
              "libGDX",
              "LWJGL",
              "The FreeType Project")) {
        assertTrue(all.contains(named), language + ": the credits name " + named + ": " + all);
      }
      game.press("Escape");
      assertEquals(texts.get("main.title"), game.menu().title(), "Esc goes back");
      game.select(texts.get("main.credits"));
      game.press("Enter");
      game.press("Enter");
      assertEquals(texts.get("main.title"), game.menu().title(), "and so does its one row");
    }
  }

  @Test
  @Krav({"FX_R16.13", "FX_R16.17", "FX_R16.18"})
  void everyLineOfTheCreditsIsReachedInBothWindowsInBothLanguagesAtEveryTextSize() {
    for (String language : List.of("sv", "en")) {
      Texts texts = ClientFixtures.texts(language);
      for (double size : new double[] {1.0, 1.5, 2.0}) {
        for (int[] window : ScreenFit.WINDOWS) {
          GameSessionTest.Game game =
              new GameSessionTest.Game(
                  Map.of(), LanguageTest.speaking(language, size), System.getLogger("test"));
          game.select(texts.get("main.credits"));
          game.press("Enter");
          String where = language + " at " + size + " in " + window[0] + "x" + window[1];
          // Every line seen, reading on with Down until nothing stands below.
          Set<String> seen = new LinkedHashSet<>();
          MenuScreen credits = game.session.menu(window[0], window[1]);
          for (int press = 0; press < 80; press++) {
            assertEquals(List.of(), ScreenFit.faults(credits, window[0], window[1], size), where);
            // The text's lines in the order they are read; the one row, the way back, is not
            // part of it, however far down it stands.
            credits.lines().forEach(seen::add);
            seen.removeIf(ScreenFit::marker);
            if (ScreenFit.below(credits) == 0) {
              break;
            }
            game.press("Down");
            credits = game.session.menu(window[0], window[1]);
          }
          assertEquals(0, ScreenFit.below(credits), where + ": read to the end");
          String all = String.join(" ", seen);
          for (String part :
              List.of(
                  "credits.game",
                  "credits.font",
                  "credits.libraries",
                  "credits.sound",
                  "credits.freetype")) {
            assertTrue(all.contains(texts.get(part)), where + ": " + part + " whole in " + all);
          }
          assertTrue(all.contains("The FreeType Project"), where + ": FreeType's acknowledgement");
        }
      }
    }
  }
}
