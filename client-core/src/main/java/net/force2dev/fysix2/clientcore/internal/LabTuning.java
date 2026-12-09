package net.force2dev.fysix2.clientcore.internal;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Consumer;
import net.force2dev.fysix2.format.api.TuningSet;
import net.force2dev.fysix2.sim.api.Command;
import net.force2dev.fysix2.sim.api.Simulations;

/**
 * The tuning values while the lab runs: as they were in the file, as they are now, the client's
 * share of them, and the panel that changes them (FX_R16.11, FX_R01.07).
 */
public final class LabTuning {

  /** How fast the zoom keys change the zoom: a doubling or halving in this many seconds. */
  private static final double ZOOM_DOUBLING_SECONDS = 0.6;

  private static final double MIN_ZOOM = 0.25;
  private static final double MAX_ZOOM = 8.0;

  private final TuningSet start;
  private final System.Logger logger;
  private TuningSet now;
  private ClientTuning client;
  private TuningPanel panel;

  /**
   * Starts from the values in the file.
   *
   * @param start the values as they are in the file
   * @param logger is told of every change
   */
  public LabTuning(TuningSet start, System.Logger logger) {
    this.start = start;
    this.logger = logger;
    reset();
  }

  /** Goes back to the values in the file. */
  public void reset() {
    now = start;
    client = new ClientTuning(now);
    panel = new TuningPanel(now, name -> whole(name, now.value(name)));
  }

  /**
   * Tells whether the simulation takes a value only as a whole number, as the most crystals a ship
   * carries (docs/adr/0088): of a whole value given, it refuses half a unit more and takes one
   * more.
   */
  private static boolean whole(String name, double value) {
    return !ClientTuning.names().contains(name)
        && value == Math.rint(value)
        && !Simulations.tuningProblem(name, value + 0.5).isEmpty()
        && Simulations.tuningProblem(name, value + 1).isEmpty();
  }

  /**
   * The client's values as they are now.
   *
   * @return the client's values
   */
  public ClientTuning client() {
    return client;
  }

  /**
   * The panel.
   *
   * @return the panel
   */
  public TuningPanel panel() {
    return panel;
  }

  /**
   * The commands that bring a simulation created from the file's values to the values now in use.
   *
   * @return one command per simulation value that differs from the file
   */
  public List<Command> changedForSimulation() {
    List<Command> commands = new ArrayList<>();
    for (String name : Simulations.tuningNames()) {
      if (now.value(name) != start.value(name)) {
        commands.add(new Command.SetTuning(name, now.value(name)));
      }
    }
    return commands;
  }

  /**
   * Moves the selected value one notch. The change goes to the client, or to the simulation as a
   * recorded command. A value that would be refused is not sent: the panel stays at the last value
   * that is allowed.
   *
   * @param direction +1 to raise, -1 to lower
   * @param submit receives a command for the simulation
   */
  public void adjust(int direction, Consumer<Command> submit) {
    TuningPanel.Change change = panel.adjust(direction);
    boolean clients = ClientTuning.names().contains(change.name());
    String problem =
        clients
            ? ClientTuning.problem(change.name(), change.value())
            : Simulations.tuningProblem(change.name(), change.value());
    if (!problem.isEmpty()) {
      panel.adjust(-direction);
      logger.log(System.Logger.Level.INFO, "reglage: " + problem);
      return;
    }
    now = now.with(change.name(), change.value());
    if (!client.set(change.name(), change.value())) {
      submit.accept(new Command.SetTuning(change.name(), change.value()));
    }
    logger.log(
        System.Logger.Level.INFO,
        String.format(Locale.ROOT, "reglage: %s = %s", change.name(), change.value()));
  }

  /**
   * Changes the player's own zoom while a zoom key is held: a doubling or halving in 0.6 s, within
   * 0.25 to 8.
   *
   * @param direction +1 to zoom in, -1 to zoom out, 0 for neither
   * @param seconds the time the key was held
   */
  public void zoom(int direction, double seconds) {
    if (direction == 0 || seconds <= 0) {
      return;
    }
    double factor = Math.pow(2.0, direction * seconds / ZOOM_DOUBLING_SECONDS);
    double zoom = Math.max(MIN_ZOOM, Math.min(MAX_ZOOM, client.cameraZoom() * factor));
    now = now.with("camera.zoom", zoom);
    client.set("camera.zoom", zoom);
    panel.show("camera.zoom", zoom);
  }

  /**
   * Every value as it is now, one per line, with the file's value noted where it was changed.
   *
   * @return the lines, in the file's order
   */
  public List<String> lines() {
    List<String> lines = new ArrayList<>();
    for (Map.Entry<String, Double> entry : now.values().entrySet()) {
      double was = start.value(entry.getKey());
      String line = String.format(Locale.ROOT, "%s = %s", entry.getKey(), entry.getValue());
      if (was != entry.getValue()) {
        line += String.format(Locale.ROOT, "   (startvärde %s)", was);
      }
      lines.add(line);
    }
    return lines;
  }
}
