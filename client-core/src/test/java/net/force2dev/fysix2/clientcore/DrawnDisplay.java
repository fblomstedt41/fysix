package net.force2dev.fysix2.clientcore;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.force2dev.fysix2.clientcore.api.DrawList;
import net.force2dev.fysix2.clientcore.api.GamePane;
import net.force2dev.fysix2.clientcore.api.InterfaceDrawing;
import net.force2dev.fysix2.clientcore.api.Palette;
import net.force2dev.fysix2.clientcore.api.TextMetrics;

/**
 * Reads a pane's drawn display as the player reads it (docs/adr/0130): the lives as small ships
 * after a player's name, and the goal box's rows with the mark before each goal. The tests of the
 * game hold these against the match, so that what is drawn is the game's own and not only the lines
 * the display is made from (the requirements auditor's round 5, B1).
 */
final class DrawnDisplay {

  private DrawnDisplay() {}

  /**
   * The lives drawn after a name: the small ships in a row, or the number after one ship; 0 for one
   * faint ship.
   *
   * @param name the name as drawn, in capitals
   */
  static int lives(GamePane pane, String name) {
    InterfaceDrawing drawn = pane.display();
    InterfaceDrawing.Text named =
        drawn.texts().stream()
            .filter(t -> t.text().equals(name))
            .findFirst()
            .orElseThrow(() -> new AssertionError("no " + name + " among " + texts(drawn)));
    // A life is a ship's outline: a closed line of four points, its middle on the name's row.
    List<float[]> ships = new ArrayList<>();
    for (DrawList list : drawn.shapes()) {
      for (DrawList.Shape shape : list.shapes()) {
        if (shape instanceof DrawList.Polyline line && line.closed() && line.size() == 4) {
          float[] b = bounds(line);
          float middle = (b[1] + b[3]) / 2;
          if (middle > named.bottom() && middle < named.top() && b[0] >= named.right()) {
            ships.add(new float[] {b[0], b[1], b[2], b[3], line.strength()});
          }
        }
      }
    }
    ships.sort(Comparator.comparingDouble(b -> b[0]));
    // The ships stand in a row from just after the name, each a ship's width or so from the last.
    List<float[]> row = new ArrayList<>();
    float from = named.right();
    for (float[] ship : ships) {
      float wide = ship[2] - ship[0];
      if (ship[0] - from > 2 * wide) {
        break;
      }
      row.add(ship);
      from = ship[0];
    }
    if (row.isEmpty()) {
      throw new AssertionError("no lives after " + name);
    }
    if (row.size() == 1) {
      float[] ship = row.getFirst();
      for (InterfaceDrawing.Text text : drawn.texts()) {
        if (text.text().matches("\\d+")
            && text.left() >= ship[2] - 1
            && text.left() - ship[2] < ship[2] - ship[0]
            && text.bottom() < ship[3]
            && text.top() > ship[1]) {
          return Integer.parseInt(text.text());
        }
      }
      if (ship[4] < 0.5f) {
        return 0;
      }
    }
    return row.size();
  }

  /**
   * The goal box's rows from the top, its heading left out: a headline as it stands; a goal as its
   * mark, "[ ] " open, "( ) " optional, "[x] " reached or "[!] " failed, then its text, joined
   * across the lines it is broken into; any other row, such as a mission's latest text, as it
   * stands, joined across the lines it is broken into at the box's left edge. Empty when no box is
   * drawn.
   */
  static List<String> box(GamePane pane) {
    return rows(pane).stream().map(Row::text).toList();
  }

  /**
   * The mission's latest text in the goal box (docs/adr/0130), joined across the lines it is broken
   * into; empty when the box shows none. It is the one row that is neither a headline, nor a goal,
   * nor the line that says how many goals more there are.
   */
  static String story(GamePane pane) {
    return rows(pane).stream()
        .filter(row -> row.kind() == Kind.OTHER && !row.text().matches("\\(\\d+ mål till\\)"))
        .map(Row::text)
        .findFirst()
        .orElse("");
  }

  /** What a row of the goal box is. */
  private enum Kind {
    HEAD,
    GOAL,
    OTHER
  }

  /** A row of the goal box, as {@link #box} gives it, and what it is. */
  private record Row(Kind kind, String text) {}

