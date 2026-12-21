package net.force2dev.fysix2.clientcore.internal;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.force2dev.fysix2.clientcore.api.DrawList;
import net.force2dev.fysix2.clientcore.api.InterfaceDrawing;
import net.force2dev.fysix2.clientcore.api.Palette;
import net.force2dev.fysix2.clientcore.api.ScreenLayout;
import net.force2dev.fysix2.clientcore.api.TextMetrics;
import net.force2dev.fysix2.format.api.LevelChecks;
import net.force2dev.fysix2.format.api.LevelDef;
import net.force2dev.fysix2.sim.api.WorldView;

/**
 * The map view's frame and legend in the cockpit look (docs/adr/0123, docs/adr/0127): a rounded
 * frame round the field, and at the pane's bottom the map's name and what its marks mean, each mark
 * drawn as the map draws it: a body, an orbit, a wall, a door, a goal and another ship, each only
 * when the level has one, and the player's own place.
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

  /** The kinds of mark the map draws, in the legend's order. */
  enum Kind {
    /** A body, a filled disc. */
    BODY,
    /** The orbit a moving body follows, a faint ring. */
    ORBIT,
    /** A wall, an outline. */
    WALL,
    /** A door, a line across its passage. */
    DOOR,
    /** A goal still to reach, a yellow ring. */
    GOAL,
    /** Another ship, a small dot in its colour. */
    SHIP,
    /** The player's own place, a dot ringed in the player's colour. */
    YOU
  }

  /**
   * The legend's words, in the player's language.
   *
   * @param name the map's name
   * @param body a body
   * @param orbit an orbit
   * @param wall a wall
   * @param door a door
   * @param goal a goal
   * @param ship another ship
   * @param you the player's own place
   */
  record Names(
      String name,
      String body,
      String orbit,
      String wall,
      String door,
      String goal,
      String ship,
      String you) {

    String of(Kind kind) {
      return switch (kind) {
        case BODY -> body;
        case ORBIT -> orbit;
        case WALL -> wall;
        case DOOR -> door;
        case GOAL -> goal;
        case SHIP -> ship;
        case YOU -> you;
      };
    }
  }

  /**
   * What the legend tells: the words, the kinds of mark the level's map has, and the colours of the
   * pane's own player and of another ship.
   *
   * @param names the words
   * @param kinds the kinds of mark on the map, in the legend's order
   * @param you the colour the pane's own player is ringed in
   * @param other the colour of another ship, for its mark
   */
  record Legend(Names names, List<Kind> kinds, Palette you, Palette other) {

    /** Copies the list. */
    Legend {
      kinds = List.copyOf(kinds);
    }
  }

  /**
   * The kinds of mark the map of a level draws (FX_R16.08): a body, an orbit, a wall, a door, a
   * goal or another ship only when the level has one, and always the player's own place.
   *
   * @param level the level
   * @param view the world
   * @param goals the goals still to reach
   * @param owners the slots of the pane's players
   * @return the kinds, in the legend's order
   */
  static List<Kind> kinds(
      LevelDef level, WorldView view, List<double[]> goals, List<Integer> owners) {
    List<Kind> kinds = new ArrayList<>();
    if (view.bodyCount() > 0) {
      kinds.add(Kind.BODY);
    }
    if (level.bodies().stream().anyMatch(body -> body.orbit() != null)) {
      kinds.add(Kind.ORBIT);
    }
    if (!view.wornWalls().isEmpty()
        || view.walls().stream()
            .anyMatch(wall -> !wall.id().startsWith(LevelChecks.EDGE_WALL_PREFIX))) {
      kinds.add(Kind.WALL);
    }
    if (view.doorCount() > 0) {
      kinds.add(Kind.DOOR);
    }
    if (!goals.isEmpty()) {
      kinds.add(Kind.GOAL);
    }
    for (int slot = 0; slot < view.shipCount(); slot++) {
      if (!owners.contains(slot) && !view.status(slot).destroyed()) {
        kinds.add(Kind.SHIP);
        break;
      }
    }
    kinds.add(Kind.YOU);
    return kinds;
  }

  /** One item of the legend: its kind (null for the name) and its word. */
  private record Item(Kind kind, String text, float width) {}

  /** The legend laid out in rows, each row's items and its width. */
  private record Rows(List<List<Item>> rows, List<Float> widths, float rowHeight) {

    float height(float s) {
      return rows.size() * rowHeight + 2 * PAD * s;
    }
  }

  /**
   * How much room the legend keeps at the pane's bottom.
   *
   * @param legend what the legend tells
   * @param width the pane's width in pixels
   * @param height the pane's height in pixels
   * @param textScale the player's text size
   * @return the height in pixels
   */
  static float below(Legend legend, int width, int height, double textScale) {
    float s = ScreenLayout.scale(height, textScale);
    return rows(legend, width, s).height(s);
  }

  /**
   * The frame round the field and the legend under it.
   *
   * @param legend what the legend tells
   * @param worldWidth the field's width in e
   * @param worldHeight the field's height in e
   * @param width the pane's width in pixels
   * @param height the pane's height in pixels
   * @param textScale the player's text size
   * @return the drawing
   */
  static InterfaceDrawing draw(
      Legend legend,
      double worldWidth,
      double worldHeight,
      int width,
      int height,
      double textScale) {
    float s = ScreenLayout.scale(height, textScale);
    Rows rows = rows(legend, width, s);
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
        boolean name = item.kind() == null;
        float size = (name ? NAME : WORDS) * s;
        TextMetrics.Face face = name ? TextMetrics.Face.HEADING : TextMetrics.Face.BODY;
        float middle = top - TextMetrics.LINE_HEIGHT * NAME * s * 0.4f;
        if (!name) {
          mark(thin, item.kind(), x + MARK * s / 2 - 2 * s, middle, s, legend);
          x += MARK * s;
        }
        texts.add(
            new InterfaceDrawing.Text(
                item.text(),
                x,
                top,
                size,
                face,
                name ? Palette.SOLID : Palette.WHITE,
                name ? 1f : 0.9f));
        x += TextMetrics.width(face, item.text()) * size + GAP * s;
      }
      top -= rows.rowHeight();
    }
    // The frame in the place of the grounds and the legend's marks in the place of the lines, so
    // that joined before the displays' drawing the frame lies under their grounds, as the field
    // does, and no line of it runs through a display's text (HudLook.joined).
    return new InterfaceDrawing(List.of(under, thin), texts);
  }

  /** A mark as the map draws it (MapView). */
  private static void mark(DrawList list, Kind kind, float x, float y, float s, Legend legend) {
    switch (kind) {
      case BODY -> list.add(new DrawList.Disc(x, y, 5 * s, true, Palette.SOLID, 0.9f));
      case ORBIT -> list.add(new DrawList.Disc(x, y, 6 * s, false, Palette.WHITE, 0.6f));
      case WALL ->
          list.add(
              new DrawList.Polyline(
                  new float[] {
                    x - 6 * s, y - 4 * s, x + 6 * s, y - 4 * s, x + 2 * s, y + 4 * s, x - 6 * s,
                    y + 4 * s
                  },
                  true,
                  Palette.SOLID,
                  0.8f));
      case DOOR -> Strokes.line(list, x, y - 6 * s, x, y + 6 * s, Palette.SOLID, 0.8f);
      case GOAL -> list.add(new DrawList.Disc(x, y, 6 * s, false, Palette.YELLOW, 0.9f));
      case SHIP -> list.add(new DrawList.Dot(x, y, 3 * s, legend.other(), 0.7f));
      case YOU -> {
        list.add(new DrawList.Dot(x, y, 4 * s, legend.you(), 1f));
        list.add(new DrawList.Disc(x, y, 7 * s, false, legend.you(), 1f));
      }
    }
  }

  /** The legend's items in rows as wide as the pane holds, each row centred. */
  private static Rows rows(Legend legend, int width, float s) {
    List<Item> items = new ArrayList<>();
    String name = legend.names().name().strip().toUpperCase(Locale.ROOT);
    items.add(new Item(null, name, TextMetrics.width(TextMetrics.Face.HEADING, name) * NAME * s));
    for (Kind kind : legend.kinds()) {
      String word = legend.names().of(kind);
      items.add(
          new Item(
              kind, word, MARK * s + TextMetrics.width(TextMetrics.Face.BODY, word) * WORDS * s));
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
