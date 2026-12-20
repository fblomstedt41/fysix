package net.force2dev.fysix2.clientcore.internal;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.IntToDoubleFunction;
import net.force2dev.fysix2.clientcore.api.DrawList;
import net.force2dev.fysix2.clientcore.api.InterfaceDrawing;
import net.force2dev.fysix2.clientcore.api.MenuGroup;
import net.force2dev.fysix2.clientcore.api.MenuRow;
import net.force2dev.fysix2.clientcore.api.MenuScreen;
import net.force2dev.fysix2.clientcore.api.Palette;
import net.force2dev.fysix2.clientcore.api.ScreenLayout;
import net.force2dev.fysix2.clientcore.api.TextMetrics;

/**
 * Composes a menu in the cockpit look the customer chose on 2026-12-20 (docs/adr/0123,
 * docs/adr/0125): the title in capitals with a rule under it, the rows in a rounded panel with the
 * selected one in a lit band and arrows round a setting's value, the key help as keys in frames,
 * and, where a menu's rows stand in groups and the window has room, a panel for each group side by
 * side, the rows in no group as buttons. The title and the rows are in the headings' face; the
 * lines of text and the help's words are in the body's.
 */
final class MenuLook {

  /** The rounding of a panel's corners, at the standard size. */
  private static final float CORNER = 10f;

  /** How far in from its band's left a row's label stands in a panel: room for the dot. */
  private static final float ROW_LABEL_IN = 32f;

  /** The rounding of a band's and a key's corners. */
  private static final float SMALL_CORNER = 5f;

  /** How strongly a panel's ground covers what is behind it. */
  private static final float PANEL_GROUND = 0.7f;

  /** How strongly a panel's frame is drawn. */
  private static final float FRAME = 0.55f;

  /** The strength of a row that cannot be chosen now. */
  private static final float DISABLED = 0.35f;

  /** The narrowest a group's panel may be, at the standard size. */
  private static final float CARD_LEAST = 300f;

  /** The room between panels side by side and one above another. */
  private static final float GUTTER = 18f;

  /** The room inside a group's panel, round its rows. */
  private static final float CARD_PAD = 8f;

  /** The height of a group's caption over its rows. */
  private static final float CAPTION = 24f;

  /** The height of the band of a group's first row, where it names the group. */
  private static final float HEAD = 40f;

  /** How much larger a group's first row is drawn, where it names the group. */
  private static final float HEAD_SCALE = 1.1f;

  /** The height of a button. */
  private static final float BUTTON = 44f;

  /** How much larger a button's label is than a row's. */
  private static final float BUTTON_SCALE = 1.25f;

  /** The size of the key help's keys, against the rows'. */
  private static final float KEY_SCALE = 0.8f;

  private MenuLook() {}

  /**
   * A menu, composed: in panels side by side where its rows stand in groups and they fit the
   * window, else as one list.
   *
   * @param menu the menu
   * @param width the window's width in pixels
   * @param height the window's height in pixels
   * @param textScale the player's text size
   * @return the drawing
   */
  static InterfaceDrawing draw(MenuScreen menu, int width, int height, double textScale) {
    return draw(menu, width, height, textScale, null);
  }

  /**
   * A menu as it is drawn in a window, with a picture beside its panels where they leave room for
   * it (docs/adr/0129): the setup's level or ship.
   *
   * @param menu the menu
   * @param width the window's width in pixels
   * @param height the window's height in pixels
   * @param textScale the player's text size
   * @param preview the picture, or null for none
   * @return the drawing
   */
  static InterfaceDrawing draw(
      MenuScreen menu, int width, int height, double textScale, SetupPreview.Preview preview) {
    ScreenLayout.Menu at = new ScreenLayout.Menu(width, height, textScale);
    InterfaceDrawing cards = cards(menu, at, width, preview);
    return cards != null ? cards : list(menu, at, width);
  }

  /**
   * Whether a menu's groups fit a window side by side, so that it is shown in panels and not as a
   * list.
   *
   * @param menu the menu
   * @param width the window's width in pixels
   * @param height the window's height in pixels
   * @param textScale the player's text size
   * @return true when it is shown in panels
   */
  static boolean inCards(MenuScreen menu, int width, int height, double textScale) {
    return cards(menu, new ScreenLayout.Menu(width, height, textScale), width, null) != null;
  }

  /**
   * The width a line of text under the first group's panel may take where the menu is shown in
   * panels side by side, so that the logic wraps it to its place.
   *
   * @param width the window's width in pixels
   * @param height the window's height in pixels
   * @param textScale the player's text size
   * @return the width in pixels at the standard size; 0 where no panels fit side by side
   */
  static double lineRoom(int width, int height, double textScale) {
    ScreenLayout.Menu at = new ScreenLayout.Menu(width, height, textScale);
    float column = columnWidth(at, width);
    return column <= 0 ? 0 : (column - LINE_IN * 2 * at.scale()) / at.scale();
  }