  private static List<Row> rows(GamePane pane) {
    InterfaceDrawing drawn = pane.display();
    // The box's frame: the one closed outline in the interface's colour (as SharedFramingTest).
    float[] frame = null;
    for (DrawList list : drawn.shapes()) {
      for (DrawList.Shape shape : list.shapes()) {
        if (shape instanceof DrawList.Polyline line
            && line.closed()
            && line.size() > 8
            && line.colour() == Palette.SOLID) {
          frame = bounds(line);
        }
      }
    }
    if (frame == null) {
      return List.of();
    }
    // The marks in it: a box's outline of four points, or a ring.
    List<Mark> marks = new ArrayList<>();
    for (DrawList list : drawn.shapes()) {
      for (DrawList.Shape shape : list.shapes()) {
        if (shape instanceof DrawList.Polyline line
            && line.closed()
            && line.size() == 4
            && inside(bounds(line), frame)) {
          float[] b = bounds(line);
          String kind =
              switch (line.colour()) {
                case WHITE -> "[ ] ";
                case SOLID -> "[x] ";
                case RED -> "[!] ";
                default -> "?" + line.colour() + " ";
              };
          marks.add(new Mark(kind, b[2], (b[1] + b[3]) / 2));
        } else if (shape instanceof DrawList.Disc disc
            && !disc.filled()
            && inside(
                new float[] {
                  disc.x() - disc.radius(),
                  disc.y() - disc.radius(),
                  disc.x() + disc.radius(),
                  disc.y() + disc.radius()
                },
                frame)) {
          marks.add(new Mark("( ) ", disc.x() + disc.radius(), disc.y()));
        }
      }
    }
    List<InterfaceDrawing.Text> inBox = new ArrayList<>();
    for (InterfaceDrawing.Text text : drawn.texts()) {
      if (inside(new float[] {text.left(), text.bottom(), text.right(), text.top()}, frame)) {
        inBox.add(text);
      }
    }
    inBox.sort(Comparator.comparingDouble(t -> -t.top()));
    List<Row> rows = new ArrayList<>();
    float goalLeft = Float.NaN;
    float otherLeft = Float.NaN;
    for (int i = 1; i < inBox.size(); i++) {
      InterfaceDrawing.Text text = inBox.get(i);
      if (text.face() == TextMetrics.Face.HEADING) {
        rows.add(new Row(Kind.HEAD, text.text()));
        goalLeft = Float.NaN;
        otherLeft = Float.NaN;
        continue;
      }
      String mark = null;
      for (Mark m : marks) {
        if (m.middle() > text.bottom()
            && m.middle() < text.top()
            && m.right() <= text.left() + 1
            && text.left() - m.right() < text.top() - text.bottom()) {
          mark = m.kind();
        }
      }
      if (mark != null) {
        rows.add(new Row(Kind.GOAL, mark + text.text()));
        goalLeft = text.left();
        otherLeft = Float.NaN;
      } else if (Math.abs(text.left() - goalLeft) < 0.5f
          || Math.abs(text.left() - otherLeft) < 0.5f) {
        // A goal's text, or a mission's, broken onto the next line.
        Row last = rows.getLast();
        rows.set(rows.size() - 1, new Row(last.kind(), last.text() + " " + text.text()));
      } else {
        rows.add(new Row(Kind.OTHER, text.text()));
        goalLeft = Float.NaN;
        otherLeft = text.left();
      }
    }
    return rows;
  }

  /** The box's goals only, each as {@link #box} gives it, and the line that says how many more. */
  static List<String> goals(GamePane pane) {
    return box(pane).stream()
        .filter(
            row ->
                row.startsWith("[ ] ")
                    || row.startsWith("( ) ")
                    || row.startsWith("[x] ")
                    || row.startsWith("[!] ")
                    || row.matches("\\(\\d+ mål till\\)"))
        .toList();
  }

  private record Mark(String kind, float right, float middle) {}

  private static float[] bounds(DrawList.Polyline line) {
    float[] b = {line.x(0), line.y(0), line.x(0), line.y(0)};
    for (int i = 1; i < line.size(); i++) {
      b[0] = Math.min(b[0], line.x(i));
      b[1] = Math.min(b[1], line.y(i));
      b[2] = Math.max(b[2], line.x(i));
      b[3] = Math.max(b[3], line.y(i));
    }
    return b;
  }

  private static boolean inside(float[] b, float[] frame) {
    return b[0] >= frame[0] - 1
        && b[1] >= frame[1] - 1
        && b[2] <= frame[2] + 1
        && b[3] <= frame[3] + 1;
  }

  private static List<String> texts(InterfaceDrawing drawn) {
    return drawn.texts().stream().map(InterfaceDrawing.Text::text).toList();
  }
}
