package net.force2dev.fysix2.clientcore.internal;

import java.util.ArrayList;
import java.util.List;
import net.force2dev.fysix2.clientcore.api.DrawList;
import net.force2dev.fysix2.clientcore.api.Palette;

/**
 * The shapes the cockpit look is drawn with (docs/adr/0125, docs/adr/0126): rounded frames and
 * grounds, lines and arcs, made of the drawing language's lines and panels.
 */
final class Strokes {

  private Strokes() {}

  /** A rounded frame. */
  static void outline(
      DrawList list, float x, float y, float w, float h, float c, Palette colour, float strength) {
    List<Float> p = new ArrayList<>();
    corner(p, x + w - c, y + h - c, c, 0, 90);
    corner(p, x + c, y + h - c, c, 90, 180);
    corner(p, x + c, y + c, c, 180, 270);
    corner(p, x + w - c, y + c, c, 270, 360);
    float[] points = new float[p.size()];
    for (int i = 0; i < points.length; i++) {
      points[i] = p.get(i);
    }
    list.add(new DrawList.Polyline(points, true, colour, strength));
  }

  private static void corner(List<Float> p, float cx, float cy, float r, float from, float to) {
    for (int i = 0; i <= 6; i++) {
      double a = Math.toRadians(from + (to - from) * i / 6.0);
      p.add((float) (cx + r * Math.cos(a)));
      p.add((float) (cy + r * Math.sin(a)));
    }
  }

  /**
   * A rounded ground, in strips at its corners so that it follows its frame.
   *
   * @return the panels it is made of, in the order added
   */
  static List<DrawList.Panel> fill(
      float x, float y, float w, float h, float c, Palette colour, float strength) {
    List<DrawList.Panel> panels = new ArrayList<>();
    int n = Math.max(1, Math.min(8, Math.round(c / 2)));
    float step = c / n;
    for (int i = 0; i < n; i++) {
      float d = (i + 0.5f) * step;
      float in = (float) (c - Math.sqrt(Math.max(0, c * c - (c - d) * (c - d))));
      panels.add(new DrawList.Panel(x + in, y + i * step, w - 2 * in, step, colour, strength));
      panels.add(
          new DrawList.Panel(x + in, y + h - (i + 1) * step, w - 2 * in, step, colour, strength));
    }
    panels.add(new DrawList.Panel(x, y + c, w, h - 2 * c, colour, strength));
    return panels;
  }

  /** A rounded ground added to a list. */
  static void fill(
      DrawList list, float x, float y, float w, float h, float c, Palette colour, float strength) {
    fill(x, y, w, h, c, colour, strength).forEach(list::add);
  }

  /** A straight line. */
  static void line(
      DrawList list, float x1, float y1, float x2, float y2, Palette colour, float strength) {
    list.add(new DrawList.Polyline(new float[] {x1, y1, x2, y2}, false, colour, strength));
  }

  /**
   * An arc of a circle, from one angle to another in degrees counter-clockwise from the x axis; an
   * arc of no length adds nothing.
   */
  static void arc(
      DrawList list,
      float cx,
      float cy,
      float r,
      double from,
      double to,
      Palette colour,
      float strength) {
    int n = (int) Math.ceil(Math.abs(to - from) / 6.0);
    if (n == 0) {
      return;
    }
    float[] points = new float[2 * (n + 1)];
    for (int i = 0; i <= n; i++) {
      double a = Math.toRadians(from + (to - from) * i / n);
      points[2 * i] = (float) (cx + r * Math.cos(a));
      points[2 * i + 1] = (float) (cy + r * Math.sin(a));
    }
    list.add(new DrawList.Polyline(points, false, colour, strength));
  }
}