  /** How far in from its column's edge a line under the first panel stands. */
  private static final float LINE_IN = 14f;

  /** The width of a column of panels in a window, or 0 where fewer than two fit side by side. */
  private static float columnWidth(ScreenLayout.Menu at, int width) {
    float s = at.scale();
    float room = width - 2 * at.panelLeft();
    for (int n = 3; n >= 2; n--) {
      float column = (room - (n - 1) * GUTTER * s) / n;
      if (column >= CARD_LEAST * s) {
        return column;
      }
    }
    return 0;
  }

  // ------------------------------------------------------------------ the parts

  /** The shapes and texts being composed. */
  private static final class Sheet {
    final DrawList thin;
    final DrawList thick;
    final List<InterfaceDrawing.Text> texts = new ArrayList<>();
    final float scale;

    Sheet(float scale) {
      this.scale = scale;
      this.thin = new DrawList(1.5f * scale);
      this.thick = new DrawList(3f * scale);
    }

    void text(
        String text,
        float left,
        float top,
        float size,
        TextMetrics.Face face,
        Palette colour,
        float strength) {
      if (!text.isEmpty()) {
        texts.add(new InterfaceDrawing.Text(text, left, top, size, face, colour, strength));
      }
    }

    InterfaceDrawing done() {
      return new InterfaceDrawing(List.of(thin, thick), texts);
    }
  }

  private static String caps(String text) {
    return text.strip().toUpperCase(Locale.ROOT);
  }

  private static float width(TextMetrics.Face face, String text, float size) {
    return TextMetrics.width(face, text) * size;
  }

  /** The title in capitals, made smaller where it would not fit, with the rule under it. */
  private static void title(Sheet sheet, MenuScreen menu, ScreenLayout.Menu at, int width) {
    float s = sheet.scale;
    String title = caps(menu.title());
    float room = at.right() - at.left();
    float wide = TextMetrics.width(TextMetrics.Face.HEADING, title);
    float size = wide == 0 ? at.titleScale() : Math.min(at.titleScale(), room / wide);
    sheet.text(title, at.left(), at.titleTop(), size, TextMetrics.Face.HEADING, Palette.WHITE, 1f);
    float y = at.ruleY();
    float end = Math.min(at.left() + wide * size + 60 * s, width - at.left());
    Strokes.line(sheet.thin, at.left(), y, end, y, Palette.SOLID, 0.8f);
    sheet.thin.add(new DrawList.Disc(end + 8 * s, y, 3 * s, true, Palette.SOLID, 0.9f));
    sheet.thick.add(new DrawList.Panel(at.left(), y - 2 * s, 36 * s, 4 * s, Palette.YELLOW, 0.9f));
  }

  /**
   * The key help: each "key: what it does" as the key in a frame and its words after it, or the
   * help as one line where the frames would not fit.
   */
  private static void help(Sheet sheet, String help, ScreenLayout.Menu at) {
    float s = sheet.scale;
    float top = at.helpTop();
    List<String[]> parts = new ArrayList<>();
    for (String part : help.split("·", -1)) {
      String strip = part.strip();
      int colon = strip.indexOf(':');
      if (strip.isEmpty()) {
        continue;
      }
      parts.add(
          colon > 0
              ? new String[] {caps(strip.substring(0, colon)), strip.substring(colon + 1).strip()}
              : new String[] {"", strip});
    }
    float keySize = KEY_SCALE * s;
    float x = at.left();
    for (String[] part : parts) {
      if (!part[0].isEmpty()) {
        x += width(TextMetrics.Face.HEADING, part[0], keySize) + 21 * s;
      }
      x += width(TextMetrics.Face.BODY, part[1], s) + 22 * s;
    }
    if (x - 22 * s > at.right()) {
      sheet.text(help, at.left(), top, s, TextMetrics.Face.BODY, Palette.WHITE, 0.6f);
      return;
    }
    x = at.left();
    for (String[] part : parts) {
      if (!part[0].isEmpty()) {
        float keyWidth = width(TextMetrics.Face.HEADING, part[0], keySize) + 14 * s;
        Strokes.outline(sheet.thin, x, top - 14 * s, keyWidth, 18 * s, 4 * s, Palette.WHITE, 0.45f);
        sheet.text(
            part[0],
            x + 7 * s,
            top - 1 * s,
            keySize,
            TextMetrics.Face.HEADING,
            Palette.WHITE,
            0.85f);
        x += keyWidth + 7 * s;
      }
      sheet.text(part[1], x, top, s, TextMetrics.Face.BODY, Palette.WHITE, 0.6f);
      x += width(TextMetrics.Face.BODY, part[1], s) + 22 * s;
    }
  }

