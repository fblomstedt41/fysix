package net.force2dev.fysix2.client.gdx.render;

import java.util.List;
import net.force2dev.fysix2.clientcore.api.MenuRow;
import net.force2dev.fysix2.clientcore.api.MenuScreen;
import net.force2dev.fysix2.clientcore.api.Palette;
import net.force2dev.fysix2.clientcore.api.ScreenLayout;

/**
 * Places a menu on the screen: the title, the rows with the selected one marked and the choices in
 * a column, the text beside the rows, the text under them, and the key help at the bottom. What the
 * menu says is decided by the client logic, and where its parts stand by {@link ScreenLayout.Menu},
 * which the logic fits its lists to.
 */
public final class MenuPainter {

  private MenuPainter() {}

  /**
   * Draws a menu.
   *
   * @param text the text painter
   * @param width width of the target in pixels
   * @param height height of the target in pixels
   * @param menu the menu
   * @param textScale the player's text size, 1 for the standard size (FX_R16.15)
   */
  public static void paint(
      TextPainter text, int width, int height, MenuScreen menu, double textScale) {
    ScreenLayout.Menu layout = new ScreenLayout.Menu(width, height, textScale);
    text.begin(width, height, layout.titleScale());
    text.lines(List.of(menu.title()), layout.left(), layout.titleTop(), Palette.WHITE, 1f);
    text.end();
    text.begin(width, height, layout.scale());
    for (int i = 0; i < menu.rows().size(); i++) {
      MenuRow row = menu.rows().get(i);
      Palette colour = i == menu.selected() ? Palette.YELLOW : Palette.WHITE;
      float strength = row.enabled() ? 1f : 0.4f;
      if (i == menu.selected()) {
        text.lines(
            List.of(ScreenLayout.Menu.MARKER), layout.left(), layout.rowTop(i), colour, strength);
      }
      text.lines(List.of(row.label()), layout.labelLeft(), layout.rowTop(i), colour, strength);
      text.lines(List.of(row.value()), layout.valueLeft(), layout.rowTop(i), colour, strength);
    }
    text.lines(menu.side(), layout.sideLeft(), layout.rowTop(0), Palette.WHITE, 0.85f);
    text.lines(
        menu.lines(), layout.left(), layout.lineTop(menu.rows().size(), 0), Palette.WHITE, 0.85f);
    text.lines(List.of(menu.help()), layout.left(), layout.helpTop(), Palette.WHITE, 0.5f);
    text.end();
  }
}
