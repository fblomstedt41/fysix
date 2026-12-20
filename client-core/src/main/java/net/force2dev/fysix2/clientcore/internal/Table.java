package net.force2dev.fysix2.clientcore.internal;

import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.clientcore.api.TextMetrics;

/**
 * A table in a menu's lines (docs/adr/0128): a line whose cells are parted by {@link #CELL} is a
 * row, and lines of rows one after another are one table. A row whose first cell is blank is the
 * table's heading. The first column is the rows' names, set from the left; each other column is as
 * wide as its widest cell, its cells set against its right edge, {@link #GAP} apart. The logic
 * composes a table by {@link #parts}, which fits it to a width and pads its heading so that the
 * heading alone sets every column; the menu's look draws it by {@link #columns}. A table read on
 * through keeps its heading on top ({@link #inView}), so its columns stand still.
 */
final class Table {

  /** What parts the cells of a row. */
  static final char CELL = '\t';

  /** The room between two columns, in pixels at the standard size. */
  static final float GAP = 18f;

  private Table() {}

  /**
   * Whether a line is a row of a table.
   *
   * @param line the line
   * @return true when it has cells
   */
  static boolean isRow(String line) {
    return line.indexOf(CELL) >= 0;
  }

  /**
   * Whether a row is a table's heading: its first cell, over the names, is blank. A name is never
   * blank: the profiles' and the ranking's files hold none (StandingsChecks).
   *
   * @param line the row
   * @return true when it is
   */
  static boolean heading(String line) {
    return isRow(line) && cells(line).get(0).isBlank();
  }

  /**
   * The headings a language's header names, two spaces or more apart.
   *
   * @param header the header
   * @return the headings
   */
  static List<String> headings(String header) {
    return List.of(header.strip().split(" {2,}"));
  }

  /**
   * Where the heading of the table a line stands in is.
   *
   * @param lines the lines
   * @param at the line's index
   * @return the heading's index, or -1 when the line is no row or its table has no heading
   */
  static int headingOf(List<String> lines, int at) {
    if (at < 0 || at >= lines.size() || !isRow(lines.get(at))) {
      return -1;
    }
    int i = at;
    while (i > 0 && !heading(lines.get(i)) && isRow(lines.get(i - 1))) {
      i--;
    }
    return heading(lines.get(i)) ? i : -1;
  }

  /**
   * The lines from one to another as they are shown when the rest is read on to: where the first is
   * a row inside a table and at least two lines are in view, its table's heading takes its place,
   * so that the columns keep their widths and their names. The row it hides was in view one line
   * before. With room for one line, the line itself is shown, so that every row comes into view in
   * its turn.
   *
   * @param lines all the lines
   * @param first the first shown
   * @param end the one after the last shown
   * @return the lines shown
   */
  static List<String> inView(List<String> lines, int first, int end) {
    return inView(lines, lines, first, end);
  }

  /**
   * Things shown as lines, such as a menu's rows, from one to another as {@link #inView(List, int,
   * int)} shows lines.
   *
   * @param things all of them
   * @param texts each one's text: a row of a table, or another line
   * @param first the first shown
   * @param end the one after the last shown
   * @param <T> what they are
   * @return those shown
   */
  static <T> List<T> inView(List<T> things, List<String> texts, int first, int end) {
    List<T> view = new ArrayList<>(things.subList(first, end));
    int heading = headingOf(texts, first);
    if (view.size() >= 2 && heading >= 0 && heading < first) {
      view.set(0, things.get(heading));
    }
    return view;
  }

  /**
   * A row of cells.
   *
   * @param cells the cells, the name's first
   * @return the line
   */
  static String row(List<String> cells) {
    List<String> plain = new ArrayList<>();
    for (String cell : cells) {
      // A tab in a name, as a file edited by hand may hold, is no break between cells.
      plain.add(cell.replace(CELL, ' '));
    }
    return String.join(String.valueOf(CELL), plain);
  }

  /**
   * The cells of a row.
   *
   * @param line the row
   * @return its cells, the name's first
   */
  static List<String> cells(String line) {
    return List.of(line.split(String.valueOf(CELL), -1));
  }

