package net.force2dev.fysix2.client.gdx.render;

import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.clientcore.api.MenuRow;
import net.force2dev.fysix2.clientcore.api.MenuScreen;
import net.force2dev.fysix2.clientcore.api.Palette;

/**
 * Places a menu on the screen: the title, the rows with the selected one marked and the choices in
 * a column, the text under them, and the key help at the bottom. What the menu says is decided by
 * the client logic.
 */
public final class MenuPainter {

  private static final float REFERENCE_HEIGHT = 720f;
  private static final float MARGIN = 48f;
  private static final float VALUE_COLUMN = 260f;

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
    float scale = (float) (Math.max(1f, height / REFERENCE_HEIGHT) * textScale);
    float margin = MARGIN * scale;
    text.begin(width, height, scale * 1.6f);
    float below = text.lines(List.of(menu.title()), margin, height - margin, Palette.LIGHT, 1f);
    text.end();
    text.begin(width, height, scale);
    List<String> labels = new ArrayList<>();
    List<String> values = new ArrayList<>();
    for (int i = 0; i < menu.rows().size(); i++) {
      MenuRow row = menu.rows().get(i);
      labels.add((i == menu.selected() ? "> " : "   ") + row.label());
      values.add(row.value());
    }
    float top = below - 12 * scale;
    for (int i = 0; i < labels.size(); i++) {
      MenuRow row = menu.rows().get(i);
      Palette colour = i == menu.selected() ? Palette.FLAME : Palette.LIGHT;
      float strength = row.enabled() ? 1f : 0.4f;
      text.lines(List.of(labels.get(i)), margin, top, colour, strength);
      float y =
          text.lines(List.of(values.get(i)), margin + VALUE_COLUMN * scale, top, colour, strength);
      top = y;
    }
    text.lines(menu.lines(), margin, top - 12 * scale, Palette.LIGHT, 0.85f);
    text.lines(List.of(menu.help()), margin, margin, Palette.LIGHT, 0.5f);
    text.end();
  }
}