  /**
   * One row in its band: the selected one lit, with a dot before its label and, on a setting,
   * arrows round its value; the value at the band's right.
   *
   * @param labelLeft where its label begins
   */
  private static void row(
      Sheet sheet,
      MenuRow row,
      boolean selected,
      float left,
      float right,
      float top,
      float band,
      float labelLeft) {
    float s = sheet.scale;
    float textTop = top - (band - 11 * s) / 2;
    if (row.kind() == MenuRow.Kind.TEXT) {
      sheet.text(
          row.label(), left + 12 * s, textTop, s, TextMetrics.Face.BODY, Palette.WHITE, 0.8f);
      return;
    }
    float strength = row.enabled() ? 1f : DISABLED;
    Palette colour = selected ? Palette.YELLOW : Palette.WHITE;
    if (selected) {
      lit(sheet, left, top - band + 3 * s, right - left, band - 6 * s);
    }
    sheet.text(
        caps(row.label()), labelLeft, textTop, s, TextMetrics.Face.HEADING, colour, strength);
    value(sheet, row, selected, right - 20 * s, textTop, s, colour, strength);
  }

  /** A row's value against a right edge, between arrows on the selected setting. */
  private static void value(
      Sheet sheet,
      MenuRow row,
      boolean selected,
      float right,
      float textTop,
      float size,
      Palette colour,
      float strength) {
    if (row.value().isEmpty()) {
      return;
    }
    float s = sheet.scale;
    float wide = width(TextMetrics.Face.HEADING, row.value(), size);
    sheet.text(
        row.value(),
        right - wide,
        textTop,
        size,
        TextMetrics.Face.HEADING,
        colour,
        row.enabled() ? strength * 0.95f : strength);
    if (selected && row.enabled() && row.kind() == MenuRow.Kind.SETTING) {
      float y = textTop - 5.5f * size;
      arrow(sheet.thin, right - wide - 12 * s, y, 4.5f * s, -1);
      arrow(sheet.thin, right + 10 * s, y, 4.5f * s, 1);
    }
  }

  /** The lit band of the selected row, with its dot. */
  private static void lit(Sheet sheet, float x, float y, float w, float h) {
    float s = sheet.scale;
    Strokes.fill(sheet.thin, x, y, w, h, SMALL_CORNER * s, Palette.YELLOW, 0.13f);
    Strokes.outline(sheet.thin, x, y, w, h, SMALL_CORNER * s, Palette.YELLOW, 0.75f);
    sheet.thin.add(new DrawList.Disc(x + 12 * s, y + h / 2, 3.5f * s, true, Palette.YELLOW, 1f));
  }

  // ------------------------------------------------------------------ the list

  /** The menu as one list: the rows in a panel, the text beside it, the lines under it. */
  private static InterfaceDrawing list(MenuScreen menu, ScreenLayout.Menu at, int width) {
    Sheet sheet = new Sheet(at.scale());
    float s = sheet.scale;
    title(sheet, menu, at, width);
    List<MenuRow> rows = menu.rows();
    boolean values = !menu.side().isEmpty();
    float right = at.left() + 300 * s;
    List<String> measured = new ArrayList<>();
    for (MenuRow row : rows) {
      values |= !row.value().isEmpty();
      if (row.kind() == MenuRow.Kind.TEXT && Table.isRow(row.label())) {
        // A table among the rows is as wide as it is drawn, in columns (docs/adr/0128).
        measured.add(row.label());
        continue;
      }
      right = Math.max(right, at.left() + tableWidth(measured, s));
      measured.clear();
      float text =
          row.kind() == MenuRow.Kind.TEXT
              ? width(TextMetrics.Face.BODY, row.label(), s) + 24 * s
              : width(TextMetrics.Face.HEADING, caps(row.label()), s) + 72 * s;
      right = Math.max(right, at.left() + text);
    }
    right = Math.max(right, at.left() + tableWidth(measured, s));
    if (values) {
      right = Math.max(right, at.panelRight());
    }
    right = Math.min(right, width - at.panelLeft());
    int shown = shown(rows, menu.groups());
    if (shown > 0) {
      float top = at.panelTop();
      float bottom = at.panelBottom(shown);
      panel(sheet, at.panelLeft(), bottom, right - at.panelLeft(), top - bottom, Palette.SOLID);
    }
    int band = 0;
    // A table among the rows, as a menu too long for the window shows its lines (GameFlow), is
    // drawn in columns: its rows' tops gathered, and the table drawn at the end of each run.
    List<String> table = new ArrayList<>();
    List<Float> tops = new ArrayList<>();
    float tableLeft = at.panelLeft() + 20 * s;
    for (int r = 0; r < rows.size(); r++) {
      MenuRow row = rows.get(r);
      if (hidden(rows, menu.groups(), r)) {
        continue;
      }
      if (row.kind() == MenuRow.Kind.TEXT && Table.isRow(row.label())) {
        table.add(row.label());
        tops.add(at.rowTop(band) - (at.rowHeight() - 11 * s) / 2);
        band++;
        continue;
      }
      inRows(sheet, table, tops, tableLeft);
      boolean inner =
          row.group() >= 0
              && row.group() < menu.groups().size()
              && row.kind() != MenuRow.Kind.TEXT
              && !heads(rows, menu.groups(), r)
              && menu.groups().get(row.group()).caption().isEmpty();
      row(
          sheet,
          row,
          r == menu.selected(),
          at.panelLeft() + 8 * s,
          right - 8 * s,
          at.rowTop(band),
          at.rowHeight(),
          at.labelLeft() + (inner ? 18 * s : 0));
      band++;
    }
    inRows(sheet, table, tops, tableLeft);
    float sideTop = at.panelTop();
    for (String line : menu.side()) {
      sheet.text(line, at.sideLeft(), sideTop, s, TextMetrics.Face.BODY, Palette.WHITE, 0.85f);
      sideTop -= at.lineHeight();
    }
    int rowsShown = shown;
    lines(sheet, menu.lines(), at.left(), l -> at.lineTop(rowsShown, l), 0.85f);
    help(sheet, menu.help(), at);
    return sheet.done();
  }

