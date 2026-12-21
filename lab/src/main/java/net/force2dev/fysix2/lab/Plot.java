package net.force2dev.fysix2.lab;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** A simple line diagram, written as SVG. */
final class Plot {

  /** A line in the diagram. */
  record Series(String name, List<double[]> points) {}

  /** A circle in data coordinates, for bodies in a diagram of positions. */
  record Circle(String name, double x, double y, double radius) {}

  private static final String[] COLOURS = {"#2f6fd6", "#d6452f", "#2f9d58", "#8a4fd6", "#b8860b"};
  private static final int WIDTH = 760;
  private static final int HEIGHT = 460;
  private static final int LEFT = 70;
  private static final int RIGHT = 20;
  private static final int TOP = 36;
  private static final int BOTTOM = 48;

  private final String file;
  private final String title;
  private final String xLabel;
  private final String yLabel;
  private final boolean equalAspect;
  private final List<Series> series = new ArrayList<>();
  private final List<Circle> circles = new ArrayList<>();

  /**
   * Creates an empty diagram.
   *
   * @param file file name, ending in .svg
   * @param title heading
   * @param xLabel what the horizontal axis shows
   * @param yLabel what the vertical axis shows
   * @param equalAspect true for a map of positions, where a unit is equally long on both axes
   */
  Plot(String file, String title, String xLabel, String yLabel, boolean equalAspect) {
    this.file = file;
    this.title = title;
    this.xLabel = xLabel;
    this.yLabel = yLabel;
    this.equalAspect = equalAspect;
  }

  String file() {
    return file;
  }

  String title() {
    return title;
  }

  Plot line(String name, List<double[]> points) {
    series.add(new Series(name, List.copyOf(points)));
    return this;
  }

  Plot circle(String name, double x, double y, double radius) {
    circles.add(new Circle(name, x, y, radius));
    return this;
  }

  String toSvg() {
    double minX = Double.POSITIVE_INFINITY;
    double maxX = Double.NEGATIVE_INFINITY;
    double minY = Double.POSITIVE_INFINITY;
    double maxY = Double.NEGATIVE_INFINITY;
    for (Series s : series) {
      for (double[] point : s.points()) {
        if (Double.isNaN(point[1])) {
          continue;
        }
        minX = Math.min(minX, point[0]);
        maxX = Math.max(maxX, point[0]);
        minY = Math.min(minY, point[1]);
        maxY = Math.max(maxY, point[1]);
      }
    }
    for (Circle c : circles) {
      minX = Math.min(minX, c.x() - c.radius());
      maxX = Math.max(maxX, c.x() + c.radius());
      minY = Math.min(minY, c.y() - c.radius());
      maxY = Math.max(maxY, c.y() + c.radius());
    }
    if (!(maxX > minX)) {
      maxX = minX + 1;
    }
    if (!(maxY > minY)) {
      maxY = minY + 1;
    }
    double plotWidth = WIDTH - LEFT - RIGHT;
    double plotHeight = HEIGHT - TOP - BOTTOM;
    double scaleX = plotWidth / (maxX - minX);
    double scaleY = plotHeight / (maxY - minY);
    if (equalAspect) {
      scaleX = Math.min(scaleX, scaleY);
      scaleY = scaleX;
    }
    // What the far ends of the frame stand for; with equal aspect one axis shows more than the
    // data spans.
    maxX = minX + plotWidth / scaleX;
    maxY = minY + plotHeight / scaleY;
    StringBuilder out = new StringBuilder();
    out.append(
        String.format(
            Locale.ROOT,
            "<svg xmlns=\"http://www.w3.org/2000/svg\" viewBox=\"0 0 %d %d\" font-family=\"sans-serif\""
                + " font-size=\"12\">%n",
            WIDTH,
            HEIGHT));
    out.append("<rect width=\"100%\" height=\"100%\" fill=\"#ffffff\"/>\n");
    out.append(text(LEFT, 20, "start", "#111111", title, 14));
    out.append(
        String.format(
            Locale.ROOT,
            "<rect x=\"%d\" y=\"%d\" width=\"%.0f\" height=\"%.0f\" fill=\"none\" stroke=\"#999999\"/>%n",
            LEFT,
            TOP,
            plotWidth,
            plotHeight));
    out.append(text(LEFT, HEIGHT - BOTTOM + 16, "start", "#444444", Measurement.number(minX), 12));
    out.append(
        text(WIDTH - RIGHT, HEIGHT - BOTTOM + 16, "end", "#444444", Measurement.number(maxX), 12));
    out.append(text(WIDTH / 2, HEIGHT - BOTTOM + 32, "middle", "#444444", xLabel, 12));
    out.append(text(LEFT - 6, HEIGHT - BOTTOM, "end", "#444444", Measurement.number(minY), 12));
    out.append(text(LEFT - 6, TOP + 10, "end", "#444444", Measurement.number(maxY), 12));
    out.append(text(LEFT - 6, TOP + 28, "end", "#444444", yLabel, 12));
    for (Circle c : circles) {
      out.append(
          String.format(
              Locale.ROOT,
              "<circle cx=\"%.1f\" cy=\"%.1f\" r=\"%.1f\" fill=\"#e9dcc3\" stroke=\"#a08040\"/>%n",
              LEFT + (c.x() - minX) * scaleX,
              HEIGHT - BOTTOM - (c.y() - minY) * scaleY,
              c.radius() * scaleX));
      out.append(
          text(
              (int) (LEFT + (c.x() - minX) * scaleX),
              (int) (HEIGHT - BOTTOM - (c.y() - minY) * scaleY) + 4,
              "middle",
              "#604810",
              c.name(),
              11));
    }
    for (int k = 0; k < series.size(); k++) {
      Series s = series.get(k);
      String colour = COLOURS[k % COLOURS.length];
      // A point without a value breaks the line: the parts on either side are not joined.
      StringBuilder points = new StringBuilder();
      for (int i = 0; i <= s.points().size(); i++) {
        boolean gap = i == s.points().size() || Double.isNaN(s.points().get(i)[1]);
        if (gap) {
          if (points.length() > 0) {
            out.append(
                String.format(
                    Locale.ROOT,
                    "<polyline fill=\"none\" stroke=\"%s\" stroke-width=\"1.5\" points=\"%s\"/>%n",
                    colour,
                    points.toString().strip()));
            points.setLength(0);
          }
          continue;
        }
        double[] point = s.points().get(i);
        points.append(
            String.format(
                Locale.ROOT,
                "%.1f,%.1f ",
                LEFT + (point[0] - minX) * scaleX,
                HEIGHT - BOTTOM - (point[1] - minY) * scaleY));
      }
      out.append(text(LEFT + 10 + k * 170, TOP + 16, "start", colour, "— " + s.name(), 12));
    }
    out.append("</svg>\n");
    return out.toString();
  }

  private static String text(int x, int y, String anchor, String colour, String content, int size) {
    return String.format(
        Locale.ROOT,
        "<text x=\"%d\" y=\"%d\" text-anchor=\"%s\" fill=\"%s\" font-size=\"%d\">%s</text>%n",
        x,
        y,
        anchor,
        colour,
        size,
        content.replace("&", "&amp;").replace("<", "&lt;"));
  }
}
