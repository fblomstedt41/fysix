package net.force2dev.fysix2.clientcore.internal;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.force2dev.fysix2.sim.api.ShipState;
import net.force2dev.fysix2.sim.api.Vec2;
import net.force2dev.fysix2.sim.api.WorldView;

/** The text shown on top of the flight lab: measurements, and the tuning panel when it is open. */
public final class LabHud {

  /**
   * Measurements of the running program (FX_R18.16).
   *
   * @param framesPerSecond frames drawn per second
   * @param stepMillis mean time one simulation step takes, in milliseconds
   * @param drawMillis mean time drawing one frame takes, in milliseconds
   */
  public record Timing(double framesPerSecond, double stepMillis, double drawMillis) {}

  private LabHud() {}

  /** What stands between a line and the word added to its end. */
  private static final String GAP = "   ";

  private static String fixed(String format, double value) {
    return String.format(Locale.ROOT, format, value);
  }

  /**
   * The always-visible lines: what the ship is doing and how the program is doing.
   *
   * @param view the world
   * @param particles the exhaust particles
   * @param timing measurements of the program
   * @param texts the interface's words, in the language in force (FX_R16.09)
   * @return the lines, top to bottom
   */
  public static List<String> status(
      WorldView view, Particles particles, Timing timing, Texts texts) {
    ShipState ship = view.ship(0);
    Vec2 gravity = view.gravityAt(ship.x(), ship.y());
    List<String> lines = new ArrayList<>();
    lines.add(
        texts.format("lab.speed", fixed("%6.1f", ship.speed()), fixed("%6.1f", gravity.length()))
            + (ship.landed() ? GAP + texts.get("lab.landed") : ""));
    lines.add(texts.format("lab.position", fixed("%8.0f", ship.x()), fixed("%8.0f", ship.y())));
    lines.add(
        texts.format(
            "lab.timing",
            fixed("%3.0f", timing.framesPerSecond()),
            fixed("%.3f", timing.stepMillis()),
            fixed("%.2f", timing.drawMillis())));
    lines.add(
        texts.format(
            "lab.counts",
            view.shipCount(),
            view.freeBodyCount(),
            view.bodyCount(),
            particles.count()));
    return lines;
  }

  /**
   * Writes the measurements to a log, as one line (FX_R18.16).
   *
   * @param logger where to write
   * @param view the world
   * @param particles the exhaust particles
   * @param timing measurements of the program
   * @param texts the interface's words, in the language in force
   */
  public static void log(
      System.Logger logger, WorldView view, Particles particles, Timing timing, Texts texts) {
    List<String> lines = status(view, particles, timing, texts);
    logger.log(System.Logger.Level.INFO, lines.get(2).strip() + GAP + lines.get(3));
  }

  /** The most rows of the tuning panel shown at once; the rest scroll with the selection. */
  public static final int PANEL_ROWS = 24;

  /** The first row of the panel that is shown, so that the selected row is in the window. */
  private static int firstShown(TuningPanel panel) {
    if (panel.size() <= PANEL_ROWS) {
      return 0;
    }
    int first = panel.selected() - PANEL_ROWS / 2;
    return Math.max(0, Math.min(panel.size() - PANEL_ROWS, first));
  }

  /**
   * The names of the tuning panel, with a marker at the selected value. At most {@link #PANEL_ROWS}
   * values are shown, those around the selected one; a first and a last line say how many more
   * there are above and below.
   *
   * @param panel the panel
   * @param texts the interface's words, in the language in force
   * @return one line per value shown, between a line for what is above and one for what is below
   */
  public static List<String> panel(TuningPanel panel, Texts texts) {
    int first = firstShown(panel);
    int last = Math.min(panel.size(), first + PANEL_ROWS);
    List<String> lines = new ArrayList<>();
    lines.add(first > 0 ? GAP + texts.format("lab.above", first) : "");
    for (int i = first; i < last; i++) {
      lines.add((i == panel.selected() ? "> " : GAP) + panel.name(i));
    }
    lines.add(last < panel.size() ? GAP + texts.format("lab.below", panel.size() - last) : "");
    return lines;
  }

  /**
   * The values of the tuning panel, to be shown in a column beside the names.
   *
   * @param panel the panel
   * @return one line per line of {@link #panel}, empty beside the lines that are not values
   */
  public static List<String> panelValues(TuningPanel panel) {
    int first = firstShown(panel);
    int last = Math.min(panel.size(), first + PANEL_ROWS);
    List<String> lines = new ArrayList<>();
    lines.add("");
    for (int i = first; i < last; i++) {
      lines.add(String.format(Locale.ROOT, "%.3f", panel.value(i)));
    }
    lines.add("");
    return lines;
  }
}