  /** How wide a table among the rows is drawn, with its room in the panel; 0 for none. */
  private static float tableWidth(List<String> table, float s) {
    return table.isEmpty() ? 0 : (float) Table.width(table) * s + 24 * s;
  }

  /** The table gathered among the rows, drawn at the rows' tops, and the gathering emptied. */
  private static void inRows(Sheet sheet, List<String> table, List<Float> tops, float left) {
    if (!table.isEmpty()) {
      List<Float> at = List.copyOf(tops);
      table(sheet, List.copyOf(table), 0, left, l -> at.get(l), 0.8f);
      table.clear();
      tops.clear();
    }
  }

  /** Whether a row is the first of a group that its first row names. */
  private static boolean heads(List<MenuRow> rows, List<MenuGroup> groups, int r) {
    MenuRow row = rows.get(r);
    if (row.group() < 0 || row.group() >= groups.size()) {
      return false;
    }
    boolean first = r == 0 || rows.get(r - 1).group() != row.group();
    return first && groups.get(row.group()).caption().isEmpty();
  }

  /**
   * Whether a row is left out of the list: a row of a group under the row that heads it, which
   * cannot be chosen and has no value, as a player's lives where the player's place is empty. There
   * is nothing in it to see; the panels side by side leave it out too.
   */
  private static boolean hidden(List<MenuRow> rows, List<MenuGroup> groups, int r) {
    MenuRow row = rows.get(r);
    return row.group() >= 0
        && row.group() < groups.size()
        && row.kind() != MenuRow.Kind.TEXT
        && !row.enabled()
        && row.value().isEmpty()
        && !heads(rows, groups, r);
  }

  /**
   * How many of a menu's rows its list shows: all but those left out ({@link #hidden}). The logic
   * fits the lists to this count.
   *
   * @param rows the rows
   * @param groups the groups they stand in
   * @return the count
   */
  static int shown(List<MenuRow> rows, List<MenuGroup> groups) {
    int shown = 0;
    for (int r = 0; r < rows.size(); r++) {
      shown += hidden(rows, groups, r) ? 0 : 1;
    }
    return shown;
  }

  // ------------------------------------------------------------------ the panels side by side

  /** A block of a column: its height, and how to lay it at a top. */
  private interface Block {
    float height();

    void lay(Sheet sheet, float left, float top);
  }

