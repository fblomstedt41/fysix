package net.force2dev.fysix2.clientcore.api;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.force2dev.fysix2.format.api.TuningSet;

/**
 * The developer panel's list of tuning values: which one is selected and what each is now
 * (FX_R16.11). Changing a value here does not change anything by itself; the change is returned so
 * that the program can send it to the simulation as a command or apply it to the client.
 */
public final class TuningPanel {

  /**
   * A change the player asked for.
   *
   * @param name the name of the value
   * @param value the new value
   */
  public record Change(String name, double value) {}

  private final List<String> names = new ArrayList<>();
  private final List<Double> values = new ArrayList<>();
  private int selected;

  /**
   * Creates a panel listing every value of a tuning set, in file order.
   *
   * @param tuning the tuning data
   */
  public TuningPanel(TuningSet tuning) {
    for (Map.Entry<String, Double> entry : tuning.values().entrySet()) {
      names.add(entry.getKey());
      values.add(entry.getValue());
    }
  }

  /** Selects the previous value, wrapping at the top. */
  public void up() {
    selected = (selected + names.size() - 1) % names.size();
  }

  /** Selects the next value, wrapping at the bottom. */
  public void down() {
    selected = (selected + 1) % names.size();
  }

  /**
   * Changes the selected value by one notch: a twentieth of its size, or 0.05 for values near zero.
   *
   * @param direction +1 to raise, -1 to lower
   * @return the change to carry out
   */
  public Change adjust(int direction) {
    double current = values.get(selected);
    double notch = Math.max(Math.abs(current) * 0.05, 0.05);
    double changed = Math.round((current + direction * notch) * 1000.0) / 1000.0;
    values.set(selected, changed);
    return new Change(names.get(selected), changed);
  }

  /**
   * The index of the selected value.
   *
   * @return 0 to {@link #size()} - 1
   */
  public int selected() {
    return selected;
  }

  /**
   * The number of values listed.
   *
   * @return the size of the list
   */
  public int size() {
    return names.size();
  }

  /**
   * The name of a value.
   *
   * @param index 0 to {@link #size()} - 1
   * @return the name
   */
  public String name(int index) {
    return names.get(index);
  }

  /**
   * The current value.
   *
   * @param index 0 to {@link #size()} - 1
   * @return the value
   */
  public double value(int index) {
    return values.get(index);
  }
}
