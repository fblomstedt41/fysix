package net.force2dev.fysix2.clientcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;
import net.force2dev.fysix2.clientcore.api.MenuScreen;
import net.force2dev.fysix2.clientcore.api.TextMetrics;
import net.force2dev.fysix2.clientcore.internal.Texts;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * The credits (FX_R16.13, docs/adr/0103): a screen from the main menu that names the game, the font
 * and its licence (FX_R16.17), and the libraries the game is built with, in both languages, whole
 * in the smallest window at the largest text size.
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
              "Titillium Web",
              "SIL Open Font License 1.1",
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
  @Krav("FX_R16.13")
  void theCreditsAreWrappedToTheWindowWholeAtTheStandardSizeAndFitAtTheLargest() {
    for (String language : List.of("sv", "en")) {
      for (double size : new double[] {1.0, 2.0}) {
        GameSessionTest.Game game =
            new GameSessionTest.Game(
                Map.of(), LanguageTest.speaking(language, size), System.getLogger("test"));
        Texts texts = ClientFixtures.texts(language);
        game.select(texts.get("main.credits"));
        game.press("Enter");
        MenuScreen credits = game.session.menu(1024, 640);
        String where = language + " at " + size;
        assertEquals(List.of(), ScreenFit.faults(credits, 1024, 640, size), where);
        for (String line : credits.lines()) {
          assertFalse(line.endsWith(TextMetrics.CUT), where + ": cut, not wrapped: " + line);
        }
        if (size == 1.0) {
          String last = credits.lines().get(credits.lines().size() - 1);
          assertTrue(last.contains("FreeType"), where + ": every line in view, the last " + last);
        }
      }
    }
  }
}