  /**
   * The menu in panels side by side: the first group's panel at the top left with the lines under
   * it, the other groups' panels each where its column is shortest, and the rows in no group as
   * buttons at the foot of the first column. Null where the menu has no groups, has text beside its
   * rows or among them, or does not fit.
   */
  private static InterfaceDrawing cards(
      MenuScreen menu, ScreenLayout.Menu at, int width, SetupPreview.Preview preview) {
    if (menu.groups().isEmpty() || !menu.side().isEmpty()) {
      return null;
    }
    for (MenuRow row : menu.rows()) {
      if (row.kind() == MenuRow.Kind.TEXT) {
        // A list too long for the window, which shows its text among its rows.
        return null;
      }
    }
    float s = at.scale();
    float left = at.panelLeft();
    float columnWidth = columnWidth(at, width);
    if (columnWidth <= 0) {
      return null;
    }
    int columns = Math.round((width - 2 * left + GUTTER * s) / (columnWidth + GUTTER * s));
    List<List<Integer>> groups = new ArrayList<>();
    for (int g = 0; g < menu.groups().size(); g++) {
      groups.add(new ArrayList<>());
    }
    List<Integer> buttons = new ArrayList<>();
    for (int r = 0; r < menu.rows().size(); r++) {
      int g = menu.rows().get(r).group();
      if (g >= 0 && g < groups.size()) {
        groups.get(g).add(r);
      } else {
        buttons.add(r);
      }
    }
    Sheet sheet = new Sheet(s);
    List<List<Block>> laid = new ArrayList<>();
    float[] heights = new float[columns];
    for (int c = 0; c < columns; c++) {
      laid.add(new ArrayList<>());
    }
    // The buttons stand at the foot of the first column, above the key help.
    List<Block> foot = new ArrayList<>();
    float footHeight = 0;
    for (int r : buttons) {
      Block button = button(menu, r, columnWidth, s);
      foot.add(button);
      footHeight += button.height() + GUTTER * s;
    }
    heights[0] = footHeight;
    for (int g = 0; g < groups.size(); g++) {
      Block card = card(menu, g, groups.get(g), columnWidth, s);
      if (card == null) {
        return null;
      }
      int column = 0;
      if (g > 0) {
        for (int c = 1; c < columns; c++) {
          if (heights[c] < heights[column]) {
            column = c;
          }
        }
      }
      add(laid, heights, column, card, s);
      if (g == 0) {
        Block lines = lines(menu.lines(), columnWidth, s);
        if (lines == null) {
          return null;
        }
        if (lines.height() > 0) {
          add(laid, heights, 0, lines, s);
        }
      }
    }
    float top = at.panelTop();
    for (float h : heights) {
      if (top - h < at.floor()) {
        return null;
      }
    }
    if (preview != null) {
      // The picture in the shortest column it fits in; where none has room, it is left out.
      Block picture = preview(preview, columnWidth, s);
      int column = -1;
      for (int c = 0; c < columns; c++) {
        boolean fits = top - heights[c] - GUTTER * s - picture.height() >= at.floor();
        if (fits && (column < 0 || heights[c] < heights[column])) {
          column = c;
        }
      }
      if (column >= 0) {
        add(laid, heights, column, picture, s);
      }
    }
    title(sheet, menu, at, width);
    for (int c = 0; c < columns; c++) {
      float x = left + c * (columnWidth + GUTTER * s);
      float y = top;
      for (Block block : laid.get(c)) {
        block.lay(sheet, x, y);
        y -= block.height() + GUTTER * s;
      }
    }
    float y = at.floor();
    for (int b = foot.size() - 1; b >= 0; b--) {
      Block button = foot.get(b);
      y += button.height();
      button.lay(sheet, left, y);
      y += GUTTER * s;
    }
    help(sheet, menu.help(), at);
    return sheet.done();
  }

  private static void add(
      List<List<Block>> laid, float[] heights, int column, Block block, float s) {
    heights[column] += (laid.get(column).isEmpty() ? 0 : GUTTER * s) + block.height();
    laid.get(column).add(block);
  }

