package net.force2dev.fysix2.clientcore.api;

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

  /**
   * The always-visible lines: what the ship is doing and how the program is doing.
   *
   * @param view the world
   * @param particles the exhaust particles
   * @param timing measurements of the program
   * @return the lines, top to bottom
   */
  public static List<String> status(WorldView view, Particles particles, Timing timing) {
    ShipState ship = view.ship(0);
    Vec2 gravity = view.gravityAt(ship.x(), ship.y());
    List<String> lines = new ArrayList<>();
    lines.add(
        String.format(
            Locale.ROOT,
            "fart %6.1f e/s   gravitation %6.1f e/s²",
            ship.speed(),
            gravity.length()));
    lines.add(String.format(Locale.ROOT, "läge %8.0f, %8.0f", ship.x(), ship.y()));
    lines.add(
        String.format(
            Locale.ROOT,
            "%3.0f bilder/s   steg %.3f ms   ritning %.2f ms",
            timing.framesPerSecond(),
            timing.stepMillis(),
            timing.drawMillis()));
    lines.add(
        String.format(
            Locale.ROOT,
            "skepp %d   fria föremål %d   kroppar %d   partiklar %d",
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
   */
  public static void log(System.Logger logger, WorldView view, Particles particles, Timing timing) {
    List<String> lines = status(view, particles, timing);
    logger.log(System.Logger.Level.INFO, lines.get(2).strip() + "   " + lines.get(3));
  }

  /**
   * The names of the tuning panel, with a marker at the selected value.
   *
   * @param panel the panel
   * @return one line per value
   */
  public static List<String> panel(TuningPanel panel) {
    List<String> lines = new ArrayList<>();
    for (int i = 0; i < panel.size(); i++) {
      lines.add((i == panel.selected() ? "> " : "   ") + panel.name(i));
    }
    return lines;
  }

  /**
   * The values of the tuning panel, to be shown in a column beside the names.
   *
   * @param panel the panel
   * @return one line per value, in the same order as {@link #panel}
   */
  public static List<String> panelValues(TuningPanel panel) {
    List<String> lines = new ArrayList<>();
    for (int i = 0; i < panel.size(); i++) {
      lines.add(String.format(Locale.ROOT, "%.3f", panel.value(i)));
    }
    return lines;
  }

  /**
   * What is shown instead of the lab when it cannot run: the problem, which names the file and what
   * is wrong with it, and the way out (FX_R07.10).
   *
   * @param problem the message of the error
   * @return the lines, top to bottom
   */
  public static List<String> failure(String problem) {
    return List.of("Flyglabbet kan inte startas:", problem, "", "Esc avslutar.");
  }

  /**
   * The key help shown at the bottom of the screen.
   *
   * @return one line
   */
  public static String help() {
    return "pilar: sväng och gas   Tab: reglage   R: börja om   F11: helskärm   Esc: avsluta";
  }
}