  /**
   * How wide each column of a table is: as wide as its widest cell, in the body's face.
   *
   * @param rows the table's rows
   * @return the widths in pixels at the standard size, the names' first
   */
  static float[] columns(List<String> rows) {
    int count = 0;
    for (String row : rows) {
      count = Math.max(count, cells(row).size());
    }
    float[] widths = new float[count];
    for (String row : rows) {
      List<String> cells = cells(row);
      for (int c = 0; c < cells.size(); c++) {
        widths[c] = Math.max(widths[c], TextMetrics.width(cells.get(c)));
      }
    }
    return widths;
  }

  /**
   * How wide a table is drawn: its columns and the gaps between them.
   *
   * @param rows the table's rows
   * @return the width in pixels at the standard size
   */
  static double width(List<String> rows) {
    float[] widths = columns(rows);
    double width = 0;
    for (int c = 0; c < widths.length; c++) {
      width += widths[c] + (c > 0 ? GAP : 0);
    }
    return width;
  }

  /**
   * A table of names and their numbers in as few parts as fit a width, one under the other, each
   * with its heading and all the names, an empty line between: the columns in order, as many in
   * each part as fit. Names too long for a part of one column are cut. Each part's heading is
   * padded so that it alone sets its columns' widths.
   *
   * @param headings the headings of the numbers' columns
   * @param names the rows' names
   * @param numbers each row's numbers, one under each heading
   * @param room the width a part may have, in pixels at the standard size
   * @return the lines
   */
  static List<String> parts(
      List<String> headings, List<String> names, List<List<String>> numbers, double room) {
    float widest = 0;
    for (int c = 0; c < headings.size(); c++) {
      widest = Math.max(widest, TextMetrics.width(headings.get(c)));
      for (List<String> own : numbers) {
        widest = c < own.size() ? Math.max(widest, TextMetrics.width(own.get(c))) : widest;
      }
    }
    // Room for a name beside the widest column, less the padding of the heading's two cells.
    double nameRoom = room - GAP - widest - 2 * TextMetrics.width(" ");
    List<String> fitted = new ArrayList<>();
    for (String name : names) {
      fitted.add(TextMetrics.fit(name, Math.max(0, nameRoom)));
    }
    List<String> lines = new ArrayList<>();
    int from = 0;
    while (from < headings.size()) {
      int to = from + 1;
      while (to < headings.size() && width(part(headings, fitted, numbers, from, to + 1)) <= room) {
        to++;
      }
      if (!lines.isEmpty()) {
        lines.add("");
      }
      lines.addAll(part(headings, fitted, numbers, from, to));
      from = to;
    }
    return lines;
  }

  /**
   * A table's rows with its heading padded with spaces before each cell, until each is at least as
   * wide as its column: then the heading alone sets the columns, in view or not.
   */
  private static List<String> padded(List<String> rows) {
    float[] widths = columns(rows);
    List<String> out = new ArrayList<>();
    for (String row : rows) {
      if (!heading(row)) {
        out.add(row);
        continue;
      }
      List<String> cells = new ArrayList<>();
      List<String> own = cells(row);
      for (int c = 0; c < own.size(); c++) {
        StringBuilder cell = new StringBuilder(own.get(c));
        while (TextMetrics.width(cell.toString()) < widths[c]) {
          cell.insert(0, ' ');
        }
        cells.add(cell.toString());
      }
      out.add(row(cells));
    }
    return out;
  }

  /** The rows of the columns from one to another, the heading first. */
  private static List<String> part(
      List<String> headings, List<String> names, List<List<String>> numbers, int from, int to) {
    List<String> rows = new ArrayList<>();
    List<String> heading = new ArrayList<>();
    heading.add(" ");
    heading.addAll(headings.subList(from, to));
    rows.add(row(heading));
    for (int r = 0; r < names.size(); r++) {
      List<String> cells = new ArrayList<>();
      cells.add(names.get(r));
      List<String> own = numbers.get(r);
      cells.addAll(own.subList(Math.min(from, own.size()), Math.min(to, own.size())));
      rows.add(row(cells));
    }
    return padded(rows);
  }
}