  /**
   * A group's panel: its caption or its first row as a head, and its rows, each on one line or,
   * where its label and value are too wide together, its value on a line under its label. A row
   * that cannot be chosen and has no value is left out: there is nothing in it to see. Null where a
   * value is too wide for the panel.
   */
  private static Block card(
      MenuScreen menu, int group, List<Integer> rows, float columnWidth, float s) {
    MenuGroup look = menu.groups().get(group);
    boolean named = !look.caption().isEmpty();
    int head = !named && !rows.isEmpty() ? rows.get(0) : -1;
    List<Integer> shown = new ArrayList<>();
    for (int r : rows) {
      MenuRow row = menu.rows().get(r);
      if (r != head && (row.enabled() || !row.value().isEmpty())) {
        shown.add(r);
      }
    }
    float inner = columnWidth - 2 * CARD_PAD * s;
    float labelRoom = inner - 52 * s;
    List<Boolean> twoLines = new ArrayList<>();
    float height = 2 * CARD_PAD * s + (named ? CAPTION * s : 0) + (head >= 0 ? HEAD * s : 0);
    for (int r : shown) {
      MenuRow row = menu.rows().get(r);
      float label = width(TextMetrics.Face.HEADING, caps(row.label()), s);
      float value = width(TextMetrics.Face.HEADING, row.value(), s);
      if (row.kind() == MenuRow.Kind.TEXT) {
        if (width(TextMetrics.Face.BODY, row.label(), s) > inner - 24 * s) {
          return null;
        }
        twoLines.add(false);
      } else if (value > labelRoom || label > labelRoom) {
        return null;
      } else {
        twoLines.add(label + value + 24 * s > labelRoom);
      }
      height += (twoLines.get(twoLines.size() - 1) ? 28 + 18 : 28) * s;
    }
    if (head >= 0) {
      MenuRow row = menu.rows().get(head);
      float label = width(TextMetrics.Face.HEADING, caps(row.label()), HEAD_SCALE * s);
      float value = width(TextMetrics.Face.HEADING, row.value(), s);
      if (label + value + 24 * s > labelRoom) {
        return null;
      }
    }
    float total = height;
    boolean empty = shown.isEmpty();
    return new Block() {
      @Override
      public float height() {
        return total;
      }

      @Override
      public void lay(Sheet sheet, float x, float top) {
        Palette colour = look.colour();
        Strokes.fill(
            sheet.thin, x, top - total, columnWidth, total, CORNER * s, Palette.BACKGROUND, 0.7f);
        Strokes.outline(
            sheet.thin,
            x,
            top - total,
            columnWidth,
            total,
            CORNER * s,
            colour,
            empty && head >= 0 ? 0.3f : 0.75f);
        float y = top - CARD_PAD * s;
        if (named) {
          sheet.text(
              caps(look.caption()),
              x + 14 * s,
              y - 4 * s,
              0.85f * s,
              TextMetrics.Face.HEADING,
              colour,
              1f);
          y -= CAPTION * s;
        }
        if (head >= 0) {
          headRow(sheet, menu, head, x, columnWidth, y, colour, empty);
          y -= HEAD * s;
        }
        for (int k = 0; k < shown.size(); k++) {
          int r = shown.get(k);
          MenuRow row = menu.rows().get(r);
          boolean two = twoLines.get(k);
          float band = (two ? 28 + 18 : 28) * s;
          if (!two) {
            row(
                sheet,
                row,
                r == menu.selected(),
                x + CARD_PAD * s,
                x + columnWidth - CARD_PAD * s,
                y,
                band,
                x + CARD_PAD * s + ROW_LABEL_IN * s);
          } else {
            boolean selected = r == menu.selected();
            float bandLeft = x + CARD_PAD * s;
            float bandRight = x + columnWidth - CARD_PAD * s;
            if (selected) {
              lit(sheet, bandLeft, y - band + 3 * s, bandRight - bandLeft, band - 6 * s);
            }
            Palette textColour = selected ? Palette.YELLOW : Palette.WHITE;
            float strength = row.enabled() ? 1f : DISABLED;
            float textTop = y - (28 * s - 11 * s) / 2;
            sheet.text(
                caps(row.label()),
                bandLeft + ROW_LABEL_IN * s,
                textTop,
                s,
                TextMetrics.Face.HEADING,
                textColour,
                strength);
            value(
                sheet,
                row,
                selected,
                bandRight - 20 * s,
                textTop - 18 * s,
                s,
                textColour,
                strength);
          }
          y -= band;
        }
      }
    };
  }

  /** A group's first row as the head of its panel: larger, in the group's colour. */
  private static void headRow(
      Sheet sheet,
      MenuScreen menu,
      int r,
      float x,
      float columnWidth,
      float top,
      Palette colour,
      boolean empty) {
    float s = sheet.scale;
    MenuRow row = menu.rows().get(r);
    boolean selected = r == menu.selected();
    float left = x + CARD_PAD * s;
    float right = x + columnWidth - CARD_PAD * s;
    if (selected) {
      lit(sheet, left, top - HEAD * s + 4 * s, right - left, HEAD * s - 8 * s);
    } else if (!empty) {
      sheet.thick.add(
          new DrawList.Panel(x + 14 * s, top + CARD_PAD * s - 6 * s, 40 * s, 3 * s, colour, 0.95f));
    }
    float size = HEAD_SCALE * s;
    float textTop = top - (HEAD * s - 11 * size) / 2;
    float strength = row.enabled() ? (empty ? 0.55f : 1f) : DISABLED;
    sheet.text(
        caps(row.label()),
        left + ROW_LABEL_IN * s,
        textTop,
        size,
        TextMetrics.Face.HEADING,
        selected ? Palette.YELLOW : empty ? Palette.WHITE : colour,
        strength);
    value(
        sheet,
        row,
        selected,
        right - 20 * s,
        textTop - 1 * s,
        s,
        selected ? Palette.YELLOW : Palette.WHITE,
        strength);
    if (!empty) {
      Strokes.line(
          sheet.thin, left + 4 * s, top - HEAD * s, right - 4 * s, top - HEAD * s, colour, 0.25f);
    }
  }

