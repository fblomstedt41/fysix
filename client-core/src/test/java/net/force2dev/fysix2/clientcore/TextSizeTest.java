package net.force2dev.fysix2.clientcore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import net.force2dev.fysix2.clientcore.api.MenuScreen;
import net.force2dev.fysix2.clientcore.api.ScreenLayout;
import net.force2dev.fysix2.testkit.Krav;
import org.junit.jupiter.api.Test;

/**
 * The text size is chosen in the settings and sizes the menus and the displays at once (FX_R16.15,
 * docs/adr/0103): from 75 to 200 percent in steps of 25, saved; where the rows of a menu no longer
 * fit the window, the rows round the chosen one are shown with a row saying how many more stand
 * above and below.
 */
class TextSizeTest {

  @Test
  @Krav({"FX_R16.15", "FX_R16.06"})
  void theTextSizeIsChosenInTheSettingsAndSizesTheMenusAtOnce() {
    GameSessionTest.Game game = new GameSessionTest.Game();
    game.select("Inställningar");
    game.press("Enter");
    game.select("Textstorlek");
    assertEquals("100 %", game.value("Textstorlek"));
    // At the standard size all rows fit the window the game opens with. In the smallest, the
    // settings' 28 rows since W9's merge (docs/adr/0103, addendum 2026-12-11), 29 with the window's
    // size (docs/adr/0133), are more than it holds, and scroll there too.
    int all = game.session.menu(1280, 720).rows().size();
    assertEquals(29, all, "every row of the settings, in the window the game opens with");
    MenuScreen standard = game.session.menu(1024, 640);
    assertTrue(standard.rows().size() <= all, "as many or fewer in the smallest");
    for (int step = 0; step < 6; step++) {
      game.press("Right");
    }
    assertEquals("200 %", game.value("Textstorlek"));
    assertEquals(2.0, game.session.settings().textScale(), 1e-9);
    // The layout the painters place the text by grows with it.
    assertEquals(2f, new ScreenLayout.Menu(1280, 720, 2.0).scale(), 1e-6f);
    assertEquals(2f, new ScreenLayout.Hud(1280, 720, 2.0).scale(), 1e-6f);
    MenuScreen large = game.session.menu(1024, 640);
    assertTrue(large.rows().size() < standard.rows().size(), "fewer rows have room");
    assertEquals("Textstorlek", large.rows().get(large.selected()).label(), "the chosen in view");
    List<String> labels = large.rows().stream().map(r -> r.label()).toList();
    assertTrue(labels.get(0).matches("\\(\\d+ rader ovanför\\)"), labels.toString());
    assertTrue(labels.get(labels.size() - 1).matches("\\(\\d+ rader nedanför\\)"), "" + labels);
    // Every row is reached by moving down, the window following.
    for (int i = 0; i < 40 && !game.selected().equals("Tillbaka"); i++) {
      game.press("Down");
    }
    assertEquals("Tillbaka", game.selected());
    game.press("Escape");
    assertEquals(2.0, game.saved.get(game.saved.size() - 1).textScale(), 1e-9, "saved");
  }
}
