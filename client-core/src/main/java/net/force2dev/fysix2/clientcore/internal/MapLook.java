package net.force2dev.fysix2.clientcore.internal;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.force2dev.fysix2.clientcore.api.DrawList;
import net.force2dev.fysix2.clientcore.api.InterfaceDrawing;
import net.force2dev.fysix2.clientcore.api.Palette;
import net.force2dev.fysix2.clientcore.api.ScreenLayout;
import net.force2dev.fysix2.clientcore.api.TextMetrics;

/**
 * The map view's frame and legend in the cockpit look (docs/adr/0123, docs/adr/0127): a rounded
 * frame round the field, and at the pane's bottom the map's name and what its marks mean, each mark
 * drawn as the map draws it: a body, a wall, a goal and the player's own place.
 */
final class MapLook {

  /** The size of the legend's words, as a share of the text's size. */
  private static final float WORDS = 0.8f;

  /** The size of the map's name. */
  private static final float NAME = 0.9f;

  /** The room a mark takes before its word, at the standard size. */
  private static final float MARK = 18f;

  /** The room between two of the legend's items. */
  private static final float GAP = 18f;

  /** The room under the legend, and over it to the field. */
  private static final float PAD = 8f;

  /** How far out from the field the frame stands. */
  private static final float OUT = 8f;

  private MapLook() {}

  /**
   * The legend's words, in the player's language.
   *
   * @param name the map's name
   * @param body a body
   * @param wall a wall
   * @param goal a goal
   * @param you the player's own place
   */
  record Names(String name, String body, String wall, String goal, String you) {}

  /** One item of the legend: its kind (0 the name, then body, wall, goal, you) and its word. */
  private record Item(int kind, String text, float width) {}

  /** The legend laid out in rows, each row's items and its width. */
  private record Rows(List<List<Item>> rows, List<Float> widths, float rowHeight) {

    float height(float s) {
      return rows.size() * rowHeight + 2 * PAD * s;
    }
  }

  /**
   * How much room the legend keeps at the pane's bottom.
   *
   * @param names the legend's words
   * @param width the pane's width in pixels
   * @param height the pane's height in pixels
   * @param textScale the player's text size
   * @return the height in pixels
   */
  static float below(Names names, int width, int height, double textScale) {
    float s = ScreenLayout.scale(height, textScale);
    return rows(names, width, s).height(s);
  }

  /**
   * The frame round the field and the legend under it.
   *
   * @param names the legend's words
   * @param worldWidth the field's width in e
   * @param worldHeight the field's height in e
   * @param you the colour the pane's own player is ringed in
   * @param width the pane's width in pixels
   * @param height the pane's height in pixels
   * @param textScale the player's text size
   * @return the drawing
   */
  static InterfaceDrawing draw(
      Names names,
      double worldWidth,
      double worldHeight,
      Palette you,
      int width,
      int height,
      double textScale) {
    float s = ScreenLayout.scale(height, textScale);
    Rows rows = rows(names, width, s);
    DrawList under = new DrawList(1.5f * s);
    DrawList thin = new DrawList(1.5f * s);
    List<InterfaceDrawing.Text> texts = new ArrayList<>();
    double[] field = MapView.field(worldWidth, worldHeight, width, height, rows.height(s));
    float out = OUT * s;
    Strokes.outline(
        under,
        (float) field[0] - out,
        (float) field[1] - out,
        (float) (worldWidth * field[2]) + 2 * out,
        (float) (worldHeight * field[2]) + 2 * out,
        10 * s,
        Palette.SOLID,
        0.6f);
    float top = rows.height(s) - PAD * s;
    for (int r = 0; r < rows.rows().size(); r++) {
      float x = (width - rows.widths().get(r)) / 2;
      for (Item item : rows.rows().get(r)) {
        float size = (item.kind() == 0 ? NAME : WORDS) * s;
        TextMetrics.Face face = item.kind() == 0 ? TextMetrics.Face.HEADING : TextMetrics.Face.BODY;
        float middle = top - TextMetrics.LINE_HEIGHT * NAME * s * 0.4f;
        if (item.kind() > 0) {
          mark(thin, item.kind(), x + MARK * s / 2 - 2 * s, middle, s, you);
          x += MARK * s;
        }
        texts.add(
            new InterfaceDrawing.Text(
                item.text(),
                x,
                top,
                size,
                face,
                item.kind() == 0 ? Palette.SOLID : Palette.WHITE,
                item.kind() == 0 ? 1f : 0.9f));
        x += TextMetrics.width(face, item.text()) * size + GAP * s;
      }
      top -= rows.rowHeight();
    }
    // The frame in the place of the grounds and the legend's marks in the place of the lines, so
    // that joined before the displays' drawing the frame lies under their grounds, as the field
    // does, and no line of it runs through a display's text (HudLook.joined).
    return new InterfaceDrawing(List.of(under, thin), texts);
  }

  /** A mark as the map draws it. */
  private static void mark(DrawList list, int kind, float x, float y, float s, Palette you) {
    switch (kind) {
      case 1 -> list.add(new DrawList.Disc(x, y, 5 * s, true, Palette.SOLID, 0.9f));
      case 2 -> Strokes.line(list, x - 6 * s, y - 4 * s, x + 6 * s, y + 4 * s, Palette.SOLID, 0.9f);
      case 3 -> list.add(new DrawList.Disc(x, y, 6 * s, false, Palette.YELLOW, 0.9f));
      default -> {
        list.add(new DrawList.Dot(x, y, 4 * s, you, 1f));
        list.add(new DrawList.Disc(x, y, 7 * s, false, you, 1f));
      }
    }
  }

  /** The legend's items in rows as wide as the pane holds, each row centred. */
  private static Rows rows(Names names, int width, float s) {
    List<Item> items = new ArrayList<>();
    String name = names.name().strip().toUpperCase(Locale.ROOT);
    items.add(new Item(0, name, TextMetrics.width(TextMetrics.Face.HEADING, name) * NAME * s));
    String[] words = {names.body(), names.wall(), names.goal(), names.you()};
    for (int k = 0; k < words.length; k++) {
      items.add(
          new Item(
              k + 1,
              words[k],
              MARK * s + TextMetrics.width(TextMetrics.Face.BODY, words[k]) * WORDS * s));
    }
    float room = width - 2 * ScreenLayout.Hud.MARGIN * s;
    List<List<Item>> rows = new ArrayList<>();
    List<Float> widths = new ArrayList<>();
    List<Item> row = new ArrayList<>();
    float wide = 0;
    for (Item item : items) {
      float more = (row.isEmpty() ? 0 : GAP * s) + item.width();
      if (!row.isEmpty() && wide + more > room) {
        rows.add(row);
        widths.add(wide);
        row = new ArrayList<>();
        wide = 0;
        more = item.width();
      }
      row.add(item);
      wide += more;
    }
    rows.add(row);
    widths.add(wide);
    return new Rows(rows, widths, TextMetrics.LINE_HEIGHT * NAME * s + 4 * s);
  }
}