  /** The lines under the first group's panel, wrapped to its width. Null where one cannot be. */
  private static Block lines(List<String> lines, float columnWidth, float s) {
    double room = (columnWidth - 2 * LINE_IN * s) / s;
    List<String> wrapped = new ArrayList<>();
    for (String line : lines) {
      if (line.isEmpty() || Table.isRow(line)) {
        wrapped.add(line);
        continue;
      }
      List<String> parts = TextFit.wrap(line, room);
      for (String part : parts) {
        if (TextMetrics.width(part) > room) {
          return null;
        }
      }
      wrapped.addAll(parts);
    }
    while (!wrapped.isEmpty() && wrapped.get(wrapped.size() - 1).isEmpty()) {
      wrapped.remove(wrapped.size() - 1);
    }
    for (List<String> table : tables(wrapped)) {
      if (Table.width(table) > room) {
        return null;
      }
    }
    float height = wrapped.size() * TextMetrics.LINE_HEIGHT * s;
    return new Block() {
      @Override
      public float height() {
        return height;
      }

      @Override
      public void lay(Sheet sheet, float x, float top) {
        lines(sheet, wrapped, x + LINE_IN * s, l -> top - l * TextMetrics.LINE_HEIGHT * s, 0.8f);
      }
    };
  }

  /** The tables among lines: each run of rows one after another. */
  private static List<List<String>> tables(List<String> lines) {
    List<List<String>> tables = new ArrayList<>();
    int l = 0;
    while (l < lines.size()) {
      int end = l;
      while (end < lines.size() && Table.isRow(lines.get(end))) {
        end++;
      }
      if (end > l) {
        tables.add(lines.subList(l, end));
      }
      l = Math.max(end, l + 1);
    }
    return tables;
  }

  /**
   * Lines of text in the body's face, each at its top; a table among them in columns
   * (docs/adr/0128).
   *
   * @param top the top of each line by its index
   */
  private static void lines(
      Sheet sheet, List<String> lines, float left, IntToDoubleFunction top, float strength) {
    int l = 0;
    while (l < lines.size()) {
      String line = lines.get(l);
      if (!Table.isRow(line)) {
        sheet.text(
            line,
            left,
            (float) top.applyAsDouble(l),
            sheet.scale,
            TextMetrics.Face.BODY,
            Palette.WHITE,
            strength);
        l++;
        continue;
      }
      int end = l;
      while (end < lines.size() && Table.isRow(lines.get(end))) {
        end++;
      }
      table(sheet, lines.subList(l, end), l, left, top, strength);
      l = end;
    }
  }

  /**
   * A table in columns: its heading in the frame's colour over a rule, its names from the left, and
   * each other cell against its column's right edge. Its heading sets the columns (Table.parts).
   *
   * @param first the index of its first row among the lines
   */
  private static void table(
      Sheet sheet,
      List<String> rows,
      int first,
      float left,
      IntToDoubleFunction top,
      float strength) {
    float s = sheet.scale;
    float[] widths = Table.columns(rows);
    float[] ends = new float[widths.length];
    float x = left;
    for (int c = 0; c < widths.length; c++) {
      x += (c > 0 ? Table.GAP * s : 0) + widths[c] * s;
      ends[c] = x;
    }
    float wide = x - left;
    float line = TextMetrics.LINE_HEIGHT * s;
    for (int r = 0; r < rows.size(); r++) {
      String row = rows.get(r);
      float y = (float) top.applyAsDouble(first + r);
      boolean heading = Table.heading(row);
      if (heading) {
        Strokes.line(
            sheet.thin, left, y - line + 2 * s, left + wide, y - line + 2 * s, Palette.SOLID, 0.5f);
      }
      List<String> cells = Table.cells(row);
      for (int c = 0; c < cells.size(); c++) {
        String cell = cells.get(c);
        if (cell.isBlank()) {
          continue;
        }
        float at = c == 0 ? left : ends[c] - width(TextMetrics.Face.BODY, cell, s);
        sheet.text(
            cell,
            at,
            y,
            s,
            TextMetrics.Face.BODY,
            heading ? Palette.SOLID : Palette.WHITE,
            heading ? 0.95f : strength);
      }
    }
  }

  /** The most height of the picture's box, at the standard size. */
  private static final float PICTURE_MOST = 190f;

  /** The picture beside the setup's panels: a panel with its caption and its shapes fitted in. */
  private static Block preview(SetupPreview.Preview preview, float columnWidth, float s) {
    float boxWidth = columnWidth - 2 * CARD_PAD * s;
    float boxHeight = Math.min(columnWidth * 0.6f, PICTURE_MOST * s);
    float height = 2 * CARD_PAD * s + CAPTION * s + boxHeight;
    float captionSize = 0.85f * s;
    String caption =
        TextMetrics.fit(
            TextMetrics.Face.HEADING,
            caps(preview.caption()),
            (columnWidth - 28 * s) / captionSize);
    return new Block() {
      @Override
      public float height() {
        return height;
      }

      @Override
      public void lay(Sheet sheet, float x, float top) {
        panel(sheet, x, top - height, columnWidth, height, Palette.SOLID);
        sheet.text(
            caption,
            x + 14 * s,
            top - CARD_PAD * s - 4 * s,
            captionSize,
            TextMetrics.Face.HEADING,
            Palette.SOLID,
            1f);
        float boxTop = top - CARD_PAD * s - CAPTION * s;
        float k =
            (float) (Math.min(boxWidth / preview.width(), boxHeight / preview.height()) * 0.92);
        float left = x + CARD_PAD * s + (boxWidth - (float) preview.width() * k) / 2;
        float bottom = boxTop - boxHeight + (boxHeight - (float) preview.height() * k) / 2;
        for (DrawList.Shape shape : preview.shapes().shapes()) {
          fitted(sheet.thin, shape, left, bottom, k, s);
        }
      }
    };
  }

  /** A shape of a picture in the window: placed and sized by a scale, but a dot's size kept. */
  private static void fitted(
      DrawList list, DrawList.Shape shape, float left, float bottom, float k, float s) {
    switch (shape) {
      case DrawList.Polyline line -> {
        float[] xy = new float[line.size() * 2];
        for (int i = 0; i < line.size(); i++) {
          xy[i * 2] = left + line.x(i) * k;
          xy[i * 2 + 1] = bottom + line.y(i) * k;
        }
        list.add(new DrawList.Polyline(xy, line.closed(), line.colour(), line.strength()));
      }
      case DrawList.Disc disc ->
          list.add(
              new DrawList.Disc(
                  left + disc.x() * k,
                  bottom + disc.y() * k,
                  Math.max(1.5f * s, disc.radius() * k),
                  disc.filled(),
                  disc.colour(),
                  disc.strength()));
      case DrawList.Dot dot ->
          list.add(
              new DrawList.Dot(
                  left + dot.x() * k,
                  bottom + dot.y() * k,
                  dot.size() * s,
                  dot.colour(),
                  dot.strength()));
      case DrawList.Panel panel -> list.add(panel);
    }
  }

  /** A row in no group as a button; its value, if any, in a line under it. */
  private static Block button(MenuScreen menu, int r, float columnWidth, float s) {
    MenuRow row = menu.rows().get(r);
    boolean selected = r == menu.selected();
    String label = caps(row.label());
    float size = BUTTON_SCALE * s;
    float wide =
        Math.min(
            columnWidth, Math.max(220 * s, width(TextMetrics.Face.HEADING, label, size) + 60 * s));
    float under = row.value().isEmpty() ? 0 : TextMetrics.LINE_HEIGHT * s + 6 * s;
    float height = BUTTON * s + under;
    return new Block() {
      @Override
      public float height() {
        return height;
      }

      @Override
      public void lay(Sheet sheet, float x, float top) {
        float y = top - BUTTON * s;
        Palette frame = row.enabled() ? Palette.YELLOW : Palette.WHITE;
        Strokes.fill(
            sheet.thin, x, y, wide, BUTTON * s, CORNER * s, frame, selected ? 0.3f : 0.06f);
        Strokes.outline(
            sheet.thick,
            x,
            y,
            wide,
            BUTTON * s,
            CORNER * s,
            frame,
            selected ? 1f : row.enabled() ? 0.5f : 0.25f);
        float textWidth = width(TextMetrics.Face.HEADING, label, size);
        sheet.text(
            label,
            x + (wide - textWidth) / 2,
            top - (BUTTON * s - 11 * size) / 2,
            size,
            TextMetrics.Face.HEADING,
            selected ? Palette.YELLOW : Palette.WHITE,
            row.enabled() ? 1f : DISABLED);
        sheet.text(
            row.value(), x + 14 * s, y - 6 * s, s, TextMetrics.Face.BODY, Palette.WHITE, 0.75f);
      }
    };
  }

  // ------------------------------------------------------------------ shapes

  /** A panel: its ground and its rounded frame. */
  private static void panel(Sheet sheet, float x, float y, float w, float h, Palette frame) {
    float c = CORNER * sheet.scale;
    Strokes.fill(sheet.thin, x, y, w, h, c, Palette.BACKGROUND, PANEL_GROUND);
    Strokes.outline(sheet.thin, x, y, w, h, c, frame, FRAME);
  }

  /** A small filled triangle pointing left (-1) or right (+1). */
  private static void arrow(DrawList list, float x, float y, float size, int way) {
    float[] p = {
      x + way * size, y, x - way * size * 0.6f, y + size, x - way * size * 0.6f, y - size
    };
    list.add(new DrawList.Polyline(p, true, Palette.YELLOW, 0.9f));
    list.add(new DrawList.Dot(x, y, size * 0.9f, Palette.YELLOW, 0.9f));
  }
}
